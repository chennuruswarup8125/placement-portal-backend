package com.college.placement.repository;

import com.college.placement.entity.Student;
import com.college.placement.entity.User;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.stereotype.Repository;

import java.util.List;
import java.util.Optional;

@Repository
public interface StudentRepository extends JpaRepository<Student, Long> {
    Optional<Student> findByUser(User user);
    List<Student> findByBranch(String branch);
    List<Student> findByGraduationYear(Integer graduationYear);
    List<Student> findByBranchAndGraduationYear(String branch, Integer graduationYear);

    @org.springframework.data.jpa.repository.Query("SELECT s FROM Student s WHERE " +
            "(:branch IS NULL OR :branch = '' OR s.branch = :branch) AND " +
            "(:year IS NULL OR s.graduationYear = :year) AND " +
            "(:minCgpa IS NULL OR s.cgpa >= :minCgpa)")
    List<Student> findStudentsWithFilters(
            @org.springframework.data.repository.query.Param("branch") String branch,
            @org.springframework.data.repository.query.Param("year") Integer year,
            @org.springframework.data.repository.query.Param("minCgpa") Double minCgpa);
}
