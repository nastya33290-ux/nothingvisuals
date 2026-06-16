package pro.pulsevisual;

import net.fabricmc.api.ClientModInitializer;
import net.fabricmc.fabric.api.client.rendering.v1.HudRenderCallback;
import net.minecraft.client.MinecraftClient;
import pro.pulsevisual.command.WatermarkCommand;
import pro.pulsevisual.hud.WatermarkHud;

/**
 * Точка входа клиента PulseVisual.
 *
 * <p>Регистрирует отрисовку HUD-watermark и команду {@code /watermark}.
 *
 * <p>Примечание: в свежих версиях Fabric API {@link HudRenderCallback} помечен
 * как устаревший в пользу {@code HudElementRegistry}. Если в вашей сборке
 * fabric-api он удалён — замените регистрацию ниже на новый API, логика
 * {@link WatermarkHud#render} останется без изменений.
 */
public final class PulseVisualClient implements ClientModInitializer {

    private final WatermarkHud watermark = new WatermarkHud();

    @Override
    public void onInitializeClient() {
        HudRenderCallback.EVENT.register((drawContext, tickCounter) -> {
            MinecraftClient client = MinecraftClient.getInstance();
            watermark.render(drawContext, client);
        });

        WatermarkCommand.register();
    }
}
