package pt.grupo21.pegada.data.local;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

/** Base de dados local (Room/SQLite): as viagens e os desafios nunca saem do telemóvel. */
@Database(entities = {TripEntity.class, ChallengeEntity.class}, version = 1, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    private static volatile AppDatabase instance;

    public abstract TripDao tripDao();

    public abstract ChallengeDao challengeDao();

    public static AppDatabase get(Context context) {
        if (instance == null) {
            synchronized (AppDatabase.class) {
                if (instance == null) {
                    instance = Room.databaseBuilder(context.getApplicationContext(), AppDatabase.class, "pegada.db")
                            .build();
                }
            }
        }
        return instance;
    }
}
