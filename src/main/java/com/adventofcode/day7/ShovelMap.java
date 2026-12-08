package com.adventofcode.day7;

import com.adventofcode.common.Pair;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;

class ShovelMap {
    String resolve(List<Instruction> instructions, String target) {
        Map<String, Pair<Integer>> set = new HashMap<>();
        while (!instructions.isEmpty()) {
            List<Instruction> nextInstructions = new ArrayList<>();
            int stuckCounter = 0;
            
            for (Instruction instruction : instructions) {
                if (instruction.validate(set)) {
                    set.put(instruction.id(), instruction.apply(set));
                } else {
                    nextInstructions.add(instruction);
                }
            }
            if(set.containsKey(target)) {
                break;
            }
            if (instructions.size() == nextInstructions.size()) {
                for (Instruction i : instructions.stream()
                        .filter(i -> i.dependsOn().size() == 1)
                        .filter(i -> set.containsKey(i.id()))
                        .toList()) {
                    nextInstructions.add(
                            new Instruction(i.dependsOn().getFirst(), List.of(i.id()),
                            s -> new Pair<>(s.get(i.id()).a() - i.offset().a(),
                                    s.get(i.id()).b() - i.offset().b()), null)
                    );
                }
                for(Instruction i : instructions.stream()
                        .filter(i -> i.dependsOn().size() == 2)
                        .filter(i -> set.containsKey(i.id()))
                        .filter(i -> set.containsKey(i.dependsOn().get(0)) || set.containsKey(i.dependsOn().get(1)))
                        .toList()) {
                    if(set.containsKey(i.dependsOn().get(0))) {
                        nextInstructions.add(new Instruction(
                                i.dependsOn().get(1), List.of(), s -> new Pair<>(
                                        set.get(i.id()).a() + (set.get(i.id()).a() - set.get(i.dependsOn().get(0)).a()),
                                        set.get(i.id()).b() + (set.get(i.id()).b() - set.get(i.dependsOn().get(0)).b())),
                                null
                        ));
                    } else {
                        nextInstructions.add(new Instruction(
                                i.dependsOn().get(0), List.of(), s -> new Pair<>(
                                set.get(i.id()).a() + (set.get(i.id()).a() - set.get(i.dependsOn().get(1)).a()),
                                set.get(i.id()).b() + (set.get(i.id()).b() - set.get(i.dependsOn().get(1)).b())),
                                null
                        ));
                    }
                }
            }
            if (instructions.size() == nextInstructions.size()) {
                printZ3Program(instructions, set);
                break;
            }
            instructions = nextInstructions;
        }
        Pair<Integer> targetPosition = set.get(target);
        return targetPosition.a() + "," + targetPosition.b();
    }

    private void printZ3Program(List<Instruction> instructions, Map<String, Pair<Integer>> set) {
        String program = "";

        List<String> declarations = new ArrayList<>();
        declarations.addAll(instructions.stream().map(Instruction::id).toList());
        declarations.addAll(instructions.stream().map(Instruction::dependsOn).flatMap(List::stream).toList());

        program += declarations.stream().distinct().collect(Collectors.joining(", "))
                + " = "
                + declarations.stream().distinct().map(s -> "P(\"" + s + "\")").collect(Collectors.joining(", "));

        program += "\n";

        program += declarations.stream()
                .filter(set::containsKey)
                .map(d -> "s.add(" + d + "[0] == " + set.get(d).a() + ", " + d + "[1] == " + set.get(d).b() + ")")
                .collect(Collectors.joining("\n"));

        program += "\n";

        program += instructions.stream()
                .filter(i -> i.dependsOn().size() == 1)
                .map(i -> "s.add(" + i.id() + "[0] == " + i.offset().a() + " + " + i.dependsOn().getFirst() + "[0], " + i.id() + "[1] == " + i.offset().b() + " + " + i.dependsOn().getFirst() + "[1])")
                .collect(Collectors.joining("\n"));

        program += "\n";

        program += instructions.stream()
                .filter(i -> i.dependsOn().size() == 2)
                .map(i -> "s.add(" + i.id() + "[0] == (" + i.dependsOn().getFirst() + "[0] + " + i.dependsOn().get(1) + "[0]) / 2, " + i.id() + "[1] == (" + i.dependsOn().getFirst() + "[1] + " + i.dependsOn().get(1) + "[1]) / 2)")
                .collect(Collectors.joining("\n"));

        System.out.println(program);
    }
}