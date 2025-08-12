package entity;

import java.time.LocalDateTime;
import java.util.Date;
import javax.persistence.*;

@Entity
@Table(name = "invoice")
public class Invoice {

    @Id
    @GeneratedValue(strategy = GenerationType.IDENTITY)
    private Integer id;

    @Column(nullable = false)
    private Integer total;

    /*
    product details are stored as a json     
    eg:- 
    
    [
  {
    "product": "Laptop",
    "quantity": 2,
    "price": 1200
  },
  {
    "product": "Mouse",
    "quantity": 5,
    "price": 30
  }
]
     */
    @Column(nullable = false, columnDefinition = "json")
    private String items;

    @Column(name = "created_at", nullable = false)
    private Date createdAt;

    @OneToOne
    @JoinColumn(name = "user_id")
    private User user;
    
    // Constructors
    public Invoice() {
    }

    public Invoice(Integer total, String items, Date createdAt) {
        this.total = total;
        this.items = items;
        this.createdAt = createdAt;
    }

    public Invoice(Integer id, Integer total, String items, Date createdAt, User user) {
        this.id = id;
        this.total = total;
        this.items = items;
        this.createdAt = createdAt;
        this.user = user;
    }
        
    // Getters and setters
    public Integer getId() {
        return id;
    }

    public void setId(Integer id) {
        this.id = id;
    }

    public Integer getTotal() {
        return total;
    }

    public void setTotal(Integer total) {
        this.total = total;
    }

    public String getItems() {
        return items;
    }

    public void setItems(String items) {
        this.items = items;
    }

    public Date getCreatedAt() {
        return createdAt;
    }

    public void setCreatedAt(Date createdAt) {
        this.createdAt = createdAt;
    }

    public User getUser() {
        return user;
    }

    public void setUser(User user) {
        this.user = user;
    }        
}
