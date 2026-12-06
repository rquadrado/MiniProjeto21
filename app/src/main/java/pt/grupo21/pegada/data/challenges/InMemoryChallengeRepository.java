package pt.grupo21.pegada.data.challenges;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;
import java.util.concurrent.CopyOnWriteArrayList;

import pt.grupo21.pegada.domain.Challenge;
import pt.grupo21.pegada.domain.Suggestion;

/** Desafios em memória (ainda não há base de dados). */
public class InMemoryChallengeRepository implements ChallengeRepository {

    private final List<Challenge> challenges = new ArrayList<>();
    private final List<Listener> listeners = new CopyOnWriteArrayList<>();
    private long nextId = 1;

    @Override
    public synchronized List<Challenge> getAll() {
        List<Challenge> copy = new ArrayList<>(challenges);
        Collections.reverse(copy);
        return Collections.unmodifiableList(copy);
    }

    @Override
    public Challenge accept(Suggestion suggestion, long nowMillis) {
        Challenge c;
        synchronized (this) {
            Challenge existing = find(suggestion.getRouteKey());
            if (existing != null) return existing;
            c = Challenge.from(nextId++, suggestion, nowMillis);
            challenges.add(c);
        }
        notifyListeners();
        return c;
    }

    @Override
    public synchronized Challenge findByRoute(String routeKey) {
        return find(routeKey);
    }

    @Override
    public void remove(long id) {
        boolean removed;
        synchronized (this) {
            removed = challenges.removeIf(c -> c.getId() == id);
        }
        if (removed) notifyListeners();
    }

    @Override
    public void addListener(Listener listener) {
        listeners.add(listener);
    }

    @Override
    public void removeListener(Listener listener) {
        listeners.remove(listener);
    }

    private Challenge find(String routeKey) {
        for (Challenge c : challenges) if (c.getRouteKey().equals(routeKey)) return c;
        return null;
    }

    private void notifyListeners() {
        for (Listener l : listeners) l.onChallengesChanged();
    }
}
