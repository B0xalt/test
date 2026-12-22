package com.example.bedwars.game;

import com.example.bedwars.BedWarsPlugin;
import com.example.bedwars.arena.TeamColor;
import com.example.bedwars.shop.TeamUpgrades;
import com.example.bedwars.util.ItemBuilder;
import org.bukkit.Color;
import org.bukkit.Material;
import org.bukkit.NamespacedKey;
import org.bukkit.entity.Player;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.PlayerInventory;
import org.bukkit.persistence.PersistentDataType;

public class KitGiver {

    private final BedWarsPlugin plugin;
    private final NamespacedKey pickaxeKey;
    private final NamespacedKey axeKey;
    private final NamespacedKey shearsKey;

    public KitGiver(BedWarsPlugin plugin) {
        this.plugin = plugin;
        this.pickaxeKey = new NamespacedKey(plugin, "bw_tool_pickaxe");
        this.axeKey = new NamespacedKey(plugin, "bw_tool_axe");
        this.shearsKey = new NamespacedKey(plugin, "bw_tool_shears");
    }

    /** Full reset: wipes inventory/armor and gives the sword, current-tier tools and armor. */
    public void giveFullKit(Player player, GamePlayer gamePlayer) {
        player.getInventory().clear();
        player.getInventory().setArmorContents(null);

        player.getInventory().addItem(buildSword(gamePlayer));
        if (gamePlayer.getPickaxeTier() > 0) {
            player.getInventory().addItem(buildPickaxe(gamePlayer.getPickaxeTier()));
        }
        if (gamePlayer.getAxeTier() > 0) {
            player.getInventory().addItem(buildAxe(gamePlayer.getAxeTier()));
        }
        if (gamePlayer.isShearsBought()) {
            player.getInventory().addItem(buildShears());
        }
        applyArmor(player, gamePlayer);
    }

    public void refreshPickaxe(Player player, GamePlayer gamePlayer) {
        removeTagged(player.getInventory(), pickaxeKey);
        player.getInventory().addItem(buildPickaxe(gamePlayer.getPickaxeTier()));
    }

    public void refreshAxe(Player player, GamePlayer gamePlayer) {
        removeTagged(player.getInventory(), axeKey);
        player.getInventory().addItem(buildAxe(gamePlayer.getAxeTier()));
    }

    public void giveShears(Player player, GamePlayer gamePlayer) {
        removeTagged(player.getInventory(), shearsKey);
        player.getInventory().addItem(buildShears());
    }

    public void applyArmor(Player player, GamePlayer gamePlayer) {
        TeamColor color = gamePlayer.getTeam();
        boolean wearsProtection = gamePlayer.getArena().getOrCreateTeam(color).getUpgrades().getReinforcedLevel() > 0;

        player.getInventory().setBoots(leatherPiece(Material.LEATHER_BOOTS, color, wearsProtection));
        player.getInventory().setLeggings(leatherPiece(Material.LEATHER_LEGGINGS, color, wearsProtection));

        Material chestMaterial = gamePlayer.getArmorTier() >= 2 ? Material.DIAMOND_CHESTPLATE
                : gamePlayer.getArmorTier() == 1 ? Material.IRON_CHESTPLATE : null;
        Material helmetMaterial = gamePlayer.getArmorTier() >= 2 ? Material.DIAMOND_HELMET
                : gamePlayer.getArmorTier() == 1 ? Material.IRON_HELMET : null;

        if (chestMaterial != null) {
            player.getInventory().setChestplate(hardPiece(chestMaterial, wearsProtection));
        }
        if (helmetMaterial != null) {
            player.getInventory().setHelmet(hardPiece(helmetMaterial, wearsProtection));
        }
    }

    private ItemStack leatherPiece(Material material, TeamColor color, boolean protection) {
        ItemBuilder builder = new ItemBuilder(material).leatherColor(wool(color)).hideAttributes();
        if (protection) {
            builder.enchant(Enchantment.PROTECTION_ENVIRONMENTAL, 1);
        }
        return builder.build();
    }

    private ItemStack hardPiece(Material material, boolean protection) {
        ItemBuilder builder = new ItemBuilder(material).hideAttributes();
        if (protection) {
            builder.enchant(Enchantment.PROTECTION_ENVIRONMENTAL, 1);
        }
        return builder.build();
    }

    private ItemStack buildSword(GamePlayer gamePlayer) {
        int sharpened = gamePlayer.getArena().getOrCreateTeam(gamePlayer.getTeam()).getUpgrades().getSharpenedLevel();
        ItemBuilder builder = new ItemBuilder(Material.WOODEN_SWORD).name("Sword");
        if (sharpened > 0) {
            builder.enchant(Enchantment.DAMAGE_ALL, Math.min(sharpened, TeamUpgrades.MAX_SHARPENED_LEVEL));
        }
        return builder.hideAttributes().build();
    }

    private ItemStack buildPickaxe(int tier) {
        Material material = switch (tier) {
            case 1 -> Material.WOODEN_PICKAXE;
            case 2 -> Material.IRON_PICKAXE;
            case 3 -> Material.GOLDEN_PICKAXE;
            default -> Material.DIAMOND_PICKAXE;
        };
        ItemBuilder builder = new ItemBuilder(material).name("Pickaxe");
        if (tier >= 2) {
            builder.enchant(Enchantment.DIG_SPEED, tier - 1);
        }
        return tag(builder.hideAttributes().build(), pickaxeKey);
    }

    private ItemStack buildAxe(int tier) {
        Material material = switch (tier) {
            case 1 -> Material.WOODEN_AXE;
            case 2 -> Material.IRON_AXE;
            default -> Material.DIAMOND_AXE;
        };
        return tag(new ItemBuilder(material).name("Axe").hideAttributes().build(), axeKey);
    }

    private ItemStack buildShears() {
        return tag(new ItemBuilder(Material.SHEARS).name("Shears").build(), shearsKey);
    }

    private ItemStack tag(ItemStack stack, NamespacedKey key) {
        var meta = stack.getItemMeta();
        meta.getPersistentDataContainer().set(key, PersistentDataType.BYTE, (byte) 1);
        stack.setItemMeta(meta);
        return stack;
    }

    private void removeTagged(PlayerInventory inventory, NamespacedKey key) {
        for (ItemStack item : inventory.getContents()) {
            if (item != null && item.hasItemMeta()
                    && item.getItemMeta().getPersistentDataContainer().has(key, PersistentDataType.BYTE)) {
                inventory.remove(item);
            }
        }
    }

    private Color wool(TeamColor color) {
        return switch (color) {
            case RED -> Color.RED;
            case BLUE -> Color.BLUE;
            case GREEN -> Color.fromRGB(0, 170, 0);
            case YELLOW -> Color.YELLOW;
            case AQUA -> Color.AQUA;
            case WHITE -> Color.WHITE;
            case PINK -> Color.FUCHSIA;
            case GRAY -> Color.GRAY;
        };
    }
}
