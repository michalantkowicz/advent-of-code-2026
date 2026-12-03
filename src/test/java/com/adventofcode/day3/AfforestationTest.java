package com.adventofcode.day3;

import com.adventofcode.common.StringMatrix;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.stream.Stream;

import static com.adventofcode.TestUtils.readFile;
import static org.assertj.core.api.Assertions.assertThat;

class AfforestationTest {
    @ParameterizedTest(name = "{0}")
    @MethodSource("provideFirstInput")
    void firstTestCase(String description, String input, long expected) {
        // given
        Afforestation solution = new Afforestation();

        // when
        long result = solution.countSquares(new StringMatrix(input));

        // then
        assertThat(result).isEqualTo(expected);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("provideSecondInput")
    void secondTestCase(String description, String input, long expected) {
        // given
        Afforestation solution = new Afforestation();

        // when
        long result = solution.countRotatedSquares(new StringMatrix(input));

        // then
        assertThat(result).isEqualTo(expected);
    }

    private static Stream<Arguments> provideFirstInput() {
        return Stream.of(
                Arguments.of("0.in", readFile("/day3/0.in"), 1L),
                Arguments.of("0.in", readFile("/day3/0a.in"), 1L),
                Arguments.of("0.in", readFile("/day3/0b.in"), 1L),
                Arguments.of("0.in", readFile("/day3/0c.in"), 1L),
                Arguments.of("0.in", readFile("/day3/0d.in"), 2L),
                Arguments.of("0.in", readFile("/day3/0e.in"), 2L),
                Arguments.of("0.in", readFile("/day3/0f.in"), 2L),
                Arguments.of("0.in", readFile("/day3/0g.in"), 2L),
                Arguments.of("0.in", readFile("/day3/0h.in"), 5L),
                Arguments.of("0.in", readFile("/day3/0i.in"), 30L),
                Arguments.of("1.in", readFile("/day3/1.in"), 402L)
        );
    }

    private static Stream<Arguments> provideSecondInput() {
        return Stream.of(
                Arguments.of("0.in", readFile("/day3/0j.in"), 1L),
                Arguments.of("0.in", readFile("/day3/0k.in"), 1L),
                Arguments.of("0.in", readFile("/day3/0l.in"), 1L),
                Arguments.of("0.in", readFile("/day3/0m.in"), 1L),
                Arguments.of("0.in", readFile("/day3/0n.in"), 6L),
                Arguments.of("0.in", readFile("/day3/0o.in"), 6L),
                Arguments.of("0.in", readFile("/day3/0p.in"), 5L),
                Arguments.of("0.in", readFile("/day3/0q.in"), 196L),
                Arguments.of("1.in", readFile("/day3/1.in"), 1929L)
        );
    }
}