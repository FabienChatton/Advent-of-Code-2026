package d08;

public class p01 {
    String seed;
    int start;
    int length;
    void main() {
        String input =
                "Seed: hgvrmpqj\n" +
                "Password start: 1557\n" +
                "Password length: 16\n";

        String[] split = input.split("\n");
        seed = split[0].substring(6);
        start = Integer.parseInt(split[1].substring(16));
        length = Integer.parseInt(split[2].substring(17));

        System.out.println(generatePassword(seed, start, length));
    }

    String generatePassword(String seed, int start, int length) {
        StringBuilder full = new StringBuilder(seed);
        int n = 1;
        while (full.length() < start + length) {
            StringBuilder sub = new StringBuilder(full.subSequence(n - 1, 2 * n - 1));
            full.append(sub.reverse());
            n++;
        }

        return full.substring(start - 1, start + length - 1);
    }
}
