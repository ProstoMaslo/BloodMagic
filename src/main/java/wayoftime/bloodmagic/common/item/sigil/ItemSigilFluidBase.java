package wayoftime.bloodmagic.common.item.sigil;

import wayoftime.bloodmagic.util.helper.PlayerHelper;
import wayoftime.bloodmagic.util.helper.NetworkHelper;

import wayoftime.bloodmagic.core.data.SoulTicket;
import net.neoforged.neoforge.fluids.FluidType;

import net.minecraft.world.phys.HitResult;
import net.minecraft.world.phys.BlockHitResult;

import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.level.block.SimpleWaterloggedBlock;

import net.minecraft.world.level.ClipContext;
import net.minecraft.world.item.ItemStack;

import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.InteractionHand;

import javax.annotation.Nullable;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.entity.player.Player;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.Level;
import net.neoforged.neoforge.fluids.FluidStack;
import net.neoforged.neoforge.fluids.FluidUtil;
import net.neoforged.neoforge.fluids.capability.IFluidHandler;
import net.neoforged.neoforge.fluids.capability.IFluidHandler.FluidAction;
import wayoftime.bloodmagic.util.helper.BlockProtectionHelper;

public abstract class ItemSigilFluidBase extends ItemSigilBase
{
	// Class for sigils that interact with fluids, either creating or deleting them.
	// Sigils still have to define their own onRightClick behavior, but the actual
	// fluid-interacting code is largely limited to here.
	public final FluidStack sigilFluid;

	public ItemSigilFluidBase(String name, int lpUsed, FluidStack fluid)
	{
		super(name, lpUsed);
		sigilFluid = fluid;
	}

	public ItemSigilFluidBase(String name, FluidStack fluid)
	{
		super(name);
		sigilFluid = fluid;
	}

	public ItemSigilFluidBase(String name)
	{
		super(name);
		sigilFluid = null;
	}

	// The following are handler functions for fluids, all genericized.
	// They're all based off of the Forge FluidUtil methods, but directly taking the
	// sigilFluid constant instead of getting an argument.

	@Nullable
	protected IFluidHandler getFluidHandler(Level world, BlockPos pos, @Nullable Direction side)
	{
		return FluidUtil.getFluidHandler(world, pos, side).orElse(null);
	}

	/*
	 * Tries to insert fluid into a fluid handler. If doTransfer is false, only
	 * simulate the transfer. If true, actually do so. Returns true if the transfer
	 * is successful, false otherwise.
	 */
	protected boolean tryInsertSigilFluid(IFluidHandler destination, boolean doTransfer)
	{
		if (destination == null)
			return false;
		return destination.fill(sigilFluid, doTransfer ? FluidAction.EXECUTE : FluidAction.SIMULATE) > 0;
	}

	/** Fills the tank that was clicked, or else waterlogs or fills the space next to it. Pays only for what happens. */
	protected InteractionResultHolder<ItemStack> pour(Level world, Player player, InteractionHand hand)
	{
		ItemStack stack = player.getItemInHand(hand);
		if (PlayerHelper.isFakePlayer(player))
			return InteractionResultHolder.fail(stack);
		if (world.isClientSide)
			return InteractionResultHolder.pass(stack);

		BlockHitResult hit = getPlayerPOVHitResult(world, player, ClipContext.Fluid.NONE);
		if (hit.getType() != HitResult.Type.BLOCK)
			return InteractionResultHolder.fail(stack);

		BlockPos clicked = hit.getBlockPos();
		Direction side = hit.getDirection();
		BlockPos beside = clicked.relative(side);
		if (!world.mayInteract(player, clicked) || !player.mayUseItemAt(beside, side, stack))
			return InteractionResultHolder.pass(stack);

		boolean isTank = false;
		for (Direction access : new Direction[] { null, side })
		{
			IFluidHandler tank = getFluidHandler(world, clicked, access);
			isTank |= tank != null;
			if (tryInsertSigilFluid(tank, false) && BlockProtectionHelper.canPlaceBlock(world, clicked, player) && pay(stack, world, player))
			{
				tryInsertSigilFluid(tank, true);
				return InteractionResultHolder.success(stack);
			}
		}

		if (sigilFluid.is(Fluids.WATER) && (waterlog(world, player, stack, clicked) || waterlog(world, player, stack, beside)))
			return InteractionResultHolder.success(stack);
		if (!isTank && tryPlaceSigilFluid(player, world, beside, stack))
			return InteractionResultHolder.success(stack);
		return InteractionResultHolder.pass(stack);
	}

	protected boolean pay(ItemStack stack, Level world, Player player)
	{
		return NetworkHelper.getSoulNetwork(getBinding(stack)).syphonAndDamage(player, SoulTicket.item(stack, world, player, getLpUsed())).isSuccess();
	}

	private boolean waterlog(Level world, Player player, ItemStack stack, BlockPos pos)
	{
		BlockState state = world.getBlockState(pos);
		if (!(state.getBlock() instanceof SimpleWaterloggedBlock block) || !block.canPlaceLiquid(player, world, pos, state, Fluids.WATER))
			return false;
		if (!BlockProtectionHelper.canPlaceBlock(world, pos, player) || !pay(stack, world, player))
			return false;
		return block.placeLiquid(world, pos, state, Fluids.WATER.getSource(false));
	}

	private boolean tryPlaceSigilFluid(Player player, Level world, BlockPos pos, ItemStack stack)
	{
		BlockState old = world.getBlockState(pos);
		if (!old.isAir() && !old.canBeReplaced() || old.getFluidState().isSourceOfType(sigilFluid.getFluid()))
			return false;

		FluidType type = sigilFluid.getFluidType();
		BlockState state = type.getBlockForFluidState(world, pos, sigilFluid.getFluid().defaultFluidState());
		if (!BlockProtectionHelper.canPlaceBlock(world, pos, state, player) || !pay(stack, world, player))
			return false;

		if (world.dimensionType().ultraWarm() && type.isVaporizedOnPlacement(world, pos, sigilFluid))
		{
			type.onVaporize(player, world, pos, sigilFluid);
			return true;
		}
		if (!old.isAir() && !old.liquid())
			world.destroyBlock(pos, true, player);
		return world.setBlock(pos, state, Block.UPDATE_ALL_IMMEDIATE);
	}
}