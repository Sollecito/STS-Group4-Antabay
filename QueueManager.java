
                                           
                                                               
                                                                         
                                                                
                                                                       
                                                             
  
                                                                                  
                                                                                
                                                                          
  
                                                               
                                                                                
                                       
  
                                                              
 
public class QueueManager implements QueueADT {

    
    private int           capacity = 4;
    private int           size     = 0;              
    private int           front    = 0;              
    private Appointment[] items    = new Appointment[4];

    
    private int[]       issuedToday           = new int[ServiceType.ALL.length]; 
    private Appointment currentlyServing      = null;
    private Appointment lastFinished          = null;  
    private int         servedToday           = 0;
    private int         averageServiceMinutes = 10;  

    
    
    

    public int     getSize() { return size; }
    public boolean isEmpty() { return size == 0; }

    
    public void enqueue(Appointment a) {
        if (size == capacity) {
            resize();                                  
        }
        int back = (front + size) % capacity;          
        items[back] = a;
        size++;
    }

    
    
    
    private void resize() {
        Appointment[] bigger = new Appointment[capacity * 2];
        for (int i = 0; i < size; i++) {
            bigger[i] = items[(front + i) % capacity];
        }
        items    = bigger;
        front    = 0;
        capacity = capacity * 2;
    }

    
    public Appointment dequeue() {
        if (isEmpty()) {
            return null;
        }
        Appointment first = items[front];
        items[front] = null;                           
        front = (front + 1) % capacity;                
        size--;
        return first;
    }

    
    public Appointment peek() {
        if (isEmpty()) {
            return null;
        }
        return items[front];
    }

    
    public Appointment get(int index) {
        if (index < 0 || index >= size) {
            return null;
        }
        return items[(front + index) % capacity];
    }

    
    
    public boolean removeAt(int index) {
        if (index < 0 || index >= size) {
            return false;
        }
        for (int i = index; i < size - 1; i++) {
            items[(front + i) % capacity] = items[(front + i + 1) % capacity];
        }
        items[(front + size - 1) % capacity] = null;
        size--;
        return true;
    }

    
    
    

    
    
    public String generateQueueNumber(ServiceType service) {
        int i = serviceIndex(service);
        issuedToday[i]++;
        return service.getCode() + String.format("%03d", issuedToday[i]);
    }

    
    private int serviceIndex(ServiceType service) {
        for (int i = 0; i < ServiceType.ALL.length; i++) {
            if (ServiceType.ALL[i] == service) {
                return i;
            }
        }
        return -1;
    }

    
    public int getIssuedToday(ServiceType service) {
        return issuedToday[serviceIndex(service)];
    }

    
    
    
    public Appointment callNext() {
        if (currentlyServing != null) {
            currentlyServing.setStatus(Appointment.DONE);
            servedToday++;
            lastFinished = currentlyServing;
            currentlyServing = null;
        }
        Appointment next = dequeue();
        if (next != null) {
            next.setStatus(Appointment.SERVING);
            currentlyServing = next;
        }
        return next;
    }

    
    
    public Appointment skipCurrent() {
        if (currentlyServing == null) {
            return null;
        }
        Appointment skipped = currentlyServing;
        skipped.setStatus(Appointment.SKIPPED);
        lastFinished = skipped;
        currentlyServing = null;
        return skipped;
    }

    
    
    public boolean cancel(String queueNumber) {
        int index = Searcher.linearSearchByQueueNumber(this, queueNumber);
        if (index == -1) {
            return false;
        }
        get(index).setStatus(Appointment.CANCELLED);
        return removeAt(index);
    }

    
    
    public int getPatientsAheadCount(String queueNumber) {
        return Searcher.linearSearchByQueueNumber(this, queueNumber);   
    }

    
    public int calculateEstimatedWaitTime(String queueNumber) {
        int ahead = getPatientsAheadCount(queueNumber);
        if (ahead == -1) {
            return -1;
        }
        int wait = ahead * averageServiceMinutes;
        if (currentlyServing != null) {
            wait = wait + averageServiceMinutes;
        }
        return wait;
    }

    
    public Appointment getCurrentlyServing() { return currentlyServing; }
    public Appointment getLastFinished()     { return lastFinished; }
    public int         getServedToday()      { return servedToday; }
}
