import java.util.*;

public class MultiLevelCacheSystem {

    private HashMap<String, String[]> l1Cache;
    private HashMap<String, String> l2Cache;
    private HashMap<String, String[]> database;
    private HashMap<String, Integer> accessCounts;
    private int l1Max;
    private int l2Max;
    private int l1Hits;
    private int l2Hits;
    private int l3Hits;
    private int totalRequests;

    public MultiLevelCacheSystem() {
        l1Cache = new HashMap<>();
        l2Cache = new HashMap<>();
        database = new HashMap<>();
        accessCounts = new HashMap<>();
        l1Max = 10000;
        l2Max = 100000;
        l1Hits = 0;
        l2Hits = 0;
        l3Hits = 0;
        totalRequests = 0;
    }

    public void addVideo(String videoId, String title, String url, long size) {
        database.put(videoId, new String[]{videoId, title, url, String.valueOf(size), "0"});
        accessCounts.put(videoId, 0);
    }

    public String getVideo(String videoId) {
        totalRequests++;

        if (l1Cache.containsKey(videoId)) {
            l1Hits++;
            String[] video = l1Cache.get(videoId);
            int count = Integer.parseInt(video[4]) + 1;
            video[4] = String.valueOf(count);
            return "L1 Cache HIT (0.5ms) -> " + video[0] + " (" + video[1] + ")";
        }

        if (l2Cache.containsKey(videoId)) {
            l2Hits++;
            String[] video = database.get(videoId);
            if (video != null) {
                int count = Integer.parseInt(video[4]) + 1;
                video[4] = String.valueOf(count);

                int totalAccess = accessCounts.get(videoId) + 1;
                accessCounts.put(videoId, totalAccess);
                if (totalAccess >= 5) {
                    if (l1Cache.size() >= l1Max) {
                        String oldest = l1Cache.keySet().iterator().next();
                        l1Cache.remove(oldest);
                    }
                    l1Cache.put(videoId, video);
                }
                return "L2 Cache HIT (5.0ms) -> " + video[0] + " (" + video[1] + ")";
            }
        }

        String[] video = database.get(videoId);
        if (video != null) {
            l3Hits++;
            int count = Integer.parseInt(video[4]) + 1;
            video[4] = String.valueOf(count);

            int totalAccess = accessCounts.get(videoId) + 1;
            accessCounts.put(videoId, totalAccess);
            if (totalAccess >= 3) {
                if (l2Cache.size() >= l2Max) {
                    String oldest = l2Cache.keySet().iterator().next();
                    l2Cache.remove(oldest);
                }
                l2Cache.put(videoId, "/ssd/videos/" + videoId);
            }
            return "L3 Database HIT (150.0ms) -> " + video[0] + " (" + video[1] + ")";
        }

        return "NOT FOUND";
    }

    public void invalidateVideo(String videoId) {
        l1Cache.remove(videoId);
        l2Cache.remove(videoId);
        accessCounts.put(videoId, 0);
        System.out.println("Invalidated cache for: " + videoId);
    }

    public void preWarmCache(ArrayList<String> videoIds) {
        System.out.println("Pre-warming cache with " + videoIds.size() + " videos...");
        for (int i = 0; i < videoIds.size(); i++) {
            String id = videoIds.get(i);
            if (database.containsKey(id)) {
                l1Cache.put(id, database.get(id));
            }
        }
        System.out.println("Done. L1 size: " + l1Cache.size());
    }

    public void getStatistics() {
        System.out.println();
        System.out.println();
        System.out.println("MULTI-LEVEL CACHE STATISTICS");
        System.out.println();
        System.out.println("Total Requests: " + totalRequests);

        if (totalRequests > 0) {
            double l1Rate = (l1Hits * 100.0) / totalRequests;
            double l2Rate = (l2Hits * 100.0) / totalRequests;
            double l3Rate = (l3Hits * 100.0) / totalRequests;

            System.out.println("L1 (In-Memory): " + String.format("%.1f", l1Rate) + "% hits (" + l1Hits + "), Size: " + l1Cache.size() + "/" + l1Max);
            System.out.println("L2 (SSD):       " + String.format("%.1f", l2Rate) + "% hits (" + l2Hits + "), Size: " + l2Cache.size() + "/" + l2Max);
            System.out.println("L3 (Database):  " + String.format("%.1f", l3Rate) + "% hits (" + l3Hits + "), Size: " + database.size());

            double totalHitRate = ((l1Hits + l2Hits + l3Hits) * 100.0) / totalRequests;
            System.out.println("Overall Hit Rate: " + String.format("%.1f", totalHitRate) + "%");

            double avgTime = (l1Hits * 0.5 + l2Hits * 5.0 + l3Hits * 150.0) / totalRequests;
            System.out.println("Avg Retrieval Time: " + String.format("%.2f", avgTime) + " ms");
        }
        System.out.println();
    }

    public ArrayList<String> getTopVideos(int n) {
        ArrayList<String> allIds = new ArrayList<>(database.keySet());
        ArrayList<Integer> allCounts = new ArrayList<>();
        for (String id : allIds) {
            allCounts.add(Integer.parseInt(database.get(id)[4]));
        }

        for (int i = 0; i < allIds.size(); i++) {
            for (int j = i + 1; j < allIds.size(); j++) {
                if (allCounts.get(j) > allCounts.get(i)) {
                    String tmpStr = allIds.get(i);
                    allIds.set(i, allIds.get(j));
                    allIds.set(j, tmpStr);

                    int tmpInt = allCounts.get(i);
                    allCounts.set(i, allCounts.get(j));
                    allCounts.set(j, tmpInt);
                }
            }
        }

        ArrayList<String> result = new ArrayList<>();
        for (int i = 0; i < Math.min(n, allIds.size()); i++) {
            String id = allIds.get(i);
            String[] video = database.get(id);
            result.add(video[0] + " (" + video[1] + ") - " + allCounts.get(i) + " accesses");
        }
        return result;
    }

    public void generateSampleDatabase(int count) {
        String[] categories = {"Action", "Comedy", "Drama", "SciFi", "Documentary"};
        Random random = new Random();
        for (int i = 1; i <= count; i++) {
            String videoId = "video_" + String.format("%06d", i);
            String category = categories[random.nextInt(categories.length)];
            String title = category + " Movie " + i;
            String url = "https://cdn.example.com/" + videoId;
            long size = 1024 * 1024 * (100 + random.nextInt(400));
            addVideo(videoId, title, url, size);
        }
    }

    public void simulateAccess(int numAccesses) {
        Random random = new Random();
        int totalVideos = database.size();
        for (int i = 0; i < numAccesses; i++) {
            int videoIndex;
            if (random.nextDouble() < 0.8) {
                videoIndex = random.nextInt(totalVideos / 5);
            } else {
                videoIndex = totalVideos / 5 + random.nextInt(totalVideos * 4 / 5);
            }
            String videoId = "video_" + String.format("%06d", videoIndex + 1);
            getVideo(videoId);
        }
    }

    public static void main(String[] args) {
        MultiLevelCacheSystem cache = new MultiLevelCacheSystem();

        System.out.println("Multi-Level Cache System for Video Streaming");
        System.out.println();

        System.out.println("Generating video database...");
        cache.generateSampleDatabase(1000);
        System.out.println("Database: " + cache.database.size() + " videos.");
        System.out.println();

        System.out.println("Test 1: Cold Cache");
        System.out.println(cache.getVideo("video_000001"));
        System.out.println(cache.getVideo("video_000001"));
        System.out.println();

        System.out.println("Test 2: Cache Promotion");
        System.out.println("Accessing video_000100 multiple times:");
        for (int i = 1; i <= 6; i++) {
            String result = cache.getVideo("video_000100");
            System.out.println("  Access " + i + ": " + result);
        }
        System.out.println();

        System.out.println("Test 3: Simulating 10,000 accesses");
        cache.simulateAccess(10000);
        System.out.println("Done.");
        System.out.println();

        System.out.println("Test 4: Cache Invalidation");
        cache.invalidateVideo("video_000001");
        System.out.println("After invalidation: " + cache.getVideo("video_000001"));
        System.out.println();

        System.out.println("Test 5: Pre-warming");
        ArrayList<String> topIds = new ArrayList<>();
        ArrayList<String> topVideos = cache.getTopVideos(100);
        for (String v : topVideos) {
            String id = v.split(" ")[0];
            topIds.add(id);
        }
        cache.preWarmCache(topIds);

        cache.getStatistics();

        System.out.println();
        System.out.println("Top 10 Most Watched:");
        ArrayList<String> top10 = cache.getTopVideos(10);
        for (int i = 0; i < top10.size(); i++) {
            System.out.println("   " + (i + 1) + ". " + top10.get(i));
        }

        System.out.println();
        System.out.println("Performance Benchmark");
        long startTime = System.nanoTime();
        for (int i = 0; i < 10000; i++) {
            cache.l1Cache.get("video_000001");
        }
        long endTime = System.nanoTime();
        double avgTime = (endTime - startTime) / 10000.0 / 1000.0;
        System.out.println("L1 lookup time: " + String.format("%.3f", avgTime) + " μs");
        System.out.println("Time Complexity: O(1) for each cache level ✓");
    }
}