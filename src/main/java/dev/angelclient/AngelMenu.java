package dev.angelclient;

import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.client.resources.sounds.SimpleSoundInstance;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;

public final class AngelMenu extends Screen {
    private static final int PANEL = 0xF208100B;
    private static final int CARD = 0xE9122118;
    private static final int ACCENT = 0xFF39F27A;
    private static final int CYAN = 0xFF9BFFB8;
    private static final int TEXT = 0xFFF0FFF3;
    private int page = 0;
    private int scrollOffset = 0;
    private long openedAt;

    public AngelMenu() { super(Component.literal("ANGEL CLIENT")); }

    private void clickSound() {
        if (AngelClient.CONFIG != null && AngelClient.CONFIG.menuSounds) {
            Minecraft.getInstance().getSoundManager().play(
                    SimpleSoundInstance.forUI(SoundEvents.UI_BUTTON_CLICK.value(), 0.72F, 1.28F));
        }
    }

    @Override
    public void render(GuiGraphics g, int mx, int my, float delta) {
        long time = System.currentTimeMillis();
        if (openedAt == 0) openedAt = time;
        renderCosmicBackdrop(g, time);
        int x = width / 2 - 260, y = height / 2 - 205;
        rounded(g, x - 3, y - 3, x + 523, y + 413, 0x6650B86B, 16);
        rounded(g, x, y, x + 520, y + 410, PANEL, 15);
        rounded(g, x + 2, y + 2, x + 518, y + 4, ACCENT, 2);

        g.drawString(font, "✦", x + 22, y + 17, ACCENT);
        g.drawString(font, "ANGEL CLIENT", x + 42, y + 14, TEXT);
        g.drawString(font, "COSMIC EXPERIENCE  •  1.21.11", x + 42, y + 28, 0xFF91B99B);
        g.drawString(font, "✧", x + 486, y + 18, CYAN);

        pill(g, x + 20, y + 52, 148, 29, "HUD", page == 0, mx, my);
        pill(g, x + 186, y + 52, 148, 29, "VISUALS", page == 1, mx, my);
        pill(g, x + 352, y + 52, 148, 29, "HAND", page == 2, mx, my);

        g.enableScissor(x + 12, y + 104, x + 508, y + 330);
        if (page == 0) {
            g.drawString(font, "ИНТЕРФЕЙС И ИНФОРМАЦИЯ", x + 25, y + 96, 0xFFC9FFD8);
            toggle(g, x, y, 116 - scrollOffset, "ANGEL HUD", "Космическая панель статуса", 0, mx, my);
            toggle(g, x, y, 160 - scrollOffset, "ARMOR HUD", "Индикатор брони", 1, mx, my);
            toggle(g, x, y, 204 - scrollOffset, "COORDINATES", "Координаты игрока", 2, mx, my);
            toggle(g, x, y, 248 - scrollOffset, "FPS", "Счётчик кадров", 8, mx, my);
            toggle(g, x, y, 292 - scrollOffset, "TARGET HUD", "Здоровье цели под прицелом", 7, mx, my);
        } else if (page == 1) {
            g.drawString(font, "ВИЗУАЛЬНЫЕ ЭФФЕКТЫ", x + 25, y + 96, 0xFFC9FFD8);
            toggle(g, x, y, 116 - scrollOffset, "FULLBRIGHT", "Повышенная яркость мира", 3, mx, my);
            toggle(g, x, y, 160 - scrollOffset, "PLAYER ESP", "Подсветка других игроков", 4, mx, my);
            toggle(g, x, y, 204 - scrollOffset, "HAND AURA", "Частицы вокруг руки", 5, mx, my);
            toggle(g, x, y, 248 - scrollOffset, "PARTICLES", "Космические частицы", 6, mx, my);
            toggle(g, x, y, 292 - scrollOffset, "HIT EFFECTS", "Звук и искры при ударе существа", 10, mx, my);
            toggle(g, x, y, 336 - scrollOffset, "MENU SOUNDS", "Звук нажатия кнопок меню", 9, mx, my);
        } else {
            g.drawString(font, "НАСТРОЙКА ПОЛОЖЕНИЯ ПРЕДМЕТА", x + 25, y + 96, 0xFFC9FFD8);
            handControl(g, x, y, 116 - scrollOffset, "СМЕЩЕНИЕ X", AngelClient.CONFIG.handX, mx, my);
            handControl(g, x, y, 151 - scrollOffset, "СМЕЩЕНИЕ Y", AngelClient.CONFIG.handY, mx, my);
            handControl(g, x, y, 186 - scrollOffset, "СМЕЩЕНИЕ Z", AngelClient.CONFIG.handZ, mx, my);
            handControl(g, x, y, 221 - scrollOffset, "ПОВОРОТ", AngelClient.CONFIG.handRotation, mx, my);
            handControl(g, x, y, 256 - scrollOffset, "МАСШТАБ", AngelClient.CONFIG.itemScale, mx, my);
            pill(g, x + 25, y + 307 - scrollOffset, 220, 29, "ВЕРТИКАЛЬНО  0°", AngelClient.CONFIG.handRotation < 45, mx, my);
            pill(g, x + 275, y + 307 - scrollOffset, 220, 29, "ГОРИЗОНТАЛЬНО  90°", AngelClient.CONFIG.handRotation >= 45, mx, my);
            g.drawCenteredString(font, "Поворот вокруг точки хвата предмета", width / 2, y + 354 - scrollOffset, 0xFF91B99B);
        }
        rounded(g, x + 20, y + 378, x + 500, y + 379, 0x55408050, 1);
        g.drawCenteredString(font, "RIGHT SHIFT  •  ЗАКРЫТЬ МЕНЮ", width / 2, y + 390, 0xFF82A88D);
        super.render(g, mx, my, delta);
    }

    private void renderCosmicBackdrop(GuiGraphics g, long time) {
        g.fill(0, 0, width, height, 0xE9040B07);
        for (int i = 0; i < 96; i++) {
            double phase = i * 2.399963229728653;
            int baseX = Math.floorMod(i * 97 + 31, Math.max(1, width));
            int baseY = Math.floorMod(i * 53 + 17, Math.max(1, height));
            int drift = (int) (Math.sin(time / 1500.0 + phase) * 6.0);
            int twinkle = (int) (Math.sin(time / 420.0 + phase) * 35.0);
            int blue = Math.max(100, Math.min(255, 190 + twinkle));
            int color = (0xA0 << 24) | (Math.max(120, blue - 25) << 16) | (Math.min(255, blue) << 8) | 255;
            int px = Math.floorMod(baseX + drift, Math.max(1, width));
            int py = Math.floorMod(baseY - drift, Math.max(1, height));
            g.fill(px, py, px + (i % 9 == 0 ? 2 : 1), py + (i % 9 == 0 ? 2 : 1), color);
        }
        int glowX = (int) (width * 0.5 + Math.sin(time / 2600.0) * width * 0.12);
        g.fill(glowX - 1, 0, glowX + 1, height, 0x123F73C9);
        float appear = Math.min(1.0F, (time - openedAt) / 220.0F);
        if (appear < 1.0F) g.fill(0, 0, width, height, ((int)((1.0F-appear)*35) << 24));
    }

    private void rounded(GuiGraphics g, int x1, int y1, int x2, int y2, int color, int radius) {
        int r = Math.max(1, Math.min(radius, Math.min((x2-x1)/2, (y2-y1)/2)));
        for (int row = 0; row < y2-y1; row++) {
            int inset = 0;
            if (row < r) inset = (int)Math.ceil(r - Math.sqrt(Math.max(0, r*r - (r-row)*(r-row))));
            else if (row >= y2-y1-r) {
                int dy = row - (y2-y1-r-1);
                inset = (int)Math.ceil(r - Math.sqrt(Math.max(0, r*r - (r-dy)*(r-dy))));
            }
            g.fill(x1+inset, y1+row, x2-inset, y1+row+1, color);
        }
    }

    private void pill(GuiGraphics g, int x, int y, int w, int h, String label, boolean active, int mx, int my) {
        boolean hover = mx >= x && mx <= x+w && my >= y && my <= y+h;
        rounded(g, x, y, x+w, y+h, active ? 0xFF168A3D : hover ? 0xFF174A2B : CARD, h/2);
        if (active) rounded(g, x+5, y+3, x+w-5, y+5, CYAN, 1);
        g.drawCenteredString(font, label, x+w/2, y+(h-font.lineHeight)/2, TEXT);
    }

    private void handControl(GuiGraphics g, int x, int y, int rowY, String label, float value, int mx, int my) {
        rounded(g, x+24, y+rowY, x+496, y+rowY+27, CARD, 13);
        g.drawString(font, label, x+36, y+rowY+9, TEXT);
        pill(g, x+326, y+rowY+3, 25, 21, "−", false, mx, my);
        g.drawCenteredString(font, String.format(java.util.Locale.ROOT, "%.2f", value), x+404, y+rowY+9, 0xFFC9FFD8);
        pill(g, x+459, y+rowY+3, 25, 21, "+", true, mx, my);
    }

    private void toggle(GuiGraphics g, int x, int y, int rowY, String title, String subtitle, int id, int mx, int my) {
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
            case 9 -> AngelClient.CONFIG.menuSounds;
            case 10 -> AngelClient.CONFIG.hitEffects;
            default -> false;
        };
        rounded(g, x+24, y+rowY, x+496, y+rowY+38, CARD, 13);
        g.drawString(font, title, x+37, y+rowY+6, TEXT);
        g.drawString(font, subtitle, x+37, y+rowY+21, 0xFF91B99B);
        pill(g, x+426, y+rowY+7, 58, 24, on ? "ON" : "OFF", on, mx, my);
    }

    @Override
    public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        double mx = event.x(), my = event.y();
        int x = width / 2 - 260, y = height / 2 - 205;
        if (event.button() == 0) {
            if (my >= y+52 && my <= y+81) {
                if (mx >= x+20 && mx <= x+168) page = 0;
                else if (mx >= x+186 && mx <= x+334) page = 1;
                else if (mx >= x+352 && mx <= x+500) page = 2;
                else return super.mouseClicked(event, doubleClick);
                scrollOffset = 0;
                clickSound(); return true;
            }
            if (page == 0 || page == 1) {
                int[] rows = page == 0 ? new int[]{116,160,204,248,292} : new int[]{116,160,204,248,292,336};
                int[] ids = page == 0 ? new int[]{0,1,2,8,7} : new int[]{3,4,5,6,10,9};
                for (int i=0;i<rows.length;i++) if (mx>=x+24 && mx<=x+496 && my>=y+rows[i]-scrollOffset && my<=y+rows[i]-scrollOffset+38) {
                    switch (ids[i]) {
                        case 0 -> AngelClient.CONFIG.hud = !AngelClient.CONFIG.hud;
                        case 1 -> AngelClient.CONFIG.armorHud = !AngelClient.CONFIG.armorHud;
                        case 2 -> AngelClient.CONFIG.coordinates = !AngelClient.CONFIG.coordinates;
                        case 8 -> AngelClient.CONFIG.fps = !AngelClient.CONFIG.fps;
                        case 3 -> AngelClient.CONFIG.fullbright = !AngelClient.CONFIG.fullbright;
                        case 4 -> AngelClient.CONFIG.playerEsp = !AngelClient.CONFIG.playerEsp;
                        case 5 -> AngelClient.CONFIG.handAura = !AngelClient.CONFIG.handAura;
                        case 6 -> AngelClient.CONFIG.particles = !AngelClient.CONFIG.particles;
                        case 7 -> AngelClient.CONFIG.targetHud = !AngelClient.CONFIG.targetHud;
                        case 9 -> AngelClient.CONFIG.menuSounds = !AngelClient.CONFIG.menuSounds;
                        case 10 -> AngelClient.CONFIG.hitEffects = !AngelClient.CONFIG.hitEffects;
                    }
                    AngelClient.CONFIG.save(); clickSound(); return true;
                }
            } else if (page == 2) {
                if (my>=y+307-scrollOffset && my<=y+336-scrollOffset) {
                    if (mx>=x+25 && mx<=x+245) AngelClient.CONFIG.handRotation=0.0F;
                    else if (mx>=x+275 && mx<=x+495) AngelClient.CONFIG.handRotation=90.0F;
                    else return super.mouseClicked(event,doubleClick);
                    AngelClient.CONFIG.save(); clickSound(); return true;
                }
                int[] rows={116,151,186,221,256};
                for(int i=0;i<rows.length;i++) if(my>=y+rows[i]-scrollOffset && my<=y+rows[i]-scrollOffset+27) {
                    float direction = mx>=x+459 && mx<=x+484 ? 1.0F : mx>=x+326 && mx<=x+351 ? -1.0F : 0.0F;
                    if(direction==0.0F) return super.mouseClicked(event,doubleClick);
                    float step=i==3?5.0F:0.05F, min=i==4?0.1F:i==3?-90.0F:-2.0F, max=i==4?2.0F:i==3?90.0F:2.0F;
                    float value=switch(i){case 0->AngelClient.CONFIG.handX;case 1->AngelClient.CONFIG.handY;case 2->AngelClient.CONFIG.handZ;case 3->AngelClient.CONFIG.handRotation;default->AngelClient.CONFIG.itemScale;};
                    value=clamp(value+direction*step,min,max);
                    switch(i){case 0->AngelClient.CONFIG.handX=value;case 1->AngelClient.CONFIG.handY=value;case 2->AngelClient.CONFIG.handZ=value;case 3->AngelClient.CONFIG.handRotation=value;case 4->AngelClient.CONFIG.itemScale=value;}
                    AngelClient.CONFIG.save(); clickSound(); return true;
                }
            }
        }
        return super.mouseClicked(event, doubleClick);
    }

    @Override
    public boolean mouseScrolled(double mouseX, double mouseY, double horizontalAmount, double verticalAmount) {
        int x = width / 2 - 260, y = height / 2 - 205;
        if (mouseX < x + 12 || mouseX > x + 508 || mouseY < y + 104 || mouseY > y + 330)
            return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
        int maxScroll = page == 1 ? 44 : page == 2 ? 24 : 0;
        int next = Math.max(0, Math.min(maxScroll, scrollOffset - (int)Math.signum(verticalAmount) * 18));
        if (next != scrollOffset) { scrollOffset = next; return true; }
        return super.mouseScrolled(mouseX, mouseY, horizontalAmount, verticalAmount);
    }

    private float clamp(float value,float min,float max){return Math.max(min,Math.min(max,value));}
    @Override public boolean isPauseScreen(){return false;}
}