package aoc2026;

import common.AocPuzzle;
import common.Direction;
import common.Point;
import common.PointMap;
import common.Util;
import io.vavr.collection.HashMap;
import io.vavr.collection.HashSet;
import io.vavr.collection.List;
import io.vavr.collection.Map;
import io.vavr.collection.Set;

//--- Day 9: Peaceful Parlor ---
// https://adventofcode.com/2026/day/9

class Day09 extends AocPuzzle {

	public static void main(String[] args) {
		System.out.println("=== part 1"); // 7925609561
		timed(() -> new Day09().part1());
		System.out.println("=== part 2"); // 8668446421 (current calculation takes 1h)
		timed(() -> new Day09().part2());
	}

//    List<String> data = file2lines("input09.txt");
	List<String> data = Util.splitLines(example2);

	class Board extends PointMap<Character> {

	    public int totalWires = 0;
		static Set<Character> WIRES = HashSet.ofAll("-7J|LF".toCharArray());

		public void print() {
			var pp = HashMap.of('L', '└', 'J', '┘', '7', '┐', 'F', '┌');
			print(x -> pp.getOrElse(x, x));
		}

		Set<Character> candidates(Point d) {
			var cand = WIRES;

			var e = getOrDefault(d.east(), ' ');
			var w = getOrDefault(d.west(), ' ');
			var n = getOrDefault(d.north(), ' ');
			var s = getOrDefault(d.south(), ' ');

			if (contains(" #|LF", e))
				cand = inters("|7J", cand);
			if (contains("-J7", e))
				cand = inters("-LF", cand);

			if (contains(" #|7J", w))
				cand = inters("|LF", cand);
			if (contains("-FL", w))
				cand = inters("-7J", cand);

			if (contains(" #-JL", n))
				cand = inters("-7F", cand);
			if (contains("|7F", n))
				cand = inters("|JL", cand);

			if (contains(" #-7F", s))
				cand = inters("-JL", cand);
			if (contains("|JL", s))
				cand = inters("|7F", cand);

			return cand;
		}
		
		void infer() {
	        boolean cont = true;
	        while (cont) {
	            cont = false;
	            var dmg = findPoints('.');

	            for (var d : dmg) {
	                var cand = candidates(d);

	                if (cand.size() == 1) {
	                    cont = true;
	                    put(d, cand.single());
	                }
	            }
	        }
	    }

		long cost(Point p) {
			var c = get(p);
			var c0 = switch (c) {
			case '|':
				yield 2;
			case '-':
				yield 3;
			case 'F':
				yield 5;
			case '7':
				yield 7;
			case 'L':
				yield 11;
			case 'J':
				yield 13;
			default:
				yield 0;
			};

			if (c0 == 0)
				return 0;

			var f = 1 + p.y() + 1000 * p.x();
			return c0 * f;
		}
		
		int looplen(Point start) {
			int l = 0;
			var p = start;
			Direction from = null;
			while (true) {
				var c = get(p);
				List<Direction> d = switch(c) {
				case '-' : yield List.of(Direction.EAST, Direction.WEST);
				case '|' : yield List.of(Direction.NORTH, Direction.SOUTH);
				case 'F' : yield List.of(Direction.EAST, Direction.SOUTH);
				case 'L' : yield List.of(Direction.EAST, Direction.NORTH);
				case '7' : yield List.of(Direction.WEST, Direction.SOUTH);
				case 'J' : yield List.of(Direction.WEST, Direction.NORTH);
				default: yield List.empty();
				};

				if (from != null)
					d = d.remove(from);
				if (d.isEmpty())
					return Integer.MAX_VALUE;
				from = d.head();
				l++;
				p = p.translate(from);
				from = from.opposite();
				if (p.equals(start))
					return l;
			}
		}

        long cost() {
            return (long) List.ofAll(keySet()).map(this::cost).sum();
        }

	}

	void part1() {
		var m = new Board();
		m.read(data);

		m.infer();

		System.out.println(m.cost());

//        m.findPoints('.').forEach(p -> m.put(p, (char)('0'+rc.getOrDefault(p, 0))));

		System.out.println();
		m.print();
		System.out.println();
		
		System.out.println("-- try part 2");
		
		m.totalWires = m.keySet().size() - m.findPoints('#').size();
		
		var b = solve(m);
		if (b != null) { 			
			b.print();
			var cost2 = List.ofAll(b.keySet()).map(b::cost).sum();
			System.out.println(cost2);
		}

	}

    
	
	Board solve(Board b) {		
		var dmg = b.findPoints('.');
		if (dmg.isEmpty())
			return b;
		
		Map<Point, Set<Character>> cmap = dmg.toMap(x -> x, x -> b.candidates(x));
				
		if (cmap.exists(t -> t._2.isEmpty()))
			return null;
		
		var cx = cmap.minBy(x -> x._2.size()).get();
		
		for (var c : cx._2) {
			b.put(cx._1, c);
			
			// check for isolated loops
			var loop = b.looplen(cx._1);
			if (loop < b.totalWires) {
				b.put(cx._1, '.');
				continue;
			}
			
			// try to solve
			var b2 = solve(b);
			if (b2 != null)
				return b2;
			else
				b.put(cx._1, '.');
		}
		
		return null;
	}

	boolean contains(String s, Character c) {
		return s.indexOf(c) >= 0;
	}

	Set<Character> inters(String s, Set<Character> c) {
		return c.intersect(HashSet.ofAll(s.toCharArray()));
	}

	void part2() {
	}

	static String example1 = """
			...#..
			......
			F...F.
			L..7..
			......
			...#..
			""";

	static String example2 = """
			..........
			.|.F..|...
			..|....-..
			...L.F-..J
			L...#...-.
			.....-...|
			..7#L..|..
			|.........
			..||..-.-.
			..........
			            """;

}
