package dev.angelclient.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.angelclient.AngelClient;
import net.minecraft.client.player.AbstractClientPlayer;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemInHandRenderer.class)
public abstract class ItemInHandRendererMixin {
    private static final String RENDER_ITEM = "Lnet/minecraft/client/renderer/ItemInHandRenderer;renderItem(Lnet/minecraft/world/entity/LivingEntity;Lnet/minecraft/world/item/ItemStack;Lnet/minecraft/world/item/ItemDisplayContext;Lcom/mojang/blaze3d/vertex/PoseStack;Lnet/minecraft/client/renderer/SubmitNodeCollector;I)V";

    @Inject(method = "renderArmWithItem", at = @At(value = "INVOKE", target = RENDER_ITEM, shift = At.Shift.BEFORE))
    private void angelclient$applyHandTransform(AbstractClientPlayer player, float partialTick, float pitch,
            InteractionHand hand, float swingProgress, ItemStack item, float equipProgress,
            PoseStack poseStack, SubmitNodeCollector collector, int packedLight, CallbackInfo ci) {
        if (AngelClient.CONFIG == null || item.isEmpty()) return;
        var c = AngelClient.CONFIG;
        boolean main = hand == InteractionHand.MAIN_HAND;
        float x = main ? c.handX : c.offHandX;
        float y = main ? c.handY : c.offHandY;
        float z = main ? c.handZ : c.offHandZ;
        float rx = main ? c.handRotationX : c.offHandRotationX;
        float ry = main ? c.handRotationY : c.offHandRotationY;
        float rz = main ? c.handRotation : c.offHandRotation;
        float scale = main ? c.itemScale : c.offHandScale;

        // Apply after vanilla's arm/equip/swing transforms, directly to the item model.
        poseStack.pushPose();
        poseStack.translate(x, y, z);
        poseStack.translate(0.0F, 0.0F, 0.0F);
        poseStack.mulPose(Axis.XP.rotationDegrees(clamp(rx, -180.0F, 180.0F)));
        poseStack.mulPose(Axis.YP.rotationDegrees(clamp(ry, -180.0F, 180.0F)));
        poseStack.mulPose(Axis.ZP.rotationDegrees(clamp(rz, -180.0F, 180.0F)));
        float safeScale = clamp(scale, 0.1F, 2.5F);
        poseStack.scale(safeScale, safeScale, safeScale);
    }

    @Inject(method = "renderArmWithItem", at = @At(value = "INVOKE", target = RENDER_ITEM, shift = At.Shift.AFTER))
    private void angelclient$restoreHandTransform(AbstractClientPlayer player, float partialTick, float pitch,
            InteractionHand hand, float swingProgress, ItemStack item, float equipProgress,
            PoseStack poseStack, SubmitNodeCollector collector, int packedLight, CallbackInfo ci) {
        if (AngelClient.CONFIG != null && !item.isEmpty()) poseStack.popPose();
    }

    private static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }
}
