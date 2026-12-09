package d09;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;
import java.util.Map;

public class p02 {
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
    int expectedLoopLength;

    void main() throws IOException {
        String input = Files.readString(Path.of("./input"));
        String[] split = input.split("\n");
        gridLength = split.length;
        int obstructions = 0;
        char[][] grid = new char[gridLength][gridLength];
        for (int y = 0; y < gridLength; y++) {
            for (int x = 0; x < gridLength; x++) {
                char c = split[y].charAt(x);
                grid[y][x] = c;
                if (c == '#') {
                    obstructions++;
                }
            }
        }

        expectedLoopLength = gridLength * gridLength - obstructions;

        char[][] solvedGrid = deduce(grid);
        System.out.println(cost(solvedGrid));
    }

    char[][] deduce(char[][] grid) {
        char[][] ret = copy(grid);
        boolean progressed = true;

        while (progressed) {
            progressed = false;
            for (int y = 0; y < gridLength; y++) {
                for (int x = 0; x < gridLength; x++) {
                    if (ret[y][x] != '.') {
                        continue;
                    }

                    int[] reqImp = getRequiredImpossible(ret, y, x, 0, 0);
                    int required = reqImp[0];
                    int impossible = reqImp[1];

                    if ((required & impossible) != 0) {
                        return null;
                    }

                    int reqCount = Integer.bitCount(required);
                    int impCount = Integer.bitCount(impossible);
                    if (reqCount > 2 || impCount > 2) {
                        return null;
                    }

                    if (reqCount == 2) {
                        char placed = MASK_TO_CHAR.get(required);
                        ret[y][x] = placed;
                        if (hasPrematureClosedLoop(ret, x, y)) {
                            return null;
                        }
                        progressed = true;
                    } else if (impCount == 2) {
                        int deducedMask = (UP | DOWN | LEFT | RIGHT) ^ impossible;
                        char placed = MASK_TO_CHAR.get(deducedMask);
                        ret[y][x] = placed;
                        if (hasPrematureClosedLoop(ret, x, y)) {
                            return null;
                        }
                        progressed = true;
                    } else if (hypothetical(required, impossible).isEmpty()) {
                        return null;
                    }
                }
            }
        }

        if (isSolved(ret)) {
            return ret;
        }

        int bestY = -1;
        int bestX = -1;
        List<Integer> bestCandidates = null;

        loop:
        for (int y = 0; y < gridLength; y++) {
            for (int x = 0; x < gridLength; x++) {
                if (ret[y][x] == '.') {
                    int[] reqImp = getRequiredImpossible(ret, y, x, 0, 0);
                    List<Integer> candidates = hypothetical(reqImp[0], reqImp[1]);
                    if (candidates.isEmpty()) {
                        return null;
                    }
                    if (bestCandidates == null || candidates.size() < bestCandidates.size()) {
                        bestCandidates = candidates;
                        bestY = y;
                        bestX = x;
                        if (bestCandidates.size() == 2) {
                            break loop;
                        }
                    }
                }
            }
        }

        if (bestY == -1) {
            return null;
        }

        for (Integer hypotheticalMask : bestCandidates) {
            char[][] branch = copy(ret);
            branch[bestY][bestX] = MASK_TO_CHAR.get(hypotheticalMask);

            if (hasPrematureClosedLoop(branch, bestX, bestY)) {
                continue;
            }

            char[][] solved = deduce(branch);
            if (solved != null) {
                return solved;
            }
        }

        return null;
    }


    // length of loop or -1 if invalide
    int traceClosedLoop(char[][] grid, int startX, int startY) {
        Integer startMask = CHAR_TO_MASK.get(grid[startY][startX]);
        if (startMask == null) {
            return -1;
        }

        int out = -1;
        for (int dir : new int[]{UP, DOWN, LEFT, RIGHT}) {
            if ((startMask & dir) != 0) {
                out = dir;
                break;
            }
        }
        if (out == -1) {
            return -1;
        }

        int x = startX;
        int y = startY;
        int count = 0;

        while (true) {
            switch (out) {
                case UP -> y--;
                case DOWN -> y++;
                case LEFT -> x--;
                case RIGHT -> x++;
            }
            count++;

            if (y < 0 || y >= gridLength || x < 0 || x >= gridLength) {
                return -1;
            }
            char ch = grid[y][x];
            if (ch == '#' || ch == '.') {
                return -1;
            }

            int from = opposite(out);
            if (x == startX && y == startY) {
                Integer endMask = CHAR_TO_MASK.get(grid[startY][startX]);
                if (endMask == null || (endMask & from) == 0) {
                    return -1;
                }
                return count;
            }

            Integer curMask = CHAR_TO_MASK.get(ch);
            if (curMask == null || (curMask & from) == 0) {
                return -1;
            }
            out = curMask ^ from;
        }
    }

    boolean hasPrematureClosedLoop(char[][] grid, int startX, int startY) {
        int length = traceClosedLoop(grid, startX, startY);
        return length > 0 && length < expectedLoopLength;
    }

    boolean isSolved(char[][] grid) {
        return traceClosedLoop(grid, 0, 0) == expectedLoopLength;
    }

    List<Integer> hypothetical(int required, int impossible) {
        List<Integer> ret = new ArrayList<>();
        for (Integer mask : MASK_TO_CHAR.keySet()) {
            if ((mask & impossible) == 0 && (mask & required) == required) {
                ret.add(mask);
            }
        }
        return ret;
    }

    int[] getRequiredImpossible(char[][] ret, int y, int x, int required, int impossible) {
        int northState = checkNeighbor(ret, y - 1, x, DOWN);
        if (northState == 1) {
            required |= UP;
        } else if (northState == -1) {
            impossible |= UP;
        }

        int southState = checkNeighbor(ret, y + 1, x, UP);
        if (southState == 1) {
            required |= DOWN;
        } else if (southState == -1) {
            impossible |= DOWN;
        }

        int westState = checkNeighbor(ret, y, x - 1, RIGHT);
        if (westState == 1) {
            required |= LEFT;
        } else if (westState == -1) {
            impossible |= LEFT;
        }

        int eastState = checkNeighbor(ret, y, x + 1, LEFT);
        if (eastState == 1) {
            required |= RIGHT;
        } else if (eastState == -1) {
            impossible |= RIGHT;
        }
        return new int[]{required, impossible};
    }


    int opposite(int dir) {
        if (dir == UP) return DOWN;
        if (dir == DOWN) return UP;
        if (dir == LEFT) return RIGHT;
        if (dir == RIGHT) return LEFT;
        return -1;
    }

    char[][] copy(char[][] grid) {
        char[][] ret = new char[gridLength][gridLength];
        for (int y = 0; y < gridLength; y++) {
            for (int x = 0; x < gridLength; x++) {
                ret[y][x] = grid[y][x];
            }
        }
        return ret;
    }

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