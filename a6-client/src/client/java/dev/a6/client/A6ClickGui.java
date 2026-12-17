package dev.a6.client;

import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.client.input.MouseButtonEvent;
import net.minecraft.client.gui.screens.Screen;
import net.minecraft.network.chat.Component;
import java.util.List;
import java.util.function.BooleanSupplier;
import java.util.function.Consumer;

public final class A6ClickGui extends Screen {
    private static final int RED = 0xFFFF354B, MUTED = 0xFFB89DA2;
    private static final int PANEL = 0xF20D090B, EDGE = 0xFF651923;
    private record Module(String name, String description, BooleanSupplier get, Consumer<Boolean> set) {}
    private final List<Module> modules = List.of(
        new Module("HUD", "Client branding and FPS", () -> A6Config.hud, v -> A6Config.hud = v),
        new Module("Coordinates", "Player XYZ position", () -> A6Config.coordinates, v -> A6Config.coordinates = v),
        new Module("Keystrokes", "Live WASD and jump display", () -> A6Config.keystrokes, v -> A6Config.keystrokes = v),
        new Module("Armor", "Armor durability panel", () -> A6Config.armor, v -> A6Config.armor = v),
        new Module("Effects", "Active potion effect count", () -> A6Config.effects, v -> A6Config.effects = v),
        new Module("Crosshair", "Minimal crimson crosshair", () -> A6Config.crosshair, v -> A6Config.crosshair = v)
    );
    private int px, py;
    private final int pw = 330, ph = 284;

    public A6ClickGui() { super(Component.literal("a6 ClickGUI")); }
    @Override protected void init() { px = (width - pw) / 2; py = (height - ph) / 2; }

    @Override public void render(GuiGraphics g, int mx, int my, float delta) {
        g.fill(0, 0, width, height, 0xA9000000);
        g.fill(px, py, px + pw, py + ph, PANEL);
        g.fill(px, py, px + pw, py + 2, RED);
        g.fill(px, py + 2, px + 1, py + ph, EDGE);
        g.fill(px + pw - 1, py + 2, px + pw, py + ph, EDGE);
        g.fill(px, py + ph - 1, px + pw, py + ph, EDGE);
        g.drawString(font, "a6", px + 16, py + 13, RED, false);
        g.drawString(font, "VISUAL CLIENT  /  MODULES", px + 48, py + 15, MUTED, false);
        g.drawString(font, "RIGHT SHIFT  ·  CLOSE", px + pw - 119, py + 15, 0xFF806B70, false);
        g.fill(px + 14, py + 34, px + pw - 14, py + 35, EDGE);

        for (int i = 0; i < modules.size(); i++) {
            Module m = modules.get(i);
            int x = px + 14 + (i % 2) * 157, y = py + 47 + (i / 2) * 61;
            boolean enabled = m.get().getAsBoolean();
            boolean hover = mx >= x && mx <= x + 145 && my >= y && my <= y + 53;
            g.fill(x, y, x + 145, y + 53, hover ? 0xFF241116 : 0xFF171014);
            g.fill(x, y, x + 145, y + 1, enabled ? RED : EDGE);
            g.drawString(font, m.name(), x + 9, y + 9, 0xFFF5EDEF, false);
            g.drawString(font, m.description(), x + 9, y + 23, MUTED, false);
            g.fill(x + 9, y + 39, x + 49, y + 49, enabled ? 0xFF79202E : 0xFF35272B);
            g.drawCenteredString(font, enabled ? "ON" : "OFF", x + 29, y + 40, enabled ? 0xFFFFDDE1 : MUTED);
            g.drawString(font, "CLICK TO TOGGLE", x + 56, y + 41, 0xFF806B70, false);
        }
        g.fill(px + 14, py + ph - 29, px + pw - 14, py + ph - 28, EDGE);
        g.drawString(font, "a6  •  CRIMSON EDITION", px + 16, py + ph - 19, MUTED, false);
        g.drawString(font, "CONFIG AUTO-SAVED", px + pw - 122, py + ph - 19, 0xFF71E0A1, false);
    }

    @Override public boolean mouseClicked(MouseButtonEvent event, boolean doubleClick) {
        if (event.button() != 0) return super.mouseClicked(event, doubleClick);
        double mx = event.x();
        double my = event.y();
        for (int i = 0; i < modules.size(); i++) {
            int x = px + 14 + (i % 2) * 157, y = py + 47 + (i / 2) * 61;
            if (mx >= x && mx <= x + 145 && my >= y && my <= y + 53) {
                Module m = modules.get(i);
                m.set().accept(!m.get().getAsBoolean());
                A6Config.save();
                return true;
            }
        }
        return super.mouseClicked(event, doubleClick);
    }
    @Override public boolean isPauseScreen() { return false; }
}
