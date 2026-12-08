package io.github.hsdhdxhhx.veinminer;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.format.NamedTextColor;
import org.bukkit.command.Command;
import org.bukkit.command.CommandExecutor;
import org.bukkit.command.CommandSender;
import org.bukkit.command.TabCompleter;
import org.bukkit.entity.Player;

import java.util.ArrayList;
import java.util.List;
import java.util.Locale;

public final class VeinMinerCommand implements CommandExecutor, TabCompleter {

    private final VeinMinerLite plugin;

    public VeinMinerCommand(VeinMinerLite plugin) {
        this.plugin = plugin;
    }

    @Override
    public boolean onCommand(CommandSender sender, Command command, String label, String[] args) {
        if (args.length == 0) {
            sendUsage(sender, label);
            return true;
        }

        String subcommand = args[0].toLowerCase(Locale.ROOT);
        switch (subcommand) {
            case "toggle" -> handleToggle(sender);
            case "reload" -> handleReload(sender);
            default -> sendUsage(sender, label);
        }
        return true;
    }

    private void handleToggle(CommandSender sender) {
        if (!(sender instanceof Player player)) {
            sender.sendMessage(Component.text("Only players can toggle vein mining.", NamedTextColor.RED));
            return;
        }
        if (!player.hasPermission("veinminer.use")) {
            player.sendMessage(Component.text("You do not have permission to use this command.", NamedTextColor.RED));
            return;
        }

        boolean enabled = plugin.togglePlayer(player.getUniqueId());
        if (enabled) {
            player.sendMessage(Component.text("VeinMinerLite enabled.", NamedTextColor.GREEN));
        } else {
            player.sendMessage(Component.text("VeinMinerLite disabled.", NamedTextColor.YELLOW));
        }
    }

    private void handleReload(CommandSender sender) {
        if (!sender.hasPermission("veinminer.admin")) {
            sender.sendMessage(Component.text("You do not have permission to reload VeinMinerLite.", NamedTextColor.RED));
            return;
        }
        plugin.reloadPluginConfig();
        sender.sendMessage(Component.text("VeinMinerLite configuration reloaded.", NamedTextColor.GREEN));
    }

    private void sendUsage(CommandSender sender, String label) {
        sender.sendMessage(Component.text("Usage: /" + label + " <toggle|reload>", NamedTextColor.GRAY));
    }

    @Override
    public List<String> onTabComplete(CommandSender sender, Command command, String alias, String[] args) {
        if (args.length != 1) {
            return List.of();
        }
        String prefix = args[0].toLowerCase(Locale.ROOT);
        List<String> completions = new ArrayList<>();
        if (sender.hasPermission("veinminer.use") && "toggle".startsWith(prefix)) {
            completions.add("toggle");
        }
        if (sender.hasPermission("veinminer.admin") && "reload".startsWith(prefix)) {
            completions.add("reload");
        }
        return completions;
    }
}
