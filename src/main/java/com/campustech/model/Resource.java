package com.campustech.model;
import jakarta.persistence.*;
@Entity @Table(name="recursos")
public class Resource {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) private Long id;
    @Column(nullable=false,unique=true,length=40) private String code;
    @Column(nullable=false,length=140) private String name;
    @Column(length=1200) private String description;
    @Enumerated(EnumType.STRING) @Column(nullable=false) private ResourceType type=ResourceType.EQUIPO;
    @Enumerated(EnumType.STRING) @Column(nullable=false) private ResourceStatus status=ResourceStatus.DISPONIBLE;
    @Column(length=150) private String location;
    @ManyToOne(fetch=FetchType.EAGER) @JoinColumn(name="categoria_id",nullable=false) private Category category;
    @ManyToOne(fetch=FetchType.EAGER) @JoinColumn(name="encargado_id") private UserAccount manager;
    public Long getId(){return id;} public void setId(Long v){id=v;}
    public String getCode(){return code;} public void setCode(String v){code=v;}
    public String getName(){return name;} public void setName(String v){name=v;}
    public String getDescription(){return description;} public void setDescription(String v){description=v;}
    public ResourceType getType(){return type;} public void setType(ResourceType v){type=v;}
    public ResourceStatus getStatus(){return status;} public void setStatus(ResourceStatus v){status=v;}
    public String getLocation(){return location;} public void setLocation(String v){location=v;}
    public Category getCategory(){return category;} public void setCategory(Category v){category=v;}
    public UserAccount getManager(){return manager;} public void setManager(UserAccount v){manager=v;}
}
