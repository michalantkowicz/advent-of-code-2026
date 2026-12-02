package com.adventofcode.day2;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static com.adventofcode.TestUtils.readFile;
import static org.assertj.core.api.Assertions.assertThat;

class RobotTest {
    @ParameterizedTest(name = "{0}")
    @MethodSource("provideFirstInput")
    void firstTestCase(String description, String input, long expected) {
        // given
        Robot solution = new Robot();

        // when
        long result = solution.travel(input);

        // then
        assertThat(result).isEqualTo(expected);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("provideSecondInput")
    void secondTestCase(String description, String input, long expected) {
        // given
        Robot solution = new Robot();

        // when
        long result = solution.rearrangeAndTravel(input);

        // then
        assertThat(result).isEqualTo(expected);
    }

    private static Stream<Arguments> provideFirstInput() {
        return Stream.of(
                Arguments.of("0.in", readFile("/day2/0.in"), 16L),
                Arguments.of("0a.in", readFile("/day2/0a.in"), 11L),
                Arguments.of("0b.in", readFile("/day2/0b.in"), 30L),
                Arguments.of("0c.in", readFile("/day2/0c.in"), 35L),
                Arguments.of("1.in", readFile("/day2/1.in"), 3475L)
        );
    }

    private static Stream<Arguments> provideSecondInput() {
        return Stream.of(
                Arguments.of("0.in", readFile("/day2/0d.in"), 32L),
                Arguments.of("0.in", readFile("/day2/0e.in"), 33L),
                Arguments.of("0.in", readFile("/day2/0f.in"), 55L),
                Arguments.of("0.in", readFile("/day2/0g.in"), 103L),
                Arguments.of("1.in", readFile("/day2/1.in"), 5677L)
        );
    }
}