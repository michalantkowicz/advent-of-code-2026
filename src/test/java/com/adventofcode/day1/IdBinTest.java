package com.adventofcode.day1;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.List;
import java.util.stream.Stream;

import static com.adventofcode.TestUtils.getIntColumn;
import static org.assertj.core.api.Assertions.assertThat;

class IdBinTest {
    @ParameterizedTest(name = "{0}")
    @MethodSource("provideFirstInput")
    void firstTestCase(String description, List<Integer> input, long expected) {
        // given
        IdBin idBin = new IdBin();

        // when
        long result = idBin.multiplyThreeMostCommon(input);

        // then
        assertThat(result).isEqualTo(expected);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("provideSecondInput")
    void secondTestCase(String description, List<Integer> input, long expected) {
        // given
        IdBin idBin = new IdBin();

        // when
        long result = idBin.multiplyThreeLeastCommon(input);

        // then
        assertThat(result).isEqualTo(expected);
    }
        
    private static Stream<Arguments> provideFirstInput() {
        return Stream.of(
                Arguments.of("0.in", getIntColumn("/day1/0.in", 0), 186276L),
                Arguments.of("1.in", getIntColumn("/day1/1.in", 0), 392977760L)
        );
    }

    private static Stream<Arguments> provideSecondInput() {
        return Stream.of(
                Arguments.of("0.in", getIntColumn("/day1/0.in", 0), 193050L),
                Arguments.of("1.in", getIntColumn("/day1/1.in", 0), 93999312L)
        );
    }
}