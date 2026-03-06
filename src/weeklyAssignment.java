import java.util.*;

class TokenBucket {
    int tokens;
    int maxTokens;
    long lastRefill;
    int refillRate;

    TokenBucket(int maxTokens, int refillRate) {
        this.maxTokens = maxTokens;
        this.refillRate = refillRate;
        this.tokens = maxTokens;
        this.lastRefill = System.currentTimeMillis();
    }

    synchronized boolean allow() {
        refill();
        if (tokens > 0) {
            tokens--;
            return true;
        }
        return false;
    }

    void refill() {
        long now = System.currentTimeMillis();
        long elapsed = now - lastRefill;
        int add = (int)(elapsed * refillRate / 3600000.0);
        if (add > 0) {
            tokens = Math.min(maxTokens, tokens + add);
            lastRefill = now;
        }
    }

    int remaining() {
        refill();
        return tokens;
    }

    long resetTime() {
        return lastRefill + 3600000;
    }
}

class RateLimiter {
    private HashMap<String, TokenBucket> clients = new HashMap<>();
    private int limit = 1000;

    synchronized String checkRateLimit(String clientId) {
        clients.putIfAbsent(clientId, new TokenBucket(limit, limit));
        TokenBucket bucket = clients.get(clientId);
        if (bucket.allow()) {
            return "Allowed (" + bucket.remaining() + " requests remaining)";
        } else {
            long retry = (bucket.resetTime() - System.currentTimeMillis()) / 1000;
            return "Denied (0 requests remaining, retry after " + retry + "s)";
        }
    }

    synchronized String getRateLimitStatus(String clientId) {
        TokenBucket bucket = clients.get(clientId);
        if (bucket == null) return "{}";
        int used = bucket.maxTokens - bucket.remaining();
        long reset = bucket.resetTime() / 1000;
        return "{used: " + used + ", limit: " + bucket.maxTokens + ", reset: " + reset + "}";
    }

    public static void main(String[] args) {
        RateLimiter rl = new RateLimiter();

        System.out.println(rl.checkRateLimit("abc123"));
        System.out.println(rl.checkRateLimit("abc123"));

        for (int i = 0; i < 1000; i++) rl.checkRateLimit("abc123");

        System.out.println(rl.checkRateLimit("abc123"));
        System.out.println(rl.getRateLimitStatus("abc123"));
    }
}