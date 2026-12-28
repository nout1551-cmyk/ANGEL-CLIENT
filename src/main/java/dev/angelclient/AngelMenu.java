package dev.angelclient;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;

public final class AngelMenu extends Screen {
    private static final int BG = 0xF20A100C, CARD = 0xFF121F17, CARD_HOVER = 0xFF1A3021;
    private static final int GREEN_DARK = 0xFF176B36;
    private static final int[] ACCENTS = {0xFF48E879,0xFF38D9FF,0xFFA78BFA,0xFFFFB84D,0xFFFF6685,0xFFF2F5F2};
    private int accent() { return AngelClient.CONFIG == null ? 0xFF48E879 : AngelClient.CONFIG.accentColor; }
    private static final int WHITE = 0xFFF0F7F1, MUTED = 0xFF91A99A;
    private static final int W = 510, H = 356;
    private int page = 0;
    private boolean dragging = false;

    public AngelMenu() { super(Component.literal("ANGEL - VISUALS")); }

    private int left() { return (width - W) / 2; }
    private int top() { return (height - H) / 2; }
    private void sound() {
        if (AngelClient.CONFIG != null && AngelClient.CONFIG.menuSounds)
            Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK.value(), .65F, 1.15F));
    }
    private void panel(GuiGraphics g, int x, int y, int w, int h, int color) { g.fill(x,y,x+w,y+h,color); }
    private void label(GuiGraphics g, String s, int x, int y, int color) { g.drawString(font,s,x,y,color); }

    @Override public void render(GuiGraphics g, int mx, int my, float delta) {
        int x=left(), y=top();
        g.fill(0,0,width,height,0x66000000);
        panel(g,x-2,y-2,W+4,H+4,(accent() & 0x00FFFFFF) | 0x66000000);
        panel(g,x,y,W,H,BG);
        panel(g,x,y,126,H,0xFF0D1711);
        panel(g,x+126,y,W-126,2,GREEN_DARK);
        label(g,"✦",x+18,y+23,accent());
        label(g,"ANGEL - VISUALS",x+38,y+23,WHITE);
        label(g,"1.21.11",x+18,y+58,0xFF64816D);
        nav(g,x,y,mx,my,0,"▦","HUD");
        nav(g,x,y+47,mx,my,1,"◈","VISUALS");
        nav(g,x,y+94,mx,my,2,"⌁","HAND");
        panel(g,x+16,y+H-43,94,1,0xFF294333);
        label(g,"RIGHT SHIFT",x+17,y+H-31,MUTED);
        label(g,"● ONLINE UI",x+17,y+H-17,GREEN);

        int cx=x+148;
        label(g,page==0?"ПАНЕЛЬ ИНТЕРФЕЙСА":page==1?"ВИЗУАЛЬНЫЕ МОДУЛИ":"РЕДАКТОР РУКИ",cx,y+22,WHITE);
        label(g,page==0?"Настрой внешний вид HUD":page==1?"Эффекты клиента":"Точная настройка положения и углов",cx,y+39,MUTED);
        if(page==1) drawAccentPalette(g,cx+224,y+31);
        panel(g,cx,y+59, W-174,1,0xFF294333);

        if(page==0) {
            toggle(g,cx,y+76,mx,my,"ANGEL HUD","Основная панель статуса",0);
            toggle(g,cx,y+126,mx,my,"ARMOR HUD","Индикатор брони",1);
            toggle(g,cx,y+176,mx,my,"COORDINATES","Координаты игрока",2);
            toggle(g,cx,y+226,mx,my,"FPS COUNTER","Счётчик кадров",8);
            toggle(g,cx,y+276,mx,my,"TARGET HUD","Информация о цели",7);
        } else if(page==1) {
            toggle(g,cx,y+76,mx,my,"FULLBRIGHT","Повышенная яркость мира",3);
            toggle(g,cx,y+126,mx,my,"PLAYER ESP","Подсветка игроков",4);
            toggle(g,cx,y+176,mx,my,"HAND AURA","Частицы вокруг руки",5);
            toggle(g,cx,y+226,mx,my,"PARTICLES","Космические частицы",6);
            toggle(g,cx,y+276,mx,my,"HIT EFFECTS","Звук и искры при ударе",10);
        } else {
            slider(g,cx,y+72,mx,my,"ПОЗИЦИЯ X",AngelClient.CONFIG.handX,-2,2,0);
            slider(g,cx,y+116,mx,my,"ПОЗИЦИЯ Y",AngelClient.CONFIG.handY,-2,2,1);
            slider(g,cx,y+160,mx,my,"ПОЗИЦИЯ Z",AngelClient.CONFIG.handZ,-2,2,2);
            slider(g,cx,y+204,mx,my,"ПОВОРОТ X",AngelClient.CONFIG.handRotationX,-180,180,3);
            slider(g,cx,y+248,mx,my,"ПОВОРОТ Y",AngelClient.CONFIG.handRotationY,-180,180,4);
            slider(g,cx,y+292,mx,my,"ПОВОРОТ Z",AngelClient.CONFIG.handRotation,-180,180,5);
            label(g,"МАСШТАБ",cx+4,y+336,MUTED);
            sliderBar(g,cx+86,y+335, W-278, mx, AngelClient.CONFIG.itemScale,.1F,2.5F,6);
            label(g,String.format(java.util.Locale.ROOT,"%.2f×",AngelClient.CONFIG.itemScale),x+W-63,y+336,accent());
        }
        panel(g,cx,y+H-24,W-174,1,0xFF294333);
        label(g,"ANGEL CLIENT  •  CUSTOMIZE YOUR VIEW",cx,y+H-15,0xFF718979);
        super.render(g,mx,my,delta);
    }

    private void drawAccentPalette(GuiGraphics g,int x,int y) {
        for(int i=0;i<ACCENTS.length;i++) {
            int color=ACCENTS[i], px=x+i*13;
            panel(g,px,y,10,10,color);
            if(AngelClient.CONFIG.accentColor==color) {
                panel(g,px-2,y-2,14,1,WHITE); panel(g,px-2,y+11,14,1,WHITE);
                panel(g,px-2,y-1,1,12,WHITE); panel(g,px+11,y-1,1,12,WHITE);
            }
        }
    }

    private void nav(GuiGraphics g,int x,int y,int mx,int my,int id,String glyph,String name) {
        int yy=y+92+id*47;
        boolean active=page==id, hover=mx>=x+10&&mx<=x+116&&my>=yy&&my<=yy+37;
        panel(g,x+10,yy,106,37,active?0xFF1D4B2D:hover?0xFF17281C:0x00000000);
        if(active) panel(g,x+10,yy+5,3,27,accent());
        label(g,glyph,x+23,yy+12,active?GREEN:MUTED);
        label(g,name,x+45,yy+13,active?WHITE:MUTED);
    }

    private boolean enabled(int id) {
        return switch(id){case 0->AngelClient.CONFIG.hud;case 1->AngelClient.CONFIG.armorHud;case 2->AngelClient.CONFIG.coordinates;case 8->AngelClient.CONFIG.fps;case 3->AngelClient.CONFIG.fullbright;case 4->AngelClient.CONFIG.playerEsp;case 5->AngelClient.CONFIG.handAura;case 6->AngelClient.CONFIG.particles;case 7->AngelClient.CONFIG.targetHud;case 10->AngelClient.CONFIG.hitEffects;default->false;};
    }
    private void toggle(GuiGraphics g,int x,int y,int mx,int my,String title,String sub,int id) {
        boolean on=enabled(id), hover=mx>=x&&mx<=x+W-174&&my>=y&&my<=y+42;
        panel(g,x,y,W-174,42,hover?CARD_HOVER:CARD);
        label(g,title,x+12,y+8,WHITE); label(g,sub,x+12,y+24,MUTED);
        panel(g,x+W-244,y+10,48,22,on?GREEN_DARK:0xFF29352D);
        label(g,on?"ON":"OFF",x+W-231,y+16,on?accent():0xFF91A99A);
        panel(g,x+W-207,y+17,4,8,on?GREEN:0xFF657168);
    }

    private void slider(GuiGraphics g,int x,int y,int mx,int my,String name,float value,float min,float max,int id) {
        panel(g,x,y,W-174,39,CARD);
        label(g,name,x+10,y+6,WHITE);
        label(g,String.format(java.util.Locale.ROOT,"%.2f",value),x+W-244,y+6,accent());
        sliderBar(g,x+10,y+27,W-198,mx,value,min,max,id);
    }
    private void sliderBar(GuiGraphics g,int x,int y,int w,int mx,float value,float min,float max,int id) {
        panel(g,x,y,w,4,0xFF304438);
        float t=Math.max(0,Math.min(1,(value-min)/(max-min)));
        int px=x+(int)(t*w);
        panel(g,x,y,Math.max(1,px-x),4,accent());
        panel(g,px-3,y-3,7,10,accent());
    }
    private void setSlider(int id,double mouseX) {
        int x=left()+148, y=top(), barX=x+10, barW=W-198;
        if(id==6){barX=x+86;barW=W-278;}
        float t=(float)Math.max(0,Math.min(1,(mouseX-barX)/(double)barW));
        switch(id){
            case 0->AngelClient.CONFIG.handX=-2+t*4;
            case 1->AngelClient.CONFIG.handY=-2+t*4;
            case 2->AngelClient.CONFIG.handZ=-2+t*4;
            case 3->AngelClient.CONFIG.handRotationX=-180+t*360;
            case 4->AngelClient.CONFIG.handRotationY=-180+t*360;
            case 5->AngelClient.CONFIG.handRotation=-180+t*360;
            case 6->AngelClient.CONFIG.itemScale=.1F+t*2.4F;
        }
        AngelClient.CONFIG.save();
    }

    @Override public boolean mouseClicked(MouseButtonEvent e,boolean doubleClick) {
        if(e.button()!=0)return super.mouseClicked(e,doubleClick);
        int x=left(),y=top(),mx=(int)e.x(),my=(int)e.y();
        if(page==1 && mx>=x+148+224 && mx<=x+148+224+ACCENTS.length*13 && my>=y+29 && my<=y+45) {
            int index=Math.max(0,Math.min(ACCENTS.length-1,((mx-(x+148+224))/13)));
            AngelClient.CONFIG.accentColor=ACCENTS[index]; AngelClient.CONFIG.save(); sound(); return true;
        }
        if(mx>=x+10&&mx<=x+116) {
            if(my>=y+92&&my<=y+129)page=0;
            else if(my>=y+139&&my<=y+176)page=1;
            else if(my>=y+186&&my<=y+223)page=2;
            else return super.mouseClicked(e,doubleClick);
            sound(); return true;
        }
        if(page==0||page==1) {
            int[] rows=page==0?new int[]{76,126,176,226,276}:new int[]{76,126,176,226,276};
            int[] ids=page==0?new int[]{0,1,2,8,7}:new int[]{3,4,5,6,10};
            for(int i=0;i<rows.length;i++) if(mx>=x+148&&mx<=x+W-26&&my>=y+rows[i]&&my<=y+rows[i]+42) {
                switch(ids[i]) {
                    case 0->AngelClient.CONFIG.hud=!AngelClient.CONFIG.hud;
                    case 1->AngelClient.CONFIG.armorHud=!AngelClient.CONFIG.armorHud;
                    case 2->AngelClient.CONFIG.coordinates=!AngelClient.CONFIG.coordinates;
                    case 8->AngelClient.CONFIG.fps=!AngelClient.CONFIG.fps;
                    case 7->AngelClient.CONFIG.targetHud=!AngelClient.CONFIG.targetHud;
                    case 3->AngelClient.CONFIG.fullbright=!AngelClient.CONFIG.fullbright;
                    case 4->AngelClient.CONFIG.playerEsp=!AngelClient.CONFIG.playerEsp;
                    case 5->AngelClient.CONFIG.handAura=!AngelClient.CONFIG.handAura;
                    case 6->AngelClient.CONFIG.particles=!AngelClient.CONFIG.particles;
                    case 10->AngelClient.CONFIG.hitEffects=!AngelClient.CONFIG.hitEffects;
                }
                AngelClient.CONFIG.save();sound();return true;
            }
        }
        if(page==2) {
            int[] rows={72,116,160,204,248,292};
            for(int i=0;i<rows.length;i++) if(my>=y+rows[i]+18&&my<=y+rows[i]+34) {
                setSlider(i,e.x());sound();return true;
            }
            if(my>=y+331&&my<=y+343){setSlider(6,e.x());sound();return true;}
        }
        return super.mouseClicked(e,doubleClick);
    }

    @Override public boolean mouseDragged(MouseButtonEvent e,double dx,double dy) {
        if(e.button()!=0||page!=2)return super.mouseDragged(e,dx,dy);
        int y=top(), x=left()+148;
        double my=e.y();
        int[] rows={y+72,y+116,y+160,y+204,y+248,y+292};
        for(int i=0;i<rows.length;i++) if(my>=rows[i]+18&&my<=rows[i]+34){dragging=true;setSlider(i,e.x());return true;}
        if(my>=y+331&&my<=y+343){dragging=true;setSlider(6,e.x());return true;}
        return super.mouseDragged(e,dx,dy);
    }

    @Override public boolean mouseReleased(MouseButtonEvent e) { dragging=false; return super.mouseReleased(e); }

    @Override public boolean mouseScrolled(double mx,double my,double horizontal,double vertical) {
        if(page==2&&mx>=left()+148&&mx<=left()+W-12){
            int x=left()+148; int[] rows={top()+72,top()+116,top()+160,top()+204,top()+248,top()+292};
            for(int i=0;i<rows.length;i++) if(my>=rows[i]&&my<=rows[i]+39){
                float step=i<3?.01F:1.0F;
                switch(i){case 0->AngelClient.CONFIG.handX=clamp(AngelClient.CONFIG.handX+(vertical>0?step:-step),-2,2);case 1->AngelClient.CONFIG.handY=clamp(AngelClient.CONFIG.handY+(vertical>0?step:-step),-2,2);case 2->AngelClient.CONFIG.handZ=clamp(AngelClient.CONFIG.handZ+(vertical>0?step:-step),-2,2);case 3->AngelClient.CONFIG.handRotationX=clamp(AngelClient.CONFIG.handRotationX+(vertical>0?1:-1),-180,180);case 4->AngelClient.CONFIG.handRotationY=clamp(AngelClient.CONFIG.handRotationY+(vertical>0?1:-1),-180,180);case 5->AngelClient.CONFIG.handRotation=clamp(AngelClient.CONFIG.handRotation+(vertical>0?1:-1),-180,180);}
                AngelClient.CONFIG.save();return true;
            }
        }
        return super.mouseScrolled(mx,my,horizontal,vertical);
    }
    private float clamp(float v,float a,float b){return Math.max(a,Math.min(b,v));}
    @Override public boolean isPauseScreen(){return false;}
}