import java.util.*;

class TrieNode {
    HashMap<Character, TrieNode> children = new HashMap<>();
    boolean end;
}

class AutocompleteSystem {
    private TrieNode root = new TrieNode();
    private HashMap<String, Integer> freq = new HashMap<>();

    public void addQuery(String query) {
        freq.put(query, freq.getOrDefault(query, 0) + 1);
        TrieNode node = root;
        for (char c : query.toCharArray()) {
            node.children.putIfAbsent(c, new TrieNode());
            node = node.children.get(c);
        }
        node.end = true;
    }

    private void collect(TrieNode node, String prefix, List<String> res) {
        if (node.end) res.add(prefix);
        for (char c : node.children.keySet()) {
            collect(node.children.get(c), prefix + c, res);
        }
    }

    public List<String> search(String prefix) {
        TrieNode node = root;
        for (char c : prefix.toCharArray()) {
            if (!node.children.containsKey(c)) return new ArrayList<>();
            node = node.children.get(c);
        }

        List<String> res = new ArrayList<>();
        collect(node, prefix, res);

        PriorityQueue<String> pq = new PriorityQueue<>(
                (a, b) -> freq.get(a).equals(freq.get(b)) ? a.compareTo(b) : freq.get(a) - freq.get(b)
        );

        for (String s : res) {
            pq.offer(s);
            if (pq.size() > 10) pq.poll();
        }

        List<String> ans = new ArrayList<>();
        while (!pq.isEmpty()) ans.add(pq.poll());
        Collections.reverse(ans);
        return ans;
    }

    public int updateFrequency(String query) {
        addQuery(query);
        return freq.get(query);
    }

    public static void main(String[] args) {
        AutocompleteSystem ac = new AutocompleteSystem();

        ac.addQuery("java tutorial");
        ac.addQuery("javascript");
        ac.addQuery("java download");
        ac.addQuery("java tutorial");
        ac.addQuery("java tutorial");

        List<String> r = ac.search("jav");
        for (String s : r) {
            System.out.println(s + " (" + ac.freq.get(s) + " searches)");
        }

        System.out.println("Frequency: " + ac.updateFrequency("java 21 features"));
        System.out.println("Frequency: " + ac.updateFrequency("java 21 features"));
        System.out.println("Frequency: " + ac.updateFrequency("java 21 features"));
    }
}