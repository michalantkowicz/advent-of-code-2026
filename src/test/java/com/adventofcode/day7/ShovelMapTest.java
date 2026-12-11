package com.adventofcode.day7;

import com.adventofcode.common.Pair;
import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.ArrayList;
import java.util.List;
import java.util.stream.Stream;

import static com.adventofcode.TestUtils.getLines;
import static org.assertj.core.api.Assertions.assertThat;

class ShovelMapTest {
    @ParameterizedTest(name = "{0}")
    @MethodSource("provideFirstInput")
    void firstTestCase(String description, List<String> input, String expected) {
        // given
        ShovelMap solution = new ShovelMap();
        // when
        String result = solution.resolve(parseInstructions(input), "SHOVEL");

        // then
        assertThat(result).isEqualTo(expected);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("provideSecondInput")
    @Disabled("Cannot assert - solution is z3 program to be pasted into script")
    void secondTestCase(String description, List<String> input, String expected) {
        // given
        ShovelMap solution = new ShovelMap();

        // when
        String result = solution.resolve(parseInstructions(input), "X");

        // then
        assertThat(result).isEqualTo(expected);
    }

    List<Instruction> parseInstructions(List<String> lines) {
        List<Instruction> result = new ArrayList<>();
        for (String line : lines) {
            String id = line.split(" ")[0];
            if (line.contains("at ")) {
                String positionString = line.split("at ")[1];
                Pair<Integer> position = new Pair<>(
                        Integer.parseInt(positionString.split(",")[0]),
                        Integer.parseInt(positionString.split(",")[1])
                );
                result.add(new Instruction(id, List.of(), s -> position, null));
            } else if (line.contains("from ")) {
                String depends = line.split("from ")[1];
                String positionString = line.split(" ")[2];
                Pair<Integer> position = new Pair<>(
                        Integer.parseInt(positionString.split(",")[0]),
                        Integer.parseInt(positionString.split(",")[1])
                );
                result.add(new Instruction(id, List.of(depends),
                        s -> new Pair<>(s.get(depends).a() + position.a(), s.get(depends).b() + position.b()), position));
                
            } else if (line.contains("between ")) {
                String dependsA = line.split("between ")[1].split(" and ")[0];
                String dependsB = line.split("between ")[1].split(" and ")[1];
                result.add(new Instruction(id, List.of(dependsA, dependsB),
                        s -> new Pair<>(
                                (s.get(dependsA).a() + s.get(dependsB).a()) / 2,
                                (s.get(dependsA).b() + s.get(dependsB).b()) / 2
                        ), null));

            } else {
                throw new IllegalArgumentException("Cannot parse line: " + line);
            }
        }
        return result;
    }

    private static Stream<Arguments> provideFirstInput() {
        return Stream.of(
                Arguments.of("0.in", getLines("/day7/0.in"), "10185,13797"),
                Arguments.of("1.in", getLines("/day7/1.in"), "11830,11144")
        );
    }

    private static Stream<Arguments> provideSecondInput() {
        return Stream.of(
                Arguments.of("1.in", getLines("/day7/1.in"), "")
        );
    }
}