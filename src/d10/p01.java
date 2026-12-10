package d10;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class p01 {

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


      int pathCost = startPoints.stream()
              .map(point -> getShortest(point, endPoints, graphLink))
              .reduce(0, Integer::sum);

      total *= pathCost;
    }

    System.out.println(total);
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

  int getShortest(Point startPoint, Set<Point> endPoints, GraphLink graphLink) {
    Set<Point> visited = new HashSet<>();
    Queue<Point> currentStep = new ArrayDeque<>();
    Queue<Point> nextSteps = new ArrayDeque<>();
    currentStep.add(startPoint);
    visited.add(startPoint);
    int step = 0;
    do {
      while (!currentStep.isEmpty()) {
        Point currentPoint = currentStep.poll();
        if (endPoints.contains(currentPoint)) {
          return step;
        }
        Set<Point> nextPoints = graphLink.get(currentPoint);
        for (Point nextPoint : nextPoints) {
          if (!visited.contains(nextPoint)) {
            visited.add(nextPoint);
            nextSteps.add(nextPoint);
          }
        }
      }
      step++;
      currentStep = new ArrayDeque<>(nextSteps);
    } while (true);
  }

}
