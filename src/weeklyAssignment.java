import java.util.*;

class PlagiarismDetector {
    private int n;
    private HashMap<String, Set<String>> index = new HashMap<>();
    private HashMap<String, List<String>> docNgrams = new HashMap<>();

    PlagiarismDetector(int n) {
        this.n = n;
    }

    private List<String> generateNgrams(String text) {
        String[] words = text.toLowerCase().split("\\s+");
        List<String> grams = new ArrayList<>();
        for (int i = 0; i <= words.length - n; i++) {
            StringBuilder sb = new StringBuilder();
            for (int j = 0; j < n; j++) {
                sb.append(words[i + j]);
                if (j < n - 1) sb.append(" ");
            }
            grams.add(sb.toString());
        }
        return grams;
    }

    public void addDocument(String docId, String text) {
        List<String> grams = generateNgrams(text);
        docNgrams.put(docId, grams);
        for (String g : grams) {
            index.putIfAbsent(g, new HashSet<>());
            index.get(g).add(docId);
        }
    }

    public void analyzeDocument(String docId, String text) {
        List<String> grams = generateNgrams(text);
        System.out.println("Extracted " + grams.size() + " n-grams");

        HashMap<String, Integer> matchCount = new HashMap<>();

        for (String g : grams) {
            if (index.containsKey(g)) {
                for (String d : index.get(g)) {
                    if (!d.equals(docId)) {
                        matchCount.put(d, matchCount.getOrDefault(d, 0) + 1);
                    }
                }
            }
        }

        for (String d : matchCount.keySet()) {
            int matches = matchCount.get(d);
            double sim = (matches * 100.0) / grams.size();
            System.out.println("Found " + matches + " matching n-grams with \"" + d + "\"");
            System.out.println("Similarity: " + sim + "%");
        }
    }

    public static void main(String[] args) {
        PlagiarismDetector p = new PlagiarismDetector(5);

        String essay1 = "this is a sample essay written by a student for plagiarism detection testing system";
        String essay2 = "this is a sample essay written by a student for plagiarism detection testing system with some extra words";
        String essay3 = "completely different content that does not match the other essays in this database";

        p.addDocument("essay_089.txt", essay1);
        p.addDocument("essay_092.txt", essay2);

        p.analyzeDocument("essay_123.txt", essay1);
    }
}