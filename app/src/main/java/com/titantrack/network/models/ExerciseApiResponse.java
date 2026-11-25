package com.titantrack.network.models;

import com.google.gson.annotations.SerializedName;
import java.util.List;

public class ExerciseApiResponse {

    @SerializedName("status")
    private String status;

    @SerializedName("count")
    private int count;

    @SerializedName("results")
    private List<ExerciseDto> results;

    public ExerciseApiResponse() {
        // Constructor vacío para deserialización de Gson
    }

    public ExerciseApiResponse(String status, int count, List<ExerciseDto> results) {
        this.status = status;
        this.count = count;
        this.results = results;
    }

    public String getStatus() {
        return status;
    }

    public void setStatus(String status) {
        this.status = status;
    }

    public int getCount() {
        return count;
    }

    public void setCount(int count) {
        this.count = count;
    }

    public List<ExerciseDto> getResults() {
        return results;
    }

    public void setResults(List<ExerciseDto> results) {
        this.results = results;
    }
}
