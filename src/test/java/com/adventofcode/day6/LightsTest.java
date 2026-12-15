package com.adventofcode.day6;

import org.junit.jupiter.api.Disabled;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.stream.Stream;

import static com.adventofcode.TestUtils.getLines;
import static org.assertj.core.api.Assertions.assertThat;

class LightsTest {
    @ParameterizedTest(name = "{0}")
    @MethodSource("provideFirstInput")
    void firstTestCase(String description, List<String> input, long expected) {
        // given
        Lights solution = new Lights();

        // when
        long result = solution.findMiddle(parseGraph(input));

        // then
        assertThat(result).isEqualTo(expected);
    }

    @ParameterizedTest(name = "{0}")
    @MethodSource("provideSecondInput")
    @Disabled("Cannot assert - implementation draws graph and distances to figure out solution manually")
    void secondTestCase(String description, List<String> input) {
        // given
        Lights solution = new Lights();

        // when
        solution.findDistances(parseGraph(input));
        solution.drawSquare(parseGraph(input));
    }

    private static Map<Integer, List<Integer>> parseGraph(List<String> input) {
        Map<Integer, List<Integer>> graph = new HashMap<>();
        for(String line : input) {
            String[] split = line.split("-");
            graph.put(Integer.parseInt(split[0]), new ArrayList<>(Arrays.stream(split[1].split(",")).mapToInt(Integer::parseInt).boxed().toList()));
        }
        for(int node : new ArrayList<>(graph.keySet())) {
            for(int i : graph.get(node)) {
                if (!graph.containsKey(i)) {
                    graph.put(i, new ArrayList<>(List.of(node)));
                }
                if(!graph.get(i).contains(node)) {
                    graph.get(i).add(node);
                }
            }
        }

        return graph;
    }

    private static Stream<Arguments> provideFirstInput() {
        return Stream.of(
                Arguments.of("0.in", getLines("/day6/0.in"), 6L),
                Arguments.of("1.in", getLines("/day6/1.in"), 770L)
        );
    }

    private static Stream<Arguments> provideSecondInput() {
        return Stream.of(
                Arguments.of("0.in", getLines("/day6/0.in")),
                Arguments.of("1.in", getLines("/day6/1.in"))
        );
    }
}