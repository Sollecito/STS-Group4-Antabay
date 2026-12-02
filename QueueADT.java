
                         
                                                               
                                                                                         
                                                                                     
                                                                             
                                                                                         
 
public interface QueueADT {

    int         getSize();
    boolean     isEmpty();
    void        enqueue(Appointment a);    
    Appointment dequeue();                 
    Appointment peek();                    
    Appointment get(int index);            
    boolean     removeAt(int index);       
}
