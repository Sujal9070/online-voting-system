package com.example.voting;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import java.util.List;
public interface VoteRepository extends JpaRepository<Vote,Long> {
    boolean existsByElection_IdAndVoter_Id(Long electionId,Long voterId);
    @Query("select v.candidate.id, count(v) from Vote v where v.election.id = :id group by v.candidate.id")
    List<Object[]> tally(@Param("id") Long electionId);
}
