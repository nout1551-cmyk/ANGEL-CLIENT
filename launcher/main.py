import json, os, sys, threading, subprocess, uuid, webbrowser, hashlib
from pathlib import Path
import tkinter as tk
from tkinter import ttk, messagebox, simpledialog

APP_NAME = "ANGEL CLIENT"
MC_VERSION = "1.21.11"
REDIRECT_URL = "https://login.live.com/oauth20_desktop.srf"

def app_dir():
    base = os.getenv("APPDATA") or str(Path.home())
    p = Path(base) / "ANGEL-CLIENT"
    p.mkdir(parents=True, exist_ok=True)
    return p

DATA_DIR = app_dir()
CONFIG_FILE = DATA_DIR / "launcher.json"
MC_DIR = DATA_DIR / ".minecraft"
MC_DIR.mkdir(exist_ok=True)

def load_config():
    try:
        return json.loads(CONFIG_FILE.read_text(encoding="utf-8"))
    except Exception:
        return {"nickname": "AngelPlayer", "client_id": "", "ram": "4", "mode": "offline", "server": "", "visuals": {}}

def save_config(data):
    CONFIG_FILE.write_text(json.dumps(data, ensure_ascii=False, indent=2), encoding="utf-8")

class AngelLauncher:
    def __init__(self, root):
        self.root = root
        self.root.title("ANGEL CLIENT")
        self.root.geometry("940x650")
        self.root.minsize(850, 600)
        self.root.configure(bg="#09090c")
        self.config = load_config()
        self.account = None
        self._style()
        self._ui()
        self.status("Готов • Minecraft Java " + MC_VERSION)

    def _style(self):
        s = ttk.Style()
        try: s.theme_use("clam")
        except Exception: pass
        s.configure("TNotebook", background="#09090c", borderwidth=0)
        s.configure("TNotebook.Tab", background="#1a1a20", foreground="#ddd", padding=(18, 9), font=("Segoe UI", 10, "bold"))
        s.map("TNotebook.Tab", background=[("selected", "#f2f2f2")], foreground=[("selected", "#111")])

    def label(self, parent, text, size=10, color="#c9c9d0", bold=False):
        return tk.Label(parent, text=text, bg=parent["bg"], fg=color, font=("Segoe UI", size, "bold" if bold else "normal"))

    def entry(self, parent, var, width=42):
        return tk.Entry(parent, textvariable=var, width=width, bg="#202027", fg="#fff", insertbackground="#fff", relief="flat", font=("Segoe UI", 11), highlightthickness=1, highlightbackground="#383840")

    def button(self, parent, text, command, primary=False):
        return tk.Button(parent, text=text, command=command, bg="#f2f2f2" if primary else "#25252d", fg="#09090c" if primary else "#f1f1f1", activebackground="#cfcfcf", relief="flat", bd=0, padx=16, pady=10, cursor="hand2", font=("Segoe UI", 10, "bold"))

    def _ui(self):
        h = tk.Frame(self.root, bg="#050507", height=104); h.pack(fill="x"); h.pack_propagate(False)
        tk.Label(h, text="✦", bg="#050507", fg="white", font=("Segoe UI Symbol", 35)).pack(side="left", padx=(28,12))
        b = tk.Frame(h, bg="#050507"); b.pack(side="left", pady=17)
        tk.Label(b, text="ANGEL CLIENT", bg="#050507", fg="white", font=("Segoe UI",23,"bold")).pack(anchor="w")
        tk.Label(b, text="BLACK / WHITE EDITION  •  JAVA 1.21.11", bg="#050507", fg="#9d9da8", font=("Segoe UI",9,"bold")).pack(anchor="w")
        self.tabs = ttk.Notebook(self.root); self.tabs.pack(fill="both", expand=True, padx=22, pady=18)
        self.play = tk.Frame(self.tabs,bg="#101015"); self.visual = tk.Frame(self.tabs,bg="#101015"); self.settings = tk.Frame(self.tabs,bg="#101015")
        self.tabs.add(self.play,text="  ИГРАТЬ  "); self.tabs.add(self.visual,text="  VISUALS  "); self.tabs.add(self.settings,text="  НАСТРОЙКИ  ")
        self._play_ui(); self._visual_ui(); self._settings_ui()
        f=tk.Frame(self.root,bg="#09090c"); f.pack(fill="x",padx=24,pady=(0,15))
        self.status_var=tk.StringVar()
        tk.Label(f,textvariable=self.status_var,bg="#09090c",fg="#bcbcc5",font=("Segoe UI",9)).pack(side="left")
        tk.Label(f,text="ANGEL CLIENT • PREVIEW",bg="#09090c",fg="#696974").pack(side="right")

    def _play_ui(self):
        p=self.play
        hero=tk.Frame(p,bg="#09090d",height=130); hero.pack(fill="x",padx=18,pady=18); hero.pack_propagate(False)
        tk.Label(hero,text="✧",bg="#09090d",fg="white",font=("Segoe UI Symbol",46)).pack(side="left",padx=25)
        q=tk.Frame(hero,bg="#09090d"); q.pack(side="left",pady=24)
        tk.Label(q,text="ENTER THE WORLD",bg="#09090d",fg="white",font=("Segoe UI",19,"bold")).pack(anchor="w")
        tk.Label(q,text="Твой Minecraft. Твои правила. Твой стиль.",bg="#09090d",fg="#aaaab4").pack(anchor="w",pady=5)
        form=tk.Frame(p,bg="#101015"); form.pack(fill="x",padx=30)
        self.mode=tk.StringVar(value=self.config.get("mode","offline"))
        self.nick=tk.StringVar(value=self.config.get("nickname","AngelPlayer"))
        self.server=tk.StringVar(value=self.config.get("server") or "mc.reallyworld.me")
        self.label(form,"РЕЖИМ ВХОДА",9,"#aaaab4",True).pack(anchor="w")
        modes=tk.Frame(form,bg="#101015"); modes.pack(anchor="w")
        tk.Radiobutton(modes,text="Microsoft (лицензия)",variable=self.mode,value="microsoft",bg="#101015",fg="white",selectcolor="#25252d",command=self._mode).pack(side="left",padx=(0,18))
        tk.Radiobutton(modes,text="Оффлайн ник",variable=self.mode,value="offline",bg="#101015",fg="white",selectcolor="#25252d",command=self._mode).pack(side="left")
        self.label(form,"ИГРОВОЙ НИК",9,"#aaaab4",True).pack(anchor="w",pady=(14,5))
        self.nick_entry=self.entry(form,self.nick); self.nick_entry.pack(anchor="w")
        self.account_label=self.label(form,"Оффлайн ник доступен только на серверах, разрешающих offline-mode.",9,"#858590"); self.account_label.pack(anchor="w",pady=5)
        self.login_btn=self.button(form,"ВОЙТИ ЧЕРЕЗ MICROSOFT",self.microsoft_login); self.login_btn.pack(anchor="w",pady=6)
        self.label(form,"АДРЕС СЕРВЕРА (необязательно)",9,"#aaaab4",True).pack(anchor="w",pady=(10,5))
        self.entry(form,self.server).pack(anchor="w")
        self.button(form,"БЫСТРОЕ ПОДКЛЮЧЕНИЕ: REALLYWORLD",lambda:self.server.set("mc.reallyworld.me")).pack(anchor="w",pady=7)
        row=tk.Frame(p,bg="#101015"); row.pack(anchor="w",padx=30,pady=18)
        self.play_btn=self.button(row,"▶  ИГРАТЬ",self.launch,True); self.play_btn.pack(side="left")
        self.install_btn=self.button(row,"УСТАНОВИТЬ / ОБНОВИТЬ",self.install); self.install_btn.pack(side="left",padx=12)
        self._mode()

    def _visual_ui(self):
        p=self.visual
        self.label(p,"VISUAL MODULES",18,"#fff",True).pack(anchor="w",padx=24,pady=(22,4))
        self.label(p,"Сохранение профиля визуальных настроек. Игровые эффекты требуют отдельного Fabric-мода.",9,"#9999a4").pack(anchor="w",padx=24,pady=(0,14))
        grid=tk.Frame(p,bg="#101015"); grid.pack(fill="both",expand=True,padx=24)
        self.visual_vars={}
        items=[("HUD","Панель ANGEL и координаты",True),("FPS","Счётчик FPS",True),("FULLBRIGHT","Повышенная яркость",False),("GLOW","Контурное свечение",False),("ESP","Метки сущностей",False),("PARTICLES","Частицы",True),("CROSSHAIR","Настраиваемый прицел",False),("WAYPOINTS","Метки координат",False)]
        for i,(key,desc,default) in enumerate(items):
            v=tk.BooleanVar(value=self.config.get("visuals",{}).get(key,default)); self.visual_vars[key]=v
            card=tk.Frame(grid,bg="#1a1a21",padx=15,pady=13); card.grid(row=i//2,column=i%2,sticky="ew",padx=7,pady=7)
            tk.Checkbutton(card,text=key,variable=v,bg="#1a1a21",fg="white",selectcolor="#30303a").pack(anchor="w")
            tk.Label(card,text=desc,bg="#1a1a21",fg="#a4a4ae").pack(anchor="w",padx=22)
        grid.columnconfigure(0,weight=1); grid.columnconfigure(1,weight=1)
        self.label(p,"Важно: переключатели сохраняют профиль, но ESP/Glow/Fullbright и прочие игровые эффекты пока не реализованы в моде.",9,"#d0b77a").pack(anchor="w",padx=28,pady=12)
        self.button(p,"СОХРАНИТЬ VISUALS",self.save).pack(anchor="w",padx=28)

    def _settings_ui(self):
        p=self.settings
        self.label(p,"НАСТРОЙКИ ЛАУНЧЕРА",18,"#fff",True).pack(anchor="w",padx=24,pady=(22,16))
        body=tk.Frame(p,bg="#101015"); body.pack(anchor="w",padx=26)
        self.label(body,"Microsoft OAuth Client ID (Azure App)",9,"#aaaab4",True).pack(anchor="w")
        self.client_id=tk.StringVar(value=self.config.get("client_id","")); self.entry(body,self.client_id,60).pack(anchor="w",pady=7)
        self.label(body,"Нужен Client ID публичного приложения Microsoft Entra. Пароль вводится только на официальной странице Microsoft.",9,"#858590").pack(anchor="w")
        self.ram=tk.StringVar(value=self.config.get("ram","4"))
        self.label(body,"Оперативная память (ГБ)",9,"#aaaab4",True).pack(anchor="w",pady=(18,5))
        ttk.Combobox(body,textvariable=self.ram,values=["2","3","4","6","8","10","12"],width=10,state="readonly").pack(anchor="w")
        self.button(body,"СОХРАНИТЬ НАСТРОЙКИ",self.save).pack(anchor="w",pady=20)
        self.label(body,"Игровые файлы: "+str(MC_DIR),8,"#777782").pack(anchor="w")

    def _mode(self):
        ms=self.mode.get()=="microsoft"
        self.nick_entry.configure(state="disabled" if ms else "normal")
        self.account_label.configure(text=("Microsoft: используется ник лицензии." if ms else "Offline-ник работает только на серверах, разрешающих offline-mode."))
        self.login_btn.configure(state="normal" if ms else "disabled")

    def save(self):
        self.config.update({"nickname":self.nick.get().strip(),"client_id":self.client_id.get().strip(),"ram":self.ram.get(),"mode":self.mode.get(),"server":self.server.get().strip(),"visuals":{k:v.get() for k,v in getattr(self,"visual_vars",{}).items()}})
        save_config(self.config); self.status("Настройки сохранены")

    def status(self,s): self.status_var.set(s); self.root.update_idletasks()

    def background(self,fn,msg):
        self.save(); self.play_btn.configure(state="disabled"); self.install_btn.configure(state="disabled"); self.status(msg)
        def run():
            try: fn()
            except Exception as e: self.root.after(0,lambda:messagebox.showerror("ANGEL CLIENT",str(e)))
            finally: self.root.after(0,lambda:(self.play_btn.configure(state="normal"),self.install_btn.configure(state="normal")))
        threading.Thread(target=run,daemon=True).start()

    def install(self):
        def work():
            import minecraft_launcher_lib as mcl
            cb={"setStatus":lambda s:self.root.after(0,lambda:self.status(str(s))),"setProgress":lambda v:None,"setMax":lambda v:None}
            self.root.after(0,lambda:self.status("Загрузка Minecraft "+MC_VERSION+"…"))
            mcl.install.install_minecraft_version(MC_VERSION,str(MC_DIR),callback=cb)
            self.root.after(0,lambda:self.status("Установка Fabric…"))
            mcl.mod_loader.get_mod_loader("fabric").install(MC_VERSION,str(MC_DIR))
            self.root.after(0,lambda:messagebox.showinfo("ANGEL CLIENT","Minecraft и Fabric установлены."))
        self.background(work,"Установка Minecraft…")

    def microsoft_login(self):
        cid=self.client_id.get().strip()
        if not cid:
            messagebox.showinfo("Microsoft вход","Добавь OAuth Client ID в Настройки. Нужна регистрация публичного приложения Microsoft Entra.")
            self.tabs.select(self.settings); return
        try:
            import minecraft_launcher_lib as mcl
            url,state,verifier=mcl.microsoft_account.get_secure_login_data(cid,REDIRECT_URL)
            webbrowser.open(url)
            pasted=simpledialog.askstring("Microsoft вход","После входа скопируй полный URL страницы перенаправления и вставь сюда:")
            if not pasted: return
            code=mcl.microsoft_account.parse_auth_code_url(pasted.strip(),state)
            self.account=mcl.microsoft_account.complete_login(cid,None,REDIRECT_URL,code,verifier)
            self.nick.set(self.account["name"]); self.account_label.configure(text="Вошли как "+self.account["name"])
            self.status("Microsoft: "+self.account["name"])
            messagebox.showinfo("ANGEL CLIENT","Вход выполнен. До закрытия лаунчера.")
        except Exception as e: messagebox.showerror("Ошибка Microsoft входа",str(e))

    def launch(self):
        self.save()
        mode=self.mode.get()
        if mode=="microsoft" and not self.account:
            messagebox.showwarning("ANGEL CLIENT","Сначала войди через Microsoft."); return
        if mode=="offline":
            nick=self.nick.get().strip()
            if not (3<=len(nick)<=16) or not nick.replace("_","").isalnum():
                messagebox.showwarning("Ник","Ник: 3–16 латинских букв, цифр или _."); return
            uid=uuid.UUID(bytes=hashlib.md5(("OfflinePlayer:"+nick).encode()).digest(),version=3).hex
            options={"username":nick,"uuid":uid,"token":"","jvmArguments":[f"-Xmx{self.ram.get()}G"]}
        else:
            options={"username":self.account["name"],"uuid":self.account["id"],"token":self.account["access_token"],"jvmArguments":[f"-Xmx{self.ram.get()}G"]}
        addr=self.server.get().strip()
        if addr:
            host,sep,port=addr.partition(":"); options["server"]=host
            if sep: options["port"]=port
        def work():
            import minecraft_launcher_lib as mcl
            versions=mcl.utils.get_installed_versions(str(MC_DIR))
            candidates=[v["id"] for v in versions if v["id"].startswith("fabric-loader-") and MC_VERSION in v["id"]]
            if not candidates: raise RuntimeError("Fabric ещё не установлен. Нажми «Установить / обновить».")
            cmd=mcl.command.get_minecraft_command(candidates[-1],str(MC_DIR),options)
            subprocess.Popen(cmd,cwd=str(MC_DIR))
            self.root.after(0,lambda:self.status("Minecraft запускается…"))
        self.background(work,"Запуск Minecraft…")

def main():
    root=tk.Tk(); AngelLauncher(root); root.mainloop()

if __name__=="__main__": main()
