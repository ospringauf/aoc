package aoc2026;

import java.util.concurrent.atomic.DoubleAdder;

import common.AocPuzzle;
import common.Point;
import common.PointMap;
import common.Util;
import io.vavr.Function2;
import io.vavr.collection.List;
import io.vavr.collection.Set;

//--- Day 7:  ---
// https://adventofcode.com/2026/day/7

class Day07a extends AocPuzzle {

    public static void main(String[] args) {
        System.out.println("=== part 1"); // 15286,14726
        timed(() -> new Day07().part1());
        System.out.println("=== part 2");
//        timed(() -> new Day07a().part2());
    }

    List<String> data = file2lines("input07.txt");
//	List<String> data = Util.splitLines(example);
    List<Instr> instructions = data.map(Instr::parse);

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
	    
	    Instr invert() {
	    	return new Instr(dep.single(), "from", List.of(loc), Point.P0.minus(pos));
	    }
	}
	
    PointMap<String> part1() {
        
//        instructions = instructions.appendAll(instructions.filter(i -> i.type.equals("from")).map(Instr::invert));
//        System.out.println(instructions);

        
        PointMap<String> map = new PointMap<>();
        //while (! map.containsValue("SHOVEL")) {
        boolean cont = true;
        List<Instr> remi = instructions;
        
        
        
        while (cont) {
            List<Instr> next = List.empty();
            
            for (Instr i : remi) {
                if (i.type.equals("at")) {
                    map.putC(i.pos, i.loc);
                    continue;
                }
                
                if (i.type.equals("from") && map.containsValue(i.dep.single())) {
                    var p = map.findPoint(i.dep.single());
                    map.putC(p.plus(i.pos), i.loc);
                    continue;
                }

                if (i.type.equals("from") && map.containsValue(i.loc)) {
                    var p = map.findPoint(i.loc);
                    map.putC(p.minus(i.pos), i.dep.single());
                    continue;
                }

                if (i.type.equals("middle") && i.dep.forAll(map::containsValue)) {
                    var p1 = map.findPoint(i.dep.get(0));
                    var p2 = map.findPoint(i.dep.get(1));
                    var p = p1.plus(p2);
                    map.putC(Point.of(p.x()/2, p.y()/2), i.loc);
                    continue;
                }

                if (i.type.equals("middle") && map.containsValue(i.loc) && map.containsValue(i.dep.get(0))) {
                    var p1 = map.findPoint(i.dep.get(0));
                    var p2 = map.findPoint(i.loc);
                    var p = p2.plus(p2.minus(p1));
                    map.putC(p, i.dep.get(1));
                    continue;
                }

                if (i.type.equals("middle") && map.containsValue(i.loc) && map.containsValue(i.dep.get(1))) {
                	var p1 = map.findPoint(i.loc);
                    var p2 = map.findPoint(i.dep.get(1));
                    var p = p1.minus(p2.minus(p1));
                    map.putC(p, i.dep.get(0));
                    continue;
                }

                next = next.append(i);
            }
            cont = next.size() < remi.size();
            remi = next;
        }
        System.out.println("found: " + map.size());
        System.out.println("found: " + map.values());
        System.out.println("rem: " + remi.size());
        remi.forEach(i -> System.out.println(i));
        
        System.out.println(map.findPoint("SHOVEL"));
        return map;
    }

    void part2() {
        var map = part1();
        
        var diags = instructions.filter(i -> i.type.equals("middle")).map(i -> i.dep.toSet().add(i.loc));
//        System.out.println(diags);
        
        boolean cont = true;
        while (cont) {
        	cont = false;
        	List<Set<String>> next = List.empty();
        	for (var d : diags) {
        		var m = diags.find(x -> x!=d && x.intersect(d).size() == 2);
        		if (m.isDefined()) {
        			next = next.append(d.addAll(m.get()));
        			cont = true;
        		} else {
        			next = next.append(d);
        		}
        	}
        	diags = next;
        }
        
        diags = diags.filter(d -> d.count(p -> map.containsValue(p)) > 1);
        diags = diags.filter(d -> trueDiag(d, map));
        System.out.println("diagonals:");
        diags.forEach(d -> System.out.println(d));
        
//        map.print(s -> '*');
//        var x = List.ofAll(map.keySet()).filter(p -> p.neighbors().count(map::containsKey) == 4);
//        System.out.println(x);
        
//        Function2<Point, Point, Boolean>  diag = (Point a, Point b) -> 
//            Math.abs(b.minus(a).x()) == Math.abs(b.minus(a).y()); 
//        var p = List.ofAll(map.keySet());
//        var d = p.toMap(x -> x, x -> p.filter(y -> !y.equals(x) && diag.apply(x, y)));
//        
//        d.filter(e -> e._2.length() > 1).forEach(e -> System.out.println(e._1 + " -> " + e._2));
//        
        System.out.println(map.findPoint("X"));
        
        
        
    }

    boolean trueDiag(Set<String> d, PointMap<String> map) {
    	var p = d.filter(map::containsValue).map(map::findPoint).toList();
    	var a = p.get(1).minus(p.get(0));
    	return Math.abs(a.x()) == Math.abs(a.y());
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
