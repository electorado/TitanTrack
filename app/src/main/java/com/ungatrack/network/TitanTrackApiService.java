package com.ungatrack.network;

import com.ungatrack.network.models.ExerciseApiResponse;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Headers;

public interface UngaTrackApiService {

    /**
     * Solicitud HTTP GET asíncrona para obtener el catálogo global de ejercicios.
     * Retorna un objeto Call tipado para ejecución en hilos secundarios (non-blocking).
     */
    @Headers({
            "Accept: application/json",
            "User-Agent: UngaTrack-Android/1.0"
    })
    @GET("exercises")
    Call<ExerciseApiResponse> getExercisesCatalog();
}
