package dev.eclips.mixin;

import dev.eclips.Module;
import net.minecraft.client.network.AbstractClientPlayerEntity;
import net.minecraft.client.render.VertexConsumerProvider;
import net.minecraft.client.render.item.HeldItemRenderer;
import net.minecraft.client.util.math.MatrixStack;
import net.minecraft.item.ItemStack;
import net.minecraft.util.Hand;
import net.minecraft.util.math.RotationAxis;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(HeldItemRenderer.class)
public class HandMixin {
    @Inject(method = "renderFirstPersonItem", at = @At("HEAD"))
    private void eclips$push(AbstractClientPlayerEntity player, float tickDelta, float pitch, Hand hand, float swing,
            ItemStack item, float equip, MatrixStack matrices, VertexConsumerProvider consumers, int light, CallbackInfo ci) {
        matrices.push();
        Module m = Module.HAND;
        if (!m.enabled) return;
        int side = hand == Hand.MAIN_HAND ? 1 : -1;
        matrices.translate(m.f("X") * side, m.f("Y"), m.f("Z"));
        // rotate and scale around the resting hand position, not the camera
        matrices.translate(.56f * side, -.52f, -.72f);
        matrices.multiply(RotationAxis.POSITIVE_X.rotationDegrees(m.f("RotX")));
        matrices.multiply(RotationAxis.POSITIVE_Y.rotationDegrees(m.f("RotY") * side));
        matrices.multiply(RotationAxis.POSITIVE_Z.rotationDegrees(m.f("RotZ") * side));
        matrices.scale(m.f("Scale"), m.f("Scale"), m.f("Scale"));
        matrices.translate(-.56f * side, .52f, .72f);
    }

    @Inject(method = "renderFirstPersonItem", at = @At("RETURN"))
    private void eclips$pop(AbstractClientPlayerEntity player, float tickDelta, float pitch, Hand hand, float swing,
            ItemStack item, float equip, MatrixStack matrices, VertexConsumerProvider consumers, int light, CallbackInfo ci) {
        matrices.pop();
    }
}
