package com.example.bedwars.shop;

import org.bukkit.Material;

public enum ShopCategory {

    BLOCKS("Blocks", Material.RED_WOOL),
    MELEE("Melee", Material.STONE_SWORD),
    ARMOR("Armor", Material.IRON_CHESTPLATE),
    TOOLS("Tools", Material.STONE_PICKAXE),
    RANGED("Ranged", Material.BOW),
    POTIONS("Potions", Material.BREWING_STAND),
    UTILITY("Utility", Material.TNT);

    private final String displayName;
    private final Material icon;

    ShopCategory(String displayName, Material icon) {
        this.displayName = displayName;
        this.icon = icon;
    }

    public String getDisplayName() {
        return displayName;
    }

    public Material getIcon() {
        return icon;
    }
}
