package com.titantrack.network.models;

import com.google.gson.annotations.SerializedName;
import com.titantrack.R;
import com.titantrack.models.Exercise;

public class ExerciseDto {

    @SerializedName("id")
    private long id;

    @SerializedName("name")
    private String name;

    @SerializedName("category")
    private String category;

    @SerializedName("description")
    private String description;

    @SerializedName("suggested_sets")
    private int suggestedSets;

    @SerializedName("suggested_reps")
    private int suggestedReps;

    @SerializedName("image_url")
    private String imageUrl;

    public ExerciseDto() {
        // Constructor vacío para deserialización de Gson
    }

    public ExerciseDto(long id, String name, String category, String description,
                       int suggestedSets, int suggestedReps, String imageUrl) {
        this.id = id;
        this.name = name;
        this.category = category;
        this.description = description;
        this.suggestedSets = suggestedSets;
        this.suggestedReps = suggestedReps;
        this.imageUrl = imageUrl;
    }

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

    public String getCategory() {
        return category;
    }

    public void setCategory(String category) {
        this.category = category;
    }

    public String getDescription() {
        return description;
    }

    public void setDescription(String description) {
        this.description = description;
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

    public String getImageUrl() {
        return imageUrl;
    }

    public void setImageUrl(String imageUrl) {
        this.imageUrl = imageUrl;
    }

    /**
     * Convierte este DTO remoto en la entidad de dominio Exercise para alimentar adaptadores de vista.
     */
    public Exercise toExercise() {
        Exercise exercise = new Exercise(
                this.id,
                this.name != null ? this.name : "Ejercicio",
                this.category != null ? this.category : "General",
                this.suggestedSets > 0 ? this.suggestedSets : 4,
                this.suggestedReps > 0 ? this.suggestedReps : 10,
                R.drawable.ic_nav_workout
        );
        exercise.setImageUrl(this.imageUrl);
        return exercise;
    }
}
