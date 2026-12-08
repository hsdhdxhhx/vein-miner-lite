package io.github.hsdhdxhhx.veinminer;

import org.bukkit.command.PluginCommand;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.HashSet;
import java.util.Set;
import java.util.UUID;

public final class VeinMinerLite extends JavaPlugin {

    private VeinMinerConfig pluginConfig;
    private final Set<UUID> disabledPlayers = new HashSet<>();

    @Override
    public void onEnable() {
        saveDefaultConfig();
        reloadPluginConfig();

        getServer().getPluginManager().registerEvents(new VeinMinerListener(this), this);

        PluginCommand command = getCommand("veinminer");
        if (command != null) {
            VeinMinerCommand executor = new VeinMinerCommand(this);
            command.setExecutor(executor);
            command.setTabCompleter(executor);
        }
    }

    public void reloadPluginConfig() {
        reloadConfig();
        this.pluginConfig = new VeinMinerConfig(getConfig(), getLogger());
    }

    public VeinMinerConfig getPluginConfig() {
        return pluginConfig;
    }

    public boolean isDisabled(UUID playerId) {
        return disabledPlayers.contains(playerId);
    }

    /**
     * Toggles vein mining for a player.
     *
     * @return true if vein mining is now enabled, false if disabled
     */
    public boolean togglePlayer(UUID playerId) {
        if (disabledPlayers.remove(playerId)) {
            return true;
        }
        disabledPlayers.add(playerId);
        return false;
    }
}
