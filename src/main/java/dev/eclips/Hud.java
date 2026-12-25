package dev.eclips;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.network.PlayerListEntry;
import net.minecraft.client.render.RenderTickCounter;

public final class Hud {
    private static final int[] history = new int[60];
    private static int head;
    private static long sampled, until;
    private static String note = "";
    private static float width = 120;

    public static void notify(String text) { note = text; until = System.currentTimeMillis() + 2000; }

    public static void rounded(DrawContext c, int x, int y, int w, int h, int r, int color) {
        r = Math.min(r, Math.min(w, h) / 2);
        c.fill(x, y + r, x + w, y + h - r, color);
        for (int i = 0; i < r; i++) {
            int in = r - (int) Math.sqrt(r * r - (r - i - .5) * (r - i - .5));
            c.fill(x + in, y + i, x + w - in, y + i + 1, color);
            c.fill(x + in, y + h - i - 1, x + w - in, y + h - i, color);
        }
    }

    static void render(DrawContext c, RenderTickCounter counter) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.world == null || mc.options.hudHidden) return;
        int sw = c.getScaledWindowWidth(), sh = c.getScaledWindowHeight();
        if (Module.TINT.enabled) c.fill(0, 0, sw, sh, Module.TINT.color());
        if (Module.VIGNETTE.enabled) {
            int edge = (int) (Module.VIGNETTE.f("Alpha") * 200) << 24;
            c.fillGradient(0, 0, sw, sh / 4, edge, 0);
            c.fillGradient(0, sh * 3 / 4, sw, sh, 0, edge);
        }
        if (Module.CROSSHAIR.enabled && mc.options.getPerspective().isFirstPerson()) {
            Module m = Module.CROSSHAIR;
            int x = sw / 2, y = sh / 2, s = m.i("Size"), g = m.i("Gap"), col = m.color();
            c.fill(x - g - s, y, x - g, y + 1, col);
            c.fill(x + g + 1, y, x + g + s + 1, y + 1, col);
            c.fill(x, y - g - s, x + 1, y - g, col);
            c.fill(x, y + g + 1, x + 1, y + g + s + 1, col);
        }
        PlayerListEntry entry = mc.getNetworkHandler() == null ? null : mc.getNetworkHandler().getPlayerListEntry(mc.player.getUuid());
        int ping = entry == null ? 0 : entry.getLatency(), fps = mc.getCurrentFps();
        if (Module.ISLAND.enabled) island(c, mc, sw, sh, fps, ping);
        if (Module.FPS.enabled) graph(c, mc, sw, sh, fps, ping);
    }

    private static void island(DrawContext c, MinecraftClient mc, int sw, int sh, int fps, int ping) {
        Module m = Module.ISLAND;
        var p = mc.player;
        boolean alert = System.currentTimeMillis() < until;
        long t = (mc.world.getTimeOfDay() + 6000) % 24000;
        double speed = Math.hypot(p.getX() - p.prevX, p.getZ() - p.prevZ) * 20;
        String biome = mc.world.getBiome(p.getBlockPos()).getKey().map(k -> k.getValue().getPath()).orElse("?");
        String a = alert ? note : String.format("%d FPS  •  %d ms  •  %02d:%02d", fps, ping, t / 1000, t % 1000 * 60 / 1000);
        String b = String.format("XYZ %d %d %d  •  %.1f b/s  •  %s", p.getBlockX(), p.getBlockY(), p.getBlockZ(), speed, biome);
        long active = Module.ALL.stream().filter(x -> x.enabled).count();
        String d = String.format("HP %.0f  •  Armor %d  •  %d active  •  %s", p.getHealth(), p.getArmor(), active,
                p.getMainHandStack().isEmpty() ? "empty hand" : p.getMainHandStack().getName().getString());
        var tr = mc.textRenderer;
        int target = Math.max(tr.getWidth(a), Math.max(tr.getWidth(b), tr.getWidth(d))) + 24 + (alert ? 20 : 0);
        width += (target - width) * Math.min(1, .15f * Module.THEME.f("AnimSpeed"));
        int w = (int) width, alpha = (int) (m.f("Alpha") * 255) << 24;
        float scale = m.f("Scale");
        c.getMatrices().push();
        c.getMatrices().translate(m.f("X") * sw, m.f("Y") * sh, 0);
        c.getMatrices().scale(scale, scale, 1);
        rounded(c, -w / 2, 0, w, 40, 14, alpha | 0x07080F);
        c.fill(-w / 2 + 14, 0, w / 2 - 14, 1, Module.THEME.color());
        c.drawCenteredTextWithShadow(tr, a, 0, 5, alert ? Module.THEME.color() : 0xFFFFFFFF);
        c.drawCenteredTextWithShadow(tr, b, 0, 17, 0xFFB8C0E0);
        c.drawCenteredTextWithShadow(tr, d, 0, 28, 0xFF8890B0);
        c.getMatrices().pop();
    }

    private static void graph(DrawContext c, MinecraftClient mc, int sw, int sh, int fps, int ping) {
        long now = System.currentTimeMillis();
        if (now - sampled >= 500) { sampled = now; history[head] = fps; head = (head + 1) % history.length; }
        int min = Integer.MAX_VALUE, max = 1, sum = 0, n = 0;
        for (int v : history) if (v > 0) { min = Math.min(min, v); max = Math.max(max, v); sum += v; n++; }
        Module m = Module.FPS;
        int x = (int) (m.f("X") * sw), y = (int) (m.f("Y") * sh), col = m.color();
        rounded(c, x, y, 132, 58, 6, 0xB007080F);
        c.drawTextWithShadow(mc.textRenderer, "FPS " + fps + "   " + ping + " ms", x + 6, y + 5, col);
        c.drawTextWithShadow(mc.textRenderer, "avg " + (n == 0 ? 0 : sum / n) + " min " + (n == 0 ? 0 : min) + " max " + max, x + 6, y + 16, 0xFFB8C0E0);
        for (int i = 0; i < history.length; i++) {
            int bar = history[(head + i) % history.length] * 24 / max;
            c.fill(x + 6 + i * 2, y + 53 - bar, x + 7 + i * 2, y + 53, col);
        }
    }
}
