package pt.grupo21.pegada.domain;

/**
 * Modos de deslocação que a app reconhece.
 * Os fatores de emissão (g de CO₂ por km) são valores médios aproximados.
 */
public enum TransportMode {
    A_PE("A pé", 0.0),
    OUTRO("Bicicleta / trotinete", 0.0),
    TRANSPORTE_PUBLICO("Transportes públicos", 60.0),
    CARRO("Carro", 170.0);

    private final String label;
    private final double gramsPerKm;

    TransportMode(String label, double gramsPerKm) {
        this.label = label;
        this.gramsPerKm = gramsPerKm;
    }

    public String getLabel() {
        return label;
    }

    public double getGramsPerKm() {
        return gramsPerKm;
    }
}
