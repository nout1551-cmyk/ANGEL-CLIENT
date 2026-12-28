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
