package wayoftime.bloodmagic.common.item;

import wayoftime.bloodmagic.util.helper.BlockProtectionHelper;
import net.minecraft.world.entity.LivingEntity;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import wayoftime.bloodmagic.BloodMagic;
import wayoftime.bloodmagic.common.block.BlockRitualStone;
import wayoftime.bloodmagic.ritual.EnumRuneType;
import wayoftime.bloodmagic.util.helper.TextHelper;
import java.util.List;

public class ItemInscriptionTool extends Item
{
	private final EnumRuneType type;

	public ItemInscriptionTool(EnumRuneType type)
	{
		super(new Item.Properties().stacksTo(1).durability(40));

		this.type = type;
	}

	@Override
	public InteractionResult useOn(UseOnContext context)
	{
		BlockPos pos = context.getClickedPos();
		Level world = context.getLevel();
		Player player = context.getPlayer();
		if (player == null || !(world.getBlockState(pos).getBlock() instanceof BlockRitualStone stone) || stone.isRuneType(world, pos, type))
			return InteractionResult.FAIL;
		if (world.isClientSide)
			return InteractionResult.SUCCESS;
		if (!BlockProtectionHelper.canPlaceBlock(world, pos, player))
			return InteractionResult.FAIL;

		stone.setRuneType(world, pos, type);
		context.getItemInHand().hurtAndBreak(1, player, LivingEntity.getSlotForHand(context.getHand()));
		return InteractionResult.SUCCESS;
	}

	@Override
	@OnlyIn(Dist.CLIENT)
	public void appendHoverText(ItemStack stack, Item.TooltipContext world, List<Component> tooltip, TooltipFlag flag)
	{
		tooltip.add(Component.translatable(TextHelper.localizeEffect("tooltip.bloodmagic.inscriber.desc")).withStyle(ChatFormatting.GRAY));
	}
}
