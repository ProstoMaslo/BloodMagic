package wayoftime.bloodmagic.util.handler.event;

import net.neoforged.bus.api.SubscribeEvent;
import net.neoforged.neoforge.event.entity.living.LivingDropsEvent;

import net.neoforged.neoforge.event.entity.player.ItemEntityPickupEvent;
import net.neoforged.neoforge.common.util.TriState;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.item.enchantment.Enchantment;
import net.minecraft.core.registries.Registries;
import net.minecraft.core.Holder;


import net.minecraft.core.BlockPos;
import net.minecraft.world.Difficulty;
import net.minecraft.world.damagesource.DamageSource;
import net.minecraft.world.effect.MobEffectInstance;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.Mob;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.BlockGetter;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.LevelReader;
import wayoftime.bloodmagic.BloodMagic;
import wayoftime.bloodmagic.api.compat.EnumDemonWillType;
import wayoftime.bloodmagic.api.compat.IDemonWill;
import wayoftime.bloodmagic.api.compat.IDemonWillWeapon;
import wayoftime.bloodmagic.common.item.BloodMagicItems;
import wayoftime.bloodmagic.potion.BloodMagicPotions;
import wayoftime.bloodmagic.util.BMLog;
import wayoftime.bloodmagic.will.PlayerDemonWillHandler;
import java.util.List;

public class WillHandler
{

	@SubscribeEvent
	public void onItemPickup(ItemEntityPickupEvent.Pre event)
	{
		ItemEntity item = event.getItemEntity();
		ItemStack stack = item.getItem();
		if (!(stack.getItem() instanceof IDemonWill will) || item.hasPickUpDelay())
			return;
		// Dropped for somebody else.
		if (item.getTarget() != null && !item.getTarget().equals(event.getPlayer().getUUID()))
			return;

		Player player = event.getPlayer();
		EnumDemonWillType pickupType = will.getType(stack);
		ItemStack remainder = PlayerDemonWillHandler.addDemonWill(player, stack);

		if (remainder.isEmpty() || will.getWill(pickupType, stack) < 0.0001 || PlayerDemonWillHandler.isDemonWillFull(pickupType, player))
		{
			event.setCanPickup(TriState.FALSE);
			player.take(item, stack.getCount());
			item.discard();
		}
	}

//	@SubscribeEvent
//	public static void onEntityAttacked(LivingDeathEvent event)
//	{
//		if (event.getSource() instanceof EntityDamageSourceIndirect)
//		{
//			Entity sourceEntity = event.getSource().getImmediateSource();
//
//			if (sourceEntity instanceof EntitySentientArrow)
//			{
//				((EntitySentientArrow) sourceEntity).reimbursePlayer(event.getEntityLiving(), event.getEntityLiving().getMaxHealth());
//			}
//		}
//	}

	// Add/Drop Demon Will for Player
	@SubscribeEvent
	public void onLivingDrops(LivingDropsEvent event)
	{
		LivingEntity attackedEntity = event.getEntity();
		DamageSource source = event.getSource();
		Entity entity = source.getEntity();

		if (attackedEntity.hasEffect(BloodMagicPotions.SOUL_SNARE) && (attackedEntity instanceof Mob || attackedEntity.getCommandSenderWorld().getDifficulty() == Difficulty.PEACEFUL))
		{
			MobEffectInstance eff = attackedEntity.getEffect(BloodMagicPotions.SOUL_SNARE);
			int lvl = eff.getAmplifier();

			double amountOfSouls = attackedEntity.getCommandSenderWorld().random.nextDouble() * (lvl + 1) * (lvl + 1) * 4 + 1;
			ItemStack soulStack = ((IDemonWill) BloodMagicItems.MONSTER_SOUL_RAW.get()).createWill(amountOfSouls);
			event.getDrops().add(new ItemEntity(attackedEntity.getCommandSenderWorld(), attackedEntity.getX(), attackedEntity.getY(), attackedEntity.getZ(), soulStack));
		}

		if (entity != null && entity instanceof Player)
		{
			Player player = (Player) entity;
			ItemStack heldStack = player.getMainHandItem();
			if (heldStack.getItem() instanceof IDemonWillWeapon && !player.getCommandSenderWorld().isClientSide)
			{
				IDemonWillWeapon demonWillWeapon = (IDemonWillWeapon) heldStack.getItem();
				List<ItemStack> droppedSouls = demonWillWeapon.getRandomDemonWillDrop(attackedEntity, player, heldStack, getLooting(player, heldStack));
				if (!droppedSouls.isEmpty())
				{
					ItemStack remainder;
					for (ItemStack willStack : droppedSouls)
					{
						remainder = PlayerDemonWillHandler.addDemonWill(player, willStack);

						if (!remainder.isEmpty())
						{
							EnumDemonWillType pickupType = ((IDemonWill) remainder.getItem()).getType(remainder);
							if (((IDemonWill) remainder.getItem()).getWill(pickupType, remainder) >= 0.0001)
							{
								event.getDrops().add(new ItemEntity(attackedEntity.getCommandSenderWorld(), attackedEntity.getX(), attackedEntity.getY(), attackedEntity.getZ(), remainder));
							}
						}
					}
					player.inventoryMenu.broadcastChanges();
				}
			}
		}
	}

	public static boolean isBlockLoaded(BlockGetter world, BlockPos pos)
	{

		if (world == null || pos.getY() < world.getMinBuildHeight() || pos.getY() > world.getMaxBuildHeight())
		{
			return false;
		} else if (world instanceof LevelReader)
		{
			// Note: We don't bother checking if it is a world and then isBlockPresent
			// because
			// all that does is also validate the y value is in bounds, and we already check
			// to make
			// sure the position is valid both in the y and xz directions
			return ((LevelReader) world).hasChunkAt(pos);
		}
		return true;
	}

	private static int getLooting(Player player, ItemStack weapon)
	{
		Holder<Enchantment> looting = player.registryAccess().lookupOrThrow(Registries.ENCHANTMENT).getOrThrow(Enchantments.LOOTING);
		return weapon.getEnchantmentLevel(looting);
	}
}
