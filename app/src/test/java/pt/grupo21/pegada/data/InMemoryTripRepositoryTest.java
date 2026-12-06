package pt.grupo21.pegada.data;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertFalse;

import java.util.concurrent.atomic.AtomicInteger;

import org.junit.Test;

import pt.grupo21.pegada.data.trips.InMemoryTripRepository;
import pt.grupo21.pegada.domain.TransportMode;
import pt.grupo21.pegada.domain.Trip;

public class InMemoryTripRepositoryTest {

    @Test
    public void adicionarDaIdEAvisaQuemOuve() {
        InMemoryTripRepository repo = new InMemoryTripRepository(0);
        AtomicInteger calls = new AtomicInteger();
        repo.addListener(calls::incrementAndGet);

        Trip a = repo.add(new Trip(0, "Casa", "Café", TransportMode.A_PE, 0.8, 1000, 10));
        Trip b = repo.add(new Trip(0, "Café", "Trabalho", TransportMode.CARRO, 9, 2000, 20));

        assertEquals(1, a.getId());
        assertEquals(2, b.getId());
        assertEquals(2, calls.get());
        assertEquals(b.getId(), repo.getAll().get(0).getId()); // mais recente primeiro
    }

    @Test
    public void corrigirModoAlteraEmissoes() {
        InMemoryTripRepository repo = new InMemoryTripRepository(0);
        Trip t = repo.add(new Trip(0, "Café", "Trabalho", TransportMode.CARRO, 9, 1000, 20));
        repo.updateMode(t.getId(), TransportMode.TRANSPORTE_PUBLICO);
        assertEquals(0.54, repo.get(t.getId()).getEmissionsKg(), 1e-9);
    }

    @Test
    public void dadosDeExemploSoTemViagensPassadas() {
        long now = System.currentTimeMillis();
        InMemoryTripRepository repo = InMemoryTripRepository.withSampleData(now);
        assertFalse(repo.getAll().isEmpty());
        for (Trip t : repo.getAll()) assertFalse(t.getStartMillis() > now);
    }
}
