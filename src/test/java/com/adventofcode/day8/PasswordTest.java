package com.adventofcode.day8;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.stream.Stream;

import static com.adventofcode.TestUtils.getLines;
import static org.assertj.core.api.Assertions.assertThat;

class PasswordTest {
    @ParameterizedTest(name = "{0}")
    @MethodSource("provideFirstInput")
    void firstTestCase(String description, List<String> input, String expected) {
        // given
        Password solution = new Password();
        String seed = input.getFirst().split(" ")[1];
        int start = Integer.parseInt(input.get(1).split(" ")[2]);
        int length = Integer.parseInt(input.get(2).split(" ")[2]);

        // when
        String result = solution.findPassword(seed, start, length);

        // then
        assertThat(result).isEqualTo(expected);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("provideSecondInput")
    void secondTestCase(String description, List<String> input, String expected) {
        // given
        Password solution = new Password();
        String seed = input.getFirst().split(" ")[1];
        long start = Integer.parseInt(input.get(1).split(" ")[2]) + 100000000000000L;
        int length = Integer.parseInt(input.get(2).split(" ")[2]);

        // when
        String result = solution.findPassword(seed, start, length);

        // then
        assertThat(result).isEqualTo(expected);
    }

    private static Stream<Arguments> provideFirstInput() {
        return Stream.of(
                Arguments.of("0.in", getLines("/day8/0.in"), "dceacbed"),
                Arguments.of("1.in", getLines("/day8/1.in"), "dctjhkfcdrjhdctj")
        );
    }

    private static Stream<Arguments> provideSecondInput() {
        return Stream.of(
                Arguments.of("0.in", getLines("/day8/0.in"), "edebcaac"),
                Arguments.of("1.in", getLines("/day8/1.in"), "kfcthjrdkfcchkfc")
        );
    }
}