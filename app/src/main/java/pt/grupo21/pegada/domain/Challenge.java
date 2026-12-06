package pt.grupo21.pegada.domain;

import java.util.List;

/**
 * Desafio aceite pelo utilizador a partir de uma troca:
 * fazer a rota com a alternativa mais limpa. Fecha o ciclo
 * deteção → sugestão → hábito → conquista.
 */
public final class Challenge {

    /** Margem para arredondamentos ao comparar emissões. */
    static final double TOLERANCE_KG = 0.05;

    private final long id;
    private final String origin;
    private final String destination;
    private final double distanceKm;
    private final TransportMode fromMode;
    private final double fromKg;
    private final TransportMode altMode;
    private final String altDescription;
    private final double altKg;
    private final int altDurationMin;
    private final long acceptedAtMillis;

    public Challenge(long id, String origin, String destination, double distanceKm,
                     TransportMode fromMode, double fromKg, TransportMode altMode, String altDescription,
                     double altKg, int altDurationMin, long acceptedAtMillis) {
        this.id = id;
        this.origin = origin;
        this.destination = destination;
        this.distanceKm = distanceKm;
        this.fromMode = fromMode;
        this.fromKg = fromKg;
        this.altMode = altMode;
        this.altDescription = altDescription;
        this.altKg = altKg;
        this.altDurationMin = altDurationMin;
        this.acceptedAtMillis = acceptedAtMillis;
    }

    /** Cria o desafio a partir de uma troca sugerida. */
    public static Challenge from(long id, Suggestion s, long nowMillis) {
        Trip t = s.getExample();
        Alternative a = s.getAlternative();
        return new Challenge(id, t.getOrigin(), t.getDestination(), t.getDistanceKm(), t.getMode(),
                t.getEmissionsKg(), a.getMode(), a.getDescription(), a.getEmissionsKg(), a.getDurationMin(), nowMillis);
    }

    public long getId() { return id; }
    public String getOrigin() { return origin; }
    public String getDestination() { return destination; }
    public double getDistanceKm() { return distanceKm; }
    public TransportMode getFromMode() { return fromMode; }
    public double getFromKg() { return fromKg; }
    public TransportMode getAltMode() { return altMode; }
    public String getAltDescription() { return altDescription; }
    public double getAltKg() { return altKg; }
    public int getAltDurationMin() { return altDurationMin; }
    public long getAcceptedAtMillis() { return acceptedAtMillis; }

    public String getRoute() {
        return origin + " → " + destination;
    }

    public String getRouteKey() {
        return Trip.routeKey(origin, destination);
    }

    public double getSavingKg() {
        return fromKg - altKg;
    }

    /** A viagem cumpre o desafio: mesma rota, terminada depois de o aceitar e sem emitir mais do que o previsto. */
    public boolean isCompletedBy(Trip trip) {
        return trip.getRouteKey().equals(getRouteKey())
                && trip.getEndMillis() >= acceptedAtMillis
                && trip.getEmissionsKg() <= altKg + TOLERANCE_KG;
    }

    public boolean isDone(List<Trip> trips) {
        for (Trip t : trips) if (isCompletedBy(t)) return true;
        return false;
    }

    /** Quantos desafios da lista já foram cumpridos. */
    public static int countDone(List<Challenge> challenges, List<Trip> trips) {
        int n = 0;
        for (Challenge c : challenges) if (c.isDone(trips)) n++;
        return n;
    }
}
