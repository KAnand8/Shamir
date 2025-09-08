import org.json.JSONObject;
import java.math.BigInteger;
import java.util.*;

public class ShamirSecret2 {

    // Convert number in given base to decimal (BigInteger)
    public static BigInteger convertToDecimal(String value, int base) {
        return new BigInteger(value, base);
    }

    // Lagrange interpolation at x=0 using modular arithmetic
    public static BigInteger lagrangeInterpolationMod(List<Integer> xs, List<BigInteger> ys, int k, BigInteger p) {
        BigInteger secret = BigInteger.ZERO;

        for (int i = 0; i < k; i++) {
            BigInteger xi = BigInteger.valueOf(xs.get(i));
            BigInteger yi = ys.get(i);

            BigInteger num = BigInteger.ONE;
            BigInteger den = BigInteger.ONE;

            for (int j = 0; j < k; j++) {
                if (i == j) continue;
                BigInteger xj = BigInteger.valueOf(xs.get(j));

                num = num.multiply(xj.negate()).mod(p);             // (0 - xj) mod p
                den = den.multiply(xi.subtract(xj)).mod(p);         // (xi - xj) mod p
            }

            BigInteger term = yi.multiply(num).multiply(den.modInverse(p)).mod(p);
            secret = secret.add(term).mod(p);
        }

        return secret;
    }

    public static void main(String[] args) {
        // Full JSON data
        String jsonStr = "{\n" +
                "  \"keys\": {\"n\": 10, \"k\": 7},\n" +
                "  \"1\": {\"base\": \"6\", \"value\": \"13444211440455345511\"},\n" +
                "  \"2\": {\"base\": \"15\", \"value\": \"aed7015a346d635\"},\n" +
                "  \"3\": {\"base\": \"15\", \"value\": \"6aeeb69631c227c\"},\n" +
                "  \"4\": {\"base\": \"16\", \"value\": \"e1b5e05623d881f\"},\n" +
                "  \"5\": {\"base\": \"8\", \"value\": \"316034514573652620673\"},\n" +
                "  \"6\": {\"base\": \"3\", \"value\": \"2122212201122002221120200210011020220200\"},\n" +
                "  \"7\": {\"base\": \"3\", \"value\": \"20120221122211000100210021102001201112121\"},\n" +
                "  \"8\": {\"base\": \"6\", \"value\": \"20220554335330240002224253\"},\n" +
                "  \"9\": {\"base\": \"12\", \"value\": \"45153788322a1255483\"},\n" +
                "  \"10\": {\"base\": \"7\", \"value\": \"1101613130313526312514143\"}\n" +
                "}";

        JSONObject obj = new JSONObject(jsonStr);
        int n = obj.getJSONObject("keys").getInt("n");
        int k = obj.getJSONObject("keys").getInt("k");

        List<Integer> xs = new ArrayList<>();
        List<BigInteger> ys = new ArrayList<>();

        // Collect and sort keys numerically
        List<String> keys = new ArrayList<>();
        for (String key : obj.keySet()) {
            if (!key.equals("keys")) keys.add(key);
        }
        Collections.sort(keys, Comparator.comparingInt(Integer::parseInt));

        // Convert shares to decimal
        for (String key : keys) {
            int x = Integer.parseInt(key);
            JSONObject share = obj.getJSONObject(key);
            int base = Integer.parseInt(share.getString("base"));
            String value = share.getString("value");

            BigInteger y = convertToDecimal(value, base);
            xs.add(x);
            ys.add(y);
        }

        // Use first k shares to reconstruct secret
        List<Integer> xPoints = xs.subList(0, k);
        List<BigInteger> yPoints = ys.subList(0, k);

        // Choose a prime larger than all shares
        BigInteger maxY = Collections.max(yPoints);
        BigInteger p = maxY.nextProbablePrime();

        BigInteger secret = lagrangeInterpolationMod(xPoints, yPoints, k, p);
        System.out.println("Secret (C) = " + secret);
    }
}
