package d11;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.HashSet;
import java.util.List;
import java.util.Set;
import java.util.function.BiFunction;
import java.util.function.BiPredicate;
import java.util.stream.Collectors;

public class p02 {

    interface Instruction extends BiFunction<Long, Long, Long> {}
    interface Test extends BiPredicate<Long, Long> {}

    void main() throws IOException {
        String input = Files.readString(Path.of("input"));
        String[] lines = input.split("\n");
        List<String> reversedLine = Arrays.stream(lines).toList().reversed();
        Set<Long> acc = Set.of(2026L);
        int l = 0;
        for (String line : reversedLine) {
            System.out.println(l++);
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
            } else if (split[3].equals("-")){
                acc = acc.stream().map(a -> mirror(a, n)).collect(Collectors.toSet());
            }
        }

        System.out.println(acc.size());
    }

    Set<Long> revTest(Set<Long> acc1, Long n, Long testVal, Test test, Instruction instruction) {
        Set<Long> ret = new HashSet<>();
        // skiped ?
        acc1.stream()
                .filter(acc -> !test.test(acc, testVal))
                .forEach(ret::add);

        // eval
        acc1.stream()
                .map(acc -> instruction.apply(acc, n))
                .filter(acc -> test.test(acc, testVal))
                .forEach(ret::add);
        return ret;
    }

    boolean lt(Long acc, Long n) {
        return acc < n;
    }

    boolean gt(Long acc, Long n) {
        return acc > n;
    }

    Long revAdd(Long acc1, Long n) {
        return acc1 - n;
    }

    Long mirror(Long acc1, Long n) {
        return n - acc1;
    }
}
