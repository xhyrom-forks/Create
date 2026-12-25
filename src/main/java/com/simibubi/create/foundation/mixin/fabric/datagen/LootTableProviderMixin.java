package com.simibubi.create.foundation.mixin.fabric.datagen;

import com.simibubi.create.foundation.utility.fabric.LootTableProviderSetter;

import java.util.List;

import org.spongepowered.asm.mixin.Final;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.Mutable;
import org.spongepowered.asm.mixin.Shadow;

import net.minecraft.data.loot.LootTableProvider;

@Mixin(LootTableProvider.class)
public abstract class LootTableProviderMixin implements LootTableProviderSetter {
	@Shadow
	@Final
	@Mutable
	private List<LootTableProvider.SubProviderEntry> subProviders;

	@Override
	public void create$setSubProviders(List<LootTableProvider.SubProviderEntry> subProviders) {
		this.subProviders = subProviders;
	}
}
