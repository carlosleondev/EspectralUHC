package io.github.carlosdiamon.espectraluhc.espectraluhc.config.serializer;

import net.kyori.adventure.text.minimessage.MiniMessage;
import org.bukkit.Material;
import org.bukkit.inventory.ItemStack;
import org.checkerframework.checker.nullness.qual.Nullable;
import org.spongepowered.configurate.ConfigurationNode;
import org.spongepowered.configurate.serialize.SerializationException;
import org.spongepowered.configurate.serialize.TypeSerializer;

import java.lang.reflect.Type;
import java.util.Arrays;
import java.util.Collections;

public enum ItemStackTypeSerializer
	implements TypeSerializer<ItemStack> {
	INSTANCE;

	private final String MATERIAL = "material";
	private final String DISPLAY_NAME = "display-name";
	private final String AMOUNT = "amount";
	private final String LORE = "lore";

	@Override
	public ItemStack deserialize(final Type type, final ConfigurationNode node)
		throws SerializationException {
		final var materialNode = virtualNode(node, MATERIAL);
		final var nameNode = node.node(DISPLAY_NAME);

		final var amountNode = node.node(AMOUNT);
		final var loreNode = node.node(LORE);

		final var material = materialNode.get(Material.class, Material.STONE);
		final var itemStack = new ItemStack(material);

		if (!amountNode.empty()) {
			itemStack.setAmount(amountNode.getInt(1));
		}

		if (!nameNode.empty()) {
			itemStack.editMeta(meta -> meta.displayName(MiniMessage.miniMessage()
				                                            .deserialize(nameNode.getString(""))));
		}
		if (!loreNode.empty()) {
			final var lore = loreNode.getList(String.class, Collections.emptyList())
				                 .stream()
				                 .map(MiniMessage.miniMessage()::deserialize)
				                 .toList();
			itemStack.editMeta(meta -> meta.lore(lore));
		}

		return itemStack;
	}

	private ConfigurationNode virtualNode(final ConfigurationNode node, final Object... path)
		throws SerializationException {

		if (!node.hasChild(path)) {
			throw new SerializationException("Missing node at path" + Arrays.toString(path));
		}

		return node.node(path);
	}

	@Override
	public void serialize(
		final Type type,
		@Nullable final ItemStack obj,
		final ConfigurationNode node
	) throws SerializationException {
		if (obj == null) {
			return;
		}

		final var material = obj.getType();
		final var amount = obj.getAmount();

		node.node(MATERIAL)
			.set(material);

		if (amount != 1) {
			node.node(AMOUNT)
				.set(amount);
		}

		final var meta = obj.getItemMeta();

		if (meta == null) {
			return;
		}

		if (obj.getItemMeta()
			    .hasDisplayName()) {
			node.node(DISPLAY_NAME)
				.set(obj.getItemMeta()
					     .displayName());
		}

		if (obj.getItemMeta()
			    .hasLore()) {
			final var lore = obj.getItemMeta()
				                 .lore();
			node.node(LORE)
				.set(lore);
		}
	}
}