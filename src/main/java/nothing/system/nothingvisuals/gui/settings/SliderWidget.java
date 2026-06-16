package nothing.system.nothingvisuals.gui.settings;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gui.DrawContext;
import nothing.system.nothingvisuals.gui.Fonts;
import nothing.system.nothingvisuals.gui.UiRenderer;
import nothing.system.nothingvisuals.gui.render.Theme;
import nothing.system.nothingvisuals.module.setting.Setting;

/** Слайдер: подпись сверху, трек (corner 30) + белый кружок 9x9, проценты справа. */
public final class SliderWidget {
    private SliderWidget() {}

    private static final int TRACK_H = 6;
    private static final int KNOB = 9;
    private static final int PCT_W = 26;

    public static void render(DrawContext ctx, TextRenderer tr, Setting.Slider s, int x, int y, int w, float alpha) {
        ctx.drawText(tr, Fonts.inter(s.getName()), x, y, Theme.a(Theme.MUTED, alpha), false);

        int trackY = y + 13;
        int trackW = w - PCT_W - 4;
        UiRenderer.roundedRect(ctx, x, trackY, trackW, TRACK_H, 30, Theme.a(Theme.SET_SLIDER, alpha * 0.85f));

        float frac = (float) ((s.getValue() - s.getMin()) / (s.getMax() - s.getMin()));
        frac = Math.max(0f, Math.min(1f, frac));
        int fillW = Math.max(KNOB, Math.round(trackW * frac));
        UiRenderer.roundedRect(ctx, x, trackY, fillW, TRACK_H, 30, Theme.a(Theme.SELECT_RING, alpha * 0.55f));
        int knobX = x + Math.round((trackW - KNOB) * frac);
        int knobY = trackY + (TRACK_H - KNOB) / 2;
        UiRenderer.roundedRect(ctx, knobX, knobY, KNOB, KNOB, KNOB / 2, Theme.a(0xFFFFFF, alpha));

        String pct = Math.round(frac * 100) + "%";
        UiRenderer.roundedRect(ctx, x + trackW + 4, trackY - 2, PCT_W, 10, 4, Theme.a(Theme.SET_PCT_BG, alpha * 0.95f));
        ctx.drawText(tr, Fonts.inter(pct), x + trackW + 8, trackY - 1, Theme.a(Theme.FG, alpha), false);
    }

    public static void setByX(Setting.Slider s, int x, int w, double mx) {
        int trackW = w - PCT_W - 4;
        double frac = Math.max(0, Math.min(1, (mx - x) / (double) trackW));
        double raw = s.getMin() + (s.getMax() - s.getMin()) * frac;
        double step = s.getStep();
        if (step > 0) raw = Math.round(raw / step) * step;
        s.setValue(raw);
    }
}
