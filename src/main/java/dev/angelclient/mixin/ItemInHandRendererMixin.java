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
    private static final float PIVOT_X = 0.56F, PIVOT_Y = -0.52F, PIVOT_Z = -0.72F;

    @Inject(method = "renderArmWithItem", at = @At("HEAD"))
    private void angelclient$pushHandTransform(AbstractClientPlayer player, float partialTick, float pitch,
            InteractionHand hand, float swingProgress, ItemStack item, float equipProgress,
            PoseStack poseStack, SubmitNodeCollector collector, int packedLight, CallbackInfo ci) {
        if (hand != InteractionHand.MAIN_HAND || AngelClient.CONFIG == null) return;
        var c=AngelClient.CONFIG;
        poseStack.pushPose();
        poseStack.translate(PIVOT_X,PIVOT_Y,PIVOT_Z);
        poseStack.mulPose(Axis.XP.rotationDegrees(clamp(c.handRotationX,-180,180)));
        poseStack.mulPose(Axis.YP.rotationDegrees(clamp(c.handRotationY,-180,180)));
        poseStack.mulPose(Axis.ZP.rotationDegrees(clamp(c.handRotation,-180,180)));
        poseStack.translate(-PIVOT_X,-PIVOT_Y,-PIVOT_Z);
        poseStack.translate(clamp(c.handX,-2,2),clamp(c.handY,-2,2),clamp(c.handZ,-2,2));
        float s=clamp(c.itemScale,.1F,2.5F);
        poseStack.scale(s,s,s);
    }
    @Inject(method = "renderArmWithItem", at = @At("RETURN"))
    private void angelclient$popHandTransform(AbstractClientPlayer player, float partialTick, float pitch,
            InteractionHand hand, float swingProgress, ItemStack item, float equipProgress,
            PoseStack poseStack, SubmitNodeCollector collector, int packedLight, CallbackInfo ci) {
        if(hand==InteractionHand.MAIN_HAND&&AngelClient.CONFIG!=null)poseStack.popPose();
    }
    private static float clamp(float v,float min,float max){return Math.max(min,Math.min(max,v));}
}