package dev.angelclient;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.Minecraft;
import net.minecraft.client.KeyMapping;
import com.mojang.blaze3d.platform.InputConstants;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;


public final class AngelClient implements ClientModInitializer {
    public static AngelConfig CONFIG;
    private static KeyMapping menuKey;
    private static double normalGamma = 1.0;
    private static boolean gammaCaptured = false;

    @Override public void onInitializeClient() {
        CONFIG = AngelConfig.load();
        KeyMapping.Category category = KeyMapping.Category.register(Identifier.fromNamespaceAndPath("angelclient", "main"));
        menuKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.angelclient.menu", InputConstants.Type.KEYSYM,  InputConstants.KEY_RSHIFT, category));
        HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT,
                Identifier.fromNamespaceAndPath("angelclient", "cosmic_hud"), AngelHud::render);

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menuKey.consumeClick()) {
                if (client.screen instanceof AngelMenu) client.setScreen(null);
                else client.setScreen(new AngelMenu());
            }
            if (!gammaCaptured) {
                normalGamma = client.options.gamma().get();
                gammaCaptured = true;
            }
            client.options.gamma().set(CONFIG.fullbright ? 16.0 : normalGamma);
            if (client.level == null || client.player == null) return;

            if (CONFIG.playerEsp) {
                for (var other : client.level.players()) {
                    if (other != client.player) other.setGlowingTag(true);
                }
            } else {
                for (var other : client.level.players()) {
                    if (other != client.player) other.setGlowingTag(false);
                }
            }

            if (CONFIG.handAura && CONFIG.particles && client.player.tickCount % 2 == 0) {
                var p = client.player;
                double yaw = Math.toRadians(p.getYRot());
                // Approximate the right-hand position in world space: forward + right of the player.
                double forwardX = -Math.sin(yaw), forwardZ = Math.cos(yaw);
                double rightX = Math.cos(yaw), rightZ = Math.sin(yaw);
                double centerX = p.getX() + forwardX * 0.30 + rightX * 0.34;
                double centerY = p.getY() + p.getBbHeight() * 0.58;
                double centerZ = p.getZ() + forwardZ * 0.30 + rightZ * 0.34;
                double angle = p.tickCount * 0.38;
                double radius = 0.16;
                client.level.addParticle(ParticleTypes.END_ROD,
                        centerX + Math.cos(angle) * radius,
                        centerY + Math.sin(angle * 1.4) * 0.12,
                        centerZ + Math.sin(angle) * radius,
                        0, 0.012, 0);
                if (p.tickCount % 4 == 0) {
                    client.level.addParticle(ParticleTypes.SOUL_FIRE_FLAME,
                            centerX, centerY, centerZ, 0, 0.008, 0);
                }
            }
        });
    }
}
