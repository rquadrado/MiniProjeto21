package pt.grupo21.pegada.data.trips;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import pt.grupo21.pegada.domain.TransportMode;
import pt.grupo21.pegada.domain.Trip;

/** Guarda as viagens em memória. Perde-se tudo ao fechar a app: ainda não há base de dados. */
public class InMemoryTripRepository implements TripRepository {

    private final List<Trip> trips = new ArrayList<>();
    private final List<Listener> listeners = new CopyOnWriteArrayList<>();
    private final long firstUseMillis;
    private long nextId = 1;

    public InMemoryTripRepository(long firstUseMillis) {
        this.firstUseMillis = firstUseMillis;
    }

    /** Repositório já com viagens de exemplo. */
    public static InMemoryTripRepository withSampleData(long nowMillis) {
        List<Trip> sample = SampleData.trips(nowMillis);
        long first = nowMillis;
        for (Trip t : sample) first = Math.min(first, t.getStartMillis());
        InMemoryTripRepository repo = new InMemoryTripRepository(first);
        for (Trip t : sample) repo.insert(t);
        return repo;
    }

    @Override
    public synchronized List<Trip> getAll() {
        List<Trip> copy = new ArrayList<>(trips);
        copy.sort(Comparator.comparingLong(Trip::getStartMillis).reversed());
        return Collections.unmodifiableList(copy);
    }

    @Override
    public synchronized Trip get(long id) {
        for (Trip t : trips) if (t.getId() == id) return t;
        return null;
    }

    @Override
    public Trip add(Trip trip) {
        Trip saved;
        synchronized (this) {
            saved = insert(trip);
        }
        notifyListeners();
        return saved;
    }

    @Override
    public void updateMode(long id, TransportMode mode) {
        boolean changed = false;
        synchronized (this) {
            for (int i = 0; i < trips.size(); i++) {
                if (trips.get(i).getId() == id) {
                    trips.set(i, trips.get(i).withMode(mode));
                    changed = true;
                    break;
                }
            }
        }
        if (changed) notifyListeners();
    }

    @Override
    public long getFirstUseMillis() {
        return firstUseMillis;
    }

    @Override
    public void addListener(Listener listener) {
        listeners.add(listener);
    }

    @Override
    public void removeListener(Listener listener) {
        listeners.remove(listener);
    }

    private Trip insert(Trip trip) {
        Trip saved = trip.withId(nextId++);
        trips.add(saved);
        return saved;
    }

    private void notifyListeners() {
        for (Listener l : listeners) l.onTripsChanged();
    }
}
