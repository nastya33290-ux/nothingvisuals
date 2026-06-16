package nothing.system.nothingvisuals.gui.widget;

import net.minecraft.client.gui.DrawContext;
import nothing.system.nothingvisuals.gui.UiRenderer;
import nothing.system.nothingvisuals.gui.render.Theme;

/** iOS-переключатель: корпус 37x17 (corner 15), кружок 11x11, анимация позиции 0..1. */
public final class Toggle {
    private Toggle() {}

    public static final int W = 37;
    public static final int H = 17;
    public static final int KNOB = 13;
    private static final int MARGIN = 2;

    /** anim: 0 = выкл (кружок слева), 1 = вкл (кружок справа). */
    public static void render(DrawContext ctx, int x, int y, float anim, float alpha) {
        int body = lerpColor(Theme.TOG_BODY_OFF, Theme.TOG_BODY_ON, anim);
        UiRenderer.roundedRect(ctx, x, y, W, H, H, Theme.a(body, alpha * 0.95f));
        int knobX = Math.round(x + MARGIN + (W - KNOB - MARGIN * 2) * anim);
        int knobY = y + (H - KNOB) / 2;
        UiRenderer.roundedRect(ctx, knobX, knobY, KNOB, KNOB, KNOB, Theme.a(Theme.TOG_KNOB, alpha));
    }

    public static boolean hit(double mx, double my, int x, int y) {
        return mx >= x && mx <= x + W && my >= y && my <= y + H;
    }

    private static int lerpColor(int a, int b, float t) {
        t = Math.max(0f, Math.min(1f, t));
        int ar = (a >> 16) & 0xFF, ag = (a >> 8) & 0xFF, ab = a & 0xFF;
        int br = (b >> 16) & 0xFF, bg = (b >> 8) & 0xFF, bb = b & 0xFF;
        return ((int)(ar + (br - ar) * t) << 16) | ((int)(ag + (bg - ag) * t) << 8) | (int)(ab + (bb - ab) * t);
    }
}
