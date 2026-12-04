package Dailytask.Day10;

import java.util.*;

public class MemoryManagementLab {

    private static long concat(int n) {
        long t = System.nanoTime();
        String s = "";
        for (int i = 0;i<n;i++)s + = i;
        return System.nanoTime() - t;
    }

    private static long builder(int n) {
        long t = System.nanoTime();
        StringBuilder s = new StringBuilder();
        for (int i = 0;i<n;i++)s.append(i);
        return System.nanoTime() - t;
    }

    public static void main(String[] args) {

        Runtime r = Runtime.getRuntime();

        System.out.println("Max heap: " + r.maxMemory() + " bytes");

        System.out.println("Used heap: " + (r.totalMemory() - r.freeMemory()) + " bytes");

        List<Integer> values = new ArrayList<>();
        for (int i = 0;i<100000;i++)values.add(i);

        System.out.println("List size: " + values.size());

        System.out.println("127 cached identity: " + (Integer.valueOf(127) == Integer.valueOf(127)));

        System.out.println("128 cached identity: " + (Integer.valueOf(128) == Integer.valueOf(128)));

        System.out.println("String + time: " + concat(5000) + " ns");

        System.out.println("StringBuilder time: " + builder(5000) + " ns");

        values = null;

        System.out.println("Used heap after releasing reference: " + (r.totalMemory() - r.freeMemory()));

        System.out.println("GC runs when the JVM decides it is needed.");

    }

}
