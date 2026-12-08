package com.adventofcode.day8;

class Password {
    String findPassword(String seed, int start, int length) {
        int step = 1;
        while(seed.length() < start + length) {
            seed += new StringBuilder(seed.substring(step - 1, step - 1 + step)).reverse().toString();
            step++;
        }
        return seed.substring(start, start + length);
    }
}