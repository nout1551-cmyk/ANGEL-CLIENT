package dev.angelclient.mixin;

import com.mojang.blaze3d.platform.Window;
import dev.angelclient.AngelClient;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.GameRenderer;
import org.joml.Matrix4f;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

@Mixin(GameRenderer.class)
public abstract class GameRendererMixin {
    @Inject(method = "getProjectionMatrix", at = @At("RETURN"), cancellable = true)
    private void angelclient$stretch43(float fov, CallbackInfoReturnable<Matrix4f> cir) {
        if (AngelClient.CONFIG == null || !AngelClient.CONFIG.stretch43) return;

        Window window = Minecraft.getInstance().getWindow();
        int width = window.getWidth();
        int height = window.getHeight();
        if (width <= 0 || height <= 0) return;

        // A 4:3 projection displayed on a wider monitor produces the classic stretched look.
        float screenAspect = (float) width / (float) height;
        float projectionScale = screenAspect / (4.0F / 3.0F);

        // Never mutate Minecraft's cached/original projection matrix in place.
        Matrix4f stretched = new Matrix4f(cir.getReturnValue());
        stretched.m00(stretched.m00() * projectionScale);
        cir.setReturnValue(stretched);
    }
}
