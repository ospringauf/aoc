package aoc2026;

import common.AocPuzzle;
import common.Util;
import io.vavr.collection.*;

//--- Day 1:  ---
// https://adventofcode.com/2026/day/1

class Day01 extends AocPuzzle {

    public static void main(String[] args) {
        System.out.println("=== part 1");
        timed(() -> new Day01().part1());
        System.out.println("=== part 2");
        timed(() -> new Day01().part2());
    }

//    List<String> data = file2lines("input01.txt");
	List<String> data = Util.splitLines(example);

    void part1() {
    }

    void part2() {
    }

    static String example = """
""";
}
