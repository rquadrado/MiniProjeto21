package pt.grupo21.pegada.ui.suggestions;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

import pt.grupo21.pegada.AppContainer;
import pt.grupo21.pegada.PegadaApp;
import pt.grupo21.pegada.data.challenges.ChallengeRepository;
import pt.grupo21.pegada.data.settings.SettingsRepository;
import pt.grupo21.pegada.data.trips.TripRepository;
import pt.grupo21.pegada.domain.Challenge;
import pt.grupo21.pegada.domain.Stats;
import pt.grupo21.pegada.domain.Suggestion;
import pt.grupo21.pegada.domain.SuggestionEngine;
import pt.grupo21.pegada.domain.Trip;
import pt.grupo21.pegada.ui.common.MainThread;

/** Trocas sugeridas para as rotas dos últimos 7 dias e os desafios já aceites. */
public class SuggestionsViewModel extends ViewModel {

    public static final class ChallengeItem {
        public final Challenge challenge;
        public final boolean done;

        ChallengeItem(Challenge challenge, boolean done) {
            this.challenge = challenge;
            this.done = done;
        }
    }

    public static final class State {
        public final List<Suggestion> suggestions;
        public final List<ChallengeItem> challenges;
        /** Poupança por semana se todas as trocas sugeridas forem feitas. */
        public final double weeklySavingKg;
        public final double weeklyGoalKg;

        State(List<Suggestion> suggestions, List<ChallengeItem> challenges, double weeklySavingKg,
              double weeklyGoalKg) {
            this.suggestions = suggestions;
            this.challenges = challenges;
            this.weeklySavingKg = weeklySavingKg;
            this.weeklyGoalKg = weeklyGoalKg;
        }
    }

    /** Rotas dispensadas com "Agora não". Por enquanto só em memória. */
    private static final Set<String> dismissed = new HashSet<>();

    private final AppContainer app = PegadaApp.container();
    private final TripRepository trips = app.tripRepository;
    private final ChallengeRepository challenges = app.challengeRepository;
    private final SettingsRepository settings = app.settingsRepository;
    private final ZoneId zone = ZoneId.systemDefault();
    private final MutableLiveData<State> state = new MutableLiveData<>();
    private final TripRepository.Listener tripsListener = this::refresh;
    private final ChallengeRepository.Listener challengesListener = this::refresh;
    private final SettingsRepository.Listener settingsListener = this::refresh;

    public SuggestionsViewModel() {
        trips.addListener(tripsListener);
        challenges.addListener(challengesListener);
        settings.addListener(settingsListener);
        refresh();
    }

    public LiveData<State> getState() {
        return state;
    }

    public void accept(Suggestion s) {
        challenges.accept(s, System.currentTimeMillis());
    }

    public void dismiss(Suggestion s) {
        dismissed.add(s.getRouteKey());
        refresh();
    }

    public void removeChallenge(long id) {
        challenges.remove(id);
    }

    private void refresh() {
        List<Trip> all = trips.getAll();
        LocalDate today = LocalDate.now(zone);
        List<Suggestion> visible = new ArrayList<>();
        double saving = 0;
        for (Suggestion s : SuggestionEngine.suggestionsFor(Stats.tripsBetween(all, today.minusDays(6), today, zone))) {
            if (dismissed.contains(s.getRouteKey())) continue;
            if (challenges.findByRoute(s.getRouteKey()) != null) continue;
            visible.add(s);
            saving += s.getTotalSavingKg();
        }
        List<ChallengeItem> items = new ArrayList<>();
        for (Challenge c : challenges.getAll()) items.add(new ChallengeItem(c, c.isDone(all)));
        MainThread.publish(state, new State(visible, items, saving, settings.getWeeklyGoalKg()));
    }

    @Override
    protected void onCleared() {
        trips.removeListener(tripsListener);
        challenges.removeListener(challengesListener);
        settings.removeListener(settingsListener);
    }
}
