import java.util.*;

class Transaction {
    int id;
    int amount;
    String merchant;
    String account;
    long time;

    Transaction(int id,int amount,String merchant,String account,long time){
        this.id=id;
        this.amount=amount;
        this.merchant=merchant;
        this.account=account;
        this.time=time;
    }
}

class TransactionAnalyzer {

    List<int[]> findTwoSum(List<Transaction> t,int target){
        HashMap<Integer,Transaction> map=new HashMap<>();
        List<int[]> res=new ArrayList<>();
        for(Transaction tr:t){
            int comp=target-tr.amount;
            if(map.containsKey(comp)){
                res.add(new int[]{map.get(comp).id,tr.id});
            }
            map.put(tr.amount,tr);
        }
        return res;
    }

    List<int[]> findTwoSumTimeWindow(List<Transaction> t,int target,long window){
        HashMap<Integer,Transaction> map=new HashMap<>();
        List<int[]> res=new ArrayList<>();
        for(Transaction tr:t){
            Iterator<Map.Entry<Integer,Transaction>> it=map.entrySet().iterator();
            while(it.hasNext()){
                Map.Entry<Integer,Transaction> e=it.next();
                if(tr.time-e.getValue().time>window) it.remove();
            }
            int comp=target-tr.amount;
            if(map.containsKey(comp)){
                res.add(new int[]{map.get(comp).id,tr.id});
            }
            map.put(tr.amount,tr);
        }
        return res;
    }

    List<List<Integer>> findKSum(List<Transaction> t,int k,int target){
        List<List<Integer>> res=new ArrayList<>();
        int[] arr=new int[t.size()];
        for(int i=0;i<t.size();i++) arr[i]=t.get(i).amount;
        Arrays.sort(arr);
        ksum(arr,0,k,target,new ArrayList<>(),res);
        return res;
    }

    void ksum(int[] arr,int start,int k,int target,List<Integer> cur,List<List<Integer>> res){
        if(k==0 && target==0){
            res.add(new ArrayList<>(cur));
            return;
        }
        if(k==0) return;
        for(int i=start;i<arr.length;i++){
            cur.add(arr[i]);
            ksum(arr,i+1,k-1,target-arr[i],cur,res);
            cur.remove(cur.size()-1);
        }
    }

    List<String> detectDuplicates(List<Transaction> t){
        HashMap<String,Set<String>> map=new HashMap<>();
        List<String> res=new ArrayList<>();
        for(Transaction tr:t){
            String key=tr.amount+"_"+tr.merchant;
            map.putIfAbsent(key,new HashSet<>());
            map.get(key).add(tr.account);
        }
        for(String k:map.keySet()){
            if(map.get(k).size()>1){
                res.add(k+" "+map.get(k));
            }
        }
        return res;
    }

    public static void main(String[] args){
        List<Transaction> list=new ArrayList<>();
        list.add(new Transaction(1,500,"StoreA","acc1",0));
        list.add(new Transaction(2,300,"StoreB","acc2",900000));
        list.add(new Transaction(3,200,"StoreC","acc3",1800000));
        list.add(new Transaction(4,500,"StoreA","acc2",2000000));

        TransactionAnalyzer ta=new TransactionAnalyzer();

        List<int[]> two=ta.findTwoSum(list,500);
        for(int[] p:two) System.out.println(Arrays.toString(p));

        List<int[]> twoWindow=ta.findTwoSumTimeWindow(list,500,3600000);
        for(int[] p:twoWindow) System.out.println(Arrays.toString(p));

        List<List<Integer>> ksum=ta.findKSum(list,3,1000);
        for(List<Integer> l:ksum) System.out.println(l);

        List<String> dup=ta.detectDuplicates(list);
        for(String s:dup) System.out.println(s);
    }
}