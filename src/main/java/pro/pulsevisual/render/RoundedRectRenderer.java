package pro.pulsevisual.render;

import net.minecraft.client.texture.NativeImage;
import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.texture.NativeImageBackedTexture;
import net.minecraft.util.Identifier;

/**
 * Рисует фон-пилюлю watermark: скруглённый прямоугольник 260×37 (corner radius 17)
 * с мягким drop shadow (Spread 4.5, Blur 8, X0 Y1, чёрный 25%).
 *
 * <p><b>Почему текстура, а не GPU core-shader?</b> В Minecraft 1.21.6+ система
 * GUI-рендера полностью переписана (GuiRenderState/GuiRenderer, 2D-матрицы
 * Matrix3x2f). Кастомный core-shader GUI-элемент теперь требует реализации
 * внутреннего {@code GuiElementRenderState}, чьи точные маппинги нельзя
 * проверить без компиляции против 1.21.11. Чтобы тест работал надёжно, ровно
 * та же SDF-математика (см. GLSL-референс в {@code assets/.../shaders/core})
 * считается один раз на CPU и запекается в текстуру с антиалиасингом и
 * supersample×{@link #SS}. Визуально результат идентичен GPU-варианту.
 */
public final class RoundedRectRenderer {
    private RoundedRectRenderer() {}

    public static final int WIDTH = 260;
    public static final int HEIGHT = 37;

    /** Запас под мягкую тень (Blur 8 + Spread 4.5 + offset). */
    private static final int PAD = 16;
    /** Supersampling при запекании — для гладких краёв на больших GUI scale. */
    private static final int SS = 3;

    /** Размер текстуры в дизайн-пикселях (без supersample). */
    private static final int TW = WIDTH + PAD * 2;   // 292
    private static final int TH = HEIGHT + PAD * 2;   // 69

    // Параметры дизайна (как в GLSL-референсе)
    private static final float RADIUS = 17f;
    private static final float AA = 1.2f;
    private static final float SH_OFF_X = 0f, SH_OFF_Y = 0.5f;
    private static final float SH_BLUR = 4f, SH_SPREAD = 2.25f, SH_ALPHA = 0.125f;
    private static final int PILL_RGB = 0x0C0C14;
    private static final float PILL_OPACITY = 0.85f;

    private static final Identifier TEXTURE = Identifier.of("pulsevisual", "dynamic/pill");
    private static boolean baked = false;

    /**
     * @param x левый край пилюли
     * @param y верхний край пилюли
     * @param alpha общая прозрачность [0..1] (fade)
     */
    public static void draw(DrawContext ctx, float x, float y, float alpha) {
        ensureBaked();
        int tint = (alphaByte(alpha) << 24) | 0xFFFFFF;
        int dx = Math.round(x) - PAD;
        int dy = Math.round(y) - PAD;
        // Рисуем всю запечённую текстуру (UV 0..1) в дизайн-бокс TW×TH.
        ctx.drawTexture(
                RenderPipelines.GUI_TEXTURED, TEXTURE,
                dx, dy, 0f, 0f, TW, TH, TW, TH,
                tint
        );
    }

    private static synchronized void ensureBaked() {
        if (baked) {
            return;
        }
        int w = TW * SS;
        int h = TH * SS;
        NativeImage img = new NativeImage(NativeImage.Format.RGBA, w, h, false);

        float cx = TW / 2f;
        float cy = TH / 2f;

        for (int py = 0; py < h; py++) {
            for (int px = 0; px < w; px++) {
                // Дизайн-координата центра текселя относительно центра пилюли
                float dx = (px + 0.5f) / SS - cx;
                float dy = (py + 0.5f) / SS - cy;

                // Заливка
                float dFill = sdRoundBox(dx, dy, 130f, 18.5f, RADIUS);
                float fillA = 1f - smoothstep(0f, AA, dFill);
                float fillAlpha = PILL_OPACITY * fillA;

                // Тень
                float dSh = sdRoundBox(dx - SH_OFF_X, dy - SH_OFF_Y,
                        130f + SH_SPREAD, 18.5f + SH_SPREAD, RADIUS + SH_SPREAD);
                float shadowAlpha = (1f - smoothstep(0f, SH_BLUR, dSh)) * SH_ALPHA;

                // Композит: fill over shadow (straight alpha)
                float outA = fillAlpha + shadowAlpha * (1f - fillAlpha);
                int argb;
                if (outA <= 0.0001f) {
                    argb = 0;
                } else {
                    float fr = ((PILL_RGB >> 16) & 0xFF) / 255f;
                    float fg = ((PILL_RGB >> 8) & 0xFF) / 255f;
                    float fb = (PILL_RGB & 0xFF) / 255f;
                    // тень чёрная -> вклад только от заливки
                    float r = fr * fillAlpha / outA;
                    float g = fg * fillAlpha / outA;
                    float b = fb * fillAlpha / outA;
                    argb = (clampByte(Math.round(outA * 255f)) << 24)
                            | (clampByte(Math.round(r * 255f)) << 16)
                            | (clampByte(Math.round(g * 255f)) << 8)
                            | clampByte(Math.round(b * 255f));
                }
                img.setColorArgb(px, py, argb);
            }
        }

        NativeImageBackedTexture tex = new NativeImageBackedTexture(() -> "pulsevisual_pill", img);
        MinecraftClient.getInstance().getTextureManager().registerTexture(TEXTURE, tex);
        baked = true;
    }

    /** SDF скруглённого прямоугольника (как в GLSL). */
    private static float sdRoundBox(float px, float py, float bx, float by, float r) {
        float qx = Math.abs(px) - bx + r;
        float qy = Math.abs(py) - by + r;
        float outside = (float) Math.hypot(Math.max(qx, 0f), Math.max(qy, 0f));
        float inside = Math.min(Math.max(qx, qy), 0f);
        return inside + outside - r;
    }

    private static float smoothstep(float edge0, float edge1, float x) {
        float t = clamp01((x - edge0) / (edge1 - edge0));
        return t * t * (3f - 2f * t);
    }

    private static float clamp01(float v) {
        return v < 0f ? 0f : (v > 1f ? 1f : v);
    }

    private static int alphaByte(float a) {
        return clampByte(Math.round(clamp01(a) * 255f));
    }

    private static int clampByte(int v) {
        return v < 0 ? 0 : Math.min(v, 255);
    }
}
