package com.adventofcode.day5;

import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.Arrays;
import java.util.List;
import java.util.stream.Stream;

import static com.adventofcode.TestUtils.readFile;
import static org.assertj.core.api.Assertions.assertThat;

class FancyMicrowaveTest {
    @ParameterizedTest(name = "{0}")
    @MethodSource("provideFirstInput")
    void firstTestCase(String description, String input, long expected) {
        // given
        FancyMicrowave solution = new FancyMicrowave();
        List<Button> buttons = parseButtons(input);

        // when
        long result = solution.mulAllResults(buttons, 3);

        // then
        assertThat(result).isEqualTo(expected);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("provideSecondInput")
    void secondTestCase(String description, String input, long expected) {
        // given
        FancyMicrowave solution = new FancyMicrowave();
        List<Button> buttons = parseButtons(input);

        // when
        long result = solution.mulAllResults(buttons, 10);


        // then
        assertThat(result).isEqualTo(expected);
    }

    private List<Button> parseButtons(String input) {
        return Arrays.stream(input.split(" "))
                .map(s -> {
                    if (s.contains("bksp")) {
                        return new Button((String x) -> {
                            String result = x.substring(0, x.length() - 1);
                            return result.isEmpty() ? "0" : result;
                        }, s);
                    } else if (s.contains("oct")) {
                        return new Button((String x) -> Long.toOctalString(Long.parseLong(x)), s);
                    } else if (s.contains("->")) {
                        String left = s.substring(1, s.length() - 1).split("->")[0];
                        String right = s.substring(1, s.length() - 1).split("->")[1];
                        return new Button((String x) -> x.replaceAll(left, right), s);
                    } else if (s.contains("/")) {
                        return new Button((String x) -> String.valueOf(
                                Math.floorDiv(
                                        Long.parseLong(x),
                                        Long.parseLong(s.substring(2, s.length() - 1))
                                )
                        ), s);
                    } else if (s.contains("*")) {
                        return new Button((String x) -> String.valueOf(
                                Long.parseLong(x) * Long.parseLong(s.substring(2, s.length() - 1))
                        ), s);
                    } else {
                        return new Button((String x) -> {
                            if ("0".equals(x)) {
                                return s.substring(1, s.length() - 1);
                            } else {
                                return x + s.substring(1, s.length() - 1);
                            }
                        }, s);
                    }
                })
                .toList();
    }

    private static Stream<Arguments> provideFirstInput() {
        return Stream.of(
                Arguments.of("0.in", readFile("/day5/0.in"), 4268L),
                Arguments.of("1.in", readFile("/day5/1.in"), 24359L)
        );
    }

    private static Stream<Arguments> provideSecondInput() {
        return Stream.of(
                Arguments.of("0.in", readFile("/day5/0.in"), 35332647L),
                Arguments.of("1.in", readFile("/day5/1.in"), -1L)
        );
    }
}