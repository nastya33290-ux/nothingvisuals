package nothing.system.nothingvisuals.gui.settings;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import nothing.system.nothingvisuals.gui.Fonts;
import nothing.system.nothingvisuals.gui.UiRenderer;
import nothing.system.nothingvisuals.gui.render.Theme;
import nothing.system.nothingvisuals.module.setting.Setting;

/** Селектор: подпись + чипсы (выбранный — SET_CHIP_ON, иначе SET_CHIP_OFF), wrap по строкам. */
public final class SelectorWidget {
    private SelectorWidget() {}

    private static final int CHIP_H = 12;
    private static final int CHIP_PAD = 6;
    private static final int GAP = 6;
    private static final int ROW_GAP = 5;

    public static void render(DrawContext ctx, TextRenderer tr, Setting.Selector s, int x, int y, int w, int mx, int my, float alpha) {
        ctx.drawText(tr, Fonts.inter(s.getName()), x, y, Theme.a(Theme.MUTED, alpha), false);
        int cy = y + 14;
        int cx = x;
        for (String opt : s.options()) {
            int cw = tr.getWidth(Fonts.inter(opt)) + CHIP_PAD * 2;
            if (cx + cw > x + w) { cx = x; cy += CHIP_H + ROW_GAP; }
            boolean on = s.isSelected(opt);
            int bg = on ? Theme.SET_CHIP_ON : Theme.SET_CHIP_OFF;
            UiRenderer.roundedRect(ctx, cx, cy, cw, CHIP_H, 20, Theme.a(bg, alpha * 0.85f));
            ctx.drawText(tr, Fonts.inter(opt), cx + CHIP_PAD, cy + (CHIP_H - tr.fontHeight) / 2 + 1,
                    Theme.a(on ? Theme.FG : Theme.MUTED, alpha), false);
            cx += cw + GAP;
        }
    }

    public static void onClick(Setting.Selector s, int x, int y, int w, double mx, double my) {
        net.minecraft.client.font.TextRenderer tr = net.minecraft.client.MinecraftClient.getInstance().textRenderer;
        int cy = y + 14;
        int cx = x;
        for (String opt : s.options()) {
            int cw = tr.getWidth(Fonts.inter(opt)) + CHIP_PAD * 2;
            if (cx + cw > x + w) { cx = x; cy += CHIP_H + ROW_GAP; }
            if (mx >= cx && mx <= cx + cw && my >= cy && my <= cy + CHIP_H) { s.toggleOption(opt); return; }
            cx += cw + GAP;
        }
    }
}
