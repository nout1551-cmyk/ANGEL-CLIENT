package dev.angelclient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.phys.Vec3;

public final class AngelHud {
    private AngelHud() {}
    public static void render(GuiGraphics g, net.minecraft.client.DeltaTracker tickCounter) {
        Minecraft client = Minecraft.getInstance();
        if (!AngelClient.CONFIG.hud || client.player == null || client.options.hideGui) return;
        LocalPlayer p = client.player;
        int x = 10, y = 10;
        g.fill(x-5,y-5,x+146,y+57,0xB8101422);
        g.fill(x-5,y-5,x+146,y-3,0xFFFFC64A);
        g.drawString(client.font,"✦ ANGEL CLIENT",x,y,0xFFFFD477);
        if (AngelClient.CONFIG.coordinates) {
            Vec3 pos = p.position();
            g.drawString(client.font,String.format("XYZ  %.1f / %.1f / %.1f",pos.x,pos.y,pos.z),x,y+14,0xFFE7ECF5);
        }
        if (AngelClient.CONFIG.fps) {
            g.drawString(client.font,"FPS  "+client.getFps(),x,y+28,0xFFB8C7E5);
        }
        g.drawString(client.font,"HP  "+Mth.ceil(p.getHealth())+" / "+Mth.ceil(p.getMaxHealth()),x,y+42,0xFFFF8B9B);
    }
}
