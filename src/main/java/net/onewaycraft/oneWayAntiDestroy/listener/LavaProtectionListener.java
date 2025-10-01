package net.onewaycraft.oneWayAntiDestroy.listener;

import net.onewaycraft.oneWayAntiDestroy.enums.DestructionType;
import net.onewaycraft.oneWayAntiDestroy.service.ProtectionService;
import org.bukkit.entity.Item;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;

public class LavaProtectionListener implements Listener {
    
    private final ProtectionService protectionService;
    
    public LavaProtectionListener(ProtectionService protectionService) {
        this.protectionService = protectionService;
    }
    
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onItemLava(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Item)) {
            return;
        }
        
        if (event.getCause() != EntityDamageEvent.DamageCause.LAVA) {
            return;
        }
        
        Item item = (Item) event.getEntity();
        
        if (protectionService.shouldProtect(item, DestructionType.LAVA)) {
            event.setCancelled(true);
            item.setFireTicks(0);
        }
    }
}
