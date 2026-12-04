package madoku.craft.mixin.color;

import madoku.craft.java.color.ClientColorContext;
import madoku.craft.java.core.season.EnvironmentTransitionConfigAPIManager;
import madoku.craft.java.core.season.SeasonClientAPIManager;
import net.minecraft.client.color.block.BlockColor;
import net.minecraft.client.color.block.BlockColors;
import net.minecraft.client.renderer.BiomeColors;
import net.minecraft.core.BlockPos;
import net.minecraft.world.level.BlockAndTintGetter;
import net.minecraft.world.level.block.Blocks;
import net.minecraft.world.level.block.state.BlockState;
import org.spongepowered.asm.mixin.Mixin;
import org.spongepowered.asm.mixin.injection.At;
import org.spongepowered.asm.mixin.injection.Inject;
import org.spongepowered.asm.mixin.injection.callback.CallbackInfoReturnable;

/** Restores the 26.3 seasonal foliage behavior through the 1.21.11 BlockColor API. */
@Mixin(BlockColors.class)
public final class SpruceBirchLeafTintMixin {
	private static final int SPRUCE_LEAF_DEFAULT_COLOR = 0xFF619961;
	private static final int BIRCH_LEAF_DEFAULT_COLOR = 0xFF80A755;

	@Inject(method = "createDefault", at = @At("RETURN"))
	private static void madokuCraft$registerDynamicLeafTint(CallbackInfoReturnable<BlockColors> cir) {
		BlockColors colors = cir.getReturnValue();
		colors.register(dynamicLeafTint(SPRUCE_LEAF_DEFAULT_COLOR), Blocks.SPRUCE_LEAVES);
		colors.register(dynamicLeafTint(BIRCH_LEAF_DEFAULT_COLOR), Blocks.BIRCH_LEAVES);
	}

	private static BlockColor dynamicLeafTint(int defaultColor) {
		return (BlockState state, BlockAndTintGetter level, BlockPos pos, int tintIndex) -> {
			if (!isSeasonalTintEnabled() || level == null || pos == null) {
				return defaultColor;
			}
			ClientColorContext.force(true);
			try {
				return BiomeColors.getAverageFoliageColor(level, pos);
			} finally {
				ClientColorContext.clear();
			}
		};
	}

	private static boolean isSeasonalTintEnabled() {
		return EnvironmentTransitionConfigAPIManager.getSettings().transitionColorEnabled()
			&& SeasonClientAPIManager.isSynchronized();
	}
}
