package com.adventofcode.day11;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.ArrayList;
import java.util.List;
import java.util.function.Function;
import java.util.stream.Stream;

import static com.adventofcode.TestUtils.getLines;
import static org.assertj.core.api.Assertions.assertThat;

class LogisticSoftwareTest {
    @ParameterizedTest(name = "{0}")
    @MethodSource("provideFirstInput")
    void firstTestCase(String description, List<String> input, long expected) {
        // given
        LogisticSoftware solution = new LogisticSoftware();
        List<Instruction> instructions = parseInstructions(input);

        // when
        long result = solution.execute(instructions, 2026L);

        // then
        assertThat(result).isEqualTo(expected);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("provideSecondInput")
    void secondTestCase(String description, List<String> input, long expected) {
        // given
        LogisticSoftware solution = new LogisticSoftware();
        List<Instruction> instructions = parseInstructions(input);

        // when
        long result = solution.execute(instructions, 2026L);

        // then
        assertThat(result).isEqualTo(expected);
    }

    private List<Instruction> parseInstructions(List<String> lines) {
        List<Instruction> result = new ArrayList<>();
        for (String line : lines) {
            if (line.contains(" if ")) {
                String operation = line.split(" if ")[0];
                String condition = line.split(" if ")[1];
                Function<Long, Long> o = parseOperation(operation);
                Function<Long, Boolean> c = parseCondition(condition);
                result.add(new Instruction(o, c));
            } else {
                Function<Long, Long> o = parseOperation(line);
                result.add(new Instruction(o, x -> true));
            }
        }
        return result;
    }

    private Function<Long, Long> parseOperation(String operation) {
        if (operation.contains("- acc")) {
            long number = Long.parseLong(operation.split(" ")[2]);
            return (x -> number - x);
        } else if (operation.contains("acc + ")) {
            long number = Long.parseLong(operation.split(" ")[4]);
            return (x -> number + x);
        }
        throw new IllegalStateException();
    }

    private Function<Long, Boolean> parseCondition(String condition) {
        if (condition.contains("acc < ")) {
            long number = Long.parseLong(condition.split("acc < ")[1]);
            return (x -> (x < number));
        } else if (condition.contains("acc > ")) {
            long number = Long.parseLong(condition.split("acc > ")[1]);
            return (x -> (x > number));
        }
        throw new IllegalStateException();
    }

    private static Stream<Arguments> provideFirstInput() {
        return Stream.of(
                Arguments.of("0.in", getLines("/day11/0.in"), 3545L),
                Arguments.of("1.in", getLines("/day11/1.in"), 9104620L)
        );
    }

    private static Stream<Arguments> provideSecondInput() {
        return Stream.of(
                Arguments.of("0.in", getLines("/day11/0.in"), -1L),
                Arguments.of("1.in", getLines("/day11/1.in"), -1L)
        );
    }
}