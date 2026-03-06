import java.util.*;

class Event {
    String url;
    String userId;
    String source;

    Event(String u, String id, String s) {
        url = u;
        userId = id;
        source = s;
    }
}

class StreamingAnalytics {
    private HashMap<String, Integer> pageViews = new HashMap<>();
    private HashMap<String, Set<String>> uniqueVisitors = new HashMap<>();
    private HashMap<String, Integer> trafficSources = new HashMap<>();

    public synchronized void processEvent(Event e) {
        pageViews.put(e.url, pageViews.getOrDefault(e.url, 0) + 1);

        uniqueVisitors.putIfAbsent(e.url, new HashSet<>());
        uniqueVisitors.get(e.url).add(e.userId);

        trafficSources.put(e.source, trafficSources.getOrDefault(e.source, 0) + 1);
    }

    public synchronized void getDashboard() {
        PriorityQueue<Map.Entry<String, Integer>> pq =
                new PriorityQueue<>((a, b) -> b.getValue() - a.getValue());
        pq.addAll(pageViews.entrySet());

        System.out.println("Top Pages:");
        int rank = 1;
        while (!pq.isEmpty() && rank <= 10) {
            Map.Entry<String, Integer> e = pq.poll();
            int unique = uniqueVisitors.get(e.getKey()).size();
            System.out.println(rank + ". " + e.getKey() + " - " + e.getValue() + " views (" + unique + " unique)");
            rank++;
        }

        int total = 0;
        for (int c : trafficSources.values()) total += c;

        System.out.println("\nTraffic Sources:");
        for (String s : trafficSources.keySet()) {
            double pct = (trafficSources.get(s) * 100.0) / total;
            System.out.println(s + ": " + pct + "%");
        }
    }

    public static void main(String[] args) throws Exception {
        StreamingAnalytics sa = new StreamingAnalytics();

        sa.processEvent(new Event("/article/breaking-news", "user_123", "google"));
        sa.processEvent(new Event("/article/breaking-news", "user_456", "facebook"));
        sa.processEvent(new Event("/sports/championship", "user_222", "direct"));
        sa.processEvent(new Event("/sports/championship", "user_333", "google"));
        sa.processEvent(new Event("/sports/championship", "user_444", "google"));

        Timer timer = new Timer();
        timer.schedule(new TimerTask() {
            public void run() {
                sa.getDashboard();
                System.out.println("-----");
            }
        }, 0, 5000);
    }
}