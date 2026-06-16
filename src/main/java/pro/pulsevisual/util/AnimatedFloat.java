package pro.pulsevisual.util;

/**
 * Значение, которое плавно «догоняет» свою цель. Сглаживание не зависит от FPS
 * (используется экспоненциальное сглаживание по реальному времени).
 *
 * <p>{@code stiffness} — скорость приближения: чем больше, тем быстрее.
 */
public final class AnimatedFloat {
    private float value;
    private float target;
    private final float stiffness;

    public AnimatedFloat(float initial, float stiffness) {
        this.value = initial;
        this.target = initial;
        this.stiffness = stiffness;
    }

    public void setTarget(float target) {
        this.target = target;
    }

    public void snap(float value) {
        this.value = value;
        this.target = value;
    }

    public float target() {
        return target;
    }

    public float value() {
        return value;
    }

    /**
     * @param dtSeconds время кадра в секундах
     * @return текущее значение после шага
     */
    public float update(float dtSeconds) {
        // factor = 1 - e^(-k * dt): корректное сглаживание при любом FPS
        float factor = 1f - (float) Math.exp(-stiffness * dtSeconds);
        value += (target - value) * factor;
        // прижимаем к цели, чтобы не «дрожало» бесконечно
        if (Math.abs(target - value) < 0.001f) {
            value = target;
        }
        return value;
    }
}
