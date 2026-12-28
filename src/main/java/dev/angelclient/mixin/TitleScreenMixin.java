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
        int white = 0xFFEDEDED;
        int soft = 0xFFBDBDBD;

        // A restrained monochrome frame that leaves all vanilla buttons clickable.
        g.fill(0, 0, w, 3, 0xFFFFFFFF);
        g.fill(0, 3, w, 42, 0xA9000000);
        g.fill(0, 42, w, 43, 0x99FFFFFF);
        g.fill(0, h - 25, w, h, 0xB8000000);
        g.fill(0, h - 26, w, h - 25, 0xAAFFFFFF);

        // Angel mark and wordmark.
        g.drawCenteredString(mc.font, "✧", w / 2, 7, white);
        g.drawCenteredString(mc.font, "A N G E L", w / 2, 19, white);
        g.drawCenteredString(mc.font, "CLIENT  •  MONOCHROME EDITION", w / 2, 32, soft);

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
