package d07;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class p021 {
    record Point(int x, int y) {}

    Map<String, Point> points = new HashMap<>();
    Map<String, String> instructions = new HashMap<>();
    Map<String, Set<String>> keyEquals = new HashMap<>();

    void main() throws IOException {
        String input = Files.readString(Path.of("./input"));

        String[] split = input.split("\n");
        for (String line : split) {
            String[] s = line.split(" ");
            instructions.put(s[0], line);
        }

        initEquals();
        expendFrom();
        expendBetween();
        tryBetweenEquals();
        System.out.println();
    }

    void expendFrom() {
        List<String> fromInstructions = instructions.values().stream().filter(s -> s.contains("from")).toList();
        for (String fromInstruction : fromInstructions) {
            List<String> expended = expendedFromInstruction(fromInstruction);
            for (String instruction : expended) {
                String[] split = instruction.split(" ");
                instructions.put(split[0], instruction);
            }
        }
    }

    void expendBetween() {
        List<String> betweens = instructions.values().stream().filter(s -> s.contains("between")).toList();
        for (String between : betweens) {
            List<String> expended = expendedBetween(between);
            for (String instruction : expended) {
                String[] split = instruction.split(" ");
                instructions.put(split[0], instruction);
            }
        }
    }

    List<String> expendedBetween(String betweenInstruction) {
        List<String> ret = new ArrayList<>();

        // a is between x and b
        // x <-> a <-> b
        // x is -_dst_ab_x,-_dst_ab_y from a
        // _dst_ab_x dstX a b
        // _dst_ab_y dstY a b

        String[] split = betweenInstruction.split(" ");
        String a = split[0];
        String x = split[3];
        String b = split[5];

        String dstAB = "_DST_" + a + "_" + b;

        ret.add(dstAB + "_X" + " dstX " + a + " " + b);
        ret.add(dstAB + "_Y" + " dstY " + a + " " + b);
        ret.add(x + " is " + "-" + dstAB + "_X," + "-" + dstAB + "_Y from " + a);


        // b is -_dst_ax_x,-_dst_ax_y from a
        String dstAX = "_DST_" + a + "_" + x;
        ret.add(dstAX + "_X" + " dstX " + a + " " + x);
        ret.add(dstAX + "_Y" + " dstY " + a + " " + x);
        ret.add(b + " is " + "-" + dstAX + "_X," + "-" + dstAX + "_Y from " + a);
        return ret;
    }

    List<String> expendedFromInstruction(String fromInstruction) {
        List<String> ret = new ArrayList<>();
        // A is +17,-161 from B
        // B is -17,+161 from A

        String[] split = fromInstruction.split(" ");
        String a = split[0];
        String b = split[4];
        String[] nums = split[2].split(",");
        int num0 = Integer.parseInt(nums[0]);
        int num1 = Integer.parseInt(nums[1]);
        int num0N = -num0;
        int num1N = -num1;

        String num0NS = num0N >= 0 ? "+" + num0N : "" + num0N;
        String num1NS = num1N >= 0 ? "+" + num1N : "" + num1N;

        ret.add(b + " is " + num0NS + "," + num1NS + " from " + a);
        return ret;
    }

    void initEquals() {
        for (String instruction : instructions.values()) {
            String[] split = instruction.split(" ");
            String key = split[0];
            keyEquals.computeIfAbsent(key, _ -> new HashSet<>());
            keyEquals.get(key).add(key);
            if (instruction.contains("from")) {
                String fromKey = split[4];
                keyEquals.computeIfAbsent(fromKey, _ -> new HashSet<>());
                keyEquals.get(fromKey).add(fromKey);

            } else if (instruction.contains("between")) {
                String fromKey1 = split[3];
                String fromKey2 = split[5];
                keyEquals.computeIfAbsent(fromKey1, _ -> new HashSet<>());
                keyEquals.get(fromKey1).add(fromKey1);
                keyEquals.computeIfAbsent(fromKey2, _ -> new HashSet<>());
                keyEquals.get(fromKey2).add(fromKey2);
            }
        }
    }

    boolean intersect(Set<String> a, Set<String> b) {
        HashSet<String> tmp = new HashSet<>(a);
        tmp.retainAll(b);
        return !tmp.isEmpty();
    }

    boolean intersect(String a, String b) {
        return intersect(keyEquals.get(a), keyEquals.get(b));
    }

    void tryBetweenEquals() {
        List<String> betweenInstructions = instructions.values().stream().filter(s -> s.contains("between")).toList();

        for (String instruction1 : betweenInstructions) {
            String[] split1 = instruction1.split(" ");
            String a1 = split1[0];
            String b1 = split1[3];
            String c1 = split1[5];

            for (String instruction2 : betweenInstructions) {
                if (instruction1.equals(instruction2)) {
                    continue;
                }
                String[] split2 = instruction2.split(" ");
                String a2 = split2[0];
                String b2 = split2[3];
                String c2 = split2[5];

                // a is between b and c
                // d is between b and c
                // a = d, d = a
                if (intersect(b1, b2) && intersect(c1, c2)) {
                    keyEquals.get(a1).add(a2);
                    keyEquals.get(a2).add(a1);
                }

                // a is between b and c
                // a is between d and c
                // b = d, d = b
                if (intersect(a1, a2) && intersect(c1, c2)) {
                    keyEquals.get(b1).add(b2);
                    keyEquals.get(b2).add(b1);
                }

                // a is between b and c
                // a is between b and d
                // c = d, d = c
                if (intersect(a1, a2) && intersect(b1, b2)) {
                    keyEquals.get(c1).add(c2);
                    keyEquals.get(c2).add(c1);
                }
            }
        }
    }

    Point getPoint(String finalKey) {
        Stack<String> callStack = new Stack<>();
        Stack<String> tmpStack = new Stack<>();
        callStack.push(finalKey);
        tmpStack.push(finalKey);

        while (!tmpStack.isEmpty()) {
            String key = tmpStack.pop();
            List<String> dependsOn = dependsOn(instructions.get(key));
            for (String depends : dependsOn) {
                callStack.push(depends);
                tmpStack.push(depends);
            }
        }

        while (!callStack.isEmpty()) {
            String key = callStack.pop();
            Point point = eval(instructions.get(key));
            points.put(key, point);
        }

        return points.get(finalKey);
    }

    List<String> dependsOn(String instruction) {
        List<String> dependsOn = new ArrayList<>();
        if (instruction.contains("from")) {
            String[] split = instruction.split(" ");
            dependsOn.add(split[4]);
        } else if (instruction.contains("between")) {
            String[] split = instruction.split(" ");
            dependsOn.add(split[3]);
            dependsOn.add(split[5]);
        } else if (instruction.contains("dst")) {
            // _dst_ab_x dstX a b
            // _dst_ab_x dstY a b
            String[] split = instruction.split(" ");
            dependsOn.add(split[2]);
            dependsOn.add(split[3]);
        }
        return dependsOn;
    }

    Point eval(String instruction) {
        Point point = null;
        if (instruction.contains("is at")) {
            String[] split = instruction.split(" ");
            String[] num = split[3].split(",");
            int x = Integer.parseInt(num[0]);
            int y = Integer.parseInt(num[1]);

            point = new Point(x, y);
        } else if (instruction.contains("from")) {
            String[] split = instruction.split(" ");
            String fromKey = split[4];
            Point fromPoint = points.get(fromKey);
            String[] num = split[2].split(",");
            int x = Integer.parseInt(num[0]);
            int y = Integer.parseInt(num[1]);

            point = new Point(fromPoint.x + x, fromPoint.y + y);
        } else if (instruction.contains("between")) {
            String[] split = instruction.split(" ");
            String fromKey1 = split[3];
            String fromKey2 = split[5];
            Point fromPoint1 = points.get(fromKey1);
            Point fromPoint2 = points.get(fromKey2);

            point = new Point((fromPoint1.x + fromPoint2.x) / 2, (fromPoint1.y + fromPoint2.y) / 2);
        }
        return point;
    }
}
