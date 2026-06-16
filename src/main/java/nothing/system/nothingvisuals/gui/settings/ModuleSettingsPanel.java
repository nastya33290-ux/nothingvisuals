package nothing.system.nothingvisuals.gui.settings;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import nothing.system.nothingvisuals.gui.Fonts;
import nothing.system.nothingvisuals.gui.UiRenderer;
import nothing.system.nothingvisuals.gui.render.Theme;
import nothing.system.nothingvisuals.module.Module;
import nothing.system.nothingvisuals.module.setting.Setting;

import java.util.List;

/**
 * Окно настроек модуля (по тех. описанию).
 * Заголовок-пилюля слева сверху, красный крест справа сверху,
 * далее настройки: Selector (чипсы) и Slider (трек + кружок + проценты).
 */
public final class ModuleSettingsPanel {
    private ModuleSettingsPanel() {}

    public static final int W = 230;        // подогнан под содержимое (ТЗ-150 слишком узко для слайдера)
    public static final int PAD = 10;
    public static final int TITLE_H = 28;
    public static final int CLOSE_D = 21;
    private static final int ROW_GAP = 14;

    public static int height(Module m) {
        int h = PAD + TITLE_H + 12;
        for (Setting<?> s : m.settings()) h += rowHeight(s) + ROW_GAP;
        return h + PAD;
    }

    private static int rowHeight(Setting<?> s) {
        if (s instanceof Setting.Selector) return 60;
        if (s instanceof Setting.Slider)   return 26;
        return 20; // bool
    }

    public static void render(DrawContext ctx, TextRenderer tr, Module m, int x, int y, int mx, int my, float alpha) {
        int h = height(m);
        UiRenderer.roundedRect(ctx, x, y, W, h, 15, Theme.a(Theme.SET_BG, alpha * 0.92f));

        // Заголовок-пилюля
        String title = m.name();
        int titleW = Math.max(66, tr.getWidth(Fonts.inter(title)) + 22);
        UiRenderer.roundedRect(ctx, x + PAD, y + PAD, titleW, TITLE_H, 15, Theme.a(Theme.SET_TITLE, alpha * 0.85f));
        ctx.drawText(tr, Fonts.inter(title), x + PAD + 11, y + PAD + (TITLE_H - tr.fontHeight) / 2 + 1,
                Theme.a(Theme.FG, alpha), false);

        // Крест-закрытие (круг + красный X)
        int cx = x + W - PAD - CLOSE_D;
        int cyy = y + PAD + (TITLE_H - CLOSE_D) / 2;
        boolean closeHover = mx >= cx && mx <= cx + CLOSE_D && my >= cyy && my <= cyy + CLOSE_D;
        UiRenderer.roundedRect(ctx, cx, cyy, CLOSE_D, CLOSE_D, CLOSE_D / 2, Theme.a(Theme.SET_TITLE, alpha * 0.85f));
        float ccx = cx + CLOSE_D / 2f, ccy = cyy + CLOSE_D / 2f, arm = CLOSE_D * 0.42f;
        int xcol = Theme.a(closeHover ? 0xFF8A86 : Theme.DANGER, alpha);
        UiRenderer.rotatedBar(ctx, ccx, ccy, arm, 1.6f, (float) (Math.PI / 4), xcol);
        UiRenderer.rotatedBar(ctx, ccx, ccy, arm, 1.6f, (float) (-Math.PI / 4), xcol);

        int iy = y + PAD + TITLE_H + 12;
        for (Setting<?> s : m.settings()) {
            if (s instanceof Setting.Selector sel) SelectorWidget.render(ctx, tr, sel, x + PAD, iy, W - PAD * 2, mx, my, alpha);
            else if (s instanceof Setting.Slider sl) SliderWidget.render(ctx, tr, sl, x + PAD, iy, W - PAD * 2, alpha);
            else if (s instanceof Setting.Bool b)    BooleanWidget.render(ctx, tr, b, x + PAD, iy, W - PAD * 2, alpha);
            iy += rowHeight(s) + ROW_GAP;
        }
    }

    /** @return 1=close, 2=drag header, 3=обработано настройкой, 0=мимо */
    public static int onClick(Module m, int x, int y, double mx, double my) {
        int cx = x + W - PAD - CLOSE_D;
        int cyy = y + PAD + (TITLE_H - CLOSE_D) / 2;
        if (mx >= cx && mx <= cx + CLOSE_D && my >= cyy && my <= cyy + CLOSE_D) return 1;
        if (my >= y && my <= y + PAD + TITLE_H && mx >= x && mx <= x + W) return 2;

        int iy = y + PAD + TITLE_H + 12;
        for (Setting<?> s : m.settings()) {
            int rh = rowHeight(s);
            if (my >= iy && my <= iy + rh && mx >= x + PAD && mx <= x + W - PAD) {
                if (s instanceof Setting.Selector sel) { SelectorWidget.onClick(sel, x + PAD, iy, W - PAD * 2, mx, my); return 3; }
                if (s instanceof Setting.Slider sl)    { SliderWidget.setByX(sl, x + PAD, W - PAD * 2, mx); return 3; }
                if (s instanceof Setting.Bool b)       { b.setValue(!b.getValue()); return 3; }
            }
            iy += rh + ROW_GAP;
        }
        int h = height(m);
        return (mx >= x && mx <= x + W && my >= y && my <= y + h) ? 3 : 0;
    }

    public static boolean onDragSlider(Module m, int x, int y, double mx, double my) {
        int iy = y + PAD + TITLE_H + 12;
        for (Setting<?> s : m.settings()) {
            int rh = rowHeight(s);
            if (s instanceof Setting.Slider sl && my >= iy - 6 && my <= iy + rh + 6) {
                SliderWidget.setByX(sl, x + PAD, W - PAD * 2, mx);
                return true;
            }
            iy += rh + ROW_GAP;
        }
        return false;
    }
}
