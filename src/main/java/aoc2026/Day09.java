package aoc2026;

import common.AocPuzzle;
import common.Point;
import common.PointMap;
import common.Util;
import io.vavr.collection.HashMap;
import io.vavr.collection.HashSet;
import io.vavr.collection.List;
import io.vavr.collection.Set;

//--- Day 9: Peaceful Parlor ---
// https://adventofcode.com/2026/day/9

class Day09 extends AocPuzzle {

    public static void main(String[] args) {
        System.out.println("=== part 1"); // 7925609561
        timed(() -> new Day09().part1());
        System.out.println("=== part 2");
        timed(() -> new Day09().part2());
    }

//    List<String> data = file2lines("input09.txt");
	List<String> data = Util.splitLines(example1);

    void part1() {
        var m = new PointMap<Character>();
        m.read(data);
        
        boolean cont = true;
        while (cont) {
            cont = false;
            var dmg = m.findPoints('.');
            
            for (var d : dmg) {
                Set<Character> cand = HashSet.ofAll("-7J|LF".toCharArray());
                
                var e = m.getOrDefault(d.east(), ' ');
                var w = m.getOrDefault(d.west(), ' ');
                var n = m.getOrDefault(d.north(), ' ');
                var s = m.getOrDefault(d.south(), ' ');
                
                if (contains(" #|LF", e)) cand = inters("|7J", cand);
                if (contains("-J7", e)) cand = inters("-LF", cand);
                
                if (contains(" #|7J", w)) cand = inters("|LF", cand);
                if (contains("-FL", w)) cand = inters("-7J", cand);
                
                if (contains(" #-JL", n)) cand = inters("-7F", cand);
                if (contains("|7F", n)) cand = inters("|JL", cand);
                
                if (contains(" #-7F", s)) cand = inters("-JL", cand);
                if (contains("|JL", s)) cand = inters("|7F", cand);
                
                if (cand.size() == 1) {
//                    System.out.println("found1");
                    cont = true;
                    m.put(d, cand.single());
                }
            }
        }

        var pp = HashMap.of('-', '-', '|', '|', '#', '#', '.', '.', 'L', '└', 'J', '┘', '7', '┐', 'F', '┌'); 
        
        System.out.println();
        m.print(c -> pp.apply(c));
        System.out.println();
        
        var c = List.ofAll(m.keySet()).map(p -> cost(m,p)).sum();
        System.out.println(c);
    }
    
    long cost(PointMap<Character> m, Point p) {
        var c = m.get(p);
        var c0 = switch (c) {
            case '|': yield 2;
            case '-': yield 3;
            case 'F': yield 5;
            case '7': yield 7;
            case 'L': yield 11;
            case 'J': yield 13;
            default: yield 0;
        };
        
        if (c0==0) return 0;
        
        var f = 1 + p.y() + 1000*p.x();
        return c0*f;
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
