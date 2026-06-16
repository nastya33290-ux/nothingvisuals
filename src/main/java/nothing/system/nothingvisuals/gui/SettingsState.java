package nothing.system.nothingvisuals.gui;

import nothing.system.nothingvisuals.module.Category;
import nothing.system.nothingvisuals.module.Module;

import java.util.LinkedHashMap;
import java.util.Map;

public final class SettingsState {
    private static final SettingsState INSTANCE = new SettingsState();
    public static SettingsState get() { return INSTANCE; }
    private SettingsState() {}

    public static final int WIN_W = 200;
    public static final int HEADER_H = 24;
    public static final int ITEM_GAP = 6;
    public static final int PAD = 12;

    public float uiScale = 2.0f;
    public int menuScale = 2;
    public Category activeCategory = Category.RENDER;

    public enum DockPos { BOTTOM, LEFT, RIGHT }
    public DockPos dockPos = DockPos.BOTTOM;

    public static final class Window {
        public int x, y;
        public float openProgress = 0f; // 0..1 — анимация открытия
        public boolean closing = false; // если true — гаснет к 0 и удаляется
        public Window(int x, int y) { this.x = x; this.y = y; }
    }

    private final Map<String, Window> open = new LinkedHashMap<>();

    public boolean isOpen(Module m) {
        Window w = open.get(m.name());
        return w != null && !w.closing;
    }

    public Window get(Module m) { return open.get(m.name()); }

    /** Открыть либо инициировать плавное закрытие. */
    public void toggle(Module m, int defaultX, int defaultY) {
        Window w = open.get(m.name());
        if (w == null) {
            open.put(m.name(), new Window(defaultX, defaultY));
        } else if (!w.closing) {
            w.closing = true;
        } else {
            // в процессе закрытия — отменяем, открываем обратно
            w.closing = false;
        }
    }

    public void closeImmediate(Module m) { open.remove(m.name()); }

    public Map<String, Window> all() { return open; }
}
