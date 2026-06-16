package pro.pulsevisual.util;

/**
 * Набор функций плавности (easing) в диапазоне t = [0..1].
 */
public final class Easing {
    private Easing() {}

    public static float clamp01(float t) {
        return t < 0f ? 0f : (t > 1f ? 1f : t);
    }

    public static float lerp(float a, float b, float t) {
        return a + (b - a) * t;
    }

    /** Плавный старт и финиш. */
    public static float easeInOutCubic(float t) {
        t = clamp01(t);
        return t < 0.5f
                ? 4f * t * t * t
                : 1f - (float) Math.pow(-2f * t + 2f, 3) / 2f;
    }

    /** Мягкое торможение в конце — хорошо для появления элементов. */
    public static float easeOutCubic(float t) {
        t = clamp01(t);
        float inv = 1f - t;
        return 1f - inv * inv * inv;
    }

    /** Лёгкий «отскок»/перелёт — для подчёркивания изменения значения. */
    public static float easeOutBack(float t) {
        t = clamp01(t);
        final float c1 = 1.70158f;
        final float c3 = c1 + 1f;
        float inv = t - 1f;
        return 1f + c3 * inv * inv * inv + c1 * inv * inv;
    }
}
