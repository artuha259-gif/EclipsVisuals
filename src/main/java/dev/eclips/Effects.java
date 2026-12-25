package dev.eclips;

import com.mojang.blaze3d.systems.RenderSystem;
import java.util.concurrent.ThreadLocalRandom;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.network.ClientPlayerEntity;
import net.minecraft.client.render.*;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.particle.*;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import org.joml.Vector3f;

public final class Effects {
    private static ParticleEffect dust(Module m) {
        int c = m.color();
        return new DustParticleEffect(new Vector3f((c >> 16 & 255) / 255f, (c >> 8 & 255) / 255f, (c & 255) / 255f), m.f("Size"));
    }

    static void tick(MinecraftClient client) {
        ClientPlayerEntity p = client.player;
        if (p == null || client.world == null || client.isPaused()) return;
        ThreadLocalRandom r = ThreadLocalRandom.current();
        Module w = Module.PARTICLES;
        if (w.enabled) {
            // 0 colored, 1 fireflies, 2 hearts, 3 snow, 4 magic, 5 sparks, 6 glow, 7 stars
            ParticleEffect type = switch (w.i("Type")) {
                case 1 -> ParticleTypes.WAX_ON; case 2 -> ParticleTypes.HEART; case 3 -> ParticleTypes.SNOWFLAKE;
                case 4 -> ParticleTypes.WITCH; case 5 -> ParticleTypes.ELECTRIC_SPARK; case 6 -> ParticleTypes.GLOW;
                case 7 -> ParticleTypes.END_ROD; default -> dust(w);
            };
            double range = w.f("Range"), s = w.f("Speed");
            for (int i = 0; i < w.i("Count"); i++)
                client.world.addParticle(type, p.getX() + r.nextDouble(-range, range), p.getY() + r.nextDouble(-1, 6),
                        p.getZ() + r.nextDouble(-range, range), r.nextDouble(-1, 1) * s, r.nextDouble(-1, 1) * s, r.nextDouble(-1, 1) * s);
        }
        Module t = Module.TRAIL;
        if (t.enabled && p.getPos().squaredDistanceTo(p.prevX, p.prevY, p.prevZ) > .001) {
            // 0 neon/rainbow, 1 fire, 2 star, 3 lightning, 4 hearts, 5 notes
            ParticleEffect type = switch (t.i("Type")) {
                case 1 -> ParticleTypes.FLAME; case 2 -> ParticleTypes.END_ROD; case 3 -> ParticleTypes.ELECTRIC_SPARK;
                case 4 -> ParticleTypes.HEART; case 5 -> ParticleTypes.NOTE; default -> dust(t);
            };
            for (int i = 0; i < t.i("Density"); i++) {
                double k = r.nextDouble();
                client.world.addParticle(type, p.prevX + (p.getX() - p.prevX) * k, p.prevY + .15,
                        p.prevZ + (p.getZ() - p.prevZ) * k, 0, 0, 0);
            }
        }
    }

    static void renderHat(WorldRenderContext ctx) {
        Module m = Module.HAT;
        MinecraftClient client = MinecraftClient.getInstance();
        ClientPlayerEntity p = client.player;
        MatrixStack stack = ctx.matrixStack();
        if (!m.enabled || p == null || stack == null || p.isInvisible() || client.options.getPerspective().isFirstPerson()) return;
        Vec3d pos = p.getLerpedPos(ctx.tickCounter().getTickDelta(false)), cam = ctx.camera().getPos();
        stack.push();
        stack.translate(pos.x - cam.x, pos.y - cam.y + p.getHeight() + m.f("Offset"), pos.z - cam.z);
        Matrix4f mat = stack.peek().getPositionMatrix();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.enableDepthTest();
        RenderSystem.disableCull();
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);
        BufferBuilder b = Tessellator.getInstance().begin(VertexFormat.DrawMode.TRIANGLE_FAN, VertexFormats.POSITION_COLOR);
        int color = m.color(), tip = color | 0xFF000000;
        float radius = m.f("Radius"), spin = (System.currentTimeMillis() % 6000) / 6000f * 6.2832f;
        b.vertex(mat, 0, m.f("Cone"), 0).color(tip);
        for (int i = 0; i <= 48; i++) {
            float a = spin + i * 6.2832f / 48;
            b.vertex(mat, (float) Math.cos(a) * radius, 0, (float) Math.sin(a) * radius).color(color);
        }
        BufferRenderer.drawWithGlobalProgram(b.end());
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
        stack.pop();
    }
}
