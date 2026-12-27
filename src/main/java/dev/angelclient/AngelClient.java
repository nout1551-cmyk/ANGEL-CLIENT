package dev.angelclient;
import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.event.lifecycle.v1.ClientTickEvents;
import net.fabricmc.fabric.api.client.keybinding.v1.KeyBindingHelper;
import net.minecraft.client.KeyMapping;
import net.minecraft.client.Minecraft;
import net.minecraft.core.particles.ParticleTypes;
import org.lwjgl.glfw.GLFW;
public final class AngelClient implements ClientModInitializer {
    public static AngelConfig CONFIG;
    private static KeyMapping menuKey;
    @Override public void onInitializeClient() {
        CONFIG = AngelConfig.load();
        menuKey = KeyBindingHelper.registerKeyBinding(new KeyMapping("key.angelclient.menu", GLFW.GLFW_KEY_RIGHT_SHIFT, KeyMapping.Category.MISC));
        ClientTickEvents.END_CLIENT_TICK.register(client -> {
            while (menuKey.consumeClick()) client.setScreen(client.screen instanceof AngelMenu ? null : new AngelMenu());
            if (client.player == null || client.level == null) return;
            client.options.gamma().set(CONFIG.fullbright ? 16.0 : 1.0);
            if (CONFIG.handAura && CONFIG.particles && client.player.tickCount % 2 == 0) {
                var p = client.player;
                double side = p.getBbWidth() * 0.42;
                double x = p.getX() - Math.sin(Math.toRadians(p.getYRot())) * side;
                double z = p.getZ() + Math.cos(Math.toRadians(p.getYRot())) * side;
                double y = p.getY() + p.getBbHeight() * 0.72;
                double a = p.tickCount * 0.32;
                client.level.addParticle(ParticleTypes.END_ROD, x + Math.cos(a)*0.18, y + Math.sin(a)*0.16, z + Math.sin(a)*0.18, 0, 0.015, 0);
            }
        });
    }
}
