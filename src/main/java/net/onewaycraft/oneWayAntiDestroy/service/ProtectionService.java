package net.onewaycraft.oneWayAntiDestroy.service;

import net.onewaycraft.oneWayAntiDestroy.config.ConfigManager;
import net.onewaycraft.oneWayAntiDestroy.enums.DestructionType;
import org.bukkit.Material;
import org.bukkit.entity.Item;
import org.bukkit.inventory.ItemStack;

public class ProtectionService {
    
    private final ConfigManager configManager;
    
    public ProtectionService(ConfigManager configManager) {
        this.configManager = configManager;
    }
    
    public boolean shouldProtect(Item item, DestructionType destructionType) {
        if (!configManager.isProtectionEnabled(destructionType)) {
            return false;
        }
        
        ItemStack itemStack = item.getItemStack();
        return configManager.isItemProtected(itemStack.getType());
    }
    
    public boolean isProtectionEnabled(DestructionType type) {
        return configManager.isProtectionEnabled(type);
    }
    
    public boolean isItemProtected(Material material) {
        return configManager.isItemProtected(material);
    }
}
