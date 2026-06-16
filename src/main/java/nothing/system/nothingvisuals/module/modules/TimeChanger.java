package nothing.system.nothingvisuals.module.modules;

import nothing.system.nothingvisuals.module.Category;
import nothing.system.nothingvisuals.module.Module;
import nothing.system.nothingvisuals.module.setting.Setting;

/**
 * Time Changer — чисто визуально удерживает время для клиента.
 * Реализуется через mixin на ClientWorld.getTimeOfDay.
 * Никакие команды на сервер не отправляются.
 */
public class TimeChanger extends Module {

    /** Видимый mixin'у флаг включения и желаемое время в тиках. */
    public static volatile boolean active = false;
    public static volatile long    visualTime = 6000L;

    private final Setting.Slider time =
            new Setting.Slider("Time", 6000, 0, 24000, 100);

    public TimeChanger() {
        super("Time Changer", Category.PLAYER);
        settings.add(time);
    }

    @Override
    protected void onEnable() {
        visualTime = (long) Math.round(time.getValue());
        active = true;
    }

    @Override
    protected void onDisable() {
        active = false;
    }

    @Override
    public void onTick() {
        if (active) visualTime = (long) Math.round(time.getValue());
    }
}
