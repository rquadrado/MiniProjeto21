package pt.grupo21.pegada.ui.today;

import java.util.List;

import pt.grupo21.pegada.domain.Severity;
import pt.grupo21.pegada.domain.Suggestion;
import pt.grupo21.pegada.domain.Trip;

/** Tudo o que o ecrã Hoje precisa de desenhar. */
public final class TodayState {

    public final long nowMillis;
    public final String userName;
    public final double dayKg;
    public final double dailyGoalKg;
    public final double weekKg;
    public final double weeklyGoalKg;
    /** CO₂ de hoje a dividir pela meta diária (1 = meta atingida). */
    public final float goalFraction;
    public final Severity daySeverity;
    public final boolean overGoal;
    public final int streakDays;
    /** Viagens de hoje, da manhã para a noite. */
    public final List<Trip> trips;
    /** A troca do dia, ou null. */
    public final Suggestion trade;
    public final boolean tradeAccepted;
    public final boolean detectionOn;

    public TodayState(long nowMillis, String userName, double dayKg, double dailyGoalKg, double weekKg,
                      double weeklyGoalKg, float goalFraction, Severity daySeverity, boolean overGoal,
                      int streakDays, List<Trip> trips, Suggestion trade, boolean tradeAccepted,
                      boolean detectionOn) {
        this.nowMillis = nowMillis;
        this.userName = userName;
        this.dayKg = dayKg;
        this.dailyGoalKg = dailyGoalKg;
        this.weekKg = weekKg;
        this.weeklyGoalKg = weeklyGoalKg;
        this.goalFraction = goalFraction;
        this.daySeverity = daySeverity;
        this.overGoal = overGoal;
        this.streakDays = streakDays;
        this.trips = trips;
        this.trade = trade;
        this.tradeAccepted = tradeAccepted;
        this.detectionOn = detectionOn;
    }
}
