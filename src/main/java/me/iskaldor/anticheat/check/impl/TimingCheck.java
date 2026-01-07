package me.iskaldor.anticheat.check.impl;

import lombok.Getter;
import me.iskaldor.anticheat.check.Check;
import me.iskaldor.anticheat.check.CheckInfo;
import me.iskaldor.anticheat.ping.PingTask;
import me.iskaldor.anticheat.player.PlayerData;
import me.iskaldor.anticheat.util.Constants;

@CheckInfo(name = "Timer")
public class TimingCheck extends Check {
    @Getter
    public static class FlagData {
        private final long timeOver;

        public FlagData(long timeOver) {
            this. timeOver = timeOver;
        }
    }

    private long clientTimePassed; // Amount of time has passed according to client
    private long pingTimePassed; // Amount of time has passed according to server synchronized with client

    public TimingCheck(PlayerData data) {
        super(data);
    }

    @Override
    public String formatDetails(Object flagData) {
        if (flagData instanceof FlagData) {
            FlagData data = (FlagData) flagData;
            return "Over:  " + data.getTimeOver() + "ms";
        }
        return "";
    }

    @Override
    public void onClientTick() {
        // Lower bound is the last synced timestamp and the maximum amount of ticks the client can lag for
        long maxCatchupTime = Constants.MAX_CATCHUP_TICKS * Constants.TICK_MILLIS;
        long lowerBound = Math.max(this.pingTimePassed - maxCatchupTime, 0L);

        // Upper bound is the current server time minus the time the player has logged in
        long upperBound = this.data.getPlugin().getCurrentServerTime() - this.data.getLoginTime();

        // Every tick increments the client time passed, but the time can not go below the lower bound
        this. clientTimePassed = Math.max(this.clientTimePassed + Constants.TICK_MILLIS, lowerBound);

        // If the client runs faster than our server time
        if (this. clientTimePassed > upperBound) {
            long timeOver = this.clientTimePassed - upperBound; // Time over the upper bound
            this.flag(new FlagData(timeOver));
        }
    }

    @Override
    public void onPingSendEnd() {
        // Server time synchronization with client
        long time = System.currentTimeMillis();
        this.data.getPingTaskScheduler().scheduleTask(
            PingTask.end(() -> this.ping(time))
        );
    }

    public void ping(long time) {
        this.pingTimePassed = time - this.data.getLoginTime();
    }
}