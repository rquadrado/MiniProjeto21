package pt.grupo21.pegada.data;

import static org.junit.Assert.assertEquals;
import static org.junit.Assert.assertNull;
import static org.junit.Assert.assertSame;

import java.util.concurrent.atomic.AtomicInteger;

import org.junit.Test;

import pt.grupo21.pegada.data.challenges.InMemoryChallengeRepository;
import pt.grupo21.pegada.data.settings.InMemorySettingsRepository;
import pt.grupo21.pegada.domain.Alternative;
import pt.grupo21.pegada.domain.Challenge;
import pt.grupo21.pegada.domain.Suggestion;
import pt.grupo21.pegada.domain.SuggestionEngine;
import pt.grupo21.pegada.domain.TransportMode;
import pt.grupo21.pegada.domain.Trip;

public class ChallengeAndSettingsRepositoryTest {

    private static Suggestion suggestion(String from, String to) {
        Trip car = new Trip(1, from, to, TransportMode.CARRO, 6, 1000, 15);
        Alternative alt = SuggestionEngine.bestRealisticAlternative(car);
        return new Suggestion(SuggestionEngine.kindFor(alt.getMode()), car, alt, 2);
    }

    @Test
    public void aceitarDuasVezesAMesmaRotaNaoDuplica() {
        InMemoryChallengeRepository repo = new InMemoryChallengeRepository();
        AtomicInteger calls = new AtomicInteger();
        repo.addListener(calls::incrementAndGet);

        Challenge a = repo.accept(suggestion("Trabalho", "Ginásio"), 5000);
        Challenge b = repo.accept(suggestion("trabalho", "ginásio"), 6000);
        repo.accept(suggestion("Casa", "Parque"), 7000);

        assertSame(a, b);
        assertEquals(2, repo.getAll().size());
        assertEquals("Casa → Parque", repo.getAll().get(0).getRoute()); // mais recente primeiro
        assertEquals(2, calls.get());

        repo.remove(a.getId());
        assertNull(repo.findByRoute(a.getRouteKey()));
        assertEquals(3, calls.get());
    }

    @Test
    public void metaSemanalFicaDentroDosLimites() {
        InMemorySettingsRepository settings = new InMemorySettingsRepository();
        AtomicInteger calls = new AtomicInteger();
        settings.addListener(calls::incrementAndGet);

        assertEquals(InMemorySettingsRepository.DEFAULT_WEEKLY_GOAL_KG, settings.getWeeklyGoalKg(), 0.0);
        settings.setWeeklyGoalKg(1);
        assertEquals(InMemorySettingsRepository.MIN_WEEKLY_GOAL_KG, settings.getWeeklyGoalKg(), 0.0);
        settings.setWeeklyGoalKg(500);
        assertEquals(InMemorySettingsRepository.MAX_WEEKLY_GOAL_KG, settings.getWeeklyGoalKg(), 0.0);
        settings.setWeeklyGoalKg(500); // sem mudança, sem aviso
        assertEquals(2, calls.get());
    }
}
