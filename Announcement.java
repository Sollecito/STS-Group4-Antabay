import java.time.LocalDate;


                                                 
                                                               
                                           
                                                                                
                                                                               
                                                              
  
                                                             
 
public class Announcement {

    
    private int          id;
    private String       title;
    private String       content;
    private LocalDate    datePosted;
    private Announcement next;         

    
    public Announcement(int id, String title, String content) {
        this.id         = id;
        this.title      = title;
        this.content    = content;
        this.datePosted = LocalDate.now();
        this.next       = null;        
    }

    
    public int          getId()         { return id; }
    public String       getTitle()      { return title; }
    public String       getContent()    { return content; }
    public LocalDate    getDatePosted() { return datePosted; }
    public Announcement getNext()       { return next; }
    public void setNext(Announcement next) { this.next = next; }

    
    public String toString() {
        return "[" + datePosted + "] " + title + " - " + content;
    }
}
