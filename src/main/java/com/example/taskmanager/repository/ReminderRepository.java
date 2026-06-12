package com.example.taskmanager.repository;

import com.example.taskmanager.entity.Reminder;
import org.springframework.data.jpa.repository.JpaRepository;
import org.springframework.data.jpa.repository.Modifying;
import org.springframework.data.jpa.repository.Query;
import org.springframework.data.repository.query.Param;
import org.springframework.stereotype.Repository;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Repository
public interface ReminderRepository extends JpaRepository<Reminder, Long> {
    
    List<Reminder> findByUserIdAndIsReadFalse(Long userId);
    
    List<Reminder> findByUserId(Long userId);
    
    // 新增：检查指定任务的指定日期是否已有提醒
    boolean existsByTaskIdAndRemindDate(Long taskId, LocalDate remindDate);
    
    @Query("SELECT DISTINCT r.taskId FROM Reminder r WHERE r.userId = :userId AND r.isRead = false")
    List<Long> findUnreadTaskIdsByUserId(@Param("userId") Long userId);
    
    @Modifying
    @Transactional
    @Query("UPDATE Reminder r SET r.isRead = true WHERE r.userId = :userId")
    void markAllAsReadByUserId(@Param("userId") Long userId);
    
    @Modifying
    @Transactional
    @Query("DELETE FROM Reminder r WHERE r.userId = :userId AND r.isRead = true")
    void deleteReadRemindersByUserId(@Param("userId") Long userId);

    @Modifying
    @Transactional
    @Query("DELETE FROM Reminder r WHERE r.taskId = :taskId")
    void deleteByTaskId(@Param("taskId") Long taskId);
}