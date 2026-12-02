package d02;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;
import java.util.stream.Collectors;

public class p02 {
  private final String waypoints = "roygbv";
  private final Map<Character, Integer> waypointsDst = new HashMap<>();

  void main() throws IOException {
    String input = Files.readString(Path.of("./input")).split("\n")[0];
    for (int i = 0; i < waypoints.length(); i++) {
      waypointsDst.put(waypoints.charAt(i), i);
    }

    Map<Character, Long> collect = Arrays.stream(input.split(""))
            .map(s -> s.charAt(0))
            .sorted((o1, o2) -> waypointsDst.get(o1).compareTo(waypointsDst.get(o2)))
            .collect(Collectors.groupingBy(
                    n -> n,
                    Collectors.counting()
            ));


    List<Character> pathOrder = new ArrayList<>();
    pathOrder.addFirst('r');
    LinkedHashSet<Character> checkpointLeft = new LinkedHashSet<>(collect.keySet());
    checkpointLeft.remove('r');
    int iNext = 0;
    while (!checkpointLeft.isEmpty()) {
      int max = -10;
      char cNext = '\0';
      for (Character checkpoint : checkpointLeft) {
        int dst = calculateDst(pathOrder.get(iNext), checkpoint);
        if (dst > max) {
          max = dst;
          cNext = checkpoint;
        }
      }
      iNext++;
      pathOrder.add(iNext, cNext);
      checkpointLeft.remove(cNext);
    }

    int dst = 6;
    List<Character> inputList = new ArrayList<>();
    for (Character c : pathOrder) {
      Long n = collect.get(c);
      for (int l = 0; l < n; l++) {
        inputList.add(c);
      }
    }

    input = inputList.stream()
            .map(Object::toString)
            .reduce((acc, e) -> acc  + e)
            .get();


    dst += calculateDst('r', input.charAt(0));

    for (int i = 0; i < input.length() - 2; i++) {
      char src = input.charAt(i);
      char target = input.charAt(i + 1);
      dst += calculateDst(src, target);
    }

    System.out.println(dst);
  }

  private int calculateDst(char src, char target) {
    Integer srcI = waypointsDst.get(src);
    Integer dstI = waypointsDst.get(target);

    int dst = dstI - srcI;
    if (dst <= 0) {
      dst += 6;
    }
    return dst;
  }
}
