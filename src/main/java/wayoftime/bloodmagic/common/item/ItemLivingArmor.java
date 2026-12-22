package wayoftime.bloodmagic.common.item;

import net.minecraft.world.entity.LivingEntity;
import wayoftime.bloodmagic.common.registries.BloodMagicArmorMaterials;
import net.minecraft.world.entity.EquipmentSlotGroup;
import net.minecraft.world.item.component.ItemAttributeModifiers;
import net.minecraft.world.item.Item;
import java.util.List;
import java.util.function.Consumer;


import net.minecraft.world.item.*;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.network.chat.Component;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import wayoftime.bloodmagic.core.LivingArmorRegistrar;
import wayoftime.bloodmagic.core.living.ILivingContainer;
import wayoftime.bloodmagic.core.living.LivingStats;
import wayoftime.bloodmagic.core.living.LivingUtil;

public class ItemLivingArmor extends ArmorItem implements ILivingContainer
{

	private static final int MAX_ABSORPTION = 100000;

	public ItemLivingArmor(ArmorItem.Type type)
	{
		super(BloodMagicArmorMaterials.LIVING, type, new Item.Properties().durability(type.getDurability(33)));
	}

	@Override
	public boolean isValidRepairItem(ItemStack toRepair, ItemStack repair)
	{
		return repair.getItem() == BloodMagicItems.REAGENT_BINDING.get() || super.isValidRepairItem(toRepair, repair);
	}

//	@Override
//	public void setDamage(ItemStack stack, int damage)
//	{
//		this.damageItem(stack, amount, entity, onBroken)
//		if (this.slot != EquipmentSlotType.CHEST)
//		{
//			return;
//		}
//		if (damage >= this.getMaxDamage(stack))
//		{
//			super.setDamage(stack, this.getMaxDamage(stack) - 1);
//		}
//	}

	@Override
	public <T extends LivingEntity> int damageItem(ItemStack stack, int amount, T entity, Consumer<Item> onBroken)
	{
		if (this != BloodMagicItems.LIVING_PLATE.get())
		{
			return super.damageItem(stack, amount, entity, onBroken);
		}

		int durRemaining = (stack.getMaxDamage() - 1 - stack.getDamageValue());
		int value = Math.max(Math.min(durRemaining, amount), 0);

//		System.out.println("value: " + value + ", damage of stack: " + stack.getDamage() + ", max damage of stack: " + stack.getMaxDamage());
		return value;
	}

	@Override
	public ItemAttributeModifiers getDefaultAttributeModifiers(ItemStack stack)
	{
		ItemAttributeModifiers base = super.getDefaultAttributeModifiers(stack);
		if (getType() != ArmorItem.Type.CHESTPLATE || stack.getMaxDamage() - stack.getDamageValue() <= 1)
			return base;

		LivingStats stats = getLivingStats(stack);
		if (stats == null)
			return base;

		ItemAttributeModifiers.Builder modifiers = ItemAttributeModifiers.builder();
		base.modifiers().forEach(entry -> modifiers.add(entry.attribute(), entry.modifier(), entry.slot()));
		stats.getUpgrades().forEach((upgrade, experience) -> {
			if (upgrade.getAttributeProvider() != null)
				upgrade.getAttributeProvider().handleAttributes(stats, (attribute, modifier) -> modifiers.add(attribute, modifier, EquipmentSlotGroup.CHEST), upgrade.getKey().withPrefix("living_armor/"), upgrade, upgrade.getLevel(experience.intValue()));
		});

		return modifiers.build();
	}

    @Override
    public boolean canLivingEvolve() {
        return true;
    }

    @Override
	@OnlyIn(Dist.CLIENT)
	public void appendHoverText(ItemStack stack, Item.TooltipContext world, List<Component> tooltip, TooltipFlag flag)
	{
		ILivingContainer.appendLivingTooltip(stack, getLivingStats(stack), tooltip, flag, true);
	}

	@Override
	public boolean canElytraFly(ItemStack stack, LivingEntity entity)
	{
		return hasElytraUpgrade(stack, entity) && stack.getDamageValue() < stack.getMaxDamage() - 1;
	}

	@Override
	public boolean elytraFlightTick(ItemStack stack, LivingEntity entity, int flightTicks)
	{
		if (!entity.level().isClientSide && (flightTicks + 1) % 40 == 0)
			stack.hurtAndBreak(1, entity, EquipmentSlot.CHEST);
		return true;
	}

	public boolean hasElytraUpgrade(ItemStack stack, LivingEntity entity)
	{
		if (stack.getItem() instanceof ItemLivingArmor && entity instanceof Player && LivingUtil.hasFullSet((Player) entity))
			return LivingStats.fromPlayer((Player) entity, true).getLevel(LivingArmorRegistrar.UPGRADE_ELYTRA.get().getKey()) > 0;
		else
			return false;
	}

	public boolean makesPiglinsNeutral(ItemStack stack, LivingEntity wearer)
	{
		if (stack.getItem() instanceof ItemLivingArmor && wearer instanceof Player && LivingUtil.hasFullSet((Player) wearer)) {
			return LivingStats.fromPlayer((Player) wearer, true).getLevel(LivingArmorRegistrar.UPGRADE_GILDED.get().getKey()) > 0;
		}
		return false;
	}
}
