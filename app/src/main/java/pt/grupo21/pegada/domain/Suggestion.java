package pt.grupo21.pegada.domain;

import java.util.Locale;

/** Uma "troca": substituir uma viagem frequente por uma alternativa mais limpa. */
public final class Suggestion {

    public enum Kind {
        CAMINHADA_CURTA("Caminhada curta"),
        BICICLETA("Bicicleta"),
        COMBINAR_TRANSPORTES("Combinar transportes");

        private final String label;

        Kind(String label) { this.label = label; }

        public String getLabel() { return label; }
    }

    private static final Locale PT = Locale.forLanguageTag("pt-PT");

    private final Kind kind;
    private final Trip example;
    private final Alternative alternative;
    private final int timesDone;

    public Suggestion(Kind kind, Trip example, Alternative alternative, int timesDone) {
        this.kind = kind;
        this.example = example;
        this.alternative = alternative;
        this.timesDone = timesDone;
    }

    public Kind getKind() { return kind; }
    public Trip getExample() { return example; }
    public Alternative getAlternative() { return alternative; }
    public int getTimesDone() { return timesDone; }

    public String getRoute() { return example.getRoute(); }
    public String getRouteKey() { return example.getRouteKey(); }
    public long getExampleTripId() { return example.getId(); }

    public double getSavingPerTripKg() {
        return example.getEmissionsKg() - alternative.getEmissionsKg();
    }

    /** Poupança se a troca tivesse sido feita em todas as vezes que a rota foi feita. */
    public double getTotalSavingKg() {
        return getSavingPerTripKg() * timesDone;
    }

    /** Minutos a mais (positivo) ou a menos (negativo) com a alternativa. */
    public int getExtraMinutes() {
        return alternative.getDurationMin() - example.getDurationMin();
    }

    /** Frase de apoio do cartão. */
    public String getText() {
        String vezes = timesDone == 1 ? "1 vez" : timesDone + " vezes";
        int extra = getExtraMinutes();
        String tempo = extra <= 0
                ? "Demoras o mesmo ou menos."
                : String.format(PT, "Só mais %d min.", extra);
        return String.format(PT, "Fizeste esta rota de %s %s nos últimos 7 dias. %s: cerca de %d min. %s",
                example.getMode().getLabel().toLowerCase(PT), vezes,
                alternative.getDescription(), alternative.getDurationMin(), tempo);
    }
}
