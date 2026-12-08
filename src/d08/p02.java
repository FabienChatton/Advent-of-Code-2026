package d08;

public class p02 {

    void main() {
        String input = "Seed: hgvrmpqj\n" +
                "Password start: 1557\n" +
                "Password length: 16\n";
        String[] split = input.split("\n");
        String seed = split[0].substring(6);
        long start = Long.parseLong(split[1].substring(16)) + 100000000000000L;
        int length = Integer.parseInt(split[2].substring(17));

        String password = generatePassword(seed, start, length);
        System.out.println(password);
    }

    String generatePassword(String seed, long start, int length) {
        StringBuilder stringBuilder = new StringBuilder();
        int sl = seed.length();
        for (int i = 0; i < length; i++) {
            long inSeed = findInSeed(start + i - 1, sl);
            stringBuilder.append(seed.charAt((int) inSeed));
        }

        return stringBuilder.toString();
    }

    long previous(long n, int sl) {
        long extIndex = n - sl;
        double delta = 1 + 8 * (extIndex);
        long step = (long) Math.floor((-1 + Math.sqrt(delta)) / 2);
        long length = step * (step + 1) / 2;
        long fromEnd = length - extIndex;
        return 2L * step + fromEnd;
    }

    long findInSeed(long n, int sl) {
        long ret = n;
        while (ret >= sl) {
            ret = previous(ret, sl);
        }
        return ret;
    }
}
