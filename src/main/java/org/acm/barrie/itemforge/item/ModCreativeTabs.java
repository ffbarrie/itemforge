package org.acm.barrie.itemforge.item;

import net.fabricmc.fabric.api.creativetab.v1.FabricCreativeModeTab;

import net.minecraft.core.Registry;
import net.minecraft.core.registries.BuiltInRegistries;
import net.minecraft.core.registries.Registries;
import net.minecraft.network.chat.Component;
import net.minecraft.resources.ResourceKey;
import net.minecraft.world.item.CreativeModeTab;
import net.minecraft.world.item.ItemStack;

import org.acm.barrie.itemforge.ItemForge;

/** The "ItemForge" tab in the creative inventory. */
public final class ModCreativeTabs {
	private ModCreativeTabs() {
	}

	public static final ResourceKey<CreativeModeTab> ITEMFORGE_TAB =
			ResourceKey.create(Registries.CREATIVE_MODE_TAB, ItemForge.id("itemforge"));

	public static void initialize() {
		Registry.register(BuiltInRegistries.CREATIVE_MODE_TAB, ITEMFORGE_TAB, FabricCreativeModeTab.builder()
				.title(Component.translatable("itemGroup.itemforge"))
				.icon(() -> new ItemStack(ModItems.FORGE_HAMMER))
				.displayItems((context, output) -> {
					output.accept(ModItems.FORGE_HAMMER);
					// output.accept(ModItems.DOWSING_ROD);  <- add new items here
				})
				.build());
	}
}
