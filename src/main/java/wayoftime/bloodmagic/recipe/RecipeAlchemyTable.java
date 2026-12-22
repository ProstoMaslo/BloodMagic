package wayoftime.bloodmagic.recipe;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import java.util.List;
import javax.annotation.Nonnegative;
import javax.annotation.Nonnull;
import com.google.common.base.Preconditions;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import wayoftime.bloodmagic.common.recipe.BloodMagicRecipeType;
import wayoftime.bloodmagic.common.registries.BloodMagicRecipeSerializers;

public class RecipeAlchemyTable extends BloodMagicRecipe
{
	public static final int MAX_INPUTS = 6;
	public static final MapCodec<RecipeAlchemyTable> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
			RecipeCodecs.inputs(MAX_INPUTS).forGetter(r -> r.input),
			RecipeCodecs.OUTPUT.forGetter(r -> r.output),
			RecipeCodecs.SYPHON.forGetter(RecipeAlchemyTable::getSyphon),
			RecipeCodecs.TICKS.forGetter(RecipeAlchemyTable::getTicks),
			RecipeCodecs.TIER.forGetter(RecipeAlchemyTable::getMinimumTier)).apply(i, RecipeAlchemyTable::new));

	@Nonnull
	protected final List<Ingredient> input;
	@Nonnull
	private final ItemStack output;
	@Nonnegative
	private final int syphon;
	@Nonnegative
	private final int ticks;
	@Nonnegative
	private final int minimumTier;


	public RecipeAlchemyTable(List<Ingredient> input, @Nonnull ItemStack output, int syphon, int ticks, int minimumTier)
	{
		Preconditions.checkNotNull(input, "input cannot be null.");
		Preconditions.checkNotNull(output, "output cannot be null.");
		Preconditions.checkArgument(syphon >= 0, "syphon cannot be negative.");
		Preconditions.checkArgument(ticks >= 0, "ticks cannot be negative.");
		Preconditions.checkArgument(minimumTier >= 0, "minimumTier cannot be negative.");

		this.input = input;
		this.output = output;
		this.syphon = syphon;
		this.ticks = ticks;
		this.minimumTier = minimumTier;
	}

	@Nonnull
	public List<Ingredient> getInput()
	{
		return input;
	}

	@Nonnull
	public ItemStack getOutput(List<ItemStack> inputs)
	{
		return output;
	}

	@Nonnull
	public final ItemStack getOutput()
	{
		return output;
	}

	public final int getSyphon()
	{
		return syphon;
	}

	public final int getTicks()
	{
		return ticks;
	}

	public final int getMinimumTier()
	{
		return minimumTier;
	}

	@Override
	public RecipeSerializer<? extends RecipeAlchemyTable> getSerializer()
	{
		return BloodMagicRecipeSerializers.ALCHEMYTABLE.getRecipeSerializer();
	}

	@Override
	public RecipeType<RecipeAlchemyTable> getType()
	{
		return BloodMagicRecipeType.ALCHEMYTABLE.get();
	}
}
