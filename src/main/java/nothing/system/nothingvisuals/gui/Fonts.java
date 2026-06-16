package nothing.system.nothingvisuals.gui;

import net.minecraft.text.MutableText;
import net.minecraft.text.Style;
import net.minecraft.text.StyleSpriteSource;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;

/**
 * Хелпер для рендера текста шрифтом Inter.
 * Шрифт зарегистрирован провайдером assets/nothingvisuals/font/inter.json.
 */
public final class Fonts {
    private Fonts() {}

    /** Идентификатор кастомного шрифта Inter. */
    public static final Identifier INTER = Identifier.of("nothingvisuals", "inter");

    /** Источник шрифта для Style (в 1.21.11 withFont принимает StyleSpriteSource). */
    public static final StyleSpriteSource INTER_FONT = new StyleSpriteSource.Font(INTER);

    /** Текст из строки со шрифтом Inter. */
    public static MutableText inter(String text) {
        return Text.literal(text).setStyle(Style.EMPTY.withFont(INTER_FONT));
    }

    /** Применить шрифт Inter к существующему тексту. */
    public static MutableText inter(MutableText text) {
        return text.setStyle(text.getStyle().withFont(INTER_FONT));
    }
}
