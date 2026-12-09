package d07;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.*;

public class p01 {
  record Pos(int x, int y) {}
  void main() throws IOException {
    String input = Files.readString(Path.of("./input"));

    Map<String, String> instructions = new HashMap<>();
    Map<String, Pos> pos = new HashMap<>();

    String[] lines = input.split("\n");
    for (String line : lines) {
      String split = line.split(" ")[0];
      instructions.put(split, line);
    }

    Stack<String> stack = new Stack<>();
    Stack<String> callStack = new Stack<>();
    String keyToEval = "SHOVEL";
    stack.push(keyToEval);
    callStack.push(keyToEval);
    while (!stack.isEmpty()) {
      String key = stack.pop();
      List<String> dependOn = createCallStack(instructions, key);
      for (String s : dependOn) {
        stack.push(s);
        callStack.push(s);
      }
    }

    while (!callStack.isEmpty()) {
      String key = callStack.pop();
      eval(instructions, key, pos);
    }

    System.out.println(pos.get(keyToEval));
  }

  void eval(Map<String, String> instructions, String key, Map<String, Pos> pos) {
    String instruction = instructions.get(key);
    if (instruction.contains("is at")) {
      String[] split = instruction.split(" ");
      String[] nums = split[3].split(",");
      int x = Integer.parseInt(nums[0]);
      int y = Integer.parseInt(nums[1]);
      pos.put(key, new Pos(x, y));
    } else if (instruction.contains("from")) {
      String[] split = instruction.split(" ");
      String[] nums = split[2].split(",");
      int x = Integer.parseInt(nums[0]);
      int y = Integer.parseInt(nums[1]);
      String fk = split[4];
      Pos fkPos = pos.get(fk);
      pos.put(key, new Pos(fkPos.x + x, fkPos.y + y));
    } else if (instruction.contains("between")) {
      String[] split = instruction.split(" ");
      String fk0 = split[3];
      Pos fkPos0 = pos.get(fk0);
      String fk1 = split[5];
      Pos fkPos1 = pos.get(fk1);
      pos.put(key, new Pos ((fkPos0.x + fkPos1.x) / 2, ((fkPos0.y + fkPos1.y) / 2)));
    }
  }

  List<String> createCallStack(Map<String, String> lazy, String key) {
    String instruction = lazy.get(key);
    List<String> ret = new ArrayList<>();
    if (instruction.contains("from")) {
      String[] split = instruction.split(" ");
      ret.add(split[4]);
    } else if (instruction.contains("between")) {
      String[] split = instruction.split(" ");
      ret.add(split[3]);
      ret.add(split[5]);
    }
    return ret;
  }
}
