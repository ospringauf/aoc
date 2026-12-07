package aoc2026;

import common.AocPuzzle;
import io.vavr.collection.List;

//--- Day 02: Fulminating Farmland ---
// https://adventofcode.com/2026/day/2

class Day02 extends AocPuzzle {

	public static void main(String[] args) {
		System.out.println("=== part 1"); // 3228
		timed(() -> new Day02().part1());
		System.out.println("=== part 2"); // 5443
		timed(() -> new Day02().part2());
	}

//	String data = "obbvb";
	String data = file2string("input02.txt");
	List<Character> program = List.ofAll(data.toCharArray());
	List<Character> colors = List.of('r', 'o', 'y', 'g', 'b', 'v');

	void part1() {
	    
	    var pos = 'r';
	    int t = 0;
	        
	    while (program.length() > 0) {
	        var next = program.head();
	        var d = dist(pos, next);
	        t += d;
	        pos = next;
	        program = program.tail();
	    }

	    System.out.println(t);
	}

	private int dist(Character pos, Character next) {
	    var c = List.ofAll(colors).appendAll(colors);
	    var p = c.indexOf(pos);
	    var d = c.drop(p+1).indexOf(next)+1;
	    return d;
    }

    void part2() {
        var pos = 'r';
        int t = 0;
            
        while (program.length() > 0) {
            var pos0 = pos;
            var rc = colors.filter(program::contains);
            var n = rc.maxBy(c -> dist(pos0,c)).get();
            var d = dist(pos, n);
            t += d;
            pos = n;
            program = program.tail();
        }

        System.out.println(t);
	}
}
