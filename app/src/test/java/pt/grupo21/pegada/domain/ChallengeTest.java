package pt.grupo21.pegada.domain;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;

import org.junit.Test;

public class ChallengeTest {

    private static final long ACCEPTED = 1_800_000_000_000L;

    private Challenge gymByBike() {
        Trip car = new Trip(7, "Trabalho", "Ginásio", TransportMode.CARRO, 6, ACCEPTED - 86_400_000L, 15);
        Alternative alt = SuggestionEngine.bestRealisticAlternative(car);
        assertNotNull(alt);
        return Challenge.from(1, new Suggestion(SuggestionEngine.kindFor(alt.getMode()), car, alt, 1), ACCEPTED);
    }

    @Test
    public void criadoAPartirDaTroca() {
        Challenge c = gymByBike();
        assertEquals("Trabalho → Ginásio", c.getRoute());
        assertEquals(TransportMode.OUTRO, c.getAltMode());
        assertEquals(1.02, c.getSavingKg(), 1e-9);
    }

    @Test
    public void cumpridoComAMesmaRotaDepoisDeAceitarESemEmitirMais() {
        Challenge c = gymByBike();
        Trip bike = new Trip(8, " trabalho ", "GINÁSIO", TransportMode.OUTRO, 6, ACCEPTED + 60_000, 24);
        Trip metro = new Trip(9, "Trabalho", "Ginásio", TransportMode.TRANSPORTE_PUBLICO, 6, ACCEPTED + 60_000, 24);
        Trip before = new Trip(10, "Trabalho", "Ginásio", TransportMode.OUTRO, 6, ACCEPTED - 3_600_000L, 24);
        Trip otherRoute = new Trip(11, "Casa", "Ginásio", TransportMode.OUTRO, 6, ACCEPTED + 60_000, 24);

        assertTrue(c.isCompletedBy(bike));
        assertFalse(c.isCompletedBy(metro));       // 0,36 kg: mais do que a bicicleta
        assertFalse(c.isCompletedBy(before));      // terminou antes de aceitar
        assertFalse(c.isCompletedBy(otherRoute));
        assertEquals(1, Challenge.countDone(Arrays.asList(c), Arrays.asList(metro, bike)));
    }
}
