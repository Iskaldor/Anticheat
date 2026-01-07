package me.iskaldor.anticheat.check;

import com.github.retrooper.packetevents.event.PacketReceiveEvent;
import com.github.retrooper.packetevents.event.PacketSendEvent;
import lombok.RequiredArgsConstructor;
import me.iskaldor.anticheat.check.event.CheckFlagEvent;
import me.iskaldor.anticheat.player.PlayerData;

@CheckInfo
@RequiredArgsConstructor
public abstract class Check {
    protected final PlayerData data;

    public void onPacketReceive(PacketReceiveEvent event) {
    }

    public void onPacketSend(PacketSendEvent event) {
    }

    public void onClientTick() {
    }

    public void onPingSendStart() {
    }

    public void onPingSendEnd() {
    }

    public void onPongReceiveStart() {
    }

    public void onPongReceiveEnd() {
    }

    /**
     * Gets the display name for this check used in violation messages. 
     * Override this to customize the check name in alerts.
     * Defaults to the name from @CheckInfo annotation.
     */
    public String getCheckDisplayName() {
        CheckInfo info = this.getClass().getAnnotation(CheckInfo. class);
        return info != null ? info.name() : "Unknown";
    }

    /**
     * Formats additional details for the violation message.
     * Override this to add custom details based on flag data.
     * @param flagData The data object passed to flag()
     * @return Formatted string with details, or empty string for no details
     */
    public String formatDetails(Object flagData) {
        return ""; // Default:  no additional details
    }

    public <T> void flag(T flagData) {
        CheckType type = CheckType.fromClass(this.getClass());
        String checkName = getCheckDisplayName();
        String details = formatDetails(flagData);
        
        CheckFlagEvent event = new CheckFlagEvent(
            this.data.getPlayer(), 
            type, 
            checkName, 
            details, 
            flagData
        );
        this.data.getPlugin().callEvent(event);
    }
}