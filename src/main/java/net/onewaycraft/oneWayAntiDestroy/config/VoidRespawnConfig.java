package net.onewaycraft.oneWayAntiDestroy.config;

import org.bukkit.configuration.file.FileConfiguration;

import java.util.Collections;
import java.util.List;

public class VoidRespawnConfig {

    private boolean enabled;
    private int radius;
    private String targetWorld;
    private List<String> allowedWorlds;
    private boolean placeBlock;
    private boolean broadcastChat;

    public VoidRespawnConfig(FileConfiguration config) {
        load(config);
    }

    public void load(FileConfiguration config) {
        this.enabled = config.getBoolean("protection.void.respawn.enabled", false);
        this.radius = config.getInt("protection.void.respawn.radius", 1000);
        this.targetWorld = config.getString("protection.void.respawn.target-world", "world");
        this.allowedWorlds = config.getStringList("protection.void.respawn.allowed-worlds");
        this.placeBlock = config.getBoolean("protection.void.respawn.place-block", false);
        this.broadcastChat = config.getBoolean("protection.void.respawn.broadcast-chat", true);

        if (allowedWorlds.isEmpty()) {
            allowedWorlds = Collections.singletonList("world");
        }
    }

    public boolean isEnabled() {
        return enabled;
    }

    public int getRadius() {
        return radius;
    }

    public String getTargetWorld() {
        return targetWorld;
    }

    public List<String> getAllowedWorlds() {
        return Collections.unmodifiableList(allowedWorlds);
    }

    public boolean isWorldAllowed(String worldName) {
        return allowedWorlds.contains(worldName);
    }

    public boolean isPlaceBlock() {
        return placeBlock;
    }

    public boolean isBroadcastChat() {
        return broadcastChat;
    }
}
