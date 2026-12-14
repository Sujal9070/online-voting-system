package com.example.voting;
import org.springframework.data.jpa.repository.*;
import org.springframework.data.repository.query.Param;
import jakarta.persistence.LockModeType;
import java.util.Optional;
import java.util.List;
public interface ElectionRepository extends JpaRepository<Election,Long> {
    @Lock(LockModeType.PESSIMISTIC_WRITE) @Query("select e from Election e where e.id = :id")
    Optional<Election> lockById(@Param("id") Long id);
    List<Election> findAllByOrderByIdDesc();
}
