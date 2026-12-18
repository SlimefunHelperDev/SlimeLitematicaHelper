package me.matl114.litematicahelper.validation;

import java.util.function.Supplier;
import net.minecraft.block.BlockState;

/**
 * Shared state between {@code LitematicaHelper} and the Litematica mixins.
 */
public final class SchematicValidation {
    private static volatile boolean fuzzyMatchEnabled;
    private static int layerRangeBypassDepth;

    private SchematicValidation() {}

    public static boolean isFuzzyMatchEnabled() {
        return fuzzyMatchEnabled;
    }

    public static void setFuzzyMatchEnabled(boolean enabled) {
        fuzzyMatchEnabled = enabled;
    }

    /**
     * Fuzzy equality: same block class and identical property map.
     */
    public static boolean fuzzyEquals(BlockState expected, BlockState found) {
        if (expected == found) {
            return true;
        }
        if (expected == null || found == null) {
            return false;
        }
        return expected.getBlock().getClass() == found.getBlock().getClass()
                && expected.getEntries().equals(found.getEntries());
    }

    /**
     * Whether {@code found} counts as matching {@code expected} under the current settings.
     */
    public static boolean matches(BlockState expected, BlockState found) {
        return expected == found || (fuzzyMatchEnabled && fuzzyEquals(expected, found));
    }

    /**
     * Returns {@code expected} when {@code found} fuzzily matches it and fuzzy matching is enabled,
     * otherwise {@code found}. Used by mixins to make Litematica treat the pair as identical.
     */
    public static BlockState substituteFound(BlockState expected, BlockState found) {
        return fuzzyMatchEnabled && expected != found && fuzzyEquals(expected, found) ? expected : found;
    }

    /** Client thread only. While active, Litematica's replace ignores the render layer range. */
    public static boolean isLayerRangeBypassed() {
        return layerRangeBypassDepth > 0;
    }

    public static <T> T callWithLayerRangeBypass(Supplier<T> action) {
        layerRangeBypassDepth++;
        try {
            return action.get();
        } finally {
            layerRangeBypassDepth--;
        }
    }
}
