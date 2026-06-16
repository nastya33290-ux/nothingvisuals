package pro.pulsevisual.render;

import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;
import org.joml.Matrix3x2fStack;

/**
 * Рисует логотип в боксе 21×18 с фиолетовым drop shadow.
 *
 * <p>Исходник logo.png был .ico 32×27 (сконвертирован в PNG). На экран выводится
 * с масштабированием в дизайн-бокс {@link #WIDTH}×{@link #HEIGHT} через 2D-матрицу
 * (Matrix3x2fStack — система GUI 1.21.6+).
 *
 * <p>ТЗ тени логотипа: Spread 0, Blur 4, X2 Y4, #5146A3 25%. Мягкая тень
 * имитируется несколькими полупрозрачными «оттисками» силуэта со смещением.
 */
public final class LogoRenderer {
    private LogoRenderer() {}

    private static final Identifier LOGO = Identifier.of("pulsevisual", "textures/logo.png");

    public static final int WIDTH = 21;
    public static final int HEIGHT = 18;

    private static final int TEX_W = 32;
    private static final int TEX_H = 27;

    private static final int SHADOW_DX = 2;
    private static final int SHADOW_DY = 4;
    private static final int SHADOW_RGB = 0x5146A3;

    private static final int[][] TAPS = {
            {0, 0}, {1, 0}, {-1, 0}, {0, 1}, {0, -1}, {1, 1}, {-1, 1}
    };

    public static void draw(DrawContext ctx, int x, int y, float alpha) {
        float a = clamp01(alpha);

        int perTapA = clampByte(Math.round(0x40 / (float) TAPS.length * 2f * a));
        int shadowColor = (perTapA << 24) | SHADOW_RGB;
        for (int[] tap : TAPS) {
            blit(ctx, x + SHADOW_DX + tap[0], y + SHADOW_DY + tap[1], shadowColor);
        }

        int la = clampByte(Math.round(255 * a));
        blit(ctx, x, y, (la << 24) | 0xFFFFFF);
    }

    private static void blit(DrawContext ctx, int dx, int dy, int color) {
        Matrix3x2fStack m = ctx.getMatrices();
        m.pushMatrix();
        m.translate((float) dx, (float) dy);
        m.scale(WIDTH / (float) TEX_W, HEIGHT / (float) TEX_H);
        ctx.drawTexture(
                RenderPipelines.GUI_TEXTURED, LOGO,
                0, 0, 0f, 0f, TEX_W, TEX_H, TEX_W, TEX_H,
                color
        );
        m.popMatrix();
    }

    private static float clamp01(float v) {
        return v < 0f ? 0f : (v > 1f ? 1f : v);
    }

    private static int clampByte(int v) {
        return v < 0 ? 0 : Math.min(v, 255);
    }
}
