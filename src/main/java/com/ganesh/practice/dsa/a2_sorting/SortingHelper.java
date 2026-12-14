package com.ganesh.practice.dsa.a2_sorting;

import java.util.Arrays;
import java.util.Random;

public class SortingHelper {
   public  static int[] getIntArray(int n){

        int[] numArr = new int[n]; //{8, 3, 2, 7, 4};
        Random rand = new Random();
        for(int idx =0; idx<n; idx++) {
            numArr[idx] = rand.nextInt(1000);
        }
        printArray(numArr);

        return numArr;
    }

    public static int[] getIntArray(){

        int[] numArr = new int[]{8, 3, 2, 7, 4};

        return numArr;
    }

    public static long logTime(String infoTXT){
        System.out.println("\n");
        long logTimeMS = System.currentTimeMillis();
        System.out.println(infoTXT+" : "+logTimeMS);
        return logTimeMS;
    }

    public static void printArray(int[] numArr){
        System.out.println();
        Arrays.stream(numArr).forEach(val -> System.out.print(" "+val));
        System.out.println();
    }

}
