package com.ungatrack.network;

import androidx.annotation.NonNull;
import java.io.IOException;
import okhttp3.Interceptor;
import okhttp3.MediaType;
import okhttp3.Protocol;
import okhttp3.Request;
import okhttp3.Response;
import okhttp3.ResponseBody;

/**
 * Interceptor de red que garantiza la resiliencia del servicio en entornos de desarrollo y pruebas.
 * Si el servidor remoto no responde o se simula el endpoint estructurado, devuelve una respuesta
 * HTTP 200 OK con payload JSON determinista para inspección en Logcat y Network Inspector.
 */
public class MockExerciseInterceptor implements Interceptor {

    private static final MediaType JSON_MEDIA_TYPE = MediaType.parse("application/json; charset=utf-8");

    private static final String MOCK_JSON_PAYLOAD = "{\n" +
            "  \"status\": \"success\",\n" +
            "  \"count\": 8,\n" +
            "  \"results\": [\n" +
            "    {\n" +
            "      \"id\": 101,\n" +
            "      \"name\": \"Press de Banca Plano con Barra\",\n" +
            "      \"category\": \"Pectoral Mayor\",\n" +
            "      \"description\": \"Ejercicio básico multiarticular de empuje horizontal para hipertrofia y fuerza.\",\n" +
            "      \"suggested_sets\": 4,\n" +
            "      \"suggested_reps\": 10,\n" +
            "      \"image_url\": \"https://cdn.jsdelivr.net/gh/twitter/twemoji@14.0.2/assets/72x72/1f3cb.png\"\n" +
            "    },\n" +
            "    {\n" +
            "      \"id\": 102,\n" +
            "      \"name\": \"Sentadilla Trasera Profunda\",\n" +
            "      \"category\": \"Cuádriceps / Glúteo\",\n" +
            "      \"description\": \"Movimiento rey de tren inferior con activación de extensores de rodilla y cadera.\",\n" +
            "      \"suggested_sets\": 4,\n" +
            "      \"suggested_reps\": 8,\n" +
            "      \"image_url\": \"https://cdn.jsdelivr.net/gh/twitter/twemoji@14.0.2/assets/72x72/1f9b5.png\"\n" +
            "    },\n" +
            "    {\n" +
            "      \"id\": 103,\n" +
            "      \"name\": \"Peso Muerto Convencional\",\n" +
            "      \"category\": \"Cadena Posterior\",\n" +
            "      \"description\": \"Tracción pesada desde el suelo para densidad en erectores espinales e isquios.\",\n" +
            "      \"suggested_sets\": 3,\n" +
            "      \"suggested_reps\": 6,\n" +
            "      \"image_url\": \"https://cdn.jsdelivr.net/gh/twitter/twemoji@14.0.2/assets/72x72/1f3cb.png\"\n" +
            "    },\n" +
            "    {\n" +
            "      \"id\": 104,\n" +
            "      \"name\": \"Press Militar Estricto con Barra\",\n" +
            "      \"category\": \"Deltoides Anterior y Medio\",\n" +
            "      \"description\": \"Empuje vertical de pie con estabilización del core y potencia en hombros.\",\n" +
            "      \"suggested_sets\": 4,\n" +
            "      \"suggested_reps\": 10,\n" +
            "      \"image_url\": \"https://cdn.jsdelivr.net/gh/twitter/twemoji@14.0.2/assets/72x72/1f4aa.png\"\n" +
            "    },\n" +
            "    {\n" +
            "      \"id\": 105,\n" +
            "      \"name\": \"Dominadas Pronadas Lastradas\",\n" +
            "      \"category\": \"Dorsal Ancho\",\n" +
            "      \"description\": \"Tracción vertical para desarrollo de amplitud dorsal y fuerza relativa.\",\n" +
            "      \"suggested_sets\": 4,\n" +
            "      \"suggested_reps\": 8,\n" +
            "      \"image_url\": \"https://cdn.jsdelivr.net/gh/twitter/twemoji@14.0.2/assets/72x72/1f98d.png\"\n" +
            "    },\n" +
            "    {\n" +
            "      \"id\": 106,\n" +
            "      \"name\": \"Remo Pendlay con Barra\",\n" +
            "      \"category\": \"Espalda Media y Romboides\",\n" +
            "      \"description\": \"Tirón horizontal desde el suelo con torso estrictamente paralelo a la tarima.\",\n" +
            "      \"suggested_sets\": 4,\n" +
            "      \"suggested_reps\": 10,\n" +
            "      \"image_url\": \"https://cdn.jsdelivr.net/gh/twitter/twemoji@14.0.2/assets/72x72/1f98d.png\"\n" +
            "    },\n" +
            "    {\n" +
            "      \"id\": 107,\n" +
            "      \"name\": \"Fondos en Paralelas (Dips)\",\n" +
            "      \"category\": \"Tríceps y Pectoral Inferior\",\n" +
            "      \"description\": \"Flexión y extensión de codos sobre barras paralelas para empuje gimnástico.\",\n" +
            "      \"suggested_sets\": 3,\n" +
            "      \"suggested_reps\": 12,\n" +
            "      \"image_url\": \"https://cdn.jsdelivr.net/gh/twitter/twemoji@14.0.2/assets/72x72/1f525.png\"\n" +
            "    },\n" +
            "    {\n" +
            "      \"id\": 108,\n" +
            "      \"name\": \"Curl con Barra Z en Banco Scott\",\n" +
            "      \"category\": \"Bíceps Braquial\",\n" +
            "      \"description\": \"Aislamiento estricto de flexores de codo eliminando el balanceo del torso.\",\n" +
            "      \"suggested_sets\": 3,\n" +
            "      \"suggested_reps\": 12,\n" +
            "      \"image_url\": \"https://cdn.jsdelivr.net/gh/twitter/twemoji@14.0.2/assets/72x72/1f4aa.png\"\n" +
            "    }\n" +
            "  ]\n" +
            "}";

    @NonNull
    @Override
    public Response intercept(@NonNull Chain chain) throws IOException {
        Request request = chain.request();

        try {
            Response response = chain.proceed(request);
            if (response.isSuccessful()) {
                return response;
            }
        } catch (Exception ignored) {
            // Si la red externa no está disponible o falla la resolución DNS, servimos el mock estructurado
        }

        // Simulación controlada de respuesta HTTP 200 OK con JSON Payload
        return new Response.Builder()
                .code(200)
                .message("OK")
                .request(request)
                .protocol(Protocol.HTTP_1_1)
                .body(ResponseBody.create(JSON_MEDIA_TYPE, MOCK_JSON_PAYLOAD))
                .addHeader("content-type", "application/json; charset=utf-8")
                .addHeader("server", "UngaTrack-MockServer/1.0")
                .build();
    }
}
