package aoc2026;

import common.AocPuzzle;
import common.Direction;
import common.Point;
import common.PointMap;
import common.Util;
import io.vavr.Function3;
import io.vavr.collection.HashSet;
import io.vavr.collection.List;
import io.vavr.collection.Set;

//--- Day 10:  ---
// https://adventofcode.com/2026/day/10

class Day10 extends AocPuzzle {

    public static void main(String[] args) {
        System.out.println("=== part 1"); // 49312972800
        timed(() -> new Day10().part1());
        System.out.println("=== part 2");
        timed(() -> new Day10().part2());
    }
    
    class RsMap extends PointMap<Character> {

        public List<RsMap> split() {
            var bb = boundingBox();
            
            var ys = List.ofAll(bb.yRange());
            var xs = List.ofAll(bb.xRange());
            var vl = xs.filter(x -> ys.forAll(y -> get(Point.of(x,y)) == '#'));
            
            return vl.sliding(2).map(l -> submap(l.head(), l.last())).toList();            
        }

        public RsMap submap(int x1, int x2) {
            var bb = boundingBox();
            var ys = List.ofAll(bb.yRange());
            var m = new RsMap();
            for (var x : List.rangeClosed(x1, x2)) {
                ys.forEach(y -> m.put(Point.of(x, y), get(Point.of(x, y))));
            }
            m.shiftToOrigin();
            return m;
        }
        
//        
        
        Function3<Integer, Point, Point, Set<String>> gp = (l,s,e) -> this.genPaths(l, s, e);
        Function3<Integer, Point, Point, Set<String>> mgp = gp.memoized();
        
        Set<String> genPaths1(int len, Point start, Point end) {
        	return mgp.apply(len, start, end);
//        	System.out.println(len + " / " + start + " -> " + end + ": " + r);
//        	return r;
        }
        
        Set<String> genPaths(int len, Point start, Point end) {
        	
        	if (end.equals(start) && len==0)
        		return HashSet.of("");
        	
        	if (len == 0)
        		return HashSet.empty();
        	
        	var p = end;
        	
        	Set<String> all = HashSet.empty(); 
        	for (var dir : List.of(Direction.UP, Direction.DOWN, Direction.LEFT, Direction.RIGHT)) {
        		var n = p.translate(dir);
        		var v = get(n);
        		
        		if (v == '#') {
        			var pp = genPaths1(len-1, start, p);
        			all = all.addAll(pp.map(s -> s + dir.instruction()));
        		} else {
        			var pp = genPaths1(len-1, start, n);
        			all = all.addAll(pp.map(s -> s + dir.opposite().instruction()));
        		}
        	}
        	
        	return all;
        }
        
    }

//    String input = file2string("input10.txt");
    String input = example;
    
	List<String> data = split(input, "\n\n").toList();

    void part1() {
        var r = data.map(s -> solve1(s)).product();
        System.out.println(r);
    }

    void part2() {
//        var r = data.map(s -> solve2(s)).product();
//        System.out.println(r);
        
        solve2(data.get(0));
//        data.map(s -> solve2(s));
    }

    long solve1(String data) {
        var m = new RsMap();
        m.read(Util.splitLines(data));
        
        var robots = m.findPoints('@');
        var shelters = m.findPoints('S');
        
        robots.forEach(p -> m.put(p, '.'));
        
        List<Integer> res = List.empty();
        
        for (var r : robots) {
            var p = m.dijkstraAll(r, x -> x != '#');
            var sp = shelters.map(s -> p.distance.getOrDefault(s, Integer.MAX_VALUE));
            res = res.append(sp.min().get());
        }
        
        System.out.println(res);
                    
        return res.sum().longValue();
    }
    
    long solve2(String data) {
        System.out.println("-- solve");
        System.out.println(data);
        
        var mm = new RsMap();
        mm.read(Util.splitLines(data));
        
        var maps = mm.split();

        var m1 = maps.get(0);
        var start = m1.findPoint('@');
        var end  = m1.findPoint('S');

        m1.print();
        
//        System.out.println("paths: " + m1.genPaths1(4, start, start.south()));
        
        var p = m1.genPaths(14, start, end);
        System.out.println(p.head());
        System.out.println(p.size() + " paths");

//        System.out.println("--- instructions");
//		var pp = maps.map(m -> m.genPaths1(21, start, end));
//		System.out.println(pp.map(x -> x.length()));
//		var c = pp.count(x -> x.contains("RRRRDLLLLDDDDRRUURRDD"));
//		System.out.println("found: " + c);
//        var u = pp.reduce((ma, mb) -> ma.intersect(mb));
//        System.out.println(u);
        
        return 0;
    }


    static String example = """
###################
#@#...#@....#@....#
#.#.#.#.###.#.#####
#...#.#.#.#.#.#...#
#.#####.#.#.#.#.#.#
#....S#...#S#...#S#
###################

#########################
#@..#.#@....#@..#.#@....#
#.###.#.#####.#.#.#####.#
#.....#.#...#.#.#.#.#...#
#####.#.#.###.###.#.#.###
#....S#....S#....S#....S#
#########################

#########################
#@..#...#@....#.#@......#
#.#.#.#.#.#####.#.#.#####
#.#...#.#.#.....#.#.....#
#.#######.#.###.#.#####.#
#...#...#.#...#.#.#...#.#
#.#.#.###.###.#.#.###.#.#
#.#....S#.....#S#...#..S#
#########################
""";
}
