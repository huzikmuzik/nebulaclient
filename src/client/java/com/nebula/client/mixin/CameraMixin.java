package com.nebula.client.mixin;

import com.nebula.client.core.ClientManager;
import net.minecraft.client.Camera;
import net.minecraft.client.Minecraft;
import net.minecraft.client.renderer.state.level.CameraRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(Camera.class)
public class CameraMixin {
	@Inject(method = "extractRenderState", at = @At("TAIL"))
	private void nebula$zoomCamera(CameraRenderState state, float partialTick, CallbackInfo ci) {
		if (ClientManager.isReady() && Minecraft.getInstance().player != null) {
			float multiplier = ClientManager.get().modules().zoom.multiplier();
			if (multiplier < 0.999F) {
				float zoom = 1.0F / Math.max(0.01F, multiplier);
				state.projectionMatrix.scale(zoom, zoom, 1.0F);
				state.hudFov *= multiplier;
			}
		}
	}
}
