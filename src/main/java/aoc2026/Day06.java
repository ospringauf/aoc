package aoc2026;

import static common.Point.P0;

import common.AocPuzzle;
import common.Point;
import common.PointMap;
import common.Util;
import io.vavr.Function1;
import io.vavr.collection.*;

//--- Day 6: Obscured Airfield ---
// https://adventofcode.com/2026/day/6

class Day06 extends AocPuzzle {

    public static void main(String[] args) {
        timed(() -> new Day06().solve());
    }

    List<String> data = file2lines("input06.txt");
//	List<String> data = Util.splitLines(example);

    void solve() {
        var d = data.map(s -> s.replace('-', ' ').replace(',', ' ')).map(s -> Util.string2ints(s));
        var lights = d.flatMap(x -> x).distinct().sorted();
//        System.out.println(lights);
        int a = (int) Math.sqrt(lights.length());
        System.out.println("square size: " + a);

        var conn = lights.toMap(x -> x, x -> connected(x, d));
//        conn.forEach(e -> System.out.println(e._1 + " -> " + e._2.mkString(" ")));

        // seed: place one corner (first light with only 2 connections)
        var map = new PointMap<Integer>();
        var corner = conn.find(e -> e._2.size() == 2).get();
        map.put(P0, corner._1());
        map.put(P0.south(), corner._2().head());
        map.put(P0.east(), corner._2().tail().head());

        var placed = List.ofAll(map.values());
//        System.out.println(placed);

        System.out.println("placing");

        while (placed.size() < lights.size()) {

            outer: for (int y = 0; y < a; ++y) {
                for (int x = 0; x < a; ++x) {
                    var p = Point.of(x, y);
                    if (map.containsKey(p))
                        continue;

                    // any candidate must connect to already placed lights on neighbor grid
                    // positions
                    var mustConnect = p.neighbors().filter(map::containsKey).map(map::get);
                    var cand = lights.removeAll(placed).filter(l -> conn.getOrElse(l, null).containsAll(mustConnect));

                    if (cand.size() == 1) {
                        var lp = cand.single();
                        map.put(p, lp);
//                        System.out.println(p + " -> " + lp);
                        placed = placed.append(lp);
                        break outer;
                    }
                }
            }
        }

        System.out.println("=== part 1"); // 700
        System.out.println("center: " + map.get(Point.of(a / 2, a / 2)));

        System.out.println("=== part 2"); // 34,50

        // var p123 = List.of(Point.of(11,20), Point.of(10,22), Point.of(12, 20));
        // var locateLight = 7;
        
        var p123 = List.of(Point.of(47, 30), Point.of(29, 59), Point.of(56, 35));
        var locateLight = 2026;

        var shift = p123.head();

        // shift map so that light 1 is at (0,0)
        map = shiftMap(map, P0.minus(map.findPoint(1)));

        // current positions of lights 1,2,3
        var l123 = List.of(1, 2, 3).map(map::findPoint);
        var lx = map.findPoint(locateLight);

        Function1<Point, Point> id = p -> p;
        Function1<Point, Point> rot1 = id.andThen(Point::rotLeft);
        Function1<Point, Point> rot2 = rot1.andThen(Point::rotLeft);
        Function1<Point, Point> rot3 = rot2.andThen(Point::rotLeft);

        System.out.println("== transforming");
        for (var r : List.of(id, rot1, rot2, rot3)) {
            for (var rf : List.of(r, r.andThen(Point::flipY), r.andThen(Point::flipX))) {

                // rotate/flip lights 1,2,3 and see if they end up at the expected positions
                var newpos = rf.andThen(p -> p.plus(shift));
                var p123x = l123.map(newpos);
                var ok = p123x.eq(p123);
                if (ok)
                    System.out.println(p123x + " -> " + newpos.apply(lx));
            }
            r = r.andThen(p -> p.rotLeft());
        }
    }

    PointMap<Integer> shiftMap(PointMap<Integer> m, Point d) {
        PointMap<Integer> r = new PointMap<>();
        for (var p : m.keySet()) {
            r.put(p.translate(d.x(), d.y()), m.get(p));
        }
        return r;
    }

    Set<Integer> connected(Integer x, List<List<Integer>> d) {
        Set<Integer> s = HashSet.empty();
        for (var y : d) {
            if (y.head().equals(x))
                s = s.addAll(y.tail());
            if (y.tail().contains(x))
                s = s.add(y.head());
        }
        return s;
    }

    static String example = """
            7-8
            6-9,8
            1-4,6
            5-7,6,2
            9-2,4
            3-1
            8-3
            """;
}
