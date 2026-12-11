package d11;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.function.BiFunction;
import java.util.stream.Collectors;

public class p021 {
    interface Instruction extends BiFunction<Interval, Long, Interval> {}

    interface Test extends BiFunction<Interval, Long, Optional<Interval>> {}

    record Interval(Long begin, Long end) {  // inclusif
        Long size() {
            return end - begin + 1;
        }
    }

    void main() throws IOException {
        String input = Files.readString(Path.of("input"));
        String[] lines = input.split("\n");
        List<String> reversedLine = Arrays.stream(lines).toList().reversed();

        Set<Interval> acc = new HashSet<>();
        acc.add(new Interval(2026L, 2026L));
        int l = 0;
        for (String line : reversedLine) {
            System.out.println(l++);
            System.out.println("size: " + acc.size());
            String[] split = line.split(" ");
            long n;
            if (split[3].equals("+")) {
                n = Long.parseLong(split[4]);
            } else {
                n = Long.parseLong(split[2]);
            }
            if (line.contains("if")) {
                Long testVal = Long.parseLong(split[8]);
                Test test;
                Instruction instruction;
                if (split[7].equals(">")) {
                    test = this::gt;
                } else {
                    test = this::lt;
                }
                if (split[3].equals("+")) {
                    instruction = this::revAdd;
                } else {
                    instruction = this::mirror;
                }

                acc = revTest(acc, n, testVal, test, instruction);
            } else if (split[3].equals("+")) {
                acc = acc.stream().map(a -> revAdd(a, n)).collect(Collectors.toSet());
            } else if (split[3].equals("-")) {
                acc = acc.stream().map(a -> mirror(a, n)).collect(Collectors.toSet());
            }
        }

        long total = 0;
        for (Interval interval : acc) {
            total += interval.size();
        }

        System.out.println(total);
    }

    Set<Interval> revTest(Set<Interval> acc1, Long n, Long testVal, Test test, Instruction instruction) {
        Set<Interval> ret = new HashSet<>();
        // skiped ?
        acc1.stream()
                .flatMap(acc -> not(test, acc, testVal).stream())
                .forEach(ret::add);

        // eval
        acc1.stream()
                .map(acc -> instruction.apply(acc, n))
                .flatMap(acc -> test.apply(acc, testVal).stream())
                .forEach(ret::add);
        return merge(ret);
    }

    Optional<Interval> gt(Interval interval, Long n) {
        long minAllowed = n + 1;
        if (interval.end() < minAllowed) {
            return Optional.empty();
        }
        long newBegin = Math.max(interval.begin(), minAllowed);
        return Optional.of(new Interval(newBegin, interval.end()));
    }

    Optional<Interval> lt(Interval interval, Long n) {
        long maxAllowed = n - 1;
        if (interval.begin() > maxAllowed) {
            return Optional.empty();
        }
        long newEnd = Math.min(interval.end(), maxAllowed);
        return Optional.of(new Interval(interval.begin(), newEnd));
    }

    List<Interval> not(Test test, Interval interval, Long n) {
        Optional<Interval> tested = test.apply(interval, n);
        if (tested.isEmpty()) {
            return List.of(interval);
        }
        return minus(interval, tested.get());
    }

    List<Interval> minus(Interval source, Interval toRemove) {
        if (toRemove.end() < source.begin()) {
            return List.of(source);
        }
        if (toRemove.begin() > source.end()) {
            return List.of(source);
        }

        List<Interval> res = new ArrayList<>();
        if (source.begin() < toRemove.begin()) {
            long leftEnd = Math.min(source.end(), toRemove.begin() - 1);
            if (source.begin() <= leftEnd) {
                res.add(new Interval(source.begin(), leftEnd));
            }
        }
        if (source.end() > toRemove.end()) {
            long rightBegin = Math.max(source.begin(), toRemove.end() + 1);
            if (rightBegin <= source.end()) {
                res.add(new Interval(rightBegin, source.end()));
            }
        }
        return res;
    }

    Set<Interval> merge(Set<Interval> intervals) {
        List<Interval> sorted = intervals.stream()
                .sorted(Comparator.comparing(Interval::begin))
                .toList();

        Set<Interval> ret = new HashSet<>();
        Interval current = sorted.get(0);

        for (int i = 1; i < sorted.size(); i++) {
            Interval next = sorted.get(i);
            Set<Interval> pairMerged = merge(current, next);

            if (pairMerged.size() == 1) {
                current = pairMerged.iterator().next();
            } else {
                ret.add(current);
                current = next;
            }
        }

        ret.add(current);
        return ret;
    }

    Set<Interval> merge(Interval interval1, Interval interval2) {
        if (interval1.begin() > interval2.begin()) {
            Interval tmp = interval1;
            interval1 = interval2;
            interval2 = tmp;
        }
        boolean adjacentOrOverlapping = interval2.begin() <= interval1.end() + 1;
        if (adjacentOrOverlapping) {
            long mergedEnd = Math.max(interval1.end(), interval2.end());
            return Set.of(new Interval(interval1.begin(), mergedEnd));
        }
        return Set.of(interval1, interval2);
    }

    Interval revAdd(Interval acc1, Long n) {
        return new Interval(acc1.begin() - n, acc1.end() - n);
    }

    Interval mirror(Interval acc1, Long n) {
        return new Interval(n - acc1.end(), n - acc1.begin());
    }
}