package com.adventofcode.day11;

import java.util.function.Function;

public record Instruction(Function<Long, Long> action, Function<Long, Boolean> condition) {
    Long execute(Long acc) {
        if (condition.apply(acc)) {
            return action.apply(acc);
        }
        return acc;
    }
}
