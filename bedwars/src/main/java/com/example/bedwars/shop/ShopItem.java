package com.example.bedwars.shop;

import com.example.bedwars.BedWarsPlugin;
import com.example.bedwars.game.GamePlayer;
import org.bukkit.Material;
import org.bukkit.entity.Player;
import org.bukkit.inventory.ItemStack;

public class ShopItem {

    @FunctionalInterface
    public interface PurchaseAction {
        void apply(BedWarsPlugin plugin, GamePlayer gamePlayer, Player player);
    }

    private final ShopCategory category;
    private final ItemStack icon;
    private final Material costMaterial;
    private final int costAmount;
    private final PurchaseAction action;

    public ShopItem(ShopCategory category, ItemStack icon, Material costMaterial, int costAmount, PurchaseAction action) {
        this.category = category;
        this.icon = icon;
        this.costMaterial = costMaterial;
        this.costAmount = costAmount;
        this.action = action;
    }

    public ShopCategory getCategory() {
        return category;
    }

    public ItemStack getIcon() {
        return icon;
    }

    public Material getCostMaterial() {
        return costMaterial;
    }

    public int getCostAmount() {
        return costAmount;
    }

    public PurchaseAction getAction() {
        return action;
    }
}
