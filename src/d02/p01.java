package d02;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public class p01 {
  private final String waypoints = "roygbv";
  private final Map<Character, Integer> waypointsDst = new HashMap<>();

  void main() throws IOException {
    String input = Files.readString(Path.of("./input")).split("\n")[0];
    for (int i = 0; i < waypoints.length(); i++) {
      waypointsDst.put(waypoints.charAt(i), i);
    }

    int dst = 0;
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
