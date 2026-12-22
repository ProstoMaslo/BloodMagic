package wayoftime.bloodmagic.ritual.types;

import wayoftime.bloodmagic.util.helper.BlockProtectionHelper;
import javax.annotation.Nullable;

import java.util.List;
import java.util.UUID;
import java.util.function.Consumer;

import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.EntityType;
import net.minecraft.world.entity.LightningBolt;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.entity.BlockEntity;
import wayoftime.bloodmagic.BloodMagic;
import wayoftime.bloodmagic.ConfigManager;
import wayoftime.bloodmagic.common.block.BlockInversionPillarEnd;
import wayoftime.bloodmagic.common.block.BloodMagicBlocks;
import wayoftime.bloodmagic.common.block.type.PillarCapType;
import wayoftime.bloodmagic.common.dimension.DungeonDimensionHelper;
import wayoftime.bloodmagic.common.item.ItemActivationCrystal;
import wayoftime.bloodmagic.common.tile.TileInversionPillar;
import wayoftime.bloodmagic.ritual.IMasterRitualStone;
import wayoftime.bloodmagic.ritual.Ritual;
import wayoftime.bloodmagic.ritual.RitualComponent;
import wayoftime.bloodmagic.structures.DungeonSynthesizer;
import wayoftime.bloodmagic.util.Constants;
import wayoftime.bloodmagic.util.helper.NetworkHelper;

/** Opens a dungeon in the dungeon dimension and a pillar to it above the master ritual stone. */
public abstract class RitualDungeon extends Ritual
{
	private final ResourceLocation entrances;
	private final int pillarHeight;

	protected RitualDungeon(String name, int activationCost, String unlocalizedName, String entrances, int pillarHeight)
	{
		super(name, 0, activationCost, unlocalizedName);
		this.entrances = BloodMagic.rl(entrances);
		this.pillarHeight = pillarHeight;
	}

	@Override
	public boolean activateRitual(IMasterRitualStone masterRitualStone, @Nullable Player player, UUID owner)
	{
		// Redstone starts a paused ritual again with nobody there, and the way back needs somebody.
		if (player == null)
			return false;

		if (ConfigManager.COMMON.makeDungeonRitualCreativeOnly.get())
		{
			ItemStack heldStack = player.getMainHandItem();
			if (!(heldStack.getItem() instanceof ItemActivationCrystal crystal) || crystal.getCrystalLevel(heldStack) != Integer.MAX_VALUE)
				return false;
		}

		if (!mayBuildPillar(masterRitualStone, owner))
			return false;

		CompoundTag exit = new CompoundTag();
		exit.putInt("xCoord", player.getBlockX());
		exit.putInt("yCoord", player.getBlockY());
		exit.putInt("zCoord", player.getBlockZ());
		exit.putString("dimension_key", player.level().dimension().location().toString());
		player.getPersistentData().put(Constants.NBT.DUNGEON_EXIT, exit);
		return true;
	}

	/** Whether the owner may clear the master ritual stone away and build the pillar above it. */
	private boolean mayBuildPillar(IMasterRitualStone masterRitualStone, UUID owner)
	{
		Level world = masterRitualStone.getWorldObj();
		if (!BlockProtectionHelper.canBreakBlock(world, masterRitualStone.getMasterBlockPos(), owner))
			return false;
		BlockPos pillarPos = masterRitualStone.getMasterBlockPos().above(pillarHeight);
		for (int y = -1; y <= 1; y++)
		{
			if (!BlockProtectionHelper.canReplaceBlock(world, pillarPos.above(y), BloodMagicBlocks.INVERSION_PILLAR.get().defaultBlockState(), owner))
				return false;
		}
		return true;
	}

	@Override
	public void performRitual(IMasterRitualStone masterRitualStone)
	{
		if (!(masterRitualStone.getWorldObj() instanceof ServerLevel world))
			return;

		ServerLevel dungeonWorld = DungeonDimensionHelper.getDungeonWorld(world);
		// Asked again: the server can have stopped between the start and this.
		if (dungeonWorld == null || !mayBuildPillar(masterRitualStone, masterRitualStone.getOwner()))
		{
			masterRitualStone.stopRitual(BreakType.DEACTIVATE);
			return;
		}

		BlockPos masterPos = masterRitualStone.getMasterBlockPos();
		for (RitualComponent component : getComponents())
			BlockProtectionHelper.tryReplaceBlock(world, masterPos.offset(component.getOffset(masterRitualStone.getDirection())), Blocks.SMOOTH_STONE.defaultBlockState(), masterRitualStone.getOwner());

		BlockPos[] positions = new DungeonSynthesizer().generateInitialRoom(entrances, world.random, dungeonWorld, NetworkHelper.getSpawnPositionOfDungeon());
		NetworkHelper.incrementDungeonCounter();

		spawnPortalPillar(world, dungeonWorld, masterPos.above(pillarHeight), positions[0]);
		spawnPortalPillar(dungeonWorld, world, positions[1], masterPos.above().relative(masterRitualStone.getDirection(), 2));

		LightningBolt lightning = EntityType.LIGHTNING_BOLT.create(world);
		if (lightning != null)
		{
			lightning.setPos(masterPos.getX(), masterPos.getY() + 1, masterPos.getZ());
			lightning.setVisualOnly(true);
			world.addFreshEntity(lightning);
		}

		world.setBlockAndUpdate(masterPos, Blocks.AIR.defaultBlockState());
	}

	public void spawnPortalPillar(Level spawnWorld, Level destinationWorld, BlockPos pillarPos, BlockPos safePlayerPos)
	{
		spawnWorld.setBlockAndUpdate(pillarPos, BloodMagicBlocks.INVERSION_PILLAR.get().defaultBlockState());
		BlockEntity tile = spawnWorld.getBlockEntity(pillarPos);
		if (tile instanceof TileInversionPillar)
		{
			TileInversionPillar tileInversion = (TileInversionPillar) tile;
			tileInversion.setDestination(destinationWorld, safePlayerPos);
			spawnWorld.setBlockAndUpdate(pillarPos.relative(Direction.DOWN), BloodMagicBlocks.INVERSION_PILLAR_CAP.get().defaultBlockState().setValue(BlockInversionPillarEnd.TYPE, PillarCapType.BOTTOM));
			spawnWorld.setBlockAndUpdate(pillarPos.relative(Direction.UP), BloodMagicBlocks.INVERSION_PILLAR_CAP.get().defaultBlockState().setValue(BlockInversionPillarEnd.TYPE, PillarCapType.TOP));
		}
	}

	@Override
	public int getRefreshTime()
	{
		return 1;
	}

	@Override
	public int getRefreshCost()
	{
		return 0;
	}
}
