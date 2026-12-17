package org.acm.barrie.itemforge;

import net.fabricmc.api.ModInitializer;

import net.minecraft.resources.Identifier;

import org.acm.barrie.itemforge.item.ModCreativeTabs;
import org.acm.barrie.itemforge.item.ModItems;
import org.slf4j.Logger;
import org.slf4j.LoggerFactory;

/**
 * Main (common) entrypoint. Runs on both the client and the dedicated server.
 */
public class ItemForge implements ModInitializer {
	public static final String MOD_ID = "itemforge";
	public static final Logger LOGGER = LoggerFactory.getLogger(MOD_ID);

	@Override
	public void onInitialize() {
		// Order matters: items must exist before the creative tab lists them.
		ModItems.initialize();
		ModCreativeTabs.initialize();

		LOGGER.info("ItemForge is lit.");
	}

	/** Builds an identifier in this mod's namespace, e.g. id("forge_hammer") -> itemforge:forge_hammer. */
	public static Identifier id(String path) {
		return Identifier.fromNamespaceAndPath(MOD_ID, path);
	}
}
