package com.example.bedwars.arena;

import org.bukkit.ChatColor;
import org.bukkit.Material;

public enum TeamColor {

    RED(ChatColor.RED, Material.RED_WOOL, Material.RED_BED, Material.LEATHER),
    BLUE(ChatColor.BLUE, Material.BLUE_WOOL, Material.BLUE_BED, Material.LEATHER),
    GREEN(ChatColor.GREEN, Material.GREEN_WOOL, Material.GREEN_BED, Material.LEATHER),
    YELLOW(ChatColor.YELLOW, Material.YELLOW_WOOL, Material.YELLOW_BED, Material.LEATHER),
    AQUA(ChatColor.AQUA, Material.CYAN_WOOL, Material.CYAN_BED, Material.LEATHER),
    WHITE(ChatColor.WHITE, Material.WHITE_WOOL, Material.WHITE_BED, Material.LEATHER),
    PINK(ChatColor.LIGHT_PURPLE, Material.PINK_WOOL, Material.PINK_BED, Material.LEATHER),
    GRAY(ChatColor.GRAY, Material.GRAY_WOOL, Material.GRAY_BED, Material.LEATHER);

    private final ChatColor chatColor;
    private final Material woolMaterial;
    private final Material bedMaterial;
    private final Material armorBaseMaterial;

    TeamColor(ChatColor chatColor, Material woolMaterial, Material bedMaterial, Material armorBaseMaterial) {
        this.chatColor = chatColor;
        this.woolMaterial = woolMaterial;
        this.bedMaterial = bedMaterial;
        this.armorBaseMaterial = armorBaseMaterial;
    }

    public ChatColor getChatColor() {
        return chatColor;
    }

    public Material getWoolMaterial() {
        return woolMaterial;
    }

    public Material getBedMaterial() {
        return bedMaterial;
    }

    public Material getArmorBaseMaterial() {
        return armorBaseMaterial;
    }

    public String displayName() {
        String n = name();
        return n.charAt(0) + n.substring(1).toLowerCase();
    }

    public String coloredName() {
        return chatColor + displayName();
    }
}
