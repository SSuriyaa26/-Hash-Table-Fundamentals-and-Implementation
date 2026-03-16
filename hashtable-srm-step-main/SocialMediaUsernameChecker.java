import java.util.*;

public class SocialMediaUsernameChecker {

    private HashMap<String, Integer> usernames;
    private HashMap<String, Integer> attempts;
    private int nextId;

    public SocialMediaUsernameChecker() {
        usernames = new HashMap<>();
        attempts = new HashMap<>();
        nextId = 1;
    }

    public boolean checkAvailability(String username) {
        if (attempts.containsKey(username)) {
            attempts.put(username, attempts.get(username) + 1);
        } else {
            attempts.put(username, 1);
        }

        if (usernames.containsKey(username)) {
            return false;
        }
        return true;
    }

    public int registerUsername(String username) {
        if (usernames.containsKey(username)) {
            return -1;
        }
        usernames.put(username, nextId);
        nextId = nextId + 1;
        return nextId - 1;
    }

    public ArrayList<String> suggestAlternatives(String username) {
        ArrayList<String> suggestions = new ArrayList<>();

        for (int i = 1; i <= 10; i++) {
            String idea = username + i;
            if (!usernames.containsKey(idea)) {
                suggestions.add(idea);
            }
            if (suggestions.size() >= 5) {
                break;
            }
        }

        return suggestions;
    }

    public String getMostAttempted() {
        String best = "";
        int bestCount = 0;

        for (String key : attempts.keySet()) {
            int count = attempts.get(key);
            if (count > bestCount) {
                bestCount = count;
                best = key;
            }
        }

        return best + " (" + bestCount + " attempts)";
    }

    public void printStatistics() {
        System.out.println("Username Checker Stats");
        System.out.println("Total Users: " + usernames.size());
        System.out.println("Unique Usernames Attempted: " + attempts.size());
        System.out.println("Most Attempted: " + getMostAttempted());
    }

    public static void main(String[] args) {
        SocialMediaUsernameChecker checker = new SocialMediaUsernameChecker();

        System.out.println("Social Media Username Availability Checker");
        System.out.println();

        System.out.println("Registering users...");
        checker.registerUsername("john_doe");
        checker.registerUsername("jane_smith");
        checker.registerUsername("admin");
        checker.registerUsername("user123");
        checker.registerUsername("tech_guru");
        System.out.println("5 users registered.");
        System.out.println();

        System.out.println("Availability Checks");
        System.out.println("john_doe available: " + checker.checkAvailability("john_doe"));
        System.out.println("jane_smith available: " + checker.checkAvailability("jane_smith"));
        System.out.println("alice_wonder available: " + checker.checkAvailability("alice_wonder"));
        System.out.println();

        System.out.println("Username Suggestions for 'john_doe'");
        ArrayList<String> suggestions = checker.suggestAlternatives("john_doe");
        for (int i = 0; i < suggestions.size(); i++) {
            System.out.println("  - " + suggestions.get(i));
        }
        System.out.println();

        System.out.println("Simulating Username Attempts");
        for (int i = 0; i < 50; i++) {
            checker.checkAvailability("admin");
        }
        for (int i = 0; i < 30; i++) {
            checker.checkAvailability("john_doe");
        }
        for (int i = 0; i < 20; i++) {
            checker.checkAvailability("user");
        }
        System.out.println("Done simulating attempts.");
        System.out.println();

        System.out.println("Most Attempted: " + checker.getMostAttempted());
        System.out.println();

        checker.printStatistics();

        System.out.println();
        System.out.println("Performance Test");
        long startTime = System.nanoTime();
        for (int i = 0; i < 10000; i++) {
            checker.checkAvailability("test_user_" + i);
        }
        long endTime = System.nanoTime();
        double avgTime = (endTime - startTime) / 10000.0 / 1000.0;
        System.out.println("Average time for 10,000 checks: " + String.format("%.3f", avgTime) + " μs per check");
        System.out.println("Time Complexity: O(1) ✓");
    }
}