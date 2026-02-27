package org.jacklak;

import net.kyori.adventure.text.Component;
import net.kyori.adventure.text.minimessage.MiniMessage;
import net.kyori.adventure.text.minimessage.tag.resolver.Placeholder;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerQuitEvent;
import org.bukkit.plugin.java.JavaPlugin;

import java.util.List;
import java.util.Random;

import java.time.LocalDateTime;
import java.time.ZoneOffset;
import java.time.format.DateTimeFormatter;

public final class YetAnotherJoinLeaveMessenger extends JavaPlugin implements Listener {
    private DateTimeFormatter formatter = DateTimeFormatter.ofPattern("dd MMMM yyyy HH:mm:ss");
    private static final MiniMessage MINI_MESSAGE = MiniMessage.miniMessage();
    private boolean doJoinMessages = true;
    private boolean doLeaveMessages = true;
    private List<String> joinMessages;
    private List<String> leaveMessages;
    private List<String> firstJoinMessages;
    private String motd;
    private final Random rng = new Random();

    @Override
    public void onEnable() {
        getServer().getPluginManager().registerEvents(this, this);

        saveDefaultConfig();
        FileConfiguration config = getConfig();

        if (config.isBoolean("join_messages")) {
            doJoinMessages = config.getBoolean("join_messages");
            if (doJoinMessages) {
                getLogger().warning("Yo, you shouldn't be using true for join_messages ;)");
                joinMessages = List.of("<yellow><player> joined the game! But, uh, admin(s), check your config ;)");
            }
        } else if (config.isString("join_messages")) {
            joinMessages = List.of(config.getString("join_messages"));
        } else if (config.isList("join_messages")) {
            joinMessages = config.getStringList("join_messages");
        } else {
            joinMessages = List.of("<yellow><player> joined the game");
        }

        if (config.isBoolean("leave_messages")) {
            doLeaveMessages = config.getBoolean("leave_messages");
            if (doLeaveMessages) {
                getLogger().warning("Yo, you shouldn't be using true for leave_messages ;)");
                leaveMessages = List.of("<yellow><player> left the game! But, uh, admin(s), check your config ;)");
            }
        } else if (config.isString("leave_messages")) {
            leaveMessages = List.of(config.getString("leave_messages"));
        } else if (config.isList("leave_messages")) {
            leaveMessages = config.getStringList("leave_messages");
        } else {
            leaveMessages = List.of("<yellow><player> left the game");
        }

        if (config.isString("first_join_messages")) {
            firstJoinMessages = List.of(config.getString("first_join_messages"));
        } else if (config.isList("first_join_messages")) {
            firstJoinMessages = config.getStringList("first_join_messages");
        } else {
            firstJoinMessages = joinMessages;
        }

        motd = config.getString("motd");
        formatter = DateTimeFormatter.ofPattern(config.getString("timestamp_format", "dd MMMM yyyy HH:mm:ss"));
    }

    @EventHandler
    public void onPlayerJoin(PlayerJoinEvent event) {
        Player player = event.getPlayer();
        String timestamp = LocalDateTime.now(ZoneOffset.UTC).format(formatter);

        if (motd != null) {
            Component parsed_motd = MINI_MESSAGE.deserialize(
                    motd.trim(),
                    Placeholder.component("player", Component.text(player.getName())),
                    Placeholder.component("player_count", Component.text(getServer().getOnlinePlayers().size())),
                    Placeholder.component("max_players", Component.text(getServer().getMaxPlayers())),
                    Placeholder.component("timestamp", Component.text(timestamp))
            );

            player.sendMessage(parsed_motd);
        }

        if (!doJoinMessages) {
            event.joinMessage(null);
            return;
        }

        List<String> newJoinMessages = joinMessages;

        if (!player.hasPlayedBefore()) {
            newJoinMessages = firstJoinMessages;
        }

        String chosen_msg = newJoinMessages.get(rng.nextInt(newJoinMessages.size()));

        Component msg = MINI_MESSAGE.deserialize(
                chosen_msg,
                Placeholder.component("player", Component.text(player.getName()))
        );

        event.joinMessage(msg);
    }

    @EventHandler
    public void onPlayerLeave(PlayerQuitEvent event) {
        if (!doLeaveMessages) {
            event.quitMessage(null);
            return;
        }

        String chosen_msg = leaveMessages.get(rng.nextInt(leaveMessages.size()));

        Component msg = MINI_MESSAGE.deserialize(
                chosen_msg,
                Placeholder.component("player", Component.text(event.getPlayer().getName()))
        );

        event.quitMessage(msg);
    }

    @Override
    public void onDisable() {
        // Plugin shutdown logic
    }
}
