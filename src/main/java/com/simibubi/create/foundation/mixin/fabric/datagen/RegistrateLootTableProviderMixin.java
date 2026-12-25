package com.simibubi.create.foundation.mixin.fabric.datagen;

import com.simibubi.create.foundation.utility.fabric.LootTableProviderSetter;

import java.util.List;
import java.util.concurrent.CompletableFuture;

import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Unique;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.Redirect;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfo;

import com.tterrag.registrate.providers.loot.RegistrateLootTableProvider;

import net.fabricmc.fabric.api.datagen.v1.FabricDataOutput;
import net.minecraft.core.HolderLookup;
import net.minecraft.data.PackOutput;
import net.minecraft.data.loot.LootTableProvider;
import net.minecraft.data.loot.packs.VanillaLootTableProvider;

/**
 * Registrate 1.3.77-MC1.21.1 copies vanilla's loot sub-providers into its loot provider and never
 * calls its own {@code getTables(FabricDataOutput)}, so modded blocks fail vanilla's loot-table
 * validation and Registrate loot tables are never generated. Replace the sub-provider list with the
 * Registrate one once construction completes.
 */
@Mixin(value = RegistrateLootTableProvider.class, remap = false)
public abstract class RegistrateLootTableProviderMixin {
	@Unique
	private static FabricDataOutput create$pendingOutput;

	@Redirect(method = "<init>", at = @At(value = "INVOKE",
		target = "Lnet/minecraft/data/loot/packs/VanillaLootTableProvider;create(Lnet/minecraft/data/PackOutput;Ljava/util/concurrent/CompletableFuture;)Lnet/minecraft/data/loot/LootTableProvider;"))
	private static LootTableProvider create$captureOutput(PackOutput output, CompletableFuture<HolderLookup.Provider> registries) {
		create$pendingOutput = (FabricDataOutput) output;
		return VanillaLootTableProvider.create(output, registries);
	}

	@Inject(method = "<init>", at = @At("RETURN"))
	private void create$useRegistrateTables(CallbackInfo ci) {
		FabricDataOutput output = create$pendingOutput;
		create$pendingOutput = null;
		if (output == null)
			return;
		List<LootTableProvider.SubProviderEntry> tables =
			((RegistrateLootTableProvider) (Object) this).getTables(output);
		((LootTableProviderSetter) (Object) this).create$setSubProviders(tables);
	}
}
