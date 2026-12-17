package dev.a6.client;

import net.minecraft.client.Minecraft;
import java.io.InputStream;
import java.io.OutputStream;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Properties;

public final class A6Config {
    public static boolean hud = true, coordinates = true, keystrokes = true;
    public static boolean armor = true, effects = true, crosshair = false;

    private static Path file() {
        return Minecraft.getInstance().gameDirectory.toPath().resolve("config").resolve("a6.properties");
    }

    public static void load() {
        Path path = file();
        if (!Files.exists(path)) return;
        Properties p = new Properties();
        try (InputStream in = Files.newInputStream(path)) {
            p.load(in);
            hud = Boolean.parseBoolean(p.getProperty("hud", "true"));
            coordinates = Boolean.parseBoolean(p.getProperty("coordinates", "true"));
            keystrokes = Boolean.parseBoolean(p.getProperty("keystrokes", "true"));
            armor = Boolean.parseBoolean(p.getProperty("armor", "true"));
            effects = Boolean.parseBoolean(p.getProperty("effects", "true"));
            crosshair = Boolean.parseBoolean(p.getProperty("crosshair", "false"));
        } catch (Exception e) { System.err.println("[a6] Config load failed: " + e.getMessage()); }
    }

    public static void save() {
        Path path = file();
        Properties p = new Properties();
        p.setProperty("hud", Boolean.toString(hud));
        p.setProperty("coordinates", Boolean.toString(coordinates));
        p.setProperty("keystrokes", Boolean.toString(keystrokes));
        p.setProperty("armor", Boolean.toString(armor));
        p.setProperty("effects", Boolean.toString(effects));
        p.setProperty("crosshair", Boolean.toString(crosshair));
        try {
            Files.createDirectories(path.getParent());
            try (OutputStream out = Files.newOutputStream(path)) { p.store(out, "a6 Visual Client"); }
        } catch (Exception e) { System.err.println("[a6] Config save failed: " + e.getMessage()); }
    }
}
