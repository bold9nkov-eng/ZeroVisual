package ru.zero.ui.gui;

import java.util.ArrayList;
import java.util.List;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Text;
import ru.zero.Zero;
import ru.zero.module.api.Category;
import ru.zero.module.api.Module;
import ru.zero.module.api.setting.Setting;
import ru.zero.module.api.setting.impl.BooleanSetting;
import ru.zero.module.api.setting.impl.ModeSetting;
import ru.zero.module.api.setting.impl.SliderSetting;

/**
 * Emergency vanilla-DrawContext menu.
 *
 * This screen intentionally avoids Renderer2D, LWJGL custom buffers, shaders,
 * blur and the experimental glass pipeline. It remains usable when the custom
 * renderer is disabled or unavailable on a graphics driver.
 */
public final class SafeGuiRenderer {
    private static Category category = Category.Visuals;
    private static Module selected;
    private static int moduleScroll;
    private static int settingScroll;

    private static final int PANEL_W = 760;
    private static final int PANEL_H = 420;
    private static final int HEADER_H = 42;
    private static final int CONTENT_TOP = 54;
    private static final int ROW_H = 29;

    private SafeGuiRenderer() {}

    public static void render(DrawContext ctx, int mouseX, int mouseY) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || Zero.get == null || Zero.get.manager == null) return;

        int w = Math.min(PANEL_W, Math.max(320, mc.getWindow().getScaledWidth() - 20));
        int h = Math.min(PANEL_H, Math.max(220, mc.getWindow().getScaledHeight() - 20));
        int x = (mc.getWindow().getScaledWidth() - w) / 2;
        int y = (mc.getWindow().getScaledHeight() - h) / 2;
        int sidebarW = Math.max(104, Math.min(142, w / 5));
        int listW = Math.max(150, Math.min(220, w / 3));
        int contentY = y + CONTENT_TOP;
        int bottom = y + h - 12;

        // Vanilla-only surfaces: no custom shader, framebuffer or GL allocation.
        ctx.fill(0, 0, mc.getWindow().getScaledWidth(), mc.getWindow().getScaledHeight(), 0x9905000D);
        ctx.fill(x, y, x + w, y + h, 0xF20D0A14);
        ctx.fill(x, y, x + w, y + HEADER_H, 0xFF171020);
        ctx.fill(x, y + HEADER_H, x + w, y + HEADER_H + 1, 0xFF7540B8);
        ctx.fill(x + sidebarW, y + HEADER_H, x + sidebarW + 1, y + h, 0xFF30233B);
        ctx.fill(x + sidebarW + listW, y + HEADER_H, x + sidebarW + listW + 1, y + h, 0xFF30233B);

        ctx.drawTextWithShadow(mc.textRenderer, Text.literal("ZERO").styled(s -> s.withBold(true)), x + 16, y + 12, 0xFFE7D7FF);
        ctx.drawTextWithShadow(mc.textRenderer, Text.literal("VISUAL CLIENT  •  1.21.11"), x + 75, y + 14, 0xFFB8A8C8);
        ctx.drawTextWithShadow(mc.textRenderer, Text.literal("RIGHT SHIFT  /  ESC"), x + w - 142, y + 14, 0xFF9E8CAB);

        // Categories
        ctx.drawTextWithShadow(mc.textRenderer, Text.literal("РАЗДЕЛЫ"), x + 12, y + 52, 0xFFBFA9D9);
        Category[] categories = Category.values();
        int cy = contentY + 17;
        for (Category c : categories) {
            int rowY = cy;
            boolean active = c == category;
            int bx = x + 8, ex = x + sidebarW - 8;
            if (active) ctx.fill(bx, rowY - 5, ex, rowY + 20, 0xFF39234F);
            else if (inside(mouseX, mouseY, bx, rowY - 5, ex, rowY + 20)) ctx.fill(bx, rowY - 5, ex, rowY + 20, 0xFF21182B);
            ctx.drawTextWithShadow(mc.textRenderer, Text.literal(c.getName()), bx + 8, rowY + 2, active ? 0xFFE9D5FF : 0xFFC2B6CC);
            int count = Zero.get.manager.getType(c).size();
            String n = Integer.toString(count);
            ctx.drawTextWithShadow(mc.textRenderer, Text.literal(n), ex - mc.textRenderer.getWidth(n) - 7, rowY + 2, 0xFF8E7F9D);
            cy += 29;
        }

        // Module list
        int listX = x + sidebarW + 10;
        int listRight = x + sidebarW + listW - 10;
        ctx.drawTextWithShadow(mc.textRenderer, Text.literal(category.getName().toUpperCase()), listX, y + 52, 0xFFBFA9D9);
        List<Module> modules = Zero.get.manager.getType(category);
        if (selected == null || selected.category != category || !modules.contains(selected)) {
            selected = modules.isEmpty() ? null : modules.get(0);
        }
        int visibleModuleRows = Math.max(1, (bottom - contentY - 12) / ROW_H);
        moduleScroll = clamp(moduleScroll, 0, Math.max(0, modules.size() - visibleModuleRows));
        for (int i = moduleScroll; i < modules.size() && i < moduleScroll + visibleModuleRows; i++) {
            Module m = modules.get(i);
            int rowY = contentY + 15 + (i - moduleScroll) * ROW_H;
            boolean isSelected = m == selected;
            if (isSelected) ctx.fill(listX - 5, rowY - 5, listRight, rowY + 22, 0xFF2D203A);
            else if (inside(mouseX, mouseY, listX - 5, rowY - 5, listRight, rowY + 22)) ctx.fill(listX - 5, rowY - 5, listRight, rowY + 22, 0xFF1E1727);
            ctx.drawTextWithShadow(mc.textRenderer, Text.literal(trim(m.getDisplayName(), 20)), listX + 2, rowY + 2, m.enable ? 0xFFE6D2FF : 0xFFD0C8D7);
            int tx = listRight - 38;
            int color = m.enable ? 0xFF7545A8 : 0xFF514A58;
            ctx.fill(tx, rowY + 1, tx + 31, rowY + 17, color);
            ctx.fill(tx + (m.enable ? 17 : 2), rowY + 3, tx + (m.enable ? 29 : 14), rowY + 15, 0xFFF2E9FA);
        }

        // Selected module description and settings
        int settingsX = x + sidebarW + listW + 12;
        int settingsRight = x + w - 12;
        if (selected != null) {
            ctx.drawTextWithShadow(mc.textRenderer, Text.literal(selected.getDisplayName()), settingsX, y + 52, 0xFFE6D2FF);
            String description = selected.description == null ? "" : selected.description;
            ctx.drawTextWithShadow(mc.textRenderer, Text.literal(trim(description, Math.max(12, (settingsRight - settingsX) / 6))), settingsX, y + 68, 0xFF9F91AA);
            ctx.drawTextWithShadow(mc.textRenderer, Text.literal(selected.enable ? "ВКЛЮЧЕНО" : "ВЫКЛЮЧЕНО"), settingsRight - 74, y + 52, selected.enable ? 0xFF9FE0B0 : 0xFFB8A9BE);

            List<Setting> settings = selected.getSettingsForGUI();
            int settingTop = contentY + 28;
            int visibleSettings = Math.max(1, (bottom - settingTop - 4) / ROW_H);
            settingScroll = clamp(settingScroll, 0, Math.max(0, settings.size() - visibleSettings));
            for (int i = settingScroll; i < settings.size() && i < settingScroll + visibleSettings; i++) {
                Setting s = settings.get(i);
                int rowY = settingTop + (i - settingScroll) * ROW_H;
                if (inside(mouseX, mouseY, settingsX - 4, rowY - 5, settingsRight, rowY + 22)) {
                    ctx.fill(settingsX - 4, rowY - 5, settingsRight, rowY + 22, 0xFF21182B);
                }
                ctx.drawTextWithShadow(mc.textRenderer, Text.literal(trim(s.name, 26)), settingsX, rowY + 2, 0xFFD4C9DE);
                if (s instanceof BooleanSetting b) {
                    String value = b.get() ? "ON" : "OFF";
                    ctx.drawTextWithShadow(mc.textRenderer, Text.literal(value), settingsRight - 36, rowY + 2, b.get() ? 0xFF9FE0B0 : 0xFFB8A9BE);
                } else if (s instanceof ModeSetting mode) {
                    String value = mode.currentMode;
                    ctx.drawTextWithShadow(mc.textRenderer, Text.literal("‹ " + trim(value, 12) + " ›"), settingsRight - 100, rowY + 2, 0xFFD7B7FF);
                } else if (s instanceof SliderSetting slider) {
                    String value = String.format(java.util.Locale.ROOT, "%.2f", slider.current);
                    ctx.drawTextWithShadow(mc.textRenderer, Text.literal("−   " + value + "   +"), settingsRight - 104, rowY + 2, 0xFFD7B7FF);
                } else {
                    ctx.drawTextWithShadow(mc.textRenderer, Text.literal("···"), settingsRight - 25, rowY + 2, 0xFF9F91AA);
                }
            }
            ctx.drawTextWithShadow(mc.textRenderer, Text.literal("Нажми на переключатель модуля • настройки справа"), settingsX, bottom - 2, 0xFF82758D);
        } else {
            ctx.drawTextWithShadow(mc.textRenderer, Text.literal("В этом разделе пока нет модулей"), settingsX, contentY + 20, 0xFFB8A8C8);
        }

        ctx.drawTextWithShadow(mc.textRenderer, Text.literal("Тёмно-фиолетовая тема  •  Настройки сохраняются автоматически"), x + 14, y + h - 13, 0xFF796D83);
    }

    public static boolean mouseClicked(double mouseX, double mouseY, int button, int screenWidth, int screenHeight) {
        if (button != 0 || Zero.get == null || Zero.get.manager == null) return false;
        int w = Math.min(PANEL_W, Math.max(320, screenWidth - 20));
        int h = Math.min(PANEL_H, Math.max(220, screenHeight - 20));
        int x = (screenWidth - w) / 2;
        int y = (screenHeight - h) / 2;
        int sidebarW = Math.max(104, Math.min(142, w / 5));
        int listW = Math.max(150, Math.min(220, w / 3));
        int contentY = y + CONTENT_TOP;
        int bottom = y + h - 12;

        int cy = contentY + 17;
        for (Category c : Category.values()) {
            if (inside(mouseX, mouseY, x + 8, cy - 5, x + sidebarW - 8, cy + 20)) {
                category = c;
                moduleScroll = 0;
                settingScroll = 0;
                List<Module> found = Zero.get.manager.getType(c);
                selected = found.isEmpty() ? null : found.get(0);
                return true;
            }
            cy += 29;
        }

        int listX = x + sidebarW + 10;
        int listRight = x + sidebarW + listW - 10;
        List<Module> modules = Zero.get.manager.getType(category);
        int visibleModuleRows = Math.max(1, (bottom - contentY - 12) / ROW_H);
        for (int i = moduleScroll; i < modules.size() && i < moduleScroll + visibleModuleRows; i++) {
            int rowY = contentY + 15 + (i - moduleScroll) * ROW_H;
            if (inside(mouseX, mouseY, listX - 5, rowY - 5, listRight, rowY + 22)) {
                Module m = modules.get(i);
                selected = m;
                settingScroll = 0;
                if (mouseX >= listRight - 43) m.toggle();
                return true;
            }
        }

        int settingsX = x + sidebarW + listW + 12;
        int settingsRight = x + w - 12;
        if (selected != null) {
            List<Setting> settings = selected.getSettingsForGUI();
            int settingTop = contentY + 28;
            int visibleSettings = Math.max(1, (bottom - settingTop - 4) / ROW_H);
            for (int i = settingScroll; i < settings.size() && i < settingScroll + visibleSettings; i++) {
                Setting s = settings.get(i);
                int rowY = settingTop + (i - settingScroll) * ROW_H;
                if (!inside(mouseX, mouseY, settingsX - 4, rowY - 5, settingsRight, rowY + 22)) continue;
                if (s instanceof BooleanSetting b) {
                    b.set(!b.get());
                    save();
                } else if (s instanceof ModeSetting mode) {
                    int index = mode.modes.indexOf(mode.currentMode);
                    mode.currentMode = mode.modes.get((index + 1) % mode.modes.size());
                    save();
                } else if (s instanceof SliderSetting slider) {
                    float step = slider.increment > 0 ? slider.increment : 0.1F;
                    if (mouseX < settingsRight - 65) slider.current = Math.max(slider.minimum, slider.current - step);
                    else slider.current = Math.min(slider.maximum, slider.current + step);
                    save();
                }
                return true;
            }
        }
        return false;
    }

    public static boolean mouseScrolled(double amount) {
        if (amount == 0) return false;
        moduleScroll = Math.max(0, moduleScroll - (int)Math.signum(amount) * 2);
        settingScroll = Math.max(0, settingScroll - (int)Math.signum(amount) * 2);
        return true;
    }

    public static boolean keyPressed(int key) {
        if (key == 256) {
            MinecraftClient.getInstance().setScreen(null);
            return true;
        }
        return false;
    }

    private static void save() {
        if (Zero.get != null && Zero.get.configManager != null) Zero.get.configManager.autoSave();
    }

    private static boolean inside(double px, double py, int x1, int y1, int x2, int y2) {
        return px >= x1 && px <= x2 && py >= y1 && py <= y2;
    }

    private static int clamp(int value, int min, int max) {
        return Math.max(min, Math.min(max, value));
    }

    private static String trim(String value, int max) {
        if (value == null) return "";
        if (value.length() <= max) return value;
        return value.substring(0, Math.max(0, max - 1)) + "…";
    }
}
