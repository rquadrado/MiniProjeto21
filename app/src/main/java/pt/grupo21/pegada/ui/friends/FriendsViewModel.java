package pt.grupo21.pegada.ui.friends;

import androidx.lifecycle.LiveData;
import androidx.lifecycle.MutableLiveData;
import androidx.lifecycle.ViewModel;

import java.time.LocalDate;
import java.time.ZoneId;
import java.time.format.TextStyle;
import java.util.List;

import pt.grupo21.pegada.AppContainer;
import pt.grupo21.pegada.PegadaApp;
import pt.grupo21.pegada.data.challenges.ChallengeRepository;
import pt.grupo21.pegada.data.friends.FriendsRepository;
import pt.grupo21.pegada.data.settings.SettingsRepository;
import pt.grupo21.pegada.data.trips.TripRepository;
import pt.grupo21.pegada.domain.Achievement;
import pt.grupo21.pegada.domain.Achievements;
import pt.grupo21.pegada.domain.Challenge;
import pt.grupo21.pegada.domain.Ranking;
import pt.grupo21.pegada.domain.RankingEntry;
import pt.grupo21.pegada.domain.Severity;
import pt.grupo21.pegada.domain.Stats;
import pt.grupo21.pegada.domain.Trip;
import pt.grupo21.pegada.ui.common.Format;
import pt.grupo21.pegada.ui.common.MainThread;

/** Gamificação: liga semanal com amigos (menor pegada ganha), sequência e conquistas. */
public class FriendsViewModel extends ViewModel {

    private final AppContainer app = PegadaApp.container();
    private final TripRepository trips = app.tripRepository;
    private final ChallengeRepository challenges = app.challengeRepository;
    private final SettingsRepository settings = app.settingsRepository;
    private final FriendsRepository friends = app.friendsRepository;
    private final ZoneId zone = ZoneId.systemDefault();
    private final MutableLiveData<FriendsState> state = new MutableLiveData<>();
    private final TripRepository.Listener tripsListener = this::refresh;
    private final ChallengeRepository.Listener challengesListener = this::refresh;
    private final SettingsRepository.Listener settingsListener = this::refresh;
    private final FriendsRepository.Listener friendsListener = this::refresh;
    private Ranking.Period period = Ranking.Period.SEMANA;

    public FriendsViewModel() {
        trips.addListener(tripsListener);
        challenges.addListener(challengesListener);
        settings.addListener(settingsListener);
        friends.addListener(friendsListener);
        refresh();
    }

    public LiveData<FriendsState> getState() {
        return state;
    }

    public void setPeriod(Ranking.Period p) {
        if (p == period) return;
        period = p;
        refresh();
    }

    private void refresh() {
        List<Trip> all = trips.getAll();
        LocalDate today = LocalDate.now(zone);
        LocalDate firstDay = Stats.dayOf(trips.getFirstUseMillis(), zone);
        double weekly = settings.getWeeklyGoalKg();
        double daily = weekly / 7.0;

        // A liga vai de segunda a domingo.
        double myKg = period == Ranking.Period.SEMANA
                ? Stats.totalKg(Stats.tripsBetween(all, Stats.mondayOf(today), today, zone))
                : Stats.totalKg(all);
        double weeksOfUse = Math.max(1.0, (today.toEpochDay() - firstDay.toEpochDay() + 1) / 7.0);
        double periodGoal = period == Ranking.Period.SEMANA ? weekly : weekly * weeksOfUse;

        String me = app.authRepository.getCurrentUser();
        List<RankingEntry> ranking = Ranking.build(friends.getFriends(period),
                me == null ? "Tu" : me, myKg, period);

        Severity[] lastDays = new Severity[7];
        String[] letters = new String[7];
        for (int i = 0; i < 7; i++) {
            LocalDate d = today.minusDays(6 - i);
            letters[i] = d.getDayOfWeek().getDisplayName(TextStyle.NARROW, Format.PT).toUpperCase(Format.PT);
            if (d.isBefore(firstDay)) continue;
            lastDays[i] = Severity.ofDayWithGoal(Stats.totalKg(Stats.tripsOn(all, d, zone)), daily);
        }

        List<Achievement> achievements = Achievements.evaluate(all, Challenge.countDone(challenges.getAll(), all),
                weekly, today, firstDay, zone);

        MainThread.publish(state, new FriendsState(period, ranking, periodGoal, Ranking.mine(ranking).getPosition(),
                Ranking.kgToOvertake(ranking), Ranking.nameAhead(ranking), 7 - today.getDayOfWeek().getValue(),
                Stats.streakWithinGoal(all, today, firstDay, daily, zone), lastDays, letters,
                achievements, Achievements.countUnlocked(achievements)));
    }

    @Override
    protected void onCleared() {
        trips.removeListener(tripsListener);
        challenges.removeListener(challengesListener);
        settings.removeListener(settingsListener);
        friends.removeListener(friendsListener);
    }
}
