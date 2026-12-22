package wayoftime.bloodmagic.common.item.sigil;

import wayoftime.bloodmagic.util.helper.BlockProtectionHelper;
import net.minecraft.world.phys.shapes.CollisionContext;

import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.block.FrostedIceBlock;

import net.minecraft.world.level.block.Blocks;
import net.minecraft.util.Mth;

import net.minecraft.core.BlockPos;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import wayoftime.bloodmagic.util.helper.PlayerHelper;
import wayoftime.bloodmagic.ConfigManager;

public class ItemSigilFrost extends ItemSigilToggleableBase
{
	/** The same reach as the first level of Frost Walker. */
	private static final int RADIUS = 3;

	public ItemSigilFrost()
	{
		super("frost", 100);
	}

	@Override
	public int getLpUsed()
	{
		return ConfigManager.COMMON.sigilFrostCost.get();
	}

	@Override
	public void onSigilUpdate(ItemStack stack, Level world, Player player, int itemSlot, boolean isSelected)
	{
		if (PlayerHelper.isFakePlayer(player))
			return;

		if (!player.onGround())
			return;

		BlockPos center = player.blockPosition().below();
		BlockState ice = Blocks.FROSTED_ICE.defaultBlockState();
		for (BlockPos pos : BlockPos.betweenClosed(center.offset(-RADIUS, 0, -RADIUS), center.offset(RADIUS, 0, RADIUS)))
		{
			if (!pos.closerToCenterThan(player.position(), RADIUS) || !world.getBlockState(pos.above()).isAir())
				continue;
			if (world.getBlockState(pos) != FrostedIceBlock.meltsInto() || !world.isUnobstructed(ice, pos, CollisionContext.empty()))
				continue;
			if (BlockProtectionHelper.tryPlaceBlock(world, pos.immutable(), ice, player))
				world.scheduleTick(pos.immutable(), Blocks.FROSTED_ICE, Mth.nextInt(world.random, 60, 120));
		}
	}
}
