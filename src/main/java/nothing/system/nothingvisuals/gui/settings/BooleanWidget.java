package nothing.system.nothingvisuals.gui.settings;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import nothing.system.nothingvisuals.gui.Fonts;
import nothing.system.nothingvisuals.gui.widget.Toggle;
import nothing.system.nothingvisuals.gui.render.Theme;
import nothing.system.nothingvisuals.module.setting.Setting;

/** Boolean: подпись слева + мини-тоггл справа. */
public final class BooleanWidget {
    private BooleanWidget() {}

    public static void render(DrawContext ctx, TextRenderer tr, Setting.Bool b, int x, int y, int w, float alpha) {
        ctx.drawText(tr, Fonts.inter(b.getName()), x, y + (Toggle.H - tr.fontHeight) / 2 + 1,
                Theme.a(Theme.FG, alpha), false);
        Toggle.render(ctx, x + w - Toggle.W, y, b.getValue() ? 1f : 0f, alpha);
    }
}
