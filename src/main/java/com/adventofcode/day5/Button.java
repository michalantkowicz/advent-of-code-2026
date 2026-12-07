package com.adventofcode.day5;

import java.util.function.Function;

record Button(Function<String, String> operator, String print) {
    String push(String display) {
        return operator.apply(display);
    }
}
