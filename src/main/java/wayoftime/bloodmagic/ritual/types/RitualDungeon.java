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

		BlockPos pillarPos = masterRitualStone.getMasterBlockPos().above(pillarHeight);
		for (int y = -1; y <= 1; y++)
		{
			if (!BlockProtectionHelper.canReplaceBlock(masterRitualStone.getWorldObj(), pillarPos.above(y), BloodMagicBlocks.INVERSION_PILLAR.get().defaultBlockState(), owner))
				return false;
		}

		CompoundTag exit = new CompoundTag();
		exit.putInt("xCoord", player.getBlockX());
		exit.putInt("yCoord", player.getBlockY());
		exit.putInt("zCoord", player.getBlockZ());
		exit.putString("dimension_key", player.level().dimension().location().toString());
		player.getPersistentData().put(Constants.NBT.DUNGEON_EXIT, exit);
		return true;
	}

	@Override
	public void performRitual(IMasterRitualStone masterRitualStone)
	{
		Level world = masterRitualStone.getWorldObj();
		BlockPos masterPos = masterRitualStone.getMasterBlockPos();

		if (!world.isClientSide && world instanceof ServerLevel)
		{
//			DungeonDimensionHelper.test(world);
			ServerLevel dungeonWorld = DungeonDimensionHelper.getDungeonWorld(world);
			if (dungeonWorld != null)
			{

				for (RitualComponent component : getComponents())
				{
					BlockPos newPos = masterPos.offset(component.getOffset(masterRitualStone.getDirection()));
					BlockProtectionHelper.tryReplaceBlock(world, newPos, Blocks.SMOOTH_STONE.defaultBlockState(), masterRitualStone.getOwner());
				}

				BlockPos dungeonSpawnLocation = NetworkHelper.getSpawnPositionOfDungeon();
				DungeonSynthesizer dungeon = new DungeonSynthesizer();
////				BlockPos[] positions = dungeon.generateInitialRoom(entrances, world.random, dungeonWorld, dungeonSpawnLocation);

				BlockPos pillarPos = masterPos.above(pillarHeight);
				BlockPos safePlayerPosition = positions[0];

				BlockPos dungeonPortalPos = positions[1];
				BlockPos overworldPlayerPos = masterPos.relative(Direction.UP).relative(masterRitualStone.getDirection(), 2);

				spawnPortalPillar(world, dungeonWorld, pillarPos, safePlayerPosition);
				spawnPortalPillar(dungeonWorld, world, dungeonPortalPos, overworldPlayerPos);

				LightningBolt lightningboltentity = EntityType.LIGHTNING_BOLT.create(world);
//				LightningBoltEntity lightning = new LightningBoltEntity(world, pos.getX() + dispX, pos.getY(), pos.getZ() + dispZ);
				lightningboltentity.setPos(masterPos.getX(), masterPos.getY() + 1, masterPos.getZ());
				lightningboltentity.setVisualOnly(true);
				world.addFreshEntity(lightningboltentity);

				NetworkHelper.incrementDungeonCounter();

//				world.setBlockState(pillarPos, BloodMagicBlocks.INVERSION_PILLAR.get().getDefaultState());
//				TileEntity tile = world.getTileEntity(pillarPos);
//				if (tile instanceof TileInversionPillar)
//				{
//					TileInversionPillar tileInversion = (TileInversionPillar) tile;
//					tileInversion.setDestination(dungeonWorld, safePlayerPosition);
//				}
//
//				dungeonWorld.setBlockState(dungeonPortalPos, BloodMagicBlocks.INVERSION_PILLAR.get().getDefaultState());
//				tile = dungeonWorld.getTileEntity(dungeonPortalPos);
//				if (tile instanceof TileInversionPillar)
//				{
//					TileInversionPillar tileInversion = (TileInversionPillar) tile;
//					tileInversion.setDestination(world, overworldPlayerPos);
//				}
			}
			world.setBlockAndUpdate(masterPos, Blocks.AIR.defaultBlockState());
////			System.out.println("Test");
////			DungeonTester.testDungeonElementWithOutput((ServerWorld) world, player.getPosition());
//			DungeonSynthesizer dungeon = new DungeonSynthesizer();
////////			BlockPos safePlayerPosition = dungeon.generateInitialRoom(entrances, world.rand, (ServerWorld) world, masterPos);
//
//			AxisAlignedBB bb = new AxisAlignedBB(masterPos).expand(5, 5, 5);
//
//			List<PlayerEntity> players = world.getEntitiesWithinAABB(PlayerEntity.class, bb);
//
//			for (PlayerEntity player : players)
//			{
//				player.setPositionAndUpdate(safePlayerPosition.getX(), safePlayerPosition.getY(), safePlayerPosition.getZ());
//			}
		}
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
