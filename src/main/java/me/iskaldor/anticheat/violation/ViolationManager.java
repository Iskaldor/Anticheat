package me.iskaldor.anticheat.violation;

import net.md_5.bungee.api.ChatColor;
import org.bukkit. Bukkit;
import org.bukkit.entity.Player;
import org.bukkit.event.EventHandler;
import org.bukkit.event.Listener;

import me.iskaldor.anticheat.check.CheckType;
import me.iskaldor.anticheat.check.event.CheckFlagEvent;

import java.util.Map;
import java.util.UUID;
import java.util.concurrent.ConcurrentHashMap;

public class ViolationManager implements Listener {
    private static final String ALERT_PERMISSION = "anticheat.alerts";
    
    // Track violation counts per player per check type
    private final Map<UUID, Map<CheckType, Integer>> violationCounts = new ConcurrentHashMap<>();
    
    @EventHandler
    public void onCheckFlag(CheckFlagEvent event) {
        Player player = event.getPlayer();
        CheckType type = event.getType();
        
        // Increment violation count
        int violations = incrementViolations(player.getUniqueId(), type);
        
        // Format and send the violation message
        String message = formatViolationMessage(event, violations);
        sendAlert(message);
    }
    
    private int incrementViolations(UUID playerUuid, CheckType type) {
        return violationCounts
            .computeIfAbsent(playerUuid, k -> new ConcurrentHashMap<>())
            .merge(type, 1, Integer::sum);
    }
    
    private String formatViolationMessage(CheckFlagEvent event, int violations) {
        StringBuilder message = new StringBuilder();
        
        // [Anticheat] prefix with a nice icon
        message.append(ChatColor.DARK_GRAY).append("[");
        message.append(ChatColor.RED).append(ChatColor.BOLD).append("!");
        message.append(ChatColor.DARK_GRAY).append("] ");
        
        // Player name in white
        message.append(ChatColor.WHITE).append(event.getPlayer().getName());
        
        // "failed" text
        message.append(ChatColor. GRAY).append(" failed ");
        
        // Check name in red and bold
        message.append(ChatColor.RED).append(ChatColor.BOLD).append(event.getCheckName());
        message.append(ChatColor.RESET);
        
        // Details if present
        String details = event.getDetails();
        if (details != null && !details.isEmpty()) {
            message.append(ChatColor.DARK_GRAY).append(" [");
            message.append(ChatColor.GRAY).append(details);
            message.append(ChatColor.DARK_GRAY).append("]");
        }
        
        // Violation count
        message.append(ChatColor. DARK_GRAY).append(" (");
        message.append(ChatColor.YELLOW).append("x").append(violations);
        message.append(ChatColor.DARK_GRAY).append(")");
        
        return message. toString();
    }
    
    private void sendAlert(String message) {
        Bukkit.getOnlinePlayers().stream()
            .filter(player -> player.hasPermission(ALERT_PERMISSION))
            .forEach(player -> player.sendMessage(message));
    }
    
    public void resetViolations(UUID playerUuid) {
        violationCounts.remove(playerUuid);
    }
    
    public void resetViolations(UUID playerUuid, CheckType type) {
        Map<CheckType, Integer> playerViolations = violationCounts.get(playerUuid);
        if (playerViolations != null) {
            playerViolations.remove(type);
        }
    }
    
    public int getViolations(UUID playerUuid, CheckType type) {
        return violationCounts
            . getOrDefault(playerUuid, new ConcurrentHashMap<>())
            .getOrDefault(type, 0);
    }
    
    public int getTotalViolations(UUID playerUuid) {
        return violationCounts
            .getOrDefault(playerUuid, new ConcurrentHashMap<>())
            .values()
            .stream()
            .mapToInt(Integer:: intValue)
            .sum();
    }
}