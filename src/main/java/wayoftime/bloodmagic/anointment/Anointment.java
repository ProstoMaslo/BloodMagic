package wayoftime.bloodmagic.anointment;

import wayoftime.bloodmagic.util.helper.NBTHelper;

import java.lang.reflect.Type;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.Map;
import java.util.Map.Entry;
import java.util.Optional;
import java.util.Set;
import java.util.UUID;
import java.util.function.Consumer;

import com.google.common.collect.HashMultimap;
import com.google.common.collect.Maps;
import com.google.common.collect.Multimap;
import com.google.common.collect.Sets;
import com.google.common.reflect.TypeToken;
import com.google.gson.JsonDeserializationContext;
import com.google.gson.JsonDeserializer;
import com.google.gson.JsonElement;
import com.google.gson.JsonObject;
import com.google.gson.JsonParseException;
import com.google.gson.annotations.JsonAdapter;

import net.minecraft.world.entity.LivingEntity;
import net.minecraft.world.entity.ai.attributes.Attribute;
import net.minecraft.world.entity.ai.attributes.AttributeModifier;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.entity.EquipmentSlot;
import net.minecraft.world.item.ItemStack;
import net.minecraft.nbt.CompoundTag;
import net.minecraft.nbt.ListTag;
import net.minecraft.resources.ResourceLocation;
import net.minecraft.Util;
import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import wayoftime.bloodmagic.core.living.LivingUpgrade.Level;

@JsonAdapter(Anointment.Deserializer.class)
public class Anointment
{
	public static final Anointment DUMMY = new Anointment(ResourceLocation.parse("dummy"));

	private final ResourceLocation key;
	private final Set<ResourceLocation> incompatible;
	private String translationKey = null;
	private final Map<String, Bonus> bonuses;
	private IDamageProvider damageProvider;
	private boolean consumeOnAttack = false;
	private boolean consumeOnUseFinish = false;
	private boolean consumeOnHarvest = false;

	public Anointment(ResourceLocation key)
	{
		this.key = key;
		this.incompatible = Sets.newHashSet();
		this.bonuses = Maps.newHashMap();
	}

	public Anointment withBonusSet(String id, Consumer<List<Number>> modifiers)
	{
//		List<Number> values = DefaultedList.of();

		List<Number> values = new ArrayList<Number>();
		modifiers.accept(values);

		bonuses.put(id, new Bonus(id, values));
		return this;
	}

	public Number getBonusValue(String id, int level)
	{
		List<Number> modifiers = bonuses.getOrDefault(id, Bonus.DEFAULT).modifiers;
		if (modifiers.isEmpty() || level == 0)
			return 0;

		return level <= modifiers.size() ? modifiers.get(level - 1) : modifiers.get(modifiers.size() - 1);
	}

	public ResourceLocation getKey()
	{
		return key;
	}

	@Override
	public String toString()
	{
		return key.toString();
	}

	public boolean isCompatible(ResourceLocation otherUpgrade)
	{
		return !incompatible.contains(otherUpgrade);
	}

	public Anointment addIncompatibility(ResourceLocation key, ResourceLocation... otherKeys)
	{
		incompatible.add(key);
		Collections.addAll(incompatible, otherKeys);
		return this;
	}

	public String getTranslationKey()
	{
		return translationKey == null ? translationKey = Util.makeDescriptionId("anointment", key) : translationKey;
	}

	public Anointment setConsumeOnAttack()
	{
		this.consumeOnAttack = true;
		return this;
	}

	public boolean consumeOnAttack()
	{
		return this.consumeOnAttack;
	}

	public Anointment setConsumeOnUseFinish()
	{
		this.consumeOnUseFinish = true;
		return this;
	}

	public boolean consumeOnUseFinish()
	{
		return this.consumeOnUseFinish;
	}

	public Anointment setConsumeOnHarvest()
	{
		this.consumeOnHarvest = true;
		return this;
	}

	public boolean consumeOnHarvest()
	{
		return this.consumeOnHarvest;
	}

	public Anointment withDamageProvider(IDamageProvider damageProvider)
	{
		this.damageProvider = damageProvider;
		return this;
	}

	public IDamageProvider getDamageProvider()
	{
		return damageProvider;
	}

	public interface IDamageProvider
	{
		double getAdditionalDamage(Player player, ItemStack weapon, double damage, AnointmentHolder holder, LivingEntity attacked, Anointment anoint, int level);
	}

	public static class Bonus
	{
		private static final Bonus DEFAULT = new Bonus("null", Collections.emptyList());

		private final String id;
		private final List<Number> modifiers;

		public Bonus(String id, List<Number> modifiers)
		{
			this.id = id;
			this.modifiers = modifiers;
		}

		public String getId()
		{
			return id;
		}
	}

	public static class Deserializer implements JsonDeserializer<Anointment>
	{
		@Override
		public Anointment deserialize(JsonElement element, Type typeOfT, JsonDeserializationContext context)
				throws JsonParseException
		{
			JsonObject json = element.getAsJsonObject();
			ResourceLocation id = ResourceLocation.parse(json.getAsJsonPrimitive("id").getAsString());

			Anointment upgrade = new Anointment(id);
//			if (negative)
//				upgrade.asDowngrade();

//			if (json.has("incompatibilities"))
//			{
//				String[] incompatibilities = context.deserialize(json.getAsJsonArray("incompatibilities"), String[].class);
//				for (String incompatible : incompatibilities)
//					upgrade.addIncompatibility(ResourceLocation.parse(incompatible));
//			}

			if (json.has("bonuses"))
			{
				Map<String, Number[]> bonuses = context.deserialize(json.getAsJsonObject("bonuses"), new TypeToken<Map<String, Number[]>>()
				{
				}.getType());
				bonuses.forEach((k, v) -> upgrade.withBonusSet(k, numbers -> Collections.addAll(numbers, v)));
			}

			return upgrade;
		}
	}

}
