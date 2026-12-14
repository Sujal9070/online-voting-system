package com.example.voting;
import jakarta.persistence.*;
@Entity @Table(name="elections")
public class Election {
    public enum Status { DRAFT, OPEN, CLOSED }
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id;
    @Column(nullable=false,length=150) String title;
    @Column(nullable=false,length=1000) String description;
    @Enumerated(EnumType.STRING) @Column(nullable=false,length=12) Status status=Status.DRAFT;
    protected Election() {}
    public Long getId() {return id;}
    Election(String title,String description) { this.title=title; this.description=description; }
}
