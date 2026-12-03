package d03;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class p02 {
  final char TREE = '#';
  void main() throws IOException {
    String input = Files.readString(Path.of("./input"));

    String[] input2d = input.split("\n");
    char[][] chars = new char[input2d.length][input2d[0].length()];
    for (int i = 0; i < input2d.length; i++) {
      for (int j = 0; j < input2d[i].length(); j++) {
        chars[i][j] = input2d[i].charAt(j);
      }
    }

    int count = 0;
    for (int y = 0; y < chars.length; y++) {
      for (int x = 0; x < chars[y].length; x++) {
        if (chars[y][x] == TREE) {
          for (int r = 0; r < chars.length; r++) {
            for (int z = 1;
                 y + z < chars.length && y + z >= 0 &&
                 x + r < chars.length && x + r >= 0 &&
                 y + r < chars.length && y + r >= 0 &&
                 x - z < chars.length && x - z >= 0 &&
                 y + z + r < chars.length && y + z + r >= 0 &&
                 x - z + r < chars.length && x - z + r >= 0
                    ; z++) {
              if (
                      chars[y + z][x + r]     == TREE &&
                      chars[y + r]    [x - z] == TREE &&
                      chars[y + z + r][x - z + r] == TREE
              ) {
                count++;
              }
            }
          }
        }
      }
    }
    System.out.println(count);
  }
}
