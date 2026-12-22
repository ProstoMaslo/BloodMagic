package wayoftime.bloodmagic.common.item.sigil;

import net.neoforged.neoforge.event.entity.player.BonemealEvent;
import net.neoforged.neoforge.event.EventHooks;

import wayoftime.bloodmagic.util.helper.BlockProtectionHelper;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.BonemealableBlock;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.core.Direction;
import net.minecraft.core.BlockPos;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.Level;
import net.minecraft.server.level.ServerLevel;
import wayoftime.bloodmagic.core.data.SoulTicket;
import wayoftime.bloodmagic.util.helper.NetworkHelper;
import wayoftime.bloodmagic.util.helper.PlayerHelper;
import wayoftime.bloodmagic.ConfigManager;

public class ItemSigilGreenGrove extends ItemSigilToggleableBase
{
	private static final int RANGE = 3;
	private static final int VERTICAL_RANGE = 2;

	public ItemSigilGreenGrove()
	{
		super("green_grove", 150);
	}

	@Override
	public int getLpUsed()
	{
		return ConfigManager.COMMON.sigilGreenGroveCost.get();
	}

	@Override
	public boolean onSigilUse(ItemStack stack, Player player, Level world, BlockPos blockPos, Direction side, Vec3 vec)
	{
		if (PlayerHelper.isFakePlayer(player) || !(world instanceof ServerLevel level) || !BlockProtectionHelper.canPlaceBlock(world, blockPos, player))
			return false;
		if (!canGrow(level, blockPos) || !NetworkHelper.getSoulNetwork(getBinding(stack)).syphonAndDamage(player, SoulTicket.item(stack, world, player, getLpUsed())).isSuccess())
			return false;
		if (!grow(level, blockPos, player, stack))
			return false;
		world.levelEvent(2005, blockPos, 0);
		return true;
	}

	@Override
	public void onSigilUpdate(ItemStack stack, Level worldIn, Player player, int itemSlot, boolean isSelected)
	{
		if (PlayerHelper.isFakePlayer(player) || !(worldIn instanceof ServerLevel level))
			return;

		BlockPos center = player.blockPosition();
		for (BlockPos pos : BlockPos.betweenClosed(center.offset(-RANGE, -VERTICAL_RANGE, -RANGE), center.offset(RANGE, VERTICAL_RANGE, RANGE)))
		{
			// The dice first: they rule out nearly every position before the world is asked anything.
			if (level.random.nextInt(50) != 0 || level.getBlockState(pos).is(Blocks.GRASS_BLOCK) || !canGrow(level, pos))
				continue;
			BlockPos target = pos.immutable();
			if (BlockProtectionHelper.canPlaceBlock(level, target, player) && grow(level, target, player, stack))
				level.levelEvent(2005, target, 0);
		}
	}

	private static boolean canGrow(ServerLevel level, BlockPos pos)
	{
		BlockState state = level.getBlockState(pos);
		return state.getBlock() instanceof BonemealableBlock plant && plant.isValidBonemealTarget(level, pos, state);
	}

	/** Grows the plant as bone meal would. The sigil itself is never used up, whatever another mod does with the event. */
	private static boolean grow(ServerLevel level, BlockPos pos, Player player, ItemStack stack)
	{
		BlockState before = level.getBlockState(pos);
		BonemealEvent event = EventHooks.fireBonemealEvent(player, level, pos, before, stack.copy());
		if (event.isCanceled())
			return event.isSuccessful();

		BonemealableBlock plant = (BonemealableBlock) before.getBlock();
		if (plant.isBonemealSuccess(level, level.random, pos, before))
			plant.performBonemeal(level, level.random, pos, before);
		return level.getBlockState(pos) != before;
	}

}
