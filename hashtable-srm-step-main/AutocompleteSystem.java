import java.util.*;

public class AutocompleteSystem {

    private HashMap<String, Integer> queryFrequency;
    private long totalSearches;

    public AutocompleteSystem() {
        queryFrequency = new HashMap<>();
        totalSearches = 0;
    }

    public void addQuery(String query, int frequency) {
        query = query.toLowerCase().trim();
        if (queryFrequency.containsKey(query)) {
            queryFrequency.put(query, queryFrequency.get(query) + frequency);
        } else {
            queryFrequency.put(query, frequency);
        }
    }

    public void updateFrequency(String query) {
        addQuery(query, 1);
        totalSearches++;
    }

    public ArrayList<String> search(String prefix) {
        prefix = prefix.toLowerCase().trim();
        ArrayList<String> matches = new ArrayList<>();
        ArrayList<Integer> matchFreqs = new ArrayList<>();

        for (String query : queryFrequency.keySet()) {
            if (query.startsWith(prefix)) {
                matches.add(query);
                matchFreqs.add(queryFrequency.get(query));
            }
        }

        for (int i = 0; i < matches.size(); i++) {
            for (int j = i + 1; j < matches.size(); j++) {
                if (matchFreqs.get(j) > matchFreqs.get(i)) {
                    String tempStr = matches.get(i);
                    matches.set(i, matches.get(j));
                    matches.set(j, tempStr);

                    int tempInt = matchFreqs.get(i);
                    matchFreqs.set(i, matchFreqs.get(j));
                    matchFreqs.set(j, tempInt);
                }
            }
        }

        ArrayList<String> topResults = new ArrayList<>();
        for (int i = 0; i < Math.min(10, matches.size()); i++) {
            topResults.add(matches.get(i) + " (" + matchFreqs.get(i) + " searches)");
        }

        return topResults;
    }

    public ArrayList<String> getTrendingQueries(int n) {
        ArrayList<String> allQueries = new ArrayList<>(queryFrequency.keySet());
        ArrayList<Integer> allFreqs = new ArrayList<>();
        for (String q : allQueries) {
            allFreqs.add(queryFrequency.get(q));
        }

        for (int i = 0; i < allQueries.size(); i++) {
            for (int j = i + 1; j < allQueries.size(); j++) {
                if (allFreqs.get(j) > allFreqs.get(i)) {
                    String tempStr = allQueries.get(i);
                    allQueries.set(i, allQueries.get(j));
                    allQueries.set(j, tempStr);

                    int tempInt = allFreqs.get(i);
                    allFreqs.set(i, allFreqs.get(j));
                    allFreqs.set(j, tempInt);
                }
            }
        }

        ArrayList<String> result = new ArrayList<>();
        for (int i = 0; i < Math.min(n, allQueries.size()); i++) {
            result.add(allQueries.get(i) + " (" + allFreqs.get(i) + " searches)");
        }
        return result;
    }

    public ArrayList<String> suggestCorrections(String query) {
        ArrayList<String> suggestions = new ArrayList<>();

        if (queryFrequency.containsKey(query)) {
            return suggestions;
        }

        for (String candidate : queryFrequency.keySet()) {
            if (editDistance(query, candidate) == 1) {
                suggestions.add(candidate);
            }
            if (suggestions.size() >= 5) break;
        }

        return suggestions;
    }

    private int editDistance(String s1, String s2) {
        int m = s1.length();
        int n = s2.length();

        if (Math.abs(m - n) > 1) return 999;

        int[][] dp = new int[m + 1][n + 1];

        for (int i = 0; i <= m; i++) {
            for (int j = 0; j <= n; j++) {
                if (i == 0) {
                    dp[i][j] = j;
                } else if (j == 0) {
                    dp[i][j] = i;
                } else if (s1.charAt(i - 1) == s2.charAt(j - 1)) {
                    dp[i][j] = dp[i - 1][j - 1];
                } else {
                    dp[i][j] = 1 + Math.min(dp[i - 1][j - 1], Math.min(dp[i - 1][j], dp[i][j - 1]));
                }
            }
        }

        return dp[m][n];
    }

    public void printStatistics() {
        System.out.println();
        System.out.println("Autocomplete System Stats");
        System.out.println("Total Unique Queries: " + queryFrequency.size());
        System.out.println("Total Searches: " + totalSearches);
    }

    public void loadSampleData() {
        addQuery("java tutorial", 1234567);
        addQuery("javascript", 987654);
        addQuery("java download", 456789);
        addQuery("java 21 features", 123456);
        addQuery("java programming", 345678);
        addQuery("java interview questions", 234567);
        addQuery("python tutorial", 567890);
        addQuery("python vs java", 234560);
        addQuery("machine learning", 876543);
        addQuery("artificial intelligence", 654321);
        addQuery("data structures", 432109);
        addQuery("algorithms", 321098);
        addQuery("web development", 210987);
        addQuery("react tutorial", 109876);
        addQuery("node js", 198765);
    }

    public static void main(String[] args) {
        AutocompleteSystem autocomplete = new AutocompleteSystem();

        System.out.println("Autocomplete System for Search Engine");
        System.out.println();

        System.out.println("Loading sample search queries...");
        autocomplete.loadSampleData();
        System.out.println("Sample data loaded.");
        System.out.println();

        System.out.println("Test 1: Autocomplete for 'jav'");
        ArrayList<String> results = autocomplete.search("jav");
        for (int i = 0; i < results.size(); i++) {
            System.out.println((i + 1) + ". " + results.get(i));
        }

        System.out.println();
        System.out.println("Test 2: Autocomplete for 'java '");
        results = autocomplete.search("java ");
        for (int i = 0; i < results.size(); i++) {
            System.out.println((i + 1) + ". " + results.get(i));
        }

        System.out.println();
        System.out.println("Test 3: Updating Frequencies");
        System.out.println("Simulating 100 searches for 'java 21 features'...");
        for (int i = 0; i < 100; i++) {
            autocomplete.updateFrequency("java 21 features");
        }
        results = autocomplete.search("java ");
        System.out.println("Updated results for 'java ':");
        for (int i = 0; i < results.size(); i++) {
            System.out.println((i + 1) + ". " + results.get(i));
        }

        System.out.println();
        System.out.println("Test 4: Trending Queries");
        ArrayList<String> trending = autocomplete.getTrendingQueries(5);
        System.out.println("Top 5 Trending:");
        for (int i = 0; i < trending.size(); i++) {
            System.out.println((i + 1) + ". " + trending.get(i));
        }

        System.out.println();
        System.out.println("Test 5: Typo Correction");
        System.out.println("Searching for 'jaav' (typo):");
        ArrayList<String> corrections = autocomplete.suggestCorrections("jaav");
        if (corrections.size() == 0) {
            System.out.println("No corrections found");
        } else {
            System.out.println("Did you mean: " + corrections);
        }

        System.out.println();
        System.out.println("Performance Benchmark");
        Random random = new Random();
        System.out.println("Adding 10,000 extra queries...");
        for (int i = 0; i < 10000; i++) {
            autocomplete.addQuery("query_" + i + "_test", random.nextInt(1000));
        }

        long startTime = System.nanoTime();
        for (int i = 0; i < 1000; i++) {
            autocomplete.search("java");
        }
        long endTime = System.nanoTime();

        double avgTime = (endTime - startTime) / 1000.0 / 1000000.0;
        System.out.println("Average search time (1000 iterations): " + String.format("%.3f", avgTime) + " ms");
        System.out.println("Performance: " + (avgTime < 50 ? "< 50ms ✓" : "> 50ms"));

        autocomplete.printStatistics();
    }
}