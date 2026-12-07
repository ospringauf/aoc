package aoc2026;

import java.util.HashMap;

import common.AocPuzzle;
import common.Point;
import common.Util;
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
	}
	
	record Dist(String a, String b, Point dist) {	
		Dist invert() {
			return new Dist(b, a, Point.P0.minus(dist));
		}
	}
	
	record Line(List<String> l) {
		
	}
	
	class LocMap extends HashMap<String, Point> {

		public void putC(String s, Point p) {
			if (containsKey(s) && ! get(s).equals(p))
				throw new RuntimeException("diff value");
			put(s, p);
		}
		
	}
	
    LocMap part1() {
                
//        PointMap<String> map = new PointMap<>();
    	var map = new LocMap(); 
    	
        for (var i : instructions.filter(x -> x.type.equals("at"))) {
        	map.putC(i.loc, i.pos);
        }
        
        var dist = instructions.filter(i -> i.type.equals("from")).map(i -> new Dist(i.dep.single(), i.loc, i.pos));
        dist = dist.appendAll(dist.map(Dist::invert));
        
        var lines = instructions.filter(i -> i.type.equals("middle")).map(i -> new Line(List.of(i.dep.get(0), i.loc, i.dep.get(1))));
        
        boolean cont = true;
        
        while (cont) {
        	cont = false;
        	List<Line> next = List.empty();
        	List<Line> del = List.empty();
        	var lcp = lines.crossProduct();
        	for (var lp : lcp) {
        		if (lp._1 != lp._2 && lp._1.l.toSet().intersect(lp._2.l.toSet()).size() >= 2) {
        			next = next.append(new Line(lp._1.l.appendAll(lp._2.l).distinct()));
        			del = del.append(lp._1).append(lp._2);
        			cont = true;
        		}
        	}
        	lines = lines.appendAll(next).reject(del::contains);
        }
        
//        lines.forEach(l -> System.out.println(l));
        
        cont = true;
        
        while (cont) {
        	var ms = map.size();
        	
        	for (var d : dist) {

        		if (map.containsKey(d.a)) {
        			Point p = map.get(d.a).plus(d.dist);
					map.putC(d.b, p);
        		}
        	}
        	
        	for (var l : lines.reject(x -> x.l.forAll(map::containsKey))) {
        		if (l.l.count(map::containsKey) > 1) {
        			var a = l.l.get(0);
        			var b = l.l.get(1);
        			var c = l.l.get(2);
        			var pa = map.get(a);
        			var pb = map.get(b);
        			var pc = map.get(c);
        			
        			if (pa!=null && pc!=null) {
        				var p = pa.plus(pc);
        				p = Point.of(p.x()/2, p.y()/2);
        				map.putC(b, p);
        			} else if (pa!=null && pb!=null) {        				
        				map.putC(c, pb.plus(pb.minus(pa)));
        			} else if (pb!=null && pc!=null) {        				
        				map.putC(a, pb.minus(pc.minus(pb)));
        			}
        		}
        		if (dist.exists(d -> l.l.contains(d.a) && l.l.contains(d.b))) {
        			System.out.println("new case?");
        		}
        		
        	}
        	
        	cont = map.size() > ms;
        }
        
        System.out.println("found: " + map.size());
        System.out.println("found: " + map.values());
        
        System.out.println(map.get("SHOVEL"));
        System.out.println(map.get("FQCBRR"));
        System.out.println(map.get("PN"));
        System.out.println(map.get("X"));
        return map;
    }

    void part2() {
        var map = part1();
      
        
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
