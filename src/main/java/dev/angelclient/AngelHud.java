package dev.angelclient;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.player.LocalPlayer;
import net.minecraft.util.Mth;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.Items;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.phys.EntityHitResult;

public final class AngelHud {
    private AngelHud() {}

    public static void render(GuiGraphics g, net.minecraft.client.DeltaTracker tickCounter) {
        Minecraft client = Minecraft.getInstance();
        if (client.player == null || client.options.hideGui) return;
        LocalPlayer player = client.player;
        int accent = AngelClient.CONFIG.accentColor;

        if (AngelClient.CONFIG.hud) {
            int x = 8, y = 8, width = AngelClient.CONFIG.armorHud ? 176 : 116, height = 22;
            drawCapsule(g, x, y, width, height, 0xD90A120D);
            g.fill(x + 10, y + 4, x + 12, y + height - 4, accent);
            g.drawString(client.font, "ANGEL - VISUALS", x + 18, y + 7, 0xFFF0FFF3, false);
            if (AngelClient.CONFIG.armorHud) {
                int durability = armorDurabilityPercent(player);
                String value = durability < 0 ? "—" : durability + "%";
                g.drawString(client.font, "ARMOR " + value, x + width - 62, y + 7,
                        durability <= 20 && durability >= 0 ? 0xFFFF7777 : accent, false);
            }
            g.fill(x + 8, y + height - 2, x + width - 8, y + height - 1, 0x5548E879);
        }

        int infoY = 36;
        if (AngelClient.CONFIG.coordinates) {
            String coords = String.format(java.util.Locale.ROOT, "XYZ  %d  %d  %d",
                    player.getBlockX(), player.getBlockY(), player.getBlockZ());
            int chipW = client.font.width(coords) + 18;
            drawCapsule(g, 8, infoY, chipW, 20, 0xD90A120D);
            g.drawString(client.font, coords, 17, infoY + 6, 0xFFE7F4EA, false);
            infoY += 24;
        }
        if (AngelClient.CONFIG.fps) {
            String fpsText = "FPS  " + client.getFps();
            int chipW = client.font.width(fpsText) + 18;
            drawCapsule(g, 8, infoY, chipW, 20, 0xD90A120D);
            g.drawString(client.font, fpsText, 17, infoY + 6, accent, false);
        }

        if (AngelClient.CONFIG.cooldownsHud) renderCooldowns(g, client, player);

        if (AngelClient.CONFIG.targetHud && client.hitResult instanceof EntityHitResult hit
                && hit.getEntity() instanceof LivingEntity target && target.isAlive()) {
            int x = client.getWindow().getGuiScaledWidth() / 2 + 12;
            int y = client.getWindow().getGuiScaledHeight() / 2 + 12;
            int width = 126;
            g.fill(x, y, x + width, y + 38, 0xD90A120D);
            g.fill(x, y, x + 2, y + 38, accent);
            g.drawString(client.font, target.getDisplayName(), x + 8, y + 5, 0xFFF0FFF3);
            float max = Math.max(1.0F, target.getMaxHealth());
            float health = Mth.clamp(target.getHealth() / max, 0.0F, 1.0F);
            g.fill(x + 8, y + 20, x + 118, y + 27, 0xFF26372B);
            g.fill(x + 8, y + 20, x + 8 + (int)(110 * health), y + 27, accent);
            g.drawString(client.font, Mth.ceil(target.getHealth()) + " / " + Mth.ceil(max) + " HP",
                    x + 8, y + 29, 0xFFE7F4EA);
        }
    }


    private static void renderCooldowns(GuiGraphics g, Minecraft client, LocalPlayer player) {
        Item[] tracked = {Items.ENDER_PEARL, Items.WIND_CHARGE, Items.CHORUS_FRUIT, Items.SHIELD};
        int screenW = client.getWindow().getGuiScaledWidth();
        int screenH = client.getWindow().getGuiScaledHeight();
        int boxW = tracked.length * 34 + 10;
        int x = (screenW - boxW) / 2;
        int y = screenH - 78;
        drawCapsule(g, x, y, boxW, 34, 0xD90A120D);
        for (int i = 0; i < tracked.length; i++) {
            Item item = tracked[i];
            int ix = x + 8 + i * 34;
            ItemStack stack = new ItemStack(item);
            float cooldown = player.getCooldowns().getCooldownPercent(stack, 0.0F);
            g.renderItem(stack, ix, y + 3);
            if (cooldown > 0.0F) {
                int barY = y + 27;
                g.fill(ix, barY, ix + 18, barY + 3, 0xFF29372E);
                g.fill(ix, barY, ix + Math.round(18 * cooldown), barY + 3, AngelClient.CONFIG.accentColor);
                g.drawString(client.font, Math.round(cooldown * 100) + "%", ix - 1, y + 17, 0xFFEAF4EC, false);
            }
        }
    }

    private static int armorDurabilityPercent(LocalPlayer player) {
        int remaining = 0, maximum = 0;
        for (EquipmentSlot slot : new EquipmentSlot[]{EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET}) {
            ItemStack stack = player.getItemBySlot(slot);
            if (stack.isEmpty() || !stack.isDamageableItem()) continue;
            int max = stack.getMaxDamage();
            maximum += max;
            remaining += Math.max(0, max - stack.getDamageValue());
        }
        return maximum == 0 ? -1 : Math.round(remaining * 100.0F / maximum);
    }

    private static void drawCapsule(GuiGraphics g, int x, int y, int width, int height, int color) {
        float radius = height / 2.0F;
        for (int row = 0; row < height; row++) {
            float dy = radius - (row + 0.5F);
            int inset = (int)Math.ceil(radius - Math.sqrt(Math.max(0, radius * radius - dy * dy)));
            g.fill(x + inset, y + row, x + width - inset, y + row + 1, color);
        }
    }
}