package me.kteq.hiddenarmor.manager;

import me.kteq.hiddenarmor.HiddenArmor;
import me.kteq.hiddenarmor.handler.MessageHandler;
import me.kteq.hiddenarmor.util.ConfigHolder;
import net.md_5.bungee.api.ChatMessageType;
import org.bukkit.Bukkit;
import org.bukkit.configuration.file.FileConfiguration;
import org.bukkit.entity.Entity;
import org.bukkit.entity.Player;
import org.bukkit.event.entity.EntityDamageEvent;
import org.bukkit.scheduler.BukkitTask;

import java.util.*;
import java.util.function.Predicate;

public class DamageManager implements ConfigHolder {
    private final HiddenArmor plugin;
    private final PlayerManager playerManager;
    private final MessageHandler messageHandler;

    private boolean enabled;
    private boolean playerDamage;
    private boolean entityDamage;
    private boolean environmentalDamage;
    private int visibilityDuration;
    private boolean notify;

    private final Set<UUID> revealedPlayers = new HashSet<>();
    private final Map<UUID, BukkitTask> rehideTasks = new HashMap<>();

    public DamageManager(HiddenArmor plugin) {
        this.plugin = plugin;
        this.playerManager = plugin.getPlayerManager();
        this.messageHandler = plugin.getMessageHandler();
        plugin.addConfigHolder(this);
    }

    @Override
    public void loadConfig(FileConfiguration config) {
        this.enabled = config.getBoolean("damage-unhide.enabled");
        this.playerDamage = config.getBoolean("damage-unhide.player-damage");
        this.entityDamage = config.getBoolean("damage-unhide.entity-damage");
        this.environmentalDamage = config.getBoolean("damage-unhide.environmental-damage");
        this.visibilityDuration = config.getInt("damage-unhide.visibility-duration");
        this.notify = config.getBoolean("damage-unhide.notify");
    }

    public void onDamage(Player player, EntityDamageEvent.DamageCause cause, Entity damager) {
        if (!enabled) return;
        if (!playerManager.isEnabled(player)) return; // Only relevant for players who have hidden their armor

        boolean shouldRevealed = false;

        if (damager instanceof Player) {
            if (playerDamage) shouldRevealed = true;
        } else if (damager != null) {
            if (entityDamage) shouldRevealed = true;
        } else {
            if (environmentalDamage) shouldRevealed = true;
        }

        if (shouldRevealed) {
            revealArmor(player);
        }
    }

    public void revealArmor(Player player) {
        UUID uuid = player.getUniqueId();
        
        // Cancel existing task if any
        if (rehideTasks.containsKey(uuid)) {
            rehideTasks.get(uuid).cancel();
            rehideTasks.remove(uuid);
        }
        
        boolean wasAlreadyRevealed = revealedPlayers.contains(uuid);
        if (!wasAlreadyRevealed) {
            revealedPlayers.add(uuid);
            plugin.getArmorUpdater().updatePlayer(player);
            if (notify) {
                // Using hardcoded messages as per plan, but ideally should be configurable.
                // Given the prompt example "notify: true", it implies a toggle for notification.
                // I will use a simple color coded message.
                messageHandler.message(ChatMessageType.ACTION_BAR, player, "&cArmor revealed by damage!", false, new HashMap<>());
            }
        }

        if (visibilityDuration > 0) {
            BukkitTask task = Bukkit.getScheduler().runTaskLater(plugin, () -> {
                hideArmor(player);
            }, visibilityDuration);
            rehideTasks.put(uuid, task);
        }
    }

    public void hideArmor(Player player) {
        UUID uuid = player.getUniqueId();
        if (revealedPlayers.remove(uuid)) {
            rehideTasks.remove(uuid);
            plugin.getArmorUpdater().updatePlayer(player);
            if (notify) {
                messageHandler.message(ChatMessageType.ACTION_BAR, player, "&aArmor hidden again.", false, new HashMap<>());
            }
        }
    }

    public boolean isArmorVisible(Player player) {
        return revealedPlayers.contains(player.getUniqueId());
    }

    public Predicate<Player> getForceDisablePredicate() {
        return this::isArmorVisible; // If armor is visible (revealed), then "hidden" is false -> forceDisable = true
    }
}
