package aoc2026;

import common.AocPuzzle;
import common.Util;
import io.vavr.collection.*;

//--- Day 11:  ---
// https://adventofcode.com/2026/day/11

class Day11 extends AocPuzzle {

    public static void main(String[] args) {
        System.out.println("=== part 1"); // 144239902
        timed(() -> new Day11().part1());
        System.out.println("=== part 2");
        timed(() -> new Day11().part2());
    }

//    List<String> data = file2lines("input11.txt");
	List<String> data = Util.splitLines(example);

    void part1() {
        
        long acc = 2026;
        for (var i : data) {
            var f = split(i, " ");

            if (f.length() == 9) {
                var cmp = f.l(8);
                if (f.s(7).equals("<") && acc >= cmp) continue;
                if (f.s(7).equals(">") && acc <= cmp) continue;
            }
            
            if (f.s(3).equals("+")) 
                acc += f.l(4);
            else 
                acc = f.l(2) - acc;
        }
        
        System.out.println(acc);
    }

    void part2() {
        
        List<Long> acc = List.of(2026L);
        data = data.reverse();
        
        for (var i : data) {

            var n = acc.flatMap(x -> mapback(i, x));
            // System.out.println(i + "  -  " + acc.size() + " -> " + n.size());
            System.out.println(i + "  -  " + acc + " -> " + n);
            acc = n;
            acc = acc.distinct();            
        }
        
        System.out.println(acc.sorted());        
        System.out.println(acc.size());
    }

    List<Long> mapback(String i, long acc) {
        var f = split(i, " ");
        var x = 0L;

        if (f.s(3).equals("+")) 
            x = acc - f.l(4);
        else 
            x = f.l(2) - acc;
        
        if (f.length() == 9) {
            var cmp = f.l(8);
            if (f.s(7).equals("<")) {
                List<Long> r = List.empty();
                if (x < cmp) r = r.append(x);
                if (acc >= cmp) r = r.append(acc);
                return r;
            }
            if (f.s(7).equals(">")) {
                List<Long> r = List.empty();
                if (x > cmp) r = r.append(x);
                if (acc <= cmp) r = r.append(acc);
                return r;
            }
        }
        return List.of(x);
        
    }

    static String example = """
acc = acc + 48 if acc < 460
acc = 1538 - acc
acc = 2109 - acc if acc > 1055
acc = acc + 513
acc = acc + -8 if acc > 1554
acc = 3937 - acc
acc = 4773 - acc if acc > 2385
acc = acc + 1 if acc > 2380
acc = 4765 - acc if acc < 2382
acc = acc + -1 if acc < 2384
acc = 4769 - acc if acc < 2385
acc = acc + -359
""";
    
// (2026) = acc + -359 // acc = 2385
// (2385) = 4769 - acc if acc < 2385 // 2384, 2385
// (2384, 2385) = acc + -1 if acc < 2384 // 2384, 2385            
// (2384, 2385) = 4765 - acc if acc < 2382 // 

    
}
