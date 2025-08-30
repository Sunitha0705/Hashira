import java.io.*;
import java.math.BigInteger;
import java.util.*;
import java.util.regex.Pattern;

public class ShamirSecretSharing {
    
    static class DataPoint {
        int x;
        BigInteger y;
        
        DataPoint(int x, BigInteger y) {
            this.x = x;
            this.y = y;
        }
    }
    
    static class TestCase {
        int n, k;
        List<DataPoint> validPoints;
        List<String> invalidPoints;
        
        TestCase(int n, int k) {
            this.n = n;
            this.k = k;
            this.validPoints = new ArrayList<>();
            this.invalidPoints = new ArrayList<>();
        }
    }
    
    public static void main(String[] args) {
        System.out.println("Shamir's Secret Sharing - Secret Recovery");
        System.out.println("==========================================");
        
        // Read test cases from JSON file
        List<TestCase> testCases = readTestCasesFromFile("testcases.json");
        
        for (int i = 0; i < testCases.size(); i++) {
            TestCase testCase = testCases.get(i);
            System.out.println("\n--- Test Case " + (i + 1) + " ---");
            
            // Process the test case
            processTestCase(testCase, i + 1);
        }
    }
    
    private static List<TestCase> readTestCasesFromFile(String filename) {
        List<TestCase> testCases = new ArrayList<>();
        
        try {
            BufferedReader reader = new BufferedReader(new FileReader(filename));
            StringBuilder content = new StringBuilder();
            String line;
            
            while ((line = reader.readLine()) != null) {
                content.append(line).append("\n");
            }
            reader.close();
            
            // Parse the JSON content
            String jsonContent = content.toString().trim();
            
            // Remove outer brackets if present
            if (jsonContent.startsWith("[") && jsonContent.endsWith("]")) {
                jsonContent = jsonContent.substring(1, jsonContent.length() - 1);
            }
            
            // Split by test cases (assuming they're separated by commas)
            String[] testCaseStrings = jsonContent.split("(?<=}),\\s*(?=\\{)");
            
            for (String testCaseStr : testCaseStrings) {
                testCaseStr = testCaseStr.trim();
                if (testCaseStr.startsWith(",")) {
                    testCaseStr = testCaseStr.substring(1);
                }
                if (testCaseStr.startsWith("{")) {
                    TestCase testCase = parseTestCase(testCaseStr);
                    if (testCase != null) {
                        testCases.add(testCase);
                    }
                }
            }
            
        } catch (IOException e) {
            System.err.println("Error reading test cases file: " + e.getMessage());
            // Create default test cases if file not found
            testCases.add(createDefaultTestCase1());
            testCases.add(createDefaultTestCase2());
        }
        
        return testCases;
    }
    
    private static TestCase parseTestCase(String jsonStr) {
        try {
            // Extract keys
            int n = 0, k = 0;
            
            // Find "n" and "k" values
            Pattern nPattern = Pattern.compile("\"n\"\\s*:\\s*(\\d+)");
            Pattern kPattern = Pattern.compile("\"k\"\\s*:\\s*(\\d+)");
            
            java.util.regex.Matcher nMatcher = nPattern.matcher(jsonStr);
            java.util.regex.Matcher kMatcher = kPattern.matcher(jsonStr);
            
            if (nMatcher.find()) {
                n = Integer.parseInt(nMatcher.group(1));
            }
            if (kMatcher.find()) {
                k = Integer.parseInt(kMatcher.group(1));
            }
            
            TestCase testCase = new TestCase(n, k);
            
            // Extract data points
            Pattern pointPattern = Pattern.compile("\"(\\d+)\"\\s*:\\s*\\{\\s*\"base\"\\s*:\\s*\"(\\d+)\"\\s*,\\s*\"value\"\\s*:\\s*\"([^\"]+)\"\\s*\\}");
            java.util.regex.Matcher pointMatcher = pointPattern.matcher(jsonStr);
            
            while (pointMatcher.find()) {
                String xStr = pointMatcher.group(1);
                String baseStr = pointMatcher.group(2);
                String valueStr = pointMatcher.group(3);
                
                try {
                    int x = Integer.parseInt(xStr);
                    int base = Integer.parseInt(baseStr);
                    BigInteger y = convertFromBase(valueStr, base);
                    
                    testCase.validPoints.add(new DataPoint(x, y));
                } catch (Exception e) {
                    testCase.invalidPoints.add(xStr);
                }
            }
            
            return testCase;
            
        } catch (Exception e) {
            System.err.println("Error parsing test case: " + e.getMessage());
            return null;
        }
    }
    
    private static TestCase createDefaultTestCase1() {
        TestCase testCase = new TestCase(4, 3);
        
        // Test Case 1 from the problem description
        testCase.validPoints.add(new DataPoint(1, BigInteger.valueOf(4)));
        testCase.validPoints.add(new DataPoint(2, BigInteger.valueOf(7)));  // binary 111
        testCase.validPoints.add(new DataPoint(3, BigInteger.valueOf(12)));
        testCase.validPoints.add(new DataPoint(6, BigInteger.valueOf(39))); // base-4 "213"
        
        return testCase;
    }
    
    private static TestCase createDefaultTestCase2() {
        TestCase testCase = new TestCase(10, 7);
        
        // Test Case 2 from the problem description
        testCase.validPoints.add(new DataPoint(1, new BigInteger("13444211440455345511", 6)));
        testCase.validPoints.add(new DataPoint(2, new BigInteger("aed7015a346d635", 15)));
        testCase.validPoints.add(new DataPoint(3, new BigInteger("6aeeb69631c227c", 15)));
        testCase.validPoints.add(new DataPoint(4, new BigInteger("e1b5e05623d881f", 16)));
        testCase.validPoints.add(new DataPoint(5, new BigInteger("316034514573652620673", 8)));
        testCase.validPoints.add(new DataPoint(6, new BigInteger("2122212201122002221120200210011020220200", 3)));
        testCase.validPoints.add(new DataPoint(7, new BigInteger("20120221122211000100210021102001201112121", 3)));
        testCase.validPoints.add(new DataPoint(8, new BigInteger("20220554335330240002224253", 6)));
        testCase.validPoints.add(new DataPoint(9, new BigInteger("45153788322a1255483", 12)));
        testCase.validPoints.add(new DataPoint(10, new BigInteger("1101613130313526312514143", 7)));
        
        return testCase;
    }
    
    private static BigInteger convertFromBase(String value, int base) {
        try {
            return new BigInteger(value, base);
        } catch (NumberFormatException e) {
            throw new IllegalArgumentException("Invalid number format for base " + base + ": " + value);
        }
    }
    
    private static void processTestCase(TestCase testCase, int testCaseNumber) {
        System.out.println("Input:");
        System.out.println("n = " + testCase.n + ", k = " + testCase.k);
        System.out.println("Valid points: " + testCase.validPoints.size());
        for (DataPoint point : testCase.validPoints) {
            System.out.println("(" + point.x + ", " + point.y + ")");
        }
        
        if (!testCase.invalidPoints.isEmpty()) {
            System.out.println("Invalid points: " + testCase.invalidPoints);
        }
        
        // Recover the secret
        BigInteger secret = recoverSecret(testCase.validPoints, testCase.k);
        
        // Output results
        System.out.println("\n7. Output for TestCase - " + testCaseNumber);
        System.out.println("Enter your answer");
        System.out.println(secret);
        
        System.out.println("\n8. Wrong Data Set Points for TestCase - " + testCaseNumber + " :");
        System.out.println("Enter your answer");
        if (testCase.invalidPoints.isEmpty()) {
            System.out.println("[]");
        } else {
            System.out.println(testCase.invalidPoints);
        }
    }
    
    private static BigInteger recoverSecret(List<DataPoint> points, int k) {
        if (points.size() < k) {
            throw new IllegalArgumentException("Not enough points to recover secret. Need " + k + ", have " + points.size());
        }
        
        // Select first k points
        List<DataPoint> selectedPoints = points.subList(0, k);
        
        // Perform Lagrange interpolation at x = 0
        BigInteger secret = BigInteger.ZERO;
        
        for (int i = 0; i < selectedPoints.size(); i++) {
            DataPoint point = selectedPoints.get(i);
            
            // Calculate Lagrange basis polynomial value at x = 0
            BigInteger numerator = BigInteger.ONE;
            BigInteger denominator = BigInteger.ONE;
            
            for (int j = 0; j < selectedPoints.size(); j++) {
                if (i != j) {
                    DataPoint otherPoint = selectedPoints.get(j);
                    // numerator *= (0 - x_j)
                    numerator = numerator.multiply(BigInteger.valueOf(-otherPoint.x));
                    // denominator *= (x_i - x_j)
                    denominator = denominator.multiply(BigInteger.valueOf(point.x - otherPoint.x));
                }
            }
            
            // Calculate the term: y_i * (numerator / denominator)
            BigInteger term = point.y.multiply(numerator).divide(denominator);
            secret = secret.add(term);
        }
        
        return secret;
    }
}
