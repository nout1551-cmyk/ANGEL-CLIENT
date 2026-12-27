package dev.angelclient;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
public final class AngelMenu extends Screen {
    private static final int PANEL=0xE8101422, CARD=0xFF1B2335, ACCENT=0xFFFFC64A;
    private int page=0;
    public AngelMenu(){ super(Component.literal("ANGEL CLIENT")); }
    @Override public void render(GuiGraphics g,int mx,int my,float delta){
        g.fill(0,0,width,height,0x99030712);
        int x=width/2-205,y=height/2-145;
        g.fill(x,y,x+410,y+290,PANEL); g.fill(x,y,x+410,y+2,ACCENT);
        g.drawCenteredString(font,"✦  ANGEL CLIENT  ✦",width/2,y+15,0xFFFFE7B0);
        g.drawCenteredString(font,"COSMIC VISUALS  •  RIGHT SHIFT",width/2,y+34,0xFF9CAAC4);
        tab(g,x+18,y+58,112,"HUD",0); tab(g,x+148,y+58,112,"VISUALS",1); tab(g,x+278,y+58,112,"HAND",2);
        if(page==0){
            toggle(g,x,y,88,"ANGEL HUD","Космическая панель статуса",0);
            toggle(g,x,y,127,"ARMOR HUD","Текущее значение брони",1);
            toggle(g,x,y,166,"COORDINATES","Координаты игрока",2);
            toggle(g,x,y,205,"FPS","Частота кадров",8);
            toggle(g,x,y,244,"TARGET HUD","Здоровье сущности под прицелом",7);
        } else if(page==1){
            toggle(g,x,y,91,"FULLBRIGHT","Повышенная яркость мира",3);
            toggle(g,x,y,133,"PLAYER ESP","Подсветка других игроков",4);
            toggle(g,x,y,175,"HAND AURA","Косметические частицы вокруг руки",5);
            toggle(g,x,y,217,"PARTICLES","Частицы ауры",6);
        } else {
            g.drawString(font,"ПЕРЕМЕЩЕНИЕ ПРЕДМЕТА В ОСНОВНОЙ РУКЕ",x+25,y+84,0xFFFFE7B0);
            handControl(g,x,y,106,"X",AngelClient.CONFIG.handX,0.05F);
            handControl(g,x,y,134,"Y",AngelClient.CONFIG.handY,0.05F);
            handControl(g,x,y,162,"Z",AngelClient.CONFIG.handZ,0.05F);
            handControl(g,x,y,190,"ПОВОРОТ",AngelClient.CONFIG.handRotation,5.0F);
            handControl(g,x,y,218,"МАСШТАБ",AngelClient.CONFIG.itemScale,0.05F);
            g.drawCenteredString(font,"Изменения применяются сразу • Сохраняются автоматически",width/2,y+258,0xFF9CAAC4);
        }
        g.drawCenteredString(font,"Right Shift — закрыть меню  •  Настройки сохраняются",width/2,y+267,0xFF7F8BA5);
        super.render(g,mx,my,delta);
    }
    private void tab(GuiGraphics g,int x,int y,int w,String s,int p){g.fill(x,y,x+w,y+22,page==p?ACCENT:CARD);g.drawCenteredString(font,s,x+w/2,y+7,page==p?0xFF111827:0xFFE7ECF5);}
    private void handControl(GuiGraphics g,int x,int y,int yy,String name,float value,float step){
        g.fill(x+24,y+yy,x+386,y+yy+24,CARD);
        g.drawString(font,name,x+34,y+yy+8,0xFFF4F6FC);
        g.fill(x+284,y+yy+3,x+310,y+yy+21,0xFF39445A);
        g.drawCenteredString(font,"-",x+297,y+yy+8,0xFFFFFFFF);
        g.drawCenteredString(font,String.format(java.util.Locale.ROOT,"%.2f",value),x+337,y+yy+8,0xFFFFE7B0);
        g.fill(x+364,y+yy+3,x+390,y+yy+21,ACCENT);
        g.drawCenteredString(font,"+",x+377,y+yy+8,0xFF111827);
    }
    private void toggle(GuiGraphics g,int x,int y,int yy,String title,String sub,int id){
        boolean on=switch(id){
            case 0->AngelClient.CONFIG.hud; case 1->AngelClient.CONFIG.armorHud;
            case 2->AngelClient.CONFIG.coordinates; case 8->AngelClient.CONFIG.fps;
            case 3->AngelClient.CONFIG.fullbright; case 4->AngelClient.CONFIG.playerEsp;
            case 5->AngelClient.CONFIG.handAura; case 6->AngelClient.CONFIG.particles;
            case 7->AngelClient.CONFIG.targetHud; default->false;};
        g.fill(x+24,y+yy,x+386,y+yy+34,CARD);
        g.drawString(font,title,x+34,y+yy+5,0xFFF4F6FC);
        g.drawString(font,sub,x+34,y+yy+19,0xFF9BA8BF);
        g.fill(x+342,y+yy+8,x+374,y+yy+26,on?ACCENT:0xFF566176);
        g.drawCenteredString(font,on?"ON":"OFF",x+358,y+yy+13,0xFF111827);
    }
    @Override public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick){
        double mx=event.x(), my=event.y();
        int b=event.button();
        int x=width/2-205,y=height/2-145;
        if(b==0){
            if(my>=y+58&&my<=y+80){
                if(mx>=x+18&&mx<=x+130)page=0; else if(mx>=x+148&&mx<=x+260)page=1; else if(mx>=x+278&&mx<=x+390)page=2;
                return true;
            }
            if(page==0){
                if(hit(mx,my,x+24,y+84,34))AngelClient.CONFIG.hud=!AngelClient.CONFIG.hud;
                else if(hit(mx,my,x+24,y+120,34))AngelClient.CONFIG.armorHud=!AngelClient.CONFIG.armorHud;
                else if(hit(mx,my,x+24,y+156,34))AngelClient.CONFIG.coordinates=!AngelClient.CONFIG.coordinates;
                else if(hit(mx,my,x+24,y+192,34))AngelClient.CONFIG.fps=!AngelClient.CONFIG.fps;
                else if(hit(mx,my,x+24,y+228,34))AngelClient.CONFIG.targetHud=!AngelClient.CONFIG.targetHud;
                else return super.mouseClicked(event,doubleClick);
            } else if(page==1){
                if(hit(mx,my,x+24,y+91,34))AngelClient.CONFIG.fullbright=!AngelClient.CONFIG.fullbright;
                else if(hit(mx,my,x+24,y+133,34))AngelClient.CONFIG.playerEsp=!AngelClient.CONFIG.playerEsp;
                else if(hit(mx,my,x+24,y+175,34))AngelClient.CONFIG.handAura=!AngelClient.CONFIG.handAura;
                else if(hit(mx,my,x+24,y+217,34))AngelClient.CONFIG.particles=!AngelClient.CONFIG.particles;
                else return super.mouseClicked(event,doubleClick);
            } else if(page==2){
                int[] rows={106,134,162,190,218};
                boolean changed=false;
                for(int i=0;i<rows.length;i++){
                    if(my>=y+rows[i]&&my<=y+rows[i]+24){
                        float step=i==3?5.0F:0.05F;
                        float direction=mx>=x+364?1.0F:mx>=x+284&&mx<=x+310?-1.0F:0.0F;
                        if(direction==0.0F) return super.mouseClicked(event,doubleClick);
                        float delta=step*direction;
                        switch(i){
                            case 0->AngelClient.CONFIG.handX=clamp(AngelClient.CONFIG.handX+delta,-2.0F,2.0F);
                            case 1->AngelClient.CONFIG.handY=clamp(AngelClient.CONFIG.handY+delta,-2.0F,2.0F);
                            case 2->AngelClient.CONFIG.handZ=clamp(AngelClient.CONFIG.handZ+delta,-2.0F,2.0F);
                            case 3->AngelClient.CONFIG.handRotation=clamp(AngelClient.CONFIG.handRotation+delta,-90.0F,90.0F);
                            case 4->AngelClient.CONFIG.itemScale=clamp(AngelClient.CONFIG.itemScale+delta,0.1F,2.0F);
                        }
                        changed=true; break;
                    }
                }
                if(!changed) return super.mouseClicked(event,doubleClick);
            } else return super.mouseClicked(event,doubleClick);
            AngelClient.CONFIG.save();return true;
        }
        return super.mouseClicked(event,doubleClick);
    }
    private float clamp(float value,float min,float max){return Math.max(min,Math.min(max,value));}
    private boolean hit(double mx,double my,int x,int y,int h){return mx>=x&&mx<=x+362&&my>=y&&my<=y+h;}
    @Override public boolean isPauseScreen(){return false;}
}
