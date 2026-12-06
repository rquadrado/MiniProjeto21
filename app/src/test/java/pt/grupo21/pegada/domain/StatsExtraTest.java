package pt.grupo21.pegada.domain;

import static org.junit.Assert.assertEquals;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Arrays;
import java.util.List;

import org.junit.Test;

public class StatsExtraTest {

    private static long at(LocalDate d, int hour) {
        return d.atTime(hour, 0).toInstant(ZoneOffset.UTC).toEpochMilli();
    }

    @Test
    public void co2EvitadoContaSoViagensSemCarro() {
        LocalDate d = LocalDate.of(2026, 11, 26);
        List<Trip> trips = Arrays.asList(
                new Trip(1, "A", "B", TransportMode.A_PE, 2, at(d, 9), 25),                 // evita 0,34
                new Trip(2, "B", "C", TransportMode.TRANSPORTE_PUBLICO, 10, at(d, 10), 30), // evita 1,7 - 0,6 = 1,1
                new Trip(3, "C", "D", TransportMode.CARRO, 10, at(d, 18), 20));             // não evita nada
        assertEquals(0.34 + 1.1, Stats.avoidedKg(trips), 1e-9);
        assertEquals(2.0, Stats.kmWithoutEmissions(trips), 1e-9);
    }

    @Test
    public void sequenciaParaNoPrimeiroDiaAcimaDaMeta() {
        LocalDate today = LocalDate.of(2026, 11, 26);
        List<Trip> trips = Arrays.asList(
                new Trip(1, "A", "B", TransportMode.CARRO, 20, at(today.minusDays(3), 9), 30), // 3,4 kg: acima
                new Trip(2, "A", "B", TransportMode.CARRO, 5, at(today.minusDays(2), 9), 10),  // 0,85 kg
                new Trip(3, "A", "B", TransportMode.A_PE, 1, at(today.minusDays(1), 9), 12),
                new Trip(4, "A", "B", TransportMode.TRANSPORTE_PUBLICO, 9, at(today, 9), 30));
        // hoje, ontem e anteontem dentro de 2 kg; há 3 dias passou
        assertEquals(3, Stats.streakWithinGoal(trips, today, today.minusDays(10), 2.0, ZoneOffset.UTC));
        // não conta dias antes do primeiro dia de utilização
        assertEquals(2, Stats.streakWithinGoal(trips, today, today.minusDays(1), 2.0, ZoneOffset.UTC));
    }

    @Test
    public void segundaFeiraDaSemana() {
        assertEquals(LocalDate.of(2026, 11, 23), Stats.mondayOf(LocalDate.of(2026, 11, 26)));
        assertEquals(LocalDate.of(2026, 11, 23), Stats.mondayOf(LocalDate.of(2026, 11, 23)));
        assertEquals(LocalDate.of(2026, 11, 23), Stats.mondayOf(LocalDate.of(2026, 11, 29)));
    }
}
