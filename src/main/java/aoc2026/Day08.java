package aoc2026;

import java.util.HashMap;

import common.AocPuzzle;
import common.Util;
import io.vavr.collection.*;

//--- Day 8: Word Pass ---
// https://adventofcode.com/2026/day/8

class Day08 extends AocPuzzle {

    public static void main(String[] args) {
        System.out.println("=== part 1"); // fhpqmsdhpqnfqmfh
        timed(() -> new Day08().part1());
        System.out.println("=== part 2"); // mqnfsdqpqnfsdhpm
        timed(() -> new Day08().part2());
    }


    void part1() {
        System.out.println(generate1("abcde", 60, 8));
        System.out.println(generate1("snfmqphd", 1679, 16));
    }

    void part2() {
        System.out.println(generate2("abcde", 60, 8));
        System.out.println(generate2("snfmqphd", 1679L, 16));
    }


    String generate2(String seed, long start, int len) {
        long start1 = 100000000000000L + start - 1;

        var r = List.range(start1, start1 + len).map(i -> calcchar(i, seed)).mkString();
        return r;
    }

    char calcchar(long pos, String seed) {
        if (pos < seed.length())
            return seed.charAt((int) pos);

        var step = calcstep(pos - seed.length());

        long prev = seed.length() + calclen(step - 1);
        var i = pos - prev;
        var source = 2 * (step - 1) - i;
        return calcchar(source, seed);
    }

    long calcstep(long pos) {
        pos += 1;
        return (long) Math.ceil((-1 + Math.sqrt(1 + 8 * pos)) / 2);
    }

    long calclen(long step) {
        return (step * (step + 1)) / 2;
    }

    String generate1(String seed, int start, int len) {
        var c = List.ofAll(seed.toCharArray());
        int n = 1;
        while (c.length() < start + len) {
            var s = c.drop(n - 1).take(n);
            c = c.appendAll(s.reverse());
            n++;

        }
        return c.drop(start - 1).take(len).mkString();
    }

}
