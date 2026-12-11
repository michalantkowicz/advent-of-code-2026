package com.adventofcode.day11;

import java.util.List;

class LogisticSoftware {
    long execute(List<Instruction> instructions, Long acc) {
        for (Instruction instruction : instructions) {
            acc = instruction.execute(acc);
        }
        return acc;
    }
}