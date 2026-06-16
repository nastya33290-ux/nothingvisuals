package nothing.system.nothingvisuals.gui.menu;

import net.minecraft.client.MinecraftClient;
import net.minecraft.client.gl.RenderPipelines;
import net.minecraft.client.gui.Click;
import net.minecraft.client.gui.DrawContext;
import net.minecraft.client.gui.screen.Screen;
import net.minecraft.text.Text;
import net.minecraft.util.Identifier;
import nothing.system.nothingvisuals.gui.Anim;
import nothing.system.nothingvisuals.gui.SettingsState;
import nothing.system.nothingvisuals.gui.UiRenderer;
import nothing.system.nothingvisuals.gui.render.Theme;
import nothing.system.nothingvisuals.gui.settings.ModuleSettingsPanel;
import nothing.system.nothingvisuals.gui.widget.ModulePill;
import nothing.system.nothingvisuals.gui.widget.ProfileCard;
import nothing.system.nothingvisuals.gui.widget.SettingsIcon;
import nothing.system.nothingvisuals.gui.widget.TabButton;
import nothing.system.nothingvisuals.gui.widget.Toggle;
import nothing.system.nothingvisuals.module.Category;
import nothing.system.nothingvisuals.module.Module;
import nothing.system.nothingvisuals.module.ModuleManager;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

public class NothingMainScreen extends Screen {
    // Дизайн-размеры (513x291)
    private static final int PANEL_W = 513, PANEL_H = 291, PANEL_R = 20;
    private static final int TAB_W = 119;
    private static final int LOGO_D = 88;

    private static final Identifier SATURN = Identifier.of("pulsevisual", "textures/logo.png");

    private static final float OPEN_TIME = 0.30f, CLOSE_TIME = 0.22f;

    private long lastNanos = 0L;
    private float openProgress = 0f;
    private boolean closing = false;
    private float scaleFactor = 1f;
    private int vw, vh;

    private final Map<String, Float> toggleAnim = new HashMap<>();

    private String draggingWin = null;
    private int dragOffX, dragOffY;
    private String draggingSlider = null;

    public NothingMainScreen() { super(Text.literal("NothingVisuals")); }

    private float dt() {
        long now = System.nanoTime();
        float d = lastNanos == 0L ? 1f / 60f : (now - lastNanos) / 1_000_000_000f;
        lastNanos = now;
        return Math.min(d, 0.1f);
    }

    @Override public void close() { if (!closing) closing = true; }

    private void recomputeScale() {
        MinecraftClient mc = MinecraftClient.getInstance();
        double eff = mc != null ? mc.getWindow().getScaleFactor() : 2.0;
        scaleFactor = (float) (SettingsState.get().menuScale / eff);
        vw = Math.round(this.width / scaleFactor);
        vh = Math.round(this.height / scaleFactor);
    }

    private int panelX() { return (vw - PANEL_W) / 2; }
    private int panelY() { return (vh - PANEL_H) / 2; }

    @Override
    public void render(DrawContext ctx, int mouseX, int mouseY, float delta) {
        super.render(ctx, mouseX, mouseY, delta);
        float dt = dt();
        recomputeScale();

        float speed = closing ? 1f / CLOSE_TIME : 1f / OPEN_TIME;
        float target = closing ? 0f : 1f;
        if (Math.abs(openProgress - target) < 0.001f) openProgress = target;
        else openProgress += (target - openProgress > 0 ? 1 : -1) * speed * dt;
        openProgress = Math.max(0f, Math.min(1f, openProgress));
        if (closing && openProgress <= 0.001f) { MinecraftClient.getInstance().setScreen(null); return; }

        float open = Anim.easeOutCubic(openProgress);
        float scale = 0.94f + 0.06f * open;
        float alpha = open;
        UiRenderer.uiScale = scaleFactor * scale;
        UiRenderer.uiScale = scaleFactor * scale;

        int vmx = Math.round(mouseX / scaleFactor);
        int vmy = Math.round(mouseY / scaleFactor);

        ctx.getMatrices().pushMatrix();
        ctx.getMatrices().scale(scaleFactor, scaleFactor);
        ctx.getMatrices().pushMatrix();
        ctx.getMatrices().translate(vw / 2f, vh / 2f);
        ctx.getMatrices().scale(scale, scale);
        ctx.getMatrices().translate(-vw / 2f, -vh / 2f);

        renderBody(ctx, vmx, vmy, dt, alpha);
        renderSettingsWindows(ctx, vmx, vmy, dt, alpha);

        ctx.getMatrices().popMatrix();
        ctx.getMatrices().popMatrix();
    }

    private void renderBody(DrawContext ctx, int vmx, int vmy, float dt, float alpha) {
        int px = panelX(), py = panelY();

        // Сатурн под слоем панели (виден сквозь 85%).
        int lx = px + (PANEL_W - LOGO_D) / 2;
        int ly = py + (PANEL_H - LOGO_D) / 2;
        ctx.drawTexture(RenderPipelines.GUI_TEXTURED, SATURN, lx, ly, 0f, 0f, LOGO_D, LOGO_D, LOGO_D, LOGO_D,
                Theme.a(0xFFFFFF, alpha * 0.9f));

        // Панель (менее прозрачная).
        UiRenderer.roundedRect(ctx, px, py, PANEL_W, PANEL_H, PANEL_R, Theme.a(Theme.PANEL_RGB, alpha * 0.96f));

        // Область вкладок (непрозрачная).
        UiRenderer.roundedRect(ctx, px, py, TAB_W, PANEL_H, PANEL_R, Theme.opaque(Theme.TABAREA_RGB));

        Category active = SettingsState.get().activeCategory;

        // Вкладки.
        int tabX = px + (TAB_W - TabButton.OUTER_W) / 2;
        int tabY = py + 14;
        Category[] cats = Category.values();
        for (int i = 0; i < cats.length; i++) {
            Category c = cats[i];
            int ty = tabY + i * (TabButton.OUTER_H + 10);
            boolean act = c == active;
            TabButton.render(ctx, this.textRenderer, tabX, ty, c.letter(), c.label(), act,
                    TabButton.hit(vmx, vmy, tabX, ty), alpha);
        }

        // Профиль снизу.
        int profX = px + (TAB_W - ProfileCard.W) / 2;
        int profY = py + PANEL_H - 4 - ProfileCard.H;
        String nick = MinecraftClient.getInstance().getSession() != null
                ? MinecraftClient.getInstance().getSession().getUsername() : "Player";
        Identifier skin = null;
        try {
            if (MinecraftClient.getInstance().player != null) {
                skin = MinecraftClient.getInstance().player.getSkin().body().texturePath();
            }
        } catch (Throwable ignored) {}
        ProfileCard.render(ctx, this.textRenderer, profX, profY, nick, skin, alpha);

        // Модули активной вкладки — 2 колонки.
        List<Module> mods = ModuleManager.get().byCategory(active);
        int areaX = px + TAB_W + 14;
        int areaY = py + 14;
        int colGap = 34;
        for (int i = 0; i < mods.size(); i++) {
            Module m = mods.get(i);
            int col = i % 2, row = i / 2;
            int mxp = areaX + col * (ModulePill.W + colGap);
            int myp = areaY + row * (ModulePill.H + 12);

            float t = m.enabled() ? 1f : 0f;
            float v = toggleAnim.getOrDefault(m.name(), t);
            v = Anim.ease(v, t, dt, 0.06f);
            toggleAnim.put(m.name(), v);

            boolean gearHover = m.hasSettings()
                    && SettingsIcon.hit(vmx, vmy, ModulePill.gearX(mxp, m.enabled()), ModulePill.gearY(myp));
            ModulePill.render(ctx, this.textRenderer, mxp, myp, m.name(), m.enabled(), v, gearHover, alpha);
        }
    }

    private void renderSettingsWindows(DrawContext ctx, int vmx, int vmy, float dt, float alpha) {
        var it = SettingsState.get().all().entrySet().iterator();
        while (it.hasNext()) {
            var e = it.next();
            Module m = findByName(e.getKey());
            if (m == null) { it.remove(); continue; }
            SettingsState.Window w = e.getValue();

            float spd = w.closing ? 1f / 0.16f : 1f / 0.18f;
            float tgt = w.closing ? 0f : 1f;
            w.openProgress += (tgt - w.openProgress > 0 ? 1 : -1) * spd * dt;
            w.openProgress = Math.max(0f, Math.min(1f, w.openProgress));
            if (w.closing && w.openProgress <= 0.001f) { it.remove(); continue; }

            float wa = alpha * Anim.easeOutCubic(w.openProgress);
            float ws = 0.95f + 0.05f * Anim.easeOutCubic(w.openProgress);
            int hh = ModuleSettingsPanel.height(m);
            ctx.getMatrices().pushMatrix();
            ctx.getMatrices().translate(w.x + ModuleSettingsPanel.W / 2f, w.y + hh / 2f);
            ctx.getMatrices().scale(ws, ws);
            ctx.getMatrices().translate(-(w.x + ModuleSettingsPanel.W / 2f), -(w.y + hh / 2f));
            ModuleSettingsPanel.render(ctx, this.textRenderer, m, w.x, w.y, vmx, vmy, wa);
            ctx.getMatrices().popMatrix();
        }
    }

    private Module findByName(String n) {
        for (Module m : ModuleManager.get().all()) if (m.name().equals(n)) return m;
        return null;
    }

    private void openSettings(Module m) {
        int px = panelX(), py = panelY();
        int defX = px + PANEL_W + 12;
        int defY = py;
        SettingsState.get().toggle(m, defX, defY);
    }

    @Override
    public boolean mouseClicked(Click click, boolean doubled) {
        if (closing) return true;
        recomputeScale();
        double mx = click.x() / scaleFactor;
        double my = click.y() / scaleFactor;
        int button = click.button();

        // 1) Окна настроек.
        for (var e : new ArrayList<>(SettingsState.get().all().entrySet())) {
            Module m = findByName(e.getKey());
            if (m == null) continue;
            SettingsState.Window w = e.getValue();
            if (w.closing) continue;
            int act = ModuleSettingsPanel.onClick(m, w.x, w.y, mx, my);
            if (act == 1) { w.closing = true; ModuleManager.get().save(); return true; }
            if (act == 2) { draggingWin = m.name(); dragOffX = (int)(mx - w.x); dragOffY = (int)(my - w.y); return true; }
            if (act == 3) { draggingSlider = m.name(); ModuleManager.get().save(); return true; }
        }

        int px = panelX(), py = panelY();

        // 2) Вкладки.
        int tabX = px + (TAB_W - TabButton.OUTER_W) / 2;
        int tabY = py + 14;
        Category[] cats = Category.values();
        for (int i = 0; i < cats.length; i++) {
            int ty = tabY + i * (TabButton.OUTER_H + 10);
            if (TabButton.hit(mx, my, tabX, ty)) { SettingsState.get().activeCategory = cats[i]; return true; }
        }

        // 3) Модули.
        Category active = SettingsState.get().activeCategory;
        List<Module> mods = ModuleManager.get().byCategory(active);
        int areaX = px + TAB_W + 14;
        int areaY = py + 14;
        int colGap = 34;
        for (int i = 0; i < mods.size(); i++) {
            Module m = mods.get(i);
            int col = i % 2, row = i / 2;
            int mxp = areaX + col * (ModulePill.W + colGap);
            int myp = areaY + row * (ModulePill.H + 12);
            if (!ModulePill.hit(mx, my, mxp, myp)) continue;

            if (button == 1) { if (m.hasSettings()) openSettings(m); return true; }
            if (m.hasSettings() && SettingsIcon.hit(mx, my, ModulePill.gearX(mxp, m.enabled()), ModulePill.gearY(myp))) {
                openSettings(m); return true;
            }
            if (Toggle.hit(mx, my, ModulePill.toggleX(mxp), ModulePill.toggleY(myp))) {
                m.toggle(); ModuleManager.get().save(); return true;
            }
            // клик по телу — тоже тоггл
            m.toggle(); ModuleManager.get().save(); return true;
        }
        return super.mouseClicked(click, doubled);
    }

    @Override
    public boolean mouseDragged(Click click, double ox, double oy) {
        recomputeScale();
        double mx = click.x() / scaleFactor, my = click.y() / scaleFactor;
        if (draggingWin != null) {
            SettingsState.Window w = SettingsState.get().all().get(draggingWin);
            if (w != null) { w.x = (int)(mx - dragOffX); w.y = (int)(my - dragOffY); }
            return true;
        }
        if (draggingSlider != null) {
            Module m = findByName(draggingSlider);
            SettingsState.Window w = SettingsState.get().all().get(draggingSlider);
            if (m != null && w != null) { ModuleSettingsPanel.onDragSlider(m, w.x, w.y, mx, my); ModuleManager.get().save(); }
            return true;
        }
        return super.mouseDragged(click, ox, oy);
    }

    @Override
    public boolean mouseReleased(Click click) {
        draggingWin = null; draggingSlider = null;
        return super.mouseReleased(click);
    }

    @Override public boolean shouldPause() { return false; }
}
