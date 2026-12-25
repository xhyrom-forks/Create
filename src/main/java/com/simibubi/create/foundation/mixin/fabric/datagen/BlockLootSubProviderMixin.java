package com.simibubi.create.foundation.mixin.fabric.datagen;

import java.util.Map;
import java.util.function.BiConsumer;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Shadow;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.tterrag.registrate.providers.loot.RegistrateBlockLootTables;

import net.minecraft.data.loot.BlockLootSubProvider;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.level.storage.loot.BuiltInLootTables;
import net.minecraft.world.level.storage.loot.LootTable;

/**
 * Vanilla 1.21.1's {@link BlockLootSubProvider#generate(BiConsumer)} validates loot tables for every
 * block in the registry, which fails for modded blocks. Registrate constructs its block loot tables
 * through this class, so replace vanilla's validation with a Fabric-style pass over the tables that
 * were actually generated.
 */
@Mixin(BlockLootSubProvider.class)
public abstract class BlockLootSubProviderMixin {
	@Shadow
	@Final
	protected Map<ResourceKey<LootTable>, LootTable.Builder> map;

	@Inject(method = "generate(Ljava/util/function/BiConsumer;)V", at = @At("HEAD"), cancellable = true)
	private void create$generateRegistrate(BiConsumer<ResourceKey<LootTable>, LootTable.Builder> output, CallbackInfo ci) {
		if (!((Object) this instanceof RegistrateBlockLootTables registrate))
			return;
		registrate.generate();
		map.forEach((key, builder) -> {
			if (!key.equals(BuiltInLootTables.EMPTY)) {
				output.accept(key, builder);
			}
		});
		ci.cancel();
	}
}
