package dev.angelclient.mixin;

import com.mojang.blaze3d.platform.Window;
import net.minecraft.client.Minecraft;
import org.joml.Matrix4f;
import dev.angelclient.AngelClient;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(net.minecraft.client.renderer.GameRenderer.class)
public abstract class GameRendererMixin {
    @Inject(method = "getProjectionMatrix", at = @At("RETURN"), cancellable = true)
    private void angelclient$stretch43(float fov, CallbackInfoReturnable<Matrix4f> cir) {
        if (AngelClient.CONFIG == null || !AngelClient.CONFIG.stretch43) return;
        Window window = Minecraft.getInstance().getWindow();
        int width = window.getWidth();
        int height = window.getHeight();
        if (height <= 0) return;
        float actualAspect = (float) width / (float) height;
        float stretch = actualAspect / (4.0F / 3.0F);
        Matrix4f projection = cir.getReturnValue();
        projection.m00(projection.m00() * stretch);
        cir.setReturnValue(projection);
    }
}
