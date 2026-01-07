package me.iskaldor.anticheat;

import java.util. LinkedHashMap;
import java. util.Map;
import java. util.Optional;

import org. bukkit.entity.Player;
import org.bukkit.event. Event;
import org.bukkit.event.EventHandler;
import org.bukkit.event. Listener;
import org.bukkit.event.player.PlayerJoinEvent;
import org.bukkit.event.player.PlayerLoginEvent;
import org.bukkit. event.player.PlayerQuitEvent;
import org.bukkit. plugin.PluginManager;
import org.bukkit.plugin. java.JavaPlugin;

import com.github.retrooper.packetevents.PacketEvents;
import com.github.retrooper. packetevents.event.PacketListener;
import com.github.retrooper.packetevents.event.PacketListenerPriority;
import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import com.github.retrooper.packetevents.event.PacketSendEvent;

import dev.thomazz.pledge.Pledge;
import dev. thomazz.pledge.pinger.ClientPinger;
import dev.thomazz.pledge.pinger.ClientPingerListener;
import io.github.retrooper.packetevents.factory. spigot.SpigotPacketEventsBuilder;
import lombok.Getter;
import me. iskaldor.anticheat. player.PlayerData;
import me.iskaldor.anticheat.util.PluginLoggerFactory;
import me.iskaldor.anticheat.violation.ViolationManager;

@Getter
public class Anticheat extends JavaPlugin implements PacketListener, ClientPingerListener, Listener {

    private final Map<Player, PlayerData> playerDataMap = new LinkedHashMap<>();
    private Pledge pledge;
    private ViolationManager violationManager;

    @Override
    public void onLoad() {
        // Set up packet events
        PacketEvents.setAPI(SpigotPacketEventsBuilder.build(this));
        PacketEvents.getAPI().getSettings().reEncodeByDefault(false);
        PacketEvents.getAPI().load();

        // Set up logger utility
        PluginLoggerFactory.init(this);
    }

    @Override
    public void onEnable() {
        // Set up pledge
        this.pledge = Pledge.getOrCreate(this);
        ClientPinger pinger = this.pledge.createPinger(-1, -400); // Range doesn't matter here
        pinger.attach(this);

        // Register packet listeners
        PacketEvents.getAPI().getEventManager().registerListener(this, PacketListenerPriority.HIGHEST);
        PacketEvents.getAPI().init();

        // Initialize violation manager
        this.violationManager = new ViolationManager();

        // Register listeners
        PluginManager pluginManager = this.getServer().getPluginManager();
        pluginManager.registerEvents(this, this);
        pluginManager.registerEvents(this.violationManager, this);
    }

    @Override
    public void onDisable() {
        PacketEvents.getAPI().terminate();
    }

    @EventHandler
    public void onLogin(PlayerLoginEvent event) {
        Player player = event.getPlayer();
        this.playerDataMap.put(player, new PlayerData(this, player));
    }

    @EventHandler
    public void onJoin(PlayerJoinEvent event) {
        this.getPlayerData(event.getPlayer()).orElseThrow(IllegalStateException::new).join();
    }

    @EventHandler
    public void onQuit(PlayerQuitEvent event) {
        Player player = event.getPlayer();
        
        // Reset violations when player quits
        if (this.violationManager != null) {
            this.violationManager.resetViolations(player.getUniqueId());
        }
        
        this. playerDataMap.remove(player);
    }

    @Override
    public void onPingSendStart(Player player, int id) {
        this.getPlayerData(player).ifPresent(PlayerData::onPingSendStart);
    }

    @Override
    public void onPingSendEnd(Player player, int id) {
        this.getPlayerData(player).ifPresent(PlayerData:: onPingSendEnd);
    }

    @Override
    public void onPongReceiveStart(Player player, int id) {
        this.getPlayerData(player).ifPresent(PlayerData:: onPongReceiveStart);
    }

    @Override
    public void onPongReceiveEnd(Player player, int id) {
        this.getPlayerData(player).ifPresent(PlayerData::onPongReceiveEnd);
    }

    @Override
    public void onPacketReceive(PacketReceiveEvent event) {
        Player player = (Player) event.getPlayer();
        this.getPlayerData(player).ifPresent(data -> data. handlePacketReceive(event));
    }

    @Override
    public void onPacketSend(PacketSendEvent event) {
        Player player = (Player) event.getPlayer();
        this.getPlayerData(player).ifPresent(data -> data. handlePacketSend(event));
    }

    public Optional<PlayerData> getPlayerData(Player player) {
        return Optional. ofNullable(this.playerDataMap.get(player));
    }

    public void callEvent(Event event) {
        this.getServer().getPluginManager().callEvent(event);
    }

    public long getCurrentServerTime() {
        return System.currentTimeMillis(); // Same as current system time
    }
}