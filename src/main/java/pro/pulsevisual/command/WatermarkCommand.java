package pro.pulsevisual.command;

import net.fabricmc.fabric.api.client.command.v2.ClientCommandManager;
import net.fabricmc.fabric.api.client.command.v2.ClientCommandRegistrationCallback;
import net.minecraft.text.Text;
import pro.pulsevisual.hud.WatermarkHud;

/**
 * Клиентская команда {@code /watermark} для теста:
 * <ul>
 *   <li>{@code /watermark} — переключить;</li>
 *   <li>{@code /watermark on|off} — явно включить/выключить.</li>
 * </ul>
 */
public final class WatermarkCommand {
    private WatermarkCommand() {}

    public static void register() {
        ClientCommandRegistrationCallback.EVENT.register((dispatcher, registryAccess) ->
                dispatcher.register(ClientCommandManager.literal("watermark")
                        .executes(ctx -> {
                            boolean on = WatermarkHud.toggle();
                            feedback(ctx.getSource(), on);
                            return 1;
                        })
                        .then(ClientCommandManager.literal("on").executes(ctx -> {
                            WatermarkHud.setEnabled(true);
                            feedback(ctx.getSource(), true);
                            return 1;
                        }))
                        .then(ClientCommandManager.literal("off").executes(ctx -> {
                            WatermarkHud.setEnabled(false);
                            feedback(ctx.getSource(), false);
                            return 1;
                        }))
                )
        );
    }

    private static void feedback(net.fabricmc.fabric.api.client.command.v2.FabricClientCommandSource source, boolean on) {
        source.sendFeedback(Text.literal("[PulseVisual] watermark: " + (on ? "включён" : "выключен")));
    }
}
