package com.example.taskmanager.repository;

import com.example.taskmanager.entity.DailyTask;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;

import java.time.LocalDate;
import java.util.List;
import java.util.Optional;

@Repository
public interface DailyTaskRepository extends JpaRepository<DailyTask, Long> {
    Optional<DailyTask> findByTaskIdAndDate(Long taskId, LocalDate date);
    List<DailyTask> findByUserIdAndDate(Long userId, LocalDate date);
    List<DailyTask> findByUserIdAndDateBetween(Long userId, LocalDate startDate, LocalDate endDate);
    
    @Query("SELECT COALESCE(SUM(dt.hoursSpent), 0.0) FROM DailyTask dt WHERE dt.taskId = :taskId")
    Double sumHoursSpentByTaskId(@Param("taskId") Long taskId);
    
    @Query("SELECT COALESCE(SUM(dt.hoursSpent), 0.0) FROM DailyTask dt WHERE dt.taskId = :taskId AND dt.date <= :date")
    Double sumHoursSpentByTaskIdUpToDate(@Param("taskId") Long taskId, @Param("date") LocalDate date);
    
    @Query("SELECT COALESCE(SUM(dt.plannedHours), 0.0) FROM DailyTask dt WHERE dt.userId = :userId AND dt.date = :date")
    Double sumPlannedHoursByUserIdAndDate(@Param("userId") Long userId, @Param("date") LocalDate date);
}