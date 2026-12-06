package pt.grupo21.pegada.domain;

/** Uma forma alternativa de fazer a mesma rota. */
public final class Alternative {

    private final String description;
    private final TransportMode mode;
    private final int durationMin;
    private final double emissionsKg;

    public Alternative(String description, TransportMode mode, int durationMin, double emissionsKg) {
        this.description = description;
        this.mode = mode;
        this.durationMin = durationMin;
        this.emissionsKg = emissionsKg;
    }

    public String getDescription() { return description; }
    public TransportMode getMode() { return mode; }
    public int getDurationMin() { return durationMin; }
    public double getEmissionsKg() { return emissionsKg; }

    public Severity getSeverity() {
        return Severity.ofTrip(emissionsKg);
    }
}
