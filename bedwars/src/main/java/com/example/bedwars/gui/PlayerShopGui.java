package com.example.bedwars.gui;

import com.example.bedwars.BedWarsPlugin;
import com.example.bedwars.game.GamePlayer;
import com.example.bedwars.shop.ShopCategory;
import com.example.bedwars.util.ItemBuilder;
import org.bukkit.entity.Player;

public class PlayerShopGui extends Gui {

    public PlayerShopGui(BedWarsPlugin plugin, GamePlayer gamePlayer) {
        super("Shop", 9);

        int slot = 0;
        for (ShopCategory category : ShopCategory.values()) {
            setButton(slot++, new ItemBuilder(category.getIcon()).name("&e" + category.getDisplayName()).build(),
                    event -> new ShopCategoryGui(plugin, gamePlayer, category).open((Player) event.getWhoClicked()));
        }
    }
}
