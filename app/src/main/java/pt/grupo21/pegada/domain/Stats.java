package pt.grupo21.pegada.domain;

import java.time.Instant;
import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.EnumMap;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

/** Totais e agregados usados nos ecrãs. */
public final class Stats {

    private Stats() {
    }

    public static LocalDate dayOf(long millis, ZoneId zone) {
        return Instant.ofEpochMilli(millis).atZone(zone).toLocalDate();
    }

    /** Segunda-feira da semana de um dia. */
    public static LocalDate mondayOf(LocalDate day) {
        return day.minusDays(day.getDayOfWeek().getValue() - 1);
    }

    public static double totalKg(List<Trip> trips) {
        double sum = 0;
        for (Trip t : trips) sum += t.getEmissionsKg();
        return sum;
    }

    public static List<Trip> tripsOn(List<Trip> trips, LocalDate day, ZoneId zone) {
        List<Trip> result = new ArrayList<>();
        for (Trip t : trips) {
            if (dayOf(t.getStartMillis(), zone).equals(day)) result.add(t);
        }
        return result;
    }

    /** Viagens entre duas datas, inclusive. */
    public static List<Trip> tripsBetween(List<Trip> trips, LocalDate from, LocalDate to, ZoneId zone) {
        List<Trip> result = new ArrayList<>();
        for (Trip t : trips) {
            LocalDate d = dayOf(t.getStartMillis(), zone);
            if (!d.isBefore(from) && !d.isAfter(to)) result.add(t);
        }
        return result;
    }

    /** kg por modo, com todos os modos presentes (0 quando não há viagens). */
    public static Map<TransportMode, Double> byMode(List<Trip> trips) {
        Map<TransportMode, Double> map = new EnumMap<>(TransportMode.class);
        for (TransportMode m : TransportMode.values()) map.put(m, 0.0);
        for (Trip t : trips) map.put(t.getMode(), map.get(t.getMode()) + t.getEmissionsKg());
        return map;
    }

    /** km por modo, com todos os modos presentes. */
    public static Map<TransportMode, Double> kmByMode(List<Trip> trips) {
        Map<TransportMode, Double> map = new EnumMap<>(TransportMode.class);
        for (TransportMode m : TransportMode.values()) map.put(m, 0.0);
        for (Trip t : trips) map.put(t.getMode(), map.get(t.getMode()) + t.getDistanceKm());
        return map;
    }

    /** km feitos sem emissões (a pé, bicicleta, trotinete). */
    public static double kmWithoutEmissions(List<Trip> trips) {
        double km = 0;
        for (Trip t : trips) if (t.getEmissionsKg() == 0) km += t.getDistanceKm();
        return km;
    }

    /**
     * CO₂ evitado: quanto as viagens feitas sem carro teriam emitido de carro.
     * É a métrica positiva da app ("evitaste X kg").
     */
    public static double avoidedKg(List<Trip> trips) {
        double sum = 0;
        for (Trip t : trips) {
            if (t.getMode() == TransportMode.CARRO) continue;
            sum += EmissionCalculator.emissionsKg(TransportMode.CARRO, t.getDistanceKm()) - t.getEmissionsKg();
        }
        return sum;
    }

    /** Total de cada um dos `days` dias que terminam em `lastDay` (o mais antigo primeiro). */
    public static double[] dailyTotals(List<Trip> trips, LocalDate lastDay, int days, ZoneId zone) {
        double[] totals = new double[days];
        LocalDate first = lastDay.minusDays(days - 1);
        for (Trip t : trips) {
            LocalDate d = dayOf(t.getStartMillis(), zone);
            if (d.isBefore(first) || d.isAfter(lastDay)) continue;
            int index = (int) (d.toEpochDay() - first.toEpochDay());
            totals[index] += t.getEmissionsKg();
        }
        return totals;
    }

    /**
     * Dias seguidos, de hoje para trás (até ao primeiro dia de utilização),
     * com as emissões dentro da meta diária. Se hoje já passou da meta, é 0.
     */
    public static int streakWithinGoal(List<Trip> trips, LocalDate today, LocalDate firstDay,
                                       double dailyGoalKg, ZoneId zone) {
        Map<LocalDate, Double> perDay = new HashMap<>();
        for (Trip t : trips) {
            LocalDate d = dayOf(t.getStartMillis(), zone);
            Double previous = perDay.get(d);
            perDay.put(d, (previous == null ? 0.0 : previous) + t.getEmissionsKg());
        }
        int streak = 0;
        for (LocalDate d = today; !d.isBefore(firstDay); d = d.minusDays(1)) {
            Double kg = perDay.get(d);
            if ((kg == null ? 0.0 : kg) <= dailyGoalKg) streak++;
            else break;
        }
        return streak;
    }

    /**
     * Variação em percentagem do período atual face ao anterior (ex.: -12.0 = menos 12%).
     * Devolve null se o período anterior não tiver emissões.
     */
    public static Double changePercent(double current, double previous) {
        if (previous <= 0) return null;
        return (current - previous) / previous * 100.0;
    }
}
