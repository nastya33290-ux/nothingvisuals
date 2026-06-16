package pro.pulsevisual.mixin;

import net.minecraft.client.gui.hud.BossBarHud;
import net.minecraft.client.gui.hud.ClientBossBar;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.gen.Accessor;

import java.util.Map;
import java.util.UUID;

/**
 * Аксессор к приватному полю {@code bossBars} класса {@link BossBarHud}.
 * Нужен, чтобы узнать количество активных боссбаров и посчитать их высоту,
 * чтобы watermark мог автоматически опускаться под них.
 */
@Mixin(BossBarHud.class)
public interface BossBarHudAccessor {
    @Accessor("bossBars")
    Map<UUID, ClientBossBar> pulsevisual$getBossBars();
}
