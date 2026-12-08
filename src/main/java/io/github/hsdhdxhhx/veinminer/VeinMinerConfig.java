package io.github.hsdhdxhhx.veinminer;

import org.bukkit.Material;
import org.bukkit.configuration.file.FileConfiguration;

import java.util.EnumSet;
import java.util.List;
import java.util.Locale;
import java.util.Set;
import java.util.logging.Logger;

public final class VeinMinerConfig {

    private final int maxBlocks;
    private final boolean requireSneak;
    private final boolean requirePickaxe;
    private final boolean ignoreCreative;
    private final boolean allowToolBreak;
    private final Set<Material> allowedOres;

    public VeinMinerConfig(FileConfiguration config, Logger logger) {
        this.maxBlocks = Math.max(1, config.getInt("max-blocks", 32));
        this.requireSneak = config.getBoolean("require-sneak", true);
        this.requirePickaxe = config.getBoolean("require-pickaxe", true);
        this.ignoreCreative = config.getBoolean("ignore-creative", true);
        this.allowToolBreak = config.getBoolean("allow-tool-break", false);

        EnumSet<Material> ores = EnumSet.noneOf(Material.class);
        List<String> rawList = config.getStringList("allowed-ores");
        for (String entry : rawList) {
            if (entry == null || entry.isBlank()) {
                continue;
            }
            Material material = Material.matchMaterial(entry.trim().toUpperCase(Locale.ROOT));
            if (material == null || !material.isBlock()) {
                logger.warning("Ignoring invalid block material in allowed-ores: " + entry);
                continue;
            }
            ores.add(material);
        }
        this.allowedOres = ores;
    }

    public int getMaxBlocks() {
        return maxBlocks;
    }

    public boolean isRequireSneak() {
        return requireSneak;
    }

    public boolean isRequirePickaxe() {
        return requirePickaxe;
    }

    public boolean isIgnoreCreative() {
        return ignoreCreative;
    }

    public boolean isAllowToolBreak() {
        return allowToolBreak;
    }

    public boolean isAllowedOre(Material material) {
        return allowedOres.contains(material);
    }
}
