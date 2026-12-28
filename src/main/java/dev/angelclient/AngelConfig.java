package dev.angelclient;
import com.google.gson.Gson;
import com.google.gson.GsonBuilder;
import net.fabricmc.loader.api.FabricLoader;
import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
public final class AngelConfig {
    private static final Gson GSON = new GsonBuilder().setPrettyPrinting().create();
    private static final Path FILE = FabricLoader.getInstance().getConfigDir().resolve("angelclient.json");
    public boolean hud = true, fullbright = false, handAura = false, playerEsp = false, armorHud = true, coordinates = true, fps = true, particles = true, targetHud = true, cooldownsHud = true;
    public boolean menuSounds = true, hitEffects = true, hitBubble = true, hitSound = true, stretch43 = false;
    public int accentColor = 0xFF48E879, panelColor = 0xFF121F17;
    public float handX = 0, handY = 0, handZ = 0, handRotation = 0, handRotationX = 0, handRotationY = 0, itemScale = 1;
    public float offHandX = 0, offHandY = 0, offHandZ = 0, offHandRotation = 0, offHandRotationX = 0, offHandRotationY = 0, offHandScale = 1;
    public static AngelConfig load() {
        try { if (Files.exists(FILE)) {
            AngelConfig config = GSON.fromJson(Files.readString(FILE), AngelConfig.class);
            return config == null ? new AngelConfig() : config;
        } }
        catch (Exception ignored) { }
        return new AngelConfig();
    }
    public void save() {
        try { Files.createDirectories(FILE.getParent()); Files.writeString(FILE, GSON.toJson(this)); }
        catch (IOException e) { System.err.println("[ANGEL CLIENT] Config save failed: " + e.getMessage()); }
    }
}