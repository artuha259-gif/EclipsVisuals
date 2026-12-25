package dev.eclips;

import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import org.lwjgl.glfw.GLFW;

/** Left click: toggle. Right click: settings. Drag the title bar or HUD elements to move them. */
public class ClickScreen extends Screen {
    private static final int W = 360, H = 240;
    private static final String[] ICONS = {"▣", "✦", "☀", "➶", "✋", "⚒", "⚙"};
    private static int wx = -1, wy, category;
    private final long opened = System.currentTimeMillis();
    private String search = "";
    private Module expanded, dragHud;
    private Module.Setting slider;
    private boolean dragWindow;
    private int scroll;
    private double dx, dy;

    public ClickScreen() { super(Text.literal("ECLIPS VISUALS")); }

    @Override protected void init() {
        if (wx < 0) { wx = (width - W) / 2; wy = (height - H) / 2; }
        wx = Math.max(0, Math.min(wx, width - W));
        wy = Math.max(0, Math.min(wy, height - H));
    }

    private boolean visible(Module m) {
        return search.isEmpty() ? m.category.equals(Module.CATEGORIES[category])
                : m.name.toLowerCase().contains(search.toLowerCase());
    }

    @Override public void render(DrawContext c, int mx, int my, float delta) {
        float t = Math.min(1, (System.currentTimeMillis() - opened) * Module.THEME.f("AnimSpeed") / 220f);
        float ease = 1 - (1 - t) * (1 - t) * (1 - t);
        int accent = Module.THEME.color(), alpha = (int) (Module.THEME.f("Alpha") * ease * 255) << 24;
        c.fill(0, 0, width, height, (int) (ease * 90) << 24);
        c.getMatrices().push();
        c.getMatrices().translate(0, (1 - ease) * 20, 0);
        Hud.rounded(c, wx - 1, wy - 1, W + 2, H + 2, 11, 0x50000000 | accent & 0xFFFFFF);
        Hud.rounded(c, wx, wy, W, H, 10, alpha | 0x0A0D1A);
        c.drawTextWithShadow(textRenderer, "ECLIPS VISUALS", wx + 12, wy + 10, accent);
        Hud.rounded(c, wx + 200, wy + 5, 150, 18, 6, 0x60202848);
        c.drawTextWithShadow(textRenderer, search.isEmpty() ? "Search..." : search + "_", wx + 207, wy + 10, 0xFFB8C0E0);
        for (int i = 0; i < Module.CATEGORIES.length; i++) {
            if (i == category && search.isEmpty()) Hud.rounded(c, wx + 6, wy + 32 + i * 24, 84, 20, 6, 0x70000000 | accent & 0xFFFFFF);
            c.drawTextWithShadow(textRenderer, ICONS[i] + " " + Module.CATEGORIES[i], wx + 12, wy + 38 + i * 24, 0xFFE8ECFF);
        }
        c.drawTextWithShadow(textRenderer, "↺ Reset", wx + 12, wy + H - 18, 0xFFFF8090);

        c.enableScissor(wx + 96, wy + 30, wx + W - 6, wy + H - 6);
        int y = wy + 32 - scroll;
        for (Module m : Module.ALL) {
            if (!visible(m)) continue;
            Hud.rounded(c, wx + 98, y, 252, 20, 6, 0x60202848);
            c.drawTextWithShadow(textRenderer, m.name, wx + 106, y + 6, 0xFFFFFFFF);
            Hud.rounded(c, wx + 320, y + 5, 22, 10, 5, m.enabled ? accent : 0xFF404660);
            Hud.rounded(c, wx + (m.enabled ? 333 : 321), y + 6, 8, 8, 4, 0xFFFFFFFF);
            y += 23;
            if (m != expanded) continue;
            for (Module.Setting s : m.settings.values()) {
                String value = s.whole ? Integer.toString((int) s.value) : String.format("%.2f", s.value);
                c.drawTextWithShadow(textRenderer, s.name + ": " + value, wx + 108, y + 3, 0xFFB8C0E0);
                c.fill(wx + 220, y + 6, wx + 340, y + 8, 0xFF303858);
                int fill = (int) (120 * (s.value - s.min) / (s.max - s.min));
                c.fill(wx + 220, y + 6, wx + 220 + fill, y + 8, accent);
                Hud.rounded(c, wx + 217 + fill, y + 4, 6, 6, 3, 0xFFFFFFFF);
                y += 15;
            }
        }
        c.disableScissor();
        c.getMatrices().pop();
    }

    private void slide(double mx) { slider.set((float) (slider.min + (mx - wx - 220) / 120 * (slider.max - slider.min))); }

    private boolean overHud(Module m, double mx, double my) {
        double x = m.f("X") * width, y = m.f("Y") * height;
        if (m == Module.ISLAND) return Math.abs(mx - x) < 90 && my >= y && my < y + 40 * m.f("Scale");
        return mx >= x && mx < x + 132 && my >= y && my < y + 58;
    }

    @Override public boolean mouseClicked(double mx, double my, int button) {
        boolean inside = mx >= wx && mx < wx + W && my >= wy && my < wy + H;
        if (!inside) {
            for (Module m : new Module[]{Module.ISLAND, Module.FPS})
                if (m.enabled && overHud(m, mx, my)) { dragHud = m; dx = mx - m.f("X") * width; dy = my - m.f("Y") * height; }
            return true;
        }
        if (my < wy + 28) { dragWindow = true; dx = mx - wx; dy = my - wy; return true; }
        if (mx < wx + 94) {
            int i = (int) ((my - wy - 32) / 24);
            if (my >= wy + H - 24) Config.reset();
            else if (i >= 0 && i < Module.CATEGORIES.length) { category = i; search = ""; scroll = 0; }
            return true;
        }
        int y = wy + 32 - scroll;
        for (Module m : Module.ALL) {
            if (!visible(m)) continue;
            if (my >= y && my < y + 20) {
                if (button == 1) expanded = expanded == m ? null : m;
                else if (m != Module.THEME) m.enabled = !m.enabled;
                return true;
            }
            y += 23;
            if (m != expanded) continue;
            for (Module.Setting s : m.settings.values()) {
                if (my >= y && my < y + 15 && mx >= wx + 214) { slider = s; slide(mx); return true; }
                y += 15;
            }
        }
        return true;
    }

    @Override public boolean mouseDragged(double mx, double my, int button, double a, double b) {
        if (slider != null) slide(mx);
        if (dragWindow) { wx = (int) (mx - dx); wy = (int) (my - dy); init(); }
        if (dragHud != null) {
            dragHud.settings.get("X").set((float) ((mx - dx) / width));
            dragHud.settings.get("Y").set((float) ((my - dy) / height));
        }
        return true;
    }

    @Override public boolean mouseReleased(double mx, double my, int button) {
        slider = null; dragWindow = false; dragHud = null; return true;
    }

    @Override public boolean mouseScrolled(double mx, double my, double h, double v) {
        scroll = Math.max(0, Math.min(scroll - (int) (v * 15), 200)); return true;
    }

    @Override public boolean keyPressed(int key, int scan, int mods) {
        if (key == GLFW.GLFW_KEY_RIGHT_SHIFT) { close(); return true; }
        if (key == GLFW.GLFW_KEY_BACKSPACE && !search.isEmpty()) { search = search.substring(0, search.length() - 1); return true; }
        return super.keyPressed(key, scan, mods);
    }

    @Override public boolean charTyped(char ch, int mods) {
        if (search.length() < 20) { search += ch; scroll = 0; }
        return true;
    }

    @Override public void removed() { Config.save(); }
    @Override public boolean shouldPause() { return false; }
}
