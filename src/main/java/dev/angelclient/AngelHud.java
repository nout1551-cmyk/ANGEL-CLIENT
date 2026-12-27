package dev.angelclient;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.phys.EntityHitResult;
import net.minecraft.world.phys.Vec3;

public final class AngelHud {
    private AngelHud() {}

    public static void render(GuiGraphics g, net.minecraft.client.DeltaTracker tickCounter) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || client.options.hideGui) return;
        LocalPlayer p = client.player;

        if (AngelClient.CONFIG.hud) {
            int x = 10, y = 10;
            int bottom = y + 34;
            if (AngelClient.CONFIG.coordinates) bottom += 14;
            if (AngelClient.CONFIG.fps) bottom += 14;
            if (AngelClient.CONFIG.armorHud) bottom += 14;
            g.fill(x - 5, y - 5, x + 172, bottom + 5, 0xB8101422);
            g.fill(x - 5, y - 5, x + 172, y - 3, 0xFFFFC64A);
            g.drawString(client.font, "✦ ANGEL CLIENT", x, y, 0xFFFFD477);
            int line = y + 14;
            if (AngelClient.CONFIG.coordinates) {
                Vec3 pos = p.position();
                g.drawString(client.font,
                        String.format("XYZ  %.1f / %.1f / %.1f", pos.x, pos.y, pos.z),
                        x, line, 0xFFE7ECF5);
                line += 14;
            }
            if (AngelClient.CONFIG.fps) {
                g.drawString(client.font, "FPS  " + client.getFps(), x, line, 0xFFB8C7E5);
                line += 14;
            }
            g.drawString(client.font,
                    "HP  " + Mth.ceil(p.getHealth()) + " / " + Mth.ceil(p.getMaxHealth()),
                    x, line, 0xFFFF8B9B);
            line += 14;
            if (AngelClient.CONFIG.armorHud) {
                g.drawString(client.font, "ARMOR  " + p.getArmorValue(), x, line, 0xFF8FD8FF);
            }
        }

        if (AngelClient.CONFIG.targetHud && client.hitResult instanceof EntityHitResult hit
                && hit.getEntity() instanceof LivingEntity target && target.isAlive()) {
            int x = client.getWindow().getGuiScaledWidth() / 2 + 12;
            int y = client.getWindow().getGuiScaledHeight() / 2 + 12;
            int width = 126;
            g.fill(x, y, x + width, y + 38, 0xD8101422);
            g.fill(x, y, x + 2, y + 38, 0xFFFFC64A);
            g.drawString(client.font, target.getDisplayName(), x + 8, y + 5, 0xFFFFE7B0);
            float max = Math.max(1.0F, target.getMaxHealth());
            float health = Mth.clamp(target.getHealth() / max, 0.0F, 1.0F);
            g.fill(x + 8, y + 20, x + 118, y + 27, 0xFF49313C);
            g.fill(x + 8, y + 20, x + 8 + (int)(110 * health), y + 27, 0xFFFF718D);
            g.drawString(client.font,
                    Mth.ceil(target.getHealth()) + " / " + Mth.ceil(max) + " HP",
                    x + 8, y + 29, 0xFFE7ECF5);
        }
    }
}
