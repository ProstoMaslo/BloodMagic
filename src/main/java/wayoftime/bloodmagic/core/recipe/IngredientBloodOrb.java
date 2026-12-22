package wayoftime.bloodmagic.core.recipe;

import com.mojang.serialization.Codec;
import com.mojang.serialization.MapCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.neoforged.neoforge.common.crafting.ICustomIngredient;
import net.neoforged.neoforge.common.crafting.IngredientType;
import wayoftime.bloodmagic.common.item.BloodOrb;
import wayoftime.bloodmagic.common.item.IBloodOrb;
import wayoftime.bloodmagic.common.registries.BloodMagicIngredientTypes;
import wayoftime.bloodmagic.core.registry.OrbRegistry;

import java.util.stream.Stream;

/**
 * Any blood orb of at least the given tier.
 */
public record IngredientBloodOrb(int orbTier) implements ICustomIngredient
{
	public static final MapCodec<IngredientBloodOrb> CODEC = Codec.INT.fieldOf("orb_tier").xmap(IngredientBloodOrb::new, IngredientBloodOrb::orbTier);

	public static final StreamCodec<RegistryFriendlyByteBuf, IngredientBloodOrb> STREAM_CODEC = StreamCodec.composite(ByteBufCodecs.VAR_INT, IngredientBloodOrb::orbTier, IngredientBloodOrb::new);

	public static Ingredient fromTier(int orbTier)
	{
		return new IngredientBloodOrb(orbTier).toVanilla();
	}

	@Override
	public boolean test(ItemStack stack)
	{
		if (!(stack.getItem() instanceof IBloodOrb item))
			return false;

		BloodOrb orb = item.getOrb(stack);
		return orb != null && orb.getTier() >= orbTier;
	}

	@Override
	public Stream<ItemStack> getItems()
	{
		return OrbRegistry.getOrbsDownToTier(orbTier).stream();
	}

	@Override
	public boolean isSimple()
	{
		return true;
	}

	@Override
	public IngredientType<?> getType()
	{
		return BloodMagicIngredientTypes.BLOOD_ORB.get();
	}
}
