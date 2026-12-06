package pt.grupo21.pegada.domain;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.ZoneOffset;
import java.util.Arrays;
import java.util.List;
import java.util.Map;

import org.junit.Test;

public class StatsTest {

    private static final ZoneId UTC = ZoneOffset.UTC;

    private static long at(LocalDate d, int hour) {
        return d.atTime(hour, 0).toInstant(ZoneOffset.UTC).toEpochMilli();
    }

    @Test
    public void totaisPorDiaEPorModo() {
        LocalDate today = LocalDate.of(2026, 11, 26);
        List<Trip> trips = Arrays.asList(
                new Trip(1, "A", "B", TransportMode.CARRO, 10, at(today, 9), 20),
                new Trip(2, "B", "C", TransportMode.TRANSPORTE_PUBLICO, 10, at(today, 18), 30),
                new Trip(3, "A", "B", TransportMode.CARRO, 10, at(today.minusDays(1), 9), 20));

        double[] days = Stats.dailyTotals(trips, today, 3, UTC);
        assertEquals(0.0, days[0], 1e-9);
        assertEquals(1.7, days[1], 1e-9);
        assertEquals(2.3, days[2], 1e-9);

        List<Trip> hoje = Stats.tripsOn(trips, today, UTC);
        assertEquals(2, hoje.size());
        Map<TransportMode, Double> byMode = Stats.byMode(hoje);
        assertEquals(1.7, byMode.get(TransportMode.CARRO), 1e-9);
        assertEquals(0.0, byMode.get(TransportMode.A_PE), 0.0);
    }

    @Test
    public void variacaoPercentual() {
        assertEquals(-12.0, Stats.changePercent(88, 100), 1e-9);
        assertNull(Stats.changePercent(5, 0));
    }
}
