package com.adventofcode.day12;

import com.adventofcode.common.Direction;
import com.adventofcode.common.Pair;

import java.util.ArrayList;
import java.util.Comparator;
import java.util.HashMap;
import java.util.HashSet;
import java.util.List;
import java.util.Map;
import java.util.PriorityQueue;
import java.util.Set;

import static com.adventofcode.common.Direction.*;

class Workshop {
    long resolve(Map<String, Room> rooms, int expansions) {
        Map<String, Set<Path>> pathsByRoom = new HashMap<>();
        rooms.values().forEach(r -> pathsByRoom.put(r.name(), findMundanePaths(r)));
        return findShortest(rooms, pathsByRoom, 1, expansions + 2, "T");
    }

    Long findShortest(Map<String, Room> rooms, Map<String, Set<Path>> pathsByRoom, int level, int maxLevel, String targetRoom) {
        if (level == maxLevel) {
            return pathsByRoom.get(targetRoom).stream()
                    .filter(p -> p.connectsLeftAndRightEdge(Math.powExact((long) rooms.get(targetRoom).mundane().width(), maxLevel)))
                    .mapToLong(Path::length)
                    .min().getAsLong();
        } else {
            Map<String, Set<Path>> nextPathsByRoom = new HashMap<>();
            for (Room room : rooms.values()) {
                long currentSize = Math.powExact((long) room.mundane().width(), level);
                nextPathsByRoom.put(room.name(), findRecursivePaths(pathsByRoom, room, currentSize));
            }
            return findShortest(rooms, nextPathsByRoom, level + 1, maxLevel, targetRoom);
        }
    }

    Set<Path> findRecursivePaths(Map<String, Set<Path>> pathsByRoom, Room room, long currentSize) {
        Set<Path> result = new HashSet<>();
        Map<Pair<Long>, Map<Pair<Long>, Long>> graph = new HashMap<>();

        for (int i = 0; i < room.recursive().width(); i++) {
            for (int j = 0; j < room.recursive().width(); j++) {
                for (Path p : pathsByRoom.get(room.recursive().at(i, j))) {
                    Path o = p.offset(new Pair<>(i * currentSize, j * currentSize));
                    graph.computeIfAbsent(o.start, x -> new HashMap<>()).put(o.end, Math.min(o.length, graph.get(o.start).getOrDefault(o.end, Long.MAX_VALUE)));
                    graph.computeIfAbsent(o.end, x -> new HashMap<>()).put(o.start, Math.min(o.length, graph.get(o.end).getOrDefault(o.start, Long.MAX_VALUE)));
                }
            }
        }

        for (Pair<Long> a : List.copyOf(graph.keySet())) {
            for (Direction d : List.of(LEFT, TOP, RIGHT, DOWN)) {
                Pair<Long> b = d.moveFromLong(a);
                if (graph.containsKey(b)) {
                    graph.get(a).merge(b, 1L, Math::min);
                }
            }
        }

        for (Pair<Long> edgeEntry : graph.keySet().stream().filter(p -> p.a() == 0 || p.b() == 0
                || p.a() == room.mundane().width() * currentSize - 1 || p.b() == room.mundane().width() * currentSize - 1).toList()) {
            Map<Pair<Long>, Long> distances = new HashMap<>();
            PriorityQueue<Distance> Q = new PriorityQueue<>(Comparator.comparingLong(Distance::length));
            distances.put(edgeEntry, 0L);
            Q.add(new Distance(edgeEntry, 0L));
            while (!Q.isEmpty()) {
                Distance current = Q.poll();
                if (current.length <= distances.get(current.from)) {
                    for (Distance to : graph.get(current.from).entrySet().stream().map(x -> new Distance(x.getKey(), x.getValue())).toList()) {
                        if (current.length + to.length < distances.getOrDefault(to.from, Long.MAX_VALUE)) {
                            Q.add(new Distance(to.from, to.length + current.length));
                            distances.put(to.from, to.length + current.length);
                        }
                    }
                }
            }

            for (Pair<Long> edgeTarget : distances.keySet().stream().filter(p -> p.a() == 0 || p.b() == 0
                    || p.a() == room.mundane().width() * currentSize - 1 || p.b() == room.mundane().width() * currentSize - 1).toList()) {
                Path candidate = new Path(edgeEntry, edgeTarget, distances.get(edgeTarget));
                if (distances.get(edgeTarget) > 0 && !result.contains(candidate)) {
                    result.add(candidate);
                }
            }

        }

        return result;
    }

    record Distance(Pair<Long> from, long length) {
    }

    private static boolean isOnEdge(Pair<Long> p, long size) {
        return p.a() == 0 || p.b() == 0 || p.a() == size - 1 || p.b() == size - 1;
    }


    Set<Path> findMundanePaths(Room room) {
        Set<Path> result = new HashSet<>();
        int size = room.mundane().width();
        List<Pair<Integer>> entries = room.mundane().streamIndices()
                .filter(i -> i.a().equals(0) || i.b().equals(0) || i.a().equals(size - 1) || i.b().equals(size - 1))
                .filter(i -> ".".equals(room.mundane().at(i)))
                .toList();

        for (Pair<Integer> entry : entries) {
            Map<Pair<Integer>, Long> distances = new HashMap<>();
            Set<Pair<Integer>> seen = new HashSet<>();
            List<Pair<Integer>> Q = new ArrayList<>();

            distances.put(entry, 0L);
            Q.add(entry);

            while (!Q.isEmpty()) {
                Pair<Integer> node = Q.removeFirst();
                seen.add(node);

                room.mundane().streamAdjacentIndices(node, List.of(LEFT, TOP, RIGHT, DOWN))
                        .filter(i -> !seen.contains(i))
                        .filter(i -> ".".equals(room.mundane().at(i)))
                        .forEach(i -> {
                            if (distances.getOrDefault(i, Long.MAX_VALUE) > distances.get(node) + 1) {
                                distances.put(i, distances.get(node) + 1);
                            }
                            Q.add(i);
                        });
            }

            distances.keySet().forEach(d -> {
                Long length = distances.get(d);
                if (length > 0) {
                    Path p = new Path(new Pair<>((long) entry.a(), (long) entry.b()), new Pair<>((long) d.a(), (long) d.b()), length);
                    if (p.reachingEdge(room.mundane().width())
                            && !result.contains(new Path(new Pair<>((long) d.a(), (long) d.b()), new Pair<>((long) entry.a(), (long) entry.b()), length))) {
                        result.add(p);
                    }
                }
            });
        }
        return result;
    }

    record Path(Pair<Long> start, Pair<Long> end, long length) {
        Path addToLength(long l) {
            return new Path(start, end, length + l);
        }

        boolean reachingEdge(long roomSize) {
            boolean startAtEdge = (start.a().equals(0L) || start.a().equals(roomSize - 1L) || start.b().equals(0L) || start.b().equals(roomSize - 1L));
            boolean endAtEdge = (end.a().equals(0L) || end.a().equals(roomSize - 1L) || end.b().equals(0L) || end.b().equals(roomSize - 1L));
            return startAtEdge && endAtEdge;
        }

        boolean connectsLeftAndRightEdge(long roomSize) {
            return (start.a().equals(0L) && end.a().equals(roomSize - 1L))
                    || (end.a().equals(0L) && start.a().equals(roomSize - 1L));
        }

        Path offset(Pair<Long> offset) {
            return new Path(
                    new Pair<Long>(start.a() + offset.a(), start.b() + offset.b()),
                    new Pair<Long>(end.a() + offset.a(), end.b() + offset.b()),
                    length
            );
        }
    }
}