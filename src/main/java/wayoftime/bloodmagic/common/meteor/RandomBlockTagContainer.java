package wayoftime.bloodmagic.common.meteor;

import net.minecraft.core.HolderSet;
import net.minecraft.core.Holder;

import net.minecraft.world.item.Item;
import java.util.Random;

import com.google.gson.JsonObject;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.tags.TagKey;
import net.minecraft.util.RandomSource;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.Block;
import net.minecraft.core.registries.BuiltInRegistries;
import wayoftime.bloodmagic.util.Constants;

public class RandomBlockTagContainer extends RandomBlockContainer
{
	public final TagKey<Block> tag;
	public final int index;

	public RandomBlockTagContainer(TagKey<Block> tag2, int index)
	{
		this.tag = tag2;
		this.index = index;
	}

	@Override
	public Block getRandomBlock(RandomSource rand, Level world)
	{
		HolderSet.Named<Block> blocks = BuiltInRegistries.BLOCK.getTag(tag).orElse(null);
		if (blocks == null || blocks.size() == 0)
			return null;
		if (index >= 0 && index < blocks.size())
			return blocks.get(index).value();
		return blocks.getRandomElement(rand).map(Holder::value).orElse(null);
	}

	@Override
	public String getEntry()
	{
//		 jsonobject.addProperty("tag", this.tag.location().toString());
		ResourceLocation rl = tag.location();
		String entry = "#" + rl.toString();
		if (index >= 0)
		{
			entry = entry + "#" + index;
		}

		return entry;
	}

	@Override
	public JsonObject serialize(int weight)
	{
		JsonObject jsonObj = new JsonObject();
		jsonObj.addProperty(Constants.JSON.TAG, tag.location().toString());
		jsonObj.addProperty(Constants.JSON.INDEX, index);
		jsonObj.addProperty(Constants.JSON.WEIGHT, weight);

		return jsonObj;
	}

	@Override
	public JsonObject serialize()
	{
		JsonObject jsonObj = new JsonObject();
		jsonObj.addProperty(Constants.JSON.TAG, tag.location().toString());
		jsonObj.addProperty(Constants.JSON.INDEX, index);

		return jsonObj;
	}
}
