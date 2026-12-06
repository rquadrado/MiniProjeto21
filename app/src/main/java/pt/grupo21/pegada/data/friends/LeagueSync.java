package pt.grupo21.pegada.data.friends;

import android.os.Handler;
import android.os.Looper;

import java.time.LocalDate;
import java.time.ZoneId;
import java.util.List;

import pt.grupo21.pegada.data.trips.TripRepository;
import pt.grupo21.pegada.domain.Stats;
import pt.grupo21.pegada.domain.Trip;

/**
 * Quando as viagens mudam, calcula os totais e publica-os na liga.
 * Espera uns segundos para juntar várias viagens seguidas numa só escrita (poupa a quota gratuita).
 */
public class LeagueSync implements TripRepository.Listener {

    private static final long DELAY_MS = 3_000;

    private final TripRepository trips;
    private final FriendsRepository friends;
    private final Handler handler = new Handler(Looper.getMainLooper());
    private final Runnable publish = this::publishNow;

    public LeagueSync(TripRepository trips, FriendsRepository friends) {
        this.trips = trips;
        this.friends = friends;
    }

    public void start() {
        trips.addListener(this);
        handler.postDelayed(publish, DELAY_MS);
    }

    /** Publica logo (por exemplo, a seguir ao login). */
    public void syncSoon() {
        handler.removeCallbacks(publish);
        handler.postDelayed(publish, 500);
    }

    @Override
    public void onTripsChanged() {
        handler.removeCallbacks(publish);
        handler.postDelayed(publish, DELAY_MS);
    }

    private void publishNow() {
        ZoneId zone = ZoneId.systemDefault();
        LocalDate today = LocalDate.now(zone);
        List<Trip> all = trips.getAll();
        double weekKg = Stats.totalKg(Stats.tripsBetween(all, Stats.mondayOf(today), today, zone));
        friends.publishMyTotals(weekKg, Stats.totalKg(all));
    }
}
