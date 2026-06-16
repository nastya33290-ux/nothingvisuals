package nothing.system.nothingvisuals.gui;

public final class Anim {
    private Anim() {}

    /** Frame-rate independent сглаживание. tau — характерное время в секундах. */
    public static float ease(float current, float target, float dt, float tau) {
        if (tau <= 0f) return target;
        float t = 1f - (float) Math.exp(-dt / tau);
        return current + (target - current) * t;
    }

    /** easeOutCubic: 1 - (1-t)^3 */
    public static float easeOutCubic(float t) {
        t = Math.max(0f, Math.min(1f, t));
        float u = 1f - t;
        return 1f - u * u * u;
    }

    public static int lerpColor(int a, int b, float t) {
        t = Math.max(0f, Math.min(1f, t));
        int aa = (a >>> 24) & 0xFF, ar = (a >>> 16) & 0xFF, ag = (a >>> 8) & 0xFF, ab = a & 0xFF;
        int ba = (b >>> 24) & 0xFF, br = (b >>> 16) & 0xFF, bg = (b >>> 8) & 0xFF, bb = b & 0xFF;
        return ((int)(aa + (ba-aa)*t) << 24) |
               ((int)(ar + (br-ar)*t) << 16) |
               ((int)(ag + (bg-ag)*t) << 8)  |
                (int)(ab + (bb-ab)*t);
    }

    /** Умножает альфу цвета ARGB на множитель [0..1]. */
    public static int withAlpha(int argb, float mul) {
        int a = (argb >>> 24) & 0xFF;
        int newA = Math.max(0, Math.min(255, Math.round(a * mul)));
        return (argb & 0x00FFFFFF) | (newA << 24);
    }
}
