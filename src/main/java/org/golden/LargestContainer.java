package org.golden;

import java.util.Arrays;

public class LargestContainer {

    public static int maxArea(int[] height) {
        // PASO 1: Inicializamos punteros
        int left = 0;
        int right = height.length - 1;
        int maxWater = 0;


        System.out.println("Buscando el contenedor con más agua...");
        System.out.println("Alturas: " + Arrays.toString(height));
        System.out.println("Posiciones: 0  1  2  3  4  5  6  7  8\n");

        int step = 1;

        // PASO 2: Movemos punteros hacia el centro
        while (left < right) {
            // Calculamos el ancho (distancia entre punteros)
            int width = right - left;

            // Calculamos la altura (la más baja de las dos)
            int minHeight = Math.min(height[left], height[right]);

            // Calculamos el área
            int area = width * minHeight;

            System.out.println("Paso " + step++ + ":");
            System.out.println("  left=" + left + " (altura " + height[left] + "), right=" + right + " (altura " + height[right] + ")");
            System.out.println("  Ancho: " + width + ", Altura mínima: " + minHeight);
            System.out.println("  Área de este contenedor: " + area);

            // Actualizamos el máximo
            maxWater = Math.max(maxWater, area);

            // Movemos el puntero con la altura más pequeña
            // (porque mantener el más alto podría dar mejor área)
            if (height[left] < height[right]) {
                System.out.println("  → Movemos left hacia la derecha (era más bajo)");
                left++;
            } else {
                System.out.println("  → Movemos right hacia la izquierda (era más bajo)");
                right--;
            }

            System.out.println("  Máximo hasta ahora: " + maxWater + "\n");
        }

        return maxWater;
    }

    public static void main(String[] args) {
        int[] heights = {1, 8, 6, 2, 5, 4, 8, 3, 7};
        int result = maxArea(heights);

        System.out.println("=== RESULTADO ===");
        System.out.println("La máxima cantidad de agua que podemos guardar es: " + result);

        // Visualización del resultado óptimo
        System.out.println("\nEl contenedor óptimo es entre:");
        System.out.println("  Posición 1 (altura 8) y Posición 8 (altura 7)");
        System.out.println("  Ancho = 7, Altura mínima = 7");
        System.out.println("  Área = 7 × 7 = " + (7*7));
    }
}
