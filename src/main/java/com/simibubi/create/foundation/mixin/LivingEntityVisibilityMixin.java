package com.simibubi.create.foundation.mixin;

import org.jetbrains.annotations.Nullable;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.simibubi.create.content.equipment.armor.CardboardArmorHandler;

import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;

@Mixin(LivingEntity.class)
public abstract class LivingEntityVisibilityMixin {
	@Inject(method = "getVisibilityPercent", at = @At("RETURN"), cancellable = true)
	private void create$cardboardStealthVisibility(@Nullable Entity lookingEntity, CallbackInfoReturnable<Double> cir) {
		if (CardboardArmorHandler.testForStealth((LivingEntity) (Object) this))
			cir.setReturnValue(0.0D);
	}
}
