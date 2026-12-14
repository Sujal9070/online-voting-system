package com.example.voting;
import static com.example.voting.ApiTypes.*;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.server.ResponseStatusException;
import org.springframework.http.HttpStatus;
import java.util.*;
@Service
public class VotingService {
    private final ElectionRepository elections; private final CandidateRepository candidates; private final VoteRepository votes; private final UserRepository users;
    VotingService(ElectionRepository elections,CandidateRepository candidates,VoteRepository votes,UserRepository users) {this.elections=elections;this.candidates=candidates;this.votes=votes;this.users=users;}
    private ResponseStatusException error(HttpStatus status,String message) {return new ResponseStatusException(status,message);}
    private Election find(Long id) {return elections.findById(id).orElseThrow(()->error(HttpStatus.NOT_FOUND,"Election not found"));}
    private Election lock(Long id) {return elections.lockById(id).orElseThrow(()->error(HttpStatus.NOT_FOUND,"Election not found"));}
    private void draft(Election e) {if(e.status!=Election.Status.DRAFT) throw error(HttpStatus.CONFLICT,"Only draft elections can be edited");}
    private CandidateView candidate(Candidate c) {return new CandidateView(c.id,c.name,c.groupName);}
    private ElectionView view(Election e,Long voterId) {return new ElectionView(e.id,e.title,e.description,e.status.name(),voterId!=null && votes.existsByElection_IdAndVoter_Id(e.id,voterId),candidates.findByElection_IdOrderByIdAsc(e.id).stream().map(this::candidate).toList());}
    @Transactional(readOnly=true) public List<ElectionView> list(UserAccount u) {
        boolean admin=u.role==UserAccount.Role.ADMIN;
        return elections.findAllByOrderByIdDesc().stream().filter(e->admin || e.status!=Election.Status.DRAFT).map(e->view(e,admin?null:u.id)).toList();
    }
    @Transactional public ElectionView create(NewElection r) {return view(elections.saveAndFlush(new Election(r.title().trim(),r.description().trim())),null);}
    @Transactional public CandidateView add(Long id,NewCandidate r) {Election e=lock(id);draft(e);return candidate(candidates.saveAndFlush(new Candidate(e,r.name().trim(),r.groupName().trim())));}
    @Transactional public void remove(Long id,Long candidateId) {
        Election e=lock(id);draft(e);
        Candidate c=candidates.findById(candidateId).orElseThrow(()->error(HttpStatus.NOT_FOUND,"Candidate not found"));
        if(!c.election.getId().equals(id)) throw error(HttpStatus.NOT_FOUND,"Candidate not found in this election");
        candidates.delete(c);
    }
    @Transactional public ElectionView open(Long id) {Election e=lock(id);draft(e);if(candidates.countByElection_Id(id)<2) throw error(HttpStatus.CONFLICT,"Add at least two candidates first");e.status=Election.Status.OPEN;return view(e,null);}
    @Transactional public ElectionView close(Long id) {Election e=lock(id);if(e.status!=Election.Status.OPEN) throw error(HttpStatus.CONFLICT,"Only open elections can be closed");e.status=Election.Status.CLOSED;return view(e,null);}
    @Transactional public Message vote(Long electionId,Long candidateId,UserAccount voter) {
        if(voter.role!=UserAccount.Role.VOTER) throw error(HttpStatus.FORBIDDEN,"Only voters may vote");
        Election e=lock(electionId);
        if(e.status!=Election.Status.OPEN) throw error(HttpStatus.CONFLICT,"Election is not open");
        if(votes.existsByElection_IdAndVoter_Id(electionId,voter.id)) throw error(HttpStatus.CONFLICT,"You have already voted in this election");
        Candidate c=candidates.findById(candidateId).orElseThrow(()->error(HttpStatus.NOT_FOUND,"Candidate not found"));
        if(!c.election.getId().equals(electionId)) throw error(HttpStatus.BAD_REQUEST,"Candidate is not in this election");
        votes.saveAndFlush(new Vote(e,users.getReferenceById(voter.id),c));return new Message("Vote submitted successfully");
    }
    @Transactional(readOnly=true) public Results results(Long id) {
        Election e=find(id);if(e.status!=Election.Status.CLOSED) throw error(HttpStatus.CONFLICT,"Results are available after the election closes");
        Map<Long,Long> tally=new HashMap<>();for(Object[] r:votes.tally(id)) tally.put((Long)r[0],((Number)r[1]).longValue());
        List<ResultRow> rows=candidates.findByElection_IdOrderByIdAsc(id).stream().map(c->new ResultRow(c.id,c.name,c.groupName,tally.getOrDefault(c.id,0L))).sorted(Comparator.comparingLong(ResultRow::votes).reversed().thenComparing(ResultRow::id)).toList();
        return new Results(id,e.title,rows.stream().mapToLong(ResultRow::votes).sum(),rows);
    }
    @Transactional(readOnly=true) public List<Account> voters() {return users.findAll().stream().filter(u->u.role==UserAccount.Role.VOTER).map(AuthService::view).toList();}
}
