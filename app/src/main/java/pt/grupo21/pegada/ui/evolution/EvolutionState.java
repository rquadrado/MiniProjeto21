package pt.grupo21.pegada.ui.evolution;

import java.util.Map;

import pt.grupo21.pegada.domain.TransportMode;

public final class EvolutionState {

    public enum Period { SEMANA, MES, TOTAL }

    public final Period period;
    public final double emittedKg;
    public final double avoidedKg;
    public final double kmClean;
    public final long firstUseMillis;
    /** Variação face ao período anterior, em %, ou null se não houver comparação. */
    public final Double changePercent;
    public final double[] chartValues;
    public final String[] chartLabels;
    public final double chartGoal;
    public final int todayIndex;
    public final int futureFrom;
    public final boolean chartPerWeek;
    public final double periodKg;
    public final double weeklyGoalKg;
    public final Map<TransportMode, Double> kgByMode;
    public final Map<TransportMode, Double> kmByMode;

    public EvolutionState(Period period, double emittedKg, double avoidedKg, double kmClean, long firstUseMillis,
                          Double changePercent, double[] chartValues, String[] chartLabels, double chartGoal,
                          int todayIndex, int futureFrom, boolean chartPerWeek, double periodKg,
                          double weeklyGoalKg, Map<TransportMode, Double> kgByMode,
                          Map<TransportMode, Double> kmByMode) {
        this.period = period;
        this.emittedKg = emittedKg;
        this.avoidedKg = avoidedKg;
        this.kmClean = kmClean;
        this.firstUseMillis = firstUseMillis;
        this.changePercent = changePercent;
        this.chartValues = chartValues;
        this.chartLabels = chartLabels;
        this.chartGoal = chartGoal;
        this.todayIndex = todayIndex;
        this.futureFrom = futureFrom;
        this.chartPerWeek = chartPerWeek;
        this.periodKg = periodKg;
        this.weeklyGoalKg = weeklyGoalKg;
        this.kgByMode = kgByMode;
        this.kmByMode = kmByMode;
    }
}
