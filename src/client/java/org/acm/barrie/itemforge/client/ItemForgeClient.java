package org.acm.barrie.itemforge.client;

import net.fabricmc.api.ClientModInitializer;

/**
 * Client-only entrypoint: rendering, key bindings, HUD, screens.
 * Never reference these classes from common code, or the dedicated server will crash.
 */
public class ItemForgeClient implements ClientModInitializer {
	@Override
	public void onInitializeClient() {
	}
}
