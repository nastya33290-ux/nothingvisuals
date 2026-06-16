package nothing.system.nothingvisuals.module.modules;

import net.minecraft.client.MinecraftClient;
import net.minecraft.entity.effect.StatusEffectInstance;
import net.minecraft.entity.effect.StatusEffects;
import nothing.system.nothingvisuals.module.Category;
import nothing.system.nothingvisuals.module.Module;

/**
 * Fullbright (визуальный, не чит):
 * локально применяет эффект Night Vision на клиенте без иконки/частиц.
 * Длительность эффекта обновляется тикером, чтобы не было мерцания на последних секундах.
 * Снимается при выключении.
 */
public class Fullbright extends Module {

    public Fullbright() {
        super("Fullbright", Category.RENDER);
    }

    private static int refreshTicker = 0;

    private static StatusEffectInstance freshEffect() {
        // (effect, duration ticks, amplifier, ambient, showParticles) — showIcon default false.
        return new StatusEffectInstance(
                StatusEffects.NIGHT_VISION,
                Integer.MAX_VALUE, 0,
                false,   // ambient
                false    // showParticles
        );
    }

    @Override
    protected void onEnable() {
        applyEffect();
        refreshTicker = 0;
    }

    @Override
    protected void onDisable() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc != null && mc.player != null) {
            mc.player.removeStatusEffect(StatusEffects.NIGHT_VISION);
        }
    }

    @Override
    public void onTick() {
        if (!enabled()) return;
        // Раз в 200 тиков (10 сек) обновляем эффект, чтобы он не закончился.
        if (++refreshTicker >= 200) {
            refreshTicker = 0;
            applyEffect();
        }
    }

    private void applyEffect() {
        MinecraftClient mc = MinecraftClient.getInstance();
        if (mc == null || mc.player == null) return;
        // Снимаем старый и накладываем свежий, чтобы избежать мерцания и
        // перебить серверный (если был такой же) после восстановления.
        mc.player.removeStatusEffect(StatusEffects.NIGHT_VISION);
        mc.player.addStatusEffect(freshEffect());
    }
}
