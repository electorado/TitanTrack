package com.titantrack.network;

import com.titantrack.network.models.ExerciseApiResponse;
import retrofit2.Call;
import retrofit2.http.GET;
import retrofit2.http.Headers;

public interface TitanTrackApiService {

    /**
     * Solicitud HTTP GET asíncrona para obtener el catálogo global de ejercicios.
     * Retorna un objeto Call tipado para ejecución en hilos secundarios (non-blocking).
     */
    @Headers({
            "Accept: application/json",
            "User-Agent: TitanTrack-Android/1.0"
    })
    @GET("exercises")
    Call<ExerciseApiResponse> getExercisesCatalog();
}
