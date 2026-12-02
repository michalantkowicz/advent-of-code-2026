package com.adventofcode.day1;

import com.adventofcode.common.Pair;

import java.util.Comparator;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Collectors;

class IdBin {
    public long multiplyThreeMostCommon(List<Integer> ids) {
        return multiply(ids, 3, (p, q) -> q.b() - p.b());
    }

    public long multiplyThreeLeastCommon(List<Integer> ids) {
        return multiply(ids, 3, Comparator.comparingInt(Pair::b));
    }
    
    private static long multiply(List<Integer> ids, int count, Comparator<Pair<Integer>> comparator) {
        return ids.stream()
                .collect(Collectors.groupingBy(Function.identity()))
                .entrySet()
                .stream()
                .map(e -> new Pair<>(e.getKey(), e.getValue().size()))
                .sorted(comparator)
                .limit(count)
                .mapToLong(Pair::a).reduce((a, b) -> a * b)
                .orElseThrow(() -> new IllegalArgumentException("Invalid input"));
    }
} 
