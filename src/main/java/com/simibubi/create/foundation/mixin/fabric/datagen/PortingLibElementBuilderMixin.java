package com.simibubi.create.foundation.mixin.fabric.datagen;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import io.github.fabricators_of_create.porting_lib.models.ExtraFaceData;

import net.minecraft.client.renderer.block.model.BlockElement;

/**
 * Porting Lib beta.54's ModelBuilder.ElementBuilder does not initialize the extra face data it
 * later dereferences unconditionally in {@code ModelBuilder#toJson}. Fill in the defaults when the
 * element is built so data generation can serialize element-based models.
 */
@Mixin(targets = "io.github.fabricators_of_create.porting_lib.models.generators.ModelBuilder$ElementBuilder", remap = false)
public abstract class PortingLibElementBuilderMixin {
	@Shadow(remap = false)
	private int color;
	@Shadow(remap = false)
	private int blockLight;
	@Shadow(remap = false)
	private int skyLight;
	@Shadow(remap = false)
	private boolean hasAmbientOcclusion;

	@Inject(method = "build", at = @At("RETURN"), remap = false)
	private void create$setDefaultFaceData(CallbackInfoReturnable<BlockElement> cir) {
		BlockElement element = cir.getReturnValue();
		if (element != null && element.port_lib$getFaceData() == null) {
			element.port_lib$setFaceData(new ExtraFaceData(color, blockLight, skyLight, hasAmbientOcclusion));
		}
	}
}
