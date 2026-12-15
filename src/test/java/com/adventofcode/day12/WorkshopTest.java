package com.adventofcode.day12;

import com.adventofcode.common.StringMatrix;
import org.junit.jupiter.params.ParameterizedTest;
import org.junit.jupiter.params.provider.Arguments;
import org.junit.jupiter.params.provider.MethodSource;

import java.util.ArrayList;
import java.util.List;
import java.util.Map;
import java.util.stream.Collectors;
import java.util.stream.Stream;

import static com.adventofcode.TestUtils.readFile;
import static org.assertj.core.api.Assertions.assertThat;

class WorkshopTest {
    @ParameterizedTest(name = "{0}")
    @MethodSource("provideFirstInput")
    void firstTestCase(String description, String input, long expected) {
        // given
        Workshop solution = new Workshop();
        Map<String, Room> rooms = parseRooms(input);

        // when
        long result = solution.resolve(rooms, 8);

        // then
        assertThat(result).isEqualTo(expected);
    }

    private Map<String, Room> parseRooms(String input) {
        List<Room> rooms = new ArrayList<>();
        for (String r : input.split("\n\n\n")) {
            String[] split = r.split("\n\n");
            rooms.add(new Room(
                    split[0].split("\"")[1],
                    new StringMatrix(split[1]),
                    new StringMatrix(split[2])
            ));
        }
        return rooms.stream()
                .collect(Collectors.groupingBy(Room::name)).entrySet().stream()
                .map(e -> Map.entry(e.getKey(), e.getValue().getFirst()))
                .collect(Collectors.toMap(Map.Entry::getKey, Map.Entry::getValue));
    }

    private static Stream<Arguments> provideFirstInput() {
        return Stream.of(
                Arguments.of("0.in", readFile("/day12/0.in"), 19472200L),
                Arguments.of("1.in", readFile("/day12/1.in"), 929319119104322L)
        );
    }
}