import java.util.*;

class UsernameSystem {
    private HashMap<String, Integer> usernameToId = new HashMap<>();
    private HashMap<String, Integer> attempts = new HashMap<>();
    private int idCounter = 1;

    public boolean checkAvailability(String username) {
        attempts.put(username, attempts.getOrDefault(username, 0) + 1);
        return !usernameToId.containsKey(username);
    }

    public void register(String username) {
        if (!usernameToId.containsKey(username)) {
            usernameToId.put(username, idCounter++);
        }
    }

    public List<String> suggestAlternatives(String username) {
        List<String> list = new ArrayList<>();
        for (int i = 1; i <= 5; i++) {
            String s = username + i;
            if (!usernameToId.containsKey(s)) list.add(s);
        }
        String alt = username.replace("_", ".");
        if (!usernameToId.containsKey(alt)) list.add(alt);
        return list;
    }

    public String getMostAttempted() {
        String res = "";
        int max = 0;
        for (String k : attempts.keySet()) {
            if (attempts.get(k) > max) {
                max = attempts.get(k);
                res = k;
            }
        }
        return res + " (" + max + " attempts)";
    }

    public static void main(String[] args) {
        UsernameSystem system = new UsernameSystem();

        system.register("john_doe");

        System.out.println(system.checkAvailability("john_doe"));
        System.out.println(system.checkAvailability("jane_smith"));

        System.out.println(system.suggestAlternatives("john_doe"));

        for(int i=0;i<10543;i++) system.checkAvailability("admin");

        System.out.println(system.getMostAttempted());
    }
}