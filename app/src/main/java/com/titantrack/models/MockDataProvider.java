package com.titantrack.models;

import com.titantrack.R;

import java.util.ArrayList;
import java.util.List;

public class MockDataProvider {

    public static List<Excercise> getExcercisesCatalog() {
        List<Excercise> excercises = new ArrayList<>();

        excercises.add(new Excercise("1", "Press de Banca Plano", "Pectoral Mayor", 4, 10, R.drawable.ic_nav_workout));
        excercises.add(new Excercise("2", "Sentadilla Trasera", "Cuádriceps / Glúteo", 4, 8, R.drawable.ic_nav_workout));
        excercises.add(new Excercise("3", "Peso Muerto Convencional", "Cadena Posterior", 3, 6, R.drawable.ic_nav_workout));
        excercises.add(new Excercise("4", "Press Militar con Barra", "Deltoides", 4, 10, R.drawable.ic_nav_workout));
        excercises.add(new Excercise("5", "Dominadas Pronas", "Dorsal Ancho", 4, 8, R.drawable.ic_nav_workout));
        excercises.add(new Excercise("6", "Remo con Barra", "Espalda Media", 4, 10, R.drawable.ic_nav_workout));
        excercises.add(new Excercise("7", "Fondos en Paralelas", "Tríceps / Pectoral", 3, 12, R.drawable.ic_nav_workout));
        excercises.add(new Excercise("8", "Curl de Bíceps con Barra Z", "Bíceps Braquial", 3, 12, R.drawable.ic_nav_workout));
        excercises.add(new Excercise("9", "Elevaciones Laterales", "Deltoides Lateral", 4, 15, R.drawable.ic_nav_workout));
        excercises.add(new Excercise("10", "Prensa de Piernas 45°", "Cuádriceps", 4, 12, R.drawable.ic_nav_workout));
        excercises.add(new Excercise("11", "Extensión de Cuádriceps", "Cuádriceps", 3, 15, R.drawable.ic_nav_workout));
        excercises.add(new Excercise("12", "Curl Femoral Tumbado", "Isquiosurales", 3, 12, R.drawable.ic_nav_workout));

        return excercises;
    }
}
