package com.simibubi.create.foundation.mixin.client;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.simibubi.create.foundation.events.ClientEvents;

import net.minecraft.client.Minecraft;
import net.minecraft.world.phys.HitResult;

@Mixin(Minecraft.class)
public abstract class MinecraftMixin {
	@Inject(method = "startAttack", at = @At("HEAD"))
	private void create$leftClickEmpty(CallbackInfoReturnable<Boolean> cir) {
		Minecraft mc = (Minecraft) (Object) this;
		if (mc.screen != null || mc.player == null)
			return;
		if (mc.hitResult == null || mc.hitResult.getType() == HitResult.Type.MISS)
			ClientEvents.leftClickEmpty(mc.player);
	}
}
