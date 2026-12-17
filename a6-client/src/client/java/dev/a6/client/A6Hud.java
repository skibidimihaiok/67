package dev.a6.client;

import com.mojang.blaze3d.platform.InputConstants;
import net.minecraft.client.Minecraft;
import net.minecraft.client.gui.GuiGraphics;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import org.lwjgl.glfw.GLFW;

public final class A6Hud {
    private static final int PANEL = 0xC9100B0D, EDGE = 0xFF651923;
    private static final int RED = 0xFFFF354B, WHITE = 0xFFF4EDEF, MUTED = 0xFFB89DA2;

    public static void render(GuiGraphics g, net.minecraft.client.DeltaTracker tickCounter) {
        Minecraft mc = Minecraft.getInstance();
        if (mc.player == null || mc.level == null) return;
        int h = mc.getWindow().getGuiScaledHeight();

        if (A6Config.hud) {
            panel(g, 10, 10, 116, 42);
            g.fill(10, 10, 13, 52, RED);
            g.drawString(mc.font, "a6", 20, 17, RED, false);
            g.drawString(mc.font, "VISUAL CLIENT", 41, 18, MUTED, false);
            g.drawString(mc.font, "FPS", 20, 35, MUTED, false);
            g.drawString(mc.font, Integer.toString(mc.getFps()), 49, 35, WHITE, false);
            g.drawString(mc.font, "ONLINE", 83, 35, 0xFF71E0A1, false);
        }
        if (A6Config.coordinates) {
            String xyz = String.format("X %.1f  Y %.1f  Z %.1f", mc.player.getX(), mc.player.getY(), mc.player.getZ());
            panel(g, 10, h - 24, 158, 16);
            g.drawString(mc.font, xyz, 16, h - 19, WHITE, false);
        }
        if (A6Config.keystrokes) {
            int x = mc.getWindow().getGuiScaledWidth() - 82, y = h - 82;
            panel(g, x, y, 72, 72);
            key(g, mc, "W", GLFW.GLFW_KEY_W, x + 25, y + 5, 18, 18);
            key(g, mc, "A", GLFW.GLFW_KEY_A, x + 5, y + 25, 18, 18);
            key(g, mc, "S", GLFW.GLFW_KEY_S, x + 25, y + 25, 18, 18);
            key(g, mc, "D", GLFW.GLFW_KEY_D, x + 45, y + 25, 18, 18);
            key(g, mc, "SPC", GLFW.GLFW_KEY_SPACE, x + 5, y + 48, 62, 18);
        }
        if (A6Config.armor) drawArmor(g, mc);
        if (A6Config.effects && !mc.player.getActiveEffects().isEmpty()) {
            int y = A6Config.hud ? 58 : 10;
            panel(g, 10, y, 112, 20);
            g.drawString(mc.font, "EFFECTS  " + mc.player.getActiveEffects().size() + " ACTIVE", 17, y + 6, WHITE, false);
        }
        if (A6Config.crosshair) {
            int cx = mc.getWindow().getGuiScaledWidth() / 2, cy = h / 2;
            g.fill(cx - 5, cy, cx - 2, cy + 1, RED); g.fill(cx + 2, cy, cx + 5, cy + 1, RED);
            g.fill(cx, cy - 5, cx + 1, cy - 2, RED); g.fill(cx, cy + 2, cx + 1, cy + 5, RED);
        }
    }

    private static void key(GuiGraphics g, Minecraft mc, String label, int key, int x, int y, int w, int h) {
        boolean down = GLFW.glfwGetKey(mc.getWindow().handle(), key) == GLFW.GLFW_PRESS;
        g.fill(x, y, x + w, y + h, down ? 0xFF8F1D2D : 0xFF211317);
        g.fill(x, y, x + w, y + 1, down ? RED : EDGE);
        g.drawCenteredString(mc.font, label, x + w / 2, y + (h - 8) / 2, down ? WHITE : MUTED);
    }

    private static void drawArmor(GuiGraphics g, Minecraft mc) {
        int x = mc.getWindow().getGuiScaledWidth() - 116, y = 10;
        EquipmentSlot[] slots = {EquipmentSlot.HEAD, EquipmentSlot.CHEST, EquipmentSlot.LEGS, EquipmentSlot.FEET};
        panel(g, x, y, 106, 72);
        g.drawString(mc.font, "ARMOR", x + 7, y + 5, RED, false);
        String[] names = {"HELM", "CHEST", "LEGS", "BOOTS"};
        for (int i = 0; i < slots.length; i++) {
            ItemStack stack = mc.player.getItemBySlot(slots[i]);
            String val = stack.isEmpty() ? "--" : stack.isDamageableItem()
                ? Math.max(0, 100 - stack.getDamageValue() * 100 / stack.getMaxDamage()) + "%" : "OK";
            g.drawString(mc.font, names[i], x + 7, y + 19 + i * 12, MUTED, false);
            g.drawString(mc.font, val, x + 68, y + 19 + i * 12, stack.isEmpty() ? MUTED : WHITE, false);
        }
    }

    private static void panel(GuiGraphics g, int x, int y, int w, int h) {
        g.fill(x, y, x + w, y + h, PANEL);
        g.fill(x, y, x + w, y + 1, EDGE); g.fill(x, y + h - 1, x + w, y + h, EDGE);
        g.fill(x, y, x + 1, y + h, EDGE); g.fill(x + w - 1, y, x + w, y + h, EDGE);
    }
}
