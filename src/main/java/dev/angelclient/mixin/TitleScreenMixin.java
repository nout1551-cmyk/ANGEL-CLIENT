package dev.angelclient.mixin;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.TitleScreen;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(TitleScreen.class)
public abstract class TitleScreenMixin {
    @Inject(method = "render", at = @At(value = "INVOKE", target = "Lnet/minecraft/client/gui/screens/Screen;render(Lnet/minecraft/client/gui/GuiGraphics;IIF)V", shift = org.spongepowered.asm.mixin.injection.At.Shift.BEFORE))
    private void angelclient$drawBikiniBottom(GuiGraphics g, int mouseX, int mouseY, float partialTick, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        int w = mc.getWindow().getGuiScaledWidth(), h = mc.getWindow().getGuiScaledHeight();
        g.fill(0, 0, w, h, 0xFF174E78);
        g.fill(0, 0, w, h/3, 0xFF4AA6C5);
        g.fill(0, h/3, w, h*2/3, 0xFF176D91);
        g.fill(0, h*2/3, w, h, 0xFF123F59);
        g.fill(0, h-74, w, h, 0xFFD8B66F);
        g.fill(0, h-78, w, h-72, 0xFFB7A05E);
        for(int i=0;i<7;i++){int sx=w/2-210+i*68;g.fill(sx,0,sx+3,h/2,0x184DFFFF);g.fill(sx+3,0,sx+23,h/2,0x0CFFFFFF);}
        for(int i=0;i<9;i++){int bx=i*w/8-24,bh=35+(i*29)%65;g.fill(bx,h-78-bh,bx+42,h-78,0xFF245B61);g.fill(bx+8,h-78-bh-12,bx+34,h-78-bh,0xFF34766F);}
        for(int i=0;i<55;i++){int sx=(i*97+19)%Math.max(1,w),sy=h-70+(i*31)%65;g.fill(sx,sy,sx+2+(i%3),sy+2,0x66865C36);}
        for(int i=0;i<5;i++){int fx=(i*233+75)%Math.max(1,w),fy=38+(i*47)%Math.max(1,h/4),r=15+(i%3)*5,color=i%2==0?0xFFEEB7C7:0xFFFFD6A4;g.fill(fx-r,fy-r/3,fx+r,fy+r/3,color);g.fill(fx-r/2,fy-r,fx+r/2,fy+r,color);g.fill(fx-r/2,fy-r/2,fx+r/2,fy+r/2,0xFFFFE7B8);}
        int hx=w/5,hy=h-190;
        g.fill(hx-37,hy+28,hx+37,hy+105,0xFFE99C28);g.fill(hx-31,hy+36,hx+31,hy+98,0xFFFFB83E);
        for(int i=0;i<6;i++){g.fill(hx-31+i*11,hy+42,hx-27+i*11,hy+94,0xFFCB7A22);g.fill(hx-29,hy+44+i*9,hx+29,hy+47+i*9,0xFFCB7A22);}
        g.fill(hx-44,hy+20,hx+44,hy+34,0xFF9B5B2A);g.fill(hx-12,hy+73,hx+12,hy+105,0xFF704225);g.fill(hx-9,hy+76,hx+9,hy+105,0xFFB56D32);
        for(int i=0;i<5;i++){int lx=hx-25+i*12;g.fill(lx,hy-8-(i%2)*8,lx+5,hy+25,0xFF3B9B50);g.fill(lx-5,hy+1,lx+10,hy+6,0xFF57B85B);}
        int mx=w-w/5,my=h-176;
        g.fill(mx-37,my+20,mx+37,my+108,0xFF8A9990);g.fill(mx-45,my+13,mx+45,my+32,0xFFB1B8AA);g.fill(mx-25,my-5,mx+25,my+25,0xFF9CA89D);
        g.fill(mx-20,my+42,mx-5,my+56,0xFF263B3A);g.fill(mx+5,my+42,mx+20,my+56,0xFF263B3A);g.fill(mx-12,my+79,mx+12,my+87,0xFF4D5C56);
        for(int side=0;side<2;side++)for(int i=0;i<9;i++){int bx=side==0?8+i*8:w-18-i*8,base=h-72,stem=22+(i*17)%47;g.fill(bx,base-stem,bx+4,base,i%2==0?0xFFE56B65:0xFFDE9B55);g.fill(bx-5,base-stem+10,bx+9,base-stem+15,0xFFEF8A75);g.fill(bx-3,base-stem+3,bx+7,base-stem+8,0xFFEFA16C);}
        for(int i=0;i<34;i++){int bx=(i*149+53)%Math.max(1,w),by=(i*83+21)%Math.max(1,h-90),r=2+i%5;g.fill(bx-r,by-r,bx+r,by+r,0x557CEBFA);g.fill(bx-r+1,by-r+1,bx+r-1,by+r-1,0x3346BBD8);g.fill(bx-r+1,by-r+1,bx-1,by,0x99D7FFFF);}
    }

    @Inject(method = "render", at = @At("TAIL"))
    private void angelclient$drawMonochromeBrand(GuiGraphics g, int mouseX, int mouseY,
            float partialTick, CallbackInfo ci) {
        Minecraft mc = Minecraft.getInstance();
        int w = mc.getWindow().getGuiScaledWidth();
        int h = mc.getWindow().getGuiScaledHeight();
        int white = 0xFFEAFBFF;
        int soft = 0xFFB8E7F0;

        // Underwater Bikini-Bottom-inspired atmosphere; vanilla menu controls remain untouched.
        g.fill(0, 0, w, h, 0x26005C78);
        g.fill(0, 0, w, 3, 0xFF56DDF2);
        g.fill(0, 3, w, 42, 0x99051D2B);
        g.fill(0, 42, w, 43, 0xAA56DDF2);
        g.fill(0, h - 25, w, h, 0xA9051D2B);
        g.fill(0, h - 26, w, h - 25, 0xAA56DDF2);

        for (int i = 0; i < 24; i++) {
            int bx = (i * 137 + 31) % Math.max(1, w);
            int by = (i * 83 + 47) % Math.max(1, h);
            if (bx < 90 || bx > w - 90 || by < 70 || by > h - 55) {
                int r = 2 + i % 4;
                g.fill(bx-r, by-r, bx+r, by+r, 0x446DEBFF);
                g.fill(bx-r+1, by-r+1, bx+r-1, by+r-1, 0x2248AFCB);
            }
        }
        for (int i = 0; i < 7; i++) {
            int lx = 12 + i * 9, rx = w - 20 - i * 9, height = 20 + (i * 13) % 35;
            g.fill(lx, h-28-height, lx+3, h-28, 0xAAE87975);
            g.fill(rx, h-28-height/2, rx+3, h-28, 0xAA59C98D);
        }
        int px = w - 54, py = 54;
        g.fill(px+5, py+8, px+31, py+36, 0xCCF6B83F);
        g.fill(px+12, py, px+16, py+11, 0xCC62D47B);
        g.fill(px+18, py-4, px+22, py+11, 0xCC62D47B);
        g.fill(px+24, py+1, px+28, py+11, 0xCC62D47B);
        for (int i = 0; i < 4; i++) g.fill(px+9+i*6, py+14, px+11+i*6, py+16, 0x886B421F);

        g.drawCenteredString(mc.font, "✧", w / 2, 7, white);
        g.drawCenteredString(mc.font, "A N G E L", w / 2, 19, white);
        g.drawCenteredString(mc.font, "CLIENT  •  UNDERWATER EDITION", w / 2, 32, soft);

        // Fine corner ornaments.
        int inset = 10;
        g.fill(inset, 58, inset + 1, 94, 0x99FFFFFF);
        g.fill(inset, 58, inset + 28, 59, 0x99FFFFFF);
        g.fill(w - inset - 1, 58, w - inset, 94, 0x99FFFFFF);
        g.fill(w - inset - 28, 58, w - inset, 59, 0x99FFFFFF);
        g.fill(inset, h - 48, inset + 26, h - 47, 0x66FFFFFF);
        g.fill(w - inset - 26, h - 48, w - inset, h - 47, 0x66FFFFFF);

        g.drawString(mc.font, "✦ ANGEL CLIENT", 12, h - 17, white);
        String version = "JAVA 1.21.11  /  FABRIC";
        g.drawString(mc.font, version, w - mc.font.width(version) - 12, h - 17, soft);
    }
}
