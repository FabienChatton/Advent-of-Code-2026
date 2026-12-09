package d09;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.Map;

public class p01 {
  final int UP = 0b0001;
  final int DOWN = 0b0010;
  final int LEFT = 0b0100;
  final int RIGHT = 0b1000;

  final Map<Character, Integer> CHAR_TO_MASK = Map.of(
          '|', UP | DOWN,
          '-', LEFT | RIGHT,
          'F', DOWN | RIGHT,
          '7', DOWN | LEFT,
          'L', UP | RIGHT,
          'J', UP | LEFT
  );

  final Map<Integer, Character> MASK_TO_CHAR = Map.of(
          UP | DOWN, '|',
          LEFT | RIGHT,   '-',
          DOWN | RIGHT,  'F',
          DOWN | LEFT,  '7',
          UP | RIGHT,  'L',
          UP | LEFT,  'J'
  );

  final Map<Character, Long> BASE_TIMES = Map.of(
          '|', 2L,
          '-', 3L,
          'F', 5L,
          '7', 7L,
          'L', 11L,
          'J', 13L
  );

  int gridLength;

  void main() throws IOException {
    String input = Files.readString(Path.of("./input"));
    String[] split = input.split("\n");
    gridLength = split.length;
    char[][] grid = new char[gridLength][gridLength];
    for (int y = 0; y < gridLength; y++) {
      for (int x = 0; x < gridLength; x++) {
        grid[y][x] = split[y].charAt(x);
      }
    }

    long cost = deduce(grid);
    System.out.println(cost);
  }

  long deduce(char[][] grid) {
    boolean changed = true;
    while (changed) {
      changed = false;

      for (int y = 0; y < gridLength; y++) {
        for (int x = 0; x < gridLength; x++) {
          if (grid[y][x] != '.') {
            continue;
          }

          int required = 0;
          int impossible = 0;

          // up (y - 1, x)
          int northState = checkNeighbor(grid, y - 1, x, DOWN);
          if (northState == 1) {
            required |= UP;
          } else if (northState == -1) {
            impossible |= UP;
          }

          // down (y + 1, x)
          int southState = checkNeighbor(grid, y + 1, x, UP);
          if (southState == 1) {
            required |= DOWN;
          } else if (southState == -1) {
            impossible |= DOWN;
          }

          // right (y, x - 1)
          int westState = checkNeighbor(grid, y, x - 1, RIGHT);
          if (westState == 1) {
            required |= LEFT;
          } else if (westState == -1) {
            impossible |= LEFT;
          }

          // left (y, x + 1)
          int eastState = checkNeighbor(grid, y, x + 1, LEFT);
          if (eastState == 1) {
            required |= RIGHT;
          } else if (eastState == -1) {
            impossible |= RIGHT;
          }

          int reqCount = Integer.bitCount(required);
          int impCount = Integer.bitCount(impossible);

          if (reqCount == 2) {
            grid[y][x] = MASK_TO_CHAR.get(required);
            changed = true;
          } else if (impCount == 2) {
            int deducedMask = (UP | DOWN | LEFT | RIGHT) ^ impossible;
            grid[y][x] = MASK_TO_CHAR.get(deducedMask);
            changed = true;
          }
        }
      }
    }

    return cost(grid);
  }


  // -1 -> impossible
  // 0 -> unknow
  // 1 -> must
  int checkNeighbor(char[][] grid, int ny, int nx, int oppositeDir) {
    if (ny < 0 || ny >= gridLength || nx < 0 || nx >= gridLength) {
      return -1;
    }
    char neighbor = grid[ny][nx];
    if (neighbor == '#') {
      return -1;
    }
    if (neighbor == '.') {
      return 0;
    }
    int neighborMask = CHAR_TO_MASK.get(neighbor);
    if ((neighborMask & oppositeDir) != 0) {
      return 1;
    } else {
      return -1;
    }
  }

  long cost(char[][] grid) {
    long totalTime = 0;
    for (int r = 0; r < grid.length; r++) {
      for (int c = 0; c < grid[0].length; c++) {
        Long baseTime = BASE_TIMES.get(grid[r][c]);
        if (baseTime != null) {
          long positionFactor = 1L + r + (1000L * c);
          totalTime += baseTime * positionFactor;
        }
      }
    }
    return totalTime;
  }
}
