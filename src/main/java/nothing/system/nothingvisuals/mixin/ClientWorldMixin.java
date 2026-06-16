package nothing.system.nothingvisuals.mixin;

import net.minecraft.client.world.ClientWorld;
import net.minecraft.world.World;
import nothing.system.nothingvisuals.module.modules.TimeChanger;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/**
 * Чисто клиентский mixin: подменяет getTimeOfDay только для ClientWorld'а.
 * Метод getTimeOfDay объявлен в World; ClientWorld его наследует.
 * Сервер (в SP — ServerWorld) НЕ затрагивается благодаря instanceof проверке.
 */
@Mixin(World.class)
public abstract class ClientWorldMixin {
    @Inject(method = "getTimeOfDay", at = @At("HEAD"), cancellable = true)
    private void nothingvisuals$overrideTimeOfDay(CallbackInfoReturnable<Long> cir) {
        if (TimeChanger.active && ((Object) this) instanceof ClientWorld) {
            cir.setReturnValue(TimeChanger.visualTime);
        }
    }
}
