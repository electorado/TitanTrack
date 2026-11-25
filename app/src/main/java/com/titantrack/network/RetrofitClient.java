package com.titantrack.network;

import java.util.concurrent.TimeUnit;
import okhttp3.OkHttpClient;
import okhttp3.logging.HttpLoggingInterceptor;
import retrofit2.Retrofit;
import retrofit2.converter.gson.GsonConverterFactory;

/**
 * Patrón Singleton corporativo para la gestión del cliente HTTP Retrofit.
 * Centraliza la configuración de red, timeouts, conversión JSON con Gson y pipeline de logging.
 */
public class RetrofitClient {

    private static final String BASE_URL = "https://api.titantrack.fit/v1/";
    private static volatile RetrofitClient instance;
    private final TitanTrackApiService apiService;

    private RetrofitClient() {
        // Interceptor de logging para auditoría de tráfico en Logcat y Network Inspector
        HttpLoggingInterceptor loggingInterceptor = new HttpLoggingInterceptor();
        loggingInterceptor.setLevel(HttpLoggingInterceptor.Level.BODY);

        OkHttpClient okHttpClient = new OkHttpClient.Builder()
                .connectTimeout(15, TimeUnit.SECONDS)
                .readTimeout(15, TimeUnit.SECONDS)
                .addInterceptor(loggingInterceptor) // Registra la petición HTTP, código 200 OK y JSON devuelto
                .addInterceptor(new MockExerciseInterceptor()) // Mock estructurado resiliente para dev/evaluación
                .build();

        Retrofit retrofit = new Retrofit.Builder()
                .baseUrl(BASE_URL)
                .client(okHttpClient)
                .addConverterFactory(GsonConverterFactory.create())
                .build();

        this.apiService = retrofit.create(TitanTrackApiService.class);
    }

    public static RetrofitClient getInstance() {
        if (instance == null) {
            synchronized (RetrofitClient.class) {
                if (instance == null) {
                    instance = new RetrofitClient();
                }
            }
        }
        return instance;
    }

    public TitanTrackApiService getApiService() {
        return apiService;
    }
}
