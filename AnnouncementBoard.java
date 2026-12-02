
                                           
                                                               
                                                  
                                                                                
                                                                              
                                                                                                    
 
public class AnnouncementBoard {

    
    private Announcement head   = null;   
    private int          size   = 0;
    private int          nextId = 1;

    public int getSize() { return size; }

    
    
    public void post(String title, String content) {
        Announcement a = new Announcement(nextId++, title, content);
        a.setNext(head);
        head = a;
        size++;
    }

    
    
    public Announcement get(int index) {
        if (index < 0 || index >= size) {
            return null;
        }
        Announcement current = head;
        for (int i = 0; i < index; i++) {
            current = current.getNext();
        }
        return current;
    }

    
    
    
    public boolean deleteAt(int index) {
        if (index < 0 || index >= size) {
            return false;
        }
        if (index == 0) {
            head = head.getNext();
        } else {
            Announcement before = get(index - 1);
            before.setNext(before.getNext().getNext());
        }
        size--;
        return true;
    }
}
