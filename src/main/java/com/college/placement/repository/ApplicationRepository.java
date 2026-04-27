package com.college.placement.repository;

import com.college.placement.dto.CompanyPlacementCount;
import com.college.placement.entity.Application;
import com.college.placement.entity.Job;
import com.college.placement.entity.JobType;
import com.college.placement.entity.Student;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface ApplicationRepository extends JpaRepository<Application, Long> {
    boolean existsByStudentAndJob(Student student, Job job);
    List<Application> findByStudent(Student student);
    void deleteByStudent(Student student);
    long countByJob(Job job);

    @Query("SELECT COUNT(DISTINCT a.student) FROM Application a WHERE a.status = 'SELECTED'")
    long countPlacedStudents();

    @Query("SELECT COUNT(a) FROM Application a WHERE a.job.jobType = :jobType AND a.status = 'SELECTED'")
    long countByJobTypeAndStatus(@Param("jobType") JobType jobType);

    @Query("SELECT new com.college.placement.dto.CompanyPlacementCount(a.job.company.name, COUNT(a)) " +
           "FROM Application a WHERE a.status = 'SELECTED' " +
           "GROUP BY a.job.company.name ORDER BY COUNT(a) DESC")
    List<CompanyPlacementCount> findCompanyPlacements();

    @Query("SELECT a.status, COUNT(a) FROM Application a GROUP BY a.status")
    List<Object[]> countStatusDistribution();
}
