package aoc2026;

import common.AocPuzzle;
import common.Point;
import common.PointMap;
import common.Util;
import io.vavr.collection.*;

//--- Day 10:  ---
// https://adventofcode.com/2026/day/10

class Day10 extends AocPuzzle {

    public static void main(String[] args) {
        System.out.println("=== part 1"); // 49312972800
//        timed(() -> new Day10().part1());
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
        
    }

    String input = file2string("input10.txt");
//    String input = example;
    
	List<String> data = split(input, "\n\n").toList();

    void part1() {
        var r = data.map(s -> solve1(s)).product();
        System.out.println(r);
    }

    void part2() {
//        var r = data.map(s -> solve2(s)).product();
//        System.out.println(r);
        
        //solve2(data.get(1));
        data.map(s -> solve2(s));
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
        var mm = new RsMap();
        mm.read(Util.splitLines(data));
        
        var maps = mm.split();

        
        var size = maps.map(m -> m.countValues('.')+2).product();
        System.out.println(maps.length() + " maps");
        System.out.println(size);
        
//        maps.forEach(m -> m.print());
        
        
//        var robots = maps.map(m -> m.findPoints('@'));
//        var shelters = maps.map(m -> m.findPoints('S'));
//
//        System.out.println(robots);
//        System.out.println(shelters);
        
        return 0;
    }


    List<PointMap<Character>> splitMaps(PointMap<Character> m) {
        // TODO Auto-generated method stub
        return null;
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
