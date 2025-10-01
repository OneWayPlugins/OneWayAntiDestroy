package net.onewaycraft.oneWayAntiDestroy.enums;

public enum DestructionType {
    FIRE("fire"),
    EXPLOSION("explosion"),
    VOID("void"),
    CACTUS("cactus"),
    LAVA("lava"),
    DESPAWN("despawn"),
    ENDERCHEST("enderchest");

    private final String configKey;

    DestructionType(String configKey) {
        this.configKey = configKey;
    }

    public String getConfigKey() {
        return configKey;
    }
}
