package aoc2026;

import common.AocPuzzle;
import common.Util;
import io.vavr.collection.*;

//--- Day 5: Rhythmic Factory ---
// https://adventofcode.com/2026/day/5

class Day05 extends AocPuzzle {

    public static void main(String[] args) {
        System.out.println("=== part 1"); // 23972
        timed(() -> new Day05().part1());
        System.out.println("=== part 2"); // 41361389
        timed(() -> new Day05().part2());
    }

//	String data = example;
    String data = input;
    List<String> ops = Util.splitFields(data.replaceAll("\\[","").replaceAll("\\]", ""));
		
    void part1() {
        var combinations = List.of(0,1,2,3).flatMap(x -> ops.crossProduct(x));
        var nums = combinations.map(l -> apply(l, 0)).toList();
        
        List<Integer> v = nums.distinct().toList();
        System.out.println(v.size());
        System.out.println(v.sum());
    }
    
    void part2() {
        Set<Integer> nums = HashSet.of(0);
        boolean cont = true;
        while (cont) {
            var next = nums.flatMap(n -> ops.map(op -> apply2(op, n)));
            var nums2 = nums.addAll(next);
            cont = nums2.size() > nums.size();
            nums = nums2;
        }

        List<Integer> v = nums.toList();
        System.out.println(v.size());
        System.out.println(v.sum());
    }

    int apply(List<String> l, int n) {
        for (var op : l) n = apply(op, n);
        return n;
    }

    int apply2(String op, int n) {
        var a = apply(op, n);
        return (a >= 10000)? n : a;        
    }
    
    int apply(String op, int n) {
        if (op.equals("bksp")) {
            return n/10;
        }
        if (op.endsWith("oct")) {
            return Integer.parseInt(Integer.toOctalString(n));
        }
        if (op.contains("->")) {
            var f = op.split("->");
            var s = Integer.toString(n).replaceAll(f[0], f[1]);
            return Integer.parseInt(s);
        }
        if (op.contains("*")) {
            return n * Integer.parseInt(op.substring(1));
        }
        if (op.contains("/")) {
            return n / Integer.parseInt(op.substring(1));
        }
        
        return n*10 + Integer.parseInt(op);
    }

    static String example = "[9] [*9] [/2] [1->9] [oct] [bksp]";
    
    static String input = "[6] [oct] [*5] [0->3] [1->9] [*9] [bksp] [/2] [9]";
}
