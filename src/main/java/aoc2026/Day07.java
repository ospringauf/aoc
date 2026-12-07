package aoc2026;

import common.AocPuzzle;
import common.Point;
import common.PointMap;
import common.Util;
import io.vavr.Function2;
import io.vavr.collection.List;

//--- Day 7:  ---
// https://adventofcode.com/2026/day/7

class Day07 extends AocPuzzle {

    public static void main(String[] args) {
        System.out.println("=== part 1"); // 15286,14726
        timed(() -> new Day07().part1());
        System.out.println("=== part 2");
        timed(() -> new Day07().part2());
    }

    List<String> data = file2lines("input07.txt");
//	List<String> data = Util.splitLines(example);

	record Instr(String loc, String type, List<String> dep, Point pos) {
	    static Instr parse(String s) {
	        if (s.contains("is at")) {
	            var f = s.split(" is at ");
	            return new Instr(f[0], "at", null, Point.parse(f[1]));
	        }
	        if (s.contains("from")) {
	            var f = Util.splitFields(s);
	            return new Instr(f.get(0), "from", List.of(f.get(4)), Point.parseDelta(f.get(2)));
	        }
	        if (s.contains("between")) {
	            var f = Util.splitFields(s);
	            return new Instr(f.get(0), "middle", List.of(f.get(3), f.get(5)), null);
	        }
	        throw new RuntimeException("unexpected: " + s);
	    }
	}
	
    PointMap<String> part1() {
        var instructions = data.map(Instr::parse);
//        System.out.println(instructions);
        
        PointMap<String> map = new PointMap<>();
        //while (! map.containsValue("SHOVEL")) {
        boolean cont = true;
        while (cont) {
            
//            System.out.println(map.values());
            List<Instr> next = List.empty();
            
            for (Instr i : instructions) {
                if (i.type.equals("at")) {
                    map.put(i.pos, i.loc);
                    continue;
                }
                
                if (i.type.equals("from") && map.containsValue(i.dep.single())) {
                    var p = map.findPoint(i.dep.single());
                    map.put(p.plus(i.pos), i.loc);
                    continue;
                }
                
                if (i.type.equals("middle") && i.dep.forAll(map::containsValue)) {
                    var p1 = map.findPoint(i.dep.get(0));
                    var p2 = map.findPoint(i.dep.get(1));
                    var p = p1.plus(p2);
                    map.put(Point.of(p.x()/2, p.y()/2), i.loc);
                    continue;
                }
                
                next = next.append(i);
            }
            cont = next.size() < instructions.size();
            instructions = next;
        }
        System.out.println("found: " + map.size());
        System.out.println("rem: " + instructions.size());
        
        System.out.println(map.findPoint("SHOVEL"));
        return map;
    }

    void part2() {
        var map = part1();
        
//        map.print(s -> '*');
//        var x = List.ofAll(map.keySet()).filter(p -> p.neighbors().count(map::containsKey) == 4);
//        System.out.println(x);
        
        Function2<Point, Point, Boolean>  diag = (Point a, Point b) -> 
            Math.abs(b.minus(a).x()) == Math.abs(b.minus(a).y()); 
        var p = List.ofAll(map.keySet());
        var d = p.toMap(x -> x, x -> p.filter(y -> !y.equals(x) && diag.apply(x, y)));
        
        d.filter(e -> e._2.length() > 1).forEach(e -> System.out.println(e._1 + " -> " + e._2));
        
        System.out.println(map.findPoint("PCH"));
    }

    static String example = """
A is at 10606,13707
B is +17,-161 from A
C is -91,+60 from D
E is at 10379,13888
G is +0,-0 from H
SHOVEL is between F and C
F is at 9960,13817
D is between E and B""";
}
