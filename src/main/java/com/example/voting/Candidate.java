package com.example.voting;
import jakarta.persistence.*;
@Entity @Table(name="candidates")
public class Candidate {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id;
    @ManyToOne(fetch=FetchType.EAGER,optional=false) @JoinColumn(name="election_id",nullable=false) Election election;
    @Column(nullable=false,length=100) String name;
    @Column(nullable=false,length=100) String groupName;
    protected Candidate() {}
    Candidate(Election election,String name,String groupName) {this.election=election;this.name=name;this.groupName=groupName;}
}
