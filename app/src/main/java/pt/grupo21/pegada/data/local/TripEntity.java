package pt.grupo21.pegada.data.local;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import pt.grupo21.pegada.domain.TransportMode;
import pt.grupo21.pegada.domain.Trip;

/** Uma viagem, tal como fica guardada na tabela "trips". */
@Entity(tableName = "trips")
public class TripEntity {

    @PrimaryKey
    public long id;
    @NonNull
    public String origin = "";
    @NonNull
    public String destination = "";
    /** Nome do enum TransportMode (A_PE, OUTRO, TRANSPORTE_PUBLICO, CARRO). */
    @NonNull
    public String mode = TransportMode.A_PE.name();
    public double distanceKm;
    public long startMillis;
    public int durationMin;

    public static TripEntity from(Trip t) {
        TripEntity e = new TripEntity();
        e.id = t.getId();
        e.origin = t.getOrigin();
        e.destination = t.getDestination();
        e.mode = t.getMode().name();
        e.distanceKm = t.getDistanceKm();
        e.startMillis = t.getStartMillis();
        e.durationMin = t.getDurationMin();
        return e;
    }

    public Trip toTrip() {
        return new Trip(id, origin, destination, TransportMode.valueOf(mode), distanceKm, startMillis, durationMin);
    }
}
