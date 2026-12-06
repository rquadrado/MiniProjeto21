package pt.grupo21.pegada.domain;

/**
 * Nível de severidade das emissões: é o que define a cor no gradiente
 * (verde para opções limpas, tons quentes para emissões altas).
 */
public enum Severity {
    LIMPO("Limpo"),
    BAIXO("Baixo"),
    MODERADO("Moderado"),
    ALTO("Alto");

    /** Limites por viagem, em kg de CO₂. */
    static final double TRIP_LIMPO = 0.05, TRIP_BAIXO = 1.0, TRIP_MODERADO = 2.0;
    /** Limites por dia, em kg de CO₂. */
    static final double DAY_LIMPO = 0.5, DAY_BAIXO = 2.0, DAY_MODERADO = 4.0;

    /** Limites por dia em fração da meta diária: <25% limpo, <75% baixo, até 100% moderado. */
    static final double GOAL_LIMPO = 0.25, GOAL_BAIXO = 0.75, GOAL_MODERADO = 1.0;

    /** Valores que correspondem ao fim da barra de gradiente. */
    public static final double TRIP_SCALE_MAX = 3.0;
    public static final double DAY_SCALE_MAX = 6.0;

    private final String label;

    Severity(String label) {
        this.label = label;
    }

    public String getLabel() {
        return label;
    }

    public static Severity ofTrip(double kg) {
        return classify(kg, TRIP_LIMPO, TRIP_BAIXO, TRIP_MODERADO);
    }

    public static Severity ofDay(double kg) {
        return classify(kg, DAY_LIMPO, DAY_BAIXO, DAY_MODERADO);
    }

    /** Severidade de um dia em relação à meta diária do utilizador. */
    public static Severity ofDayWithGoal(double kg, double dailyGoalKg) {
        if (dailyGoalKg <= 0) return ofDay(kg);
        double ratio = kg / dailyGoalKg;
        if (ratio < GOAL_LIMPO) return LIMPO;
        if (ratio < GOAL_BAIXO) return BAIXO;
        if (ratio <= GOAL_MODERADO) return MODERADO;
        return ALTO;
    }

    /** Posição (0 a 1) de um valor na barra de gradiente. */
    public static float position(double kg, double scaleMax) {
        if (kg <= 0) return 0f;
        return (float) Math.min(1.0, kg / scaleMax);
    }

    private static Severity classify(double kg, double limpo, double baixo, double moderado) {
        if (kg < limpo) return LIMPO;
        if (kg < baixo) return BAIXO;
        if (kg < moderado) return MODERADO;
        return ALTO;
    }
}
