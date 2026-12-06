package d06;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class p02 {
    static class GraphLink extends HashMap<Integer, Map<Integer, Boolean>> {}
    record Pos(int x, int y) {}
    record IdPos(int id, Pos pos) {}
    void main() throws IOException {
        String input = Files.readString(Path.of("./input"));
        GraphLink graphLink = new GraphLink();

        String[] lines = input.split("\n");
        for (String line : lines) {
            String[] links = line.split("-");
            int num0 = Integer.parseInt(links[0]);
            String[] nums = links[1].split(",");
            for (String num : nums) {
                int num1 = Integer.parseInt(num);
                putBothLink(graphLink, num0, num1);
            }
        }

        Set<IdPos> certainPoints = new HashSet<>();
        certainPoints.add(new IdPos(1, new Pos(47,30)));
        certainPoints.add(new IdPos(2, new Pos(29,59)));
        certainPoints.add(new IdPos(3, new Pos(56,35)));

        int target = 4;
        int endTarget = 2026;
        loop:
        while (true) {
            int finalTarget = target;
            if (certainPoints.stream().anyMatch(idPos -> idPos.id == finalTarget)) {
                target++;
                continue;
            }
            if (!graphLink.containsKey(target)) {
                target++;
                continue;
            }
            Set<Pos> possibleCoordinate = null;
            for (IdPos certainPoint : certainPoints) {
                int dst = getDst(graphLink, certainPoint.id, target);
                Set<Pos> computedCoordinate1 = getPossibleCoordinate(certainPoint.pos, dst);
                if (possibleCoordinate == null) {
                    possibleCoordinate = computedCoordinate1;
                } else {
                    possibleCoordinate.retainAll(computedCoordinate1);
                }
                if (possibleCoordinate.size() == 1) {
                    IdPos newIdPos = new IdPos(target, possibleCoordinate.iterator().next());
                    certainPoints.add(newIdPos);
                    if (target == endTarget) {
                        System.out.println(newIdPos);
                        break loop;
                    } else {
                        break;
                    }
                }
            }
            target++;
            target = target % graphLink.size();
        }
    }

    int getDst(GraphLink graphLink, int src, int target) {
        int dst = 1;

        Set<Integer> visitedLink = new HashSet<>();
        Queue<Integer> currentLevel = new ArrayDeque<>();

        currentLevel.add(src);
        visitedLink.add(src);

        loop:
        while (true) {
            Queue<Integer> nextLevel = new ArrayDeque<>();
            while (!currentLevel.isEmpty()) {
                Integer nextLink = currentLevel.poll();
                Set<Integer> nextLinks = graphLink.get(nextLink).keySet();

                for (Integer link : nextLinks) {
                    if (link == target) {
                        break loop;
                    }
                    if (!visitedLink.contains(link)) {
                        nextLevel.add(link);
                        visitedLink.add(link);
                    }
                }
            }
            currentLevel = nextLevel;
            dst++;
        }

        return dst;
    }

    Set<Pos> getPossibleCoordinate(Pos src, int length) {
        Set<Pos> pos = new HashSet<>();
        for (int x = -length; x <= length; x++) {
            for (int y = -length; y <= length; y++) {
                if (Math.abs(x) + Math.abs(y) == length) {
                    pos.add(new Pos(src.x + x, src.y + y));
                }
            }
        }
        return pos;
    }

    void putBothLink(GraphLink graphLink, int num0, int num1) {
        putLink(graphLink, num0, num1);
        putLink(graphLink, num1, num0);
    }

    void putLink(GraphLink graphLink, int num0, int num1) {
        graphLink.computeIfAbsent(num0, _ -> new HashMap<>());
        Map<Integer, Boolean> map = graphLink.get(num0);
        map.put(num1, true);
    }
}
