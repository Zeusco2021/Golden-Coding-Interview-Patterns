package org.golden;

import java.util.*;

public class TripletSum {

    public static List<List<Integer>> findTriplets(int[] nums) {
        List<List<Integer>> result = new ArrayList<>();

        // PASO 1: Ordenamos el array (necesario para two pointers)
        Arrays.sort(nums);
        System.out.println("Array ordenado: " + Arrays.toString(nums));

        // PASO 2: Fijamos el primer número
        //System.out.println("nums.length - 2" + nums.length - 2);

        for (int i = 0; i < nums.length - 2; i++) {

            // Evitamos duplicados
            if (i > 0 && nums[i] == nums[i-1]) {
                continue;
            }

            // PASO 3: Configuramos two pointers para encontrar -nums[i]
            int left = i + 1;
            int right = nums.length - 1;
            int target = -nums[i]; // Buscamos dos números que sumen esto

            System.out.println("\n Buscando dos números que sumen " + target +
                    " para el número fijo " + nums[i]);

            while (left < right) {
                int currentSum = nums[left] + nums[right];

                if (currentSum == target) {
                    // Encontramos un triplete
                    result.add(Arrays.asList(nums[i], nums[left], nums[right]));
                    System.out.println("  ✓ Encontrado: " + nums[i] + " + " +  nums[left] + " + " + nums[right] + " = 0");

                    // Movemos punteros evitando duplicados
                    left++;
                    right--;

                    while (left < right && nums[left] == nums[left-1]) left++;
                    while (left < right && nums[right] == nums[right+1]) right--;
                }
                else if (currentSum < target) {
                    left++; // Necesitamos suma más grande
                }
                else {
                    right--; // Necesitamos suma más pequeña
                }
            }
        }

        return result;
    }

    public static void main(String[] args) {
        int[] nums = {-1, 0, 1, 2, -1, -4};
        List<List<Integer>> triplets = findTriplets(nums);

        System.out.println("\n=== RESULTADO FINAL ===");
        System.out.println("Todos los tripletes que suman cero:");
        for (List<Integer> triplet : triplets) {
            System.out.println(triplet);
        }
    }
}