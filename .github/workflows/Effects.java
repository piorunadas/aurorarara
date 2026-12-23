package pl.aurora.visuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.entity.LivingEntity;
import net.minecraft.util.math.Vec3d;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.Deque;
import java.util.List;

public final class Effects {
    private static class Circle {
        final Vec3d pos;
        int age;
        Circle(Vec3d pos) { this.pos = pos; }
    }

    private static final List<Circle> circles = new ArrayList<>();
    private static class Bit {
        Vec3d pos, vel;
        int age;
        final int style = Settings.style;
        final int totemColor = Math.random() < 0.5 ? 0x5CFF4A : 0xFFE23A;
        Bit(Vec3d pos, Vec3d vel) { this.pos = pos; this.vel = vel; }
    }

    private static final List<Bit> bits = new ArrayList<>();
    private static final List<Circle> hits = new ArrayList<>();
    private static final Deque<Vec3d> trail = new ArrayDeque<>();
    private static LivingEntity target;
    private static int targetTicks;
    private static boolean wasOnGround = true;

    public static void setTarget(LivingEntity e) {
        target = e;
        targetTicks = 60;
    }

    public static void hit(LivingEntity e) {
        Vec3d c = new Vec3d(e.getX(), e.getBodyY(0.6), e.getZ());
        hits.add(new Circle(c));
        int count = Settings.style == 3 ? 60 : 20;
        for (int i = 0; i < count && bits.size() < 200; i++) {
            bits.add(new Bit(c, new Vec3d((Math.random() - 0.5) * 0.35,
                    Math.random() * 0.3, (Math.random() - 0.5) * 0.35)));
        }
    }

    public static void tick(MinecraftClient mc) {
        if (mc.player == null) {
            circles.clear();
            hits.clear();
            bits.clear();
            trail.clear();
            target = null;
            return;
        }
        if (mc.isPaused()) return;

        Vec3d pos = new Vec3d(mc.player.getX(), mc.player.getY(), mc.player.getZ());
        boolean onGround = mc.player.isOnGround();
        if (Settings.jumpCircles && wasOnGround && !onGround && mc.player.getVelocity().y > 0) {
            circles.add(new Circle(pos));
        }
        wasOnGround = onGround;

        circles.removeIf(c -> ++c.age > 20);
        hits.removeIf(c -> ++c.age > 10);

        for (Bit b : bits) {
            b.pos = b.pos.add(b.vel);
            b.vel = b.vel.multiply(0.9).add(0, -0.015, 0);
        }
        bits.removeIf(b -> ++b.age > 20);

        trail.addFirst(pos);
        while (trail.size() > 15) trail.removeLast();

        if (targetTicks > 0) targetTicks--;
        if (target != null && (targetTicks == 0 || !target.isAlive())) target = null;
    }

    private static Vec3d camPos, forward, right, up;
    private static double scale;
    private static DrawContext draw;

    /** Rzutuje punkty ze świata na ekran i rysuje je na warstwie HUD. */
    public static void render(DrawContext ctx, float delta) {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc.player == null || mc.options.hudHidden || mc.currentScreen != null) return;
        draw = ctx;

        boolean first = mc.options.getPerspective().isFirstPerson();
        double yaw = Math.toRadians(mc.player.getYaw(delta));
        double pitch = Math.toRadians(mc.player.getPitch(delta));
        if (mc.options.getPerspective().isFrontView()) {
            yaw += Math.PI;
            pitch = -pitch;
        }
        forward = new Vec3d(-Math.sin(yaw) * Math.cos(pitch), -Math.sin(pitch), Math.cos(yaw) * Math.cos(pitch));
        right = new Vec3d(-Math.cos(yaw), 0, -Math.sin(yaw));
        up = right.crossProduct(forward);
        camPos = mc.player.getCameraPosVec(delta);
        if (!first) camPos = camPos.subtract(forward.multiply(4));
        scale = ctx.getScaledWindowHeight() / 2.0 / Math.tan(Math.toRadians(mc.options.getFov().getValue()) / 2);

        for (Circle c : circles) {
            float t = Math.min(1f, (c.age + delta) / 20f);
            ring(c.pos.add(0, 0.05, 0), 0.3 + t * 1.4, (int) (255 * (1 - t)));
        }
        for (Circle c : hits) {
            float t = Math.min(1f, (c.age + delta) / 10f);
            ring(c.pos, 0.2 + t, (int) (255 * (1 - t)));
        }
        for (Bit b : bits) {
            bit(b, delta);
        }
        if (Settings.targetRing && target != null) {
            double wave = (Math.sin((mc.player.age + delta) * 0.2) + 1) / 2;
            ring(target.getLerpedPos(delta).add(0, wave * target.getHeight(), 0), target.getWidth() * 0.85, 255);
        }
        if (first) return;

        if (Settings.trail) {
            Vec3d prev = null;
            for (Vec3d p : trail) {
                if (prev != null && prev.squaredDistanceTo(p) < 16) {
                    line(prev.add(0, 0.15, 0), p.add(0, 0.15, 0), 200);
                }
                prev = p;
            }
        }
        Vec3d head = mc.player.getLerpedPos(delta).add(0, mc.player.getHeight(), 0);
        if (Settings.chinaHat) {
            Vec3d top = head.add(0, 0.34, 0);
            ring(head.add(0, 0.02, 0), 0.6, 255);
            for (int i = 0; i < 16; i++) {
                line(top, point(head.add(0, 0.02, 0), 0.6, i, 16), 190);
            }
        }
        if (Settings.halo) ring(head.add(0, 0.55, 0), 0.3, 255);
    }

    private static final String[][] SHAPES = {
            {"##", "##"},
            {"..#..", "..#..", "#####", "..#..", "..#.."},
            {".#.#.", "#####", "#####", ".###.", "..#.."},
            {".##.", "####", "####", ".##."},
    };

    private static void bit(Bit b, float delta) {
        double[] p = project(b.pos.add(b.vel.multiply(delta)));
        if (p == null) return;
        int alpha = Math.max(20, 255 - b.age * 11);
        int rgb = b.style == 3 ? b.totemColor : Settings.rgb(b.pos.y * 3);
        String[] shape = SHAPES[b.style];
        int x = (int) p[0], y = (int) p[1];
        for (int row = 0; row < shape.length; row++) {
            for (int col = 0; col < shape[row].length(); col++) {
                if (shape[row].charAt(col) == '#') {
                    draw.fill(x + col, y + row, x + col + 1, y + row + 1, (alpha << 24) | rgb);
                }
            }
        }
    }

    private static Vec3d point(Vec3d c, double r, int i, int n) {
        double a = Math.PI * 2 * i / n;
        return c.add(Math.cos(a) * r, 0, Math.sin(a) * r);
    }

    private static void ring(Vec3d c, double r, int alpha) {
        for (int i = 0; i < 32; i++) {
            line(point(c, r, i, 32), point(c, r, i + 1, 32), alpha);
        }
    }

    private static void line(Vec3d a, Vec3d b, int alpha) {
        double[] p = project(a), q = project(b);
        if (p == null || q == null || alpha < 8) return;
        double dx = q[0] - p[0], dy = q[1] - p[1];
        int steps = (int) Math.min(200, Math.max(Math.abs(dx), Math.abs(dy)) / 1.5 + 1);
        int argb = (alpha << 24) | Settings.rgb((a.x + a.z) * 2);
        for (int i = 0; i < steps; i++) {
            int x = (int) (p[0] + dx * i / steps), y = (int) (p[1] + dy * i / steps);
            draw.fill(x, y, x + 2, y + 2, argb);
        }
    }

    private static double[] project(Vec3d world) {
        Vec3d d = world.subtract(camPos);
        double depth = d.dotProduct(forward);
        if (depth < 0.2) return null;
        return new double[]{
                draw.getScaledWindowWidth() / 2.0 + d.dotProduct(right) / depth * scale,
                draw.getScaledWindowHeight() / 2.0 - d.dotProduct(up) / depth * scale};
    }
}
