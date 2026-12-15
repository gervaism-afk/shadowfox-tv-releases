package com.shadowfox.setup;
import java.util.*;
final class AssignedBatch {
    private final Set<String> ids=new HashSet<>();
    AssignedBatch(List<String> selection){
        if(selection.isEmpty())throw new SecurityException();
        for(String id:selection){
            if(!Arrays.asList("player","movies","vpn","launcher").contains(id)||!ids.add(id))throw new SecurityException();
        }
    }
    boolean covered(List<String> available){
        for(String id:ids)if(Collections.frequency(available,id)!=1)return false;
        return true;
    }
    Set<String> snapshot(){return new HashSet<>(ids);}
    boolean includes(String id){return ids.contains(id);}
}
