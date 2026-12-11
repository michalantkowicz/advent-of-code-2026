package com.adventofcode.day8;

import com.adventofcode.common.Pair;

class Password {
    String findPassword(String seed, long start, int length) {
        StringBuilder result = new StringBuilder();
        
        for(long position = start; position < start + length; position++) {
            Pair<Long> iterationAndOffset = findIterationAndOffset(seed, position);
            while(iterationAndOffset.a() > 0) {
                long iteration = iterationAndOffset.a();
                long offset = iterationAndOffset.b();
                iterationAndOffset = findIterationAndOffset(seed, iteration + (iteration - offset));
            }
            result.append(seed.charAt((int)(iterationAndOffset.b()-1)));
        }
        
        return result.toString();
    }

    Pair<Long> findIterationAndOffset(String seed, long position) {
        long length = seed.length();
        long step = 0;
        while (position > length + step) {
            length += step;
            step++;
        }
        return new Pair<>(step, (step == 0) ? position : (position - length));
    }
}