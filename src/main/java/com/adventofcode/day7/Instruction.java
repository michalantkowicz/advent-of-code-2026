package com.adventofcode.day7;

import com.adventofcode.common.Pair;

import java.util.List;
import java.util.Map;
import java.util.function.Function;

public record Instruction(String id, List<String> dependsOn,
                          Function<Map<String, Pair<Integer>>, Pair<Integer>> operator, Pair<Integer> offset) {
    boolean validate(Map<String, Pair<Integer>> set) {
        for (String i : dependsOn) {
            if (!set.containsKey(i)) {
                return false;
            }
        }
        return true;
    }

    Pair<Integer> apply(Map<String, Pair<Integer>> set) {
        if (!validate(set)) throw new IllegalArgumentException("There's dependency not resolved for this instruction!");
        return operator.apply(set);
    }
}
