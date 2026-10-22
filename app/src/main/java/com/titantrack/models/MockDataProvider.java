package com.titantrack.models;

import com.titantrack.R;

import java.util.ArrayList;
import java.util.List;

public class MockDataProvider {

    public static List<Exercise> getExcercisesCatalog() {
        List<Exercise> exercises = new ArrayList<>();

        exercises.add(new Exercise("Press de Banca Plano", "Pectoral Mayor", 4, 10, R.drawable.ic_nav_workout));
        exercises.add(new Exercise( "Sentadilla Trasera", "Cuádriceps / Glúteo", 4, 8, R.drawable.ic_nav_workout));
        exercises.add(new Exercise( "Peso Muerto Convencional", "Cadena Posterior", 3, 6, R.drawable.ic_nav_workout));
        exercises.add(new Exercise( "Press Militar con Barra", "Deltoides", 4, 10, R.drawable.ic_nav_workout));
        exercises.add(new Exercise( "Dominadas Pronas", "Dorsal Ancho", 4, 8, R.drawable.ic_nav_workout));
        exercises.add(new Exercise( "Remo con Barra", "Espalda Media", 4, 10, R.drawable.ic_nav_workout));
        exercises.add(new Exercise( "Fondos en Paralelas", "Tríceps / Pectoral", 3, 12, R.drawable.ic_nav_workout));
        exercises.add(new Exercise( "Curl de Bíceps con Barra Z", "Bíceps Braquial", 3, 12, R.drawable.ic_nav_workout));
        exercises.add(new Exercise( "Elevaciones Laterales", "Deltoides Lateral", 4, 15, R.drawable.ic_nav_workout));
        exercises.add(new Exercise( "Prensa de Piernas 45°", "Cuádriceps", 4, 12, R.drawable.ic_nav_workout));
        exercises.add(new Exercise( "Extensión de Cuádriceps", "Cuádriceps", 3, 15, R.drawable.ic_nav_workout));
        exercises.add(new Exercise( "Curl Femoral Tumbado", "Isquiosurales", 3, 12, R.drawable.ic_nav_workout));

        return exercises;
    }
}
