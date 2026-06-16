package nothing.system.nothingvisuals.gui.render;

/** Палитра и размеры нового Main GUI (по тех. описанию). Дизайн-пиксели. */
public final class Theme {
    private Theme() {}

    // alpha helper
    public static int a(int rgb, float alpha) {
        int al = Math.max(0, Math.min(255, Math.round(alpha * 255f)));
        return (al << 24) | (rgb & 0xFFFFFF);
    }
    public static int rgb85(int rgb) { return a(rgb, 0.85f); }
    public static int opaque(int rgb) { return 0xFF000000 | (rgb & 0xFFFFFF); }

    // ── Панель ──
    public static final int PANEL_RGB    = 0x0C0C14;
    public static final int TABAREA_RGB  = 0x1A1A28;

    // ── Вкладки ──
    public static final int TAB_OUTER    = 0x202036; // 98x31
    public static final int TAB_INNER    = 0x2A2A4B; // 86x24
    public static final int TAB_INNER_ALT= 0x1B1B35; // неактивный внутр.
    public static final int TAB_BADGE    = 0x353563; // активный бейдж буквы
    public static final int TAB_BADGE_ALT= 0x24244B; // неактивный бейдж
    public static final int PROFILE_RGB  = 0x282843;
    public static final int AVATAR_RGB   = 0x2F2F59;

    // ── Модули ──
    public static final int MOD_INACTIVE = 0x1A1A28;
    public static final int MOD_ACTIVE   = 0x282841;
    public static final int TOG_BODY_OFF = 0x24243A;
    public static final int TOG_BODY_ON  = 0x303040;
    public static final int TOG_KNOB     = 0xF0F0F2;

    // ── Настройки ──
    public static final int SET_BG       = 0x0C0C14;
    public static final int SET_TITLE    = 0x19192C;
    public static final int SET_CHIP_ON  = 0x1A1A3F;
    public static final int SET_CHIP_OFF = 0x15152B;
    public static final int SET_SLIDER   = 0x19192C;
    public static final int SET_PCT_BG   = 0x1F1F37;

    // ── Текст ──
    public static final int FG           = 0xF4F4F5;
    public static final int MUTED        = 0x9A9AA3;
    public static final int FAINT        = 0x6A6A73;
    public static final int DANGER       = 0xF0635F;
    public static final int SELECT_RING  = 0x3FA9F5; // голубая обводка выбора
}
