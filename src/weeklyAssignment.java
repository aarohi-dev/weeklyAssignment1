import java.util.*;

class DNSEntry {
    String domain;
    String ip;
    long expiry;

    DNSEntry(String d, String i, long ttl) {
        domain = d;
        ip = i;
        expiry = System.currentTimeMillis() + ttl * 1000;
    }
}

class DNSCache {
    private int capacity;
    private LinkedHashMap<String, DNSEntry> cache;
    private int hits = 0;
    private int misses = 0;

    DNSCache(int capacity) {
        this.capacity = capacity;
        cache = new LinkedHashMap<String, DNSEntry>(capacity, 0.75f, true) {
            protected boolean removeEldestEntry(Map.Entry<String, DNSEntry> e) {
                return size() > DNSCache.this.capacity;
            }
        };
        startCleaner();
    }

    public synchronized String resolve(String domain) {
        long start = System.nanoTime();
        DNSEntry e = cache.get(domain);

        if (e != null && e.expiry > System.currentTimeMillis()) {
            hits++;
            return "Cache HIT → " + e.ip + " (retrieved in " + ((System.nanoTime() - start) / 1000000.0) + "ms)";
        }

        if (e != null && e.expiry <= System.currentTimeMillis()) {
            cache.remove(domain);
        }

        misses++;
        String ip = queryUpstream(domain);
        cache.put(domain, new DNSEntry(domain, ip, 300));
        return "Cache MISS → Query upstream → " + ip + " (TTL: 300s)";
    }

    private String queryUpstream(String domain) {
        Random r = new Random();
        return "172.217.14." + (200 + r.nextInt(20));
    }

    public String getCacheStats() {
        int total = hits + misses;
        double hitRate = total == 0 ? 0 : (hits * 100.0 / total);
        return "Hit Rate: " + hitRate + "%";
    }

    private void startCleaner() {
        Thread t = new Thread(() -> {
            while (true) {
                try { Thread.sleep(5000); } catch (Exception e) {}
                synchronized (this) {
                    long now = System.currentTimeMillis();
                    Iterator<Map.Entry<String, DNSEntry>> it = cache.entrySet().iterator();
                    while (it.hasNext()) {
                        if (it.next().getValue().expiry <= now) it.remove();
                    }
                }
            }
        });
        t.setDaemon(true);
        t.start();
    }

    public static void main(String[] args) throws Exception {
        DNSCache dns = new DNSCache(5);

        System.out.println(dns.resolve("google.com"));
        System.out.println(dns.resolve("google.com"));

        Thread.sleep(301000);

        System.out.println(dns.resolve("google.com"));
        System.out.println(dns.getCacheStats());
    }
}