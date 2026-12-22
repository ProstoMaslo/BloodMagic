package wayoftime.bloodmagic.common.item.sigil;

import net.minecraft.core.BlockPos;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.Entity;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import wayoftime.bloodmagic.common.block.BloodMagicBlocks;
import wayoftime.bloodmagic.core.data.SoulNetwork;
import wayoftime.bloodmagic.core.data.SoulTicket;
import wayoftime.bloodmagic.entity.projectile.EntityBloodLight;
import wayoftime.bloodmagic.util.Constants;
import wayoftime.bloodmagic.util.helper.BlockProtectionHelper;
import wayoftime.bloodmagic.util.helper.NBTHelper;
import wayoftime.bloodmagic.util.helper.NetworkHelper;
import wayoftime.bloodmagic.util.helper.PlayerHelper;
import wayoftime.bloodmagic.ConfigManager;

public class ItemSigilBloodLight extends ItemSigilBase
{
	public ItemSigilBloodLight()
	{
		super("bloodlight", 10);
	}

	@Override
	public int getLpUsed()
	{
		return ConfigManager.COMMON.sigilBloodLightCost.get();
	}

	@Override
	public void inventoryTick(ItemStack stack, Level worldIn, Entity entityIn, int itemSlot, boolean isSelected)
	{
		if (!worldIn.isClientSide && getCooldownRemainder(stack) > 0)
			reduceCooldown(stack);
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level world, Player player, InteractionHand hand)
	{
		ItemStack stack = player.getItemInHand(hand);
		if (PlayerHelper.isFakePlayer(player))
			return InteractionResultHolder.fail(stack);
		if (world.isClientSide || getCooldownRemainder(stack) > 0)
			return InteractionResultHolder.pass(stack);

		BlockHitResult hit = getPlayerPOVHitResult(world, player, ClipContext.Fluid.NONE);
		BlockPos pos = hit.getBlockPos().relative(hit.getDirection());
		boolean aimsAtBlock = hit.getType() == HitResult.Type.BLOCK;
		if (aimsAtBlock && (!world.isEmptyBlock(pos) || !BlockProtectionHelper.canPlaceBlock(world, pos, player)))
			return InteractionResultHolder.pass(stack);
		if (!NetworkHelper.getSoulNetwork(getBinding(stack)).syphonAndDamage(player, SoulTicket.item(stack, world, player, getLpUsed())).isSuccess())
			return InteractionResultHolder.pass(stack);

		if (aimsAtBlock)
		{
			world.setBlockAndUpdate(pos, BloodMagicBlocks.BLOOD_LIGHT.get().defaultBlockState());
			player.swing(hand, true);
		} else
		{
			EntityBloodLight light = new EntityBloodLight(world, player);
			light.shootFromRotation(player, player.getXRot(), player.getYRot(), 0.0F, 1.5F, 1.0F);
			world.addFreshEntity(light);
		}
		resetCooldown(stack);
		return InteractionResultHolder.pass(stack);
	}

	@Override
	public boolean shouldCauseReequipAnimation(ItemStack oldStack, ItemStack newStack, boolean slotChanged)
	{
		return oldStack.getItem() != newStack.getItem();
	}

	public int getCooldownRemainder(ItemStack stack)
	{
		return NBTHelper.read(stack).getInt(Constants.NBT.TICKS_REMAINING);
	}

	public void reduceCooldown(ItemStack stack)
	{
		NBTHelper.putInt(stack, Constants.NBT.TICKS_REMAINING, getCooldownRemainder(stack) - 1);
	}

	public void resetCooldown(ItemStack stack)
	{
		NBTHelper.putInt(stack, Constants.NBT.TICKS_REMAINING, 10);
	}
}
