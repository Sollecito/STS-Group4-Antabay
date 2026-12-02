
                         
                                                               
                                                                        
                                                                                   
                                                                                 
                                                                   
 
public class Searcher {

    
    
    
    static int linearSearchByQueueNumber(QueueADT queue, String queueNumber) {
        for (int i = 0; i < queue.getSize(); i++) {
            if (queue.get(i).getQueueNumber().equalsIgnoreCase(queueNumber)) {
                return i;
            }
        }
        return -1;
    }

    
    static int linearSearchByPhone(QueueADT queue, long phone) {
        for (int i = 0; i < queue.getSize(); i++) {
            if (queue.get(i).getPatient().getPhone() == phone) {
                return i;
            }
        }
        return -1;
    }

    
    
    
    
    static int binarySearchById(QueueADT queue, int id) {
        int low  = 0;
        int high = queue.getSize() - 1;

        while (low <= high) {
            int mid = low + (high - low) / 2;
            int midId = queue.get(mid).getId();

            if (midId == id) {
                return mid;
            } else if (midId < id) {
                low = mid + 1;
            } else {
                high = mid - 1;
            }
        }
        return -1;
    }

    
    
    
}
