package pt.grupo21.pegada.domain;

/** Uma linha do ranking: posição, nome e kg de CO₂ no período. */
public final class RankingEntry {

    private final int position;
    private final String name;
    private final double kg;
    private final boolean me;

    public RankingEntry(int position, String name, double kg, boolean me) {
        this.position = position;
        this.name = name;
        this.kg = kg;
        this.me = me;
    }

    public int getPosition() { return position; }
    public String getName() { return name; }
    public double getKg() { return kg; }
    public boolean isMe() { return me; }
}
