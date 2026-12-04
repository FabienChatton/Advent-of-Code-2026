package d04;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.ArrayList;
import java.util.List;

public class p01 {
  void main() throws IOException {
    String input = Files.readString(Path.of("./input"));


    String[] inputs = input.split("\n");

    int res = 0;
    for (String s : inputs) {

      loop:
      for (int patternLength = 1; patternLength <= s.length(); patternLength++) {
        List<Character> patterns = new ArrayList<>();
        for (int i = 0; i < patternLength; i++) {
          patterns.add(s.charAt(i));
        }
        for (int j = 0; j < s.length(); j += patternLength) {
          for (int p = 0; p < patterns.size() && j + p < s.length(); p++) {
            Character pattern = patterns.get(p);
            char test = s.charAt(j + p);
            if (test == '?') {
              continue;
            } else if (pattern == '?') {
              patterns.set(p, test);
              continue;
            }
            if (pattern != test) {
              continue loop;
            }
          }
        }
        res += patternLength;
        break;
      }
    }
    System.out.println(res);
  }
}
