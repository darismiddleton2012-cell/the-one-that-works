package milk.client;

public final class Theme {
    public static final int[] COLORS = {
            0xFF7C5CFF, 0xFF4FD1FF, 0xFF34D399, 0xFFF43F5E, 0xFFF59E0B, 0xFFEC4899
    };
    public static int index = 0;
    public static boolean rainbow = false;

    private Theme() {}

    public static int accent() {
        return rainbow ? hsv((System.currentTimeMillis() % 5000L) / 5000f) : COLORS[index];
    }

    public static int hsv(float h) {
        float s = 0.65f, v = 1f;
        float h6 = h * 6f;
        int i = ((int) h6) % 6;
        float f = h6 - (int) h6;
        float p = v * (1 - s), q = v * (1 - f * s), t = v * (1 - (1 - f) * s);
        float r, g, b;
        switch (i) {
            case 0 -> { r = v; g = t; b = p; }
            case 1 -> { r = q; g = v; b = p; }
            case 2 -> { r = p; g = v; b = t; }
            case 3 -> { r = p; g = q; b = v; }
            case 4 -> { r = t; g = p; b = v; }
            default -> { r = v; g = p; b = q; }
        }
        return 0xFF000000 | ((int) (r * 255) << 16) | ((int) (g * 255) << 8) | (int) (b * 255);
    }

    public static int blend(int a, int b, float t) {
        t = Math.max(0f, Math.min(1f, t));
        int r = (int) (((a >> 16) & 0xFF) * (1 - t) + ((b >> 16) & 0xFF) * t);
        int g = (int) (((a >> 8) & 0xFF) * (1 - t) + ((b >> 8) & 0xFF) * t);
        int bl = (int) ((a & 0xFF) * (1 - t) + (b & 0xFF) * t);
        return 0xFF000000 | (r << 16) | (g << 8) | bl;
    }
}
