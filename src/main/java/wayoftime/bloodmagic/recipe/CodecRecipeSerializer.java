package wayoftime.bloodmagic.recipe;

import com.mojang.serialization.MapCodec;
import net.minecraft.network.RegistryFriendlyByteBuf;
import net.minecraft.network.codec.ByteBufCodecs;
import net.minecraft.network.codec.StreamCodec;
import net.minecraft.world.item.crafting.Recipe;
import net.minecraft.world.item.crafting.RecipeSerializer;

/** Reads a recipe from data packs and sends it to clients with one and the same codec, so the two can't drift apart. */
public record CodecRecipeSerializer<R extends Recipe<?>>(MapCodec<R> codec, StreamCodec<RegistryFriendlyByteBuf, R> streamCodec) implements RecipeSerializer<R>
{
	public CodecRecipeSerializer(MapCodec<R> codec)
	{
		this(codec, ByteBufCodecs.fromCodecWithRegistriesTrusted(codec.codec()));
	}
}
