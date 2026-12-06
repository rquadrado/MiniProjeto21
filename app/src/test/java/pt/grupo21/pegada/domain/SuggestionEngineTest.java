package pt.grupo21.pegada.domain;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNotNull;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertTrue;

import java.util.Arrays;
import java.util.List;

import org.junit.Test;

public class SuggestionEngineTest {

    private static Trip trip(long id, String from, String to, TransportMode m, double km, int min) {
        return new Trip(id, from, to, m, km, 1_700_000_000_000L + id, min);
    }

    @Test
    public void viagemAPeNaoTemAlternativasMaisLimpas() {
        assertTrue(SuggestionEngine.alternativesFor(trip(1, "Casa", "Café", TransportMode.A_PE, 0.8, 10)).isEmpty());
    }

    @Test
    public void carroCurtoSugereCaminhada() {
        Alternative a = SuggestionEngine.bestRealisticAlternative(
                trip(1, "Casa", "Supermercado", TransportMode.CARRO, 1.2, 5));
        assertNotNull(a);
        assertEquals(TransportMode.A_PE, a.getMode());
    }

    @Test
    public void carroLongoSugereTransportes() {
        Alternative a = SuggestionEngine.bestRealisticAlternative(
                trip(1, "Trabalho", "Ginásio", TransportMode.CARRO, 14, 25));
        assertNotNull(a);
        assertEquals(TransportMode.TRANSPORTE_PUBLICO, a.getMode());
    }

    @Test
    public void naoSugereQuandoDemoraDemasiado() {
        // 30 km de carro em 15 min: transportes demorariam ~90 min, mais do que 1,6×15+10.
        assertNull(SuggestionEngine.bestRealisticAlternative(
                trip(1, "A", "B", TransportMode.CARRO, 30, 15)));
    }

    @Test
    public void agrupaPorRotaEOrdenaPelaPoupancaTotal() {
        List<Trip> trips = Arrays.asList(
                trip(1, "Casa", "Supermercado", TransportMode.CARRO, 1.2, 5),
                trip(2, "Trabalho", "Ginásio", TransportMode.CARRO, 14, 25),
                trip(3, "Trabalho", "Ginásio", TransportMode.CARRO, 14, 25),
                trip(4, "Casa", "Café", TransportMode.A_PE, 0.8, 10));
        List<Suggestion> s = SuggestionEngine.suggestionsFor(trips);
        assertEquals(2, s.size());
        assertEquals("Trabalho → Ginásio", s.get(0).getRoute());
        assertEquals(2, s.get(0).getTimesDone());
        assertEquals(Suggestion.Kind.COMBINAR_TRANSPORTES, s.get(0).getKind());
        assertEquals(Suggestion.Kind.CAMINHADA_CURTA, s.get(1).getKind());
    }
}
