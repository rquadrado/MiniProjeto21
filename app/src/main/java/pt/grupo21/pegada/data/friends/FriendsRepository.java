package pt.grupo21.pegada.data.friends;

import java.util.List;

import pt.grupo21.pegada.domain.Friend;
import pt.grupo21.pegada.domain.Ranking;

/** As outras pessoas da liga e os totais que partilham. Só os totais saem do telemóvel, nunca as viagens. */
public interface FriendsRepository {

    interface Listener {
        void onFriendsChanged();
    }

    /** Os outros participantes (sem o próprio utilizador) para o período pedido. */
    List<Friend> getFriends(Ranking.Period period);

    /** Publica os totais do utilizador com sessão iniciada (semana atual e desde sempre). */
    void publishMyTotals(double weekKg, double totalKg);

    void addListener(Listener listener);

    void removeListener(Listener listener);
}
