package pt.grupo21.pegada.data.trips;

import java.util.List;

import pt.grupo21.pegada.domain.TransportMode;
import pt.grupo21.pegada.domain.Trip;

/**
 * Fonte única de verdade para as deslocações.
 * Por agora a implementação é em memória (InMemoryTripRepository);
 * mais tarde entra uma com base de dados sem mexer nos ViewModels.
 */
public interface TripRepository {

    interface Listener {
        void onTripsChanged();
    }

    /** Todas as viagens, da mais recente para a mais antiga. */
    List<Trip> getAll();

    /** A viagem com este id, ou null. */
    Trip get(long id);

    /** Guarda uma viagem nova e devolve-a com o id atribuído. */
    Trip add(Trip trip);

    /** Corrige o modo de uma viagem (quando a deteção se enganou). */
    void updateMode(long id, TransportMode mode);

    /** Momento do primeiro dia de utilização, para o "acumulado desde…". */
    long getFirstUseMillis();

    void addListener(Listener listener);

    void removeListener(Listener listener);
}
