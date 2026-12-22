package com.example.bedwars.arena;

import org.bukkit.Material;

public enum GeneratorType {

    IRON(Material.IRON_INGOT, 40, 64, new int[]{40, 30, 20}),
    GOLD(Material.GOLD_INGOT, 100, 32, new int[]{100, 75, 50}),
    DIAMOND(Material.DIAMOND, 600, 48, new int[]{600, 450, 300}),
    EMERALD(Material.EMERALD, 900, 32, new int[]{900, 700, 500});

    private final Material material;
    private final int baseIntervalTicks;
    private final int stackCap;
    private final int[] tierIntervalsTicks;

    GeneratorType(Material material, int baseIntervalTicks, int stackCap, int[] tierIntervalsTicks) {
        this.material = material;
        this.baseIntervalTicks = baseIntervalTicks;
        this.stackCap = stackCap;
        this.tierIntervalsTicks = tierIntervalsTicks;
    }

    public Material getMaterial() {
        return material;
    }

    public int getStackCap() {
        return stackCap;
    }

    /**
     * Forge upgrades only speed up IRON and GOLD base generators.
     * Diamond/emerald generators always run at their base rate.
     */
    public int intervalTicksForTier(int forgeTier) {
        int index = Math.max(0, Math.min(forgeTier, tierIntervalsTicks.length - 1));
        return tierIntervalsTicks[index];
    }

    public int getBaseIntervalTicks() {
        return baseIntervalTicks;
    }
}
