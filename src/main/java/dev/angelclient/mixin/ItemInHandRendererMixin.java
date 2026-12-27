package dev.angelclient.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import dev.angelclient.AngelClient;
import com.mojang.math.Axis;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemInHandRenderer.class)
public abstract class ItemInHandRendererMixin {
    // Rotate around the approximate first-person hand grip, not the camera origin.
    // This prevents a 90-degree turn from sweeping the whole arm toward the top edge.
    private static final float PIVOT_X = 0.56F;
    private static final float PIVOT_Y = -0.52F;
    private static final float PIVOT_Z = -0.72F;

    @Inject(method = "renderArmWithItem", at = @At("HEAD"))
    private void angelclient$pushHandTransform(AbstractClientPlayer player, float partialTick, float pitch,
            InteractionHand hand, float swingProgress, ItemStack item, float equipProgress,
            PoseStack poseStack, SubmitNodeCollector collector, int packedLight, CallbackInfo ci) {
        if (hand != InteractionHand.MAIN_HAND || AngelClient.CONFIG == null) return;
        var config = AngelClient.CONFIG;
        poseStack.pushPose();
        poseStack.translate(PIVOT_X, PIVOT_Y, PIVOT_Z);
        float angle = clamp(config.handRotation, -90.0F, 90.0F);
        poseStack.mulPose(Axis.ZP.rotationDegrees(angle));
        // Counteract the upward sweep of the vanilla first-person arm at a quarter turn.
        float horizontalCompensation = (float)Math.sin(Math.toRadians(Math.abs(angle))) * 0.48F;
        poseStack.translate(0.0F, -horizontalCompensation, 0.0F);
        poseStack.translate(-PIVOT_X, -PIVOT_Y, -PIVOT_Z);
        poseStack.translate(clamp(config.handX, -2.0F, 2.0F),
                clamp(config.handY, -2.0F, 2.0F), clamp(config.handZ, -2.0F, 2.0F));
        float scale = clamp(config.itemScale, 0.1F, 2.0F);
        poseStack.scale(scale, scale, scale);
    }

    @Inject(method = "renderArmWithItem", at = @At("RETURN"))
    private void angelclient$popHandTransform(AbstractClientPlayer player, float partialTick, float pitch,
            InteractionHand hand, float swingProgress, ItemStack item, float equipProgress,
            PoseStack poseStack, SubmitNodeCollector collector, int packedLight, CallbackInfo ci) {
        if (hand == InteractionHand.MAIN_HAND && AngelClient.CONFIG != null) {
            poseStack.popPose();
        }
    }

    private static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }
}