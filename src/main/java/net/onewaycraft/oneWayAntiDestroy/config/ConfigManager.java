package net.onewaycraft.oneWayAntiDestroy.config;

import net.onewaycraft.oneWayAntiDestroy.enums.DestructionType;
import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.stream.Collectors;

public class ConfigManager {
    
    private final JavaPlugin plugin;
    private FileConfiguration config;
    private Set<Material> protectedItems;
    private VoidRespawnConfig voidRespawnConfig;
    
    public ConfigManager(JavaPlugin plugin) {
        this.plugin = plugin;
        loadConfig();
    }
    
    public void loadConfig() {
        plugin.saveDefaultConfig();
        plugin.reloadConfig();
        this.config = plugin.getConfig();
        loadProtectedItems();
        loadVoidRespawnConfig();
    }
    
    private void loadProtectedItems() {
        List<String> itemNames = config.getStringList("protected-items");
        this.protectedItems = itemNames.stream()
                .map(name -> {
                    try {
                        return Material.valueOf(name.toUpperCase());
                    } catch (IllegalArgumentException e) {
                        plugin.getLogger().warning("Material inválido no config: " + name);
                        return null;
                    }
                })
                .filter(material -> material != null)
                .collect(Collectors.toSet());
    }
    
    public boolean isProtectionEnabled(DestructionType type) {
        return config.getBoolean("protection." + type.getConfigKey() + ".enabled", true);
    }
    
    public boolean isItemProtected(Material material) {
        return protectedItems.contains(material);
    }
    
    public Set<Material> getProtectedItems() {
        return new HashSet<>(protectedItems);
    }
    
    public boolean isDebugEnabled() {
        return config.getBoolean("debug", false);
    }

    public VoidRespawnConfig getVoidRespawnConfig() {
        return voidRespawnConfig;
    }

    private void loadVoidRespawnConfig() {
        if (voidRespawnConfig == null) {
            voidRespawnConfig = new VoidRespawnConfig(config);
        } else {
            voidRespawnConfig.load(config);
        }
    }
}
