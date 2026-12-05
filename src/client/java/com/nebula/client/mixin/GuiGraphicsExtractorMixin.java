package com.nebula.client.mixin;

import com.nebula.client.rendering.GuiScissorTracker;
import com.nebula.client.rendering.GuiGraphicsExtractorAccess;
import net.minecraft.client.gui.GuiGraphicsExtractor;
import net.minecraft.client.renderer.state.gui.GuiRenderState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.gen.Accessor;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

@Mixin(GuiGraphicsExtractor.class)
public abstract class GuiGraphicsExtractorMixin implements GuiGraphicsExtractorAccess {
	@Accessor("guiRenderState")
	@Override
	public abstract GuiRenderState nebula$getGuiRenderState();

	@Inject(method = "enableScissor", at = @At("TAIL"))
	private void nebula$pushScissor(int x1, int y1, int x2, int y2, CallbackInfo ci) {
		GuiScissorTracker.push((GuiGraphicsExtractor) (Object) this, x1, y1, x2, y2);
	}

	@Inject(method = "disableScissor", at = @At("TAIL"))
	private void nebula$popScissor(CallbackInfo ci) {
		GuiScissorTracker.pop((GuiGraphicsExtractor) (Object) this);
	}
}
