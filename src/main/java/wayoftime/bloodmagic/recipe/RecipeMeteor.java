package wayoftime.bloodmagic.recipe;

import wayoftime.bloodmagic.util.helper.Actors;
import net.minecraft.server.level.ServerLevel;

import java.util.UUID;
import javax.annotation.Nullable;

import com.mojang.serialization.MapCodec;
import com.mojang.serialization.codecs.RecordCodecBuilder;
import wayoftime.bloodmagic.util.Constants;
import com.mojang.serialization.Codec;
import java.util.ArrayList;
import java.util.Collections;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import javax.annotation.Nonnegative;
import javax.annotation.Nonnull;
import com.google.common.base.Preconditions;
import net.minecraft.core.BlockPos;
import net.minecraft.network.FriendlyByteBuf;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.world.item.crafting.Ingredient;
import net.minecraft.world.item.crafting.RecipeSerializer;
import net.minecraft.world.item.crafting.RecipeType;
import net.minecraft.world.level.Explosion.BlockInteraction;
import net.minecraft.world.level.Level;
import net.minecraft.world.phys.Vec3;
import wayoftime.bloodmagic.common.meteor.MeteorLayer;
import wayoftime.bloodmagic.common.recipe.BloodMagicRecipeType;
import wayoftime.bloodmagic.common.registries.BloodMagicRecipeSerializers;

public class RecipeMeteor extends BloodMagicRecipe
{
	public static final MapCodec<RecipeMeteor> CODEC = RecordCodecBuilder.mapCodec(i -> i.group(
			RecipeCodecs.INPUT.forGetter(RecipeMeteor::getInput),
			RecipeCodecs.SYPHON.forGetter(RecipeMeteor::getSyphon),
			Codec.floatRange(0, 64).fieldOf(Constants.JSON.EXPLOSION).forGetter(r -> r.explosionRadius),
			MeteorLayer.CODEC.listOf().optionalFieldOf(Constants.JSON.LAYER, List.of()).forGetter(r -> r.layerList)).apply(i, RecipeMeteor::new));

	@Nonnull
	protected final Ingredient input;

	@Nonnegative
	private final int syphon;

	private final float explosionRadius;

	private final List<MeteorLayer> layerList;

	public RecipeMeteor(Ingredient input, int syphon, float explosionRadius, List<MeteorLayer> layerList)
	{
		Preconditions.checkNotNull(input, "input cannot be null.");
		Preconditions.checkArgument(syphon >= 0, "syphon cannot be negative.");
		Preconditions.checkArgument(explosionRadius >= 0, "explosionRadius cannot be negative.");

		this.input = input;
		this.syphon = syphon;
		this.explosionRadius = explosionRadius;
		this.layerList = layerList;
	}

	public void spawnMeteorInWorld(Level world, BlockPos centerPos, @Nullable UUID owner)
	{
		if (explosionRadius > 0)
			world.explode(Actors.resolve((ServerLevel) world, owner), null, null, centerPos.getX(), centerPos.getY(), centerPos.getZ(), explosionRadius, true, Level.ExplosionInteraction.TNT);

		Map<Integer, MeteorLayer> layerMap = new HashMap<>();
		for (MeteorLayer layer : layerList)
		{
			layerMap.put(layer.layerRadius, layer);
		}

		List<Integer> keyList = new ArrayList<>(layerMap.keySet());
		Collections.sort(keyList);

		int prevRadius = -1;
		for (int i = 0; i < keyList.size(); i++)
		{
			MeteorLayer layer = layerMap.get(keyList.get(i));
			layer.buildLayer(world, centerPos, prevRadius, owner);
			prevRadius = layer.layerRadius;
		}
	}

	@Nonnull
	public Ingredient getInput()
	{
		return input;
	}

	public final int getSyphon()
	{
		return syphon;
	}

	@Override
	public RecipeSerializer<? extends RecipeMeteor> getSerializer()
	{
		return BloodMagicRecipeSerializers.METEOR.getRecipeSerializer();
	}

	@Override
	public RecipeType<RecipeMeteor> getType()
	{
		return BloodMagicRecipeType.METEOR.get();
	}
}
