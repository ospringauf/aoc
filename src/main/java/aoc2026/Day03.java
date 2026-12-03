package aoc2026;

import common.AocPuzzle;
import common.Point;
import common.PointMap;
import common.Util;
import io.vavr.collection.*;

//--- Day 03:  ---
// https://adventofcode.com/2026/day/3

class Day03 extends AocPuzzle {

    public static void main(String[] args) {
        System.out.println("=== part 1"); // 283
        timed(() -> new Day03().part1());
        System.out.println("=== part 2"); // 947
        timed(() -> new Day03().part2());
    }

    List<String> data = file2lines("input03.txt");
//	List<String> data = Util.splitLines(example);
	PointMap<Character> m = new PointMap<Character>();

    void part1() {
        m.read(data);
        
        int squares = 0;
        var c = m.findPoints('#').toList();
        for (var tl: c) {
            var trc = c.filter(p -> p.y() == tl.y() && p.x() > tl.x()).toList();
            for (var tr : trc) {
                var a = tr.x() - tl.x();
                if (c.contains(tl.translate(0, a)) && c.contains(tr.translate(0, a)))
                    squares++;
                
            }
        }
        
        System.out.println(squares);
    }

    void part2() {
        m.read(data);
        
        int squares = 0;
        var c = m.findPoints('#').toList();
        for (var tl: c) {
            var trc = c.filter(p -> p.y() >= tl.y() && p.x() > tl.x()).toList();
            for (var tr : trc) {
                var dx = tr.x() - tl.x();
                var dy = tr.y() - tl.y();
                if (c.contains(tl.translate(-dy, dx)) && c.contains(tr.translate(-dy, dx)))
                    squares++;
                
            }
        }
        
        System.out.println(squares);
    }

    static String example = """
#######
#######
#######
#######
#######
#######
#######
""";
}
