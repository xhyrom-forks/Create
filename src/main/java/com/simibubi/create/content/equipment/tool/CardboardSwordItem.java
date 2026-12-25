package com.simibubi.create.content.equipment.tool;

import com.simibubi.create.AllItems;
import com.simibubi.create.AllSoundEvents;

import net.createmod.catnip.math.VecHelper;
import net.createmod.catnip.platform.CatnipServices;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.tags.EntityTypeTags;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.MobCategory;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.SwordItem;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.level.Level;

import io.github.fabricators_of_create.porting_lib.entity.events.living.LivingAttackEvent;

public class CardboardSwordItem extends SwordItem {

	public CardboardSwordItem(Properties properties) {
		super(AllToolMaterials.CARDBOARD, properties);
	}

	public static InteractionResult cardboardSwordsMakeNoiseOnClick(Player player, Level level, InteractionHand hand,
		BlockPos pos, Direction direction) {
		if (player.isSpectator())
			return InteractionResult.PASS;

		ItemStack stack = player.getItemInHand(hand);
		if (!AllItems.CARDBOARD_SWORD.isIn(stack))
			return InteractionResult.PASS;

		if (level.isClientSide)
			AllSoundEvents.CARDBOARD_SWORD.playAt(level, pos, 0.5f, 1.85f, false);
		else
			AllSoundEvents.CARDBOARD_SWORD.play(level, player, pos, 0.5f, 1.85f);
		return InteractionResult.PASS;
	}

	public static void cardboardSwordsCannotHurtYou(LivingAttackEvent event) {
		Entity attacker = event.getSource().getEntity();
		LivingEntity target = event.getEntity();
		if (target == null || target.getType().is(EntityTypeTags.ARTHROPOD))
			return;
		if (!(attacker instanceof LivingEntity livingAttacker))
			return;
		ItemStack stack = livingAttacker.getItemInHand(InteractionHand.MAIN_HAND);
		if (!AllItems.CARDBOARD_SWORD.isIn(stack))
			return;

		AllSoundEvents.CARDBOARD_SWORD.playFrom(attacker, 0.75f, 1.85f);
		event.setCanceled(true);

		float knockbackStrength = (float) (livingAttacker.getAttributeValue(Attributes.ATTACK_KNOCKBACK) + 2);
		if (livingAttacker.level() instanceof ServerLevel serverLevel)
			knockbackStrength = EnchantmentHelper.modifyKnockback(serverLevel, stack, target,
				livingAttacker instanceof Player player ? serverLevel.damageSources().playerAttack(player)
					: serverLevel.damageSources().mobAttack(livingAttacker), knockbackStrength);
		if (livingAttacker.isSprinting()
			&& (!(livingAttacker instanceof Player p) || p.getAttackStrengthScale(0.5f) > 0.9f))
			++knockbackStrength;

		if (knockbackStrength <= 0)
			return;

		float yRot = livingAttacker.getYRot();
		target.stopRiding();
		target.knockback(knockbackStrength * 0.5F, Mth.sin(yRot * Mth.DEG_TO_RAD), -Mth.cos(yRot * Mth.DEG_TO_RAD));

		boolean targetIsPlayer = target instanceof Player;
		MobCategory targetType = target.getType().getCategory();

		if (target instanceof ServerPlayer sp)
			CatnipServices.NETWORK.sendToClient(sp, new KnockbackPacket(yRot, knockbackStrength));

		if ((targetType == MobCategory.MISC || targetType == MobCategory.CREATURE) && !targetIsPlayer)
			target.addEffect(new MobEffectInstance(MobEffects.MOVEMENT_SLOWDOWN, 60, 9, true, false, false));

		livingAttacker.setDeltaMovement(livingAttacker.getDeltaMovement().multiply(0.6D, 1.0D, 0.6D));
		livingAttacker.setSprinting(false);
	}
}
