package aoc2026;

import common.AocPuzzle;
import io.vavr.collection.List;

//--- Day 01: Dusty Shed ---
// https://adventofcode.com/2026/day/1

class Day01 extends AocPuzzle {

	public static void main(String[] args) {
		System.out.println("=== part 1");
		timed(() -> new Day01().part1());
		System.out.println("=== part 2");
		timed(() -> new Day01().part2());
	}

	List<String> data0 = file2lines("input01.txt");
//	List<String> data0 = Util.splitLines(example);
	List<Integer> data = data0.map(Integer::parseInt);

	void part1() {
	    
	    var d = data.sortBy(n -> data.count(x -> x.equals(n))).reverse().distinct().take(3);
	    
		System.out.println(d);
		System.out.println(d.product());
	}

	void part2() {
        var d = data.sortBy(n -> data.count(x -> x.equals(n))).distinct().take(3);
        
        System.out.println(d);
        System.out.println(d.product());
	}

	static String example = """
57
57
55
57
76
78
57
45
43
78
43
76
43
78
57
45
57
76
43
43
76
""";
}
