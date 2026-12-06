package pt.grupo21.pegada.data.local;

import androidx.annotation.NonNull;
import androidx.room.Entity;
import androidx.room.PrimaryKey;

import pt.grupo21.pegada.domain.Challenge;
import pt.grupo21.pegada.domain.TransportMode;

/** Um desafio aceite, tal como fica guardado na tabela "challenges". */
@Entity(tableName = "challenges")
public class ChallengeEntity {

    @PrimaryKey
    public long id;
    @NonNull
    public String origin = "";
    @NonNull
    public String destination = "";
    public double distanceKm;
    @NonNull
    public String fromMode = TransportMode.CARRO.name();
    public double fromKg;
    @NonNull
    public String altMode = TransportMode.A_PE.name();
    @NonNull
    public String altDescription = "";
    public double altKg;
    public int altDurationMin;
    public long acceptedAtMillis;

    public static ChallengeEntity from(Challenge c) {
        ChallengeEntity e = new ChallengeEntity();
        e.id = c.getId();
        e.origin = c.getOrigin();
        e.destination = c.getDestination();
        e.distanceKm = c.getDistanceKm();
        e.fromMode = c.getFromMode().name();
        e.fromKg = c.getFromKg();
        e.altMode = c.getAltMode().name();
        e.altDescription = c.getAltDescription();
        e.altKg = c.getAltKg();
        e.altDurationMin = c.getAltDurationMin();
        e.acceptedAtMillis = c.getAcceptedAtMillis();
        return e;
    }

    public Challenge toChallenge() {
        return new Challenge(id, origin, destination, distanceKm, TransportMode.valueOf(fromMode), fromKg,
                TransportMode.valueOf(altMode), altDescription, altKg, altDurationMin, acceptedAtMillis);
    }
}
