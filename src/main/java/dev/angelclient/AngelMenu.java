package dev.angelclient;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

public final class AngelMenu extends Screen {
    private static final int BG=0xF20A100C, CARD=0xFF121F17, CARD_HOVER=0xFF1A3021, GREEN_DARK=0xFF176B36;
    private static final int[] ACCENTS={0xFF48E879,0xFF38D9FF,0xFFA78BFA,0xFFFFB84D,0xFFFF6685,0xFFF2F5F2};
    private static final int WHITE=0xFFF0F7F1, MUTED=0xFF91A99A;
    private static final int W=510,H=356;
    private int page=0, selectedHand=0;
    private boolean handDragging=false;
    private double lastMouseX,lastMouseY;

    public AngelMenu(){super(Component.literal("ANGEL - VISUALS"));}
    private int accent(){return AngelClient.CONFIG==null?0xFF48E879:AngelClient.CONFIG.accentColor;}
    private int left(){return(width-W)/2;} private int top(){return(height-H)/2;}
    private void sound(){if(AngelClient.CONFIG!=null&&AngelClient.CONFIG.menuSounds)Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK.value(),.65F,1.15F));}
    private void panel(GuiGraphics g,int x,int y,int w,int h,int c){g.fill(x,y,x+w,y+h,c);}
    private void label(GuiGraphics g,String s,int x,int y,int c){g.drawString(font,s,x,y,c);}

    @Override public void render(GuiGraphics g,int mx,int my,float delta){
        int x=left(),y=top(); g.fill(0,0,width,height,0x66000000);
        panel(g,x-2,y-2,W+4,H+4,(accent()&0xFFFFFF)|0x66000000); panel(g,x,y,W,H,BG); panel(g,x,y,126,H,0xFF0D1711);
        panel(g,x+126,y,W-126,2,GREEN_DARK); label(g,"✦",x+18,y+23,accent()); label(g,"ANGEL - VISUALS",x+38,y+23,WHITE); label(g,"1.21.11",x+18,y+58,0xFF64816D);
        nav(g,x,y,mx,my,0,"▦","HUD"); nav(g,x,y,mx,my,1,"◈","VISUALS"); nav(g,x,y,mx,my,2,"⌁","HAND");
        panel(g,x+16,y+H-43,94,1,0xFF294333); label(g,"RIGHT SHIFT",x+17,y+H-31,MUTED); label(g,"● ONLINE UI",x+17,y+H-17,accent());
        int cx=x+148;
        label(g,page==0?"ПАНЕЛЬ ИНТЕРФЕЙСА":page==1?"ВИЗУАЛЬНЫЕ МОДУЛИ":"РЕДАКТОР РУКИ",cx,y+22,WHITE);
        label(g,page==0?"Настрой внешний вид HUD":page==1?"Эффекты клиента":"Перетаскивай предметы мышью",cx,y+39,MUTED);
        if(page==1)drawAccentPalette(g,cx+224,y+31);
        panel(g,cx,y+59,W-174,1,0xFF294333);
        if(page==0){
            toggle(g,cx,y+76,mx,my,"ANGEL HUD","Основная панель статуса",0); toggle(g,cx,y+126,mx,my,"ARMOR HUD","Индикатор брони",1);
            toggle(g,cx,y+176,mx,my,"COORDINATES","Координаты игрока",2); toggle(g,cx,y+226,mx,my,"FPS COUNTER","Счётчик кадров",8); toggle(g,cx,y+276,mx,my,"TARGET HUD","Информация о цели",7);
        }else if(page==1){
            toggle(g,cx,y+76,mx,my,"FULLBRIGHT","Повышенная яркость мира",3); toggle(g,cx,y+126,mx,my,"PLAYER ESP","Подсветка игроков",4);
            toggle(g,cx,y+176,mx,my,"HAND AURA","Частицы вокруг руки",5); toggle(g,cx,y+226,mx,my,"PARTICLES","Космические частицы",6); toggle(g,cx,y+276,mx,my,"HIT EFFECTS","Звук и искры при ударе",10);
        }else drawHandEditor(g,x,y,mx,my);
        panel(g,cx,y+H-24,W-174,1,0xFF294333); label(g,"ANGEL CLIENT  •  CUSTOMIZE YOUR VIEW",cx,y+H-15,0xFF718979);
        super.render(g,mx,my,delta);
    }
    private void drawAccentPalette(GuiGraphics g,int x,int y){for(int i=0;i<ACCENTS.length;i++){int px=x+i*13;panel(g,px,y,10,10,ACCENTS[i]);if(AngelClient.CONFIG.accentColor==ACCENTS[i]){panel(g,px-2,y-2,14,1,WHITE);panel(g,px-2,y+11,14,1,WHITE);panel(g,px-2,y-1,1,12,WHITE);panel(g,px+11,y-1,1,12,WHITE);}}}
    private void nav(GuiGraphics g,int x,int y,int mx,int my,int id,String glyph,String name){int yy=y+92+id*47;boolean a=page==id,h=mx>=x+10&&mx<=x+116&&my>=yy&&my<=yy+37;panel(g,x+10,yy,106,37,a?0xFF1D4B2D:h?0xFF17281C:0);if(a)panel(g,x+10,yy+5,3,27,accent());label(g,glyph,x+23,yy+12,a?accent():MUTED);label(g,name,x+45,yy+13,a?WHITE:MUTED);}
    private boolean enabled(int id){return switch(id){case 0->AngelClient.CONFIG.hud;case 1->AngelClient.CONFIG.armorHud;case 2->AngelClient.CONFIG.coordinates;case 8->AngelClient.CONFIG.fps;case 3->AngelClient.CONFIG.fullbright;case 4->AngelClient.CONFIG.playerEsp;case 5->AngelClient.CONFIG.handAura;case 6->AngelClient.CONFIG.particles;case 7->AngelClient.CONFIG.targetHud;case 10->AngelClient.CONFIG.hitEffects;default->false;};}
    private void toggle(GuiGraphics g,int x,int y,int mx,int my,String title,String sub,int id){boolean on=enabled(id),h=mx>=x&&mx<=x+W-174&&my>=y&&my<=y+42;panel(g,x,y,W-174,42,h?CARD_HOVER:CARD);label(g,title,x+12,y+8,WHITE);label(g,sub,x+12,y+24,MUTED);panel(g,x+W-244,y+10,48,22,on?GREEN_DARK:0xFF29352D);label(g,on?"ON":"OFF",x+W-231,y+16,on?accent():MUTED);panel(g,x+W-207,y+17,4,8,on?accent():0xFF657168);}
    private void drawHandEditor(GuiGraphics g,int x,int y,int mx,int my){
        int bx=x+148, by=y+65;
        panel(g,bx,by, W-174,160,0xFF0D1711);
        label(g,"ПРАВАЯ РУКА",bx+12,by+10,selectedHand==0?accent():MUTED);
        label(g,"ЛЕВАЯ РУКА",bx+W-274,by+10,selectedHand==1?accent():MUTED);
        int sx=bx+74+Math.round(AngelClient.CONFIG.handX*35), sy=by+85-Math.round(AngelClient.CONFIG.handY*35);
        int lx=bx+W-240+Math.round(AngelClient.CONFIG.offHandX*35), ly=by+85-Math.round(AngelClient.CONFIG.offHandY*35);
        panel(g,bx+10,by+31,W-194,1,0xFF294333);
        panel(g,bx+10,by+by*0+186,W-194,1,0xFF294333);
        panel(g,sx-25,sy-25,50,50,selectedHand==0?0xFF1B3A25:CARD); panel(g,lx-25,ly-25,50,50,selectedHand==1?0xFF1B3A25:CARD);
        g.renderItem(new ItemStack(Items.NETHERITE_SWORD),sx-8,sy-8);
        g.renderItem(new ItemStack(Items.SHIELD),lx-8,ly-8);
        label(g,"Незеритовый меч",bx+12,by+140,MUTED); label(g,"Щит",bx+W-214,by+140,MUTED);
        label(g,"Выбрано: "+(selectedHand==0?"правая рука":"левая рука"),bx+12,by+169,accent());
        label(g,"Зажми предмет и перемещай мышью",bx+12,by+185,MUTED);
        label(g,"X "+String.format(java.util.Locale.ROOT,"%.2f",selectedHand==0?AngelClient.CONFIG.handX:AngelClient.CONFIG.offHandX)
                +"   Y "+String.format(java.util.Locale.ROOT,"%.2f",selectedHand==0?AngelClient.CONFIG.handY:AngelClient.CONFIG.offHandY),bx+12,by+201,WHITE);
        label(g,"ПОВОРОТ Z",bx+12,by+222,MUTED);
        float rot=selectedHand==0?AngelClient.CONFIG.handRotation:AngelClient.CONFIG.offHandRotation;
        label(g,String.format(java.util.Locale.ROOT,"%.0f°",rot),bx+W-226,by+222,accent());
        sliderBar(g,bx+95,by+230,W-286,mx,rot,-180,180,4);
        label(g,"МАСШТАБ",bx+12,by+247,MUTED);
        float scale=selectedHand==0?AngelClient.CONFIG.itemScale:AngelClient.CONFIG.offHandScale;
        label(g,String.format(java.util.Locale.ROOT,"%.2f×",scale),bx+W-226,by+247,accent());
        sliderBar(g,bx+95,by+255,W-286,mx,scale,.1F,2.5F,5);
    }
    private void sliderBar(GuiGraphics g,int x,int y,int w,int mx,float v,float min,float max,int id){panel(g,x,y,w,4,0xFF304438);float t=Math.max(0,Math.min(1,(v-min)/(max-min)));int px=x+(int)(t*w);panel(g,x,y,Math.max(1,px-x),4,accent());panel(g,px-3,y-3,7,10,accent());}
    private void setHandSlider(int id,double mx){int bx=left()+148,by=top()+65;int sx=bx+95,w=W-286;float t=(float)Math.max(0,Math.min(1,(mx-sx)/(double)w));if(selectedHand==0){if(id==4)AngelClient.CONFIG.handRotation=-180+t*360;else AngelClient.CONFIG.itemScale=.1F+t*2.4F;}else{if(id==4)AngelClient.CONFIG.offHandRotation=-180+t*360;else AngelClient.CONFIG.offHandScale=.1F+t*2.4F;}AngelClient.CONFIG.save();}
    private void selectAndDrag(double mx,double my){int x=left()+148,y=top()+65;float rx= x+74+AngelClient.CONFIG.handX*35, ry=y+93-AngelClient.CONFIG.handY*35;float lx=x+W-240+AngelClient.CONFIG.offHandX*35,ly=y+93-AngelClient.CONFIG.offHandY*35;if(Math.abs(mx-rx)<=28&&Math.abs(my-ry)<=28)selectedHand=0;else if(Math.abs(mx-lx)<=28&&Math.abs(my-ly)<=28)selectedHand=1;else return;handDragging=true;lastMouseX=mx;lastMouseY=my;}
    @Override public boolean mouseClicked(MouseButtonEvent e,boolean doubleClick){if(e.button()!=0)return super.mouseClicked(e,doubleClick);int x=left(),y=top(),mx=(int)e.x(),my=(int)e.y();
        if(page==1&&mx>=x+148+224&&mx<=x+148+224+ACCENTS.length*13&&my>=y+29&&my<=y+45){int i=Math.max(0,Math.min(ACCENTS.length-1,(mx-(x+148+224))/13));AngelClient.CONFIG.accentColor=ACCENTS[i];AngelClient.CONFIG.save();sound();return true;}
        if(mx>=x+10&&mx<=x+116){if(my>=y+92&&my<=y+129)page=0;else if(my>=y+139&&my<=y+176)page=1;else if(my>=y+186&&my<=y+223)page=2;else return super.mouseClicked(e,doubleClick);handDragging=false;sound();return true;}
        if(page==0||page==1){int[] rows={76,126,176,226,276};int[] ids=page==0?new int[]{0,1,2,8,7}:new int[]{3,4,5,6,10};for(int i=0;i<rows.length;i++)if(mx>=x+148&&mx<=x+W-26&&my>=y+rows[i]&&my<=y+rows[i]+42){switch(ids[i]){case 0->AngelClient.CONFIG.hud=!AngelClient.CONFIG.hud;case 1->AngelClient.CONFIG.armorHud=!AngelClient.CONFIG.armorHud;case 2->AngelClient.CONFIG.coordinates=!AngelClient.CONFIG.coordinates;case 8->AngelClient.CONFIG.fps=!AngelClient.CONFIG.fps;case 7->AngelClient.CONFIG.targetHud=!AngelClient.CONFIG.targetHud;case 3->AngelClient.CONFIG.fullbright=!AngelClient.CONFIG.fullbright;case 4->AngelClient.CONFIG.playerEsp=!AngelClient.CONFIG.playerEsp;case 5->AngelClient.CONFIG.handAura=!AngelClient.CONFIG.handAura;case 6->AngelClient.CONFIG.particles=!AngelClient.CONFIG.particles;case 10->AngelClient.CONFIG.hitEffects=!AngelClient.CONFIG.hitEffects;}AngelClient.CONFIG.save();sound();return true;}}
        if(page==2){int bx=x+148,by=y+65;if(my>=by+225&&my<=by+240){setHandSlider(4,e.x());return true;}if(my>=by+250&&my<=by+267){setHandSlider(5,e.x());return true;}selectAndDrag(e.x(),e.y());if(handDragging)return true;}
        return super.mouseClicked(e,doubleClick);
    }
    @Override public boolean mouseDragged(MouseButtonEvent e,double dx,double dy){if(e.button()!=0||page!=2||!handDragging)return super.mouseDragged(e,dx,dy);float mx=(float)(e.x()-lastMouseX),my=(float)(e.y()-lastMouseY);lastMouseX=e.x();lastMouseY=e.y();if(selectedHand==0){AngelClient.CONFIG.handX=clamp(AngelClient.CONFIG.handX+mx*.025F,-2,2);AngelClient.CONFIG.handY=clamp(AngelClient.CONFIG.handY-my*.025F,-2,2);}else{AngelClient.CONFIG.offHandX=clamp(AngelClient.CONFIG.offHandX+mx*.025F,-2,2);AngelClient.CONFIG.offHandY=clamp(AngelClient.CONFIG.offHandY-my*.025F,-2,2);}AngelClient.CONFIG.save();return true;}
    @Override public boolean mouseReleased(MouseButtonEvent e){handDragging=false;return super.mouseReleased(e);}
    private float clamp(float v,float a,float b){return Math.max(a,Math.min(b,v));}
    @Override public boolean isPauseScreen(){return false;}
}