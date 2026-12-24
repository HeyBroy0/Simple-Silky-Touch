package com.heybroy.simplesilkytouch;

public enum ModFeature {
    HARVEST_RULES_MODULE("module.harvest_rules", "Built-in harvest rules module"),
    SPAWNER_EGG_MODULE("module.spawner_egg_interactions", "Spawner egg interaction module"),
    SPAWNERS("spawners", "Spawner and trial spawner handling"),
    VAULTS("vaults", "Vault harvesting and state preservation"),
    BUDDING_AMETHYST("budding_amethyst", "Budding amethyst Silk Touch harvesting"),
    FARMLAND_PATHS("farmland_paths", "Farmland and dirt path Silk Touch drops"),
    SUSPICIOUS_BLOCKS("suspicious_blocks", "Suspicious sand and gravel normalization"),
    INFESTED_BLOCKS("infested_blocks", "Infested block drops, hardness, and tool rules"),
    CAKES("cakes", "Cake bite and candle preservation"),
    LEAF_LITTER("leaf_litter", "Leaf litter harvesting rules"),
    FLOWERS("flowers", "Flower and petal harvesting rules"),
    TALL_FOLIAGE("tall_foliage", "Tall grass, large fern, and vine harvesting"),
    NETHER_ROOTS("nether_roots", "Nether roots and sprouts harvesting rules"),
    SNOW("snow", "Snow layer drop handling"),
    CHORUS_BLOCKS("chorus_blocks", "Chorus plant and flower Silk Touch drops"),
    REINFORCED_DEEPSLATE("reinforced_deepslate", "Reinforced deepslate hardness and tool rules");

    private final String configKey;
    private final String displayName;

    ModFeature(String configKey, String displayName) {
        this.configKey = configKey;
        this.displayName = displayName;
    }

    public String configKey() {
        return configKey;
    }

    public String displayName() {
        return displayName;
    }

    public boolean defaultEnabled() {
        return true;
    }
}
