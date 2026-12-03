package com.adventofcode.day3;

import com.adventofcode.common.Pair;
import com.adventofcode.common.StringMatrix;

import java.util.LinkedList;
import java.util.List;

class Afforestation {
    long countSquares(StringMatrix map) {
        return map.streamIndices().map(i -> findAllSquares(map, i)).flatMap(List::stream).count();
    }

    private List<Square> findAllSquares(StringMatrix map, Pair<Integer> topLeft) {
        List<Square> squares = new LinkedList<>();
        for (int i = 1; i < Math.min(map.width() - topLeft.a(), map.height() - topLeft.b()); i++) {
            if (treeAt(map, topLeft.a(), topLeft.b())
                    && treeAt(map, topLeft.a() + i, topLeft.b())
                    && treeAt(map, topLeft.a() + i, topLeft.b() + i)
                    && treeAt(map, topLeft.a(), topLeft.b() + i)) {
                squares.add(new Square(topLeft, i));
            }
        }
        return squares;
    }

    long countRotatedSquares(StringMatrix map) {
        return map.streamIndices().map(i -> findAllRotatedSquares(map, i)).flatMap(List::stream).count();
    }

    private List<Square> findAllRotatedSquares(StringMatrix map, Pair<Integer> topLeft) {
        List<Square> squares = new LinkedList<>();
        for (int i = 1; i < map.width() - topLeft.a(); i++) {
            for (int j = 0; j < map.height() - topLeft.b(); j++) {
                if (treeAt(map, topLeft.a(), topLeft.b())
                        && treeAt(map, topLeft.a() + i, topLeft.b() + j)
                        && treeAt(map, topLeft.a() + i - j, topLeft.b() + j + i)
                        && treeAt(map, topLeft.a() - j, topLeft.b() + i)) {
                    squares.add(new Square(topLeft, i));
                }
            }
        }
        return squares;
    }

    private boolean treeAt(StringMatrix map, int x, int y) {
        return "#".equals(map.at(x, y));
    }
}