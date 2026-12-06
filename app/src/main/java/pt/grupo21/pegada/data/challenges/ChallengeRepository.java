package pt.grupo21.pegada.data.challenges;

import java.util.List;

import pt.grupo21.pegada.domain.Challenge;
import pt.grupo21.pegada.domain.Suggestion;

/** Desafios aceites a partir das trocas sugeridas. */
public interface ChallengeRepository {

    interface Listener {
        void onChallengesChanged();
    }

    /** Todos os desafios, do mais recente para o mais antigo. */
    List<Challenge> getAll();

    /** Aceita a troca como desafio. Se já houver um para a mesma rota, devolve esse. */
    Challenge accept(Suggestion suggestion, long nowMillis);

    /** O desafio desta rota, ou null. */
    Challenge findByRoute(String routeKey);

    void remove(long id);

    void addListener(Listener listener);

    void removeListener(Listener listener);
}
