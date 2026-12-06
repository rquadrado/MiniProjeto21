package pt.grupo21.pegada.domain;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * Gera alternativas e sugestões para reduzir emissões em rotas semelhantes.
 * As velocidades médias são aproximadas; na versão final viriam de um serviço de rotas.
 */
public final class SuggestionEngine {

    static final double WALK_KMH = 5.0;
    static final double BIKE_KMH = 15.0;
    static final double PUBLIC_KMH = 22.0;
    /** Tempo médio de espera / ligação a pé num percurso de transportes. */
    static final int PUBLIC_EXTRA_MIN = 8;

    static final double MAX_WALK_KM = 2.0;
    static final double MAX_BIKE_KM = 8.0;
    static final double MIN_PUBLIC_KM = 1.0;

    /** Uma sugestão só é feita se não demorar mais do que isto × a duração original (+10 min). */
    static final double MAX_TIME_FACTOR = 1.6;
    /** Poupança mínima (kg) para valer a pena sugerir. */
    static final double MIN_SAVING_KG = 0.1;

    private SuggestionEngine() {
    }

    /** Alternativas mais limpas do que a viagem feita, da menos poluente para a mais poluente. */
    public static List<Alternative> alternativesFor(Trip trip) {
        List<Alternative> result = new ArrayList<>();
        double km = trip.getDistanceKm();
        double current = trip.getEmissionsKg();

        if (km <= MAX_WALK_KM && trip.getMode() != TransportMode.A_PE) {
            result.add(new Alternative("A pé", TransportMode.A_PE, minutes(km, WALK_KMH, 0),
                    EmissionCalculator.emissionsKg(TransportMode.A_PE, km)));
        }
        if (km <= MAX_BIKE_KM && trip.getMode() != TransportMode.OUTRO && trip.getMode() != TransportMode.A_PE) {
            result.add(new Alternative("Bicicleta", TransportMode.OUTRO, minutes(km, BIKE_KMH, 0),
                    EmissionCalculator.emissionsKg(TransportMode.OUTRO, km)));
        }
        if (km >= MIN_PUBLIC_KM && trip.getMode() == TransportMode.CARRO) {
            result.add(new Alternative("Transportes públicos + a pé", TransportMode.TRANSPORTE_PUBLICO,
                    minutes(km, PUBLIC_KMH, PUBLIC_EXTRA_MIN),
                    EmissionCalculator.emissionsKg(TransportMode.TRANSPORTE_PUBLICO, km)));
        }

        result.removeIf(a -> a.getEmissionsKg() >= current);
        // Com as mesmas emissões, prefere caminhar (não precisa de bicicleta) e só depois o mais rápido.
        result.sort(Comparator.comparingDouble(Alternative::getEmissionsKg)
                .thenComparingInt(a -> a.getMode().ordinal())
                .thenComparingInt(Alternative::getDurationMin));
        return result;
    }

    /** A melhor alternativa realista (que não demora demasiado), ou null se não houver. */
    public static Alternative bestRealisticAlternative(Trip trip) {
        double maxMinutes = trip.getDurationMin() * MAX_TIME_FACTOR + 10;
        for (Alternative a : alternativesFor(trip)) {
            boolean worthIt = trip.getEmissionsKg() - a.getEmissionsKg() >= MIN_SAVING_KG;
            if (worthIt && a.getDurationMin() <= maxMinutes) {
                return a;
            }
        }
        return null;
    }

    /** Uma sugestão por rota, ordenadas pela poupança total. */
    public static List<Suggestion> suggestionsFor(List<Trip> trips) {
        Map<String, List<Trip>> byRoute = new LinkedHashMap<>();
        for (Trip t : trips) {
            byRoute.computeIfAbsent(t.getRouteKey(), k -> new ArrayList<>()).add(t);
        }

        List<Suggestion> result = new ArrayList<>();
        for (List<Trip> sameRoute : byRoute.values()) {
            Trip worst = sameRoute.get(0);
            for (Trip t : sameRoute) {
                if (t.getEmissionsKg() > worst.getEmissionsKg()) worst = t;
            }
            Alternative alt = bestRealisticAlternative(worst);
            if (alt == null) continue;

            int times = 0;
            for (Trip t : sameRoute) {
                if (t.getMode() == worst.getMode()) times++;
            }
            result.add(new Suggestion(kindFor(alt.getMode()), worst, alt, times));
        }
        result.sort((a, b) -> Double.compare(b.getTotalSavingKg(), a.getTotalSavingKg()));
        return result;
    }

    public static Suggestion.Kind kindFor(TransportMode mode) {
        switch (mode) {
            case A_PE: return Suggestion.Kind.CAMINHADA_CURTA;
            case OUTRO: return Suggestion.Kind.BICICLETA;
            default: return Suggestion.Kind.COMBINAR_TRANSPORTES;
        }
    }

    private static int minutes(double km, double kmh, int extra) {
        return (int) Math.round(km / kmh * 60.0) + extra;
    }
}
