package com.titantrack.models;

public class Excercise {
    private String id;
    private String name;
    private String muscleGroup;
    private int sets;
    private int reps;
    private int iconResId;

    //Constructor
    public Excercise(String id, String name, String muscleGroup, int sets, int reps, int iconResId) {
        this.id = id;
        this.name = name;
        this.muscleGroup = muscleGroup;
        this.sets = sets;
        this.reps = reps;
        this.iconResId = iconResId;
    }

    //Getters

    public String getId() {
        return id;
    }

    public String getName() {
        return name;
    }

    public String getMuscleGroup() {
        return muscleGroup;
    }

    public int getSets() {
        return sets;
    }

    public int getReps() {
        return reps;
    }

    public int getIconResId() {
        return iconResId;
    }
}
