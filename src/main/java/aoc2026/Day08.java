package aoc2026;

import java.util.HashMap;

import common.AocPuzzle;
import common.Util;
import io.vavr.collection.*;

//--- Day x:  ---
// https://adventofcode.com/2026/day/x

class Day08 extends AocPuzzle {

    public static void main(String[] args) {
        System.out.println("=== part 1"); // fhpqmsdhpqnfqmfh
        timed(() -> new Day08().part1());
        System.out.println("=== part 2");
        timed(() -> new Day08().part2());
    }

//    List<String> data = file2lines("input00.txt");
	List<String> data = Util.splitLines(example);

    void part1() {
//        var r = generate("abcde", 60, 8);
        var r = generate("snfmqphd", 1679, 16);
        System.out.println(r);
    }

    void part2() {
        long start1 = 60L;
        String seed = "abcde";
        int len = 8;
        
        long start = 100000000000000L + start1;

        System.out.println("gen long sequence");
        var c = List.ofAll(seed.toCharArray());
        int n=1;
        while (c.length() < 1000000) {
            var s = c.drop(n-1).take(n);
            c = c.appendAll(s.reverse());
            n++;
        }
        
        System.out.println("find cycles");
        java.util.Map<String, List<Integer>> occ = new HashMap<>();
        
        for (int i=100000; i<120000; ++i) {
            var p = c.drop(i-1).take(len).mkString();
            
            var ppos = occ.getOrDefault(p, null);
            ppos = (ppos == null) ? List.of(i) : ppos.append(i);
            
            occ.put(p, ppos);
        }
        
        System.out.println(occ.size());
        
        for (var p : occ.keySet()) {
            var ppos = occ.get(p);
            System.out.println(p + " -> " + ppos);
            var d = ppos.sliding(2).map(l -> l.get(1)-l.get(0)).distinct();
            if (d.isSingleValued()) {
                var cl = d.single();
                var p1 = ppos.head();
                
                if ((start - p1) % cl == 0)
                    System.out.println("likely: " + p);
            }
        }
    }
    
    
    String generate(String seed, int start, int len) {
        var c = List.ofAll(seed.toCharArray());
        int n=1;
        while (c.length() < start+len) {
            var s = c.drop(n-1).take(n);
            c = c.appendAll(s.reverse());
//            System.out.println(c.mkString());
            n++;
            
        }
        return c.drop(start-1).take(len).mkString();
    }


    static String example = """
Seed: abcde
Password start: 60
Password length: 8
""";
    
    static String input = """
Seed: snfmqphd
Password start: 1679
Password length: 16            
            """;
}
