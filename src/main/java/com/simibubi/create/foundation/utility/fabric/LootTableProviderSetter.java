package com.simibubi.create.foundation.utility.fabric;

import java.util.List;

import net.minecraft.data.loot.LootTableProvider;

public interface LootTableProviderSetter {
	void create$setSubProviders(List<LootTableProvider.SubProviderEntry> subProviders);
}
