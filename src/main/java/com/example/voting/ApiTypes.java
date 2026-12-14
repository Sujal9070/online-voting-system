package com.example.voting;
import jakarta.validation.constraints.*;
import java.util.List;
public final class ApiTypes {
    private ApiTypes() {}
    public record Register(@NotBlank @Size(max=100) String name,@NotBlank @Email @Size(max=254) String email,@NotBlank @Size(min=8,max=72) String password) {}
    public record Login(@NotBlank @Email @Size(max=254) String email,@NotBlank @Size(max=72) String password) {}
    public record Account(Long id,String name,String email,String role) {}
    public record Session(String token,Account account) {}
    public record NewElection(@NotBlank @Size(max=150) String title,@NotNull @Size(max=1000) String description) {}
    public record NewCandidate(@NotBlank @Size(max=100) String name,@NotBlank @Size(max=100) String groupName) {}
    public record CandidateView(Long id,String name,String groupName) {}
    public record ElectionView(Long id,String title,String description,String status,boolean voted,List<CandidateView> candidates) {}
    public record CastVote(@NotNull @Positive Long candidateId) {}
    public record ResultRow(Long id,String name,String groupName,long votes) {}
    public record Results(Long electionId,String title,long totalVotes,List<ResultRow> candidates) {}
    public record Message(String message) {}
}
