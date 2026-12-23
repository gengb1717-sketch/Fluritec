package ru.arcana.client.vfx;

import com.mojang.blaze3d.systems.RenderSystem;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderContext;
import net.fabricmc.fabric.api.client.rendering.v1.WorldRenderEvents;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.render.BufferBuilder;
import net.minecraft.client.render.BufferRenderer;
import net.minecraft.client.render.GameRenderer;
import net.minecraft.client.render.Tessellator;
import net.minecraft.client.render.VertexFormat;
import net.minecraft.client.render.VertexFormats;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.util.math.Vec3d;
import org.joml.Matrix4f;
import ru.arcana.magic.ArcanaSpell;

/**
 * Client-only procedural spell renderer. Geometry is generated every frame from
 * analytic curves (rings, helices, orbitals and crystal wireframes); it does not
 * use Minecraft's stock particle sprites.
 */
public final class ArcanaVfx {
    private static ArcanaSpell activeSpell;
    private static int age;
    private static final int DURATION = 92;
    private static boolean registered;

    private ArcanaVfx() {}

    public static void register() {
        if (registered) return;
        registered = true;
        WorldRenderEvents.AFTER_ENTITIES.register(ArcanaVfx::render);
    }

    public static void trigger(ArcanaSpell spell) {
        activeSpell = spell;
        age = 0;
    }

    private static void render(WorldRenderContext context) {
        MinecraftClient client = MinecraftClient.getInstance();
        if (activeSpell == null || client.player == null || client.world == null) return;
        if (age++ > DURATION) {
            activeSpell = null;
            return;
        }

        MatrixStack matrices = context.matrixStack();
        if (matrices == null) return;
        Vec3d camera = context.camera().getPos();
        Vec3d origin = client.player.getPos().add(0.0, 0.08, 0.0).subtract(camera);
        float partial = context.tickCounter().getTickDelta(false);
        float t = (age + partial) / 20.0f;
        float fade = Math.min(1.0f, Math.min(age / 9.0f, (DURATION - age) / 18.0f));
        int rgb = activeSpell.color();
        int r = (rgb >> 16) & 255;
        int g = (rgb >> 8) & 255;
        int b = rgb & 255;

        Matrix4f matrix = matrices.peek().getPositionMatrix();
        RenderSystem.enableBlend();
        RenderSystem.defaultBlendFunc();
        RenderSystem.disableCull();
        RenderSystem.setShader(GameRenderer::getPositionColorProgram);
        RenderSystem.lineWidth(2.0f);
        BufferBuilder buffer = Tessellator.getInstance().begin(VertexFormat.DrawMode.DEBUG_LINES, VertexFormats.POSITION_COLOR);

        float expansion = 0.72f + Math.min(age / 22.0f, 1.0f) * 0.58f;
        ring(buffer, matrix, origin, 1.15f * expansion, t * 0.8f, r, g, b, alpha(fade, 210), 128, 0.025f);
        ring(buffer, matrix, origin.add(0, 0.035, 0), 0.78f * expansion, -t * 1.15f, r, g, b, alpha(fade, 145), 96, 0.012f);
        ring(buffer, matrix, origin.add(0, 0.07, 0), 1.48f * expansion, t * 0.42f, 180, 220, 255, alpha(fade, 105), 144, 0.018f);

        switch (activeSpell.id()) {
            case "frost_cloud" -> {
                helix(buffer, matrix, origin, t, expansion, r, g, b, alpha(fade, 170));
                crystalCluster(buffer, matrix, origin, t, expansion, r, g, b, alpha(fade, 235));
                frostShards(buffer, matrix, origin, t, expansion, r, g, b, alpha(fade, 210));
            }
            case "gravity_harmony" -> {
                orbitals(buffer, matrix, origin, t, expansion, r, g, b, alpha(fade, 225));
                helix(buffer, matrix, origin, t * 0.65f, expansion * 0.8f, r, g, b, alpha(fade, 155));
                gravityLattices(buffer, matrix, origin, t, expansion, r, g, b, alpha(fade, 190));
            }
            case "verdant_chorus" -> {
                helix(buffer, matrix, origin, t * 0.8f, expansion, r, g, b, alpha(fade, 170));
                vineBranches(buffer, matrix, origin, t, expansion, r, g, b, alpha(fade, 220));
            }
            case "astral_sight" -> {
                orbitals(buffer, matrix, origin, t, expansion, r, g, b, alpha(fade, 205));
                constellation(buffer, matrix, origin, t, expansion, r, g, b, alpha(fade, 235));
            }
            case "wind_walk" -> {
                helix(buffer, matrix, origin, t * 1.4f, expansion * 1.15f, r, g, b, alpha(fade, 210));
                windArcs(buffer, matrix, origin, t, expansion, r, g, b, alpha(fade, 205));
            }
            default -> {
                helix(buffer, matrix, origin, t, expansion, r, g, b, alpha(fade, 190));
                orbitals(buffer, matrix, origin, t, expansion, r, g, b, alpha(fade, 180));
            }
        }

        BufferRenderer.drawWithGlobalProgram(buffer.end());
        RenderSystem.lineWidth(1.0f);
        RenderSystem.enableCull();
        RenderSystem.disableBlend();
    }

    private static int alpha(float fade, int base) {
        return Math.max(0, Math.min(255, (int) (fade * base)));
    }

    private static void ring(BufferBuilder out, Matrix4f m, Vec3d c, float radius, float phase,
                             int r, int g, int b, int a, int segments, float y) {
        for (int i = 0; i < segments; i++) {
            float p0 = (float) (Math.PI * 2.0 * i / segments) + phase;
            float p1 = (float) (Math.PI * 2.0 * (i + 1) / segments) + phase;
            float wobble0 = 1.0f + 0.035f * (float) Math.sin(p0 * 7.0f);
            float wobble1 = 1.0f + 0.035f * (float) Math.sin(p1 * 7.0f);
            line(out, m, c.x + Math.cos(p0) * radius * wobble0, c.y + y + Math.sin(p0 * 4) * 0.035,
                    c.z + Math.sin(p0) * radius * wobble0,
                    c.x + Math.cos(p1) * radius * wobble1, c.y + y + Math.sin(p1 * 4) * 0.035,
                    c.z + Math.sin(p1) * radius * wobble1, r, g, b, a);
        }
    }

    private static void helix(BufferBuilder out, Matrix4f m, Vec3d c, float t, float scale,
                              int r, int g, int b, int a) {
        int steps = 84;
        for (int strand = 0; strand < 2; strand++) {
            for (int i = 0; i < steps; i++) {
                float u0 = i / (float) steps;
                float u1 = (i + 1) / (float) steps;
                float p0 = u0 * (float) Math.PI * 7.0f + t * 1.7f + strand * (float) Math.PI;
                float p1 = u1 * (float) Math.PI * 7.0f + t * 1.7f + strand * (float) Math.PI;
                double radius0 = (0.32 + 0.48 * u0) * scale;
                double radius1 = (0.32 + 0.48 * u1) * scale;
                line(out, m,
                        c.x + Math.cos(p0) * radius0, c.y + 0.12 + u0 * 2.15,
                        c.z + Math.sin(p0) * radius0,
                        c.x + Math.cos(p1) * radius1, c.y + 0.12 + u1 * 2.15,
                        c.z + Math.sin(p1) * radius1, r, g, b, a);
            }
        }
    }

    private static void orbitals(BufferBuilder out, Matrix4f m, Vec3d c, float t, float scale,
                                 int r, int g, int b, int a) {
        for (int orbit = 0; orbit < 3; orbit++) {
            float phase = t * (orbit % 2 == 0 ? 0.7f : -0.55f) + orbit * 1.1f;
            for (int i = 0; i < 12; i++) {
                float p = (float) (Math.PI * 2 * i / 12) + phase;
                double x = Math.cos(p) * (0.92 + orbit * 0.13) * scale;
                double z = Math.sin(p) * (0.92 + orbit * 0.13) * scale;
                double y = 0.48 + Math.sin(p * 2 + phase) * (0.2 + orbit * 0.06);
                float size = 0.055f + (i % 3) * 0.012f;
                line(out, m, c.x + x - size, c.y + y, c.z + z, c.x + x + size, c.y + y, c.z + z, 220, 245, 255, a);
                line(out, m, c.x + x, c.y + y - size, c.z + z, c.x + x, c.y + y + size, c.z + z, r, g, b, a);
            }
        }
    }

    private static void crystalCluster(BufferBuilder out, Matrix4f m, Vec3d c, float t, float scale,
                                       int r, int g, int b, int a) {
        for (int n = 0; n < 7; n++) {
            float angle = n * 2.39996f + t * 0.22f;
            float radius = (0.42f + (n % 3) * 0.23f) * scale;
            double x = Math.cos(angle) * radius;
            double z = Math.sin(angle) * radius;
            double y = 0.65 + (n % 4) * 0.37 + Math.sin(t * 1.5f + n) * 0.12;
            float h = 0.13f + (n % 3) * 0.045f;
            float w = h * 0.48f;
            // Eight-edge elongated octahedral crystal, generated from six vertices.
            Vec3d top = new Vec3d(c.x + x, c.y + y + h, c.z + z);
            Vec3d bottom = new Vec3d(c.x + x, c.y + y - h, c.z + z);
            Vec3d[] around = new Vec3d[4];
            // Build all four side vertices first. Drawing an edge inside this loop
            // reads around[k + 1] before it has been initialized, causing a client NPE.
            for (int k = 0; k < 4; k++) {
                double q = angle + k * Math.PI / 2.0;
                around[k] = new Vec3d(
                        c.x + x + Math.cos(q) * w,
                        c.y + y,
                        c.z + z + Math.sin(q) * w
                );
            }
            for (int k = 0; k < 4; k++) {
                Vec3d vertex = around[k];
                Vec3d next = around[(k + 1) % 4];
                line(out, m, top.x, top.y, top.z,
                        vertex.x, vertex.y, vertex.z, 220, 250, 255, a);
                line(out, m, bottom.x, bottom.y, bottom.z,
                        vertex.x, vertex.y, vertex.z, r, g, b, a);
                line(out, m, vertex.x, vertex.y, vertex.z,
                        next.x, next.y, next.z, r, g, b, a);
            }
        }
    }


    private static void frostShards(BufferBuilder out, Matrix4f m, Vec3d c, float t, float scale,
                                    int r, int g, int b, int a) {
        for (int i = 0; i < 11; i++) {
            float angle = i * 2.39996f - t * 0.35f;
            double radius = (0.65 + (i % 4) * 0.16) * scale;
            double x = c.x + Math.cos(angle) * radius;
            double z = c.z + Math.sin(angle) * radius;
            double y = c.y + 0.65 + (i % 5) * 0.28 + Math.sin(t + i) * 0.08;
            float h = 0.16f + (i % 3) * 0.035f;
            line(out, m, x, y - h, z, x, y + h, z, 225, 250, 255, a);
            line(out, m, x - h * 0.42, y, z, x + h * 0.42, y, z, r, g, b, a);
            line(out, m, x, y, z - h * 0.42, x, y, z + h * 0.42, 225, 250, 255, a);
        }
    }

    private static void gravityLattices(BufferBuilder out, Matrix4f m, Vec3d c, float t, float scale,
                                        int r, int g, int b, int a) {
        for (int band = 0; band < 4; band++) {
            float y = 0.35f + band * 0.48f + (float) Math.sin(t + band) * 0.08f;
            float radius = (0.52f + band * 0.12f) * scale;
            ring(out, m, c.add(0, y, 0), radius, -t * (0.35f + band * 0.12f), r, g, b, a, 80, 0.0f);
        }
    }

    private static void vineBranches(BufferBuilder out, Matrix4f m, Vec3d c, float t, float scale,
                                    int r, int g, int b, int a) {
        for (int branch = 0; branch < 8; branch++) {
            float angle = branch * (float) (Math.PI / 4.0) + t * 0.18f;
            double x0 = c.x + Math.cos(angle) * 0.18;
            double z0 = c.z + Math.sin(angle) * 0.18;
            double x1 = c.x + Math.cos(angle) * 1.05 * scale;
            double z1 = c.z + Math.sin(angle) * 1.05 * scale;
            double y0 = c.y + 0.2;
            double y1 = c.y + 0.7 + (branch % 3) * 0.16;
            line(out, m, x0, y0, z0, x1, y1, z1, r, g, b, a);
            double leafX = (x0 + x1) * 0.5;
            double leafZ = (z0 + z1) * 0.5;
            double sideX = -Math.sin(angle) * 0.18;
            double sideZ = Math.cos(angle) * 0.18;
            line(out, m, leafX, y1 + 0.05, leafZ, leafX + sideX, y1 + 0.16, leafZ + sideZ, 190, 255, 205, a);
            line(out, m, leafX, y1 + 0.05, leafZ, leafX - sideX, y1 + 0.16, leafZ - sideZ, 190, 255, 205, a);
        }
    }

    private static void constellation(BufferBuilder out, Matrix4f m, Vec3d c, float t, float scale,
                                      int r, int g, int b, int a) {
        double[][] stars = {{0.0,1.35,0.0},{0.72,0.92,0.18},{-0.68,0.84,0.25},{0.42,0.48,-0.5},
                {-0.38,0.38,-0.62},{0.0,0.12,0.72},{0.86,0.18,-0.2},{-0.9,0.05,-0.1}};
        int[][] links = {{0,1},{0,2},{1,3},{3,4},{4,2},{3,5},{1,6},{2,7},{5,6},{5,7}};
        for (int[] link : links) {
            double[] p = stars[link[0]], q = stars[link[1]];
            line(out, m, c.x + p[0] * scale, c.y + p[1], c.z + p[2] * scale,
                    c.x + q[0] * scale, c.y + q[1], c.z + q[2] * scale, r, g, b, a);
        }
        for (double[] star : stars) {
            double x = c.x + star[0] * scale, y = c.y + star[1], z = c.z + star[2] * scale;
            float s = 0.045f + (float) (0.018 * (1.0 + Math.sin(t * 3 + x * 4)));
            line(out, m, x - s, y, z, x + s, y, z, 240, 248, 255, a);
            line(out, m, x, y - s, z, x, y + s, z, 240, 248, 255, a);
        }
    }

    private static void windArcs(BufferBuilder out, Matrix4f m, Vec3d c, float t, float scale,
                                int r, int g, int b, int a) {
        for (int arc = 0; arc < 5; arc++) {
            float phase = t * (0.9f + arc * 0.12f) + arc * 1.2f;
            float radius = (0.72f + arc * 0.12f) * scale;
            for (int i = 0; i < 42; i++) {
                float u0 = i / 42.0f, u1 = (i + 1) / 42.0f;
                float p0 = phase + u0 * 2.2f, p1 = phase + u1 * 2.2f;
                double y0 = 0.25 + arc * 0.31 + Math.sin(p0 * 2) * 0.12;
                double y1 = 0.25 + arc * 0.31 + Math.sin(p1 * 2) * 0.12;
                line(out, m, c.x + Math.cos(p0) * radius, c.y + y0, c.z + Math.sin(p0) * radius,
                        c.x + Math.cos(p1) * radius, c.y + y1, c.z + Math.sin(p1) * radius, r, g, b, a);
            }
        }
    }

    private static void line(BufferBuilder out, Matrix4f matrix,
                             double x1, double y1, double z1, double x2, double y2, double z2,
                             int r, int g, int b, int a) {
        out.vertex(matrix, (float) x1, (float) y1, (float) z1).color(r, g, b, a);
        out.vertex(matrix, (float) x2, (float) y2, (float) z2).color(r, g, b, a);
    }
}
