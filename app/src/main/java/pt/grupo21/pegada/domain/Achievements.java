package pt.grupo21.pegada.domain;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

/** Regras das conquistas. */
public final class Achievements {

    private Achievements() {
    }

    public static List<Achievement> evaluate(List<Trip> trips, int challengesDone, double weeklyGoalKg,
                                             LocalDate today, LocalDate firstDay, ZoneId zone) {
        List<Achievement> list = new ArrayList<>();
        list.add(new Achievement("Primeiros passos", "Uma viagem a pé",
                hasMode(trips, TransportMode.A_PE)));
        list.add(new Achievement("Dia sem carro", "Um dia inteiro sem carro",
                hasCarFreeDay(trips, zone)));
        list.add(new Achievement("Primeira troca", "1 desafio cumprido",
                challengesDone >= 1));
        list.add(new Achievement("Semana na meta", "7 dias dentro da meta",
                weekWithinGoal(trips, today, firstDay, weeklyGoalKg, zone)));
        list.add(new Achievement("Cinco trocas", "5 desafios cumpridos",
                challengesDone >= 5));
        list.add(new Achievement("Mês sem carro", "30 dias sem carro",
                noCarSince(trips, today.minusDays(29), today, zone)));
        return list;
    }

    public static int countUnlocked(List<Achievement> list) {
        int n = 0;
        for (Achievement a : list) if (a.isUnlocked()) n++;
        return n;
    }

    static boolean hasMode(List<Trip> trips, TransportMode mode) {
        for (Trip t : trips) if (t.getMode() == mode) return true;
        return false;
    }

    /** Há pelo menos um dia com viagens e nenhuma delas de carro. */
    static boolean hasCarFreeDay(List<Trip> trips, ZoneId zone) {
        Set<LocalDate> daysWithTrips = new HashSet<>();
        Set<LocalDate> daysWithCar = new HashSet<>();
        for (Trip t : trips) {
            LocalDate d = Stats.dayOf(t.getStartMillis(), zone);
            daysWithTrips.add(d);
            if (t.getMode() == TransportMode.CARRO) daysWithCar.add(d);
        }
        daysWithTrips.removeAll(daysWithCar);
        return !daysWithTrips.isEmpty();
    }

    /** Os últimos 7 dias completos de utilização ficaram dentro da meta semanal. */
    static boolean weekWithinGoal(List<Trip> trips, LocalDate today, LocalDate firstDay,
                                  double weeklyGoalKg, ZoneId zone) {
        LocalDate from = today.minusDays(6);
        if (firstDay.isAfter(from)) return false;
        return Stats.totalKg(Stats.tripsBetween(trips, from, today, zone)) <= weeklyGoalKg;
    }

    /** Nenhuma viagem de carro no período, e o utilizador já usa a app desde o início do período. */
    static boolean noCarSince(List<Trip> trips, LocalDate from, LocalDate to, ZoneId zone) {
        boolean usedBefore = false;
        for (Trip t : trips) {
            LocalDate d = Stats.dayOf(t.getStartMillis(), zone);
            if (!d.isAfter(from)) usedBefore = true;
            if (!d.isBefore(from) && !d.isAfter(to) && t.getMode() == TransportMode.CARRO) return false;
        }
        return usedBefore;
    }
}
