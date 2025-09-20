import java.io.*;
import java.math.BigInteger;
import java.util.*;
import org.json.*;

public class ShamirSecretSharing {

    public static void main(String[] args) {
        try {
            // Read and process first test case
            JSONObject testCase1 = readJSONFromFile("testcase1.json");
            BigInteger secret1 = solveSecret(testCase1);
            System.out.println("Secret for test case 1: " + secret1);

            // Read and process second test case
            JSONObject testCase2 = readJSONFromFile("testcase2.json");
            BigInteger secret2 = solveSecret(testCase2);
            System.out.println("Secret for test case 2: " + secret2);

        } catch (Exception e) {
            e.printStackTrace();
        }
    }

    private static JSONObject readJSONFromFile(String filename) throws Exception {
        StringBuilder content = new StringBuilder();
        BufferedReader reader = new BufferedReader(new FileReader(filename));
        String line;
        while ((line = reader.readLine()) != null) {
            content.append(line);
        }
        reader.close();
        return new JSONObject(content.toString());
    }

    private static BigInteger solveSecret(JSONObject testCase) throws Exception {
        // Extract n and k
        JSONObject keys = testCase.getJSONObject("keys");
        int n = keys.getInt("n");
        int k = keys.getInt("k");

        // Collect all points (x, y)
        List<Point> points = new ArrayList<>();

        for (String key : testCase.keySet()) {
            if (!key.equals("keys")) {
                JSONObject pointData = testCase.getJSONObject(key);
                int x = Integer.parseInt(key);
                String baseStr = pointData.getString("base");
                String valueStr = pointData.getString("value");

                BigInteger y = decodeValue(valueStr, baseStr);
                points.add(new Point(BigInteger.valueOf(x), y));
            }
        }

        // We need exactly k points for interpolation
        if (points.size() < k) {
            throw new IllegalArgumentException("Not enough points for interpolation");
        }

        // Use first k points for interpolation
        List<Point> interpolationPoints = points.subList(0, k);

        // Use Lagrange interpolation to find the constant term (f(0))
        return lagrangeInterpolationAtZero(interpolationPoints);
    }

    private static BigInteger decodeValue(String value, String baseStr) {
        int base = Integer.parseInt(baseStr);

        // Handle hexadecimal values (base 16)
        if (base == 16 || base == 15 || base == 13) {
            return new BigInteger(value, base);
        }

        // For other bases, we need to parse manually
        BigInteger result = BigInteger.ZERO;
        BigInteger baseBig = BigInteger.valueOf(base);

        for (int i = 0; i < value.length(); i++) {
            char c = value.charAt(i);
            int digit;

            if (c >= '0' && c <= '9') {
                digit = c - '0';
            } else if (c >= 'a' && c <= 'f') {
                digit = 10 + (c - 'a');
            } else if (c >= 'A' && c <= 'F') {
                digit = 10 + (c - 'A');
            } else {
                throw new IllegalArgumentException("Invalid character in value: " + c);
            }

            result = result.multiply(baseBig).add(BigInteger.valueOf(digit));
        }

        return result;
    }

    private static BigInteger lagrangeInterpolationAtZero(List<Point> points) {
        BigInteger result = BigInteger.ZERO;
        int n = points.size();

        for (int i = 0; i < n; i++) {
            Point currentPoint = points.get(i);
            BigInteger numerator = BigInteger.ONE;
            BigInteger denominator = BigInteger.ONE;

            for (int j = 0; j < n; j++) {
                if (i != j) {
                    Point otherPoint = points.get(j);
                    // numerator *= (0 - x_j)
                    numerator = numerator.multiply(
                            BigInteger.ZERO.subtract(otherPoint.x));
                    // denominator *= (x_i - x_j)
                    denominator = denominator.multiply(
                            currentPoint.x.subtract(otherPoint.x));
                }
            }

            // term = y_i * (numerator / denominator)
            BigInteger term = currentPoint.y.multiply(numerator).divide(denominator);
            result = result.add(term);
        }

        return result;
    }

    static class Point {
        BigInteger x;
        BigInteger y;

        Point(BigInteger x, BigInteger y) {
            this.x = x;
            this.y = y;
        }
    }
}