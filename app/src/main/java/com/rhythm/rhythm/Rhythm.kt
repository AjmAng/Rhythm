package com.rhythm.rhythm

import androidx.room.ColumnInfo
import androidx.room.Dao
import androidx.room.Delete
import androidx.room.Embedded
import androidx.room.Entity
import androidx.room.ForeignKey
import androidx.room.Insert
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Relation
import androidx.room.Transaction
import androidx.room.Update
import androidx.room.Upsert

data class Rhythm (
    val id: Long,
    val name: String,
    val beats: List<Beat>
)

data class RhythmWithBeats(
    @Embedded val rhythmDO: RhythmDO,
    @Relation(
        parentColumn = "id",
        entityColumn = "rhythm_id"
    )
    val beats: List<Beat>
) {
    fun toRhythm() : Rhythm {
        return Rhythm(rhythmDO.id,rhythmDO.name,beats)
    }
}

@Entity(tableName = "rhythm")
data class RhythmDO(
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    val name: String
)


@Entity(tableName = "beat",
    foreignKeys = [
        ForeignKey(
            entity = RhythmDO::class,
            parentColumns = ["id"],
            childColumns = ["rhythm_id"],
            onDelete = ForeignKey.CASCADE
        )
    ]
)
data class Beat (
    @PrimaryKey(autoGenerate = true) val id: Long = 0,
    @ColumnInfo(name = "rhythm_id", index = true)  val rhythmId : Long,
    val name: String,
    val duration: Int
)

@Dao
interface RhythmRepository{

    @Query("SELECT * FROM rhythm")
    suspend fun getAllRhythms() : List<RhythmDO>

    @Transaction
    @Query("SELECT * FROM rhythm WHERE id = :rhythmId")
    suspend fun getRhythmWithBeats(rhythmId: Long): RhythmWithBeats?

    @Insert
    suspend fun insert(rhythmDO: RhythmDO) : Long

    @Upsert
    suspend fun upsert(beat: Beat) : Long

    @Query("SELECT * FROM rhythm WHERE id = :rhythmId")
    suspend fun getRhythmById(rhythmId: Long) : RhythmDO?

    @Query("SELECT * FROM beat WHERE rhythm_id = :rhythmId")
    suspend fun getBeatsByRhythmId(rhythmId: Long) : List<Beat>

    @Update
    suspend fun update(rhythmDO: RhythmDO) : Int

    @Delete
    suspend fun delete(rhythmDO: RhythmDO)

    @Delete
    suspend fun delete(beat: Beat) : Int

    @Query("DELETE FROM beat WHERE rhythm_id = :rhythmId")
    suspend fun deleteBeatByRhythmId(rhythmId: Long) : Int


    @Transaction
    suspend fun saveRhythm(rhythmDO: RhythmDO, beats: List<Beat>) : Long {
        if (rhythmDO.id == 0L){
            val rhythmId = insert(rhythmDO)
            beats.forEach {
                upsert(it.copy(id = 0, rhythmId = rhythmId))
            }
            return rhythmId
        } else {
            update(rhythmDO)
            beats.forEach {
                upsert(if (it.id > 0L) it else it.copy(id = 0))
            }
            return rhythmDO.id
        }
    }

    @Transaction
    suspend fun deleteRhythm(id: Long){
        val rhythmDO = getRhythmById(id) ?: return
        delete(rhythmDO)
        deleteBeatByRhythmId(rhythmDO.id)
    }

    @Transaction
    suspend fun copyRhythm(id: Long){
        val rhythmWithBeats = getRhythmWithBeats(id) ?: return
        val newRhythmDO = rhythmWithBeats.rhythmDO.copy(id = 0)
        val newId = insert(newRhythmDO)
        rhythmWithBeats.beats.forEach {
            upsert(it.copy(id = 0, rhythmId = newId))
        }
    }
}