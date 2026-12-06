package pt.grupo21.pegada.domain;

/**
 * Decide o modo de transporte a partir dos dados recolhidos do trajeto.
 * Na versão final estes dados vêm da localização e do reconhecimento de atividade;
 * por agora vêm do detetor simulado.
 */
public final class TripClassifier {

    /** Velocidade máxima (km/h) para considerar o trajeto feito a pé. */
    static final double MAX_WALK_KMH = 7.0;
    /** Velocidade máxima (km/h) para bicicleta / trotinete. */
    static final double MAX_BIKE_KMH = 22.0;
    /** A partir deste número de paragens longas considera-se transporte público. */
    static final int MIN_PUBLIC_STOPS = 3;

    private TripClassifier() {
    }

    /**
     * @param distanceKm distância percorrida
     * @param durationMin duração total
     * @param stops      número de paragens com mais de 30 s (estações, paragens de autocarro…)
     * @param stepsDetected se o sensor de passos detetou caminhada durante a maior parte do trajeto
     */
    public static TransportMode classify(double distanceKm, int durationMin, int stops, boolean stepsDetected) {
        if (durationMin <= 0) {
            throw new IllegalArgumentException("Duração tem de ser positiva");
        }
        double speedKmh = distanceKm / (durationMin / 60.0);

        if (stepsDetected && speedKmh <= MAX_WALK_KMH) return TransportMode.A_PE;
        if (speedKmh <= MAX_WALK_KMH) return TransportMode.A_PE;
        if (speedKmh <= MAX_BIKE_KMH && stops < MIN_PUBLIC_STOPS) return TransportMode.OUTRO;
        if (stops >= MIN_PUBLIC_STOPS) return TransportMode.TRANSPORTE_PUBLICO;
        return TransportMode.CARRO;
    }
}
