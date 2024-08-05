package io.github.carlosdiamon.espectraluhc.config.serializer;

import io.github.carlosdiamon.espectraluhc.item.data.ItemData;
import org.bukkit.Material;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.serialize.SerializationException;
import org.spongepowered.configurate.serialize.TypeSerializer;

import java.lang.reflect.Type;

public enum ItemDataSerializer
	implements TypeSerializer<ItemData> {
	INSTANCE;

	private final String INGREDIENTS = "ingredients";
	private final String ENABLE = "enable";

	@Override
	public ItemData deserialize(final Type type, final ConfigurationNode node)
		throws SerializationException {

		final var data = new ItemData();

		if (node.hasChild(ENABLE)) {
			data.enable(node.node(ENABLE).getBoolean());
		}

		final var ingredientsNode = node.node(INGREDIENTS);

		if (!ingredientsNode.empty()) {
			for (int current = 0; current < 9; current++) {
				final var slotNode = ingredientsNode.node("slot_" + current);
				if (slotNode.empty()) {
					continue;
				}

				if (!slotNode.hasChild("material")) {
					throw new SerializationException("The recipe with slot " + current + ", has bad syntax.");
				}

				final var material = slotNode.node("material")
					                     .get(Material.class, Material.STONE);
				final var amount = slotNode.node("amount")
					                   .getInt(1);

				data.addIngredient(current, new ItemData.ItemMaterial(material, amount));
			}
		}

		return data;
	}

	@Override
	public void serialize(
		final Type type,
		@Nullable final ItemData obj,
		final ConfigurationNode node
	) throws SerializationException {
		if (obj == null) {
			return;
		}

		if (obj.ingredients().length != 0) {
			final var ingredientNode = node.node(INGREDIENTS);
			for (int current = 0; current < 9; current++) {
				final var ingredient = obj.ingredients()[current];
				if (ingredient == null) {
					continue;
				}

				final var slotNode = ingredientNode.node("slot_" + current);
				slotNode.node("material").set(Material.class, ingredient.material());

				if (ingredient.amount() != 1) {
					slotNode.node("amount").set(ingredient.amount());
				}
			}
		}

		node.node(ENABLE).set(obj.isEnable());
	}

}
