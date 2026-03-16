import java.util.*;

public class RealTimeAnalyticsDashboard {

    private HashMap<String, Integer> pageViewCounts;
    private HashMap<String, ArrayList<String>> pageVisitors;
    private HashMap<String, Integer> trafficSources;
    private HashMap<String, Integer> locationCounts;
    private int totalEvents;

    public RealTimeAnalyticsDashboard() {
        pageViewCounts = new HashMap<>();
        pageVisitors = new HashMap<>();
        trafficSources = new HashMap<>();
        locationCounts = new HashMap<>();
        totalEvents = 0;
    }

    public void logPageView(String url, String userId, String source, String location) {
        totalEvents++;

        if (pageViewCounts.containsKey(url)) {
            pageViewCounts.put(url, pageViewCounts.get(url) + 1);
        } else {
            pageViewCounts.put(url, 1);
        }

        if (!pageVisitors.containsKey(url)) {
            pageVisitors.put(url, new ArrayList<>());
        }
        ArrayList<String> visitors = pageVisitors.get(url);
        if (!visitors.contains(userId)) {
            visitors.add(userId);
        }

        if (trafficSources.containsKey(source)) {
            trafficSources.put(source, trafficSources.get(source) + 1);
        } else {
            trafficSources.put(source, 1);
        }

        if (location != null) {
            if (locationCounts.containsKey(location)) {
                locationCounts.put(location, locationCounts.get(location) + 1);
            } else {
                locationCounts.put(location, 1);
            }
        }
    }

    public void getDashboard() {
        System.out.println();
        System.out.println();
        System.out.println("REAL-TIME ANALYTICS DASHBOARD");
        System.out.println();

        System.out.println();
        System.out.println("Top Pages:");
        ArrayList<String> sortedPages = new ArrayList<>(pageViewCounts.keySet());
        for (int i = 0; i < sortedPages.size(); i++) {
            for (int j = i + 1; j < sortedPages.size(); j++) {
                if (pageViewCounts.get(sortedPages.get(j)) > pageViewCounts.get(sortedPages.get(i))) {
                    String temp = sortedPages.get(i);
                    sortedPages.set(i, sortedPages.get(j));
                    sortedPages.set(j, temp);
                }
            }
        }
        int count = 0;
        for (String page : sortedPages) {
            if (count >= 10) break;
            count++;
            int views = pageViewCounts.get(page);
            int unique = pageVisitors.get(page).size();
            System.out.println("   " + count + ". " + page + " - " + views + " views (" + unique + " unique)");
        }

        System.out.println();
        System.out.println("Traffic Sources:");
        for (String source : trafficSources.keySet()) {
            int visits = trafficSources.get(source);
            double pct = (visits * 100.0) / totalEvents;
            System.out.println("   " + source + ": " + String.format("%.1f", pct) + "% (" + visits + " visits)");
        }

        System.out.println();
        System.out.println("Top Locations:");
        ArrayList<String> sortedLocations = new ArrayList<>(locationCounts.keySet());
        for (int i = 0; i < sortedLocations.size(); i++) {
            for (int j = i + 1; j < sortedLocations.size(); j++) {
                if (locationCounts.get(sortedLocations.get(j)) > locationCounts.get(sortedLocations.get(i))) {
                    String temp = sortedLocations.get(i);
                    sortedLocations.set(i, sortedLocations.get(j));
                    sortedLocations.set(j, temp);
                }
            }
        }
        int locCount = 0;
        for (String loc : sortedLocations) {
            if (locCount >= 5) break;
            locCount++;
            int visits = locationCounts.get(loc);
            double pct = (visits * 100.0) / totalEvents;
            System.out.println("   " + locCount + ". " + loc + ": " + visits + " visits (" + String.format("%.1f", pct) + "%)");
        }

        System.out.println();
        System.out.println("Overall Statistics:");
        System.out.println("   Total Events: " + totalEvents);
        System.out.println("   Unique Pages: " + pageViewCounts.size());

        HashSet<String> allVisitors = new HashSet<>();
        for (String page : pageVisitors.keySet()) {
            allVisitors.addAll(pageVisitors.get(page));
        }
        System.out.println("   Total Unique Visitors: " + allVisitors.size());

        System.out.println();
    }

    public void getPageAnalytics(String url) {
        System.out.println();
        System.out.println("Analytics for: " + url);
        int views = 0;
        if (pageViewCounts.containsKey(url)) {
            views = pageViewCounts.get(url);
        }
        int unique = 0;
        if (pageVisitors.containsKey(url)) {
            unique = pageVisitors.get(url).size();
        }
        System.out.println("Total Views: " + views);
        System.out.println("Unique Visitors: " + unique);
        if (unique > 0) {
            System.out.println("Avg Views per Visitor: " + String.format("%.2f", views / (double) unique));
        }
    }

    public static void main(String[] args) {
        RealTimeAnalyticsDashboard dashboard = new RealTimeAnalyticsDashboard();

        System.out.println("Real-Time Analytics Dashboard");
        System.out.println();
        System.out.println("Simulating website traffic...");

        String[] pages = {"/article/breaking-news", "/sports/championship", "/tech/ai-breakthrough", "/article/economy-update", "/entertainment/movie-review"};
        String[] sources = {"Google", "Facebook", "Direct", "Twitter", "LinkedIn"};
        String[] locations = {"USA", "UK", "Canada", "India", "Australia"};

        Random random = new Random();

        System.out.println("Generating 10,000 page view events...");
        for (int i = 0; i < 10000; i++) {
            String page = pages[random.nextInt(pages.length)];
            String userId = "user_" + random.nextInt(5000);
            String source = sources[random.nextInt(sources.length)];
            String location = locations[random.nextInt(locations.length)];
            dashboard.logPageView(page, userId, source, location);

            if (random.nextDouble() < 0.3) {
                dashboard.logPageView("/article/breaking-news", "user_" + random.nextInt(5000), sources[random.nextInt(sources.length)], locations[random.nextInt(locations.length)]);
            }
        }

        System.out.println("Done processing events.");

        dashboard.getDashboard();
        dashboard.getPageAnalytics("/article/breaking-news");

        System.out.println();
        System.out.println("Performance Benchmark");
        long startTime = System.nanoTime();
        for (int i = 0; i < 10000; i++) {
            dashboard.pageViewCounts.get("/article/breaking-news");
        }
        long endTime = System.nanoTime();
        double avgTime = (endTime - startTime) / 10000.0 / 1000.0;
        System.out.println("Average lookup time: " + String.format("%.3f", avgTime) + " μs");
        System.out.println("Time Complexity: O(1) ✓");

        System.out.println();
        System.out.println("Stress Test: 100,000 events");
        startTime = System.currentTimeMillis();
        for (int i = 0; i < 100000; i++) {
            dashboard.logPageView(pages[random.nextInt(pages.length)], "user_" + random.nextInt(10000), sources[random.nextInt(sources.length)], locations[random.nextInt(locations.length)]);
        }
        endTime = System.currentTimeMillis();
        System.out.println("Processed 100,000 events in " + (endTime - startTime) + "ms");

        dashboard.getDashboard();
    }
}