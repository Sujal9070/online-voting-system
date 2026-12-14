package com.example.voting;
import static com.example.voting.ApiTypes.*;
import jakarta.validation.Valid;
import org.springframework.web.bind.annotation.*;
import org.springframework.security.core.annotation.AuthenticationPrincipal;
import org.springframework.security.oauth2.jwt.Jwt;
import org.springframework.http.HttpStatus;
import java.util.List;
@RestController @RequestMapping("/api/elections")
public class ElectionController {
    private final VotingService service; private final AuthService auth;
    ElectionController(VotingService service,AuthService auth) {this.service=service;this.auth=auth;}
    @GetMapping List<ElectionView> list(@AuthenticationPrincipal Jwt jwt) {return service.list(auth.current(jwt));}
    @PostMapping("/{id}/vote") @ResponseStatus(HttpStatus.CREATED) Message vote(@PathVariable Long id,@Valid @RequestBody CastVote r,@AuthenticationPrincipal Jwt jwt) {return service.vote(id,r.candidateId(),auth.current(jwt));}
    @GetMapping("/{id}/results") Results results(@PathVariable Long id) {return service.results(id);}
}
