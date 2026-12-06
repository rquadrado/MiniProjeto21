package pt.grupo21.pegada.domain;

import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertTrue;

import java.time.LocalDate;
import java.time.ZoneOffset;
import java.util.Arrays;
import java.util.List;

import org.junit.Test;

public class AchievementsTest {

    private static long at(LocalDate d) {
        return d.atTime(9, 0).toInstant(ZoneOffset.UTC).toEpochMilli();
    }

    @Test
    public void diaSemCarro() {
        LocalDate d = LocalDate.of(2026, 11, 26);
        List<Trip> trips = Arrays.asList(
                new Trip(1, "A", "B", TransportMode.CARRO, 5, at(d), 10),
                new Trip(2, "A", "B", TransportMode.A_PE, 1, at(d.minusDays(1)), 12));
        assertTrue(Achievements.hasCarFreeDay(trips, ZoneOffset.UTC));
        assertTrue(Achievements.hasMode(trips, TransportMode.A_PE));
    }

    @Test
    public void mesSemCarroFalhaComUmaViagemDeCarro() {
        LocalDate d = LocalDate.of(2026, 11, 26);
        List<Trip> trips = Arrays.asList(
                new Trip(1, "A", "B", TransportMode.A_PE, 1, at(d.minusDays(40)), 10),
                new Trip(2, "A", "B", TransportMode.CARRO, 5, at(d.minusDays(3)), 10));
        assertFalse(Achievements.noCarSince(trips, d.minusDays(29), d, ZoneOffset.UTC));
    }
}
