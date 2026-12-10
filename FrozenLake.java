package com.adventofcode.day10;

import com.adventofcode.common.Pair;
import com.adventofcode.common.StringMatrix;

import java.util.*;

class FrozenLake {
    long resolve(List<StringMatrix> regions) {
        return regions.stream().mapToLong(this::findMin).reduce((a, b) -> a * b).orElseThrow();
    }

    private long findMin(StringMatrix region) {
        System.out.println("Processing region " + region.streamIndices().count());
        List<Pair<Integer>> robots = region.streamIndices().filter(i -> "@".equals(region.at(i))).sorted(Comparator.comparingInt(Pair<Integer>::a).thenComparing(Pair::b)).toList();
        List<Pair<Integer>> shelters = region.streamIndices().filter(i -> "S".equals(region.at(i))).sorted(Comparator.comparingInt(Pair<Integer>::a).thenComparing(Pair::b)).toList();

        Map<Pair<Integer>, Map<Pair<Integer>, Long>> distanceToShelterByRobot = new HashMap<>();

        for (Pair<Integer> robot : robots) {
            distanceToShelterByRobot.putIfAbsent(robot, new HashMap<>());
            for (Pair<Integer> shelter : shelters) {
                distanceToShelterByRobot.get(robot).put(shelter, shortestPath(robot, shelter, region));
            }
        }

        return minCombination(distanceToShelterByRobot, robots, shelters, 0, new ArrayList<>());
    }

    long minCombination(Map<Pair<Integer>, Map<Pair<Integer>, Long>> distanceToShelterByRobot, List<Pair<Integer>> robots, List<Pair<Integer>> shelters, int position, List<Integer> indices) {
        if (position == robots.size()) {
            long sum = 0L;
            for (int i = 0; i < robots.size(); i++) {
                sum += distanceToShelterByRobot.get(robots.get(i)).get(shelters.get(indices.get(i)));
            }
            return sum;
        } else {
            List<Long> mins = new ArrayList<>();
            for (int i = 0; i < robots.size(); i++) {
                if (!indices.contains(i)) {
                    if(distanceToShelterByRobot.get(robots.get(position)).get(shelters.get(i)) >= Integer.MAX_VALUE) continue;
                    List<Integer> newIndices = new ArrayList<>(indices);
                    newIndices.add(i);
                    mins.add(minCombination(distanceToShelterByRobot, robots, shelters, position + 1, newIndices));
                }
            }
            return mins.stream().mapToLong(Long::valueOf).min().getAsLong();
        }
    }

    private long shortestPath(Pair<Integer> from, Pair<Integer> to, StringMatrix map) {
        Set<Pair<Integer>> seen = new HashSet<>();
        Map<Pair<Integer>, Long> distances = new HashMap();

        PriorityQueue<Pair<Integer>> Q = new PriorityQueue<>(Comparator.comparingLong(a -> distance(from, a)));

        map.streamIndices().forEach(i -> distances.put(i, (long)Integer.MAX_VALUE));
        distances.put(from, 0L);
        Q.add(from);

        while (!Q.isEmpty()) {
            Pair<Integer> nearest = Q.poll();
            seen.add(nearest);

            List<Pair<Integer>> neighbours = map.streamAdjacentIndices(nearest)
                    .filter(n -> !seen.contains(n) && (".".equals(map.at(n)) || "S".equals(map.at(n))))
                    .toList();

            neighbours.forEach(n -> distances.put(n, Math.min(distances.get(n), distances.get(nearest) + 1)));
            Q.addAll(neighbours);
        }

        return distances.get(to);
    }

    private long distance(Pair<Integer> from, Pair<Integer> to) {
        return Math.abs(from.a() - to.a()) + Math.abs(from.b() - to.b());
    }
}