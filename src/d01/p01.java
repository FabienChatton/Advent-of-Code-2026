package d01;

import java.io.FileReader;
import java.io.IOException;
import java.io.StringReader;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Collectors;

public class p01 {
  static void main() throws IOException {
    String input = Files.readString(Path.of("./input"));
    Map<Integer, Long> map = Arrays.stream(input.split("\n"))
            .map(Integer::parseInt)
            .collect(Collectors.groupingBy(
                    n -> n,
                    Collectors.counting()
            ));
    Optional<Integer> reduce = map.entrySet().stream()
            .sorted(Map.Entry.comparingByValue(Comparator.reverseOrder()))
            .limit(3)
            .map(Map.Entry::getKey)
            .reduce((i, a) -> i * a);
    System.out.println(reduce);
  }
}
