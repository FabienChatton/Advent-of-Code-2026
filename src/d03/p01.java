package d03;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;

public class p01 {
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
          for (int z = 1; y + z < chars.length && x + z < chars.length; z++) {
            if (
                chars[y + z][x]     == TREE &&
                chars[y]    [x + z] == TREE &&
                chars[y + z][x + z] == TREE
            ) {
              count++;
            }
          }
        }
      }
    }
    System.out.println(count);
  }
}
