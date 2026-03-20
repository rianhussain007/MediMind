package com.medimind.app.database;

import androidx.room.Entity;
import androidx.room.PrimaryKey;

@Entity(tableName = "medicines")
public class Medicine {

    @PrimaryKey(autoGenerate = true)
    public int id;

    public String name;       // e.g., "Paracetamol"
    public String dosage;     // e.g., "500mg"
    public String frequency;  // e.g., "Twice Daily"
    public String reminderTime; // e.g., "08:00"
    public String notes;      // optional notes
    public boolean isActive;  // toggle reminders on/off
    public String userId;     // Firebase UID — so each user sees their own data
    public long createdAt;    // timestamp for sorting

    // Constructor
    public Medicine(String name, String dosage, String frequency,
                    String reminderTime, String notes, String userId) {
        this.name = name;
        this.dosage = dosage;
        this.frequency = frequency;
        this.reminderTime = reminderTime;
        this.notes = notes;
        this.userId = userId;
        this.isActive = true;
        this.createdAt = System.currentTimeMillis();
    }
}
