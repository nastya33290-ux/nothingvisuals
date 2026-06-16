package nothing.system.nothingvisuals.gui.widget;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import nothing.system.nothingvisuals.gui.Fonts;
import nothing.system.nothingvisuals.gui.UiRenderer;
import nothing.system.nothingvisuals.gui.render.Theme;

/** Строка модуля: пилюля 166x31 (corner 13), имя слева, переключатель справа, иконка настроек. */
public final class ModulePill {
    private ModulePill() {}

    public static final int W = 166;
    public static final int H = 31;
    private static final int NAME_PAD = 10;
    private static final int TOG_PAD = 10;
    private static final int GEAR_GAP = 12;

    public static int toggleX(int x) { return x + W - TOG_PAD - Toggle.W; }
    public static int toggleY(int y) { return y + (H - Toggle.H) / 2; }

    /** Иконка настроек — всегда слева от переключателя (внутри пилюли). */
    public static int gearX(int x, boolean active) {
        return toggleX(x) - GEAR_GAP - SettingsIcon.SIZE;
    }
    public static int gearY(int y) { return y + (H - SettingsIcon.SIZE) / 2; }

    public static void render(DrawContext ctx, TextRenderer tr, int x, int y,
                              String name, boolean active, float toggleAnim, boolean gearHover, float alpha) {
        int bg = active ? Theme.MOD_ACTIVE : Theme.MOD_INACTIVE;
        UiRenderer.roundedRect(ctx, x, y, W, H, 13, Theme.a(bg, alpha * 0.94f));

        int nameColor = active ? Theme.FG : Theme.MUTED;
        ctx.drawText(tr, Fonts.inter(name), x + NAME_PAD, y + (H - tr.fontHeight) / 2 + 1,
                Theme.a(nameColor, alpha), false);

        Toggle.render(ctx, toggleX(x), toggleY(y), toggleAnim, alpha);
        SettingsIcon.render(ctx, gearX(x, active), gearY(y), alpha, gearHover);
    }

    public static boolean hit(double mx, double my, int x, int y) {
        return mx >= x && mx <= x + W && my >= y && my <= y + H;
    }
}
