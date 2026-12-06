package pt.grupo21.pegada.ui.friends;

import java.util.List;

import pt.grupo21.pegada.domain.Achievement;
import pt.grupo21.pegada.domain.Ranking;
import pt.grupo21.pegada.domain.RankingEntry;
import pt.grupo21.pegada.domain.Severity;

public final class FriendsState {

    public final Ranking.Period period;
    public final List<RankingEntry> ranking;
    /** Meta do período, para a cor de cada pessoa no ranking. */
    public final double periodGoalKg;
    public final int myPosition;
    /** kg a reduzir para passar quem está à frente, ou null se já for 1.º. */
    public final Double kgToOvertake;
    public final String nameAhead;
    public final int daysLeft;
    public final int streakDays;
    /** Severidade dos últimos 7 dias (o mais antigo primeiro); null antes do primeiro dia de uso. */
    public final Severity[] lastDays;
    public final String[] lastDayLetters;
    public final List<Achievement> achievements;
    public final int unlocked;

    public FriendsState(Ranking.Period period, List<RankingEntry> ranking, double periodGoalKg, int myPosition,
                        Double kgToOvertake, String nameAhead, int daysLeft, int streakDays,
                        Severity[] lastDays, String[] lastDayLetters, List<Achievement> achievements,
                        int unlocked) {
        this.period = period;
        this.ranking = ranking;
        this.periodGoalKg = periodGoalKg;
        this.myPosition = myPosition;
        this.kgToOvertake = kgToOvertake;
        this.nameAhead = nameAhead;
        this.daysLeft = daysLeft;
        this.streakDays = streakDays;
        this.lastDays = lastDays;
        this.lastDayLetters = lastDayLetters;
        this.achievements = achievements;
        this.unlocked = unlocked;
    }
}
