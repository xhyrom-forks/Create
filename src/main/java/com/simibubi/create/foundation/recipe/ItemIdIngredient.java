package com.simibubi.create.foundation.recipe;

import java.util.List;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import com.simibubi.create.Create;

import net.minecraft.core.component.DataComponentPatch;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;

import net.fabricmc.fabric.api.recipe.v1.ingredient.CustomIngredient;
import net.fabricmc.fabric.api.recipe.v1.ingredient.CustomIngredientSerializer;

/**
 * Ingredient addressed by item id only. Used by optional-mod datagen recipes whose target item is
 * not registered while Create's data is being generated; the item is resolved lazily at match time.
 */
public class ItemIdIngredient implements CustomIngredient {
	private final ResourceLocation itemId;

	public ItemIdIngredient(ResourceLocation itemId) {
		this.itemId = itemId;
	}

	public ResourceLocation getItemId() {
		return itemId;
	}

	private Item resolve() {
		return BuiltInRegistries.ITEM.get(itemId);
	}

	@Override
	public boolean test(ItemStack stack) {
		Item item = resolve();
		return item != Items.AIR && stack.is(item);
	}

	@Override
	public List<ItemStack> getMatchingStacks() {
		Item item = resolve();
		return item == Items.AIR ? List.of() : List.of(new ItemStack(item));
	}

	@Override
	public boolean requiresTesting() {
		return true;
	}

	@Override
	public CustomIngredientSerializer<?> getSerializer() {
		return Serializer.INSTANCE;
	}

	public static class Serializer implements CustomIngredientSerializer<ItemIdIngredient> {
		public static final ResourceLocation ID = Create.asResource("item_id");
		public static final Serializer INSTANCE = new Serializer();

		private static final MapCodec<ItemIdIngredient> CODEC = RecordCodecBuilder.mapCodec(instance -> instance.group(
				ResourceLocation.CODEC.fieldOf("item")
					.forGetter(ItemIdIngredient::getItemId))
			.apply(instance, ItemIdIngredient::new));

		private static final StreamCodec<RegistryFriendlyByteBuf, ItemIdIngredient> STREAM_CODEC = StreamCodec.composite(
			ResourceLocation.STREAM_CODEC.cast(),
			ItemIdIngredient::getItemId,
			ItemIdIngredient::new);

		@Override
		public ResourceLocation getIdentifier() {
			return ID;
		}

		@Override
		public MapCodec<ItemIdIngredient> getCodec(boolean allowEmpty) {
			return CODEC;
		}

		@Override
		public StreamCodec<RegistryFriendlyByteBuf, ItemIdIngredient> getPacketCodec() {
			return STREAM_CODEC;
		}
	}
}
