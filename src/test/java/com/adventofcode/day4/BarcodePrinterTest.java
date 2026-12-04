package com.adventofcode.day4;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.adventofcode.TestUtils.getLines;
import static org.assertj.core.api.Assertions.assertThat;

class BarcodePrinterTest {
    @ParameterizedTest(name = "{0}")
    @MethodSource("provideFirstInput")
    void firstTestCase(String description, List<String> input, long expected) {
        // given
        BarcodePrinter solution = new BarcodePrinter();

        // when
        long result = solution.sumShortestInstructions(input);

        // then
        assertThat(result).isEqualTo(expected);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("provideSecondInput")
    void secondTestCase(String description, List<String> input, long expected) {
        // given
        BarcodePrinter solution = new BarcodePrinter();
        List<String> joinedInput = List.of(String.join("", input));

        // when
        long result = solution.sumShortestInstructionsWithoutSubstitution(joinedInput);

        // then
        assertThat(result).isEqualTo(expected);
    }

    private static Stream<Arguments> provideFirstInput() {
        return Stream.of(
                Arguments.of("0.in", getLines("/day4/0.in"), 16L),
                Arguments.of("0-1-line.in", List.of(getLines("/day4/0.in").getFirst()), 3L),
                Arguments.of("0-2-line.in", List.of(getLines("/day4/0.in").get(1)), 2L),
                Arguments.of("0-3-line.in", List.of(getLines("/day4/0.in").get(2)), 5L),
                Arguments.of("0-4-line.in", List.of(getLines("/day4/0.in").get(3)), 4L),
                Arguments.of("0-5-line.in", List.of(getLines("/day4/0.in").get(4)), 1L),
                Arguments.of("0-6-line.in", List.of(getLines("/day4/0.in").get(5)), 1L),
                Arguments.of("1.in", getLines("/day4/1.in"), 8126L)
        );
    }
    
    private static Stream<Arguments> provideSecondInput() {
        return Stream.of(
                Arguments.of("0a.in", getLines("/day4/0a.in"), 16L),
                Arguments.of("1.in", getLines("/day4/1.in"), 1746L)
        );
    }
}