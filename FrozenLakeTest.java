package com.adventofcode.day10;

import com.adventofcode.common.StringMatrix;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

import static com.adventofcode.TestUtils.readFile;
import static org.assertj.core.api.Assertions.assertThat;

class FrozenLakeTest {
    @ParameterizedTest(name = "{0}")
    @MethodSource("provideFirstInput")
    void firstTestCase(String description, String input, long expected) {
        // given
        FrozenLake solution = new FrozenLake();
        List<StringMatrix> regions = Arrays.stream(input.split("\n\n")).map(StringMatrix::new).toList();

        // when
        long result = solution.resolve(regions);

        // then
        assertThat(result).isEqualTo(expected);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("provideSecondInput")
    void secondTestCase(String description, String input, long expected) {
        // given
        FrozenLake solution = new FrozenLake();
        List<StringMatrix> regions = Arrays.stream(input.split("\n\n")).map(StringMatrix::new).toList();

        // when
        long result = solution.resolve(regions);

        // then
        assertThat(result).isEqualTo(expected);
    }

    private static Stream<Arguments> provideFirstInput() {
        return Stream.of(
                Arguments.of("0a.in", readFile("/day10/0a.in"), 28L),
                Arguments.of("0b.in", readFile("/day10/0b.in"), 36L),
                Arguments.of("0c.in", readFile("/day10/0c.in"), 48L),
                Arguments.of("0.in", readFile("/day10/0.in"), 48384L),
                Arguments.of("1.in", readFile("/day10/1.in"), 36480204800L)
        );
    }

    private static Stream<Arguments> provideSecondInput() {
        return Stream.of(
                Arguments.of("0a.in", readFile("/day10/0a.in"), 21L),
                Arguments.of("0b.in", readFile("/day10/0b.in"), 16L),
                Arguments.of("0c.in", readFile("/day10/0c.in"), 34L),
                Arguments.of("0.in", readFile("/day10/0.in"), 11424L),
                Arguments.of("1.in", readFile("/day10/1.in"), -1L)
        );
    }
}