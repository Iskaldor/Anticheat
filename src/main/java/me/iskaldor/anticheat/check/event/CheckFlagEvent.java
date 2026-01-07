package me.iskaldor.anticheat.check.event;

import lombok.Getter;
import me.iskaldor.anticheat.check.CheckType;

import org.bukkit. entity.Player;
import org. bukkit.event.Event;
import org.bukkit.event. HandlerList;

@Getter
public class CheckFlagEvent extends Event {
    private static final HandlerList HANDLER_LIST = new HandlerList();

    private final Player player;
    private final CheckType type;
    private final String checkName;
    private final String details;
    private final Object data;

    public CheckFlagEvent(Player player, CheckType type, String checkName, String details, Object data) {
        super(true);
        this.player = player;
        this.type = type;
        this.checkName = checkName;
        this.details = details;
        this.data = data;
    }

    @SuppressWarnings("unchecked")
    public <T> T getData() {
        return (T) this.data;
    }

    public static HandlerList getHandlerList() {
        return CheckFlagEvent. HANDLER_LIST;
    }

    @Override
    public HandlerList getHandlers() {
        return CheckFlagEvent.HANDLER_LIST;
    }
}