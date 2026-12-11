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
import java.util.stream.Collectors;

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
        List<Cycle> cycles = findCycles(board);
        return calculatePrintTimeOfFullyFixed(board, cycles);
    }

    private Long calculatePrintTimeOfFullyFixed(StringMatrix board, List<Cycle> cycles) {
        board = fix(board);

        cycles = findCycles(board);
        
        if (containsSmallLoop(board, cycles)) {
            return null;
        }

        if (isFullyFixed(board)) {
            return getCost(board);
        } else {
            Cycle longest = cycles.stream().max(Comparator.comparingInt((Cycle c) -> c.nodes().size())).get();
            Pair<Integer> firstNeighbour = getDamagedNeighbour(board, longest.nodes.getFirst());
            Pair<Integer> lastNeighbour = getDamagedNeighbour(board, longest.nodes.getLast());
            if(firstNeighbour == null || lastNeighbour == null) return null;

            Set<String> firstNeighbourAllowed = getAllowedTiles(board, firstNeighbour);
            Set<String> lastNeighbourAllowed = getAllowedTiles(board, lastNeighbour);

            if (firstNeighbourAllowed.size() < lastNeighbourAllowed.size()) {
                for (String s : firstNeighbourAllowed) {
                    StringMatrix nextBoard = new StringMatrix(board);
                    nextBoard.set(firstNeighbour.a(), firstNeighbour.b(), s);
                    List<Cycle> nextCycles = new LinkedList<>(cycles);
                    Cycle cycle = nextCycles.stream().filter(c -> c.nodes.getFirst().equals(longest.nodes.getFirst()) && c.nodes.getLast().equals(longest.nodes.getLast())).findFirst().get();
                    cycle.nodes.addFirst(firstNeighbour);
                    Long printTime = calculatePrintTimeOfFullyFixed(nextBoard, nextCycles);
                    if (printTime != null) {
                        return printTime;
                    }
                }
            } else {
                for (String s : lastNeighbourAllowed) {
                    StringMatrix nextBoard = new StringMatrix(board);
                    nextBoard.set(lastNeighbour.a(), lastNeighbour.b(), s);
                    List<Cycle> nextCycles = new LinkedList<>(cycles);
                    Cycle cycle = nextCycles.stream().filter(c -> c.nodes.getFirst().equals(longest.nodes.getFirst()) && c.nodes.getLast().equals(longest.nodes.getLast())).findFirst().get();
                    cycle.nodes.addLast(lastNeighbour);
                    Long printTime = calculatePrintTimeOfFullyFixed(nextBoard, nextCycles);
                    if (printTime != null) {
                        return printTime;
                    }
                }
            }
        }
        return null;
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

    void updateCycles(StringMatrix board, List<Cycle> cycles) {
        Set<Pair<Integer>> seen = cycles.stream().map(Cycle::nodes).flatMap(List::stream).collect(Collectors.toSet());

        Set<Pair<Integer>> nodes = board.streamIndices()
                .filter(i -> !List.of(".", "#").contains(board.at(i)))
                .filter(i -> !seen.contains(i))
                .collect(Collectors.toSet());

        while (true) {
            Set<Pair<Integer>> newNodes = new HashSet<>(nodes);
            for (Cycle cycle : cycles) {
                Pair<Integer> firstNeighbour = getDamagedNeighbour(board, cycle.nodes.getFirst());
                Pair<Integer> lastNeighbour = getDamagedNeighbour(board, cycle.nodes.getLast());
                
                if (newNodes.contains(firstNeighbour)) {
                    cycle.nodes.addFirst(firstNeighbour);
                    newNodes.remove(firstNeighbour);
                } else if (newNodes.contains(lastNeighbour)) {
                    cycle.nodes.addLast(lastNeighbour);
                    newNodes.remove(lastNeighbour);
                }
            }
            if (newNodes.size() < nodes.size()) {
                nodes = newNodes;
            } else {
                for(Pair<Integer> n : newNodes) {
                    cycles.add(new Cycle(new LinkedList<>(List.of(n))));
                }
                break;
            }
        }

        while (true) {
            List<Cycle> mergedCycles = new ArrayList<>();
            Set<Integer> merged = new HashSet<>();

            for (int i = 0; i < cycles.size(); i++) {
                if (merged.contains(i)) continue;
                for (int j = i + 1; j < cycles.size(); j++) {
                    if (merged.contains(j)) continue;
                    if (areConnected(board, cycles.get(i).nodes, cycles.get(j).nodes)) {
                        mergedCycles.add(new Cycle(merge(cycles.get(i).nodes, cycles.get(j).nodes)));
                        merged.addAll(List.of(i, j));
                        break;
                    } else if (areConnected(board, cycles.get(i).nodes, cycles.get(j).nodes.reversed())) {
                        mergedCycles.add(new Cycle(merge(cycles.get(i).nodes, cycles.get(j).nodes.reversed())));
                        merged.addAll(List.of(i, j));
                        break;
                    } else if (areConnected(board, cycles.get(i).nodes.reversed(), cycles.get(j).nodes)) {
                        mergedCycles.add(new Cycle(merge(cycles.get(i).nodes.reversed(), cycles.get(j).nodes)));
                        merged.addAll(List.of(i, j));
                        break;
                    } else if (areConnected(board, cycles.get(i).nodes.reversed(), cycles.get(j).nodes.reversed())) {
                        mergedCycles.add(new Cycle(merge(cycles.get(i).nodes.reversed(), cycles.get(j).nodes.reversed())));
                        merged.addAll(List.of(i, j));
                        break;
                    }
                }
                if (!merged.contains(i)) mergedCycles.add(cycles.get(i));
            }

            if (mergedCycles.size() < cycles.size()) {
                cycles = mergedCycles;
            } else {
                break;
            }
        }
    }

    boolean areConnected(StringMatrix board, List<Pair<Integer>> first, List<Pair<Integer>> second) {
        List<Direction> allowedDirections = allowedDirections(board, first.getLast());
        return allowedDirections.stream().anyMatch(d -> d.moveFrom(first.getLast()).equals(second.getFirst()));
    }

    private static void addAsFirstOrLast(Pair<Integer> i, Set<Pair<Integer>> neighbours, List<Cycle> neighbourCycles) {
        if (neighbours.contains(neighbourCycles.getFirst().nodes.getFirst())) {
            neighbourCycles.getFirst().nodes.addFirst(i);
        } else if (neighbours.contains(neighbourCycles.getFirst().nodes.getLast())) {
            neighbourCycles.getFirst().nodes.addLast(i);
        } else {
            throw new IllegalStateException();
        }
    }

    LinkedList<Pair<Integer>> merge(List<Pair<Integer>> first, List<Pair<Integer>> second) {
        LinkedList<Pair<Integer>> merged = new LinkedList<>(first);
        for (Pair<Integer> p : second) {
            first.addLast(p);
        }
        return merged;
    }

    Pair<Integer> getDamagedNeighbour(StringMatrix board, Pair<Integer> i) {
        List<Direction> allowedDirections = allowedDirections(board, i);
            return allowedDirections.stream()
                    .map(d -> d.moveFrom(i))
                    .filter(p -> ".".equals(board.at(p)))
                    .findFirst()
                    .orElse(null);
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

    private boolean hasOneDamagedNeighbour(StringMatrix board, Pair<Integer> i) {
        List<Direction> allowedDirections = allowedDirections(board, i);
        return allowedDirections.stream()
                .map(d -> board.at(d.moveFrom(i))).filter("."::equals)
                .count() == 1;
    }

    private List<Direction> allowedDirections(StringMatrix board, Pair<Integer> i) {
        Pair<Direction> directions = tiles.entrySet().stream()
                .filter(e -> e.getValue().equals(board.at(i)))
                .findFirst()
                .get()
                .getKey();
        return List.of(directions.a(), directions.b());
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