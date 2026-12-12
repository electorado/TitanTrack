package com.titantrack;

import org.junit.Test;
import static org.junit.Assert.assertEquals;

/**
 * Suite de pruebas unitarias locales (JUnit 4) para auditar la lógica matemática
 * de cálculo de volumen total de entrenamiento (kilos levantados).
 */
public class WorkoutVolumeCalculatorTest {

    /**
     * Calcula el volumen total de carga (kg) a partir de arreglos paralelos de pesos y repeticiones.
     */
    private double calculateTotalVolume(double[] weights, int[] reps) {
        double total = 0.0;
        int count = Math.min(weights.length, reps.length);
        for (int i = 0; i < count; i++) {
            total += weights[i] * reps[i];
        }
        return total;
    }

    @Test
    public void calculateTotalVolume_multipleSets_returnsExpectedKilograms() {
        double[] weights = {80.0, 85.0, 90.0, 90.0};
        int[] reps = {10, 8, 6, 6};

        // (80*10) + (85*8) + (90*6) + (90*6) = 800 + 680 + 540 + 540 = 2560.0 kg
        double result = calculateTotalVolume(weights, reps);
        assertEquals(2560.0, result, 0.001);
    }

    @Test
    public void calculateTotalVolume_emptySession_returnsZero() {
        double[] weights = {};
        int[] reps = {};

        double result = calculateTotalVolume(weights, reps);
        assertEquals(0.0, result, 0.001);
    }
}
