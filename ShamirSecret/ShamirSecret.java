import org.json.JSONObject;
import java.math.BigInteger;
import java.util.*;

public class ShamirSecret {

    // Function to convert number in given base to decimal (BigInteger)
    public static BigInteger convertToDecimal(String value, int base) {
        return new BigInteger(value, base);
    }

    // Lagrange interpolation at x=0
    public static BigInteger lagrangeInterpolationAtZero(List<int[]> xs, List<BigInteger> ys, int k) {
        BigInteger secret = BigInteger.ZERO;

        for (int i = 0; i < k; i++) {
            BigInteger xi = BigInteger.valueOf(xs.get(i)[0]); // x-coordinate
            BigInteger yi = ys.get(i);

            BigInteger num = BigInteger.ONE;
            BigInteger den = BigInteger.ONE;

            for (int j = 0; j < k; j++) {
                if (i == j) continue;

                BigInteger xj = BigInteger.valueOf(xs.get(j)[0]);

                num = num.multiply(xj.negate()); // (0 - xj)
                den = den.multiply(xi.subtract(xj));
            }

            BigInteger term = yi.multiply(num).divide(den);
            secret = secret.add(term);
        }

        return secret;
    }

    public static void main(String[] args) {
        // Example JSON (Test Case 1)
        String jsonStr = "{\n" +
                "    \"keys\": {\"n\": 4, \"k\": 3},\n" +
                "    \"1\": {\"base\": \"10\", \"value\": \"4\"},\n" +
                "    \"2\": {\"base\": \"2\", \"value\": \"111\"},\n" +
                "    \"3\": {\"base\": \"10\", \"value\": \"12\"},\n" +
                "    \"6\": {\"base\": \"4\", \"value\": \"213\"}\n" +
                "}";

        JSONObject obj = new JSONObject(jsonStr);
        int n = obj.getJSONObject("keys").getInt("n");
        int k = obj.getJSONObject("keys").getInt("k");

        List<int[]> xs = new ArrayList<>();
        List<BigInteger> ys = new ArrayList<>();

        for (String key : obj.keySet()) {
            if (key.equals("keys")) continue;
            int x = Integer.parseInt(key);
            JSONObject share = obj.getJSONObject(key);
            int base = Integer.parseInt(share.getString("base"));
            String value = share.getString("value");

            BigInteger y = convertToDecimal(value, base);

            xs.add(new int[]{x});
            ys.add(y);
        }

        // Use first k points
        List<int[]> xPoints = xs.subList(0, k);
        List<BigInteger> yPoints = ys.subList(0, k);

        BigInteger secret = lagrangeInterpolationAtZero(xPoints, yPoints, k);
        System.out.println("Secret (c) = " + secret);
    }
}
