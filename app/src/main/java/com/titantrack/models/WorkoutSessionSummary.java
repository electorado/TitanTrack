package com.titantrack.models;

import androidx.room.ColumnInfo;
import androidx.room.Ignore;

public class WorkoutSessionSummary {

    @ColumnInfo(name = "session_timestamp")
    private long sessionTimestamp;

    @ColumnInfo(name = "total_volume")
    private double totalVolume;

    @ColumnInfo(name = "total_sets")
    private int totalSets;

    // Constructor vacío obligatorio para la reflexión de Room
    public WorkoutSessionSummary() {
    }

    @Ignore
    public WorkoutSessionSummary(long sessionTimestamp, double totalVolume, int totalSets) {
        this.sessionTimestamp = sessionTimestamp;
        this.totalVolume = totalVolume;
        this.totalSets = totalSets;
    }

    public long getSessionTimestamp() {
        return sessionTimestamp;
    }

    public void setSessionTimestamp(long sessionTimestamp) {
        this.sessionTimestamp = sessionTimestamp;
    }

    public double getTotalVolume() {
        return totalVolume;
    }

    public void setTotalVolume(double totalVolume) {
        this.totalVolume = totalVolume;
    }

    public int getTotalSets() {
        return totalSets;
    }

    public void setTotalSets(int totalSets) {
        this.totalSets = totalSets;
    }
}