package d11;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.function.BiFunction;

public class p01 {
  interface Instruction extends BiFunction<Long, Long, Long> {}
  void main() throws IOException {
    String input = Files.readString(Path.of("input"));
    String[] lines = input.split("\n");
    long acc = 2026;
    for (String line : lines) {
      Instruction instruction;
      String[] split = line.split(" ");
      long nbr;
      if (split[2].equals("acc")) {
        nbr = Long.parseLong(split[4]);
      } else {
        nbr = Long.parseLong(split[2]);
      }

      if (split[3].equals("+")) {
        instruction = (n, a) -> n + a;
      } else {
        instruction = (n, a) -> n - a;
      }

      if (line.contains("if")) {
        String cmp = split[7];
        long cmpNbr = Long.parseLong(split[8]);
        if (cmp.equals("<")) {
          if (acc < cmpNbr) {
            acc = instruction.apply(nbr, acc);
          }
        } else {
          if (acc > cmpNbr) {
            acc = instruction.apply(nbr, acc);
          }
        }
      } else {
        acc = instruction.apply(nbr, acc);
      }
    }
    System.out.println(acc);
  }
}
