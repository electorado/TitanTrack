package com.titantrack.models;

import androidx.room.ColumnInfo;
import androidx.room.Entity;
import androidx.room.Ignore;
import androidx.room.PrimaryKey;

@Entity(tableName = "exercises")
public class Exercise {

    @PrimaryKey(autoGenerate = true)
    @ColumnInfo(name = "id")
    private long id;

    @ColumnInfo(name = "name")
    private String name;

    @ColumnInfo(name = "muscle_group")
    private String muscleGroup;

    @ColumnInfo(name = "suggested_sets")
    private int suggestedSets;

    @ColumnInfo(name = "suggested_reps")
    private int suggestedReps;

    @ColumnInfo(name = "icon_res_id")
    private int iconResId;

    @Ignore
    private String imageUrl;

    // Constructor principal utilizado por Room
    public Exercise(String name, String muscleGroup, int suggestedSets, int suggestedReps, int iconResId) {
        this.name = name;
        this.muscleGroup = muscleGroup;
        this.suggestedSets = suggestedSets;
        this.suggestedReps = suggestedReps;
        this.iconResId = iconResId;
    }

    // Constructor secundario anotado con @Ignore para compatibilidad con MockDataProvider si fuera necesario
    @Ignore
    public Exercise(long id, String name, String muscleGroup, int suggestedSets, int suggestedReps, int iconResId) {
        this.id = id;
        this.name = name;
        this.muscleGroup = muscleGroup;
        this.suggestedSets = suggestedSets;
        this.suggestedReps = suggestedReps;
        this.iconResId = iconResId;
    }

    // Getters y Setters requeridos por Room
    public long getId() {
        return id;
    }

    public void setId(long id) {
        this.id = id;
    }

    public String getName() {
        return name;
    }

    public void setName(String name) {
        this.name = name;
    }

    public String getMuscleGroup() {
        return muscleGroup;
    }

    public void setMuscleGroup(String muscleGroup) {
        this.muscleGroup = muscleGroup;
    }

    public int getSuggestedSets() {
        return suggestedSets;
    }

    public void setSuggestedSets(int suggestedSets) {
        this.suggestedSets = suggestedSets;
    }

    public int getSuggestedReps() {
        return suggestedReps;
    }

    public void setSuggestedReps(int suggestedReps) {
        this.suggestedReps = suggestedReps;
    }

    public int getIconResId() {
        return iconResId;
    }

    public void setIconResId(int iconResId) {
        this.iconResId = iconResId;
    }

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    // Métodos alias para mantener backward compatibility con ExerciseAdapter
    public int getSets() {
        return suggestedSets;
    }

    public int getReps() {
        return suggestedReps;
    }
}