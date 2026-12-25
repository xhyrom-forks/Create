package com.simibubi.create.foundation.mixin;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

import com.simibubi.create.content.kinetics.deployer.DeployerFakePlayer;
import com.simibubi.create.foundation.mixin.accessor.UseOnContextAccessor;

import com.simibubi.create.content.contraptions.glue.SuperGlueHandler;
import com.simibubi.create.content.equipment.extendoGrip.ExtendoGripItem;
import com.simibubi.create.content.equipment.symmetryWand.SymmetryHandler;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.item.BlockItem;
import net.minecraft.world.item.context.BlockPlaceContext;
import net.minecraft.world.level.block.state.BlockState;

@Mixin(BlockItem.class)
public class BlockItemMixin {
	@Inject(method = "place", at = @At("HEAD"), cancellable = true)
	private void create$fixDeployerPlacement(BlockPlaceContext pContext, CallbackInfoReturnable<InteractionResult> cir) {
		BlockState state = pContext.getLevel().getBlockState(((UseOnContextAccessor) pContext).create$getHitResult().getBlockPos());
		if (!state.canBeReplaced() && pContext.getPlayer() instanceof DeployerFakePlayer) {
			cir.setReturnValue(InteractionResult.PASS);
		}
	}

	@Inject(method = "place", at = @At("RETURN"))
	private void create$afterBlockPlaced(BlockPlaceContext context, CallbackInfoReturnable<InteractionResult> cir) {
		InteractionResult result = cir.getReturnValue();
		if (result == null || !result.consumesAction())
			return;
		BlockPos pos = context.getClickedPos();
		BlockState placed = context.getLevel().getBlockState(pos);
		if (placed.isAir())
			return;
		SuperGlueHandler.glueListensForBlockPlacement(context, pos, placed);
		SymmetryHandler.onBlockPlaced(context, pos, placed);
		ExtendoGripItem.consumeDurabilityOnPlace(context, pos, placed);
	}
}
