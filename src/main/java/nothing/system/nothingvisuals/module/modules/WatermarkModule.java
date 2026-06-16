package nothing.system.nothingvisuals.module.modules;

import nothing.system.nothingvisuals.module.Category;
import nothing.system.nothingvisuals.module.Module;
import pro.pulsevisual.hud.WatermarkHud;

/** Включает/выключает pulsevisual watermark из меню (вкладка HUD). */
public class WatermarkModule extends Module {
    public WatermarkModule() {
        super("Watermark", Category.HUD);
    }

    @Override protected void onEnable()  { WatermarkHud.setEnabled(true); }
    @Override protected void onDisable() { WatermarkHud.setEnabled(false); }
}
