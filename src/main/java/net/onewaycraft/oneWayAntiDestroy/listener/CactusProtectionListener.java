package net.onewaycraft.oneWayAntiDestroy.listener;

import net.onewaycraft.oneWayAntiDestroy.enums.DestructionType;
import net.onewaycraft.oneWayAntiDestroy.service.ProtectionService;
import org.bukkit.entity.Item;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;

public class CactusProtectionListener implements Listener {
    
    private final ProtectionService protectionService;
    
    public CactusProtectionListener(ProtectionService protectionService) {
        this.protectionService = protectionService;
    }
    
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onItemCactus(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Item)) {
            return;
        }
        
        if (event.getCause() != EntityDamageEvent.DamageCause.CONTACT) {
            return;
        }
        
        Item item = (Item) event.getEntity();
        
        if (protectionService.shouldProtect(item, DestructionType.CACTUS)) {
            event.setCancelled(true);
        }
    }
}
