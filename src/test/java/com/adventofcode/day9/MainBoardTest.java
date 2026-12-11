package com.adventofcode.day9;

import com.adventofcode.common.StringMatrix;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static com.adventofcode.TestUtils.readFile;
import static org.assertj.core.api.Assertions.assertThat;

class MainBoardTest {
    @ParameterizedTest(name = "{0}")
    @MethodSource("provideFirstInput")
    void firstTestCase(String description, String input, long expected) {
        // given
        MainBoard solution = new MainBoard();

        // when
        long result = solution.calculatePrintTime(new StringMatrix(input));

        // then
        assertThat(result).isEqualTo(expected);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("provideSecondInput")
    void secondTestCase(String description, String input, long expected) {
        // given
        MainBoard solution = new MainBoard();

        // when
        long result = solution.calculatePrintTimeOfFullyFixed(new StringMatrix(input));

        // then
        assertThat(result).isEqualTo(expected);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("provideSecondInput")
    void secondTestCase2(String description, String input, long expected) {
        // given
        MainBoard solution = new MainBoard();

        // when
        long result = solution.calculatePrintTimeOfFullyFixed(new StringMatrix(input));

        // then
        assertThat(result).isEqualTo(expected);
    }

    private static Stream<Arguments> provideFirstInput() {
        return Stream.of(
                Arguments.of("0a.in", readFile("/day9/0a.in"), 290521L),
                Arguments.of("0b.in", readFile("/day9/0b.in"), 50104L),
                Arguments.of("0.in", readFile("/day9/0.in"), 1853455L),
                Arguments.of("1.in", readFile("/day9/1.in"), 8028130631L)
        );
    }

    private static Stream<Arguments> provideSecondInput() {
        return Stream.of(
                Arguments.of("0a.in", readFile("/day9/0a.in"), 662985L),
                Arguments.of("0.in", readFile("/day9/0.in"), 2663193L),
                Arguments.of("1.in", readFile("/day9/1.in"), -1L)
        );
    }
}