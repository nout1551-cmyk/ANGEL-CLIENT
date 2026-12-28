import json, os, threading, subprocess, uuid, webbrowser, hashlib, shutil, sys, urllib.request, math, random
from pathlib import Path
import tkinter as tk
from tkinter import ttk, messagebox, simpledialog

class CosmicButton(tk.Canvas):
    def __init__(self, parent, text, command, primary=False):
        self.text = text
        self.command = command
        self.primary = primary
        self.enabled = True
        self.hover = False
        width = 520
        super().__init__(parent, width=width, height=44, bg=parent.cget("bg"), highlightthickness=0, bd=0, cursor="hand2")
        self.bind("<Enter>", self._enter)
        self.bind("<Leave>", self._leave)
        self.bind("<Button-1>", self._click)
        self.bind("<Configure>", lambda _e: self._draw())
        self._draw()

    def _draw(self):
        self.delete("all")
        w, h = max(1, self.winfo_width()), max(1, self.winfo_height())
        fill = "#20C85A" if self.primary else ("#205B32" if self.hover else "#183522")
        if not self.enabled: fill = "#26372B"
        edge = "#9BFFB8" if self.primary or self.hover else "#347A49"
        self.create_oval(2, 2, h-2, h-2, fill=fill, outline=edge, width=1)
        self.create_oval(w-h+2, 2, w-2, h-2, fill=fill, outline=edge, width=1)
        self.create_rectangle(h//2, 2, w-h//2, h-2, fill=fill, outline=fill)
        self.create_text(w//2, h//2, text=self.text, fill="#07110A" if self.primary and self.enabled else "#F0FFF3", font=("Segoe UI", 9, "bold"))

    def _enter(self, _event): self.hover = True; self._draw()
    def _leave(self, _event): self.hover = False; self._draw()
    def _click(self, _event):
        if self.enabled and self.command: self.command()
    def configure(self, cnf=None, **kwargs):
        state = kwargs.pop("state", None)
        if state is not None:
            self.enabled = state not in ("disabled", tk.DISABLED)
            self.configure_cursor = "arrow" if not self.enabled else "hand2"
            self._draw()
        if kwargs or cnf: return super().configure(cnf, **kwargs)
    config = configure

APP_NAME = "ANGEL CLIENT"
MC_VERSION = "1.21.11"
REDIRECT_URL = "https://login.live.com/oauth20_desktop.srf"
JAVA_RUNTIME = "java-runtime-delta"  # Java 21 for Minecraft 1.20.5+
FABRIC_API_VERSION = "0.141.7+1.21.11"
def bundled_file(name):
    base = Path(getattr(sys, "_MEIPASS", Path(__file__).resolve().parent))
    return base / "assets" / name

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
        self.root.geometry("900x660")
        self.root.minsize(820, 620)
        self.root.configure(bg="#050A07")
        self._cosmos = tk.Canvas(self.root, bg="#050A07", highlightthickness=0, bd=0)
        self._cosmos.place(x=0, y=0, relwidth=1, relheight=1)
        # Canvas создан первым и автоматически остаётся позади следующих виджетов.
        self._cosmic_stars = [(random.random(), random.random(), random.uniform(0.7, 2.0), random.uniform(0, math.tau)) for _ in range(115)]
        self.root.bind("<Configure>", self._cosmos_resize, add="+")
        self._animate_cosmos()
        self.config = load_config()
        self.account = None
        self._progress_max = 0
        self._style()
        self._ui()
        self.status("Готов • Minecraft Java " + MC_VERSION)

    def _cosmos_resize(self, _event=None):
        # The canvas is kept behind the real controls; only the star positions animate.
        pass

    def _animate_cosmos(self):
        if not self.root.winfo_exists():
            return
        canvas = self._cosmos
        w, h = max(1, canvas.winfo_width()), max(1, canvas.winfo_height())
        now = __import__("time").time()
        canvas.delete("cosmic")
        # Layered emerald nebulae and orbital haze, drawn locally (no external image dependency).
        canvas.create_oval(w*.48,-h*.55,w*1.12,h*.58,fill="#0B2917",outline="",tags="cosmic")
        canvas.create_oval(w*.54,-h*.42,w*1.02,h*.38,fill="#103A20",outline="",tags="cosmic")
        canvas.create_oval(-w*.24,h*.48,w*.42,h*1.24,fill="#0B2415",outline="",tags="cosmic")
        canvas.create_oval(-w*.08,h*.62,w*.30,h*1.08,fill="#10331D",outline="",tags="cosmic")
        canvas.create_oval(w*.18,h*.16,w*.78,h*.88,outline="#174B2A",width=2,tags="cosmic")
        canvas.create_oval(w*.22,h*.20,w*.74,h*.84,outline="#123A22",width=2,tags="cosmic")
        for nx, ny, radius, phase in self._cosmic_stars:
            pulse = (math.sin(now * 1.15 + phase) + 1.0) * .5
            x = (nx * w + math.sin(now * .12 + phase) * 5) % w
            y = (ny * h + math.cos(now * .10 + phase) * 4) % h
            color = "#%02x%02x%02x" % (int(35 + pulse * 45), int(125 + pulse * 105), int(55 + pulse * 70))
            r = radius * (0.65 + pulse * .55)
            canvas.create_oval(x-r, y-r, x+r, y+r, fill=color, outline="", tags="cosmic")
        self.root.after(85, self._animate_cosmos)

    def _style(self):
        s = ttk.Style()
        try: s.theme_use("clam")
        except Exception: pass
        s.configure("TNotebook", background="#0D1A11", borderwidth=0)
        s.configure("TNotebook.Tab", background="#14291A", foreground="#E6FFEB", padding=(18, 9), font=("Segoe UI", 10, "bold"))
        s.map("TNotebook.Tab", background=[("selected", "#39F27A")], foreground=[("selected", "#07110A")])
        s.configure("Angel.Horizontal.TProgressbar", troughcolor="#1B3B26", background="#39F27A", bordercolor="#1B3B26", lightcolor="#39F27A", darkcolor="#C5EACD", thickness=13)

    def label(self, parent, text, size=10, color="#D7F5DD", bold=False):
        return tk.Label(parent, text=text, bg=parent["bg"], fg=color, font=("Segoe UI", size, "bold" if bold else "normal"))

    def entry(self, parent, var, width=42):
        return tk.Entry(parent, textvariable=var, width=width, bg="#14281A", fg="#fff", insertbackground="#fff", relief="flat", font=("Segoe UI", 11), highlightthickness=1, highlightbackground="#347A49")

    def play_ui_sound(self):
        if not self.config.get("ui_sounds", True): return
        def tone():
            try:
                import winsound
                winsound.Beep(720, 24)
                winsound.Beep(960, 32)
            except Exception:
                pass
        threading.Thread(target=tone, daemon=True).start()

    def button(self, parent, text, command, primary=False):
        return CosmicButton(parent, text, lambda: (self.play_ui_sound(), command()), primary)

    def _ui(self):
        h = tk.Frame(self.root, bg="#0B170F", height=104); h.pack(fill="x"); h.pack_propagate(False)
        tk.Label(h, text="✧", bg="#0B170F", fg="white", font=("Segoe UI Symbol", 35)).pack(side="left", padx=(28,12))
        b = tk.Frame(h, bg="#0A170D"); b.pack(side="left", pady=17)
        tk.Label(b, text="ANGEL CLIENT", bg="#0A170D", fg="white", font=("Segoe UI",23,"bold")).pack(anchor="w")
        tk.Label(b, text="COSMIC WINGS  •  JAVA 1.21.11", bg="#0A170D", fg="#A8CDB0", font=("Segoe UI",9,"bold")).pack(anchor="w")
        self.tabs = ttk.Notebook(self.root); self.tabs.pack(fill="both", expand=True, padx=22, pady=14)
        self.play = tk.Frame(self.tabs,bg="#0B180F"); self.visual = tk.Frame(self.tabs,bg="#0E1D12"); self.settings = tk.Frame(self.tabs,bg="#0E1D12")
        self.tabs.add(self.play,text="  ИГРАТЬ  "); self.tabs.add(self.visual,text="  VISUALS  "); self.tabs.add(self.settings,text="  НАСТРОЙКИ  ")
        self._play_ui(); self._visual_ui(); self._settings_ui()
        # Angel-themed installation panel with real callback-driven progress.
        panel = tk.Frame(self.root, bg="#102216", highlightthickness=1, highlightbackground="#287A40")
        panel.pack(fill="x", padx=22, pady=(0,8))
        top = tk.Frame(panel, bg="#0B170D"); top.pack(fill="x", padx=14, pady=(9,3))
        tk.Label(top, text="༺  ✧  ༻", bg="#0B170D", fg="#E8FFED", font=("Segoe UI Symbol",15)).pack(side="left")
        tk.Label(top, text="  ANGEL INSTALLATION", bg="#0B170D", fg="#F0FFF3", font=("Segoe UI",9,"bold")).pack(side="left")
        self.progress_percent = tk.StringVar(value="0%")
        tk.Label(top, textvariable=self.progress_percent, bg="#0B170D", fg="#C5EACD", font=("Segoe UI",9,"bold")).pack(side="right")
        self.progress_status = tk.StringVar(value="Ожидание установки")
        tk.Label(panel, textvariable=self.progress_status, bg="#0B170D", fg="#A8CDB0", font=("Segoe UI",9)).pack(anchor="w", padx=18, pady=(0,5))
        self.progress_bar = ttk.Progressbar(panel, style="Angel.Horizontal.TProgressbar", mode="determinate", maximum=100, value=0)
        self.progress_bar.pack(fill="x", padx=18, pady=(0,12))
        f=tk.Frame(self.root,bg="#050A07"); f.pack(fill="x",padx=24,pady=(0,10))
        self.status_var=tk.StringVar()
        tk.Label(f,textvariable=self.status_var,bg="#0B160F",fg="#B9E6C3",font=("Segoe UI",9)).pack(side="left")
        tk.Label(f,text="ANGEL CLIENT • JAVA 1.21.11",bg="#0B160F",fg="#789B80").pack(side="right")

    def _play_ui(self):
        p=self.play
        hero=tk.Frame(p,bg="#0B1B11",height=118,highlightthickness=1,highlightbackground="#1D5A31")
        hero.pack(fill="x",padx=18,pady=(16,12)); hero.pack_propagate(False)
        art=tk.Canvas(hero,bg="#0B1B11",height=118,highlightthickness=0,bd=0)
        art.place(relwidth=1,relheight=1)
        art.create_oval(470,-105,790,190,fill="#0E321B",outline="")
        art.create_oval(520,-72,745,142,fill="#124526",outline="")
        art.create_oval(560,-35,710,105,fill="#176333",outline="")
        art.create_oval(610,5,670,65,fill="#1D7A3D",outline="")
        for i in range(34):
            sx=random.randint(8,850); sy=random.randint(5,108); rr=random.choice((1,1,2))
            art.create_oval(sx-rr,sy-rr,sx+rr,sy+rr,fill=random.choice(("#7CFFA0","#3BD86B","#B5FFC7")),outline="")
        art.create_text(28,37,anchor="w",text="ANGEL CLIENT",fill="#F0FFF3",font=("Segoe UI",22,"bold"))
        art.create_text(30,69,anchor="w",text="ENTER THE WORLD  •  MINECRAFT JAVA 1.21.11",fill="#9ADBAA",font=("Segoe UI",9,"bold"))
        form=tk.Frame(p,bg="#0B180F"); form.pack(fill="both",expand=True,padx=24,pady=(2,6))
        self.mode=tk.StringVar(value=self.config.get("mode","offline"))
        self.nick=tk.StringVar(value=self.config.get("nickname","AngelPlayer"))
        self.server=tk.StringVar(value=self.config.get("server",""))
        self.label(form,"СПОСОБ АВТОРИЗАЦИИ",9,"#9BD6A8",True).pack(anchor="w",pady=(4,6))
        modes=tk.Frame(form,bg="#0B180F"); modes.pack(fill="x")
        tk.Radiobutton(modes,text="Microsoft • лицензия",variable=self.mode,value="microsoft",bg="#0B180F",fg="#E8F7EB",selectcolor="#1B3B26",activebackground="#0B180F",command=self._mode,font=("Segoe UI",10)).pack(side="left",padx=(0,22))
        tk.Radiobutton(modes,text="Оффлайн ник",variable=self.mode,value="offline",bg="#0B180F",fg="#E8F7EB",selectcolor="#1B3B26",activebackground="#0B180F",command=self._mode,font=("Segoe UI",10)).pack(side="left")
        self.label(form,"ИГРОВОЙ НИК",9,"#9BD6A8",True).pack(anchor="w",pady=(13,5))
        self.nick_entry=self.entry(form,self.nick,58); self.nick_entry.pack(fill="x")
        self.account_label=self.label(form,"Оффлайн ник доступен только на серверах, разрешающих offline-mode.",9,"#83A88C"); self.account_label.pack(anchor="w",pady=(5,2))
        self.login_btn=self.button(form,"ВОЙТИ ЧЕРЕЗ MICROSOFT",self.microsoft_login)
        self.login_btn.pack(fill="x",pady=(5,8))
        self.label(form,"АДРЕС СЕРВЕРА  •  НЕОБЯЗАТЕЛЬНО",9,"#9BD6A8",True).pack(anchor="w",pady=(3,5))
        self.entry(form,self.server,58).pack(fill="x")
        row=tk.Frame(form,bg="#0B180F"); row.pack(fill="x",pady=(14,4))
        self.play_btn=self.button(row,"▶   ИГРАТЬ",self.launch,True); self.play_btn.pack(fill="x",pady=(0,7))
        self.install_btn=self.button(row,"УСТАНОВИТЬ / ОБНОВИТЬ",self.install); self.install_btn.pack(fill="x")
        self._mode()

    def _visual_ui(self):
        p=self.visual
        head=tk.Frame(p,bg="#0E1D12"); head.pack(fill="x",padx=20,pady=(17,8))
        self.label(head,"ANGEL VISUALS",19,"#F0FFF3",True).pack(anchor="w")
        self.label(head,"Собери свой интерфейс • изменения применяются после сохранения",9,"#91B99B").pack(anchor="w",pady=(3,0))
        palette=tk.Frame(p,bg="#0E1D12"); palette.pack(fill="x",padx=20,pady=(4,10))
        self.label(palette,"ЦВЕТ АКЦЕНТА",9,"#9BD6A8",True).pack(side="left")
        self.visual_color=tk.StringVar(value=self.config.get("visual_color","#39F27A"))
        self.color_swatch=tk.Canvas(palette,width=190,height=28,bg="#0E1D12",highlightthickness=0)
        self.color_swatch.pack(side="left",padx=12)
        self.color_swatch.bind("<Button-1>",lambda _e:self._cycle_visual_color())
        self._draw_visual_color()
        grid=tk.Frame(p,bg="#0E1D12"); grid.pack(fill="both",expand=True,padx=14,pady=2)
        self.visual_vars={}
        items=[
            ("HUD","Компактная панель ANGEL",True),
            ("FPS","Счётчик кадров",True),
            ("COORDINATES","Координаты игрока",True),
            ("FULLBRIGHT","Яркость мира",False),
            ("PLAYER_ESP","Подсветка игроков",False),
            ("HAND_AURA","Частицы вокруг руки",False),
            ("PARTICLES","Космические частицы",True),
            ("ARMOR_HUD","Прочность брони в %",True),
            ("TARGET_HUD","Информация о цели",True)]
        for i,(key,desc,default) in enumerate(items):
            v=tk.BooleanVar(value=self.config.get("visuals",{}).get(key,default)); self.visual_vars[key]=v
            card=tk.Frame(grid,bg="#14291A",padx=13,pady=9,highlightthickness=1,highlightbackground="#285A36")
            card.grid(row=i//3,column=i%3,sticky="nsew",padx=5,pady=5)
            tk.Checkbutton(card,text=key,variable=v,bg="#14291A",fg="#E8F7EB",activebackground="#14291A",activeforeground="#FFFFFF",selectcolor="#1C6334",font=("Segoe UI",9,"bold"),relief="flat").pack(anchor="w")
            tk.Label(card,text=desc,bg="#14291A",fg="#91B99B",font=("Segoe UI",8),wraplength=150,justify="left").pack(anchor="w",padx=(22,0),pady=(2,0))
        for col in range(3): grid.columnconfigure(col,weight=1)
        for row in range(3): grid.rowconfigure(row,weight=1)
        self.button(p,"СОХРАНИТЬ ANGEL VISUALS",self.save,True).pack(fill="x",padx=20,pady=(8,15))

    def _draw_visual_color(self):
        if not hasattr(self,"color_swatch"): return
        colors=["#39F27A","#38D9FF","#A78BFA","#FFB84D","#FF6685","#F2F5F2"]
        self.color_swatch.delete("all")
        for i,color in enumerate(colors):
            x=4+i*30
            self.color_swatch.create_oval(x,4,x+21,25,fill=color,outline="#E8FFF0" if self.visual_color.get()==color else "#304638",width=2 if self.visual_color.get()==color else 1)
        self.color_swatch.create_text(188,14,anchor="e",text="◌",fill="#BDECC8",font=("Segoe UI",11))

    def _cycle_visual_color(self):
        colors=["#39F27A","#38D9FF","#A78BFA","#FFB84D","#FF6685","#F2F5F2"]
        try: idx=colors.index(self.visual_color.get())
        except ValueError: idx=0
        self.visual_color.set(colors[(idx+1)%len(colors)])
        self._draw_visual_color()
    def _settings_ui(self):
        p=self.settings
        self.label(p,"НАСТРОЙКИ ЛАУНЧЕРА",18,"#fff",True).pack(anchor="w",padx=24,pady=(22,16))
        body=tk.Frame(p,bg="#0E1D12"); body.pack(anchor="w",padx=26)
        self.label(body,"Microsoft OAuth Client ID (Azure App)",9,"#B4D9BD",True).pack(anchor="w")
        self.client_id=tk.StringVar(value=self.config.get("client_id","")); self.entry(body,self.client_id,60).pack(anchor="w",pady=7)
        self.label(body,"Нужен Client ID публичного приложения Microsoft Entra. Пароль вводится только на официальной странице Microsoft.",9,"#91B99B").pack(anchor="w")
        self.ram=tk.StringVar(value=self.config.get("ram","4"))
        self.ui_sounds=tk.BooleanVar(value=self.config.get("ui_sounds", True))
        tk.Checkbutton(body, text="Космические звуки интерфейса", variable=self.ui_sounds, bg="#0B180F", fg="#E8E8FF", activebackground="#0B180F", activeforeground="#FFFFFF", selectcolor="#29365A", font=("Segoe UI", 10)).pack(anchor="w", pady=(14, 0))
        self.label(body,"Оперативная память (ГБ)",9,"#B4D9BD",True).pack(anchor="w",pady=(18,5))
        ttk.Combobox(body,textvariable=self.ram,values=["2","3","4","6","8","10","12"],width=10,state="readonly").pack(anchor="w")
        self.button(body,"СОХРАНИТЬ НАСТРОЙКИ",self.save).pack(anchor="w",pady=20)
        self.label(body,"Игровые файлы: "+str(MC_DIR),8,"#777782").pack(anchor="w")

    def _mode(self):
        ms=self.mode.get()=="microsoft"
        self.nick_entry.configure(state="disabled" if ms else "normal")
        self.account_label.configure(text=("Microsoft: используется ник лицензии." if ms else "Offline-ник работает только на серверах, разрешающих offline-mode."))
        self.login_btn.configure(state="normal" if ms else "disabled")

    def save(self):
        visuals={k:v.get() for k,v in getattr(self,"visual_vars",{}).items()}
        self.config.update({"nickname":self.nick.get().strip(),"client_id":self.client_id.get().strip(),"ram":self.ram.get(),"mode":self.mode.get(),"server":self.server.get().strip(),"visuals":visuals,"visual_color":self.visual_color.get() if hasattr(self,"visual_color") else self.config.get("visual_color","#39F27A"),"ui_sounds":self.ui_sounds.get() if hasattr(self,"ui_sounds") else self.config.get("ui_sounds",True)})
        save_config(self.config)
        config_dir = MC_DIR / "config"
        config_dir.mkdir(parents=True, exist_ok=True)
        mod_config_path = config_dir / "angelclient.json"
        try:
            mod_config = json.loads(mod_config_path.read_text(encoding="utf-8")) if mod_config_path.exists() else {}
        except Exception:
            mod_config = {}
        mod_config.update({
            "hud": visuals.get("HUD", True),
            "fullbright": visuals.get("FULLBRIGHT", False),
            "handAura": visuals.get("HAND_AURA", False),
            "playerEsp": visuals.get("PLAYER_ESP", False),
            "armorHud": visuals.get("ARMOR_HUD", True),
            "coordinates": visuals.get("COORDINATES", True),
            "fps": visuals.get("FPS", True),
            "particles": visuals.get("PARTICLES", True),
            "targetHud": visuals.get("TARGET_HUD", True),
            "accentColor": int(self.config.get("visual_color","#39F27A").lstrip("#"),16) | 0xFF000000,
            "handX": mod_config.get("handX", 0.0),
            "handY": mod_config.get("handY", 0.0),
            "handZ": mod_config.get("handZ", 0.0),
            "handRotation": mod_config.get("handRotation", 0.0),
            "handRotationX": mod_config.get("handRotationX", 0.0),
            "handRotationY": mod_config.get("handRotationY", 0.0),
            "itemScale": mod_config.get("itemScale", 1.0)
        })
        mod_config_path.write_text(json.dumps(mod_config, ensure_ascii=False, indent=2), encoding="utf-8")
        self.status("Настройки сохранены • игровой конфиг обновлён")

    def status(self,s):
        self.status_var.set(s)
        self.progress_status.set(s)
        self.root.update_idletasks()

    def _make_callback(self):
        def set_status(value):
            value=str(value)
            self.root.after(0,lambda value=value:self.status(value))
        def set_max(value):
            self._progress_max=max(0,int(value))
            self.root.after(0,lambda:self.progress_bar.configure(maximum=max(1,self._progress_max),value=0))
            self.root.after(0,lambda:self.progress_percent.set("0%"))
        def set_progress(value):
            value=max(0,int(value))
            maximum=self._progress_max
            percent=min(100,int(value*100/maximum)) if maximum else 0
            self.root.after(0,lambda percent=percent:self.progress_bar.configure(value=percent))
            self.root.after(0,lambda percent=percent:self.progress_percent.set(f"{percent}%"))
        return {"setStatus":set_status,"setProgress":set_progress,"setMax":set_max}

    def background(self,fn,msg):
        self.save()
        self.play_btn.configure(state="disabled"); self.install_btn.configure(state="disabled")
        self.progress_bar.configure(value=0); self.progress_percent.set("0%")
        self.status(msg)
        def run():
            try:
                fn()
            except Exception as e:
                error=str(e) or repr(e)
                self.root.after(0,lambda error=error:(self.status("Ошибка установки — смотри подробности"),messagebox.showerror("ANGEL CLIENT — ошибка",error)))
            finally:
                self.root.after(0,lambda:(self.play_btn.configure(state="normal"),self.install_btn.configure(state="normal")))
        threading.Thread(target=run,daemon=True).start()

    def install(self):
        def work():
            import minecraft_launcher_lib as mcl
            cb=self._make_callback()
            self.root.after(0,lambda:self.status("Этап 1/3 • Проверка и загрузка Minecraft "+MC_VERSION))
            mcl.install.install_minecraft_version(MC_VERSION,str(MC_DIR),callback=cb)
            self.root.after(0,lambda:self.status("Этап 2/3 • Загрузка встроенной Java 21"))
            mcl.runtime.install_jvm_runtime(JAVA_RUNTIME,str(MC_DIR),callback=cb)
            java_path=mcl.runtime.get_executable_path(JAVA_RUNTIME,str(MC_DIR))
            if not java_path or not Path(java_path).exists():
                raise RuntimeError("Не удалось найти встроенную Java 21 после загрузки. Нажми «Установить / обновить» ещё раз.")
            self.root.after(0,lambda:self.status("Этап 3/3 • Установка Fabric (Java 21 найдена)"))
            fabric=mcl.mod_loader.get_mod_loader("fabric")
            if not fabric.is_minecraft_version_supported(MC_VERSION):
                raise RuntimeError("Fabric пока не сообщает поддержку Minecraft "+MC_VERSION+".")
            fabric.install(MC_VERSION,str(MC_DIR),callback=cb,java=java_path)
            # Install the ANGEL Fabric mod bundled into the Windows executable.
            mods_dir = MC_DIR / "mods"
            mods_dir.mkdir(parents=True, exist_ok=True)
            angel_jar = bundled_file("angel-client.jar")
            if not angel_jar.exists():
                raise RuntimeError("В сборке отсутствует ANGEL Fabric-мод. Скачай последнюю полную сборку лаунчера.")
            shutil.copy2(angel_jar, mods_dir / "angel-client.jar")
            # Fabric API is a required runtime dependency of ANGEL CLIENT.
            api_jar = mods_dir / f"fabric-api-{FABRIC_API_VERSION}.jar"
            if not api_jar.exists():
                self.root.after(0,lambda:self.status("Загрузка Fabric API…"))
                api_url = f"https://maven.fabricmc.net/net/fabricmc/fabric-api/fabric-api/{FABRIC_API_VERSION}/fabric-api-{FABRIC_API_VERSION}.jar"
                with urllib.request.urlopen(api_url, timeout=90) as response, open(api_jar, "wb") as target:
                    shutil.copyfileobj(response, target)
            # Only prune older versions after both current JARs are present.
            for stale in list(mods_dir.glob("angel-client*.jar")) + list(mods_dir.glob("fabric-api-*.jar")):
                if stale.name not in {"angel-client.jar", api_jar.name}:
                    try:
                        stale.unlink()
                    except OSError:
                        pass
            self.root.after(0,lambda:(self.progress_bar.configure(value=100),self.progress_percent.set("100%"),self.status("Готово • Minecraft + Fabric + ANGEL CLIENT установлены"),messagebox.showinfo("ANGEL CLIENT","Minecraft 1.21.11, Java 21, Fabric, Fabric API и ANGEL CLIENT успешно установлены.")))
        self.background(work,"Подготовка установки…")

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
        # Minecraft 1.21.11 ignores the legacy --server/--port launch arguments.
        # Keep the address in the launcher UI; users connect from Multiplayer.
        def work():
            import minecraft_launcher_lib as mcl
            # Always sync the mod bundled in this launcher before starting the game.
            mods_dir = MC_DIR / "mods"
            mods_dir.mkdir(parents=True, exist_ok=True)
            angel_jar = bundled_file("angel-client.jar")
            if not angel_jar.exists():
                raise RuntimeError("В сборке отсутствует ANGEL Fabric-мод. Скачай последнюю полную сборку лаунчера.")
            shutil.copy2(angel_jar, mods_dir / "angel-client.jar")
            api_jar = mods_dir / f"fabric-api-{FABRIC_API_VERSION}.jar"
            if not api_jar.exists():
                self.root.after(0,lambda:self.status("Проверка Fabric API…"))
                api_url = f"https://maven.fabricmc.net/net/fabricmc/fabric-api/fabric-api/{FABRIC_API_VERSION}/fabric-api-{FABRIC_API_VERSION}.jar"
                with urllib.request.urlopen(api_url, timeout=90) as response, open(api_jar, "wb") as target:
                    shutil.copyfileobj(response, target)
            for stale in list(mods_dir.glob("angel-client*.jar")) + list(mods_dir.glob("fabric-api-*.jar")):
                if stale.name not in {"angel-client.jar", api_jar.name}:
                    try:
                        stale.unlink()
                    except OSError:
                        pass
            versions=mcl.utils.get_installed_versions(str(MC_DIR))
            candidates=[v["id"] for v in versions if v["id"].startswith("fabric-loader-") and MC_VERSION in v["id"]]
            if not candidates: raise RuntimeError("Fabric ещё не установлен. Нажми «Установить / обновить».")
            cmd=mcl.command.get_minecraft_command(candidates[-1],str(MC_DIR),options)
            # Launch the game without opening an extra Windows console window.
            popen_kwargs = {"cwd": str(MC_DIR)}
            if os.name == "nt":
                popen_kwargs["creationflags"] = getattr(subprocess, "CREATE_NO_WINDOW", 0x08000000)
                startupinfo = subprocess.STARTUPINFO()
                startupinfo.dwFlags |= subprocess.STARTF_USESHOWWINDOW
                startupinfo.wShowWindow = 0
                popen_kwargs["startupinfo"] = startupinfo
            subprocess.Popen(cmd, **popen_kwargs)
            self.root.after(0,lambda:self.status(
                "Minecraft запускается… Открой Multiplayer и выбери сервер: " + (self.server.get().strip() or "не указан")
            ))
        self.background(work,"Запуск Minecraft…")

def main():
    root=tk.Tk(); AngelLauncher(root); root.mainloop()

if __name__=="__main__": main()
