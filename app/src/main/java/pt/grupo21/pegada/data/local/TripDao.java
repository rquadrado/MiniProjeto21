package pt.grupo21.pegada.data.local;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

@Dao
public interface TripDao {

    @Query("SELECT * FROM trips ORDER BY startMillis DESC")
    List<TripEntity> getAll();

    @Query("SELECT COUNT(*) FROM trips")
    int count();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(TripEntity trip);

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insertAll(List<TripEntity> trips);

    @Query("UPDATE trips SET mode = :mode WHERE id = :id")
    void updateMode(long id, String mode);
}
