package pt.grupo21.pegada.domain;

/** Calcula as emissões de CO₂ de uma deslocação. */
public final class EmissionCalculator {

    private EmissionCalculator() {
    }

    /** Emissões em kg de CO₂ para uma distância (km) feita num modo de transporte. */
    public static double emissionsKg(TransportMode mode, double distanceKm) {
        if (mode == null) {
            throw new IllegalArgumentException("Modo de transporte em falta");
        }
        if (distanceKm < 0) {
            throw new IllegalArgumentException("Distância negativa");
        }
        return mode.getGramsPerKm() * distanceKm / 1000.0;
    }
}
