package pro.pulsevisual.util;

/**
 * «Импульс» — затухающее со временем значение [1..0]. Запускается в момент
 * события (например, изменился пинг) и плавно гаснет. Используется, чтобы
 * добавить лёгкий bump-эффект масштаба/яркости при изменении значения.
 */
public final class Pulse {
    private float amount;       // текущая величина импульса [0..1]
    private final float decay;  // скорость затухания (в секунду)

    public Pulse(float decayPerSecond) {
        this.decay = decayPerSecond;
        this.amount = 0f;
    }

    public void trigger() {
        this.amount = 1f;
    }

    public void update(float dtSeconds) {
        amount -= decay * dtSeconds;
        if (amount < 0f) {
            amount = 0f;
        }
    }

    /** Текущая величина импульса [0..1]. */
    public float amount() {
        return amount;
    }

    /** Сглаженная величина с easeOut — приятнее для масштаба. */
    public float eased() {
        return Easing.easeOutCubic(amount);
    }
}
