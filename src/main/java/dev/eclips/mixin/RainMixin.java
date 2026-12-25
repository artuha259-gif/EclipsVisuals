package dev.eclips.mixin;

import dev.eclips.Module;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;
import net.minecraft.world.World;

@Mixin(World.class)
public class RainMixin {
    @Inject(method = "getRainGradient", at = @At("HEAD"), cancellable = true)
    private void eclips$rain(float delta, CallbackInfoReturnable<Float> cir) {
        if (Module.WEATHER.enabled && ((World) (Object) this).isClient) cir.setReturnValue(Module.WEATHER.f("Rain"));
    }
}
