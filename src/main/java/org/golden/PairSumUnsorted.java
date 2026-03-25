package org.golden;

import java.util.HashMap;
import java.util.Map;

public class PairSumUnsorted {

    /*El Problema:
    Tenemos un array `[3, 5, 2, 8, 1]` y queremos encontrar dos números que sumen `10`.*/

    public static void main(String args[]) {
        int[] nums = {3, 5, 2, 8, 1};
        int target = 10;

        int[] result = findPair(nums, target);

        if (result.length == 2) {
            System.out.println("\n=== RESULTADO ===");
            System.out.println("Posiciones: " + result[0] + " y " + result[1]);
            System.out.println("Números: " + nums[result[0]] + " + " + nums[result[1]] + " = " + target);
        }
    }

    public static int[] findPair(int[] nums, int target) {

        Map<Integer, Integer> mapStore = new HashMap<>();

        //3, 5, 2, 8, 1
        for (int i = 0; i < nums.length; i++) {
            int currentNumber = nums[i];
            int neededNumber = target - currentNumber;

            if(mapStore.containsKey(neededNumber)){
                int firstIndex = mapStore.get(i);
                return new int[]{firstIndex, i};
            }
            mapStore.put(currentNumber, i);
        }
        return new int[]{};
    }
}
