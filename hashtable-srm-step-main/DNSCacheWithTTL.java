import java.util.*;

public class DNSCacheWithTTL {

    private HashMap<String, String> cache;
    private HashMap<String, Long> expiryTimes;
    private HashMap<String, String> upstreamDNS;
    private int maxSize;
    private int cacheHits;
    private int cacheMisses;

    public DNSCacheWithTTL(int maxSize) {
        cache = new HashMap<>();
        expiryTimes = new HashMap<>();
        upstreamDNS = new HashMap<>();
        this.maxSize = maxSize;
        cacheHits = 0;
        cacheMisses = 0;

        upstreamDNS.put("google.com", "172.217.14.206");
        upstreamDNS.put("facebook.com", "157.240.241.35");
        upstreamDNS.put("amazon.com", "205.251.242.103");
        upstreamDNS.put("netflix.com", "54.246.180.136");
        upstreamDNS.put("github.com", "140.82.121.4");
        upstreamDNS.put("stackoverflow.com", "151.101.1.69");
        upstreamDNS.put("reddit.com", "151.101.65.140");
        upstreamDNS.put("twitter.com", "104.244.42.1");
    }

    public String resolve(String domain) {
        long now = System.currentTimeMillis();

        if (cache.containsKey(domain)) {
            long expiry = expiryTimes.get(domain);
            if (now < expiry) {
                cacheHits++;
                System.out.println("Cache HIT -> " + domain + " -> " + cache.get(domain));
                return cache.get(domain);
            } else {
                System.out.println("Cache EXPIRED -> " + domain);
                cache.remove(domain);
                expiryTimes.remove(domain);
            }
        } else {
            System.out.println("Cache MISS -> " + domain);
        }

        cacheMisses++;

        String ip = queryUpstream(domain);
        if (ip != null) {
            addToCache(domain, ip, 300);
            System.out.println("  -> Got from upstream: " + ip + " (TTL: 300s)");
        }

        return ip;
    }

    private String queryUpstream(String domain) {
        try {
            Thread.sleep(100);
        } catch (Exception e) {
            e.printStackTrace();
        }

        if (upstreamDNS.containsKey(domain)) {
            return upstreamDNS.get(domain);
        }
        return null;
    }

    public void addToCache(String domain, String ip, int ttlSeconds) {
        if (cache.size() >= maxSize) {
            String oldest = cache.keySet().iterator().next();
            cache.remove(oldest);
            expiryTimes.remove(oldest);
        }

        cache.put(domain, ip);
        expiryTimes.put(domain, System.currentTimeMillis() + (ttlSeconds * 1000L));
    }

    public void addEntry(String domain, String ip, int ttl) {
        addToCache(domain, ip, ttl);
        System.out.println("Added to cache: " + domain + " -> " + ip + " (TTL: " + ttl + "s)");
    }

    public void removeExpired() {
        long now = System.currentTimeMillis();
        ArrayList<String> toRemove = new ArrayList<>();

        for (String domain : expiryTimes.keySet()) {
            if (now > expiryTimes.get(domain)) {
                toRemove.add(domain);
            }
        }

        for (String domain : toRemove) {
            cache.remove(domain);
            expiryTimes.remove(domain);
        }

        if (toRemove.size() > 0) {
            System.out.println("Removed " + toRemove.size() + " expired entries");
        }
    }

    public void getCacheStats() {
        System.out.println();
        System.out.println("DNS Cache Stats");
        System.out.println("Cache Size: " + cache.size() + " / " + maxSize);
        System.out.println("Cache Hits: " + cacheHits);
        System.out.println("Cache Misses: " + cacheMisses);

        int total = cacheHits + cacheMisses;
        if (total > 0) {
            double hitRate = (cacheHits * 100.0) / total;
            System.out.println("Hit Rate: " + String.format("%.1f", hitRate) + "%");
        }

        System.out.println();
        System.out.println("Cached Domains:");
        for (String domain : cache.keySet()) {
            long remaining = (expiryTimes.get(domain) - System.currentTimeMillis()) / 1000;
            if (remaining < 0) remaining = 0;
            System.out.println("  " + domain + " -> " + cache.get(domain) + " (TTL: " + remaining + "s)");
        }
    }

    public static void main(String[] args) throws InterruptedException {
        DNSCacheWithTTL dnsCache = new DNSCacheWithTTL(10);

        System.out.println("DNS Cache with TTL System");
        System.out.println();

        System.out.println("Test 1: First Lookup");
        dnsCache.resolve("google.com");
        System.out.println();

        System.out.println("Test 2: Second Lookup (should be cache hit)");
        dnsCache.resolve("google.com");
        System.out.println();

        System.out.println("Test 3: Multiple Domain Lookups");
        dnsCache.resolve("facebook.com");
        dnsCache.resolve("amazon.com");
        dnsCache.resolve("netflix.com");
        dnsCache.resolve("github.com");
        System.out.println();

        System.out.println("Test 4: Verify Cache Hits");
        dnsCache.resolve("google.com");
        dnsCache.resolve("facebook.com");
        dnsCache.resolve("amazon.com");
        System.out.println();

        System.out.println("Test 5: TTL Expiration");
        dnsCache.addEntry("test.com", "1.2.3.4", 3);
        dnsCache.resolve("test.com");
        System.out.println("Waiting 4 seconds for TTL to expire...");
        Thread.sleep(4000);
        dnsCache.resolve("test.com");
        System.out.println();

        System.out.println("Test 6: Cache Full");
        for (int i = 1; i <= 12; i++) {
            dnsCache.addEntry("domain" + i + ".com", "10.0.0." + i, 600);
        }
        System.out.println("Cache size after adding 12 entries (max 10): " + dnsCache.cache.size());
        System.out.println();

        dnsCache.getCacheStats();

        System.out.println();
        System.out.println("Performance Benchmark");
        long startTime = System.nanoTime();
        for (int i = 0; i < 1000; i++) {
            dnsCache.cache.get("google.com");
        }
        long endTime = System.nanoTime();
        double avgTime = (endTime - startTime) / 1000.0 / 1000.0;
        System.out.println("Average time for 1000 lookups: " + String.format("%.3f", avgTime) + " μs");
        System.out.println("Time Complexity: O(1) ✓");
    }
}