package com.campustech.model;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name="registro_actividades")
public class ActivityLog {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.EAGER) private UserAccount actor;
    private LocalDateTime occurredAt=LocalDateTime.now();
    @Column(nullable=false,length=60) private String action;
    @Column(nullable=false,length=50) private String entityType;
    private Long entityId;
    @Column(length=300) private String details;
    public Long getId(){return id;} public void setId(Long v){id=v;}
    public UserAccount getActor(){return actor;} public void setActor(UserAccount v){actor=v;}
    public LocalDateTime getOccurredAt(){return occurredAt;} public void setOccurredAt(LocalDateTime v){occurredAt=v;}
    public String getAction(){return action;} public void setAction(String v){action=v;}
    public String getEntityType(){return entityType;} public void setEntityType(String v){entityType=v;}
    public Long getEntityId(){return entityId;} public void setEntityId(Long v){entityId=v;}
    public String getDetails(){return details;} public void setDetails(String v){details=v;}
}
