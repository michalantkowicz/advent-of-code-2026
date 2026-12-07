package com.adventofcode.day5;

import java.util.ArrayList;
import java.util.HashSet;
import java.util.List;
import java.util.Set;

class FancyMicrowave {
    static Set<String> numbers = new HashSet<>();

    long mulResults(List<Button> buttons, int maxLevel) {
        numbers = new HashSet<>();
        buttons.forEach(b -> traverse("0", buttons, b, maxLevel));
        return numbers.stream().mapToLong(Long::parseLong).sum();
    }

    long mulAllResults(List<Button> buttons) {
        numbers = new HashSet<>();
        testAll("0", buttons);
        return numbers.stream().mapToLong(Long::parseLong).sum();
    }

    private void testAll(String display, List<Button> buttons) {
        List<String> newDisplayValues = new ArrayList<>();

        for (Button button : buttons) {
            String candidate = button.push(display);
            if (candidate.length() <= 4) {
                if (!numbers.contains(candidate)) {
                    numbers.add(candidate);
                    newDisplayValues.add(candidate);
                }
            }
        }

        for (String newDisplay : newDisplayValues) {
            testAll(newDisplay, buttons);
        }
    }

    private void traverse(String display, List<Button> buttons, Button currentButton, int level) {
        if (level <= 0) return;
        display = currentButton.push(display);
        numbers.add(display);
        for (Button button : buttons) {
            traverse(display, buttons, button, level - 1);
        }
    }
}