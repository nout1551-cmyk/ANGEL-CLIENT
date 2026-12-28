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
    private int W=720,H=460;
    private static final int BG=0xF20A100C,CARD=0xFF121F17,CARD_HOVER=0xFF1A3021,GREEN_DARK=0xFF176B36;
    private static final int WHITE=0xFFF0F7F1,MUTED=0xFF91A99A;
    private static final int[] ACCENTS={0xFF48E879,0xFF38D9FF,0xFFA78BFA,0xFFFFB84D,0xFFFF6685,0xFFF2F5F2,0xFFFF884D,0xFF4D8DFF};
    private static final int[] PANEL_COLORS={0xFF101010,0xFF171D27,0xFF1B2520,0xFF25212B};
    private int page=0,selectedHand=0,scroll=0,handScroll=0,activeSlider=-1;
    private boolean handDragging=false,scrollDragging=false;
    private double lastMouseX,lastMouseY;

    public AngelMenu(){super(Component.literal("ANGEL - VISUALS"));}
    @Override protected void init(){
        W=Math.min(width-24,Math.min(720,Math.max(360,(int)(width*0.74F))));
        H=Math.min(height-24,Math.min(460,Math.max(280,(int)(height*0.72F))));
        super.init();
    }
    private int accent(){return AngelClient.CONFIG==null?0xFF48E879:AngelClient.CONFIG.accentColor;}
    private int panelColor(){return AngelClient.CONFIG==null?0xFF121F17:AngelClient.CONFIG.panelColor;}
    private int cardColor(boolean hover){int c=panelColor();if(!hover)return c;int r=Math.min(255,((c>>16)&255)+12),gg=Math.min(255,((c>>8)&255)+12),b=Math.min(255,(c&255)+12);return 0xFF000000|(r<<16)|(gg<<8)|b;}
    private int left(){return(width-W)/2;} private int top(){return(height-H)/2;}
    private void panel(GuiGraphics g,int x,int y,int w,int h,int c){g.fill(x,y,x+w,y+h,c);}
    private void label(GuiGraphics g,String s,int x,int y,int c){g.drawString(font,s,x,y,c);}
    private void sound(){if(AngelClient.CONFIG!=null&&AngelClient.CONFIG.menuSounds)Minecraft.getInstance().getSoundManager().play(SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK.value(),.65F,1.15F));}
    private void save(){if(AngelClient.CONFIG!=null)AngelClient.CONFIG.save();}

    @Override public void render(GuiGraphics g,int mx,int my,float delta){
        int x=left(),y=top();
        g.fill(0,0,width,height,0x77000000);
        for(int i=0;i<95;i++){
            int sx=(i*173+37)%Math.max(1,width), sy=(i*97+19)%Math.max(1,height);
            int dot=(i%7==0)?0x663BFF79:0x333C9B55;
            panel(g,sx,sy,(i%5==0)?2:1,(i%5==0)?2:1,dot);
        }
        panel(g,x-2,y-2,W+4,H+4,(accent()&0xFFFFFF)|0x77000000);
        panel(g,x,y,W,H,BG); panel(g,x,y,155,H,0xFF0D1711);
        panel(g,x+145,y,W-145,2,accent());
        drawAngelIcon(g,x+17,y+15,24,accent()); label(g,"ANGEL",x+47,y+19,WHITE);
        label(g,"VISUALS",x+43,y+34,MUTED); label(g,"MINECRAFT 1.21.11",x+18,y+65,0xFF64816D);
        panel(g,x+17,y+79,110,1,0xFF294333);
        drawAngelIcon(g,x+18,y+91,13,accent()); label(g,"ANGEL VISUALS",x+38,y+94,0xFFB8C5BC);
        nav(g,x,y,mx,my,0,"▦","HUD"); nav(g,x,y,mx,my,1,"✧","VISUALS"); nav(g,x,y,mx,my,2,"⌁","HAND"); nav(g,x,y,mx,my,3,"◷","COOLDOWNS");
        panel(g,x+16,y+H-48,112,1,0xFF294333);
        label(g,"RIGHT SHIFT",x+18,y+H-35,MUTED); label(g,"● ANGEL CLIENT",x+18,y+H-19,accent());

        int cx=x+176;
        label(g,page==0?"ИНТЕРФЕЙС":page==1?"ВИЗУАЛЬНЫЕ МОДУЛИ":page==2?"CUSTOM HAND":"COOLDOWNS",cx,y+25,WHITE);
        label(g,page==0?"Настрой элементы игрового HUD":page==1?"Выбери эффект и настрой внешний вид":page==2?"Настрой обе руки отдельно":"Таймеры перезарядки предметов",cx,y+43,MUTED);
        drawAccentPalette(g,x+W-98,y+5);
        panel(g,cx,y+75,W-200,1,0xFF294333);

        if(page==2){drawHandEditor(g,cx,y+88,mx,my);drawHandQuickAction(g,x+176,y+H-62);}
        else drawModuleList(g,cx,y+88,mx,my,page==0);
        panel(g,cx,y+H-27,W-200,1,0xFF294333);
        label(g,"ANGEL CLIENT  •  CUSTOMIZE YOUR VIEW",cx,y+H-17,0xFF718979);
        super.render(g,mx,my,delta);
    }

    private void drawAngelIcon(GuiGraphics g,int x,int y,int size,int color){
        int mid=x+size/2;panel(g,mid-1,y,2,size,color);
        panel(g,x+2,y+size/3,Math.max(1,size/2-2),2,color);panel(g,mid,y+size/3,Math.max(1,size/2-2),2,color);
        panel(g,x+3,y+size/2,Math.max(1,size/2-3),2,color);panel(g,mid,y+size/2,Math.max(1,size/2-3),2,color);
        panel(g,mid-1,y+size-3,2,3,WHITE);
    }
    private void drawAccentPalette(GuiGraphics g,int x,int y){
        label(g,"ACCENT",x-48,y+4,MUTED);
        for(int i=0;i<ACCENTS.length;i++){int px=x+(i%4)*19,py=y+(i/4)*17;panel(g,px,py,14,14,ACCENTS[i]);
            if(AngelClient.CONFIG.accentColor==ACCENTS[i]){panel(g,px-2,py-2,18,1,WHITE);panel(g,px-2,py+15,18,1,WHITE);panel(g,px-2,py-1,1,17,WHITE);panel(g,px+15,py-1,1,17,WHITE);}}
        label(g,"PANEL",x-48,y+39,MUTED);
        for(int i=0;i<PANEL_COLORS.length;i++){int px=x+i*19,py=y+36;panel(g,px,py,14,14,PANEL_COLORS[i]);
            if(AngelClient.CONFIG.panelColor==PANEL_COLORS[i]){panel(g,px-2,py-2,18,1,WHITE);panel(g,px-2,py+15,18,1,WHITE);panel(g,px-2,py-1,1,17,WHITE);panel(g,px+15,py-1,1,17,WHITE);}}
    }
    private void nav(GuiGraphics g,int x,int y,int mx,int my,int id,String glyph,String name){
        int yy=y+104+id*54;boolean active=page==id,hover=mx>=x+12&&mx<=x+132&&my>=yy&&my<=yy+43;
        panel(g,x+12,yy,120,43,active?((accent()&0x00FFFFFF)|0x44300000):hover?0xFF17281C:0);
        if(active)panel(g,x+12,yy+7,3,29,accent());
        label(g,glyph,x+27,yy+14,active?accent():MUTED);
        label(g,name,x+52,yy+15,active?WHITE:MUTED);
    }

    private String[] titles(boolean hud){if(page==3)return new String[]{"COOLDOWNS HUD"};return hud
        ?new String[]{"ANGEL HUD","ARMOR HUD","COORDINATES","FPS COUNTER","TARGET HUD"}
        :new String[]{"FULLBRIGHT","PLAYER ESP","HAND AURA","PARTICLES","HIT BUBBLE","HIT SOUND","SCREEN STRETCH 4:3"};}
    private String[] descriptions(boolean hud){if(page==3)return new String[]{"Показывает перезарядку жемчуга, ветра, хоруса и щита"};return hud
        ?new String[]{"Основная панель клиента","Прочность экипировки в процентах","Координаты игрока","Счётчик кадров","Информация о выбранной цели"}
        :new String[]{"Освещает тёмные пещеры и места","Показывает контур других игроков","Эффект частиц рядом с рукой","Добавляет частицы вокруг игрока","Вспышка частиц при ударе по цели","Звук при успешном попадании","Растягивает изображение под формат 4:3"};}
    private int[] ids(boolean hud){return page==3?new int[]{13}:hud?new int[]{0,1,2,8,7}:new int[]{3,4,5,6,10,11,12};}
    private boolean enabled(int id){return switch(id){
        case 0->AngelClient.CONFIG.hud;case 1->AngelClient.CONFIG.armorHud;
        case 2->AngelClient.CONFIG.coordinates;case 8->AngelClient.CONFIG.fps;
        case 3->AngelClient.CONFIG.fullbright;case 4->AngelClient.CONFIG.playerEsp;
        case 5->AngelClient.CONFIG.handAura;case 6->AngelClient.CONFIG.particles;
        case 7->AngelClient.CONFIG.targetHud;case 10->AngelClient.CONFIG.hitBubble;case 11->AngelClient.CONFIG.hitSound;case 12->AngelClient.CONFIG.stretch43;case 13->AngelClient.CONFIG.cooldownsHud;default->false;};}
    private void drawModuleList(GuiGraphics g,int x,int y,int mx,int my,boolean hud){
        String[] names=titles(hud),subs=descriptions(hud);int[] ids=ids(hud);
        int viewportTop=y,viewportBottom=top()+H-82;
        int contentW=W-200,gap=14,colW=(contentW-gap)/2,rowStep=96,cardH=86;
        int rows=(names.length+1)/2,contentH=rows*rowStep;
        g.enableScissor(x,viewportTop,x+contentW,viewportBottom);
        for(int i=0;i<names.length;i++){
            int col=i%2,row=i/2,xx=x+col*(colW+gap),yy=y+scroll+row*rowStep;boolean on=enabled(ids[i]);
            boolean hover=mx>=xx&&mx<=xx+colW&&my>=yy&&my<=yy+cardH;
            panel(g,xx,yy,colW,cardH,cardColor(hover));
            panel(g,xx+12,yy+13,3,cardH-26,on?accent():0xFF35453A);
            label(g,fit(names[i],colW-88),xx+25,yy+10,WHITE);
            String[] desc=wrapThree(subs[i],colW-88);
            label(g,desc[0],xx+25,yy+33,MUTED);
            if(!desc[1].isEmpty())label(g,desc[1],xx+25,yy+46,MUTED);
            if(!desc[2].isEmpty())label(g,desc[2],xx+25,yy+59,MUTED);
            int tx=xx+colW-54,ty=yy+31;
            drawToggle(g,tx,ty,on);
        }
        g.disableScissor();
        if(contentH>viewportBottom-viewportTop){
            int trackH=viewportBottom-viewportTop,thumb=Math.max(28,trackH*trackH/contentH);
            int maxScroll=Math.max(1,contentH-trackH);
            int thumbY=viewportTop+(trackH-thumb)*(-scroll)/maxScroll;
            panel(g,x+contentW-3,viewportTop,2,trackH,0xFF26372B);
            panel(g,x+contentW-3,thumbY,2,thumb,accent());
        }
    }

    private String fit(String value,int maxWidth){String s=value;while(!s.isEmpty()&&font.width(s)>maxWidth)s=s.substring(0,s.length()-1);return s;}
    private String[] wrapThree(String value,int maxWidth){
        String[] lines={"","",""};
        int line=0;
        for(String word:value.split(" ")){
            String candidate=lines[line].isEmpty()?word:lines[line]+" "+word;
            if(font.width(candidate)<=maxWidth)lines[line]=candidate;
            else if(line<2){line++;lines[line]=word;}
            else lines[line]=fit(lines[line],maxWidth);
        }
        for(int i=0;i<3;i++)lines[i]=fit(lines[i],maxWidth);
        return lines;
    }
    private void drawToggle(GuiGraphics g,int x,int y,boolean on){
        pill(g,x,y,38,18,on?((accent()&0x00FFFFFF)|0x66000000):0xFF303A35);
        circle(g,on?x+20:x+2,y+2,14,on?accent():0xFF89938C);
    }
    private void pill(GuiGraphics g,int x,int y,int w,int h,int color){
        for(int row=0;row<h;row++){
            int inset=(row<4?4-row:row>=h-4?row-(h-5):0);
            g.fill(x+inset,y+row,x+w-inset,y+row+1,color);
        }
    }
    private void circle(GuiGraphics g,int x,int y,int size,int color){
        int r=size/2,cx=x+r,cy=y+r;
        for(int row=-r;row<=r;row++){
            int half=(int)Math.sqrt(Math.max(0,r*r-row*row));
            g.fill(cx-half,cy+row,cx+half+1,cy+row+1,color);
        }
    }
    private void drawHandQuickAction(GuiGraphics g,int x,int y){
        int w=142;panel(g,x,y,w,26,0xFF202A24);panel(g,x,y,w,2,accent());panel(g,x,y+24,w,2,0xFF526358);
        drawAngelIcon(g,x+7,y+6,14,accent());label(g,"FAST POSITION",x+27,y+10,WHITE);
    }
    private void drawHandEditor(GuiGraphics g,int x,int y,int mx,int my){
        int previewX=x,previewY=y+2-handScroll,previewW=W-200,previewH=112;
        int viewportBottom=top()+H-72;
        g.enableScissor(x,y,x+previewW,viewportBottom);
        panel(g,previewX,previewY,previewW,previewH,0xFF0D1711);
        label(g,"ПРАВАЯ РУКА",previewX+18,previewY+12,selectedHand==0?accent():MUTED);
        label(g,"ЛЕВАЯ РУКА",previewX+previewW-130,previewY+12,selectedHand==1?accent():MUTED);
        panel(g,previewX+previewW/2,previewY+38,1,previewH-54,0xFF294333);
        int rightX=previewX+previewW/4+Math.round(AngelClient.CONFIG.handX*90);
        int rightY=previewY+100-Math.round(AngelClient.CONFIG.handY*90);
        int leftX=previewX+previewW*3/4+Math.round(AngelClient.CONFIG.offHandX*90);
        int leftY=previewY+100-Math.round(AngelClient.CONFIG.offHandY*90);
        panel(g,rightX-26,rightY-26,52,52,selectedHand==0?0xFF1B3A25:CARD);
        panel(g,leftX-26,leftY-26,52,52,selectedHand==1?0xFF1B3A25:CARD);
        g.renderItem(new ItemStack(Items.NETHERITE_SWORD),rightX-8,rightY-8);
        g.renderItem(new ItemStack(Items.SHIELD),leftX-8,leftY-8);
        label(g,"НЕЗЕРИТОВЫЙ МЕЧ",previewX+18,previewY+124,MUTED);
        label(g,"ЩИТ",previewX+previewW-72,previewY+124,MUTED);
        label(g,"Зажми предмет и перетаскивай его мышью",previewX+18,previewY+previewH+7,accent());

        int settingsY=previewY+previewH+22;
        panel(g,x,settingsY,W-190,1,0xFF294333);
        label(g,"НАСТРОЙКИ "+(selectedHand==0?"ПРАВОЙ РУКИ":"ЛЕВОЙ РУКИ"),x+10,settingsY+12,WHITE);
        float[] values=handValues();String[] labels={"ПОЗИЦИЯ X","ПОЗИЦИЯ Y","ГЛУБИНА Z","ПОВОРОТ X","ПОВОРОТ Y","ПОВОРОТ Z","МАСШТАБ"};
        float[] mins={-.75F,-.75F,-.75F,-180,-180,-180,.1F};
        float[] maxs={.75F,.75F,.75F,180,180,180,2.5F};
        int rowY=settingsY+29;
        for(int i=0;i<labels.length;i++){
            int yy=rowY+i*25;label(g,labels[i],x+10,yy, MUTED);
            label(g,String.format(java.util.Locale.ROOT,i<3?"%.2f":i<6?"%.0f°":"%.2f×",values[i]),x+W-275,yy,accent());
            drawSlider(g,x+170,yy+7,W-470,mx,values[i],mins[i],maxs[i]);
        }
        int presetY=settingsY+29+7*25+12;
        label(g,"FAST POSITION",x+10,presetY+7,accent());
        drawPreset(g,x+2,presetY,112,"FAST POSITION");
        drawPreset(g,x+120,presetY,44,"0°");
        drawPreset(g,x+170,presetY,100,"90° HORIZONTAL");
        drawPreset(g,x+278,presetY,48,"-90°");
        g.disableScissor();
    }
    private void drawPreset(GuiGraphics g,int x,int y,int w,String text){
        panel(g,x,y,w,28,0xFF171D19);
        panel(g,x,y,w,1,accent());
        panel(g,x,y+27,w,1,0xFF657168);
        label(g,text,x+7,y+10,WHITE);
    }
    private void applyFastPosition(){
        var c=AngelClient.CONFIG;
        if(selectedHand==0){
            c.handX=.08F;c.handY=.02F;c.handZ=0F;
            c.handRotationX=0F;c.handRotationY=0F;c.handRotation=35F;c.itemScale=.90F;
        }else{
            c.offHandX=-.08F;c.offHandY=.02F;c.offHandZ=0F;
            c.offHandRotationX=0F;c.offHandRotationY=0F;c.offHandRotation=-35F;c.offHandScale=.90F;
        }
        save();sound();
    }
    private float[] handValues(){var c=AngelClient.CONFIG;return selectedHand==0
        ?new float[]{c.handX,c.handY,c.handZ,c.handRotationX,c.handRotationY,c.handRotation,c.itemScale}
        :new float[]{c.offHandX,c.offHandY,c.offHandZ,c.offHandRotationX,c.offHandRotationY,c.offHandRotation,c.offHandScale};}
    private void drawSlider(GuiGraphics g,int x,int y,int w,int mx,float value,float min,float max){
        pill(g,x,y-1,w,6,0xFF304438);float t=Math.max(0,Math.min(1,(value-min)/(max-min)));
        int px=x+(int)(t*w);pill(g,x,y-1,Math.max(6,px-x),6,accent());circle(g,px-4,y-5,10,accent());
    }
    private void setSlider(int id,double mouseX){
        int x=left()+176+170,w=W-470;float t=(float)Math.max(0,Math.min(1,(mouseX-x)/(double)w));
        float[] mins={-.75F,-.75F,-.75F,-180,-180,-180,.1F},maxs={.75F,.75F,.75F,180,180,180,2.5F};
        float value=mins[id]+t*(maxs[id]-mins[id]);var c=AngelClient.CONFIG;
        if(selectedHand==0){switch(id){case 0->c.handX=value;case 1->c.handY=value;case 2->c.handZ=value;case 3->c.handRotationX=value;case 4->c.handRotationY=value;case 5->c.handRotation=value;case 6->c.itemScale=value;}}
        else{switch(id){case 0->c.offHandX=value;case 1->c.offHandY=value;case 2->c.offHandZ=value;case 3->c.offHandRotationX=value;case 4->c.offHandRotationY=value;case 5->c.offHandRotation=value;case 6->c.offHandScale=value;}}
        save();
    }
    private void selectAndDrag(double mx,double my){
        int x=left()+176,py=top()+90-handScroll,pw=W-200;
        int rx=x+pw/4+Math.round(AngelClient.CONFIG.handX*90),ry=py+100-Math.round(AngelClient.CONFIG.handY*90);
        int lx=x+pw*3/4+Math.round(AngelClient.CONFIG.offHandX*90),ly=py+100-Math.round(AngelClient.CONFIG.offHandY*90);
        if(Math.abs(mx-rx)<=30&&Math.abs(my-ry)<=30)selectedHand=0;
        else if(Math.abs(mx-lx)<=30&&Math.abs(my-ly)<=30)selectedHand=1;else return;
        handDragging=true;lastMouseX=mx;lastMouseY=my;
    }
    private void toggle(int id){var c=AngelClient.CONFIG;switch(id){
        case 0->c.hud=!c.hud;case 1->c.armorHud=!c.armorHud;case 2->c.coordinates=!c.coordinates;
        case 8->c.fps=!c.fps;case 3->c.fullbright=!c.fullbright;case 4->c.playerEsp=!c.playerEsp;
        case 5->c.handAura=!c.handAura;case 6->c.particles=!c.particles;case 7->c.targetHud=!c.targetHud;
        case 10->c.hitBubble=!c.hitBubble;case 11->c.hitSound=!c.hitSound;case 12->c.stretch43=!c.stretch43;case 13->c.cooldownsHud=!c.cooldownsHud;}save();}

    @Override public boolean mouseClicked(MouseButtonEvent e,boolean doubleClick){
        if(e.button()!=0)return super.mouseClicked(e,doubleClick);
        int x=left(),y=top(),mx=(int)e.x(),my=(int)e.y();
        int paletteX=x+W-98,paletteY=y+5;
        if(mx>=paletteX&&mx<paletteX+76&&my>=paletteY&&my<paletteY+52){
            int col=(mx-paletteX)/19,relY=my-paletteY;
            if(relY<31){int row=relY/17,index=row*4+col;if(index>=0&&index<ACCENTS.length){AngelClient.CONFIG.accentColor=ACCENTS[index];save();sound();return true;}}
            else if(relY>=34&&relY<51&&col<PANEL_COLORS.length){AngelClient.CONFIG.panelColor=PANEL_COLORS[col];save();sound();return true;}
        }
        if(mx>=x+12&&mx<=x+132){if(my>=y+104&&my<=y+147)page=0;else if(my>=y+158&&my<=y+201)page=1;else if(my>=y+212&&my<=y+255)page=2;else if(my>=y+266&&my<=y+309)page=3;else return super.mouseClicked(e,doubleClick);scroll=0;handScroll=0;handDragging=false;scrollDragging=false;sound();return true;}
        int cx=x+176;
        if(page!=2){
            int viewportTop=y+88,viewportBottom=y+H-82,trackX=x+W-203;
            int trackH=viewportBottom-viewportTop,content=((page==0?5:7)+1)/2*96;
            if(mx>=trackX-5&&mx<=trackX+6&&my>=viewportTop&&my<=viewportBottom&&content>trackH){
                scrollDragging=true;
                setScrollFromMouse(my,viewportTop,viewportBottom,content);
                return true;
            }
            String[] names=titles(page==0);int[] ids=ids(page==0);int cw=(W-200-14)/2;
            for(int i=0;i<names.length;i++){int col=i%2,row=i/2,xx=cx+col*(cw+14),yy=viewportTop+scroll+row*96;if(mx>=xx&&mx<=xx+cw&&my>=yy&&my<=yy+86){toggle(ids[i]);sound();return true;}}
        }else{
            int previewY=y+88+2-handScroll,settingsY=previewY+112+22,rowY=settingsY+29;
            int presetY=settingsY+29+7*25+12;
            if(my>=y+H-62&&my<=y+H-36&&mx>=x+176&&mx<=x+318){applyFastPosition();return true;}
            if(my>=presetY&&my<=presetY+28){
                int px=mx-(x+176);
                if(px>=2&&px<114){applyFastPosition();return true;}
                float angle=px>=170&&px<270?90F:px>=278&&px<326?-90F:0F;
                if((px>=120&&px<164)||(px>=170&&px<270)||(px>=278&&px<326)){
                    if(selectedHand==0)AngelClient.CONFIG.handRotation=angle;else AngelClient.CONFIG.offHandRotation=angle;
                    save();sound();return true;
                }
            }
            for(int i=0;i<7;i++){int yy=rowY+i*25;if(my>=yy-5&&my<=yy+13&&mx>=cx+115&&mx<=x+W-24){activeSlider=i;setSlider(i,e.x());return true;}}
            selectAndDrag(e.x(),e.y());if(handDragging)return true;
        }
        return super.mouseClicked(e,doubleClick);
    }
    @Override public boolean mouseDragged(MouseButtonEvent e,double dx,double dy){
        if(e.button()!=0)return super.mouseDragged(e,dx,dy);
        if(scrollDragging&&page!=2){
            int y=top(),viewportTop=y+88,viewportBottom=y+H-82,content=((page==0?5:7)+1)/2*96;
            setScrollFromMouse((int)e.y(),viewportTop,viewportBottom,content);return true;
        }
        if(activeSlider>=0&&page==2){setSlider(activeSlider,e.x());return true;}
        if(!handDragging||page!=2)return super.mouseDragged(e,dx,dy);
        float mx=(float)(e.x()-lastMouseX),my=(float)(e.y()-lastMouseY);lastMouseX=e.x();lastMouseY=e.y();
        var c=AngelClient.CONFIG;
        if(selectedHand==0){c.handX=clamp(c.handX+mx/90F,-.75F,.75F);c.handY=clamp(c.handY-my/90F,-.75F,.75F);}
        else{c.offHandX=clamp(c.offHandX+mx/90F,-.75F,.75F);c.offHandY=clamp(c.offHandY-my/90F,-.75F,.75F);}
        save();return true;
    }
    @Override public boolean mouseReleased(MouseButtonEvent e){handDragging=false;scrollDragging=false;activeSlider=-1;return super.mouseReleased(e);}
    private void setScrollFromMouse(int mouseY,int viewportTop,int viewportBottom,int content){
        int trackH=viewportBottom-viewportTop,maxScroll=Math.max(0,content-trackH);
        int thumb=Math.max(24,trackH*trackH/Math.max(1,content));
        int travel=Math.max(1,trackH-thumb);
        float t=Math.max(0,Math.min(1,(mouseY-viewportTop-thumb/2f)/travel));
        scroll=-(int)(t*maxScroll);
    }
    @Override public boolean mouseScrolled(double mouseX,double mouseY,double horizontalAmount,double verticalAmount){
        if(page!=2){int viewport=(top()+H-82)-(top()+88);int content=page==0?((5+1)/2*96):page==1?((7+1)/2*96):96;int max=Math.max(0,content-viewport);scroll=(int)clamp(scroll+(verticalAmount>0?42:-42),-max,0);return true;}
        int handViewport=(top()+H-72)-(top()+88);int handContent=2+112+22+29+7*25+12+28;int handMax=Math.max(0,handContent-handViewport);handScroll=(int)clamp(handScroll+(verticalAmount>0?36:-36),0,handMax);return true;
    }
    private int yBottom(){return top()+H-40;}
    private float clamp(float v,float a,float b){return Math.max(a,Math.min(b,v));}
    @Override public boolean isPauseScreen(){return false;}
}
