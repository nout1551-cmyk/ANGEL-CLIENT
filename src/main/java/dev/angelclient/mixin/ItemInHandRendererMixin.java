package dev.angelclient.mixin;

import com.mojang.blaze3d.vertex.PoseStack;
import com.mojang.math.Axis;
import dev.angelclient.AngelClient;
import net.minecraft.client.renderer.ItemInHandRenderer;
import net.minecraft.client.renderer.SubmitNodeCollector;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.ItemDisplayContext;
import net.minecraft.world.entity.LivingEntity;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(ItemInHandRenderer.class)
public abstract class ItemInHandRendererMixin {
    @Inject(method = "renderItem", at = @At("HEAD"))
    private void angelclient$applyItemTransform(LivingEntity entity, ItemStack item,
            ItemDisplayContext displayContext, PoseStack poseStack,
            SubmitNodeCollector collector, int packedLight, CallbackInfo ci) {
        if (AngelClient.CONFIG == null || item.isEmpty()) return;
        if (displayContext != ItemDisplayContext.FIRST_PERSON_RIGHT_HAND
                && displayContext != ItemDisplayContext.FIRST_PERSON_LEFT_HAND) return;

        var c = AngelClient.CONFIG;
        boolean main = displayContext == ItemDisplayContext.FIRST_PERSON_RIGHT_HAND;
        float x = main ? c.handX : c.offHandX;
        float y = main ? c.handY : c.offHandY;
        float z = main ? c.handZ : c.offHandZ;
        float rx = main ? c.handRotationX : c.offHandRotationX;
        float ry = main ? c.handRotationY : c.offHandRotationY;
        float rz = main ? c.handRotation : c.offHandRotation;
        float scale = main ? c.itemScale : c.offHandScale;

        poseStack.pushPose();
        poseStack.translate(x, y, z);
        poseStack.mulPose(Axis.XP.rotationDegrees(clamp(rx, -180.0F, 180.0F)));
        poseStack.mulPose(Axis.YP.rotationDegrees(clamp(ry, -180.0F, 180.0F)));
        poseStack.mulPose(Axis.ZP.rotationDegrees(clamp(rz, -180.0F, 180.0F)));
        float safeScale = clamp(scale, 0.1F, 2.5F);
        poseStack.scale(safeScale, safeScale, safeScale);
    }

    @Inject(method = "renderItem", at = @At("RETURN"))
    private void angelclient$restoreItemTransform(LivingEntity entity, ItemStack item,
            ItemDisplayContext displayContext, PoseStack poseStack,
            SubmitNodeCollector collector, int packedLight, CallbackInfo ci) {
        if (AngelClient.CONFIG == null || item.isEmpty()) return;
        if (displayContext == ItemDisplayContext.FIRST_PERSON_RIGHT_HAND
                || displayContext == ItemDisplayContext.FIRST_PERSON_LEFT_HAND) {
            poseStack.popPose();
        }
    }

    private static float clamp(float value, float min, float max) {
        return Math.max(min, Math.min(max, value));
    }
}
