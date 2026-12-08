package io.github.hsdhdxhhx.veinminer;

import org.bukkit.Material;
import org.bukkit.Tag;

import java.util.EnumMap;
import java.util.Map;
import java.util.Random;

public final class OreFamily {

    private static final Map<Material, String> MATERIAL_TO_FAMILY = new EnumMap<>(Material.class);

    static {
        register("COAL", Material.COAL_ORE, Material.DEEPSLATE_COAL_ORE);
        register("COPPER", Material.COPPER_ORE, Material.DEEPSLATE_COPPER_ORE);
        register("IRON", Material.IRON_ORE, Material.DEEPSLATE_IRON_ORE);
        register("GOLD", Material.GOLD_ORE, Material.DEEPSLATE_GOLD_ORE);
        register("REDSTONE", Material.REDSTONE_ORE, Material.DEEPSLATE_REDSTONE_ORE);
        register("LAPIS", Material.LAPIS_ORE, Material.DEEPSLATE_LAPIS_ORE);
        register("DIAMOND", Material.DIAMOND_ORE, Material.DEEPSLATE_DIAMOND_ORE);
        register("EMERALD", Material.EMERALD_ORE, Material.DEEPSLATE_EMERALD_ORE);
        register("NETHER_GOLD", Material.NETHER_GOLD_ORE);
        register("NETHER_QUARTZ", Material.NETHER_QUARTZ_ORE);
        register("ANCIENT_DEBRIS", Material.ANCIENT_DEBRIS);
    }

    private OreFamily() {
    }

    private static void register(String family, Material... materials) {
        for (Material material : materials) {
            MATERIAL_TO_FAMILY.put(material, family);
        }
    }

    public static String getFamily(Material material) {
        String family = MATERIAL_TO_FAMILY.get(material);
        return family != null ? family : material.name();
    }

    public static boolean isSameFamily(Material a, Material b) {
        if (a == b) {
            return true;
        }
        return getFamily(a).equals(getFamily(b));
    }

    public static boolean isPickaxe(Material material) {
        return material != null && Tag.ITEMS_PICKAXES.isTagged(material);
    }

    public static int rollExperience(Material material, Random random) {
        return switch (material) {
            case COAL_ORE, DEEPSLATE_COAL_ORE -> random.nextInt(3); // 0-2
            case DIAMOND_ORE, DEEPSLATE_DIAMOND_ORE,
                 EMERALD_ORE, DEEPSLATE_EMERALD_ORE -> 3 + random.nextInt(5); // 3-7
            case LAPIS_ORE, DEEPSLATE_LAPIS_ORE,
                 NETHER_QUARTZ_ORE -> 2 + random.nextInt(4); // 2-5
            case REDSTONE_ORE, DEEPSLATE_REDSTONE_ORE -> 1 + random.nextInt(5); // 1-5
            case NETHER_GOLD_ORE -> random.nextInt(2); // 0-1
            default -> 0;
        };
    }
}
