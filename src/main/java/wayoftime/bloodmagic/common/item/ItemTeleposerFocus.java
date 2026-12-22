package wayoftime.bloodmagic.common.item;

import wayoftime.bloodmagic.util.helper.NBTHelper;

import net.minecraft.world.item.Item;

import net.minecraft.ChatFormatting;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.Registries;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.TooltipFlag;
import net.minecraft.world.item.context.UseOnContext;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.AABB;
import net.neoforged.api.distmarker.Dist;
import net.neoforged.api.distmarker.OnlyIn;
import net.neoforged.neoforge.common.NeoForge;
import wayoftime.bloodmagic.common.tile.TileInversionPillar;
import wayoftime.bloodmagic.common.tile.TileTeleposer;
import wayoftime.bloodmagic.core.data.Binding;
import wayoftime.bloodmagic.event.ItemBindEvent;
import wayoftime.bloodmagic.util.BMLog;
import wayoftime.bloodmagic.util.Constants;
import wayoftime.bloodmagic.util.helper.BindableHelper;
import wayoftime.bloodmagic.util.helper.TextHelper;

import java.util.ArrayList;
import java.util.List;

public class ItemTeleposerFocus extends ItemBindableBase implements ITeleposerFocus
{
	public final int range;

	public ItemTeleposerFocus(int range)
	{
		super();
		this.range = range;
	}

	@Override
	public InteractionResult useOn(UseOnContext context)
	{
		ItemStack stack = context.getItemInHand();
		BlockPos pos = context.getClickedPos();
		Level world = context.getLevel();
		Player player = context.getPlayer();

		if (world.getBlockEntity(pos) instanceof TileTeleposer)
		{
			setStoredPos(stack, pos);
			setWorld(stack, world);

			Binding binding = getBinding(stack);
			if (binding == null)
			{ // If the binding is null, let's create one
				if (onBind(player, stack))
				{
					ItemBindEvent toPost = new ItemBindEvent(player, stack);
					if (!NeoForge.EVENT_BUS.post(toPost).isCanceled())
						BindableHelper.applyBinding(stack, player);
				}
			}
		}

		return InteractionResult.SUCCESS;
	}

	public void setStoredPos(ItemStack stack, BlockPos pos)
	{
		if (!NBTHelper.hasTag(stack))
		{
			NBTHelper.setTag(stack, new CompoundTag());
		}

		CompoundTag tag = NBTHelper.read(stack);

		NBTHelper.putInt(stack, Constants.NBT.X_COORD, pos.getX());
		NBTHelper.putInt(stack, Constants.NBT.Y_COORD, pos.getY());
		NBTHelper.putInt(stack, Constants.NBT.Z_COORD, pos.getZ());
	}

	public BlockPos getStoredPos(ItemStack stack)
	{
		if (!NBTHelper.hasTag(stack))
		{
			NBTHelper.setTag(stack, new CompoundTag());
		}

		CompoundTag tag = NBTHelper.read(stack);

		return new BlockPos(tag.getInt(Constants.NBT.X_COORD), tag.getInt(Constants.NBT.Y_COORD), tag.getInt(Constants.NBT.Z_COORD));
	}

	public void setWorld(ItemStack stack, Level world)
	{
		String worldKey = world.dimension().location().toString();
		if (!NBTHelper.hasTag(stack))
		{
			NBTHelper.setTag(stack, new CompoundTag());
		}

		NBTHelper.putString(stack, Constants.NBT.WORLD, worldKey);
	}

	public ResourceKey<Level> getStoredKey(ItemStack stack, Level world)
	{
		if (!NBTHelper.hasTag(stack))
		{
			return null;
		}

		String worldKey = NBTHelper.read(stack).getString(Constants.NBT.WORLD);
		ResourceKey<Level> registryKey = ResourceKey.create(Registries.DIMENSION, ResourceLocation.parse(worldKey));
		return registryKey;
	}

	public Level getStoredWorld(ItemStack stack, Level world)
	{
		ResourceKey<Level> registryKey = getStoredKey(stack, world);
		if (registryKey == null || world.getServer() == null)
		{
			return null;
		}

		return world.getServer().getLevel(registryKey);
	}

	@Override
	@OnlyIn(Dist.CLIENT)
	public void appendHoverText(ItemStack stack, Item.TooltipContext world, List<Component> tooltip, TooltipFlag flag)
	{
		super.appendHoverText(stack, world, tooltip, flag);
		ResourceKey<Level> storedKey = getStoredKey(stack, world);
//		World storedWorld = getStoredWorld(stack, world);
		if (storedKey != null)
		{
			BlockPos storedPos = getStoredPos(stack);
			tooltip.add(Component.translatable(TextHelper.localizeEffect("tooltip.bloodmagic.telepositionfocus.coords", storedPos.getX(), storedPos.getY(), storedPos.getZ())).withStyle(ChatFormatting.GRAY));
			tooltip.add(Component.translatable("tooltip.bloodmagic.telepositionfocus.world", Component.translatable(storedKey.location().toString())).withStyle(ChatFormatting.GRAY));
		}
	}

	@Override
	public AABB getEntityRangeOffset(Level world, BlockPos teleposerPos)
	{
		return new AABB(-range, 1, -range, range + 1, 2 * range + 2, range + 1);
	}

	@Override
	public List<BlockPos> getBlockListOffset(Level world)
	{
		List<BlockPos> posList = new ArrayList<>();

		for (int i = -range; i <= range; i++)
		{
			for (int j = 1; j <= 2 * range + 1; j++)
			{
				for (int k = -range; k <= range; k++)
				{
					posList.add(new BlockPos(i, j, k));
				}
			}
		}

		return posList;
	}
}
