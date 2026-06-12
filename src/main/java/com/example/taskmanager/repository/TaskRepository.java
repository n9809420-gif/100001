package com.example.taskmanager.repository;

import com.example.taskmanager.entity.Task;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.util.List;

@Repository
public interface TaskRepository extends JpaRepository<Task, Long> {
    List<Task> findByUserIdAndParentIdIsNull(Long userId);
    List<Task> findByUserIdAndParentId(Long userId, Long parentId);
    List<Task> findByUserId(Long userId);
    List<Task> findByUserIdAndCompletedFalse(Long userId);
    
    @Query("SELECT t FROM Task t WHERE t.userId = :userId AND t.parentId IS NOT NULL")
    List<Task> findAllSubtasks(@Param("userId") Long userId);
    
    @Query("SELECT COALESCE(MAX(t.deadline), NULL) FROM Task t WHERE t.parentId = :parentId")
    java.time.LocalDate findMaxDeadlineByParentId(@Param("parentId") Long parentId);
    
    @Query("SELECT COALESCE(SUM(t.estimatedHours), 0.0) FROM Task t WHERE t.parentId = :parentId")
    Double sumEstimatedHoursByParentId(@Param("parentId") Long parentId);
}