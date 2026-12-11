package com.adventofcode.day9;

import com.adventofcode.common.Direction;
import com.adventofcode.common.Pair;
import com.adventofcode.common.StringMatrix;

import java.util.ArrayList;
import java.util.Comparator;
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
        return calculatePrintTimeOfFullyFixedInternal(board);
    }

    private Long calculatePrintTimeOfFullyFixedInternal(StringMatrix board) {
        board = fix(board);

        List<Cycle> cycles = findCycles(board);
        if (invalid(board)) return null;
        if (containsSmallLoop(board, cycles)) {
            return null;
        }

        if (isFullyFixed(board)) {
            return getCost(board);
        } else {
            Set<String> allowedTiles = new HashSet<>();
            Pair<Integer> nextGuess = null;

            for (Pair<Integer> candidate : board.streamIndices().toList()) {
                if (!".".equals(board.at(candidate))) continue;
                Set<String> nextAllowedTiles = getAllowedTiles(board, candidate);

                if (nextGuess == null || allowedTiles.size() > nextAllowedTiles.size()) {
                    nextGuess = candidate;
                    allowedTiles = nextAllowedTiles;
                }
            }

            if (nextGuess == null) return null;

            for (String s : allowedTiles) {
                StringMatrix nextBoard = new StringMatrix(board);
                nextBoard.set(nextGuess.a(), nextGuess.b(), s);
                Long printTime = calculatePrintTimeOfFullyFixedInternal(nextBoard);
                if (printTime != null) {
                    return printTime;
                }
            }
        }
        return null;
    }

    boolean invalid(StringMatrix board) {
        return board.streamIndices().filter(i -> !".".equals(board.at(i)) && !"#".equals(board.at(i)))
                .anyMatch(i -> !getAllowedTiles(board, i).contains(board.at(i)));
    }

    boolean containsSmallLoop(StringMatrix board, List<Cycle> cycles) {
        if(cycles.size() == 1 && cycles.getFirst().nodes.size() == board.streamIndices().filter(i -> !"#".equals(board.at(i))).count()) return false;
        cycles.sort(Comparator.comparingInt(c -> c.nodes.size()));
        for (Cycle cycle : cycles) {
            if (cycle.nodes.size() < 4) continue;
            List<Direction> allowedDirections = allowedDirections(board, cycle.nodes.getFirst());
            if (allowedDirections.stream().anyMatch(d -> d.moveFrom(cycle.nodes.getFirst()).equals(cycle.nodes.getLast()))) {
                return true;
            }
        }
        return false;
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
        if (tile.a() == 0) {
            result.remove("-");
            result.remove("7");
            result.remove("J");
        }
        if (tile.a() == board.width() - 1) {
            result.remove("-");
            result.remove("L");
            result.remove("F");
        }
        if (tile.b() == 0) {
            result.remove("|");
            result.remove("L");
            result.remove("J");
        }
        if (tile.b() == board.height() - 1) {
            result.remove("|");
            result.remove("F");
            result.remove("7");
        }
        return result;
    }

    private List<Cycle> findCycles(StringMatrix board) {
        List<Cycle> cycles = new ArrayList<>();
        Set<Pair<Integer>> seen = new HashSet<>();

        for (Pair<Integer> i : board.streamIndices().toList()) {
            if (List.of(".", "#").contains(board.at(i))) {
                seen.add(i); // ignore . and #
            }
        }

        while (seen.size() < board.width() * board.height()) {
            Cycle cycle = new Cycle(new LinkedList<>());
            
            Pair<Integer> start = board.streamIndices()
                    .filter(i -> !seen.contains(i))
                    .findAny().get();
            
            Pair<Integer> i = new Pair<>(start.a(), start.b());
            
            do {
                seen.add(i);
                cycle.nodes.addFirst(i);
            } while ((i = nextMove(board, i, seen)) != null);

            i = new Pair<>(start.a(), start.b());

            do {
                seen.add(i);
                if(!cycle.nodes.getLast().equals(i)) {
                    cycle.nodes.addLast(i);
                }
            } while ((i = nextMove(board, i, seen)) != null);

            cycles.add(cycle);
        }
        return cycles;
    }

    private Pair<Integer> nextMove(StringMatrix board, Pair<Integer> i, Set<Pair<Integer>> seen) {
        List<Direction> allowedDirections = allowedDirections(board, i);
        return allowedDirections.stream()
                .map(d -> d.moveFrom(i))
                .filter(p -> !seen.contains(p))
                .findFirst().orElse(null);
    }

    private List<Direction> allowedDirections(StringMatrix board, Pair<Integer> i) {
        try {
            Pair<Direction> directions = tiles.entrySet().stream()
                    .filter(e -> e.getValue().equals(board.at(i)))
                    .findFirst()
                    .get()
                    .getKey();
            return List.of(directions.a(), directions.b());
        } catch (Exception e) {
            return null;
        }
    }

    record Cycle(LinkedList<Pair<Integer>> nodes) {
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
}