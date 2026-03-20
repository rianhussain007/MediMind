package com.medimind.app.database;

import android.content.Context;

import androidx.room.Database;
import androidx.room.Room;
import androidx.room.RoomDatabase;

// Tell Room: entities in this database, schema version
@Database(entities = {Medicine.class}, version = 1, exportSchema = false)
public abstract class AppDatabase extends RoomDatabase {

    private static AppDatabase instance;

    // Room generates the implementation of this automatically
    public abstract MedicineDao medicineDao();

    // Singleton pattern — only one database instance for the whole app
    public static synchronized AppDatabase getInstance(Context context) {
        if (instance == null) {
            instance = Room.databaseBuilder(
                    context.getApplicationContext(),
                    AppDatabase.class,
                    "medimind_db"
            ).fallbackToDestructiveMigration().build();
        }
        return instance;
    }
}
