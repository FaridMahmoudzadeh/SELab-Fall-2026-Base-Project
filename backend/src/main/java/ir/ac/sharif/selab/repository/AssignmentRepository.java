package ir.ac.sharif.selab.repository;

import ir.ac.sharif.selab.domain.Assignment;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface AssignmentRepository extends JpaRepository<Assignment, Long> {

    List<Assignment> findByCourseIdOrderByDueAtAsc(Long courseId);

    long countByCourseId(Long courseId);
}
