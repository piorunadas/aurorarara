package pl.aurora.visuals;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.LivingEntity;
import net.minecraft.particle.DustParticleEffect;

public final class Effects {
    private static LivingEntity target;
    private static int targetTicks;
    private static boolean wasOnGround = true;
    private static double cx, cy, cz;
    private static int circleAge = -1;

    public static void setTarget(LivingEntity e) {
        target = e;
        targetTicks = 60;
    }

    public static void tick(MinecraftClient mc) {
        if (mc.player == null || mc.world == null) {
            target = null;
            circleAge = -1;
            return;
        }
        if (mc.isPaused()) return;

        double x = mc.player.getX(), y = mc.player.getY(), z = mc.player.getZ();
        double top = y + mc.player.getHeight();
        boolean thirdPerson = !mc.options.getPerspective().isFirstPerson();

        boolean onGround = mc.player.isOnGround();
        if (Settings.jumpCircles && wasOnGround && !onGround && mc.player.getVelocity().y > 0) {
            cx = x;
            cy = y + 0.05;
            cz = z;
            circleAge = 0;
        }
        wasOnGround = onGround;

        if (circleAge >= 0) {
            if (circleAge % 2 == 0) ring(mc, cx, cy, cz, 0.3 + circleAge * 0.12, 24);
            if (++circleAge > 10) circleAge = -1;
        }

        boolean moving = mc.player.getVelocity().horizontalLengthSquared() > 0.003;
        if (Settings.trail && moving && thirdPerson) dot(mc, x, y + 0.2, z);

        if (targetTicks > 0) targetTicks--;
        if (target != null && (targetTicks == 0 || !target.isAlive())) target = null;
        if (Settings.targetRing && target != null && mc.player.age % 2 == 0) {
            double wave = (Math.sin(mc.player.age * 0.2) + 1) / 2;
            ring(mc, target.getX(), target.getY() + wave * target.getHeight(), target.getZ(),
                    target.getWidth() * 0.9, 16);
        }

        if (thirdPerson && mc.player.age % 3 == 0) {
            if (Settings.chinaHat) {
                ring(mc, x, top + 0.1, z, 0.55, 20);
                ring(mc, x, top + 0.22, z, 0.3, 12);
                dot(mc, x, top + 0.35, z);
            }
            if (Settings.halo) ring(mc, x, top + 0.55, z, 0.3, 14);
        }
    }

    private static void ring(MinecraftClient mc, double x, double y, double z, double r, int points) {
        for (int i = 0; i < points; i++) {
            double a = Math.PI * 2 * i / points;
            dot(mc, x + Math.cos(a) * r, y, z + Math.sin(a) * r);
        }
    }

    private static void dot(MinecraftClient mc, double x, double y, double z) {
        mc.particleManager.addParticle(new DustParticleEffect(Settings.rgb((x + z) * 2), 0.6f),
                x, y, z, 0, 0, 0);
    }
}
