package com.campustech.model;
import jakarta.persistence.*;
import java.time.LocalDateTime;
@Entity @Table(name="prestamos")
public class Loan {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @OneToOne(fetch=FetchType.EAGER,optional=false) @JoinColumn(unique=true) private Booking booking;
    @ManyToOne(fetch=FetchType.EAGER) private UserAccount deliveredBy;
    @ManyToOne(fetch=FetchType.EAGER) private UserAccount receivedBy;
    private LocalDateTime deliveredAt;
    private LocalDateTime returnedAt;
    @Enumerated(EnumType.STRING) @Column(nullable=false) private LoanStatus status=LoanStatus.EN_CURSO;
    @Column(length=700) private String notes;
    public Long getId(){return id;} public void setId(Long v){id=v;}
    public Booking getBooking(){return booking;} public void setBooking(Booking v){booking=v;}
    public UserAccount getDeliveredBy(){return deliveredBy;} public void setDeliveredBy(UserAccount v){deliveredBy=v;}
    public UserAccount getReceivedBy(){return receivedBy;} public void setReceivedBy(UserAccount v){receivedBy=v;}
    public LocalDateTime getDeliveredAt(){return deliveredAt;} public void setDeliveredAt(LocalDateTime v){deliveredAt=v;}
    public LocalDateTime getReturnedAt(){return returnedAt;} public void setReturnedAt(LocalDateTime v){returnedAt=v;}
    public LoanStatus getStatus(){return status;} public void setStatus(LoanStatus v){status=v;}
    public String getNotes(){return notes;} public void setNotes(String v){notes=v;}
}
