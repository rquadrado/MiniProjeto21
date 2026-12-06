package pt.grupo21.pegada.ui.today;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import pt.grupo21.pegada.AppContainer;
import pt.grupo21.pegada.PegadaApp;
import pt.grupo21.pegada.data.challenges.ChallengeRepository;
import pt.grupo21.pegada.data.detection.TripDetector;
import pt.grupo21.pegada.data.settings.SettingsRepository;
import pt.grupo21.pegada.data.trips.TripRepository;
import pt.grupo21.pegada.domain.Severity;
import pt.grupo21.pegada.domain.Stats;
import pt.grupo21.pegada.domain.Suggestion;
import pt.grupo21.pegada.domain.SuggestionEngine;
import pt.grupo21.pegada.domain.TransportMode;
import pt.grupo21.pegada.domain.Trip;
import pt.grupo21.pegada.ui.common.MainThread;

public class TodayViewModel extends ViewModel {

    private final AppContainer app = PegadaApp.container();
    private final TripRepository trips = app.tripRepository;
    private final TripDetector detector = app.tripDetector;
    private final SettingsRepository settings = app.settingsRepository;
    private final ChallengeRepository challenges = app.challengeRepository;
    private final ZoneId zone = ZoneId.systemDefault();
    private final MutableLiveData<TodayState> state = new MutableLiveData<>();

    private final TripRepository.Listener tripsListener = this::refresh;
    private final TripDetector.Listener detectorListener = running -> refresh();
    private final SettingsRepository.Listener settingsListener = this::refresh;
    private final ChallengeRepository.Listener challengesListener = this::refresh;

    public TodayViewModel() {
        trips.addListener(tripsListener);
        detector.addListener(detectorListener);
        settings.addListener(settingsListener);
        challenges.addListener(challengesListener);
        refresh();
    }

    public LiveData<TodayState> getState() {
        return state;
    }

    public void setDetection(boolean on) {
        detector.setRunning(on);
    }

    public double getWeeklyGoalKg() {
        return settings.getWeeklyGoalKg();
    }

    public void setWeeklyGoalKg(double kg) {
        settings.setWeeklyGoalKg(kg);
    }

    public String getUserName() {
        String user = app.authRepository.getCurrentUser();
        return user == null ? "" : user;
    }

    /** Aceita a troca do dia como desafio. */
    public void acceptTrade() {
        TodayState s = state.getValue();
        if (s == null || s.trade == null) return;
        challenges.accept(s.trade, System.currentTimeMillis());
    }

    /** Registo manual de uma viagem. Devolve uma mensagem de erro, ou null se correu bem. */
    public String addManualTrip(String origin, String destination, TransportMode mode, String kmText, String minText) {
        if (origin.trim().isEmpty() || destination.trim().isEmpty()) return "Indica a origem e o destino.";
        double km;
        int minutes;
        try {
            km = Double.parseDouble(kmText.trim().replace(',', '.'));
            minutes = Integer.parseInt(minText.trim());
        } catch (NumberFormatException e) {
            return "Distância ou duração inválida.";
        }
        if (km <= 0 || km > 1000) return "A distância tem de estar entre 0 e 1000 km.";
        if (minutes <= 0 || minutes > 1440) return "A duração tem de estar entre 1 e 1440 minutos.";
        long start = System.currentTimeMillis() - minutes * 60_000L;
        trips.add(new Trip(0, origin.trim(), destination.trim(), mode, km, start, minutes));
        return null;
    }

    public void logout() {
        detector.setRunning(false);
        app.authRepository.logout();
    }

    private void refresh() {
        long now = System.currentTimeMillis();
        LocalDate today = Stats.dayOf(now, zone);
        List<Trip> all = trips.getAll();
        List<Trip> todayTrips = new ArrayList<>(Stats.tripsOn(all, today, zone));
        Collections.reverse(todayTrips); // da manhã para a noite

        double weekly = settings.getWeeklyGoalKg();
        double daily = weekly / 7.0;
        double dayKg = Stats.totalKg(todayTrips);
        double weekKg = Stats.totalKg(Stats.tripsBetween(all, Stats.mondayOf(today), today, zone));
        int streak = Stats.streakWithinGoal(all, today, Stats.dayOf(trips.getFirstUseMillis(), zone), daily, zone);

        Suggestion trade = pickTrade(todayTrips, all, today);
        boolean accepted = trade != null && challenges.findByRoute(trade.getRouteKey()) != null;

        MainThread.publish(state, new TodayState(now, getUserName(), dayKg, daily, weekKg, weekly,
                (float) (dayKg / daily), Severity.ofDayWithGoal(dayKg, daily), dayKg > daily, streak,
                todayTrips, trade, accepted, detector.isRunning()));
    }

    /**
     * A troca com mais impacto: primeiro entre as viagens de hoje, senão nas dos últimos 7 dias.
     * Prefere uma rota que ainda não seja um desafio aceite.
     */
    private Suggestion pickTrade(List<Trip> todayTrips, List<Trip> all, LocalDate today) {
        List<Suggestion> options = SuggestionEngine.suggestionsFor(todayTrips);
        if (options.isEmpty()) {
            options = SuggestionEngine.suggestionsFor(Stats.tripsBetween(all, today.minusDays(6), today, zone));
        }
        for (Suggestion s : options) {
            if (challenges.findByRoute(s.getRouteKey()) == null) return s;
        }
        return options.isEmpty() ? null : options.get(0);
    }

    @Override
    protected void onCleared() {
        trips.removeListener(tripsListener);
        detector.removeListener(detectorListener);
        settings.removeListener(settingsListener);
        challenges.removeListener(challengesListener);
    }
}
