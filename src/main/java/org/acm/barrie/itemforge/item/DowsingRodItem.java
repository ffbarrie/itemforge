package org.acm.barrie.itemforge.item;

import net.fabricmc.fabric.api.tag.convention.v2.ConventionalBlockTags;

import net.minecraft.core.BlockPos;
import net.minecraft.network.chat.Component;
import net.minecraft.sounds.SoundEvents;
import net.minecraft.sounds.SoundSource;
import net.minecraft.util.Mth;
import net.minecraft.world.InteractionHand;
import net.minecraft.world.InteractionResult;
import net.minecraft.world.entity.player.Player;
import net.minecraft.world.item.Item;
import net.minecraft.world.item.ItemStack;
import net.minecraft.world.level.Level;
import net.minecraft.world.level.block.state.BlockState;

/**
 * Right-click to scan a cube around the player for the nearest ore
 * (anything in the c:ores tag, so modded ores count too).
 * Shows the ore name, distance and direction on the action bar and chimes higher the closer it is.
 */
public class DowsingRodItem extends Item {
	/** Blocks scanned in each direction. 8 -> a 17x17x17 cube (~4,900 blocks). */
	public static final int RADIUS = 8;
	/** Ticks between uses (20 ticks = 1 second). */
	public static final int COOLDOWN_TICKS = 40;

	public DowsingRodItem(Item.Properties properties) {
		super(properties);
	}

	@Override
	public InteractionResult use(Level level, Player player, InteractionHand hand) {
		// The scan and messages run on the server; the client just plays the arm swing.
		if (level.isClientSide()) {
			return InteractionResult.SUCCESS;
		}

		ItemStack stack = player.getItemInHand(hand);
		BlockPos origin = player.blockPosition();
		BlockPos nearest = findNearestOre(level, origin);

		if (nearest == null) {
			player.displayClientMessage(Component.translatable("item.itemforge.dowsing_rod.nothing"), true);
			playChime(level, player, 0.5F);
		} else {
			BlockState ore = level.getBlockState(nearest);
			int distance = (int) Math.round(Math.sqrt(nearest.distSqr(origin)));
			player.displayClientMessage(Component.translatable("item.itemforge.dowsing_rod.found",
					ore.getBlock().getName(), distance, direction(origin, nearest)), true);
			// Distance 1 -> pitch 2.0 (high), distance RADIUS+ -> pitch 0.6 (low).
			float closeness = 1.0F - Mth.clamp((distance - 1) / (float) RADIUS, 0.0F, 1.0F);
			playChime(level, player, 0.6F + 1.4F * closeness);
		}

		player.getCooldowns().addCooldown(stack, COOLDOWN_TICKS);
		stack.hurtAndBreak(1, player, hand);
		return InteractionResult.SUCCESS;
	}

	private static BlockPos findNearestOre(Level level, BlockPos origin) {
		BlockPos best = null;
		double bestDist = Double.MAX_VALUE;

		for (BlockPos pos : BlockPos.betweenClosed(origin.offset(-RADIUS, -RADIUS, -RADIUS), origin.offset(RADIUS, RADIUS, RADIUS))) {
			if (level.getBlockState(pos).is(ConventionalBlockTags.ORES)) {
				double d = pos.distSqr(origin);
				if (d < bestDist) {
					bestDist = d;
					best = pos.immutable(); // betweenClosed reuses one mutable position
				}
			}
		}

		return best;
	}

	/** Rough direction like "below, north-east" — enough to guide digging without giving coordinates. */
	private static Component direction(BlockPos from, BlockPos to) {
		int dx = to.getX() - from.getX();
		int dy = to.getY() - from.getY();
		int dz = to.getZ() - from.getZ();

		String vertical = dy < -1 ? "below" : dy > 1 ? "above" : "level";
		String ns = dz < -1 ? "north" : dz > 1 ? "south" : "";
		String ew = dx < -1 ? "west" : dx > 1 ? "east" : "";
		String horizontal = ns.isEmpty() || ew.isEmpty() ? ns + ew : ns + "_" + ew;

		Component v = Component.translatable("item.itemforge.dowsing_rod.dir." + vertical);
		if (horizontal.isEmpty()) {
			return v;
		}
		return Component.translatable("item.itemforge.dowsing_rod.dir.combined", v,
				Component.translatable("item.itemforge.dowsing_rod.dir." + horizontal));
	}

	private static void playChime(Level level, Player player, float pitch) {
		level.playSound(null, player.getX(), player.getY(), player.getZ(),
				SoundEvents.AMETHYST_BLOCK_CHIME, SoundSource.PLAYERS, 1.0F, pitch);
	}
}
