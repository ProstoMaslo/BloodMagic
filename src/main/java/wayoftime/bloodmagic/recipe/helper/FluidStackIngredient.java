package wayoftime.bloodmagic.recipe.helper;

import com.mojang.serialization.Codec;
import com.mojang.serialization.DataResult;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import net.minecraft.core.Holder;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.tags.TagKey;
import net.minecraft.util.ExtraCodecs;
import net.minecraft.world.level.material.Fluid;
import net.neoforged.neoforge.fluids.FluidStack;
import wayoftime.bloodmagic.util.Constants;

import java.util.ArrayList;
import java.util.List;
import java.util.Optional;
import java.util.function.Predicate;

/** A fluid cost: any one of the listed fluids or fluid tags, each with its own amount. */
public record FluidStackIngredient(List<Entry> entries) implements Predicate<FluidStack>
{
	public static final Codec<FluidStackIngredient> CODEC = ExtraCodecs.nonEmptyList(Codec.withAlternative(Entry.CODEC.listOf(), Entry.CODEC, List::of)).xmap(FluidStackIngredient::new, FluidStackIngredient::entries);

	public static FluidStackIngredient from(Fluid fluid, int amount)
	{
		return new FluidStackIngredient(List.of(new Entry(Optional.of(fluid), Optional.empty(), amount)));
	}

	public static FluidStackIngredient from(TagKey<Fluid> tag, int amount)
	{
		return new FluidStackIngredient(List.of(new Entry(Optional.empty(), Optional.of(tag), amount)));
	}

	@Override
	public boolean test(FluidStack stack)
	{
		return !getMatchingInstance(stack).isEmpty();
	}

	/** Whether the fluid fits, whatever its amount. */
	public boolean testType(FluidStack stack)
	{
		return entries.stream().anyMatch(entry -> entry.matches(stack));
	}

	/** What the recipe takes from the given stack, or empty if the stack does not cover it. */
	public FluidStack getMatchingInstance(FluidStack stack)
	{
		for (Entry entry : entries)
			if (entry.matches(stack) && stack.getAmount() >= entry.amount())
				return stack.copyWithAmount(entry.amount());
		return FluidStack.EMPTY;
	}

	public List<FluidStack> getRepresentations()
	{
		List<FluidStack> stacks = new ArrayList<>();
		for (Entry entry : entries)
		{
			entry.fluid().ifPresent(fluid -> stacks.add(new FluidStack(fluid, entry.amount())));
			entry.tag().ifPresent(tag -> {
				for (Holder<Fluid> fluid : BuiltInRegistries.FLUID.getTagOrEmpty(tag))
					stacks.add(new FluidStack(fluid, entry.amount()));
			});
		}
		return stacks;
	}

	public record Entry(Optional<Fluid> fluid, Optional<TagKey<Fluid>> tag, int amount)
	{
		public static final Codec<Entry> CODEC = RecordCodecBuilder.<Entry>create(i -> i.group(
				BuiltInRegistries.FLUID.byNameCodec().optionalFieldOf(Constants.JSON.FLUID).forGetter(Entry::fluid),
				TagKey.codec(Registries.FLUID).optionalFieldOf(Constants.JSON.TAG).forGetter(Entry::tag),
				ExtraCodecs.POSITIVE_INT.fieldOf(Constants.JSON.AMOUNT).forGetter(Entry::amount)).apply(i, Entry::new))
				.validate(entry -> entry.fluid.isPresent() == entry.tag.isPresent() ? DataResult.error(() -> "A fluid ingredient needs either a fluid or a tag") : DataResult.success(entry));

		boolean matches(FluidStack stack)
		{
			return !stack.isEmpty() && (fluid.map(stack::is).orElse(false) || tag.map(stack::is).orElse(false));
		}
	}
}
