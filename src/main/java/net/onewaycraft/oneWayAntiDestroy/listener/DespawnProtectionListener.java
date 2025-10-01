package net.onewaycraft.oneWayAntiDestroy.listener;

import net.onewaycraft.oneWayAntiDestroy.enums.DestructionType;
import net.onewaycraft.oneWayAntiDestroy.service.ProtectionService;
import org.bukkit.entity.Item;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.ItemDespawnEvent;

public class DespawnProtectionListener implements Listener {
    
    private final ProtectionService protectionService;
    
    public DespawnProtectionListener(ProtectionService protectionService) {
        this.protectionService = protectionService;
    }
    
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onItemDespawn(ItemDespawnEvent event) {
        Item item = event.getEntity();
        
        if (protectionService.shouldProtect(item, DestructionType.DESPAWN)) {
            event.setCancelled(true);
        }
    }
}
