import java.util.*;

public class FlashSaleInventoryManager {

    private HashMap<String, Integer> productStock;
    private HashMap<String, ArrayList<Integer>> waitingLists;
    private HashMap<String, ArrayList<String>> purchaseHistory;
    private int successCount;
    private int failCount;

    public FlashSaleInventoryManager() {
        productStock = new HashMap<>();
        waitingLists = new HashMap<>();
        purchaseHistory = new HashMap<>();
        successCount = 0;
        failCount = 0;
    }

    public void addProduct(String productId, int stock) {
        productStock.put(productId, stock);
        waitingLists.put(productId, new ArrayList<>());
        purchaseHistory.put(productId, new ArrayList<>());
        System.out.println("Added product: " + productId + " with stock: " + stock);
    }

    public int checkStock(String productId) {
        if (productStock.containsKey(productId)) {
            return productStock.get(productId);
        }
        return -1;
    }

    public String purchaseItem(String productId, int userId) {
        if (!productStock.containsKey(productId)) {
            failCount++;
            return "Product not found";
        }

        int stock = productStock.get(productId);

        if (stock > 0) {
            productStock.put(productId, stock - 1);
            purchaseHistory.get(productId).add("User " + userId + " bought 1 unit");
            successCount++;
            return "Success, " + (stock - 1) + " units remaining";
        } else {
            waitingLists.get(productId).add(userId);
            int position = waitingLists.get(productId).size();
            failCount++;
            return "Out of stock - Added to waiting list, position #" + position;
        }
    }

    public void restockProduct(String productId, int quantity) {
        if (!productStock.containsKey(productId)) {
            System.out.println("Product not found: " + productId);
            return;
        }

        int currentStock = productStock.get(productId);
        productStock.put(productId, currentStock + quantity);
        System.out.println("Restocked " + productId + ": +" + quantity + " units");

        ArrayList<Integer> waitList = waitingLists.get(productId);
        int fulfilled = 0;

        while (waitList.size() > 0 && productStock.get(productId) > 0) {
            int userId = waitList.remove(0);
            int newStock = productStock.get(productId) - 1;
            productStock.put(productId, newStock);
            purchaseHistory.get(productId).add("User " + userId + " bought 1 unit (from waitlist)");
            fulfilled++;
            System.out.println("  Fulfilled order for User " + userId);
        }

        if (fulfilled > 0) {
            System.out.println("Processed " + fulfilled + " waiting orders");
        }
    }

    public void printStatistics() {
        System.out.println();
        System.out.println("Flash Sale Statistics");
        System.out.println("Successful Purchases: " + successCount);
        System.out.println("Failed Purchases: " + failCount);
        System.out.println();
        System.out.println("Product Stock Levels:");

        for (String productId : productStock.keySet()) {
            int stock = productStock.get(productId);
            int waiting = waitingLists.get(productId).size();
            int sold = purchaseHistory.get(productId).size();

            System.out.println("  " + productId + ":");
            System.out.println("    Stock: " + stock + " units");
            System.out.println("    Sold: " + sold + " units");
            System.out.println("    Waiting: " + waiting + " customers");
        }
    }

    public static void main(String[] args) {
        FlashSaleInventoryManager manager = new FlashSaleInventoryManager();

        System.out.println("E-commerce Flash Sale Inventory Manager");
        System.out.println();

        manager.addProduct("IPHONE15_256GB", 100);
        manager.addProduct("MACBOOK_PRO", 50);
        manager.addProduct("AIRPODS_PRO", 200);
        System.out.println();

        System.out.println("Stock Check");
        System.out.println("IPHONE15_256GB stock: " + manager.checkStock("IPHONE15_256GB") + " units");
        System.out.println();

        System.out.println("Manual Purchases");
        System.out.println("User 12345: " + manager.purchaseItem("IPHONE15_256GB", 12345));
        System.out.println("User 67890: " + manager.purchaseItem("IPHONE15_256GB", 67890));
        System.out.println();

        System.out.println("Simulating 150 purchase attempts");
        for (int i = 0; i < 150; i++) {
            manager.purchaseItem("IPHONE15_256GB", 10000 + i);
        }
        System.out.println("Done.");
        System.out.println("Stock after flash sale: " + manager.checkStock("IPHONE15_256GB") + " units");
        System.out.println("Customers on waiting list: " + manager.waitingLists.get("IPHONE15_256GB").size());

        System.out.println();
        System.out.println("Restocking");
        manager.restockProduct("IPHONE15_256GB", 30);

        manager.printStatistics();

        System.out.println();
        System.out.println("Performance Test");
        long startTime = System.nanoTime();
        for (int i = 0; i < 10000; i++) {
            manager.checkStock("IPHONE15_256GB");
        }
        long endTime = System.nanoTime();
        double avgTime = (endTime - startTime) / 10000.0 / 1000.0;
        System.out.println("Average time for 10,000 stock checks: " + String.format("%.3f", avgTime) + " μs per check");
        System.out.println("Time Complexity: O(1) ✓");
    }
}