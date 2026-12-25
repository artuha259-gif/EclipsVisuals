package dev.eclips.mixin;

import dev.eclips.Module;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(targets = "net.minecraft.client.world.ClientWorld$Properties")
public class TimeMixin {
    @Inject(method = "getTimeOfDay", at = @At("HEAD"), cancellable = true)
    private void eclips$time(CallbackInfoReturnable<Long> cir) {
        if (Module.TIME.enabled) cir.setReturnValue((long) Module.TIME.i("Ticks"));
    }
}
