package dev.angelclient;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.fabricmc.fabric.api.client.rendering.v1.hud.HudElementRegistry;
import net.fabricmc.fabric.api.client.rendering.v1.hud.VanillaHudElements;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.resources.Identifier;
import org.lwjgl.glfw.GLFW;

public final class AngelClient implements ClientModInitializer {
    public static AngelConfig CONFIG;
    private static KeyMapping menuKey;
    private static double normalGamma = 1.0;
    private static boolean gammaCaptured = false;

    @Override public void onInitializeClient() {
        CONFIG = AngelConfig.load();
        menuKey = KeyBindingHelper.registerKeyBinding(new KeyMapping(
                "key.angelclient.menu", GLFW.GLFW_KEY_RIGHT_SHIFT, KeyMapping.Category.MISC));
        HudElementRegistry.attachElementBefore(VanillaHudElements.CHAT,
                Identifier.fromNamespaceAndPath("angelclient", "cosmic_hud"), AngelHud::render);

        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menuKey.consumeClick()) client.setScreen(client.screen instanceof AngelMenu ? null : new AngelMenu());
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
                double side = p.getBbWidth() * 0.42;
                double x = p.getX() - Math.sin(Math.toRadians(p.getYRot())) * side;
                double z = p.getZ() + Math.cos(Math.toRadians(p.getYRot())) * side;
                double y = p.getY() + p.getBbHeight() * 0.72;
                double a = p.tickCount * 0.32;
                client.level.addParticle(ParticleTypes.END_ROD,
                        x + Math.cos(a)*0.18, y + Math.sin(a)*0.16,
                        z + Math.sin(a)*0.18, 0, 0.015, 0);
            }
        });
    }
}
