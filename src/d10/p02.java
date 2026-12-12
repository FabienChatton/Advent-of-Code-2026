package d10;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class p02 {
    record Point(int x, int y) {
        int dst(int otherX, int otherY) {
            return Math.abs(x - otherX) + Math.abs(y - otherY);
        }

        int dst(Point otherPoint) {
            return dst(otherPoint.x, otherPoint.y);
        }
    }

    static class GraphLink extends HashMap<Point, Set<Point>> {}

    void main() throws IOException {
        String input = Files.readString(Path.of("./input"));
        String[] regions = input.split("\n\n");
        long total = 1;
        for (String region : regions) {
            String[] lines = region.split("\n");
            Set<Point> points = new HashSet<>();
            Set<Point> startPoints = new HashSet<>();
            Set<Point> endPoints = new HashSet<>();

            int y = -1;
            for (String line : lines) {
                y++;
                for (int x = 0; x < line.length(); x++) {
                    char c = line.charAt(x);
                    if (c == '#') {
                        continue;
                    }
                    if (c == '.') {
                        points.add(new Point(x, y));
                    } else if (c == '@') {
                        points.add(new Point(x, y));
                        startPoints.add(new Point(x, y));
                    } else if (c == 'S') {
                        points.add(new Point(x, y));
                        endPoints.add(new Point(x, y));
                    }
                }
            }

            GraphLink graphLink = computeGraphLink(points);
            List<Map<Point, Integer>> listDstToEnd = endPoints.stream().map(end -> computeDstToEnd(end, graphLink)).toList();
            Map<Point, Integer> mapDstToEnd = new HashMap<>();
            for (Map<Point, Integer> pointIntegerMap : listDstToEnd) {
                for (Point point : pointIntegerMap.keySet()) {
                    mapDstToEnd.put(point, pointIntegerMap.get(point));
                }
            }

            total *= broadcast(mapDstToEnd, startPoints, endPoints, graphLink);
        }

        System.out.println(total);
    }

    final int[][] dirs = new int[][]{{-1, 0}, {1, 0}, {0, -1}, {0, 1}};
    record State(Set<Point> robots, int step, int score) implements Comparable<State> {
        @Override
        public int compareTo(State o) {
            return Integer.compare(score, o.score);
        }
    }

    int broadcast(Map<Point, Integer> dst, Set<Point> initialRobots, Set<Point> endPoints, GraphLink graphLink) {
        PriorityQueue<State> priority = new PriorityQueue<>();
        Set<Set<Point>> visited = new HashSet<>();

        int initialFarthest = getFarthest(initialRobots, dst);
        priority.add(new State(initialRobots, 0, initialFarthest));
        visited.add(initialRobots);

        while (!priority.isEmpty()) {
            State current = priority.poll();
            if (allInShelters(current.robots, endPoints)) {
                return current.step;
            }

            int nextStep = current.step + 1;
            for (int[] dir : dirs) {
                Set<Point> nextRobots = getDirPoints(current.robots, dir, graphLink);
                if (!visited.contains(nextRobots)) {
                    visited.add(nextRobots);
                    int farthest = getFarthest(nextRobots, dst);
                    int score = nextStep + farthest;
                    priority.add(new State(nextRobots, nextStep, score));
                }
            }
        }
        return -1;
    }

    boolean allInShelters(Set<Point> robots, Set<Point> endPoints) {
        return endPoints.containsAll(robots);
    }

    int getFarthest(Set<Point> points, Map<Point, Integer> dsts) {
        int farthest = Integer.MIN_VALUE;
        for (Point point : points) {
            Integer dst = dsts.get(point);
            farthest = Math.max(dst, farthest);
        }
        return farthest;
    }

    Set<Point> getDirPoints(Set<Point> points, int[] dir, GraphLink graphLink) {
        Set<Point> futures = new HashSet<>();
        for (Point point : points) {
            Set<Point> neighbors = graphLink.get(point);
            Point future = point;
            for (Point neighbor : neighbors) {
                if (neighbor.x == point.x + dir[0] && neighbor.y == point.y + dir[1]) {
                    future = neighbor;
                    break;
                }
            }
            futures.add(future);
        }
        return futures;
    }

    GraphLink computeGraphLink(Set<Point> points) {
        GraphLink graphLink = new GraphLink();
        for (Point point : points) {
            for (Point otherPoint : points) {
                int dst = point.dst(otherPoint);
                if (dst == 1) {
                    graphLink.computeIfAbsent(point, _ -> new HashSet<>());
                    graphLink.get(point).add(otherPoint);
                }
            }
        }
        return graphLink;
    }

    Map<Point, Integer> computeDstToEnd(Point endPoint, GraphLink graphLink) {
        Map<Point, Integer> map = new HashMap<>();
        Queue<Point> currentStep = new ArrayDeque<>();
        Queue<Point> nextSteps = new ArrayDeque<>();
        currentStep.add(endPoint);
        int step = 0;
        boolean proceeded;
        do {
            proceeded = false;
            while (!currentStep.isEmpty()) {
                Point currentPoint = currentStep.poll();
                map.putIfAbsent(currentPoint, step);

                Set<Point> nextPoints = graphLink.get(currentPoint);
                for (Point nextPoint : nextPoints) {
                    if (map.containsKey(nextPoint)) {
                        continue;
                    }
                    nextSteps.add(nextPoint);
                    proceeded = true;
                }
            }
            step++;
            currentStep = new ArrayDeque<>(nextSteps);
        } while (proceeded);
        return map;
    }

}
