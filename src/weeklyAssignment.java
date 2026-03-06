import java.util.*;

class InventorySystem {
    private HashMap<String, Integer> stock = new HashMap<>();
    private HashMap<String, LinkedHashMap<Integer, Integer>> waitingList = new HashMap<>();

    public void addProduct(String productId, int count) {
        stock.put(productId, count);
        waitingList.put(productId, new LinkedHashMap<>());
    }

    public synchronized String checkStock(String productId) {
        int s = stock.getOrDefault(productId, 0);
        return s + " units available";
    }

    public synchronized String purchaseItem(String productId, int userId) {
        int s = stock.getOrDefault(productId, 0);
        if (s > 0) {
            stock.put(productId, s - 1);
            return "Success, " + (s - 1) + " units remaining";
        } else {
            LinkedHashMap<Integer, Integer> queue = waitingList.get(productId);
            int pos = queue.size() + 1;
            queue.put(userId, pos);
            return "Added to waiting list, position #" + pos;
        }
    }

    public static void main(String[] args) {
        InventorySystem system = new InventorySystem();
        system.addProduct("IPHONE15_256GB", 100);

        System.out.println(system.checkStock("IPHONE15_256GB"));
        System.out.println(system.purchaseItem("IPHONE15_256GB", 12345));
        System.out.println(system.purchaseItem("IPHONE15_256GB", 67890));

        for(int i=0;i<100;i++) system.purchaseItem("IPHONE15_256GB", i);

        System.out.println(system.purchaseItem("IPHONE15_256GB", 99999));
    }
}