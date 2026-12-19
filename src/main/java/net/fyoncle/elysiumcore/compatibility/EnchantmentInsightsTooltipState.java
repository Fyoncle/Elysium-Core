package net.fyoncle.elysiumcore.compatibility;

public final class EnchantmentInsightsTooltipState {

    public static boolean holdingBook;

    private EnchantmentInsightsTooltipState() {
    }

    public static void reset() {
        holdingBook = false;
    }
}