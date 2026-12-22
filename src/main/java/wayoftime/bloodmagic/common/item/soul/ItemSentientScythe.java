package wayoftime.bloodmagic.common.item.soul;

import net.neoforged.neoforge.event.entity.player.CriticalHitEvent;
import net.neoforged.neoforge.common.CommonHooks;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.core.Holder;
import javax.annotation.Nullable;
import wayoftime.bloodmagic.util.helper.Actors;
import wayoftime.bloodmagic.util.ClientAccess;
import wayoftime.bloodmagic.BloodMagic;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.ChatFormatting;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.server.level.ServerPlayer;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.stats.Stats;
import net.minecraft.util.Mth;
import net.minecraft.world.Difficulty;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.effect.MobEffects;
import net.minecraft.world.entity.*;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.ai.attributes.Attributes;
import net.minecraft.world.entity.monster.Enemy;
import net.minecraft.world.entity.monster.Slime;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.HoeItem;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.world.item.enchantment.EnchantmentHelper;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.phys.AABB;
import net.minecraft.world.phys.Vec3;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import wayoftime.bloodmagic.api.compat.EnumDemonWillType;
import wayoftime.bloodmagic.api.compat.IDemonWill;
import wayoftime.bloodmagic.api.compat.IDemonWillWeapon;
import wayoftime.bloodmagic.api.compat.IMultiWillTool;
import wayoftime.bloodmagic.common.item.BMItemTier;
import wayoftime.bloodmagic.common.item.BloodMagicItems;
import wayoftime.bloodmagic.common.tags.BloodMagicTags;
import wayoftime.bloodmagic.util.Constants;
import wayoftime.bloodmagic.util.helper.NBTHelper;
import wayoftime.bloodmagic.will.PlayerDemonWillHandler;
import java.util.*;

public class ItemSentientScythe extends HoeItem implements IDemonWillWeapon, IMultiWillTool
{
    public static int[] soulBracket = new int[] { 16, 60, 200, 400, 1000, 2000, 4000 };
    public static double[] defaultDamageAdded = new double[] { 1, 2, 3, 3.5, 4, 4.5, 5 };
    public static double[] destructiveDamageAdded = new double[] { 2, 3, 4, 5, 6, 7, 8 };
    public static double[] vengefulDamageAdded = new double[] { 0, 0.5, 1, 1.5, 2, 2.5, 3 };
    public static double[] steadfastDamageAdded = new double[] { 0, 0.5, 1, 1.5, 2, 2.5, 3 };
    public static double[] defaultDigSpeedAdded = new double[] { 1, 1.5, 2, 3, 4, 5, 6 };
    public static double[] soulDrainPerSwing = new double[] { 0.05, 0.1, 0.2, 0.4, 0.75, 1, 1.25 };
    public static double[] soulDrop = new double[] { 2, 4, 7, 10, 13, 15, 18 };
    public static double[] staticDrop = new double[] { 1, 1, 2, 3, 3, 4, 4 };

    public static double[] healthBonus = new double[] { 0, 0, 0, 0, 0, 0, 0 }; // TODO: Think of implementing this later
    public static double[] vengefulAttackSpeed = new double[] { -3, -2.8, -2.7, -2.6, -2.5, -2.4, -2.3 };
    public static double[] destructiveAttackSpeed = new double[] { -3.1, -3.1, -3.2, -3.3, -3.3, -3.3, -3.3 };

    public static int[] absorptionTime = new int[] { 200, 300, 400, 500, 600, 700, 800 };

    public static double maxAbsorptionHearts = 10;

    public static int[] poisonTime = new int[] { 25, 50, 60, 80, 100, 120, 150 };
    public static int[] poisonLevel = new int[] { 0, 0, 0, 1, 1, 1, 1 };

    public static double[] movementSpeed = new double[] { 0.05, 0.1, 0.15, 0.2, 0.25, 0.3, 0.4 };

	public final static double baseAttackDamage = 4;
	public final static double baseAttackSpeed = -3;
	public final static int durabilityFromMob = 2;
	private static final String SCALE_TAG = "bloodmagic:scythe_scale";
	private static final float MIN_SWING_SCALE = 0.3F;

	public ItemSentientScythe()
	{
		super(BMItemTier.SENTIENT, new Item.Properties().durability(520));
//		super(RegistrarBloodMagicItems.SOUL_TOOL_MATERIAL, 8.0F, 3.1F);
	}

	@Override
	public boolean isValidRepairItem(ItemStack toRepair, ItemStack repair)
	{
		return repair.is(BloodMagicTags.CRYSTAL_DEMON) || super.isValidRepairItem(toRepair, repair);
	}

	@Override
	public boolean supportsEnchantment(ItemStack stack, Holder<Enchantment> enchantment)
	{
		return enchantment.is(Enchantments.SHARPNESS) || super.supportsEnchantment(stack, enchantment);
	}

	@Override
	public boolean isPrimaryItemFor(ItemStack stack, Holder<Enchantment> enchantment)
	{
		return enchantment.is(Enchantments.SHARPNESS) || super.isPrimaryItemFor(stack, enchantment);
	}

	@Override
	public float getDestroySpeed(ItemStack stack, BlockState state)
	{
		float value = super.getDestroySpeed(stack, state);
		if (value > 1)
		{
			return (float) (value + getDigSpeedOfSword(stack));
		} else
		{
			return value;
		}
	}

	public void recalculatePowers(ItemStack stack, Level world, Player player)
	{
		EnumDemonWillType type = PlayerDemonWillHandler.getLargestWillType(player);
		double soulsRemaining = PlayerDemonWillHandler.getTotalDemonWill(type, player);
		this.setCurrentType(stack, soulsRemaining > 0 ? type : EnumDemonWillType.DEFAULT);
		int level = getLevel(stack, soulsRemaining);

		double drain = level >= 0 ? soulDrainPerSwing[level] : 0;
		double extraDamage = getExtraDamage(type, level);

		setDrainOfActivatedSword(stack, drain);
		setDamageOfActivatedSword(stack, baseAttackDamage + extraDamage);
		setStaticDropOfActivatedSword(stack, level >= 0 ? staticDrop[level] : 1);
		setDropOfActivatedSword(stack, level >= 0 ? soulDrop[level] : 0);
		setAttackSpeedOfSword(stack, level >= 0 ? getAttackSpeed(type, level) : baseAttackSpeed);
		setHealthBonusOfSword(stack, level >= 0 ? getHealthBonus(type, level) : 0);
		setSpeedOfSword(stack, level >= 0 ? getMovementSpeed(type, level) : 0);
		setDigSpeedOfSword(stack, level >= 0 ? getDigSpeed(type, level) : 0);
	}

	public double getExtraDamage(EnumDemonWillType type, int willBracket)
	{
		if (willBracket < 0)
		{
			return 0;
		}

		switch (type)
		{
		case CORROSIVE:
		case DEFAULT:
			return defaultDamageAdded[willBracket];
		case DESTRUCTIVE:
			return destructiveDamageAdded[willBracket];
		case VENGEFUL:
			return vengefulDamageAdded[willBracket];
		case STEADFAST:
			return steadfastDamageAdded[willBracket];
		}

		return 0;
	}

	public double getAttackSpeed(EnumDemonWillType type, int willBracket)
	{
		switch (type)
		{
		case VENGEFUL:
			return vengefulAttackSpeed[willBracket];
		case DESTRUCTIVE:
			return destructiveAttackSpeed[willBracket];
		default:
			return -2.9;
		}
	}

	public double getHealthBonus(EnumDemonWillType type, int willBracket)
	{
		switch (type)
		{
		case STEADFAST:
			return healthBonus[willBracket];
		default:
			return 0;
		}
	}

	public double getMovementSpeed(EnumDemonWillType type, int willBracket)
	{
		switch (type)
		{
		case VENGEFUL:
			return movementSpeed[willBracket];
		default:
			return 0;
		}
	}

	public double getDigSpeed(EnumDemonWillType type, int willBracket)
	{
		switch (type)
		{
		case VENGEFUL:
//            return movementSpeed[willBracket];
		default:
			return defaultDigSpeedAdded[willBracket];
		}
	}

	/** A swing that hits nothing directly still cuts through whatever stands in front of the player. */
	@Override
	public boolean onEntitySwing(ItemStack stack, LivingEntity attacker, InteractionHand hand)
	{
		if (attacker instanceof ServerPlayer player && hand == InteractionHand.MAIN_HAND)
		{
			float scale = player.getAttackStrengthScale(0.5F);
			this.recalculatePowers(stack, player.level(), player);
			// A swing packet can be sent as often as a client likes; only a recovered one does anything.
			if (scale >= MIN_SWING_SCALE && sweep(stack, player, null, scale) > 0)
				stack.hurtAndBreak(durabilityFromMob, player, EquipmentSlot.MAINHAND);
		}
		return false;
	}

	/** Remembers how charged the attack was: by the time the hit lands the game has already reset it. */
	private void rememberScale(Player player)
	{
		player.getPersistentData().putFloat(SCALE_TAG, player.getAttackStrengthScale(0.5F));
	}

	/**
	 * Hits everything around the target, or in front of the player if there is none. Each hit is a separate attack:
	 * its damage doesn't depend on the ones before, and a protection mod can refuse it on its own.
	 */
	private int sweep(ItemStack stack, ServerPlayer attacker, @Nullable LivingEntity target, float scale)
	{
		ServerLevel level = attacker.serverLevel();
		AABB area = target != null ? target.getBoundingBox().expandTowards(2, 2, 2) : AABB.ofSize(attacker.getEyePosition().add(attacker.getLookAngle().scale(2)), 4, 4, 4);
		EnumDemonWillType type = this.getCurrentType(stack);
		int willBracket = this.getLevel(stack, PlayerDemonWillHandler.getTotalDemonWill(type, attacker));

		float base = (float) attacker.getAttributeValue(Attributes.ATTACK_DAMAGE) * (0.2F + scale * scale * 0.8F) * scale;
		boolean charged = scale > 0.9F;
		boolean sprinting = attacker.isSprinting() && charged;
		boolean falling = charged && !attacker.isSprinting() && attacker.fallDistance > 0.0F && !attacker.onGround() && !attacker.onClimbable() && !attacker.isInWater() && !attacker.hasEffect(MobEffects.BLINDNESS) && !attacker.isPassenger();
		attacker.resetAttackStrengthTicker();

		int hits = 0;
		for (LivingEntity victim : level.getEntitiesOfClass(LivingEntity.class, area, EntitySelector.LIVING_ENTITY_STILL_ALIVE))
		{
			if (victim == attacker || victim == target || !victim.isAttackable() || victim.skipAttackInteraction(attacker) || !attacker.hasLineOfSight(victim) || !Actors.mayAffect(level, attacker.getUUID(), victim))
				continue;

			DamageSource source = level.damageSources().playerAttack(attacker);
			CriticalHitEvent crit = CommonHooks.fireCriticalHit(attacker, victim, falling, falling ? 1.5F : 1.0F);
			float damage = EnchantmentHelper.modifyDamage(level, stack, victim, source, base) - base;
			damage = damage * scale + (crit.isCriticalHit() ? base * crit.getDamageMultiplier() : base);
			if (damage <= 0)
				continue;

			float health = victim.getHealth();
			if (!victim.hurt(source, damage))
				continue;

			hits++;
			float knockback = EnchantmentHelper.modifyKnockback(level, stack, victim, source, (float) attacker.getAttributeValue(Attributes.ATTACK_KNOCKBACK)) + (sprinting ? 1 : 0);
			if (knockback > 0)
				victim.knockback(knockback * 0.5F, Mth.sin(attacker.getYRot() * Mth.DEG_TO_RAD), -Mth.cos(attacker.getYRot() * Mth.DEG_TO_RAD));
			if (crit.isCriticalHit())
				attacker.crit(victim);

			attacker.setLastHurtMob(victim);
			EnchantmentHelper.doPostAttackEffects(level, victim, source);
			attacker.awardStat(Stats.DAMAGE_DEALT, Math.round((health - victim.getHealth()) * 10.0F));
			applyEffectToEntity(type, willBracket, victim, attacker);
		}

		if (hits > 0)
		{
			attacker.sweepAttack();
			attacker.causeFoodExhaustion(0.1F);
			level.playSound(null, attacker.getX(), attacker.getY(), attacker.getZ(), SoundEvents.PLAYER_ATTACK_SWEEP, attacker.getSoundSource(), 1.0F, 1.0F);
		}
		return hits;
	}

	public void applyEffectToEntity(EnumDemonWillType type, int willBracket, LivingEntity target, Player attacker)
	{
		switch (type)
		{
		case CORROSIVE:
			target.addEffect(new MobEffectInstance(MobEffects.WITHER, poisonTime[willBracket], poisonLevel[willBracket]));
			break;
		case DEFAULT:
			break;
		case DESTRUCTIVE:
			break;
		case STEADFAST:
			if (!target.isAlive())
			{
				float absorption = attacker.getAbsorptionAmount();
				attacker.addEffect(new MobEffectInstance(MobEffects.ABSORPTION, absorptionTime[willBracket], 127, true, false));
				attacker.setAbsorptionAmount((float) Math.min(absorption + target.getMaxHealth() * 0.05f, maxAbsorptionHearts));
			}
			break;
		case VENGEFUL:
			break;
		}
	}

	@Override
	public boolean hurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker)
	{
		if (attacker instanceof ServerPlayer player)
		{
			this.recalculatePowers(stack, player.level(), player);
			EnumDemonWillType type = this.getCurrentType(stack);
			applyEffectToEntity(type, this.getLevel(stack, PlayerDemonWillHandler.getTotalDemonWill(type, player)), target, player);

			float scale = player.getPersistentData().getFloat(SCALE_TAG);
			player.getPersistentData().remove(SCALE_TAG);
			if (scale >= MIN_SWING_SCALE)
				sweep(stack, player, target, scale);
		}
		return true;
	}

	@Override
	public void postHurtEnemy(ItemStack stack, LivingEntity target, LivingEntity attacker)
	{
		stack.hurtAndBreak(durabilityFromMob, attacker, EquipmentSlot.MAINHAND);
	}

	@Override
	public EnumDemonWillType getCurrentType(ItemStack stack)
	{

		CompoundTag tag = NBTHelper.read(stack);

		if (!tag.contains(Constants.NBT.WILL_TYPE))
		{
			return EnumDemonWillType.DEFAULT;
		}

		return Objects.requireNonNullElse(EnumDemonWillType.getType(tag.getString(Constants.NBT.WILL_TYPE)), EnumDemonWillType.DEFAULT);
	}

	public void setCurrentType(ItemStack stack, EnumDemonWillType type)
	{

		CompoundTag tag = NBTHelper.read(stack);

		NBTHelper.putString(stack, Constants.NBT.WILL_TYPE, type.toString());
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level world, Player player, InteractionHand hand)
	{
		recalculatePowers(player.getItemInHand(hand), world, player);

		return super.use(world, player, hand);
	}

	@Override
	public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged)
	{
		return oldStack.getItem() != newStack.getItem();
	}

	private int getLevel(ItemStack stack, double soulsRemaining)
	{
		int lvl = -1;
		for (int i = 0; i < soulBracket.length; i++)
		{
			if (soulsRemaining >= soulBracket[i])
			{
				lvl = i;
			}
		}

		return lvl;
	}

	@Override
	@OnlyIn(Dist.CLIENT)
	public void appendHoverText(ItemStack stack, Item.TooltipContext world, List<Component> tooltip, TooltipFlag flag)
	{
		if (!NBTHelper.hasTag(stack))
			return;

		EnumDemonWillType type = getCurrentType(stack);
		Player player = ClientAccess.get().player();
		double will = player != null ? PlayerDemonWillHandler.getTotalDemonWill(type, player) : 0;
		int level = getLevel(stack, will);

		SentientTooltipHelper.appendSentientTooltip(
				tooltip,
				flag,
				"tooltip.bloodmagic.sentientScythe.desc",
				type,
				level,
				getExtraDamage(type, level),
				2.0,
				level >= 0 ? defaultDigSpeedAdded[level] : null,
				poisonTime[Math.max(0, level)], poisonLevel[Math.max(0, level)],
				absorptionTime[Math.max(0, level)],
				type == EnumDemonWillType.VENGEFUL ? movementSpeed[Math.max(0, level)] : 0);
	}

	@Override
	public boolean onLeftClickEntity(ItemStack stack, Player player, Entity entity)
	{
		rememberScale(player);
		recalculatePowers(stack, player.getCommandSenderWorld(), player);

		double drain = this.getDrainOfActivatedSword(stack);
		if (drain > 0)
		{
			EnumDemonWillType type = getCurrentType(stack);
			double soulsRemaining = PlayerDemonWillHandler.getTotalDemonWill(type, player);

			if (drain > soulsRemaining)
			{
				return false;
			} else
			{
				PlayerDemonWillHandler.consumeDemonWill(type, player, drain);
			}
		}

		return super.onLeftClickEntity(stack, player, entity);
	}

	@Override
	public List<ItemStack> getRandomDemonWillDrop(LivingEntity killedEntity, LivingEntity attackingEntity, ItemStack stack, int looting)
	{
		List<ItemStack> soulList = new ArrayList<>();

		if (killedEntity.getCommandSenderWorld().getDifficulty() != Difficulty.PEACEFUL && !(killedEntity instanceof Enemy))
		{
			return soulList;
		}

		double willModifier = killedEntity instanceof Slime ? 0.67 : 1;

		IDemonWill soul;

		EnumDemonWillType type = this.getCurrentType(stack);
		switch (type)
		{
		case CORROSIVE:
			soul = ((IDemonWill) BloodMagicItems.MONSTER_SOUL_CORROSIVE.get());
			break;
		case DESTRUCTIVE:
			soul = ((IDemonWill) BloodMagicItems.MONSTER_SOUL_DESTRUCTIVE.get());
			break;
		case STEADFAST:
			soul = ((IDemonWill) BloodMagicItems.MONSTER_SOUL_STEADFAST.get());
			break;
		case VENGEFUL:
			soul = ((IDemonWill) BloodMagicItems.MONSTER_SOUL_VENGEFUL.get());
			break;
		default:
			soul = ((IDemonWill) BloodMagicItems.MONSTER_SOUL_RAW.get());
			break;
		}

		for (int i = 0; i <= looting; i++)
		{
			if (i == 0 || attackingEntity.getCommandSenderWorld().random.nextDouble() < 0.4)
			{
				ItemStack soulStack = soul.createWill(willModifier * (this.getDropOfActivatedSword(stack) * attackingEntity.getCommandSenderWorld().random.nextDouble() + this.getStaticDropOfActivatedSword(stack)) * killedEntity.getMaxHealth() / 20d);
				soulList.add(soulStack);
			}
		}

		return soulList;
	}

	/** Depends on how much will the player carries, so it is worked out per stack and not stored on the item. */
	@Override
	public ItemAttributeModifiers getDefaultAttributeModifiers(ItemStack stack)
	{
		return ItemAttributeModifiers.builder()
				.add(Attributes.ATTACK_DAMAGE, new AttributeModifier(BASE_ATTACK_DAMAGE_ID, getDamageOfActivatedSword(stack), AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
				.add(Attributes.ATTACK_SPEED, new AttributeModifier(BASE_ATTACK_SPEED_ID, getAttackSpeedOfSword(stack), AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
				.add(Attributes.MAX_HEALTH, new AttributeModifier(BloodMagic.rl("sentient_health"), getHealthBonusOfSword(stack), AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
				.add(Attributes.MOVEMENT_SPEED, new AttributeModifier(BloodMagic.rl("sentient_speed"), getSpeedOfSword(stack), AttributeModifier.Operation.ADD_VALUE), EquipmentSlotGroup.MAINHAND)
				.build();
	}

	public double getDamageOfActivatedSword(ItemStack stack)
	{

		CompoundTag tag = NBTHelper.read(stack);
		return tag.getDouble(Constants.NBT.SOUL_SWORD_DAMAGE);
	}

	public void setDamageOfActivatedSword(ItemStack stack, double damage)
	{

		CompoundTag tag = NBTHelper.read(stack);

		NBTHelper.putDouble(stack, Constants.NBT.SOUL_SWORD_DAMAGE, damage);
	}

	public double getDrainOfActivatedSword(ItemStack stack)
	{

		CompoundTag tag = NBTHelper.read(stack);
		return tag.getDouble(Constants.NBT.SOUL_SWORD_ACTIVE_DRAIN);
	}

	public void setDrainOfActivatedSword(ItemStack stack, double drain)
	{

		CompoundTag tag = NBTHelper.read(stack);

		NBTHelper.putDouble(stack, Constants.NBT.SOUL_SWORD_ACTIVE_DRAIN, drain);
	}

	public double getStaticDropOfActivatedSword(ItemStack stack)
	{

		CompoundTag tag = NBTHelper.read(stack);
		return tag.getDouble(Constants.NBT.SOUL_SWORD_STATIC_DROP);
	}

	public void setStaticDropOfActivatedSword(ItemStack stack, double drop)
	{

		CompoundTag tag = NBTHelper.read(stack);

		NBTHelper.putDouble(stack, Constants.NBT.SOUL_SWORD_STATIC_DROP, drop);
	}

	public double getDropOfActivatedSword(ItemStack stack)
	{

		CompoundTag tag = NBTHelper.read(stack);
		return tag.getDouble(Constants.NBT.SOUL_SWORD_DROP);
	}

	public void setDropOfActivatedSword(ItemStack stack, double drop)
	{

		CompoundTag tag = NBTHelper.read(stack);

		NBTHelper.putDouble(stack, Constants.NBT.SOUL_SWORD_DROP, drop);
	}

	public double getHealthBonusOfSword(ItemStack stack)
	{

		CompoundTag tag = NBTHelper.read(stack);
		return tag.getDouble(Constants.NBT.SOUL_SWORD_HEALTH);
	}

	public void setHealthBonusOfSword(ItemStack stack, double hp)
	{

		CompoundTag tag = NBTHelper.read(stack);

		NBTHelper.putDouble(stack, Constants.NBT.SOUL_SWORD_HEALTH, hp);
	}

	public double getAttackSpeedOfSword(ItemStack stack)
	{

		CompoundTag tag = NBTHelper.read(stack);
		return tag.getDouble(Constants.NBT.SOUL_SWORD_ATTACK_SPEED);
	}

	public void setAttackSpeedOfSword(ItemStack stack, double speed)
	{

		CompoundTag tag = NBTHelper.read(stack);

		NBTHelper.putDouble(stack, Constants.NBT.SOUL_SWORD_ATTACK_SPEED, speed);
	}

	public double getSpeedOfSword(ItemStack stack)
	{

		CompoundTag tag = NBTHelper.read(stack);
		return tag.getDouble(Constants.NBT.SOUL_SWORD_SPEED);
	}

	public void setSpeedOfSword(ItemStack stack, double speed)
	{

		CompoundTag tag = NBTHelper.read(stack);

		NBTHelper.putDouble(stack, Constants.NBT.SOUL_SWORD_SPEED, speed);
	}

	public double getDigSpeedOfSword(ItemStack stack)
	{

		CompoundTag tag = NBTHelper.read(stack);
		return tag.getDouble(Constants.NBT.SOUL_SWORD_DIG_SPEED);
	}

	public void setDigSpeedOfSword(ItemStack stack, double speed)
	{

		CompoundTag tag = NBTHelper.read(stack);

		NBTHelper.putDouble(stack, Constants.NBT.SOUL_SWORD_DIG_SPEED, speed);
	}
}
