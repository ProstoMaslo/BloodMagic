package wayoftime.bloodmagic.common.item;

import wayoftime.bloodmagic.util.helper.BlockProtectionHelper;
import net.minecraft.world.entity.LivingEntity;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import wayoftime.bloodmagic.BloodMagic;
import wayoftime.bloodmagic.common.block.BloodMagicBlocks;
import wayoftime.bloodmagic.common.tile.TileAlchemyArray;
import java.util.List;

public class ItemArcaneAshes extends Item
{
	public ItemArcaneAshes()
	{
		super(new Item.Properties().stacksTo(1).durability(20));
	}

	@Override
	@OnlyIn(Dist.CLIENT)
	public void appendHoverText(ItemStack stack, Item.TooltipContext world, List<Component> tooltip, TooltipFlag flag)
	{
		tooltip.add(Component.translatable("tooltip.bloodmagic.arcaneAshes").withStyle(ChatFormatting.GRAY));
	}

	@Override
	public InteractionResult useOn(UseOnContext context)
	{
		BlockPos pos = context.getClickedPos().relative(context.getClickedFace());
		Level world = context.getLevel();
		Player player = context.getPlayer();
		if (player == null || !world.isEmptyBlock(pos))
			return InteractionResult.FAIL;
		if (world.isClientSide)
			return InteractionResult.SUCCESS;
		if (!BlockProtectionHelper.tryPlaceBlock(world, pos, BloodMagicBlocks.ALCHEMY_ARRAY.get().defaultBlockState(), player))
			return InteractionResult.FAIL;

		if (world.getBlockEntity(pos) instanceof TileAlchemyArray array)
		{
			array.setRotation(Direction.fromYRot(player.getYHeadRot()));
			array.setOwner(player.getUUID());
		}
		context.getItemInHand().hurtAndBreak(1, player, LivingEntity.getSlotForHand(context.getHand()));
		return InteractionResult.SUCCESS;
	}
}
