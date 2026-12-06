package pt.grupo21.pegada.domain;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import java.util.Arrays;
import java.util.List;

import org.junit.Test;

public class RankingTest {

    private final List<Friend> friends = Arrays.asList(
            new Friend("Joca", 6.2, 141), new Friend("Jermias", 11.8, 205), new Friend("Quadrado", 16.4, 263));

    @Test
    public void menorPegadaFicaEmPrimeiro() {
        List<RankingEntry> r = Ranking.build(friends, "afonso", 7.3, Ranking.Period.SEMANA);
        assertEquals("Joca", r.get(0).getName());
        assertEquals(2, Ranking.mine(r).getPosition());
        assertEquals(1.1, Ranking.kgToOvertake(r), 1e-9);
        assertEquals("Joca", Ranking.nameAhead(r));
    }

    @Test
    public void quemLideraNaoTemNinguemParaPassar() {
        List<RankingEntry> r = Ranking.build(friends, "afonso", 1.0, Ranking.Period.SEMANA);
        assertEquals(1, Ranking.mine(r).getPosition());
        assertNull(Ranking.kgToOvertake(r));
    }

    @Test
    public void desdeSempreUsaOTotal() {
        List<RankingEntry> r = Ranking.build(friends, "afonso", 150, Ranking.Period.SEMPRE);
        assertEquals(2, Ranking.mine(r).getPosition());
    }
}
