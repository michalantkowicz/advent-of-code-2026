package com.adventofcode.day9;

import com.adventofcode.common.Direction;
import com.adventofcode.common.Pair;
import com.adventofcode.common.StringMatrix;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedList;
import java.util.List;
import java.util.Map;
import java.util.Set;

import static com.adventofcode.common.Direction.*;

class MainBoard {
    private static final Map<Direction, List<String>> open = Map.of(
            LEFT, List.of(".", "F", "L", "-"),
            RIGHT, List.of(".", "7", "J", "-"),
            TOP, List.of(".", "F", "7", "|"),
            DOWN, List.of(".", "J", "L", "|")
    );

    private static final Map<String, Long> costs = Map.of(
            "|", 2L,
            "-", 3L,
            "F", 5L,
            "7", 7L,
            "L", 11L,
            "J", 13L,
            ".", 0L,
            "#", 0L
    );

    private static final Map<Pair<Direction>, String> tiles = new HashMap<>();

    static {
        tiles.put(new Pair<>(LEFT, TOP), "J");
        tiles.put(new Pair<>(TOP, LEFT), "J");
        tiles.put(new Pair<>(TOP, RIGHT), "L");
        tiles.put(new Pair<>(RIGHT, TOP), "L");
        tiles.put(new Pair<>(RIGHT, DOWN), "F");
        tiles.put(new Pair<>(DOWN, RIGHT), "F");
        tiles.put(new Pair<>(DOWN, LEFT), "7");
        tiles.put(new Pair<>(LEFT, DOWN), "7");
        tiles.put(new Pair<>(TOP, DOWN), "|");
        tiles.put(new Pair<>(DOWN, TOP), "|");
        tiles.put(new Pair<>(LEFT, RIGHT), "-");
        tiles.put(new Pair<>(RIGHT, LEFT), "-");
    }

    long calculatePrintTime(StringMatrix board) {
        return getCost(fix(board));
    }

    long calculatePrintTimeOfFullyFixed(StringMatrix board) {
        return calculatePrintTimeOfFullyFixed(board, null, new HashSet<>());
    }

    private long calculatePrintTimeOfFullyFixed(StringMatrix board, Pair<Integer> guessed, Set<Cycle> cycles) {
        board = fix(board);

        if (guessed != null && hasSmallCycle(board, guessed, cycles)) {
            return Long.MAX_VALUE;
        }

        if (isFullyFixed(board)) {
            for(String line : prettyPrint(board).lines) {
                System.out.println(line);
            }
            return getCost(board);
        } else {
            StringMatrix finalBoard = board;
            Pair<Integer> firstDamaged = board.streamIndices().filter(i -> ".".equals(finalBoard.at(i))).findFirst().get();
            for (String s : getAllowedTiles(board, firstDamaged)) {
                StringMatrix candidateBoard = new StringMatrix(board);
                candidateBoard.set(firstDamaged.a(), firstDamaged.b(), s);

                long candidateCost = calculatePrintTimeOfFullyFixed(candidateBoard, firstDamaged, new HashSet<>(cycles));
                if (candidateCost < Long.MAX_VALUE) {
                    return candidateCost;
                }
            }
            return Long.MAX_VALUE;
        }
    }

    private StringMatrix fix(StringMatrix board) {
        while (true) {
            StringMatrix nextBoard = new StringMatrix(board);
            StringMatrix finalBoard = board;

            for (Pair<Integer> tile : board.streamIndices().toList()) {
                if (".".equals(board.at(tile))) {
                    List<Pair<Integer>> openNeighbours = board.streamAdjacentIndices(tile, List.of(LEFT, TOP, RIGHT, DOWN))
                            .filter(n -> open.get(Direction.detect(tile, n)).contains(finalBoard.at(n)))
                            .toList();
                    List<Direction> directions = openNeighbours.stream().map(n -> Direction.detect(tile, n)).toList();

                    if (openNeighbours.size() == 2) {
                        Pair<Direction> tileDirection = new Pair<>(directions.get(0), directions.get(1));
                        nextBoard.set(tile.a(), tile.b(), tiles.get(tileDirection));
                    } else {
                        List<Pair<Integer>> nonDamagedNeighbours = openNeighbours.stream().filter(n -> !".".equals(finalBoard.at(n))).toList();
                        List<Direction> nonDamagedDirections = nonDamagedNeighbours.stream().map(n -> Direction.detect(tile, n)).toList();

                        if (nonDamagedNeighbours.size() == 2) {
                            Pair<Direction> tileDirection = new Pair<>(nonDamagedDirections.get(0), nonDamagedDirections.get(1));
                            nextBoard.set(tile.a(), tile.b(), tiles.get(tileDirection));
                        } else {
                            nextBoard.set(tile.a(), tile.b(), ".");
                        }
                    }
                } else {
                    nextBoard.set(tile.a(), tile.b(), board.at(tile));
                }
            }
            if (board.toString().equals(nextBoard.toString())) {
                break;
            } else {
                board = nextBoard;
            }
        }

        return board;
    }

    private long getCost(StringMatrix board) {
        return board.streamIndices().mapToLong(i -> costs.get(board.at(i)) * (1 + i.b() + (i.a() * 1000L))).sum();
    }

    private boolean isFullyFixed(StringMatrix board) {
        return !board.toString().contains(".");
    }

    private Set<String> getAllowedTiles(StringMatrix board, Pair<Integer> tile) {
        List<Pair<Integer>> openNeighbours = board.streamAdjacentIndices(tile, List.of(LEFT, TOP, RIGHT, DOWN))
                .filter(n -> open.get(Direction.detect(tile, n)).contains(board.at(n)))
                .toList();
        List<Direction> directions = openNeighbours.stream().map(n -> Direction.detect(tile, n)).toList();
        List<Pair<Integer>> nonDamagedNeighbours = openNeighbours.stream().filter(n -> !".".equals(board.at(n))).toList();
        List<Direction> nonDamagedDirections = nonDamagedNeighbours.stream().map(n -> Direction.detect(tile, n)).toList();

        Set<String> result = new HashSet<>();
        for (int i = 0; i < directions.size(); i++) {
            for (int j = i + 1; j < directions.size(); j++) {
                if (!nonDamagedDirections.isEmpty() && !nonDamagedDirections.contains(directions.get(i)) && !nonDamagedDirections.contains(directions.get(j))) {
                    continue;
                }
                result.add(tiles.get(new Pair<>(directions.get(i), directions.get(j))));
            }
        }
        return result;
    }

    private boolean hasSmallCycle(StringMatrix board, Pair<Integer> start, Set<Cycle> cycles) {
        Set<Cycle> merged = new HashSet<>();
        List<Cycle> cc = new ArrayList<>(cycles);
        for(int i = 0; i < cc.size(); i++) {
            boolean anyMerged = false;
            for(int j = 1; j < cc.size(); j++) {
                for(Pair<Integer> p : cc.get(j).nodes) {
                    if (cc.get(i).nodes.contains(p)) {
                        Set<Pair<Integer>> mergedNodes = new HashSet<>();
                        mergedNodes.addAll(cc.get(i).nodes);
                        mergedNodes.addAll(cc.get(j).nodes);
                        merged.add(new Cycle(mergedNodes));
                        anyMerged = true;
                        continue;
                    }
                    merged.add(cc.get(j));
                }
            }
            if(!anyMerged) merged.add(cc.get(i));
        }
        
        cycles = merged;
        
        List<Direction> directions = tiles.entrySet().stream()
                .filter(e -> e.getValue().equals(board.at(start)))
                .map(e -> e.getKey().a())
                .toList();

        for(Cycle cycle : cycles) {
            if((cycle.nodes.contains(directions.get(0).moveFrom(start)) && cycle.nodes.contains(directions.get(1).moveFrom(start)))
            || (cycle.nodes.contains(directions.get(1).moveFrom(start)) && cycle.nodes.contains(directions.get(0).moveFrom(start)))) {
                if(cycle.nodes.size() + 1 == board.streamIndices().filter(i -> !"#".equals(board.at(i))).count()) {
                    return false;
                } else {
                    cycles.remove(cycle);
                    Set<Pair<Integer>> newNodes = new HashSet<>(cycle.nodes);
                    newNodes.add(directions.get(0).moveFrom(start));
                    cycles.add(new Cycle(newNodes));
                    return true;
                }
            } else if (cycle.nodes.contains(directions.get(0).moveFrom(start))) {
                cycles.remove(cycle);
                Set<Pair<Integer>> newNodes = new HashSet<>(cycle.nodes);
                newNodes.add(directions.get(0).moveFrom(start));
                cycles.add(new Cycle(newNodes));
                return false;
            } else if (cycle.nodes.contains(directions.get(1).moveFrom(start))) {
                cycles.remove(cycle);
                Set<Pair<Integer>> newNodes = new HashSet<>(cycle.nodes);
                newNodes.add(directions.get(1).moveFrom(start));
                cycles.add(new Cycle(newNodes));
                return false;
            }
        }

        Direction from = directions.getFirst();
        Pair<Integer> position = from.moveFrom(start);
        
        Set<Pair<Integer>> nodes = new HashSet<>();
        nodes.add(start);
        nodes.add(position);
        
        while (!position.equals(start)) {
            if (".".equals(board.at(position))) {
                if(cycles.stream().noneMatch(c -> c.nodes.containsAll(nodes))) {
                    List<Cycle> toBeRemoved = cycles.stream().filter(c -> nodes.containsAll(c.nodes)).toList();
                    toBeRemoved.forEach(cycles::remove);
                    cycles.add(new Cycle(nodes));
                }
                return false;
            }
            Direction finalFrom = from;
            Pair<Integer> finalPosition = position;
            from = tiles.entrySet().stream()
                    .filter(e -> e.getValue().equals(board.at(finalPosition)))
                    .map(e -> e.getKey().a())
                    .filter(d -> !finalFrom.turnAround().equals(d))
                    .findAny().get();
            position = from.moveFrom(position);
            nodes.add(position);
        }
        return nodes.size() != board.streamIndices().filter(i -> !"#".equals(board.at(i))).count();
    }

    private static StringMatrix prettyPrint(StringMatrix board) {
        StringMatrix pretty = new StringMatrix(board);
        board.streamIndices().forEach(i -> {
                    String c = board.at(i);
                    String t = switch (c) {
                        case "F" -> "┌";
                        case "L" -> "└";
                        case "J" -> "┘";
                        case "7" -> "┐";
                        case "-" -> "─";
                        case "|" -> "│";
                        case "." -> ".";
                        default -> "?";
                    };
                    pretty.set(i.a(), i.b(), t);
                }
        );
        return pretty;
    }
    
    record Cycle(Set<Pair<Integer>> nodes) {
    }
}