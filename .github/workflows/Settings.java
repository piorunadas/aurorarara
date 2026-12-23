package pl.aurora.visuals;

public final class Settings {
    public static boolean jumpCircles = true, chinaHat = true, trail = true,
            targetRing = true, hitParticles = true, hud = true,
            halo = false, dot = false, aurora = true;
    public static int color = 0;
    public static final int[] COLORS = {0x8A5CFF, 0x33D6FF, 0xFF4F9A, 0x4DFF88, 0xFFB02E};

    public static int rgb() { return rgb(0); }

    public static final String[] STYLES = {"Kropki", "Gwiazdki", "Serca", "Totem"};
    public static int style = 0;

    public static int rgb(double offset) {
        if (!aurora) return COLORS[color];
        double hue = System.currentTimeMillis() / 3000.0 + offset / 12.0;
        return java.awt.Color.HSBtoRGB((float) (hue - Math.floor(hue)), 0.8f, 1f) & 0xFFFFFF;
    }
}
