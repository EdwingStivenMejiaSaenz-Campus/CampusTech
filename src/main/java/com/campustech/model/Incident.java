package com.campustech.model;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name="novedades")
public class Incident {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.EAGER,optional=false) private Resource resource;
    @ManyToOne(fetch=FetchType.EAGER) private Loan loan;
    @ManyToOne(fetch=FetchType.EAGER,optional=false) private UserAccount registeredBy;
    @Column(nullable=false) private LocalDateTime occurredAt=LocalDateTime.now();
    @Column(nullable=false,length=40) private String type;
    @Column(nullable=false,length=700) private String description;
    public Long getId(){return id;} public void setId(Long v){id=v;}
    public Resource getResource(){return resource;} public void setResource(Resource v){resource=v;}
    public Loan getLoan(){return loan;} public void setLoan(Loan v){loan=v;}
    public UserAccount getRegisteredBy(){return registeredBy;} public void setRegisteredBy(UserAccount v){registeredBy=v;}
    public LocalDateTime getOccurredAt(){return occurredAt;} public void setOccurredAt(LocalDateTime v){occurredAt=v;}
    public String getType(){return type;} public void setType(String v){type=v;}
    public String getDescription(){return description;} public void setDescription(String v){description=v;}
}
