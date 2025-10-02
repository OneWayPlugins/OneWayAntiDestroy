package net.onewaycraft.oneWayAntiDestroy;

import net.onewaycraft.oneWayAntiDestroy.config.ConfigManager;
import net.onewaycraft.oneWayAntiDestroy.config.LanguageManager;
import net.onewaycraft.oneWayAntiDestroy.listener.*;
import net.onewaycraft.oneWayAntiDestroy.service.ProtectionService;
import net.onewaycraft.oneWayAntiDestroy.service.VoidRespawnService;
import org.bukkit.plugin.PluginManager;
import org.bukkit.plugin.java.JavaPlugin;

public final class OneWayAntiDestroy extends JavaPlugin {

    private ConfigManager configManager;
    private LanguageManager languageManager;
    private ProtectionService protectionService;
    private VoidRespawnService voidRespawnService;

    @Override
    public void onEnable() {
        // Inicializa gerenciadores
        this.configManager = new ConfigManager(this);
        this.languageManager = new LanguageManager(this);
        this.protectionService = new ProtectionService(configManager);
        this.voidRespawnService = new VoidRespawnService(configManager.getVoidRespawnConfig(), languageManager, getLogger());

        // Registra listeners
        registerListeners();

        // Mensagem de ativação
        getLogger().info(languageManager.getMessage("plugin.enabled"));
    }

    @Override
    public void onDisable() {
        getLogger().info(languageManager.getMessage("plugin.disabled"));
    }

    private void registerListeners() {
        PluginManager pm = getServer().getPluginManager();

        pm.registerEvents(new FireProtectionListener(protectionService), this);
        pm.registerEvents(new ExplosionProtectionListener(protectionService), this);
        pm.registerEvents(new VoidProtectionListener(protectionService, voidRespawnService, this), this);
        pm.registerEvents(new CactusProtectionListener(protectionService), this);
        pm.registerEvents(new LavaProtectionListener(protectionService), this);
        pm.registerEvents(new DespawnProtectionListener(protectionService), this);
        pm.registerEvents(new EnderChestProtectionListener(protectionService, this), this);
    }

    public ConfigManager getConfigManager() {
        return configManager;
    }

    public LanguageManager getLanguageManager() {
        return languageManager;
    }

    public ProtectionService getProtectionService() {
        return protectionService;
    }

    public void reload() {
        configManager.loadConfig();
        languageManager.reloadLanguage();
        getLogger().info(languageManager.getMessage("plugin.reload"));
    }
}
