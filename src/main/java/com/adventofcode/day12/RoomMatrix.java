package com.adventofcode.day12;

import com.adventofcode.common.Direction;
import com.adventofcode.common.Pair;

import java.util.List;
import java.util.Map;
import java.util.function.Function;
import java.util.stream.LongStream;
import java.util.stream.Stream;

public class RoomMatrix {
    private final Map<String, Room> rooms;
    private final int expansions;
    private final long totalSize;

    public RoomMatrix(Map<String, Room> rooms, int expansions) {
        this.rooms = rooms;
        this.expansions = expansions;
        this.totalSize = Math.powExact((long)rooms.get("T").mundane().width(), expansions);
    }

    public long width() {
        return totalSize;
    }

    public long height() {
        return totalSize;
    }

    public String at(Pair<Long> position) {
        return at(position.a(), position.b());
    }

    public String at(long x, long y) {
        if (x < 0 || x >= totalSize || y < 0 || y >= totalSize) {
            throw new IllegalArgumentException("Out of bounds: [" + x + ", " + y + "]");
        }

        Room currentRoom = rooms.get("T");
        int roomWidth = currentRoom.mundane().width();

        // Each level: the cell (i, j) containing (x, y) is found by division,
        // then (x, y) becomes the position inside that cell.
        long cellSize = totalSize;
        for (int step = expansions; step > 1; step--) {
            cellSize /= roomWidth;
            int i = (int) (x / cellSize);
            int j = (int) (y / cellSize);
            x %= cellSize;
            y %= cellSize;
            currentRoom = rooms.get(currentRoom.recursive().at(i, j));
        }
        // x and y are now positions inside the innermost room (0 .. roomWidth-1)
        return currentRoom.mundane().at((int) x, (int) y);
    }

    Stream<Pair<Long>> streamIndices() {
        return LongStream.range(0, width())
                .mapToObj(i -> LongStream.range(0, height()).mapToObj(j -> new Pair<>(i, j)))
                .flatMap(Function.identity());
    }

    Stream<Pair<Long>> streamAdjacentIndices(Pair<Long> position) {
        return streamAdjacentIndices(position, List.of(Direction.LEFT, Direction.TOP, Direction.RIGHT, Direction.DOWN));
    }

    private Stream<Pair<Long>> streamAdjacentIndices(Pair<Long> position, List<Direction> directions) {
        return directions.stream()
                .map(d -> d.moveFromLong(position))
                .filter(p -> p.a() >= 0 && p.a() < width() && p.b() >= 0 && p.b() < height());
    }
}
