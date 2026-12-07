package d07;

import java.io.IOException;
import java.nio.file.Files;
import java.nio.file.Path;
import java.util.HashMap;
import java.util.Map;

public class p022 {
    Map<String, Integer> keyIndex = new HashMap<>();
    private int numsEquations;
    private int numsVar;

    void main() throws IOException {
        String input = "A is at 10606,13707\n" +
                "B is +17,-161 from A\n" +
                "C is -91,+60 from D\n" +
                "E is at 10379,13888\n" +
                "G is +0,-0 from H\n" +
                "SHOVEL is between F and C\n" +
                "F is at 9960,13817\n" +
                "D is between E and B"; Files.readString(Path.of("./input"));

        String[] lines = input.split("\n");

        for (String line : lines) {
            String[] split = line.split(" ");
            keyIndex.putIfAbsent(split[0], keyIndex.size());
            if (line.contains("from")) {
                keyIndex.putIfAbsent(split[4], keyIndex.size());
            } else if (line.contains("between")) {
                keyIndex.putIfAbsent(split[3], keyIndex.size());
                keyIndex.putIfAbsent(split[5], keyIndex.size());
            }
        }

        numsEquations = lines.length;
        numsVar = keyIndex.size();

//        M is at (10, 6)
//        A is (4, -2) from B
//        M is between A and B

//        M = (10, 6)
//        A - B = (4, -2)
//        2M - A - B = (0, 0)

//       [coef ...(numsVar) | x | y]
//        matrix super augmenté (merci Janka)
//         M  A  B     X     Y
//        [1  0  0  |  10 |  6]
//        [0  1 -1  |  4  | -2]
//        [2 -1 -1  |  0  |  0]
        double[][] matrix = new double[numsEquations][numsVar + 2];

        for (int row = 0; row < numsEquations; row++) {
            String line = lines[row];
            String[] split = line.split(" ");
            if (line.contains("is at")) {
                String key = split[0];
                String[] nums = split[3].split(",");
                Integer keyColumn = keyIndex.get(key);
                matrix[row][keyColumn] = 1;
                matrix[row][numsVar] = Double.parseDouble(nums[0]); // x
                matrix[row][numsVar + 1] = Double.parseDouble(nums[1]); // y
            } else if (line.contains("from")) {
                String key1 = split[0];
                String key2 = split[4];
                String[] nums = split[2].split(",");
                Integer keyColumn1 = keyIndex.get(key1);
                Integer keyColumn2 = keyIndex.get(key2);
                matrix[row][keyColumn1] = 1;
                matrix[row][keyColumn2] = -1;
                matrix[row][numsVar] = Double.parseDouble(nums[0]); // x
                matrix[row][numsVar + 1] = Double.parseDouble(nums[1]); // y
            } else if (line.contains("between")) {
                String key1 = split[0];
                String key2 = split[3];
                String key3 = split[5];
                Integer keyColumn1 = keyIndex.get(key1);
                Integer keyColumn2 = keyIndex.get(key2);
                Integer keyColumn3 = keyIndex.get(key3);
                matrix[row][keyColumn1] = 2;
                matrix[row][keyColumn2] = -1;
                matrix[row][keyColumn3] = -1;
                matrix[row][numsVar] = 0; // x
                matrix[row][numsVar + 1] = 0; // y
            }
        }

        gaussJordan(matrix, numsEquations, numsVar);
        printVar(matrix, "X");
    }

    void printVar(double[][] mat, String var) {
        int varIndex = keyIndex.get(var);
        for (int row = 0; row < mat.length; row++) {
            if (Math.abs(mat[row][varIndex] - 1) < 0.01) {
                System.out.println((int) mat[row][numsVar] + "," + (int) mat[row][numsVar + 1]);
            }
        }
    }

    void gaussJordan(double[][] mat, int rows, int vars) {
        int totalCols = vars + 2;
        int pivotRow = 0;


        for (int col = 0; col < vars && pivotRow < rows; col++) {
            // get best pivot
            int maxRow = pivotRow;
            for (int r = pivotRow + 1; r < rows; r++) {
                if (Math.abs(mat[r][col]) > Math.abs(mat[maxRow][col])) {
                    maxRow = r;
                }
            }

            // if row == 0, skip
            if (Math.abs(mat[maxRow][col]) < 1e-9) {
                continue;
            }

            // swap pivot with best row
            double[] temp = mat[pivotRow];
            mat[pivotRow] = mat[maxRow];
            mat[maxRow] = temp;


            // normalise row with pivot (divide row by pivot)
            double pivotVal = mat[pivotRow][col];
            for (int c = col; c < totalCols; c++) {
                mat[pivotRow][c] /= pivotVal;
            }

            // apply on this row
            for (int r = 0; r < rows; r++) {
                if (r != pivotRow) {
                    double factor = mat[r][col];
                    for (int c = col; c < totalCols; c++) {
                        mat[r][c] -= factor * mat[pivotRow][c];
                    }
                }
            }
            pivotRow++;
        }
    }
}