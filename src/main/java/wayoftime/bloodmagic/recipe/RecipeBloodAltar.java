package wayoftime.bloodmagic.recipe;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import wayoftime.bloodmagic.util.Constants;
import net.minecraft.util.ExtraCodecs;
import javax.annotation.Nonnegative;
import javax.annotation.Nonnull;
import com.google.common.base.Preconditions;
import net.minecraft.core.NonNullList;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import wayoftime.bloodmagic.common.recipe.BloodMagicRecipeType;
import wayoftime.bloodmagic.common.registries.BloodMagicRecipeSerializers;

public class RecipeBloodAltar extends BloodMagicRecipe
{
	public static final MapCodec<RecipeBloodAltar> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
			RecipeCodecs.INPUT.forGetter(RecipeBloodAltar::getInput),
			RecipeCodecs.OUTPUT.forGetter(RecipeBloodAltar::getOutput),
			RecipeCodecs.TIER.forGetter(RecipeBloodAltar::getMinimumTier),
			ExtraCodecs.NON_NEGATIVE_INT.fieldOf(Constants.JSON.ALTAR_SYPHON).forGetter(RecipeBloodAltar::getSyphon),
			ExtraCodecs.NON_NEGATIVE_INT.fieldOf(Constants.JSON.ALTAR_CONSUMPTION_RATE).forGetter(RecipeBloodAltar::getConsumeRate),
			ExtraCodecs.NON_NEGATIVE_INT.fieldOf(Constants.JSON.ALTAR_DRAIN_RATE).forGetter(RecipeBloodAltar::getDrainRate)).apply(i, RecipeBloodAltar::new));

	@Nonnull
	private final Ingredient input;
	@Nonnull
	private final ItemStack output;
	@Nonnull
	private final int minimumTier;
	@Nonnegative
	private final int syphon;
	@Nonnegative
	private final int consumeRate;
	@Nonnegative
	private final int drainRate;

	public RecipeBloodAltar(@Nonnull Ingredient input, @Nonnull ItemStack output, @Nonnegative int minimumTier, @Nonnegative int syphon, @Nonnegative int consumeRate, @Nonnegative int drainRate)
	{
		Preconditions.checkNotNull(input, "input cannot be null.");
		Preconditions.checkNotNull(output, "output cannot be null.");
		Preconditions.checkArgument(minimumTier >= 0, "minimumTier cannot be negative.");
		Preconditions.checkArgument(minimumTier <= 6, "minimumTier cannot be higher than max tier");
		Preconditions.checkArgument(syphon >= 0, "syphon cannot be negative.");
		Preconditions.checkArgument(consumeRate >= 0, "consumeRate cannot be negative.");
		Preconditions.checkArgument(drainRate >= 0, "drain cannot be negative.");

		this.input = input;
		this.output = output;
		this.minimumTier = minimumTier;
		this.syphon = syphon;
		this.consumeRate = consumeRate;
		this.drainRate = drainRate;
	}

	@Nonnull
	public final Ingredient getInput()
	{
		return input;
	}

	@Override
	public final NonNullList<Ingredient> getIngredients()
	{
		NonNullList<Ingredient> list = NonNullList.create();
		list.add(getInput());
		return list;
	}

	@Nonnull
	public final ItemStack getOutput()
	{
		return output;
	}

	public int getMinimumTier()
	{
		return minimumTier;
	}

	@Nonnegative
	public final int getSyphon()
	{
		return syphon;
	}

	@Nonnegative
	public final int getConsumeRate()
	{
		return consumeRate;
	}

	@Nonnegative
	public final int getDrainRate()
	{
		return drainRate;
	}

	@Override
	public RecipeSerializer<RecipeBloodAltar> getSerializer()
	{
		return BloodMagicRecipeSerializers.ALTAR.getRecipeSerializer();
	}

	@Override
	public RecipeType<RecipeBloodAltar> getType()
	{
		return BloodMagicRecipeType.ALTAR.get();
	}
}