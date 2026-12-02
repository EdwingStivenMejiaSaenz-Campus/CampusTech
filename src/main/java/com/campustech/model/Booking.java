package com.campustech.model;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name="reservas")
public class Booking {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @ManyToOne(fetch=FetchType.EAGER,optional=false) private UserAccount requester;
    @ManyToOne(fetch=FetchType.EAGER,optional=false) private Resource resource;
    @Column(nullable=false) private LocalDateTime startAt;
    @Column(nullable=false) private LocalDateTime endAt;
    @Column(nullable=false,length=500) private String motive;
    @Enumerated(EnumType.STRING) @Column(nullable=false) private BookingStatus status=BookingStatus.PENDIENTE;
    private LocalDateTime createdAt=LocalDateTime.now();
    @ManyToOne(fetch=FetchType.EAGER) private UserAccount decidedBy;
    private LocalDateTime decidedAt;
    @Column(unique=true,length=70) private String qrToken;
    public Long getId(){return id;} public void setId(Long v){id=v;}
    public UserAccount getRequester(){return requester;} public void setRequester(UserAccount v){requester=v;}
    public Resource getResource(){return resource;} public void setResource(Resource v){resource=v;}
    public LocalDateTime getStartAt(){return startAt;} public void setStartAt(LocalDateTime v){startAt=v;}
    public LocalDateTime getEndAt(){return endAt;} public void setEndAt(LocalDateTime v){endAt=v;}
    public String getMotive(){return motive;} public void setMotive(String v){motive=v;}
    public BookingStatus getStatus(){return status;} public void setStatus(BookingStatus v){status=v;}
    public LocalDateTime getCreatedAt(){return createdAt;} public void setCreatedAt(LocalDateTime v){createdAt=v;}
    public UserAccount getDecidedBy(){return decidedBy;} public void setDecidedBy(UserAccount v){decidedBy=v;}
    public LocalDateTime getDecidedAt(){return decidedAt;} public void setDecidedAt(LocalDateTime v){decidedAt=v;}
    public String getQrToken(){return qrToken;} public void setQrToken(String v){qrToken=v;}
}
