package pt.grupo21.pegada.data.friends;

import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

import pt.grupo21.pegada.domain.Friend;
import pt.grupo21.pegada.domain.Ranking;

/** Amigos de exemplo, para testes e para correr a app sem Firebase. */
public class InMemoryFriendsRepository implements FriendsRepository {

    private final List<Friend> friends = new ArrayList<>();

    public InMemoryFriendsRepository() {
        friends.add(new Friend("Joca", 6.2, 141.0));
        friends.add(new Friend("Jermias", 11.8, 205.5));
        friends.add(new Friend("Quadrado", 16.4, 263.0));
    }

    @Override
    public synchronized List<Friend> getFriends(Ranking.Period period) {
        return Collections.unmodifiableList(new ArrayList<>(friends));
    }

    @Override
    public void publishMyTotals(double weekKg, double totalKg) {
        // Nada a publicar: não há servidor.
    }

    @Override
    public void addListener(Listener listener) {
    }

    @Override
    public void removeListener(Listener listener) {
    }
}
