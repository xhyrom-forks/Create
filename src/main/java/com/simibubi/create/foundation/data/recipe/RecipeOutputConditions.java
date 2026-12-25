package com.simibubi.create.foundation.data.recipe;

import java.util.List;

import net.fabricmc.fabric.api.resource.conditions.v1.ResourceCondition;
import net.fabricmc.fabric.impl.datagen.FabricDataGenHelper;

import net.minecraft.advancements.Advancement;
import net.minecraft.advancements.AdvancementHolder;
import net.minecraft.data.recipes.RecipeOutput;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Recipe;

/**
 * Fabric equivalent of NeoForge's conditional recipe output. Attaches resource conditions to every recipe
 * passed through the wrapped {@link RecipeOutput} so the data generator writes them to the recipe JSON.
 */
public final class RecipeOutputConditions {
	private RecipeOutputConditions() {
	}

	public static RecipeOutput wrap(RecipeOutput delegate, List<ResourceCondition> conditions) {
		if (conditions.isEmpty())
			return delegate;
		ResourceCondition[] conditionArray = conditions.toArray(new ResourceCondition[0]);
		return new RecipeOutput() {
			@Override
			public void accept(ResourceLocation id, Recipe<?> recipe, AdvancementHolder advancement) {
				FabricDataGenHelper.addConditions(recipe, conditionArray);
				delegate.accept(id, recipe, advancement);
			}

			@Override
			public Advancement.Builder advancement() {
				return delegate.advancement();
			}
		};
	}
}
