package ir.ac.sharif.selab.repository;

import ir.ac.sharif.selab.domain.Course;
import ir.ac.sharif.selab.domain.CourseStatus;
import org.springframework.data.jpa.repository.JpaRepository;

import java.util.List;

public interface CourseRepository extends JpaRepository<Course, Long> {

    List<Course> findByStatusOrderByCodeAsc(CourseStatus status);

    List<Course> findByInstructorIdOrderByCodeAsc(Long instructorId);

    boolean existsByCode(String code);
}
