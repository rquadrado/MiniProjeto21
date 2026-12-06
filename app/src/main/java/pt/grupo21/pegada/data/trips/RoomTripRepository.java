package pt.grupo21.pegada.data.trips;

import android.content.SharedPreferences;
import android.os.Handler;
import android.os.Looper;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import pt.grupo21.pegada.data.local.IdGenerator;
import pt.grupo21.pegada.data.local.TripDao;
import pt.grupo21.pegada.data.local.TripEntity;
import pt.grupo21.pegada.domain.TransportMode;
import pt.grupo21.pegada.domain.Trip;

/**
 * Viagens guardadas no telemóvel com Room. Os ecrãs leem de uma cópia em memória (rápida, na thread
 * principal); as escritas na base de dados correm numa thread à parte.
 */
public class RoomTripRepository implements TripRepository {

    static final String KEY_FIRST_USE = "first_use_millis";
    static final String KEY_SEEDED = "sample_data_seeded";

    private final TripDao dao;
    private final SharedPreferences prefs;
    private final ExecutorService io = Executors.newSingleThreadExecutor();
    private final Handler main = new Handler(Looper.getMainLooper());
    private final IdGenerator ids = new IdGenerator();
    private final List<Trip> cache = new ArrayList<>();
    private final List<Listener> listeners = new CopyOnWriteArrayList<>();

    /**
     * @param seedSampleData na primeira utilização, junta viagens de exemplo (útil para demonstrar a app)
     */
    public RoomTripRepository(TripDao dao, SharedPreferences prefs, boolean seedSampleData) {
        this.dao = dao;
        this.prefs = prefs;
        io.execute(() -> load(seedSampleData));
    }

    private void load(boolean seedSampleData) {
        long now = System.currentTimeMillis();
        if (seedSampleData && !prefs.getBoolean(KEY_SEEDED, false) && dao.count() == 0) {
            List<TripEntity> sample = new ArrayList<>();
            long first = now;
            for (Trip t : SampleData.trips(now)) {
                sample.add(TripEntity.from(t.withId(ids.next())));
                first = Math.min(first, t.getStartMillis());
            }
            dao.insertAll(sample);
            prefs.edit().putBoolean(KEY_SEEDED, true).putLong(KEY_FIRST_USE, first).apply();
        }
        if (!prefs.contains(KEY_FIRST_USE)) prefs.edit().putLong(KEY_FIRST_USE, now).apply();

        List<Trip> loaded = new ArrayList<>();
        for (TripEntity e : dao.getAll()) loaded.add(e.toTrip());
        synchronized (this) {
            // Viagens acrescentadas antes de a leitura acabar ficam (já estão na fila para gravar).
            Set<Long> known = new HashSet<>();
            for (Trip t : loaded) known.add(t.getId());
            for (Trip t : cache) if (!known.contains(t.getId())) loaded.add(t);
            cache.clear();
            cache.addAll(loaded);
        }
        main.post(this::notifyListeners);
    }

    @Override
    public synchronized List<Trip> getAll() {
        List<Trip> copy = new ArrayList<>(cache);
        copy.sort(Comparator.comparingLong(Trip::getStartMillis).reversed());
        return Collections.unmodifiableList(copy);
    }

    @Override
    public synchronized Trip get(long id) {
        for (Trip t : cache) if (t.getId() == id) return t;
        return null;
    }

    @Override
    public Trip add(Trip trip) {
        Trip saved = trip.withId(ids.next());
        synchronized (this) {
            cache.add(saved);
        }
        io.execute(() -> dao.insert(TripEntity.from(saved)));
        notifyListeners();
        return saved;
    }

    @Override
    public void updateMode(long id, TransportMode mode) {
        boolean changed = false;
        synchronized (this) {
            for (int i = 0; i < cache.size(); i++) {
                if (cache.get(i).getId() == id) {
                    cache.set(i, cache.get(i).withMode(mode));
                    changed = true;
                    break;
                }
            }
        }
        if (!changed) return;
        io.execute(() -> dao.updateMode(id, mode.name()));
        notifyListeners();
    }

    @Override
    public long getFirstUseMillis() {
        return prefs.getLong(KEY_FIRST_USE, System.currentTimeMillis());
    }

    @Override
    public void addListener(Listener listener) {
        listeners.add(listener);
    }

    @Override
    public void removeListener(Listener listener) {
        listeners.remove(listener);
    }

    private void notifyListeners() {
        for (Listener l : listeners) l.onTripsChanged();
    }
}
