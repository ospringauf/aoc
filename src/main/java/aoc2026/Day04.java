package aoc2026;

import common.AocPuzzle;
import io.vavr.collection.List;

//--- Day 4: Perilous Pier ---
// https://adventofcode.com/2026/day/4

class Day04 extends AocPuzzle {

    public static void main(String[] args) {
        System.out.println("=== part 1"); // 7902
        timed(() -> new Day04().part1());
        System.out.println("=== part 2"); // 1928
        timed(() -> new Day04().part2());
    }

    List<String> data = file2lines("input04.txt");
//	List<String> data = Util.splitLines(example2);

    void part1() {
        var r = data.map(s -> instr(s)).sum();
        System.out.println(r);
    }

    void part2() {
        var s = data.mkString();
        var r = instr(s);
        System.out.println(r);
    }

    int instr(String s) {
        List<Character> all = List.ofAll(s.toCharArray());
                
        int l = 0;
        boolean found = false;
        while (!found) {
            l++;
            found = doable(all, l);
        }
        System.out.println(s + "  ->  " + l);
        return l;
    }

    boolean doable(List<Character> all, int l) {
        for (int i=0; i<l; ++i) {
            var c = all.drop(i).sliding(l, l).map(List::head).distinct().toList().removeAll('?');
//            System.out.println(i + " -> " + x);
            if (c.length() > 1)
                return false;
        }
        
        return true;
    }

    static String example1 = """
rgbrgbrgbr
?rv
o??v???y
??bg?v??
??b?????
???
""";
    
    static String example2 = """
rro??
?g
?g???
??r?????
??g?
??
yy?v?o
???v
b?g??
?y??v?or
????r?o
??
?????
?r??v?r            
""";
}
