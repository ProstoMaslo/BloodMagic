package wayoftime.bloodmagic.common.item.sigil;

import wayoftime.bloodmagic.util.helper.BlockProtectionHelper;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResultHolder;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.ClipContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.BucketPickup;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.material.Fluids;
import net.minecraft.world.phys.BlockHitResult;
import net.minecraft.world.phys.HitResult;
import net.neoforged.neoforge.fluids.FluidStack;
import wayoftime.bloodmagic.core.data.SoulTicket;
import wayoftime.bloodmagic.util.helper.NetworkHelper;
import wayoftime.bloodmagic.util.helper.PlayerHelper;
import wayoftime.bloodmagic.ConfigManager;

public class ItemSigilVoid extends ItemSigilFluidBase
{
	public ItemSigilVoid()
	{
		super("void", 50, new FluidStack(Fluids.EMPTY, 1000));
	}

	@Override
	public int getLpUsed()
	{
		return ConfigManager.COMMON.sigilVoidCost.get();
	}

	@Override
	public InteractionResultHolder<ItemStack> use(Level world, Player player, InteractionHand hand)
	{
		ItemStack stack = player.getItemInHand(hand);
		if (PlayerHelper.isFakePlayer(player))
			return InteractionResultHolder.fail(stack);
		if (world.isClientSide)
			return InteractionResultHolder.pass(stack);

		BlockHitResult hit = getPlayerPOVHitResult(world, player, ClipContext.Fluid.SOURCE_ONLY);
		if (hit.getType() != HitResult.Type.BLOCK)
			return InteractionResultHolder.fail(stack);

		BlockPos pos = hit.getBlockPos();
		BlockState state = world.getBlockState(pos);
		if (world.mayInteract(player, pos) && player.mayUseItemAt(pos, hit.getDirection(), stack) && !state.getFluidState().isEmpty() && state.getBlock() instanceof BucketPickup pickup && BlockProtectionHelper.canPlaceBlock(world, pos, player) && pay(stack, world, player))
		{
			pickup.pickupBlock(player, world, pos, state);
			return InteractionResultHolder.success(stack);
		}
		return InteractionResultHolder.pass(stack);
	}
}