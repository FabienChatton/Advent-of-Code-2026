package d06;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class p01 {
    static class GraphLink extends HashMap<Integer, Map<Integer, Boolean>> {}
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
        int center = getCenterDynamic(graphLink);
        System.out.println(center);
    }

    int getCenterDynamic(GraphLink graphLink) {
        Map<Integer, Integer> depth = new HashMap<>();
        for (Integer link : graphLink.keySet()) {
            if (graphLink.get(link).size() < 4) {
                depth.put(link, 0);
            }
        }

        Queue<Integer> linkToCompute = new ArrayDeque<>();
        for (Integer link : depth.keySet()) {
            Set<Integer> nextLinks = graphLink.get(link).keySet();
            for (Integer nextLink : nextLinks) {
                if (!depth.containsKey(nextLink) && !linkToCompute.contains(nextLink)) {
                    linkToCompute.add(nextLink);
                }
            }
        }

        while (!linkToCompute.isEmpty()) {
            Integer link = linkToCompute.poll();
            Map<Integer, Boolean> nextLinks = graphLink.get(link);
            int min = Integer.MAX_VALUE;
            for (Integer nextLink : nextLinks.keySet()) {
                if (depth.get(nextLink) != null) {
                    Integer d = depth.get(nextLink);
                    if (d < min) {
                        min = d;
                    }
                } else {
                    linkToCompute.add(nextLink);
                }
            }
            depth.put(link, min + 1);
        }

        int max = 0;
        int id = 0;
        for (Integer link : depth.keySet()) {
            Integer d = depth.get(link);
            if (d > max) {
                max = d;
                id = link;
            }
        }
        return id;
    }

    int naiveGetCenter(GraphLink graphLink) {
        int max = 0;
        int id = 0;
        Map<Integer, Integer> computed = new HashMap<>();
        for (Integer x : graphLink.keySet()) {
            int depth = naiveRecursiveDepth(graphLink, computed, x);
            if (depth > max) {
                max = depth;
                id = x;
            }
        }
        return id;
    }

    int naiveRecursiveDepth(GraphLink graphLink, Map<Integer, Integer> computed, int id) {
        if (graphLink.get(id).size() != 4) {
            return 0;
        }
        int min = Integer.MAX_VALUE;
        Map<Integer, Boolean> linkMap = graphLink.get(id);
        for (Integer link : linkMap.keySet()) {
            int depth;
            if (computed.get(link) != null) {
                depth = computed.get(link);
            } else {
                depth = naiveRecursiveDepth(graphLink, computed, link) + 1;
                computed.put(link, depth);
            }
            min = Math.min(min, depth);
        }
        return min;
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
