package com.adventofcode.day5;

import java.util.Arrays;
import java.util.List;

class FancyMicrowave {
    static int[] a = new int[10000];
    static int START_LEVEL = 0;

    long mulAllResults(List<Button> buttons, int combinations) {
        Arrays.fill(a, 0);
        START_LEVEL = combinations;

        for (Button button : buttons) {
            traverse("0", buttons, button, combinations);
        }
        long sum = 0L;
        for (int i = 0; i < a.length; i++) {
            sum += (long) i * a[i];
        }
        return sum;
    }

    private void traverse(String display, List<Button> buttons, Button currentButton, int level) {
        if (level <= 0 || (level < START_LEVEL && "0".equals(display))) return;

        String d = currentButton.push(display);
        if (d.length() <= 4) {
            display = d;
        }

        a[Integer.parseInt(display)] = 1;

        for (Button button : buttons) {
            traverse(display, buttons, button, level - 1);
        }

    }
}