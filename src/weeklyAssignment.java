import java.util.*;

class VideoData{
    String id;
    String content;
    VideoData(String id,String content){
        this.id=id;
        this.content=content;
    }
}

class LRUCache<K,V> extends LinkedHashMap<K,V>{
    int capacity;
    LRUCache(int capacity){
        super(capacity,0.75f,true);
        this.capacity=capacity;
    }
    protected boolean removeEldestEntry(Map.Entry<K,V> e){
        return size()>capacity;
    }
}

class MultiLevelCache{
    private LRUCache<String,VideoData> L1=new LRUCache<>(10000);
    private LRUCache<String,VideoData> L2=new LRUCache<>(100000);
    private HashMap<String,VideoData> L3=new HashMap<>();
    private HashMap<String,Integer> access=new HashMap<>();

    private int l1Hit=0,l2Hit=0,l3Hit=0;

    MultiLevelCache(){
        for(int i=1;i<=200000;i++){
            String id="video_"+i;
            L3.put(id,new VideoData(id,"data_"+i));
        }
    }

    public VideoData getVideo(String id){
        if(L1.containsKey(id)){
            l1Hit++;
            access.put(id,access.getOrDefault(id,0)+1);
            return L1.get(id);
        }

        if(L2.containsKey(id)){
            l2Hit++;
            VideoData v=L2.get(id);
            access.put(id,access.getOrDefault(id,0)+1);
            if(access.get(id)>2) L1.put(id,v);
            return v;
        }

        if(L3.containsKey(id)){
            l3Hit++;
            VideoData v=L3.get(id);
            access.put(id,1);
            L2.put(id,v);
            return v;
        }

        return null;
    }

    public void invalidate(String id){
        L1.remove(id);
        L2.remove(id);
        L3.remove(id);
        access.remove(id);
    }

    public void getStatistics(){
        int total=l1Hit+l2Hit+l3Hit;
        if(total==0) total=1;

        double l1Rate=100.0*l1Hit/total;
        double l2Rate=100.0*l2Hit/total;
        double l3Rate=100.0*l3Hit/total;

        System.out.println("L1 Hit Rate: "+l1Rate+"%");
        System.out.println("L2 Hit Rate: "+l2Rate+"%");
        System.out.println("L3 Hit Rate: "+l3Rate+"%");
        System.out.println("Overall Requests: "+total);
    }

    public static void main(String[] args){
        MultiLevelCache cache=new MultiLevelCache();

        cache.getVideo("video_123");
        cache.getVideo("video_123");
        cache.getVideo("video_123");

        cache.getVideo("video_999");
        cache.getVideo("video_999");

        cache.getStatistics();
    }
}