package com.adventofcode.day2;

import com.adventofcode.common.Pair;

import java.util.Arrays;
import java.util.Comparator;
import java.util.HashMap;
import java.util.Map;
import java.util.stream.Collectors;

class Robot {
    long travel(String program) {
        return execute(program);
    }

    long rearrangeAndTravel(String program) {
        Map<Pair<Character>, Integer> distances = getDistances();
        String maxProgram = Arrays.stream(program.split(""))
                .sorted(Comparator.comparing((String a) -> distances.get(new Pair<>('r', a.charAt(0)))).reversed())
                .collect(Collectors.joining());

        return execute(maxProgram);
    }

    private static long execute(String program) {
        Map<Pair<Character>, Integer> distances = getDistances();
        long distance = 0L;
        char current = 'r';

        for (int i = 0; i < program.length(); i++) {
            distance += distances.get(new Pair<>(current, program.charAt(i)));
            current = program.charAt(i);
        }

        return distance;
    }

    private static Map<Pair<Character>, Integer> getDistances() {
        String waypoints = "roygbvroygbv";
        Map<Pair<Character>, Integer> distances = new HashMap<>();
        for (int i = 0; i < waypoints.length(); i++) {
            for (int j = i + 1; j < waypoints.length(); j++) {
                distances.putIfAbsent(new Pair<>(waypoints.charAt(i), waypoints.charAt(j)), j - i);
            }
        }
        return distances;
    }
}