package dev.angelclient;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;

public final class AngelMenu extends Screen {
    private static final int PANEL = 0xEF10172A;
    private static final int CARD = 0xFF1B2942;
    private static final int ACCENT = 0xFFB9A7FF;
    private static final int TEXT = 0xFFF2F2FF;
    private int page = 0;

    public AngelMenu() { super(Component.literal("ANGEL CLIENT")); }

    @Override
    public void render(GuiGraphics g, int mx, int my, float delta) {
        long time = System.currentTimeMillis();
        renderCosmicBackdrop(g, time);
        int x = width / 2 - 225, y = height / 2 - 170;
        g.fill(x - 2, y - 2, x + 227, y + 342, 0x663B4A78);
        g.fill(x, y, x + 450, y + 340, PANEL);
        g.fill(x, y, x + 450, y + 2, ACCENT);
        g.fill(x, y + 2, x + 450, y + 3, 0xFF6BDFFF);

        g.drawString(font, "✦", x + 22, y + 17, 0xFFB9A7FF);
        g.drawString(font, "ANGEL CLIENT", x + 42, y + 14, TEXT);
        g.drawString(font, "COSMIC EDITION  /  1.21.11", x + 42, y + 28, 0xFF9BAACB);
        g.drawString(font, "✧", x + 415, y + 17, 0xFF6BDFFF);

        tab(g, x + 20, y + 52, 126, "HUD", 0);
        tab(g, x + 162, y + 52, 126, "VISUALS", 1);
        tab(g, x + 304, y + 52, 126, "HAND", 2);

        if (page == 0) {
            toggle(g, x, y, 91, "ANGEL HUD", "Космическая панель статуса", 0);
            toggle(g, x, y, 133, "ARMOR HUD", "Индикатор брони", 1);
            toggle(g, x, y, 175, "COORDINATES", "Координаты игрока", 2);
            toggle(g, x, y, 217, "FPS", "Частота кадров", 8);
            toggle(g, x, y, 259, "TARGET HUD", "Здоровье цели под прицелом", 7);
        } else if (page == 1) {
            toggle(g, x, y, 105, "FULLBRIGHT", "Повышенная яркость мира", 3);
            toggle(g, x, y, 151, "PLAYER ESP", "Подсветка других игроков", 4);
            toggle(g, x, y, 197, "HAND AURA", "Частицы вокруг руки", 5);
            toggle(g, x, y, 243, "PARTICLES", "Космические эффекты", 6);
        } else {
            g.drawString(font, "ПОЛОЖЕНИЕ И ПОВОРОТ ПРЕДМЕТА", x + 24, y + 88, 0xFFD8D0FF);
            handControl(g, x, y, 108, "СМЕЩЕНИЕ X", AngelClient.CONFIG.handX);
            handControl(g, x, y, 135, "СМЕЩЕНИЕ Y", AngelClient.CONFIG.handY);
            handControl(g, x, y, 162, "СМЕЩЕНИЕ Z", AngelClient.CONFIG.handZ);
            handControl(g, x, y, 189, "ПОВОРОТ", AngelClient.CONFIG.handRotation);
            handControl(g, x, y, 216, "МАСШТАБ", AngelClient.CONFIG.itemScale);
            presetButton(g, x + 24, y + 252, 190, "ВЕРТИКАЛЬНО", AngelClient.CONFIG.handRotation < 45);
            presetButton(g, x + 236, y + 252, 190, "ГОРИЗОНТАЛЬНО", AngelClient.CONFIG.handRotation >= 45);
            g.drawCenteredString(font, "Поворот: 0° — вертикально  /  90° — горизонтально", width / 2, y + 281, 0xFF9BAACB);
        }

        g.fill(x + 18, y + 312, x + 432, y + 313, 0x334D638F);
        g.drawCenteredString(font, "RIGHT SHIFT  •  ЗАКРЫТЬ МЕНЮ", width / 2, y + 321, 0xFF8999BA);
        super.render(g, mx, my, delta);
    }

    private void renderCosmicBackdrop(GuiGraphics g, long time) {
        g.fill(0, 0, width, height, 0xD9060A18);
        for (int i = 0; i < 72; i++) {
            double phase = i * 2.399963229728653;
            int baseX = Math.floorMod(i * 97 + 31, Math.max(1, width));
            int baseY = Math.floorMod(i * 53 + 17, Math.max(1, height));
            int drift = (int) (Math.sin(time / 1500.0 + phase) * 5.0);
            int twinkle = (int) (Math.sin(time / 420.0 + phase) * 35.0);
            int blue = Math.max(100, Math.min(255, 190 + twinkle));
            int color = (0xA0 << 24) | (Math.max(120, blue - 25) << 16) | (Math.min(255, blue) << 8) | 255;
            int px = Math.floorMod(baseX + drift, Math.max(1, width));
            int py = Math.floorMod(baseY - drift, Math.max(1, height));
            g.fill(px, py, px + (i % 9 == 0 ? 2 : 1), py + (i % 9 == 0 ? 2 : 1), color);
        }
        int glowX = (int) (width * 0.5 + Math.sin(time / 2600.0) * width * 0.12);
        g.fill(glowX - 1, 0, glowX + 1, height, 0x123F73C9);
    }

    private void tab(GuiGraphics g, int x, int y, int w, String label, int target) {
        boolean active = page == target;
        g.fill(x, y, x + w, y + 25, active ? 0xFF7770B8 : CARD);
        g.fill(x, y, x + w, y + 1, active ? 0xFFB9A7FF : 0xFF34435F);
        g.drawCenteredString(font, label, x + w / 2, y + 9, active ? 0xFFFFFFFF : 0xFFB7C3DD);
    }

    private void handControl(GuiGraphics g, int x, int y, int rowY, String label, float value) {
        g.fill(x + 24, y + rowY, x + 426, y + rowY + 23, CARD);
        g.drawString(font, label, x + 34, y + rowY + 8, TEXT);
        g.fill(x + 284, y + rowY + 3, x + 308, y + rowY + 20, 0xFF394967);
        g.drawCenteredString(font, "−", x + 296, y + rowY + 7, TEXT);
        g.drawCenteredString(font, String.format(java.util.Locale.ROOT, "%.2f", value), x + 348, y + rowY + 7, 0xFFD8D0FF);
        g.fill(x + 388, y + rowY + 3, x + 412, y + rowY + 20, ACCENT);
        g.drawCenteredString(font, "+", x + 400, y + rowY + 7, 0xFF111827);
    }

    private void presetButton(GuiGraphics g, int x, int y, int w, String label, boolean selected) {
        g.fill(x, y, x + w, y + 22, selected ? 0xFF7770B8 : CARD);
        g.drawCenteredString(font, label, x + w / 2, y + 7, TEXT);
    }

    private void toggle(GuiGraphics g, int x, int y, int rowY, String title, String subtitle, int id) {
        boolean on = switch (id) {
            case 0 -> AngelClient.CONFIG.hud;
            case 1 -> AngelClient.CONFIG.armorHud;
            case 2 -> AngelClient.CONFIG.coordinates;
            case 8 -> AngelClient.CONFIG.fps;
            case 3 -> AngelClient.CONFIG.fullbright;
            case 4 -> AngelClient.CONFIG.playerEsp;
            case 5 -> AngelClient.CONFIG.handAura;
            case 6 -> AngelClient.CONFIG.particles;
            case 7 -> AngelClient.CONFIG.targetHud;
            default -> false;
        };
        g.fill(x + 24, y + rowY, x + 426, y + rowY + 36, CARD);
        g.drawString(font, title, x + 34, y + rowY + 6, TEXT);
        g.drawString(font, subtitle, x + 34, y + rowY + 20, 0xFF9BAACB);
        g.fill(x + 365, y + rowY + 8, x + 410, y + rowY + 28, on ? 0xFF9D8CF0 : 0xFF46536B);
        g.drawCenteredString(font, on ? "ON" : "OFF", x + 387, y + rowY + 14, 0xFFFFFFFF);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x(), my = event.y();
        int x = width / 2 - 225, y = height / 2 - 170;
        if (event.button() == 0) {
            if (my >= y + 52 && my <= y + 77) {
                if (mx >= x + 20 && mx <= x + 146) page = 0;
                else if (mx >= x + 162 && mx <= x + 288) page = 1;
                else if (mx >= x + 304 && mx <= x + 430) page = 2;
                return true;
            }
            if (page == 0) {
                if (hit(mx, my, x + 24, y + 91)) AngelClient.CONFIG.hud = !AngelClient.CONFIG.hud;
                else if (hit(mx, my, x + 24, y + 133)) AngelClient.CONFIG.armorHud = !AngelClient.CONFIG.armorHud;
                else if (hit(mx, my, x + 24, y + 175)) AngelClient.CONFIG.coordinates = !AngelClient.CONFIG.coordinates;
                else if (hit(mx, my, x + 24, y + 217)) AngelClient.CONFIG.fps = !AngelClient.CONFIG.fps;
                else if (hit(mx, my, x + 24, y + 259)) AngelClient.CONFIG.targetHud = !AngelClient.CONFIG.targetHud;
                else return super.mouseClicked(event, doubleClick);
            } else if (page == 1) {
                if (hit(mx, my, x + 24, y + 105)) AngelClient.CONFIG.fullbright = !AngelClient.CONFIG.fullbright;
                else if (hit(mx, my, x + 24, y + 151)) AngelClient.CONFIG.playerEsp = !AngelClient.CONFIG.playerEsp;
                else if (hit(mx, my, x + 24, y + 197)) AngelClient.CONFIG.handAura = !AngelClient.CONFIG.handAura;
                else if (hit(mx, my, x + 24, y + 243)) AngelClient.CONFIG.particles = !AngelClient.CONFIG.particles;
                else return super.mouseClicked(event, doubleClick);
            } else if (page == 2) {
                if (my >= y + 252 && my <= y + 274) {
                    if (mx >= x + 24 && mx <= x + 214) AngelClient.CONFIG.handRotation = 0.0F;
                    else if (mx >= x + 236 && mx <= x + 426) AngelClient.CONFIG.handRotation = 90.0F;
                    else return super.mouseClicked(event, doubleClick);
                } else {
                    int[] rows = {108, 135, 162, 189, 216};
                    boolean changed = false;
                    for (int i = 0; i < rows.length; i++) {
                        if (my >= y + rows[i] && my <= y + rows[i] + 23) {
                            float direction = mx >= x + 388 ? 1.0F : mx >= x + 284 && mx <= x + 308 ? -1.0F : 0.0F;
                            if (direction == 0.0F) return super.mouseClicked(event, doubleClick);
                            float step = i == 3 ? 5.0F : 0.05F;
                            float min = i == 4 ? 0.1F : i == 3 ? -90.0F : -2.0F;
                            float max = i == 4 ? 2.0F : i == 3 ? 90.0F : 2.0F;
                            float value = switch (i) {
                                case 0 -> AngelClient.CONFIG.handX;
                                case 1 -> AngelClient.CONFIG.handY;
                                case 2 -> AngelClient.CONFIG.handZ;
                                case 3 -> AngelClient.CONFIG.handRotation;
                                default -> AngelClient.CONFIG.itemScale;
                            };
                            value = clamp(value + direction * step, min, max);
                            switch (i) {
                                case 0 -> AngelClient.CONFIG.handX = value;
                                case 1 -> AngelClient.CONFIG.handY = value;
                                case 2 -> AngelClient.CONFIG.handZ = value;
                                case 3 -> AngelClient.CONFIG.handRotation = value;
                                case 4 -> AngelClient.CONFIG.itemScale = value;
                            }
                            changed = true;
                            break;
                        }
                    }
                    if (!changed) return super.mouseClicked(event, doubleClick);
                }
            } else return super.mouseClicked(event, doubleClick);
            AngelClient.CONFIG.save();
            return true;
        }
        return super.mouseClicked(event, doubleClick);
    }

    private float clamp(float value, float min, float max) { return Math.max(min, Math.min(max, value)); }
    private boolean hit(double mx, double my, int x, int y) {
        return mx >= x && mx <= x + 402 && my >= y && my <= y + 36;
    }
    @Override public boolean isPauseScreen() { return false; }
}
