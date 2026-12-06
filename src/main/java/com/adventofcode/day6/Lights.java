package com.adventofcode.day6;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

class Lights {
    long findMiddle(Map<Integer, List<Integer>> graph) {
        List<Map<Integer, Integer>> cornerDistances = graph.entrySet().stream().filter(e -> e.getValue().size() == 2).map(corner -> {
            Map<Integer, Integer> distances = new HashMap<>();
            graph.keySet().forEach(k -> distances.put(k, Integer.MAX_VALUE));
            distances.put(corner.getKey(), 0);
            putDistances(graph, distances);
            return distances;
        }).toList();

        for (int i : graph.keySet()) {
            if (allEquals(cornerDistances.stream().map(d -> d.get(i)).toList())) {
                return i;
            }
        }

        throw new IllegalStateException();
    }

    void drawSquare(Map<Integer, List<Integer>> graph) {
        Integer corner = graph.entrySet().stream().filter(e -> e.getValue().size() == 2).findFirst().get().getKey();
        Map<Integer, Integer> distances = new HashMap<>();
        graph.keySet().forEach(k -> distances.put(k, Integer.MAX_VALUE));
        distances.put(corner, 0);
        putDistances(graph, distances);

        int squareSize = (int) Math.sqrt(graph.size());
        int[][] items = new int[squareSize][squareSize];

        for (int j = 0; j < squareSize; j++) {
            for (int i = 0; i < squareSize; i++) {
                int expectedNeighbours = 4;
                if ((j == 0 && (i == 0 || i == squareSize - 1) || (j == squareSize - 1 && (i == 0 || i == squareSize - 1)))) {
                    expectedNeighbours = 2;
                } else if (j == 0 || j == squareSize - 1) {
                    expectedNeighbours = 3;
                } else if (i == 0 || i == squareSize - 1) {
                    expectedNeighbours = 3;
                }

                List<Integer> neighbours = new ArrayList<>();
                if(i > 0) {
                    neighbours.add(items[i - 1][j]);
                }
                if(j > 0) {
                    neighbours.add(items[i][j - 1]);
                }

                Integer next = nextToPrint(graph, distances, neighbours, expectedNeighbours);
                items[i][j]=next;

                System.out.print(pad(next));
                if(i < squareSize-1) {
                    System.out.print("--");
                }

                distances.remove(next);
            }
            System.out.println();
            System.out.println();
        }
    }

    private Integer nextToPrint(Map<Integer, List<Integer>> graph, Map<Integer, Integer> distances, List<Integer> neighbours, int expectedNeighbours) {
        if (distances.containsValue(0)) {
            return distances.keySet().stream().filter(k -> distances.get(k).equals(0)).findFirst().get();
        }

        return distances.entrySet().stream()
                .filter(e -> graph.get(e.getKey()).containsAll(neighbours))
                .filter(e -> graph.get(e.getKey()).size() == expectedNeighbours)
                .sorted(Comparator.comparingInt(Map.Entry::getValue))
                .map(Map.Entry::getKey)
                .findFirst().get();
    }

    private String pad(int i) {
        String leftPad = "0000";
        String string = String.valueOf(i);
        return leftPad.substring(string.length()) + string;
    }

    void findDistances(Map<Integer, List<Integer>> graph) {
        List<Map<Integer, Integer>> distances123 = graph.entrySet().stream().filter(e -> List.of(1, 2, 3).contains(e.getKey())).map(e -> {
            Map<Integer, Integer> distances = new HashMap<>();
            graph.keySet().forEach(k -> distances.put(k, Integer.MAX_VALUE));
            distances.put(e.getKey(), 0);
            putDistances(graph, distances);
            return distances;
        }).toList();

        for (Map<Integer, Integer> m : distances123) {
            System.out.println(m.entrySet().stream().filter(e -> e.getValue().equals(0)).findFirst().get().getKey() + ": " + m.get(2026));
        }

        for (int i = -100; i <= 100; i++) {
            for (int j = -100; j <= 100; j++) {
                if (
                        Math.abs(47 - i) + Math.abs(30 - j) == 25
                                && Math.abs(29 - i) + Math.abs(59 - j) == 22
                                && Math.abs(56 - i) + Math.abs(35 - j) == 29
                ) {
                    System.out.println("! " + (i) + ", " + (j));
                }
            }
        }
    }

    private void putDistances(Map<Integer, List<Integer>> graph, Map<Integer, Integer> distances) {
        List<Integer> Q = new ArrayList<>(graph.keySet());
        while (!Q.isEmpty()) {
            Integer min = Q.stream().min(Comparator.comparingInt(distances::get)).get();
            Q.remove(min);
            for (int n : graph.get(min)) {
                if (distances.get(n) > distances.get(min) + 1) {
                    distances.put(n, distances.get(min) + 1);
                }
            }
        }
    }

    private boolean allEquals(List<Integer> items) {
        for (int i = 1; i < items.size(); i++) {
            if (!items.get(i).equals(items.get(i - 1))) {
                return false;
            }
        }
        return true;
    }
}