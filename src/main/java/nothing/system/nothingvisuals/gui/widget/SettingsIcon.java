package nothing.system.nothingvisuals.gui.widget;

import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;
import nothing.system.nothingvisuals.gui.render.Theme;

/** Иконка шестерёнки настроек. */
public final class SettingsIcon {
    private SettingsIcon() {}

    public static final Identifier TEX = Identifier.of("nothingvisuals", "textures/icons/settings.png");
    public static final int SIZE = 12;

    public static void render(DrawContext ctx, int x, int y, float alpha, boolean hover) {
        int tint = Theme.a(0xFFFFFF, hover ? alpha : alpha * 0.7f);
        ctx.drawTexture(RenderPipelines.GUI_TEXTURED, TEX, x, y, 0f, 0f, SIZE, SIZE, SIZE, SIZE, tint);
    }

    public static boolean hit(double mx, double my, int x, int y) {
        return mx >= x - 2 && mx <= x + SIZE + 2 && my >= y - 2 && my <= y + SIZE + 2;
    }
}
