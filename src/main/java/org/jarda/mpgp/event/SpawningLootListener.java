package org.jarda.mpgp.event;

import java.util.ArrayList;
import java.util.List;

import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDeathEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.persistence.PersistentDataType;

public class SpawningLootListener implements Listener {

    @EventHandler(ignoreCancelled = true)
    public void onDeath(EntityDeathEvent event) {
        String spawningName = event.getEntity().getPersistentDataContainer()
                .get(SpawningLoot.key(), PersistentDataType.STRING);
        if (spawningName == null)
            return;

        List<ItemStack> vanilla = new ArrayList<>(event.getDrops());
        event.getDrops().clear();

        for (SpawningLoot.LootEntry entry : SpawningLoot.getLoot(spawningName)) {
            if (entry.isDefault()) {
                for (ItemStack drop : vanilla)
                    event.getDrops().add(drop.clone());
            } else {
                event.getDrops().add(entry.item().clone());
            }
        }
    }
}