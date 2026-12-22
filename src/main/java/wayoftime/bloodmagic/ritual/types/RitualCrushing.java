package wayoftime.bloodmagic.ritual.types;

import java.util.UUID;
import wayoftime.bloodmagic.util.helper.EnchantHelper;

import wayoftime.bloodmagic.util.helper.Actors;
import com.mojang.authlib.GameProfile;
import net.minecraft.core.BlockPos;
import net.minecraft.core.Direction;
import net.minecraft.network.chat.Component;
import net.minecraft.server.level.ServerLevel;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.Items;
import net.minecraft.world.item.enchantment.Enchantments;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.world.level.block.entity.BlockEntity;
import net.minecraft.world.level.block.state.BlockState;
import net.minecraft.world.level.storage.loot.LootContext;
import net.neoforged.neoforge.common.util.FakePlayerFactory;
import wayoftime.bloodmagic.BloodMagic;
import wayoftime.bloodmagic.api.compat.EnumDemonWillType;
import wayoftime.bloodmagic.common.block.BlockMasterRitualStone;
import wayoftime.bloodmagic.demonaura.WorldDemonWillHandler;
import wayoftime.bloodmagic.ritual.*;
import wayoftime.bloodmagic.util.Utils;
import wayoftime.bloodmagic.util.helper.BlockProtectionHelper;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.function.Consumer;

@RitualRegister("crushing")
public class RitualCrushing extends Ritual
{
	public static final String CRUSHING_RANGE = "crushingRange";
	public static final String CHEST_RANGE = "chest";

	public static double rawWillDrain = 0.05;
	public static double steadfastWillDrain = 0.2;
	public static double destructiveWillDrain = 0.2;
	public static double vengefulWillDrain = 0.2;

	public static Map<ItemStack, Integer> cuttingFluidLPMap = new HashMap<>();
	public static Map<ItemStack, Double> cuttingFluidWillMap = new HashMap<>();
	public static int defaultRefreshTime = 40;
	public int refreshTime = 40;

	public RitualCrushing()
	{
		super("ritualCrushing", 0, 5000, "ritual." + BloodMagic.MODID + ".crushingRitual");
		addBlockRange(CRUSHING_RANGE, new AreaDescriptor.Rectangle(new BlockPos(-1, -3, -1), 3));
		addBlockRange(CHEST_RANGE, new AreaDescriptor.Rectangle(new BlockPos(0, 1, 0), 1));

		setMaximumVolumeAndDistanceOfRange(CRUSHING_RANGE, 50, 10, 10);
		setMaximumVolumeAndDistanceOfRange(CHEST_RANGE, 1, 3, 3);
	}

	@Override
	public void performRitual(IMasterRitualStone masterRitualStone)
	{
		Level world = masterRitualStone.getWorldObj();
		if (world.isClientSide)
		{
			return;
		}
		int currentEssence = masterRitualStone.getOwnerNetwork().getCurrentEssence();

		if (currentEssence < getRefreshCost())
		{
			masterRitualStone.getOwnerNetwork().causeNausea();
			return;
		}

		BlockPos pos = masterRitualStone.getMasterBlockPos();
		AreaDescriptor chestRange = masterRitualStone.getBlockRange(CHEST_RANGE);
		List<BlockPos> chestList = chestRange.getContainedPositions(pos);
		if (chestList.size() <= 0)
		{
			// TODO: Need to figure out why, in the first place, we have a list with a size
			// of 0.
			return;
		}

		BlockEntity tile = world.getBlockEntity(chestList.get(0));

		if (tile != null && Utils.getNumberOfFreeSlots(tile, Direction.DOWN) < 1)
		{
			return;
		}

		List<EnumDemonWillType> willConfig = masterRitualStone.getActiveWillConfig();

		double rawWill = this.getWillRespectingConfig(world, pos, EnumDemonWillType.DEFAULT, willConfig);
		double steadfastWill = this.getWillRespectingConfig(world, pos, EnumDemonWillType.STEADFAST, willConfig);
		double corrosiveWill = this.getWillRespectingConfig(world, pos, EnumDemonWillType.CORROSIVE, willConfig);
		double destructiveWill = this.getWillRespectingConfig(world, pos, EnumDemonWillType.DESTRUCTIVE, willConfig);
		double vengefulWill = this.getWillRespectingConfig(world, pos, EnumDemonWillType.VENGEFUL, willConfig);

		refreshTime = getRefreshTimeForRawWill(rawWill);

		boolean consumeRawWill = rawWill >= rawWillDrain && refreshTime != defaultRefreshTime;

		boolean isSilkTouch = steadfastWill >= steadfastWillDrain;


		AreaDescriptor crushingRange = masterRitualStone.getBlockRange(CRUSHING_RANGE);

		double rawDrain = 0;

		for (BlockPos newPos : crushingRange.getContainedPositions(pos))
		{
			if (!world.isLoaded(newPos) || world.isEmptyBlock(newPos))
			{
				continue;
			}

			BlockState state = world.getBlockState(newPos);
			Block block = state.getBlock();

			if (block instanceof BlockMasterRitualStone || block instanceof IRitualStone || state.getDestroySpeed(world, newPos) == -1.0F || Utils.isBlockLiquid(state))
			{
				continue;
			}

			ItemStack tool = new ItemStack(Items.DIAMOND_PICKAXE);
			boolean isFortune = !isSilkTouch && destructiveWill >= destructiveWillDrain;
			if (isSilkTouch)
				tool.enchant(EnchantHelper.holder(Enchantments.SILK_TOUCH), 1);
			else if (isFortune)
				tool.enchant(EnchantHelper.holder(Enchantments.FORTUNE), 3);

			// Work out the drops first, but hand them over only once the block is really gone.
			UUID owner = masterRitualStone.getOwner();
			List<ItemStack> drops = Block.getDrops(state, (ServerLevel) world, newPos, world.getBlockEntity(newPos), Actors.resolve((ServerLevel) world, owner), tool);
			if (!BlockProtectionHelper.tryBreakBlockNoDrops(world, newPos, owner))
				continue;

			for (ItemStack drop : drops)
			{
				ItemStack rest = tile != null ? Utils.insertStackIntoTile(drop, tile, Direction.DOWN) : drop;
				if (!rest.isEmpty())
					Utils.spawnStackAtBlock(world, pos, Direction.UP, rest);
			}

			masterRitualStone.getOwnerNetwork().syphon(masterRitualStone.ticket(getRefreshCost()));
			if (isSilkTouch)
				WorldDemonWillHandler.drainWill(world, pos, EnumDemonWillType.STEADFAST, steadfastWillDrain, true);
			else if (isFortune)
				WorldDemonWillHandler.drainWill(world, pos, EnumDemonWillType.DESTRUCTIVE, destructiveWillDrain, true);
			if (consumeRawWill)
				rawDrain += rawWillDrain;
			break;
		}

		if (rawDrain > 0)
		{
			WorldDemonWillHandler.drainWill(world, pos, EnumDemonWillType.DEFAULT, rawDrain, true);
		}
	}

	public int getRefreshTimeForRawWill(double rawWill)
	{
		if (rawWill >= rawWillDrain)
		{
			return Math.max(1, (int) (40 - rawWill / 5));
		}

		return defaultRefreshTime;
	}

	@Override
	public int getRefreshTime()
	{
		return refreshTime;
	}

	@Override
	public int getRefreshCost()
	{
		return 7;
	}

	@Override
	public void gatherComponents(Consumer<RitualComponent> components)
	{
		addParallelRunes(components, 1, 0, EnumRuneType.EARTH);
		addParallelRunes(components, 2, 0, EnumRuneType.FIRE);
		addCornerRunes(components, 2, 0, EnumRuneType.DUSK);
		addParallelRunes(components, 2, 1, EnumRuneType.AIR);
	}

	@Override
	public Component[] provideInformationOfRitualToPlayer(Player player)
	{
		return new Component[] { Component.translatable(this.getTranslationKey() + ".info"),
				Component.translatable(this.getTranslationKey() + ".default.info"),
				Component.translatable(this.getTranslationKey() + ".corrosive.info"),
				Component.translatable(this.getTranslationKey() + ".steadfast.info"),
				Component.translatable(this.getTranslationKey() + ".destructive.info"),
				Component.translatable(this.getTranslationKey() + ".vengeful.info") };
	}

	@Override
	public Ritual getNewCopy()
	{
		return new RitualCrushing();
	}

	public static void registerCuttingFluid(ItemStack stack, int lpDrain, double willDrain)
	{
		cuttingFluidLPMap.put(stack, lpDrain);
		cuttingFluidWillMap.put(stack, willDrain);
	}

	private FakePlayer getFakePlayer(ServerLevel world)
	{
		return fakePlayer == null
				? fakePlayer = FakePlayerFactory.get(world, new GameProfile(null, BloodMagic.MODID + "_ritual_crushing"))
				: fakePlayer;
	}
}
