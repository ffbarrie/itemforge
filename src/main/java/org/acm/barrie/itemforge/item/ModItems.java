package org.acm.barrie.itemforge.item;

import java.util.function.Function;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.Item;

import org.acm.barrie.itemforge.ItemForge;

/**
 * Every ItemForge item is declared and registered here.
 *
 * <p>To add an item:
 * <ol>
 *   <li>Add a {@code public static final Item} below using {@link #register}.</li>
 *   <li>Add it to the tab in {@link ModCreativeTabs}.</li>
 *   <li>Add assets: items/&lt;name&gt;.json, models/item/&lt;name&gt;.json,
 *       textures/item/&lt;name&gt;.png and a lang entry.</li>
 * </ol>
 */
public final class ModItems {
	private ModItems() {
	}

	/** Placeholder item so the pipeline (registry, tab, model, texture, lang) is proven end to end. */
	public static final Item FORGE_HAMMER = register("forge_hammer", Item::new, new Item.Properties().stacksTo(1));

	/** Right-click to find the nearest ore. 64 uses before it breaks. */
	public static final Item DOWSING_ROD = register("dowsing_rod", DowsingRodItem::new, new Item.Properties().durability(64));

	/**
	 * Registers an item. The ResourceKey must be set on the properties before the item is constructed
	 * (Minecraft derives the translation key and default model from it).
	 */
	public static <T extends Item> T register(String name, Function<Item.Properties, T> factory, Item.Properties properties) {
		ResourceKey<Item> key = ResourceKey.create(Registries.ITEM, ItemForge.id(name));
		T item = factory.apply(properties.setId(key));
		return Registry.register(BuiltInRegistries.ITEM, key, item);
	}

	/** Called from {@link ItemForge#onInitialize()} to force this class (and its static fields) to load. */
	public static void initialize() {
		ItemForge.LOGGER.debug("Registering ItemForge items");
	}
}
