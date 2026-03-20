package com.medimind.app.database;

import androidx.lifecycle.LiveData;
import androidx.room.Dao;
import androidx.room.Delete;
import androidx.room.Insert;
import androidx.room.Query;
import androidx.room.Update;

import java.util.List;

@Dao
public interface MedicineDao {

    // Insert a new medicine — returns the auto-generated row ID
    @Insert
    long insert(Medicine medicine);

    // Update an existing medicine record
    @Update
    void update(Medicine medicine);

    // Delete a medicine record
    @Delete
    void delete(Medicine medicine);

    // Get all medicines for a specific user, ordered by newest first
    // LiveData auto-refreshes the UI when database changes
    @Query("SELECT * FROM medicines WHERE userId = :userId ORDER BY createdAt DESC")
    LiveData<List<Medicine>> getMedicinesByUser(String userId);

    // Get only active medicines (used when scheduling alarms)
    @Query("SELECT * FROM medicines WHERE userId = :userId AND isActive = 1")
    List<Medicine> getActiveMedicinesByUser(String userId);

    // Count active medicines — used for the dashboard stat card
    @Query("SELECT COUNT(*) FROM medicines WHERE userId = :userId AND isActive = 1")
    int getActiveMedicineCount(String userId);

    // Toggle active/inactive status without fetching the whole object
    @Query("UPDATE medicines SET isActive = :isActive WHERE id = :id")
    void updateActiveStatus(int id, boolean isActive);
}
