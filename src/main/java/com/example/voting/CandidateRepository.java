package com.example.voting;
import org.springframework.data.jpa.repository.JpaRepository;
import java.util.List;
public interface CandidateRepository extends JpaRepository<Candidate,Long> {
    List<Candidate> findByElection_IdOrderByIdAsc(Long electionId);
    long countByElection_Id(Long electionId);
}
