package com.example.bedwars.gui;

import com.example.bedwars.BedWarsPlugin;
import com.example.bedwars.game.GamePlayer;
import com.example.bedwars.shop.ShopCategory;
import com.example.bedwars.shop.ShopItem;
import com.example.bedwars.util.ItemBuilder;
import org.bukkit.Material;
import org.bukkit.entity.Player;

public class ShopCategoryGui extends Gui {

    public ShopCategoryGui(BedWarsPlugin plugin, GamePlayer gamePlayer, ShopCategory category) {
        super(category.getDisplayName() + " Shop", 54);

        int slot = 0;
        for (ShopItem item : com.example.bedwars.shop.ShopRegistry.getItems(category)) {
            if (slot >= 45) {
                break;
            }
            setButton(slot++, item.getIcon(), event ->
                    plugin.getShopManager().purchase((Player) event.getWhoClicked(), gamePlayer, item));
        }

        setButton(49, new ItemBuilder(Material.ARROW).name("&7Back").build(),
                event -> new PlayerShopGui(plugin, gamePlayer).open((Player) event.getWhoClicked()));
    }
}
