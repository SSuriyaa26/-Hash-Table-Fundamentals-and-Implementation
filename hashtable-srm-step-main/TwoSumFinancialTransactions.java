import java.util.*;

public class TwoSumFinancialTransactions {

    private ArrayList<int[]> transactions;
    private ArrayList<String> merchants;
    private ArrayList<String> accounts;
    private ArrayList<Long> timestamps;
    private HashMap<Integer, ArrayList<Integer>> amountIndex;

    public TwoSumFinancialTransactions() {
        transactions = new ArrayList<>();
        merchants = new ArrayList<>();
        accounts = new ArrayList<>();
        timestamps = new ArrayList<>();
        amountIndex = new HashMap<>();
    }

    public void addTransaction(int id, int amount, String merchant, String account, long timestamp) {
        transactions.add(new int[]{id, amount});
        merchants.add(merchant);
        accounts.add(account);
        timestamps.add(timestamp);

        if (!amountIndex.containsKey(amount)) {
            amountIndex.put(amount, new ArrayList<>());
        }
        amountIndex.get(amount).add(transactions.size() - 1);
    }

    public void findTwoSum(int target) {
        System.out.println("Finding pairs that sum to " + target + ":");
        HashMap<Integer, Integer> seen = new HashMap<>();
        int found = 0;

        for (int i = 0; i < transactions.size(); i++) {
            int amount = transactions.get(i)[1];
            int complement = target - amount;

            if (seen.containsKey(complement)) {
                int j = seen.get(complement);
                int id1 = transactions.get(j)[0];
                int id2 = transactions.get(i)[0];
                int amt1 = transactions.get(j)[1];
                int amt2 = transactions.get(i)[1];
                found++;
                System.out.println("  " + found + ". id:" + id1 + " $" + amt1 + " + id:" + id2 + " $" + amt2 + " = $" + target);
                if (found >= 5) break;
            }

            seen.put(amount, i);
        }

        if (found == 0) {
            System.out.println("  No pairs found.");
        }
    }

    public void findTwoSumWithWindow(int target, int windowHours) {
        System.out.println("Finding pairs that sum to " + target + " within " + windowHours + " hour window:");
        long windowMs = windowHours * 60 * 60 * 1000L;
        int found = 0;

        for (int i = 0; i < transactions.size(); i++) {
            for (int j = i + 1; j < transactions.size(); j++) {
                int sum = transactions.get(i)[1] + transactions.get(j)[1];
                long timeDiff = Math.abs(timestamps.get(i) - timestamps.get(j));

                if (sum == target && timeDiff <= windowMs) {
                    found++;
                    int id1 = transactions.get(i)[0];
                    int id2 = transactions.get(j)[0];
                    System.out.println("  " + found + ". id:" + id1 + " $" + transactions.get(i)[1] + " + id:" + id2 + " $" + transactions.get(j)[1]);
                    if (found >= 5) break;
                }
            }
            if (found >= 5) break;
        }

        if (found == 0) {
            System.out.println("  No pairs found within time window.");
        }
    }

    public void detectDuplicates() {
        System.out.println("Detecting duplicate transactions:");
        HashMap<String, ArrayList<Integer>> groups = new HashMap<>();

        for (int i = 0; i < transactions.size(); i++) {
            String key = merchants.get(i) + ":" + transactions.get(i)[1];
            if (!groups.containsKey(key)) {
                groups.put(key, new ArrayList<>());
            }
            groups.get(key).add(i);
        }

        int found = 0;
        for (String key : groups.keySet()) {
            ArrayList<Integer> indices = groups.get(key);
            if (indices.size() > 1) {
                HashSet<String> uniqueAccounts = new HashSet<>();
                for (int idx : indices) {
                    uniqueAccounts.add(accounts.get(idx));
                }
                if (uniqueAccounts.size() > 1) {
                    found++;
                    String[] parts = key.split(":");
                    System.out.println("  " + parts[0] + ", amount: $" + parts[1] + ", from accounts: " + uniqueAccounts);
                }
            }
        }

        if (found == 0) {
            System.out.println("  No duplicates found.");
        }
    }

    public void findSuspicious(int threshold, int minCount) {
        System.out.println("Finding suspicious patterns (threshold: $" + threshold + ", min txns: " + minCount + "):");
        HashMap<String, ArrayList<Integer>> accountMerchant = new HashMap<>();

        for (int i = 0; i < transactions.size(); i++) {
            String key = accounts.get(i) + ":" + merchants.get(i);
            if (!accountMerchant.containsKey(key)) {
                accountMerchant.put(key, new ArrayList<>());
            }
            accountMerchant.get(key).add(i);
        }

        int found = 0;
        for (String key : accountMerchant.keySet()) {
            ArrayList<Integer> indices = accountMerchant.get(key);
            if (indices.size() >= minCount) {
                int total = 0;
                for (int idx : indices) {
                    total = total + transactions.get(idx)[1];
                }
                if (total >= threshold) {
                    found++;
                    System.out.println("  " + key + ": " + indices.size() + " transactions, total: $" + total);
                }
            }
        }

        if (found == 0) {
            System.out.println("  No suspicious patterns found.");
        }
    }

    public void generateSampleData() {
        String[] merchantList = {"Store A", "Store B", "Store C", "Bank Transfer", "Online Shop"};
        String[] accountList = {"acc001", "acc002", "acc003", "acc004", "acc005"};
        Random random = new Random();
        long baseTime = System.currentTimeMillis();

        for (int i = 1; i <= 50; i++) {
            int amount = random.nextInt(1000);
            String merchant = merchantList[random.nextInt(merchantList.length)];
            String account = accountList[random.nextInt(accountList.length)];
            addTransaction(i, amount, merchant, account, baseTime + (i * 60000));
        }

        addTransaction(51, 500, "Store A", "acc001", baseTime);
        addTransaction(52, 300, "Store B", "acc002", baseTime + 1000);
        addTransaction(53, 200, "Store C", "acc003", baseTime + 2000);
        addTransaction(54, 500, "Store A", "acc002", baseTime + 3000);
        addTransaction(55, 500, "Store A", "acc003", baseTime + 4000);
    }

    public static void main(String[] args) {
        TwoSumFinancialTransactions system = new TwoSumFinancialTransactions();

        System.out.println("Two-Sum Financial Transaction Analysis");
        System.out.println();

        System.out.println("Generating sample transactions...");
        system.generateSampleData();
        System.out.println("Generated " + system.transactions.size() + " transactions.");
        System.out.println();

        System.out.println("Test 1: Classic Two-Sum (target = 500)");
        system.findTwoSum(500);

        System.out.println();
        System.out.println("Test 2: Two-Sum with Time Window (target = 500, window = 1 hour)");
        system.findTwoSumWithWindow(500, 1);

        System.out.println();
        System.out.println("Test 3: Duplicate Detection");
        system.detectDuplicates();

        System.out.println();
        System.out.println("Test 4: Suspicious Patterns");
        system.findSuspicious(1000, 3);

        System.out.println();
        System.out.println("Statistics");
        System.out.println("Transactions: " + system.transactions.size());
        System.out.println("Amount Index Entries: " + system.amountIndex.size());

        System.out.println();
        System.out.println("Performance Benchmark");
        long startTime = System.nanoTime();
        for (int i = 0; i < 1000; i++) {
            system.findTwoSum(500);
        }
        long endTime = System.nanoTime();
        double avgTime = (endTime - startTime) / 1000.0 / 1000000.0;
        System.out.println("Average Two-Sum time (1000 iterations): " + String.format("%.3f", avgTime) + " ms");
        System.out.println("Time Complexity: O(n) ✓");
    }
}