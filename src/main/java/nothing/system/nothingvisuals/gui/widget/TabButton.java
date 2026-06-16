package nothing.system.nothingvisuals.gui.widget;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import nothing.system.nothingvisuals.gui.Fonts;
import nothing.system.nothingvisuals.gui.UiRenderer;
import nothing.system.nothingvisuals.gui.render.Theme;

/** Кнопка вкладки: внешняя капсула 98x31, внутренняя 86x24, бейдж буквы 23x18. */
public final class TabButton {
    private TabButton() {}

    public static final int OUTER_W = 98;
    public static final int OUTER_H = 31;
    public static final int INNER_W = 86;
    public static final int INNER_H = 24;
    public static final int BADGE_W = 23;
    public static final int BADGE_H = 18;

    public static void render(DrawContext ctx, TextRenderer tr, int x, int y,
                              String letter, String label, boolean active, boolean hover, float alpha) {
        // внешняя капсула
        UiRenderer.roundedRect(ctx, x, y, OUTER_W, OUTER_H, 30, Theme.a(Theme.TAB_OUTER, alpha * 0.85f));
        // внутренняя
        int innerX = x + (OUTER_W - INNER_W) / 2;
        int innerY = y + (OUTER_H - INNER_H) / 2;
        int innerColor = active ? Theme.TAB_INNER : Theme.TAB_INNER_ALT;
        UiRenderer.roundedRect(ctx, innerX, innerY, INNER_W, INNER_H, 15, Theme.a(innerColor, alpha * 0.85f));
        // бейдж буквы (слева +3)
        int badgeX = innerX + 3;
        int badgeY = innerY + (INNER_H - BADGE_H) / 2;
        int badgeColor = active ? Theme.TAB_BADGE : Theme.TAB_BADGE_ALT;
        UiRenderer.roundedRect(ctx, badgeX, badgeY, BADGE_W, BADGE_H, 15, Theme.a(badgeColor, alpha * 0.85f));
        // буква
        int lw = tr.getWidth(Fonts.inter(letter));
        ctx.drawText(tr, Fonts.inter(letter),
                badgeX + (BADGE_W - lw) / 2, badgeY + (BADGE_H - tr.fontHeight) / 2 + 1,
                Theme.a(Theme.FG, alpha), false);
        // текст вкладки — по центру внутренней капсулы (со сдвигом вправо за бейдж)
        int textColor = active ? Theme.FG : Theme.MUTED;
        int tx = badgeX + BADGE_W + 8;
        ctx.drawText(tr, Fonts.inter(label), tx, innerY + (INNER_H - tr.fontHeight) / 2 + 1,
                Theme.a(textColor, alpha), false);
    }

    public static boolean hit(double mx, double my, int x, int y) {
        return mx >= x && mx <= x + OUTER_W && my >= y && my <= y + OUTER_H;
    }
}
