package pro.pulsevisual.font;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.text.Style;
import net.minecraft.text.StyleSpriteSource;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import org.joml.Matrix3x2fStack;

/**
 * Кастомные шрифты Inter и отрисовка текста произвольного размера в пикселях.
 *
 * <p>Идентификаторы соответствуют JSON-определениям в
 * {@code assets/pulsevisual/font/*.json} (TTF-провайдеры на файлы Inter).
 *
 * <p>Базовая высота строки MC = 9px. Чтобы получить нужный размер (13px / 10px),
 * текст масштабируется 2D-матрицей (Matrix3x2fStack — система GUI 1.21.6+).
 * Это даёт точный контроль высоты; резкость обеспечивает oversample в TTF-провайдере.
 */
public final class Fonts {
    private Fonts() {}

    public static final Identifier REGULAR = Identifier.of("pulsevisual", "inter_regular");
    public static final Identifier MEDIUM = Identifier.of("pulsevisual", "inter_medium");
    public static final Identifier SEMIBOLD = Identifier.of("pulsevisual", "inter_semibold");
    public static final Identifier BOLD = Identifier.of("pulsevisual", "inter_bold");

    private static final float BASE = 9f;

    public static Text styled(String text, Identifier font) {
        return Text.literal(text).setStyle(Style.EMPTY.withFont(new StyleSpriteSource.Font(font)));
    }

    /** Ширина строки в пикселях при заданном размере. */
    public static float width(TextRenderer tr, String text, Identifier font, float sizePx) {
        return tr.getWidth(styled(text, font)) * (sizePx / BASE);
    }

    /**
     * Рисует текст: левый край на {@code x}, вертикальный центр на {@code centerY}.
     *
     * @param sizePx     желаемая высота шрифта (например 13 или 10)
     * @param color      ARGB (альфа должна быть ненулевой — требование 1.21.6+)
     * @param extraScale доп. множитель масштаба для bump-анимации (обычно 1.0)
     */
    public static void draw(DrawContext ctx, TextRenderer tr, String text, Identifier font,
                            float x, float centerY, float sizePx, int color, float extraScale) {
        Text styled = styled(text, font);
        float baseScale = sizePx / BASE;
        float scale = baseScale * extraScale;

        float baseWidth = tr.getWidth(styled) * baseScale;   // ширина при extraScale = 1
        float cellH = BASE * scale;

        // bump «раздувает» текст вокруг нормального центра; при extraScale=1 левый край на x
        float left = x + baseWidth * (1f - extraScale) / 2f;
        float top = centerY - cellH / 2f;

        Matrix3x2fStack m = ctx.getMatrices();
        m.pushMatrix();
        m.translate(left, top);
        m.scale(scale, scale);
        ctx.drawText(tr, styled, 0, 0, color, false);
        m.popMatrix();
    }
}
