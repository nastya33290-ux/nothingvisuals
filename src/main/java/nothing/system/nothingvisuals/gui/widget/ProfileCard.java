package nothing.system.nothingvisuals.gui.widget;

import net.minecraft.client.font.TextRenderer;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.util.Identifier;
import nothing.system.nothingvisuals.gui.Fonts;
import nothing.system.nothingvisuals.gui.UiRenderer;
import nothing.system.nothingvisuals.gui.render.Theme;

/** Нижняя капсула профиля: голова скина, ник, кривая палочка и "developer". */
public final class ProfileCard {
    private ProfileCard() {}

    public static final int W = 98;
    public static final int H = 31;
    private static final int AV_D = 20;

    public static void render(DrawContext ctx, TextRenderer tr, int x, int y, String nick, Identifier skin, float alpha) {
        UiRenderer.roundedRect(ctx, x, y, W, H, 30, Theme.a(Theme.PROFILE_RGB, alpha * 0.9f));

        int avX = x + 4;
        int avY = y + (H - AV_D) / 2;
        // подложка
        UiRenderer.roundedRect(ctx, avX, avY, AV_D, AV_D, 6, Theme.a(Theme.AVATAR_RGB, alpha * 0.9f));
        if (skin != null) {
            int tint = Theme.a(0xFFFFFF, alpha);
            // лицо (8,8,8x8) и шляпа (40,8,8x8) из 64x64
            ctx.drawTexture(RenderPipelines.GUI_TEXTURED, skin, avX, avY, 8f, 8f, AV_D, AV_D, 8, 8, 64, 64, tint);
            ctx.drawTexture(RenderPipelines.GUI_TEXTURED, skin, avX, avY, 40f, 8f, AV_D, AV_D, 8, 8, 64, 64, tint);
        }

        int textX = avX + AV_D + 6;
        // ник сверху
        ctx.drawText(tr, Fonts.inter(nick), textX, y + 6, Theme.a(Theme.MUTED, alpha * 0.85f), false);
        // кривая палочка
        UiRenderer.rotatedBar(ctx, textX + 12, y + 17, 14, 1.1f, (float) Math.toRadians(-12),
                Theme.a(Theme.FAINT, alpha * 0.6f));
        // developer снизу-справа
        String dev = "developer";
        ctx.drawText(tr, Fonts.inter(dev), x + W - tr.getWidth(Fonts.inter(dev)) - 7, y + 19,
                Theme.a(Theme.FAINT, alpha * 0.75f), false);
    }
}
