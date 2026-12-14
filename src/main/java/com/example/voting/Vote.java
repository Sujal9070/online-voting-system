package com.example.voting;
import jakarta.persistence.*;
@Entity @Table(name="votes",uniqueConstraints=@UniqueConstraint(name="uk_vote_once",columnNames={"election_id","voter_id"}))
public class Vote {
    @Id @GeneratedValue(strategy=GenerationType.IDENTITY) Long id;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="election_id",nullable=false) Election election;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="voter_id",nullable=false) UserAccount voter;
    @ManyToOne(fetch=FetchType.LAZY,optional=false) @JoinColumn(name="candidate_id",nullable=false) Candidate candidate;
    protected Vote() {}
    Vote(Election election,UserAccount voter,Candidate candidate) {this.election=election;this.voter=voter;this.candidate=candidate;}
}
