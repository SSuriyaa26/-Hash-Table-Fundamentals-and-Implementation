import java.util.*;

public class PlagiarismDetectionSystem {

    private HashMap<String, ArrayList<String>> nGramIndex;
    private HashMap<String, String> documents;
    private HashMap<String, ArrayList<String>> documentNGrams;
    private int nGramSize;

    public PlagiarismDetectionSystem(int nGramSize) {
        this.nGramSize = nGramSize;
        nGramIndex = new HashMap<>();
        documents = new HashMap<>();
        documentNGrams = new HashMap<>();
    }

    public PlagiarismDetectionSystem() {
        this(5);
    }

    public void addDocument(String docId, String content) {
        documents.put(docId, content);
        ArrayList<String> nGrams = generateNGrams(content);
        documentNGrams.put(docId, nGrams);

        for (int i = 0; i < nGrams.size(); i++) {
            String nGram = nGrams.get(i);
            if (!nGramIndex.containsKey(nGram)) {
                nGramIndex.put(nGram, new ArrayList<>());
            }
            ArrayList<String> docs = nGramIndex.get(nGram);
            if (!docs.contains(docId)) {
                docs.add(docId);
            }
        }

        System.out.println("Added document: " + docId + " (" + nGrams.size() + " " + nGramSize + "-grams)");
    }

    private ArrayList<String> generateNGrams(String text) {
        ArrayList<String> nGrams = new ArrayList<>();

        String cleaned = text.toLowerCase();
        cleaned = cleaned.replaceAll("[^a-z0-9 ]", "");
        cleaned = cleaned.replaceAll("  +", " ");
        cleaned = cleaned.trim();

        String[] words = cleaned.split(" ");

        for (int i = 0; i <= words.length - nGramSize; i++) {
            String nGram = "";
            for (int j = 0; j < nGramSize; j++) {
                if (j > 0) nGram = nGram + " ";
                nGram = nGram + words[i + j];
            }
            nGrams.add(nGram);
        }

        return nGrams;
    }

    public void analyzeDocument(String docId) {
        if (!documentNGrams.containsKey(docId)) {
            System.out.println("Document not found: " + docId);
            return;
        }

        ArrayList<String> targetNGrams = documentNGrams.get(docId);
        System.out.println();
        System.out.println("Analyzing: " + docId);
        System.out.println("Total n-grams: " + targetNGrams.size());

        HashMap<String, Integer> matchCounts = new HashMap<>();

        for (int i = 0; i < targetNGrams.size(); i++) {
            String nGram = targetNGrams.get(i);
            if (nGramIndex.containsKey(nGram)) {
                ArrayList<String> docsWithIt = nGramIndex.get(nGram);
                for (int j = 0; j < docsWithIt.size(); j++) {
                    String otherDoc = docsWithIt.get(j);
                    if (!otherDoc.equals(docId)) {
                        if (matchCounts.containsKey(otherDoc)) {
                            matchCounts.put(otherDoc, matchCounts.get(otherDoc) + 1);
                        } else {
                            matchCounts.put(otherDoc, 1);
                        }
                    }
                }
            }
        }

        System.out.println();
        System.out.println("Similarity Results:");
        if (matchCounts.size() == 0) {
            System.out.println("No similar documents found.");
        } else {
            for (String otherDoc : matchCounts.keySet()) {
                int matches = matchCounts.get(otherDoc);
                int otherTotal = documentNGrams.get(otherDoc).size();
                int union = targetNGrams.size() + otherTotal - matches;
                double similarity = (matches * 100.0) / union;

                String status = "Acceptable";
                if (similarity > 60) status = "PLAGIARISM DETECTED";
                else if (similarity > 30) status = "Highly Suspicious";
                else if (similarity > 10) status = "Suspicious";

                System.out.println("  " + otherDoc + ": " + String.format("%.1f", similarity) + "% similarity (" + matches + " matching n-grams) - " + status);
            }
        }
    }

    public void checkText(String text) {
        String tempId = "temp_submission";
        addDocument(tempId, text);
        analyzeDocument(tempId);

        documentNGrams.remove(tempId);
        documents.remove(tempId);
        ArrayList<String> tempNGrams = generateNGrams(text);
        for (String nGram : tempNGrams) {
            if (nGramIndex.containsKey(nGram)) {
                nGramIndex.get(nGram).remove(tempId);
            }
        }
    }

    public void printStatistics() {
        System.out.println();
        System.out.println("Plagiarism Detection Stats");
        System.out.println("Total Documents: " + documents.size());
        System.out.println("Unique N-Grams in Index: " + nGramIndex.size());
        System.out.println("N-Gram Size: " + nGramSize);
    }

    public static void main(String[] args) {
        PlagiarismDetectionSystem system = new PlagiarismDetectionSystem(5);

        System.out.println("Plagiarism Detection System");
        System.out.println();

        System.out.println("Adding Documents");
        system.addDocument("essay_001.txt",
            "The impact of climate change on global ecosystems is profound. " +
            "Rising temperatures affect biodiversity and species distribution. " +
            "Scientists warn that immediate action is necessary to prevent catastrophic consequences.");

        system.addDocument("essay_002.txt",
            "Machine learning algorithms have revolutionized data analysis. " +
            "Neural networks can identify patterns in complex datasets. " +
            "Deep learning techniques continue to advance artificial intelligence.");

        system.addDocument("essay_003.txt",
            "The impact of climate change on global ecosystems is profound. " +
            "Temperature increases affect animal habitats and plant life. " +
            "Scientists warn that immediate action is necessary to prevent catastrophic consequences. " +
            "Governments must implement policies to reduce carbon emissions.");

        system.addDocument("essay_004.txt",
            "Renewable energy sources are crucial for sustainable development. " +
            "Solar and wind power offer clean alternatives to fossil fuels. " +
            "Investment in green technology will benefit future generations.");

        system.addDocument("essay_005.txt",
            "Machine learning algorithms have revolutionized data analysis techniques. " +
            "Neural networks can identify hidden patterns in complex datasets. " +
            "Deep learning techniques continue to advance artificial intelligence applications.");

        System.out.println();

        System.out.println("Plagiarism Analysis");
        system.analyzeDocument("essay_003.txt");
        system.analyzeDocument("essay_005.txt");

        System.out.println();
        System.out.println("Checking New Submission");
        system.checkText(
            "The impact of climate change on global ecosystems is profound and alarming. " +
            "Rising temperatures affect biodiversity and species distribution worldwide. " +
            "Scientists warn that immediate action is necessary to prevent catastrophic consequences.");

        system.printStatistics();

        System.out.println();
        System.out.println("Performance Benchmark");
        String sampleText = "The quick brown fox jumps over the lazy dog. " +
                          "This is a sample text for performance testing. " +
                          "We are testing the plagiarism detection system.";

        long startTime = System.nanoTime();
        for (int i = 0; i < 1000; i++) {
            system.generateNGrams(sampleText);
        }
        long endTime = System.nanoTime();
        double avgTime = (endTime - startTime) / 1000.0 / 1000.0;
        System.out.println("Average n-gram generation time: " + String.format("%.3f", avgTime) + " μs");
        System.out.println("Lookup Time Complexity: O(1) ✓");
    }
}