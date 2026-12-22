package com.example.bedwars.game;

import com.example.bedwars.arena.Arena;
import com.example.bedwars.arena.GeneratorPoint;
import org.bukkit.Location;
import org.bukkit.entity.Item;
import org.bukkit.scheduler.BukkitRunnable;

class GeneratorTask extends BukkitRunnable {

    private static final int TICK_PERIOD = 20;

    private final Arena arena;
    private final GeneratorPoint point;
    private int elapsedTicks = 0;

    GeneratorTask(Arena arena, GeneratorPoint point) {
        this.arena = arena;
        this.point = point;
    }

    @Override
    public void run() {
        elapsedTicks += TICK_PERIOD;
        int forgeTier = point.getTeam() != null ? arena.getOrCreateTeam(point.getTeam()).getUpgrades().getForgeTier() : 0;
        int intervalTicks = point.getType().intervalTicksForTier(forgeTier);
        if (elapsedTicks < intervalTicks) {
            return;
        }
        elapsedTicks = 0;

        Location location = point.getLocation();
        if (location.getWorld() == null) {
            return;
        }
        if (countNearbyDrops(location) >= point.getType().getStackCap()) {
            return;
        }
        location.getWorld().dropItem(location.clone().add(0, 0.5, 0),
                new org.bukkit.inventory.ItemStack(point.getType().getMaterial(), 1));
    }

    private int countNearbyDrops(Location location) {
        int count = 0;
        for (var entity : location.getWorld().getNearbyEntities(location, 2.5, 2.5, 2.5)) {
            if (entity instanceof Item item && item.getItemStack().getType() == point.getType().getMaterial()) {
                count += item.getItemStack().getAmount();
            }
        }
        return count;
    }
}
