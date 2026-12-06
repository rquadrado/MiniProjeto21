package pt.grupo21.pegada.ui.trip;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import java.util.List;

import pt.grupo21.pegada.AppContainer;
import pt.grupo21.pegada.PegadaApp;
import pt.grupo21.pegada.data.challenges.ChallengeRepository;
import pt.grupo21.pegada.data.trips.TripRepository;
import pt.grupo21.pegada.domain.Alternative;
import pt.grupo21.pegada.domain.Suggestion;
import pt.grupo21.pegada.domain.SuggestionEngine;
import pt.grupo21.pegada.domain.TransportMode;
import pt.grupo21.pegada.domain.Trip;
import pt.grupo21.pegada.ui.common.MainThread;

public class TripDetailViewModel extends ViewModel {

    /** A viagem, as alternativas mais limpas e a melhor delas (para o desafio). */
    public static final class State {
        public final Trip trip;
        public final List<Alternative> alternatives;
        /** A melhor alternativa realista, ou null. */
        public final Alternative best;
        public final boolean accepted;

        State(Trip trip, List<Alternative> alternatives, Alternative best, boolean accepted) {
            this.trip = trip;
            this.alternatives = alternatives;
            this.best = best;
            this.accepted = accepted;
        }
    }

    private final AppContainer app = PegadaApp.container();
    private final TripRepository trips = app.tripRepository;
    private final ChallengeRepository challenges = app.challengeRepository;
    private final MutableLiveData<State> state = new MutableLiveData<>();
    private final TripRepository.Listener tripsListener = this::refresh;
    private final ChallengeRepository.Listener challengesListener = this::refresh;
    private long tripId = -1;

    public TripDetailViewModel() {
        trips.addListener(tripsListener);
        challenges.addListener(challengesListener);
    }

    public LiveData<State> getState() {
        return state;
    }

    public void load(long id) {
        if (tripId == id) return;
        tripId = id;
        refresh();
    }

    /** O utilizador corrige o modo que a deteção escolheu. */
    public void correctMode(TransportMode mode) {
        trips.updateMode(tripId, mode);
    }

    /** Aceita a melhor alternativa desta rota como desafio. */
    public void acceptBest() {
        State s = state.getValue();
        if (s == null || s.best == null) return;
        Suggestion suggestion = new Suggestion(SuggestionEngine.kindFor(s.best.getMode()), s.trip, s.best, 1);
        challenges.accept(suggestion, System.currentTimeMillis());
    }

    private void refresh() {
        Trip t = trips.get(tripId);
        if (t == null) return;
        boolean accepted = challenges.findByRoute(t.getRouteKey()) != null;
        MainThread.publish(state, new State(t, SuggestionEngine.alternativesFor(t),
                SuggestionEngine.bestRealisticAlternative(t), accepted));
    }

    @Override
    protected void onCleared() {
        trips.removeListener(tripsListener);
        challenges.removeListener(challengesListener);
    }
}
