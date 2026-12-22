package wayoftime.bloodmagic.common.tile;

import wayoftime.bloodmagic.util.helper.BlockProtectionHelper;
import net.minecraft.world.phys.Vec3;
import net.minecraft.world.level.storage.loot.parameters.LootContextParams;
import net.minecraft.world.level.storage.loot.LootParams;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.Block;
import net.minecraft.sounds.SoundSource;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.core.particles.ParticleTypes;
import net.minecraft.core.HolderLookup;
import com.mojang.datafixers.util.Pair;

import it.unimi.dsi.fastutil.objects.ObjectArrayList;
import net.minecraft.core.BlockPos;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.world.Containers;
import net.minecraft.world.entity.item.ItemEntity;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.level.block.entity.BlockEntityType;
import net.minecraft.world.level.block.state.BlockState;
import wayoftime.bloodmagic.anointment.AnointmentHolder;
import wayoftime.bloodmagic.common.tile.base.TileTicking;
import javax.annotation.Nullable;
import java.util.UUID;

public class TileExplosiveCharge extends TileTicking
{
	public AnointmentHolder anointmentHolder = new AnointmentHolder();
	@Nullable
	protected UUID ownerUUID = null;

	public TileExplosiveCharge(BlockEntityType<?> type, BlockPos pos, BlockState state)
	{
		super(type, pos, state);
	}

	protected static void handleExplosionDrops(ObjectArrayList<Pair<ItemStack, BlockPos>> dropPositionArray, ItemStack stack, BlockPos pos)
	{
		int i = dropPositionArray.size();

		for (int j = 0; j < i; ++j)
		{
			Pair<ItemStack, BlockPos> pair = dropPositionArray.get(j);
			ItemStack itemstack = pair.getFirst();
			if (ItemEntity.areMergable(itemstack, stack))
			{
				ItemStack itemstack1 = ItemEntity.merge(itemstack, stack, 16);
				dropPositionArray.set(j, Pair.of(itemstack1, pair.getSecond()));
				if (stack.isEmpty())
				{
					return;
				}
			}
		}

		dropPositionArray.add(Pair.of(stack, pos));
	}

	public ItemStack getHarvestingTool()
	{
		ItemStack stack = new ItemStack(Items.DIAMOND_PICKAXE);
		if (anointmentHolder != null)
			anointmentHolder.toItemStack(stack);
		return stack;
	}

	@Override
	public void deserialize(CompoundTag tag, HolderLookup.Provider registries)
	{
		if (tag.contains("holder"))
		{
			anointmentHolder = AnointmentHolder.fromNBT(tag.getCompound("holder"));
		}
		if (tag.hasUUID("ownerUUID"))
		{
			ownerUUID = tag.getUUID("ownerUUID");
		}

	}

	@Override
	public CompoundTag serialize(CompoundTag tag, HolderLookup.Provider registries)
	{
		if (anointmentHolder != null)
		{
			tag.put("holder", anointmentHolder.serialize());
		}
		if (ownerUUID != null)
		{
			tag.putUUID("ownerUUID", ownerUUID);
		}

		return tag;
	}

	public void setAnointmentHolder(AnointmentHolder holder)
	{
		this.anointmentHolder = holder;
	}

	@Nullable
	public UUID getOwnerUUID()
	{
		return ownerUUID;
	}

	public void setOwnerUUID(@Nullable UUID ownerUUID)
	{
		this.ownerUUID = ownerUUID;
	}

	public void dropSelf()
	{
		ItemStack stack = new ItemStack(getBlockState().getBlock());
		if (anointmentHolder != null && !anointmentHolder.isEmpty())
		{
			anointmentHolder.toItemStack(stack);
		}

		Containers.dropItemStack(level, worldPosition.getX(), worldPosition.getY(), worldPosition.getZ(), stack);
	}

	@Override
	public void onUpdate()
	{

	}

	/** Breaks the blocks as the owner, leaving those the owner may not break, and drops what they give in one go. */
	protected void blast(ServerLevel level, Iterable<BlockPos> positions)
	{
		ItemStack tool = getHarvestingTool();
		ObjectArrayList<Pair<ItemStack, BlockPos>> drops = new ObjectArrayList<>();
		for (BlockPos pos : positions)
		{
			BlockState state = level.isLoaded(pos) ? level.getBlockState(pos) : null;
			if (state == null || state.isAir() || pos.equals(worldPosition) || !BlockProtectionHelper.canBreakBlock(level, pos, ownerUUID))
				continue;

			LootParams.Builder loot = new LootParams.Builder(level).withParameter(LootContextParams.ORIGIN, Vec3.atCenterOf(pos)).withParameter(LootContextParams.TOOL, tool).withOptionalParameter(LootContextParams.BLOCK_ENTITY, level.getBlockEntity(pos));
			for (ItemStack stack : state.getDrops(loot))
				handleExplosionDrops(drops, stack, pos.immutable());
			level.setBlock(pos, Blocks.AIR.defaultBlockState(), Block.UPDATE_ALL);
		}

		for (Pair<ItemStack, BlockPos> drop : drops)
			Block.popResource(level, drop.getSecond(), drop.getFirst());
		level.setBlockAndUpdate(worldPosition, Blocks.AIR.defaultBlockState());
	}

	/** The fuse: a click, a hiss, then smoke until the charge goes off after 100 ticks. True on the tick it does. */
	protected boolean burnFuse(ServerLevel level, double counter)
	{
		double x = worldPosition.getX() + 0.5, y = worldPosition.getY() + 0.5, z = worldPosition.getZ() + 0.5;
		if (counter == 20)
		{
			level.playSound(null, x, y, z, SoundEvents.FLINTANDSTEEL_USE, SoundSource.BLOCKS, 1.0F, level.random.nextFloat() * 0.4F + 0.8F);
			level.sendParticles(ParticleTypes.FLAME, x, y, z, 5, 0.02, 0.03, 0.02, 0);
		}
		if (counter == 30)
			level.playSound(null, x, y, z, SoundEvents.TNT_PRIMED, SoundSource.BLOCKS, 1.0F, 1.0F);
		if (counter >= 30 && level.random.nextDouble() < 0.3)
			level.sendParticles(ParticleTypes.SMOKE, x, y, z, 1, 0.0D, 0.0D, 0.0D, 0);
		if (counter != 100)
			return false;
		level.playSound(null, x, y, z, SoundEvents.GENERIC_EXPLODE.value(), SoundSource.BLOCKS, 4.0F, (1.0F + (level.random.nextFloat() - level.random.nextFloat()) * 0.2F) * 0.7F);
		return true;
	}
}
