package com.example.bedwars.shop;

import com.example.bedwars.arena.TeamColor;
import com.example.bedwars.util.ItemBuilder;
import org.bukkit.Material;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;
import org.bukkit.potion.PotionEffect;
import org.bukkit.potion.PotionEffectType;

import java.util.ArrayList;
import java.util.List;

/**
 * The fixed set of purchasable items, grouped by category. Built once;
 * each {@link ShopItem}'s action is re-run per purchase so stateful
 * rewards (team-colored armor, current tool tiers) stay correct.
 */
public final class ShopRegistry {

    private static final List<ShopItem> ITEMS = new ArrayList<>();

    static {
        registerBlocks();
        registerMelee();
        registerArmor();
        registerTools();
        registerRanged();
        registerPotions();
        registerUtility();
    }

    private ShopRegistry() {
    }

    public static List<ShopItem> getItems(ShopCategory category) {
        List<ShopItem> result = new ArrayList<>();
        for (ShopItem item : ITEMS) {
            if (item.getCategory() == category) {
                result.add(item);
            }
        }
        return result;
    }

    private static void registerBlocks() {
        ITEMS.add(new ShopItem(ShopCategory.BLOCKS,
                new ItemBuilder(Material.WHITE_WOOL).amount(16).name("&fWool").lore("&716 for 4 iron").build(),
                Material.IRON_INGOT, 4,
                (plugin, gp, player) -> giveTeamWool(gp.getTeam(), player, 16)));

        ITEMS.add(new ShopItem(ShopCategory.BLOCKS,
                new ItemBuilder(Material.CLAY).amount(8).name("&fHardened Clay").lore("&78 for 4 gold").build(),
                Material.GOLD_INGOT, 4,
                (plugin, gp, player) -> give(player, Material.CLAY, 8)));

        ITEMS.add(new ShopItem(ShopCategory.BLOCKS,
                new ItemBuilder(Material.END_STONE).amount(12).name("&fEnd Stone").lore("&712 for 12 iron, hard to break").build(),
                Material.IRON_INGOT, 12,
                (plugin, gp, player) -> give(player, Material.END_STONE, 12)));

        ITEMS.add(new ShopItem(ShopCategory.BLOCKS,
                new ItemBuilder(Material.LADDER).amount(8).name("&fLadder").lore("&78 for 4 iron").build(),
                Material.IRON_INGOT, 4,
                (plugin, gp, player) -> give(player, Material.LADDER, 8)));

        ITEMS.add(new ShopItem(ShopCategory.BLOCKS,
                new ItemBuilder(Material.OAK_PLANKS).amount(16).name("&fWood Planks").lore("&716 for 4 gold").build(),
                Material.GOLD_INGOT, 4,
                (plugin, gp, player) -> give(player, Material.OAK_PLANKS, 16)));

        ITEMS.add(new ShopItem(ShopCategory.BLOCKS,
                new ItemBuilder(Material.GLASS).amount(4).name("&bGlass").lore("&74 for 12 iron").build(),
                Material.IRON_INGOT, 12,
                (plugin, gp, player) -> give(player, Material.GLASS, 4)));
    }

    private static void registerMelee() {
        ITEMS.add(new ShopItem(ShopCategory.MELEE,
                new ItemBuilder(Material.STICK).name("&cKnockback Stick").lore("&71 for 5 gold").build(),
                Material.GOLD_INGOT, 5,
                (plugin, gp, player) -> player.getInventory().addItem(
                        new ItemBuilder(Material.STICK).name("&cKnockback Stick")
                                .enchant(Enchantment.KNOCKBACK, 1).hideAttributes().build())));
    }

    private static void registerArmor() {
        ITEMS.add(new ShopItem(ShopCategory.ARMOR,
                new ItemBuilder(Material.IRON_CHESTPLATE).name("&fIron Armor").lore("&78 for 12 iron", "&7Permanent upgrade").build(),
                Material.IRON_INGOT, 12,
                (plugin, gp, player) -> {
                    if (gp.getArmorTier() < 1) {
                        gp.setArmorTier(1);
                    }
                    plugin.getKitGiver().applyArmor(player, gp);
                }));

        ITEMS.add(new ShopItem(ShopCategory.ARMOR,
                new ItemBuilder(Material.DIAMOND_CHESTPLATE).name("&bDiamond Armor").lore("&78 for 32 gold", "&7Permanent upgrade").build(),
                Material.GOLD_INGOT, 32,
                (plugin, gp, player) -> {
                    gp.setArmorTier(2);
                    plugin.getKitGiver().applyArmor(player, gp);
                }));
    }

    private static void registerTools() {
        ITEMS.add(new ShopItem(ShopCategory.TOOLS,
                new ItemBuilder(Material.IRON_PICKAXE).name("&fIron Pickaxe").lore("&710 for 10 iron", "&7Permanent upgrade").build(),
                Material.IRON_INGOT, 10,
                (plugin, gp, player) -> {
                    gp.setPickaxeTier(Math.max(gp.getPickaxeTier(), 2));
                    plugin.getKitGiver().refreshPickaxe(player, gp);
                }));

        ITEMS.add(new ShopItem(ShopCategory.TOOLS,
                new ItemBuilder(Material.GOLDEN_PICKAXE).name("&6Golden Pickaxe").lore("&76 for 6 gold", "&7Efficiency II, permanent").build(),
                Material.GOLD_INGOT, 6,
                (plugin, gp, player) -> {
                    gp.setPickaxeTier(Math.max(gp.getPickaxeTier(), 3));
                    plugin.getKitGiver().refreshPickaxe(player, gp);
                }));

        ITEMS.add(new ShopItem(ShopCategory.TOOLS,
                new ItemBuilder(Material.DIAMOND_PICKAXE).name("&bDiamond Pickaxe").lore("&710 for 10 diamond", "&7Efficiency III, permanent").build(),
                Material.DIAMOND, 10,
                (plugin, gp, player) -> {
                    gp.setPickaxeTier(4);
                    plugin.getKitGiver().refreshPickaxe(player, gp);
                }));

        ITEMS.add(new ShopItem(ShopCategory.TOOLS,
                new ItemBuilder(Material.IRON_AXE).name("&fIron Axe").lore("&78 for 8 iron", "&7Permanent upgrade").build(),
                Material.IRON_INGOT, 8,
                (plugin, gp, player) -> {
                    gp.setAxeTier(Math.max(gp.getAxeTier(), 2));
                    plugin.getKitGiver().refreshAxe(player, gp);
                }));

        ITEMS.add(new ShopItem(ShopCategory.TOOLS,
                new ItemBuilder(Material.SHEARS).name("&fShears").lore("&720 for 20 iron", "&7Permanent upgrade").build(),
                Material.IRON_INGOT, 20,
                (plugin, gp, player) -> {
                    gp.setShearsBought(true);
                    plugin.getKitGiver().giveShears(player, gp);
                }));
    }

    private static void registerRanged() {
        ITEMS.add(new ShopItem(ShopCategory.RANGED,
                new ItemBuilder(Material.BOW).name("&fBow").lore("&712 for 12 gold").build(),
                Material.GOLD_INGOT, 12,
                (plugin, gp, player) -> give(player, Material.BOW, 1)));

        ITEMS.add(new ShopItem(ShopCategory.RANGED,
                new ItemBuilder(Material.ARROW).amount(4).name("&fArrow").lore("&74 for 2 gold").build(),
                Material.GOLD_INGOT, 2,
                (plugin, gp, player) -> give(player, Material.ARROW, 4)));
    }

    private static void registerPotions() {
        ITEMS.add(new ShopItem(ShopCategory.POTIONS,
                new ItemBuilder(Material.POTION).name("&fSpeed II (45s)").lore("&72 for 2 gold").build(),
                Material.GOLD_INGOT, 2,
                (plugin, gp, player) -> player.addPotionEffect(new PotionEffect(PotionEffectType.SPEED, 45 * 20, 1))));

        ITEMS.add(new ShopItem(ShopCategory.POTIONS,
                new ItemBuilder(Material.POTION).name("&fJump Boost V (45s)").lore("&72 for 2 gold").build(),
                Material.GOLD_INGOT, 2,
                (plugin, gp, player) -> player.addPotionEffect(new PotionEffect(PotionEffectType.JUMP, 45 * 20, 4))));

        ITEMS.add(new ShopItem(ShopCategory.POTIONS,
                new ItemBuilder(Material.POTION).name("&fInvisibility (30s)").lore("&73 for 3 gold").build(),
                Material.GOLD_INGOT, 3,
                (plugin, gp, player) -> player.addPotionEffect(new PotionEffect(PotionEffectType.INVISIBILITY, 30 * 20, 0))));

        ITEMS.add(new ShopItem(ShopCategory.POTIONS,
                new ItemBuilder(Material.GOLDEN_APPLE).name("&6Golden Apple").lore("&73 for 3 gold").build(),
                Material.GOLD_INGOT, 3,
                (plugin, gp, player) -> give(player, Material.GOLDEN_APPLE, 1)));
    }

    private static void registerUtility() {
        ITEMS.add(new ShopItem(ShopCategory.UTILITY,
                new ItemBuilder(Material.WATER_BUCKET).name("&fWater Bucket").lore("&72 for 2 gold").build(),
                Material.GOLD_INGOT, 2,
                (plugin, gp, player) -> give(player, Material.WATER_BUCKET, 1)));

        ITEMS.add(new ShopItem(ShopCategory.UTILITY,
                new ItemBuilder(Material.TNT).name("&cTNT").lore("&74 for 4 gold").build(),
                Material.GOLD_INGOT, 4,
                (plugin, gp, player) -> give(player, Material.TNT, 1)));

        ITEMS.add(new ShopItem(ShopCategory.UTILITY,
                new ItemBuilder(Material.FIRE_CHARGE).name("&6Fire Charge").lore("&71 for 1 gold").build(),
                Material.GOLD_INGOT, 1,
                (plugin, gp, player) -> give(player, Material.FIRE_CHARGE, 1)));

        ITEMS.add(new ShopItem(ShopCategory.UTILITY,
                new ItemBuilder(Material.ENDER_PEARL).name("&5Ender Pearl").lore("&71 for 4 emeralds").build(),
                Material.EMERALD, 4,
                (plugin, gp, player) -> give(player, Material.ENDER_PEARL, 1)));
    }

    private static void giveTeamWool(TeamColor team, Player player, int amount) {
        player.getInventory().addItem(new ItemBuilder(team.getWoolMaterial()).amount(amount).build());
    }

    private static void give(Player player, Material material, int amount) {
        player.getInventory().addItem(new ItemStack(material, amount));
    }
}
