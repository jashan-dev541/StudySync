
package com.example.studyfocusgo

import android.content.Context
import androidx.room.Database
import androidx.room.Dao
import androidx.room.Entity
import androidx.room.Insert
import androidx.room.OnConflictStrategy
import androidx.room.PrimaryKey
import androidx.room.Query
import androidx.room.Room
import androidx.room.RoomDatabase
import androidx.room.Update

// SUBJECT TABLE
@Entity(tableName = "subjects")
data class SubjectEntity(
    @PrimaryKey
    val name: String
)

// TASK TABLE
@Entity(tableName = "tasks")
data class TaskEntity(
    @PrimaryKey
    val id: String,
    val title: String,
    val subject: String,
    val priority: String,
    val completed: Boolean,
    val durationMinutes: Int
)

// DATABASE OPERATIONS
@Dao
interface StudyDao {

    // Subjects
    @Query("SELECT * FROM subjects ORDER BY name ASC")
    suspend fun getAllSubjects(): List<SubjectEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertSubject(subject: SubjectEntity)

    @Query("UPDATE subjects SET name = :newName WHERE name = :oldName")
    suspend fun renameSubject(oldName: String, newName: String)

    @Query("DELETE FROM subjects WHERE name = :name")
    suspend fun deleteSubject(name: String)

    // Tasks
    @Query("SELECT * FROM tasks ORDER BY rowid ASC")
    suspend fun getAllTasks(): List<TaskEntity>

    @Insert(onConflict = OnConflictStrategy.REPLACE)
    suspend fun insertTask(task: TaskEntity)

    @Update
    suspend fun updateTask(task: TaskEntity)

    @Query("UPDATE tasks SET subject = :newName WHERE subject = :oldName")
    suspend fun renameTasksSubject(oldName: String, newName: String)

    @Query("DELETE FROM tasks WHERE id = :taskId")
    suspend fun deleteTask(taskId: String)

    @Query("DELETE FROM tasks WHERE subject = :subjectName")
    suspend fun deleteTasksForSubject(subjectName: String)
}

// ROOM DATABASE
@Database(
    entities = [
        SubjectEntity::class,
        TaskEntity::class
    ],
    version = 1,
    exportSchema = false
)
abstract class StudyDatabase : RoomDatabase() {

    abstract fun studyDao(): StudyDao

    companion object {

        @Volatile
        private var INSTANCE: StudyDatabase? = null

        fun getDatabase(context: Context): StudyDatabase {
            return INSTANCE ?: synchronized(this) {
                val instance = Room.databaseBuilder(
                    context.applicationContext,
                    StudyDatabase::class.java,
                    "studysync_database"
                ).build()

                INSTANCE = instance
                instance
            }
        }
    }
}
