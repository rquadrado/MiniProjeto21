package pt.grupo21.pegada.domain;

/** Um amigo no ranking, com as emissões que a app dele partilhou. */
public final class Friend {

    private final String name;
    private final double weekKg;
    private final double totalKg;

    public Friend(String name, double weekKg, double totalKg) {
        this.name = name;
        this.weekKg = weekKg;
        this.totalKg = totalKg;
    }

    public String getName() { return name; }
    public double getWeekKg() { return weekKg; }
    public double getTotalKg() { return totalKg; }
}
