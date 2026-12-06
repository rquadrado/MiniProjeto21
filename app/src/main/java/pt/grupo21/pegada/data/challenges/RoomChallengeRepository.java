package pt.grupo21.pegada.data.challenges;

import android.os.Handler;
import android.os.Looper;

import java.util.ArrayList;
import java.util.Collections;
import java.util.Comparator;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

import pt.grupo21.pegada.data.local.ChallengeDao;
import pt.grupo21.pegada.data.local.ChallengeEntity;
import pt.grupo21.pegada.data.local.IdGenerator;
import pt.grupo21.pegada.domain.Challenge;
import pt.grupo21.pegada.domain.Suggestion;

/** Desafios guardados no telemóvel com Room, com uma cópia em memória para os ecrãs. */
public class RoomChallengeRepository implements ChallengeRepository {

    private final ChallengeDao dao;
    private final ExecutorService io = Executors.newSingleThreadExecutor();
    private final Handler main = new Handler(Looper.getMainLooper());
    private final IdGenerator ids = new IdGenerator();
    private final List<Challenge> cache = new ArrayList<>();
    private final List<Listener> listeners = new CopyOnWriteArrayList<>();

    public RoomChallengeRepository(ChallengeDao dao) {
        this.dao = dao;
        io.execute(() -> {
            List<Challenge> loaded = new ArrayList<>();
            for (ChallengeEntity e : dao.getAll()) loaded.add(e.toChallenge());
            synchronized (this) {
                for (Challenge c : cache) if (findIn(loaded, c.getRouteKey()) == null) loaded.add(c);
                cache.clear();
                cache.addAll(loaded);
            }
            main.post(this::notifyListeners);
        });
    }

    @Override
    public synchronized List<Challenge> getAll() {
        List<Challenge> copy = new ArrayList<>(cache);
        copy.sort(Comparator.comparingLong(Challenge::getAcceptedAtMillis).reversed());
        return Collections.unmodifiableList(copy);
    }

    @Override
    public Challenge accept(Suggestion suggestion, long nowMillis) {
        Challenge c;
        synchronized (this) {
            Challenge existing = findIn(cache, suggestion.getRouteKey());
            if (existing != null) return existing;
            c = Challenge.from(ids.next(), suggestion, nowMillis);
            cache.add(c);
        }
        Challenge saved = c;
        io.execute(() -> dao.insert(ChallengeEntity.from(saved)));
        notifyListeners();
        return c;
    }

    @Override
    public synchronized Challenge findByRoute(String routeKey) {
        return findIn(cache, routeKey);
    }

    @Override
    public void remove(long id) {
        boolean removed;
        synchronized (this) {
            removed = cache.removeIf(c -> c.getId() == id);
        }
        if (!removed) return;
        io.execute(() -> dao.delete(id));
        notifyListeners();
    }

    @Override
    public void addListener(Listener listener) {
        listeners.add(listener);
    }

    @Override
    public void removeListener(Listener listener) {
        listeners.remove(listener);
    }

    private static Challenge findIn(List<Challenge> list, String routeKey) {
        for (Challenge c : list) if (c.getRouteKey().equals(routeKey)) return c;
        return null;
    }

    private void notifyListeners() {
        for (Listener l : listeners) l.onChallengesChanged();
    }
}
