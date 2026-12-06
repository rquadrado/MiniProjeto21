package pt.grupo21.pegada.domain;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.List;

/** Gamificação: quem tem a menor pegada ganha. */
public final class Ranking {

    public enum Period { SEMANA, SEMPRE }

    private Ranking() {
    }

    /** Ranking por ordem crescente de emissões (menor pegada primeiro). */
    public static List<RankingEntry> build(List<Friend> friends, String myName, double myKg, Period period) {
        List<RankingEntry> unsorted = new ArrayList<>();
        unsorted.add(new RankingEntry(0, myName, myKg, true));
        for (Friend f : friends) {
            double kg = period == Period.SEMANA ? f.getWeekKg() : f.getTotalKg();
            unsorted.add(new RankingEntry(0, f.getName(), kg, false));
        }
        unsorted.sort(Comparator.comparingDouble(RankingEntry::getKg));

        List<RankingEntry> result = new ArrayList<>();
        for (int i = 0; i < unsorted.size(); i++) {
            RankingEntry e = unsorted.get(i);
            result.add(new RankingEntry(i + 1, e.getName(), e.getKg(), e.isMe()));
        }
        return result;
    }

    /** A entrada do utilizador no ranking. */
    public static RankingEntry mine(List<RankingEntry> ranking) {
        for (RankingEntry e : ranking) if (e.isMe()) return e;
        throw new IllegalStateException("O utilizador não está no ranking");
    }

    /**
     * Quantos kg o utilizador tem de reduzir para passar quem está logo à frente,
     * ou null se já estiver em 1.º lugar.
     */
    public static Double kgToOvertake(List<RankingEntry> ranking) {
        RankingEntry me = mine(ranking);
        if (me.getPosition() == 1) return null;
        RankingEntry ahead = ranking.get(me.getPosition() - 2);
        return me.getKg() - ahead.getKg();
    }

    public static String nameAhead(List<RankingEntry> ranking) {
        RankingEntry me = mine(ranking);
        if (me.getPosition() == 1) return null;
        return ranking.get(me.getPosition() - 2).getName();
    }
}
