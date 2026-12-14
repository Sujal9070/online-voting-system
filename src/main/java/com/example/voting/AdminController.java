package com.example.voting;
import static com.example.voting.ApiTypes.*;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.http.HttpStatus;
import java.util.List;
@RestController @RequestMapping("/api/admin")
public class AdminController {
    private final VotingService service;
    AdminController(VotingService service) {this.service=service;}
    @GetMapping("/voters") List<Account> voters() {return service.voters();}
    @PostMapping("/elections") @ResponseStatus(HttpStatus.CREATED) ElectionView create(@Valid @RequestBody NewElection r) {return service.create(r);}
    @PostMapping("/elections/{id}/candidates") @ResponseStatus(HttpStatus.CREATED) CandidateView add(@PathVariable Long id,@Valid @RequestBody NewCandidate r) {return service.add(id,r);}
    @DeleteMapping("/elections/{id}/candidates/{candidateId}") @ResponseStatus(HttpStatus.NO_CONTENT) void remove(@PathVariable Long id,@PathVariable Long candidateId) {service.remove(id,candidateId);}
    @PostMapping("/elections/{id}/open") ElectionView open(@PathVariable Long id) {return service.open(id);}
    @PostMapping("/elections/{id}/close") ElectionView close(@PathVariable Long id) {return service.close(id);}
}
