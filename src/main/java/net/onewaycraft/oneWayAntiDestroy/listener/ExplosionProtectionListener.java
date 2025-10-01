package net.onewaycraft.oneWayAntiDestroy.listener;

import net.onewaycraft.oneWayAntiDestroy.enums.DestructionType;
import net.onewaycraft.oneWayAntiDestroy.service.ProtectionService;
import org.bukkit.entity.Item;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.entity.EntityDamageEvent;

public class ExplosionProtectionListener implements Listener {
    
    private final ProtectionService protectionService;
    
    public ExplosionProtectionListener(ProtectionService protectionService) {
        this.protectionService = protectionService;
    }
    
    @EventHandler(priority = EventPriority.HIGHEST, ignoreCancelled = true)
    public void onItemExplode(EntityDamageEvent event) {
        if (!(event.getEntity() instanceof Item)) {
            return;
        }
        
        EntityDamageEvent.DamageCause cause = event.getCause();
        if (cause != EntityDamageEvent.DamageCause.BLOCK_EXPLOSION && 
            cause != EntityDamageEvent.DamageCause.ENTITY_EXPLOSION) {
            return;
        }
        
        Item item = (Item) event.getEntity();
        
        if (protectionService.shouldProtect(item, DestructionType.EXPLOSION)) {
            event.setCancelled(true);
        }
    }
}
