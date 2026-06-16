package pro.pulsevisual.hud;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.hud.BossBarHud;
import net.minecraft.client.network.PlayerListEntry;
import pro.pulsevisual.font.Fonts;
import pro.pulsevisual.mixin.BossBarHudAccessor;
import pro.pulsevisual.render.LogoRenderer;
import pro.pulsevisual.render.RoundedRectRenderer;
import pro.pulsevisual.util.AnimatedFloat;
import pro.pulsevisual.util.Easing;
import pro.pulsevisual.util.Pulse;

/**
 * Watermark-HUD: скруглённая пилюля по центру сверху экрана.
 *
 * <ul>
 *   <li>Появляется/скрывается командой {@code /watermark} (плавный fade).</li>
 *   <li>Автоматически опускается под боссбар(ы) и поднимается обратно — с анимацией.</li>
 *   <li>Значения ping/FPS плавно меняются и «пульсируют» при изменении.</li>
 * </ul>
 */
public final class WatermarkHud {

    // ── Состояние видимости (переключается командой) ──────────────────────────
    private static boolean enabled = false;

    public static void setEnabled(boolean value) {
        enabled = value;
    }

    public static boolean toggle() {
        enabled = !enabled;
        return enabled;
    }

    public static boolean isEnabled() {
        return enabled;
    }

    // ── Геометрия по ТЗ ───────────────────────────────────────────────────────
    private static final float PILL_W = RoundedRectRenderer.WIDTH;   // 260
    private static final float PILL_H = RoundedRectRenderer.HEIGHT;   // 37
    private static final float CENTER_LINE = 18.5f;                   // центр по вертикали внутри пилюли
    private static final float MARGIN_TOP = 2f;                       // отступ сверху в обычном состоянии

    private static final float LOGO_LEFT_PAD = 23f;                   // от левого края пилюли до лого
    private static final float AFTER_LOGO_GAP = 8f;                   // от конца лого до бренд-текста
    private static final float GAP_AFTER_BRAND = 6f;
    private static final float GAP_AFTER_SEP1 = 6f;
    private static final float GAP_AFTER_MS = 6f;
    private static final float GAP_AFTER_SEP2 = 5f;

    // ── Цвета ─────────────────────────────────────────────────────────────────
    private static final int PILL_RGB = 0x0C0C14;       // фон пилюли
    private static final float PILL_OPACITY = 0.85f;    // 85%
    private static final int BRAND_RGB = 0xFFFFFF;
    private static final int SEP_RGB = 0x343439;
    private static final int VALUE_RGB = 0xFFFFFF;

    // ── Размеры шрифтов ─────────────────────────────────────────────────────────
    private static final float BRAND_SIZE = 13f;
    private static final float SEP_SIZE = 13f;
    private static final float VALUE_SIZE = 10f;

    // ── Боссбар ─────────────────────────────────────────────────────────────────
    private static final float BOSSBAR_START_Y = 12f;   // как в ванилле
    private static final float BOSSBAR_STEP = 14f;       // шаг (с учётом нашего scale)
    private static final float BOSSBAR_GAP = 0f;         // отступ под боссбаром

    // ── Анимации ─────────────────────────────────────────────────────────────────
    private final AnimatedFloat posY = new AnimatedFloat(MARGIN_TOP, 14f);   // вертикальная позиция (сдвиг под боссбар)
    private final AnimatedFloat alpha = new AnimatedFloat(0f, 12f);          // общий fade
    private final AnimatedFloat pingValue = new AnimatedFloat(0f, 10f);      // сглаженный пинг
    private final AnimatedFloat fpsValue = new AnimatedFloat(0f, 10f);       // сглаженный fps
    private final Pulse pingPulse = new Pulse(3.0f);
    private final Pulse fpsPulse = new Pulse(3.0f);

    private int lastPingShown = -1;
    private int lastFpsShown = -1;
    private long lastNanos = 0L;

    public void render(DrawContext ctx, MinecraftClient client) {
        if (client.player == null) {
            return;
        }

        // ── dt в секундах (frame-rate independent анимации) ──
        long now = System.nanoTime();
        float dt = lastNanos == 0L ? 0f : (now - lastNanos) / 1_000_000_000f;
        lastNanos = now;
        if (dt > 0.1f) dt = 0.1f; // защита от лагов/пауз

        // ── Источники данных ──
        int rawPing = currentPing(client);
        int rawFps = client.getCurrentFps();

        // ── Цели анимаций ──
        alpha.setTarget(enabled ? 1f : 0f);
        pingValue.setTarget(rawPing);
        fpsValue.setTarget(rawFps);

        float a = alpha.update(dt);
        pingValue.update(dt);
        fpsValue.update(dt);

        // Полностью скрыто — не рисуем
        if (a <= 0.003f) {
            return;
        }

        // ── Вертикальная позиция: сдвиг под боссбар ──
        int bossBars = bossBarCount(client);
        float targetY = bossBars > 0
                ? BOSSBAR_START_Y + bossBars * BOSSBAR_STEP + BOSSBAR_GAP
                : MARGIN_TOP;
        posY.setTarget(targetY);
        float pillY = posY.update(dt);

        int scaledWidth = client.getWindow().getScaledWidth();
        float pillX = (scaledWidth - PILL_W) / 2f;
        float centerY = pillY + CENTER_LINE;

        // Watermark на 40% меньше — единый matrix scale из центра пилюли.
        final float SCALE = 0.66f;
        float pivotX = pillX + PILL_W / 2f;
        float pivotY = centerY;
        var m = ctx.getMatrices();
        m.pushMatrix();
        m.translate(pivotX, pivotY);
        m.scale(SCALE, SCALE);
        m.translate(-pivotX, -pivotY);

        // ── 1) Фон-пилюля (SDF скругление + мягкая тень, запечённая текстура) ──
        RoundedRectRenderer.draw(ctx, pillX, pillY, a);

        // ── 2) Логотип с фиолетовым свечением ──
        int logoX = Math.round(pillX + LOGO_LEFT_PAD);
        int logoY = Math.round(centerY - LogoRenderer.HEIGHT / 2f);
        LogoRenderer.draw(ctx, logoX, logoY, a);

        // ── 3) Текстовый ряд ──
        TextRenderer tr = client.textRenderer;

        int ping = Math.round(pingValue.value());
        int fps = Math.round(fpsValue.value());
        lastPingShown = ping;
        lastFpsShown = fps;

        String brand = "nothing.space";
        String sep = "/";
        String msText = ping + " ms";
        String fpsText = fps + " FPS";

        int brandColor = withAlpha(BRAND_RGB, a);
        int sepColor = withAlpha(SEP_RGB, a);
        int valueColor = withAlpha(VALUE_RGB, a);

        float cursor = logoX + LogoRenderer.WIDTH + AFTER_LOGO_GAP;

        // бренд
        Fonts.draw(ctx, tr, brand, Fonts.SEMIBOLD, cursor, centerY, BRAND_SIZE, brandColor, 1f);
        cursor += Fonts.width(tr, brand, Fonts.SEMIBOLD, BRAND_SIZE) + GAP_AFTER_BRAND;

        // разделитель 1
        Fonts.draw(ctx, tr, sep, Fonts.REGULAR, cursor, centerY, SEP_SIZE, sepColor, 1f);
        cursor += Fonts.width(tr, sep, Fonts.REGULAR, SEP_SIZE) + GAP_AFTER_SEP1;

        // пинг (без bump)
        Fonts.draw(ctx, tr, msText, Fonts.REGULAR, cursor, centerY, VALUE_SIZE, valueColor, 1f);
        cursor += Fonts.width(tr, msText, Fonts.REGULAR, VALUE_SIZE) + GAP_AFTER_MS;

        // разделитель 2
        Fonts.draw(ctx, tr, sep, Fonts.REGULAR, cursor, centerY, SEP_SIZE, sepColor, 1f);
        cursor += Fonts.width(tr, sep, Fonts.REGULAR, SEP_SIZE) + GAP_AFTER_SEP2;

        // fps (без bump)
        Fonts.draw(ctx, tr, fpsText, Fonts.REGULAR, cursor, centerY, VALUE_SIZE, valueColor, 1f);

        m.popMatrix();
    }

    // ── Вспомогательное ───────────────────────────────────────────────────────

    private static int currentPing(MinecraftClient client) {
        if (client.getNetworkHandler() == null || client.player == null) {
            return 0;
        }
        PlayerListEntry e = client.getNetworkHandler().getPlayerListEntry(client.player.getUuid());
        return e != null ? Math.max(0, e.getLatency()) : 0;
    }

    private static int bossBarCount(MinecraftClient client) {
        if (client.inGameHud == null) {
            return 0;
        }
        BossBarHud hud = client.inGameHud.getBossBarHud();
        if (hud == null) {
            return 0;
        }
        return ((BossBarHudAccessor) (Object) hud).pulsevisual$getBossBars().size();
    }

    private static int alphaByte(float a) {
        int v = Math.round(Easing.clamp01(a) * 255f);
        return v < 0 ? 0 : Math.min(v, 255);
    }

    private static int withAlpha(int rgb, float a) {
        return (alphaByte(a) << 24) | (rgb & 0xFFFFFF);
    }
}
