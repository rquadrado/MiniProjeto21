package pt.grupo21.pegada.data.local;

import androidx.room.Dao;
import androidx.room.Insert;
import androidx.room.OnConflictStrategy;
import androidx.room.Query;

import java.util.List;

@Dao
public interface ChallengeDao {

    @Query("SELECT * FROM challenges ORDER BY acceptedAtMillis DESC")
    List<ChallengeEntity> getAll();

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    void insert(ChallengeEntity challenge);

    @Query("DELETE FROM challenges WHERE id = :id")
    void delete(long id);
}
