package pl.aurora.visuals;

public final class Settings {
    public static boolean jumpCircles = true, chinaHat = true, trail = true,
            targetRing = true, hitParticles = true, hud = true,
            halo = false, dot = false, aurora = true;
    public static int color = 0;
    public static final int[] COLORS = {0x8A5CFF, 0x33D6FF, 0xFF4F9A, 0x4DFF88, 0xFFB02E};

    public static int rgb() { return rgb(0); }

    /** W trybie zorzy kolor płynnie przechodzi od zieleni do fioletu. */
    public static int rgb(double offset) {
        if (!aurora) return COLORS[color];
        double wave = (Math.sin(System.currentTimeMillis() / 600.0 + offset) + 1) / 2;
        float hue = (float) (0.38 + wave * 0.40);
        return java.awt.Color.HSBtoRGB(hue, 0.75f, 1f) & 0xFFFFFF;
    }
}
