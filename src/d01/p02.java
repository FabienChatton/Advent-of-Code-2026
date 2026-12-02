package d01;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Arrays;
import java.util.Comparator;
import java.util.Map;
import java.util.Optional;
import java.util.stream.Collectors;

public class p02 {
  static void main() throws IOException {
    String input = Files.readString(Path.of("./input"));
    Map<Integer, Long> map = Arrays.stream(input.split("\n"))
            .map(Integer::parseInt)
            .collect(Collectors.groupingBy(
                    n -> n,
                    Collectors.counting()
            ));
    Optional<Integer> reduce = map.entrySet().stream()
            .sorted(Map.Entry.comparingByValue())
            .limit(3)
            .map(Map.Entry::getKey)
            .reduce((i, a) -> i * a);
    System.out.println(reduce);
  }
}
