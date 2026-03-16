import java.util.*;

public class DistributedRateLimiter {

    private HashMap<String, Integer> requestCounts;
    private HashMap<String, Long> windowStartTimes;
    private int maxRequests;
    private long windowMs;
    private int totalRequests;
    private int allowedRequests;
    private int deniedRequests;

    public DistributedRateLimiter(int maxRequestsPerHour) {
        requestCounts = new HashMap<>();
        windowStartTimes = new HashMap<>();
        this.maxRequests = maxRequestsPerHour;
        this.windowMs = 60 * 60 * 1000;
        totalRequests = 0;
        allowedRequests = 0;
        deniedRequests = 0;
    }

    public String checkRateLimit(String clientId) {
        totalRequests++;
        long now = System.currentTimeMillis();

        if (!requestCounts.containsKey(clientId)) {
            requestCounts.put(clientId, 0);
            windowStartTimes.put(clientId, now);
        }

        long windowStart = windowStartTimes.get(clientId);
        if (now - windowStart >= windowMs) {
            requestCounts.put(clientId, 0);
            windowStartTimes.put(clientId, now);
        }

        int currentCount = requestCounts.get(clientId);

        if (currentCount < maxRequests) {
            requestCounts.put(clientId, currentCount + 1);
            allowedRequests++;
            int remaining = maxRequests - currentCount - 1;
            return "ALLOWED - used: " + (currentCount + 1) + ", remaining: " + remaining;
        } else {
            deniedRequests++;
            long resetIn = (windowMs - (now - windowStartTimes.get(clientId))) / 1000;
            return "DENIED - Rate limit exceeded, retry after " + resetIn + "s";
        }
    }

    public void resetRateLimit(String clientId) {
        requestCounts.remove(clientId);
        windowStartTimes.remove(clientId);
        System.out.println("Reset rate limit for: " + clientId);
    }

    public void printStatistics() {
        System.out.println();
        System.out.println("Rate Limiter Stats");
        System.out.println("Total Requests: " + totalRequests);
        System.out.println("Allowed: " + allowedRequests);
        System.out.println("Denied: " + deniedRequests);

        if (totalRequests > 0) {
            double allowRate = (allowedRequests * 100.0) / totalRequests;
            System.out.println("Allow Rate: " + String.format("%.2f", allowRate) + "%");
        }

        System.out.println("Active Clients: " + requestCounts.size());
        System.out.println("Limit: " + maxRequests + " requests/hour");
    }

    public void printTopClients(int n) {
        System.out.println();
        System.out.println("Top " + n + " Clients by Usage");

        ArrayList<String> clients = new ArrayList<>(requestCounts.keySet());

        for (int i = 0; i < clients.size(); i++) {
            for (int j = i + 1; j < clients.size(); j++) {
                if (requestCounts.get(clients.get(j)) > requestCounts.get(clients.get(i))) {
                    String temp = clients.get(i);
                    clients.set(i, clients.get(j));
                    clients.set(j, temp);
                }
            }
        }

        for (int i = 0; i < Math.min(n, clients.size()); i++) {
            String client = clients.get(i);
            System.out.println("  " + (i + 1) + ". " + client + ": " + requestCounts.get(client) + " requests");
        }
    }

    public static void main(String[] args) {
        DistributedRateLimiter rateLimiter = new DistributedRateLimiter(1000);

        System.out.println("Distributed Rate Limiter for API Gateway");
        System.out.println("Configuration: 1000 requests per hour per client");
        System.out.println();

        System.out.println("Test 1: Normal Usage");
        System.out.println("Request 1: " + rateLimiter.checkRateLimit("client_abc123"));
        System.out.println("Request 2: " + rateLimiter.checkRateLimit("client_abc123"));

        System.out.println();
        System.out.println("Test 2: Exhausting Rate Limit");
        String testClient = "client_test001";
        for (int i = 0; i < 1002; i++) {
            String result = rateLimiter.checkRateLimit(testClient);
            if (i < 5 || i >= 998) {
                System.out.println("Request " + (i + 1) + ": " + result);
            } else if (i == 5) {
                System.out.println("... (requests 6-998)");
            }
        }

        System.out.println();
        System.out.println("Test 3: Multiple Clients");
        String[] clients = {"client_A", "client_B", "client_C"};
        for (int c = 0; c < clients.length; c++) {
            for (int i = 0; i < 50; i++) {
                rateLimiter.checkRateLimit(clients[c]);
            }
            System.out.println(clients[c] + " - Used: " + rateLimiter.requestCounts.get(clients[c]) + " requests");
        }

        System.out.println();
        System.out.println("Performance Benchmark");
        long startTime = System.nanoTime();
        for (int i = 0; i < 10000; i++) {
            rateLimiter.checkRateLimit("benchmark_client");
        }
        long endTime = System.nanoTime();
        double avgTime = (endTime - startTime) / 10000.0 / 1000.0;
        System.out.println("Average rate limit check time: " + String.format("%.3f", avgTime) + " μs");
        System.out.println("Response time: " + (avgTime < 1000 ? "< 1ms ✓" : "> 1ms"));

        rateLimiter.printStatistics();
        rateLimiter.printTopClients(5);
    }
}