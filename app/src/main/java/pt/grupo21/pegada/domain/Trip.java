package pt.grupo21.pegada.domain;

import java.util.Locale;
import java.util.Objects;

/** Uma deslocação detetada (ou registada) do utilizador. Imutável. */
public final class Trip {

    private final long id;
    private final String origin;
    private final String destination;
    private final TransportMode mode;
    private final double distanceKm;
    private final long startMillis;
    private final int durationMin;

    public Trip(long id, String origin, String destination, TransportMode mode,
                double distanceKm, long startMillis, int durationMin) {
        if (distanceKm < 0) throw new IllegalArgumentException("Distância negativa");
        if (durationMin < 0) throw new IllegalArgumentException("Duração negativa");
        this.id = id;
        this.origin = Objects.requireNonNull(origin);
        this.destination = Objects.requireNonNull(destination);
        this.mode = Objects.requireNonNull(mode);
        this.distanceKm = distanceKm;
        this.startMillis = startMillis;
        this.durationMin = durationMin;
    }

    public long getId() { return id; }
    public String getOrigin() { return origin; }
    public String getDestination() { return destination; }
    public TransportMode getMode() { return mode; }
    public double getDistanceKm() { return distanceKm; }
    public long getStartMillis() { return startMillis; }
    public int getDurationMin() { return durationMin; }

    public long getEndMillis() { return startMillis + durationMin * 60_000L; }

    /** "Casa → Trabalho" */
    public String getRoute() {
        return origin + " → " + destination;
    }

    /** Chave que identifica a rota, para agrupar viagens semelhantes. */
    public String getRouteKey() {
        return routeKey(origin, destination);
    }

    /** A mesma chave para qualquer par origem/destino (usada também pelos desafios). */
    public static String routeKey(String origin, String destination) {
        return origin.trim().toLowerCase(Locale.ROOT) + "|" + destination.trim().toLowerCase(Locale.ROOT);
    }

    public double getEmissionsKg() {
        return EmissionCalculator.emissionsKg(mode, distanceKm);
    }

    public Severity getSeverity() {
        return Severity.ofTrip(getEmissionsKg());
    }

    /** Cópia com outro modo: usada quando o utilizador corrige a deteção. */
    public Trip withMode(TransportMode newMode) {
        return new Trip(id, origin, destination, newMode, distanceKm, startMillis, durationMin);
    }

    public Trip withId(long newId) {
        return new Trip(newId, origin, destination, mode, distanceKm, startMillis, durationMin);
    }
}
