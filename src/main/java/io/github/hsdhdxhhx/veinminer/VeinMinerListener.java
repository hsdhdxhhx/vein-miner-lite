package io.github.hsdhdxhhx.veinminer;

import org.bukkit.GameMode;
import org.bukkit.Location;
import org.bukkit.Material;
import org.bukkit.Sound;
import org.bukkit.SoundCategory;
import org.bukkit.block.Block;
import org.bukkit.enchantments.Enchantment;
import org.bukkit.entity.ExperienceOrb;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.EventPriority;
import org.bukkit.event.Listener;
import org.bukkit.event.block.BlockBreakEvent;
import org.bukkit.inventory.ItemStack;
import org.bukkit.inventory.meta.Damageable;
import org.bukkit.inventory.meta.ItemMeta;

import java.util.ArrayDeque;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Queue;
import java.util.Set;
import java.util.UUID;
import java.util.concurrent.ThreadLocalRandom;

public final class VeinMinerListener implements Listener {

    private final VeinMinerLite plugin;
    private final Set<UUID> activePlayers = new HashSet<>();

    public VeinMinerListener(VeinMinerLite plugin) {
        this.plugin = plugin;
    }

    @EventHandler(priority = EventPriority.HIGH, ignoreCancelled = true)
    public void onBlockBreak(BlockBreakEvent event) {
        Player player = event.getPlayer();
        UUID playerId = player.getUniqueId();

        if (activePlayers.contains(playerId)) {
            return;
        }
        if (!player.hasPermission("veinminer.use")) {
            return;
        }
        if (plugin.isDisabled(playerId)) {
            return;
        }

        VeinMinerConfig config = plugin.getPluginConfig();
        boolean creative = player.getGameMode() == GameMode.CREATIVE;
        if (config.isIgnoreCreative() && creative) {
            return;
        }
        if (config.isRequireSneak() && !player.isSneaking()) {
            return;
        }

        ItemStack tool = player.getInventory().getItemInMainHand();
        if (config.isRequirePickaxe() && !OreFamily.isPickaxe(tool.getType())) {
            return;
        }

        Block origin = event.getBlock();
        Material originType = origin.getType();
        if (!config.isAllowedOre(originType)) {
            return;
        }

        int maxBlocks = config.getMaxBlocks();
        if (maxBlocks <= 1) {
            return;
        }

        List<Block> veinBlocks = findConnectedVein(origin, originType, maxBlocks, config);
        if (veinBlocks.isEmpty()) {
            return;
        }

        activePlayers.add(playerId);
        try {
            mineVein(player, tool, veinBlocks, creative, config);
        } finally {
            activePlayers.remove(playerId);
        }
    }

    private List<Block> findConnectedVein(Block origin, Material originType, int maxBlocks, VeinMinerConfig config) {
        List<Block> result = new ArrayList<>();
        Set<Block> visited = new HashSet<>();
        Queue<Block> queue = new ArrayDeque<>();

        visited.add(origin);
        queue.add(origin);

        // Total blocks mined includes the origin block, so collect up to maxBlocks - 1 additional blocks
        int limit = maxBlocks - 1;

        while (!queue.isEmpty() && result.size() < limit) {
            Block current = queue.poll();
            for (int dx = -1; dx <= 1; dx++) {
                for (int dy = -1; dy <= 1; dy++) {
                    for (int dz = -1; dz <= 1; dz++) {
                        if (dx == 0 && dy == 0 && dz == 0) {
                            continue;
                        }
                        Block neighbor = current.getRelative(dx, dy, dz);
                        if (!visited.add(neighbor)) {
                            continue;
                        }
                        Material neighborType = neighbor.getType();
                        if (!config.isAllowedOre(neighborType)) {
                            continue;
                        }
                        if (!OreFamily.isSameFamily(originType, neighborType)) {
                            continue;
                        }
                        result.add(neighbor);
                        if (result.size() >= limit) {
                            return result;
                        }
                        queue.add(neighbor);
                    }
                }
            }
        }
        return result;
    }

    private void mineVein(Player player, ItemStack tool, List<Block> veinBlocks, boolean creative, VeinMinerConfig config) {
        if (creative) {
            for (Block block : veinBlocks) {
                block.setType(Material.AIR);
            }
            return;
        }

        int maxDurability = tool.getType().getMaxDurability();
        boolean hasSilkTouch = tool.getEnchantmentLevel(Enchantment.SILK_TOUCH) > 0;
        int unbreakingLevel = tool.getEnchantmentLevel(Enchantment.UNBREAKING);
        ThreadLocalRandom random = ThreadLocalRandom.current();

        for (Block block : veinBlocks) {
            if (!canContinueWithTool(tool, maxDurability, config.isAllowToolBreak())) {
                break;
            }

            Material blockType = block.getType();
            boolean canHarvest = block.isPreferredTool(tool) || !block.getDrops(tool, player).isEmpty();

            block.breakNaturally(tool);

            if (!hasSilkTouch && canHarvest) {
                int xp = OreFamily.rollExperience(blockType, random);
                if (xp > 0) {
                    Location dropLocation = block.getLocation().add(0.5, 0.5, 0.5);
                    block.getWorld().spawn(dropLocation, ExperienceOrb.class, orb -> orb.setExperience(xp));
                }
            }

            if (applyDurabilityDamage(player, tool, maxDurability, unbreakingLevel, config.isAllowToolBreak(), random)) {
                break;
            }
        }
    }

    private boolean canContinueWithTool(ItemStack tool, int maxDurability, boolean allowToolBreak) {
        if (tool == null || tool.getType().isAir()) {
            return false;
        }
        if (maxDurability <= 0) {
            return true;
        }
        ItemMeta meta = tool.getItemMeta();
        if (!(meta instanceof Damageable damageable) || meta.isUnbreakable()) {
            return true;
        }
        int currentDamage = damageable.getDamage();
        if (allowToolBreak) {
            return currentDamage < maxDurability;
        }
        // Reserve 1 durability for the origin block's vanilla damage so the tool stops at 1 durability
        return currentDamage < maxDurability - 2;
    }

    /**
     * Applies 1 point of durability damage respecting Unbreaking.
     *
     * @return true if the tool broke or reached its durability stop threshold
     */
    private boolean applyDurabilityDamage(
            Player player,
            ItemStack tool,
            int maxDurability,
            int unbreakingLevel,
            boolean allowToolBreak,
            ThreadLocalRandom random
    ) {
        if (maxDurability <= 0) {
            return false;
        }
        ItemMeta meta = tool.getItemMeta();
        if (!(meta instanceof Damageable damageable) || meta.isUnbreakable()) {
            return false;
        }

        if (unbreakingLevel > 0 && random.nextInt(unbreakingLevel + 1) != 0) {
            return false;
        }

        int newDamage = damageable.getDamage() + 1;
        if (newDamage >= maxDurability) {
            if (allowToolBreak) {
                player.getWorld().playSound(player.getLocation(), Sound.ENTITY_ITEM_BREAK, SoundCategory.PLAYERS, 1.0f, 1.0f);
                if (tool.getAmount() > 1) {
                    tool.setAmount(tool.getAmount() - 1);
                    damageable.setDamage(0);
                    tool.setItemMeta(meta);
                } else {
                    player.getInventory().setItemInMainHand(null);
                }
                return true;
            }
            damageable.setDamage(Math.max(0, maxDurability - 1));
            tool.setItemMeta(meta);
            return true;
        }

        damageable.setDamage(newDamage);
        tool.setItemMeta(meta);
        return false;
    }
}
