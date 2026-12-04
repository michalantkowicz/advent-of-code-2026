package com.adventofcode.day4;

import java.util.ArrayList;
import java.util.Arrays;
import java.util.List;

class BarcodePrinter {
    long sumShortestInstructions(List<String> barcodes) {
        long sum = 0L;

        for (String barcode : barcodes) {
            List<String> allowed = getNonQuestionMarks(barcode);
            if (allowed.size() <= 1) {
                sum += 1;
            } else {
                sum += findShortestRepeating(barcode, allowed);
            }
        }

        return sum;
    }

    private long findShortestRepeating(String barcode, List<String> allowed) {
        List<String> variants = generateAllVariants(barcode, "", barcode.charAt(0), allowed);

        for (int i = 0; i < barcode.length(); i++) {
            List<String> newVariants = new ArrayList<>();

            for (String variant : variants) {
                String repeated = getRepeated(barcode, variant);
                if (matches(repeated, barcode)) {
                    return i + 1;
                }

                newVariants.addAll(generateAllVariants(barcode, variant, barcode.charAt(i + 1), allowed));
            }
            variants = newVariants;
        }

        return barcode.length();
    }

    private static String getRepeated(String barcode, String variant) {
        return variant.repeat(Math.ceilDiv(barcode.length(), variant.length())).substring(0, barcode.length());
    }

    private List<String> generateAllVariants(String barcode, String prefix, char current, List<String> allowed) {
        if (current != '?') {
            return List.of(prefix + current);
        }
        List<String> result = new ArrayList<>();
        for (String a : allowed) {
            String candidate = prefix + a;
            if (validate(barcode, candidate)) {
                result.add(candidate);
            }
        }
        return result;
    }

    private boolean validate(String barcode, String candidate) {
        while (candidate.length() < barcode.length()) {
            candidate += "?";
            if (matches(getRepeated(barcode, candidate), barcode)) {
                return true;
            }
        }
        return false;
    }
    
    long sumShortestInstructionsWithoutSubstitution(List<String> barcodes) {
        long sum = 0L;
        for (String barcode : barcodes) {
            List<String> allowed = getNonQuestionMarks(barcode);
            if (allowed.size() <= 1) {
                sum += 1;
            } else {
                sum += findShortestRepeating(barcode);
            }
        }
        return sum;
    }

    private long findShortestRepeating(String barcode) {
        for (int i = 1; i <= barcode.length(); i++) {
            String candidate = barcode.substring(0, i);
            if (getNonQuestionMarks(candidate).size() > 1 && matches(candidate, barcode)) {
                return i;
            }
        }
        return barcode.length();
    }

    private boolean matches(String candidate, String barcode) {
        for (int i = 0; i < candidate.length(); i++) {
            if (candidate.charAt(i) != '?') {
                for (int j = 0; (candidate.length() * j + i) < barcode.length(); j++) {
                    char c = barcode.charAt(candidate.length() * j + i);
                    if (candidate.charAt(i) != c && c != '?') {
                        return false;
                    }
                }
            }
        }
        return true;
    }

    private List<String> getNonQuestionMarks(String barcode) {
        return Arrays.stream(barcode.split("")).filter(s -> !"?".equals(s)).distinct().toList();
    }
}