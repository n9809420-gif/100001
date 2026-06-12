package com.example.taskmanager.service;

import com.example.taskmanager.entity.Reminder;
import com.example.taskmanager.entity.Task;
import com.example.taskmanager.repository.ReminderRepository;
import com.example.taskmanager.repository.TaskRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.scheduling.annotation.EnableScheduling;
import org.springframework.scheduling.annotation.Scheduled;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
@EnableScheduling
public class ReminderService {

    @Autowired
    private TaskRepository taskRepository;

    @Autowired
    private ReminderRepository reminderRepository;

    @Scheduled(cron = "0 0 0 * * *")
    @Transactional
    public void generateDailyReminders() {
        LocalDate today = LocalDate.now();
        System.out.println("【定时任务】开始检查 " + today + " 的提醒");
        
        List<Task> allTasks = taskRepository.findAll();
        
        for (Task task : allTasks) {
            if (task.getCompleted()) continue;
            if (task.getDeadline() == null) continue;
            if (task.getRemindDays() == null || task.getRemindDays() <= 0) continue;
            
            LocalDate startRemindDate = task.getDeadline().minusDays(task.getRemindDays());
            
            if (!today.isBefore(startRemindDate) && !today.isAfter(task.getDeadline())) {
                // 修复：使用 Repository 方法直接查询，而不是先查所有再过滤
                boolean exists = reminderRepository.existsByTaskIdAndRemindDate(task.getId(), today);
                if (!exists) {
                    saveReminderForTask(task, today);
                    long daysLeft = java.time.temporal.ChronoUnit.DAYS.between(today, task.getDeadline());
                    System.out.println("【提醒】任务 \"" + task.getName() + 
                        "\" 距离截止日期还有 " + daysLeft + " 天");
                }
            }
        }
    }

    private void saveReminderForTask(Task task, LocalDate remindDate) {
        Reminder reminder = new Reminder();
        reminder.setUserId(task.getUserId());
        reminder.setTaskId(task.getId());
        reminder.setTaskName(task.getName());
        reminder.setRemindDate(remindDate);
        reminder.setDeadline(task.getDeadline());
        reminder.setRemindDays(task.getRemindDays());
        reminder.setIsRead(false);
        reminderRepository.save(reminder);
    }

    public List<Reminder> getUnreadReminders(Long userId) {
        return reminderRepository.findByUserIdAndIsReadFalse(userId);
    }

    @Transactional
    public void markRemindersAsRead(Long userId) {
        reminderRepository.markAllAsReadByUserId(userId);
    }

    public int getUnreadReminderCount(Long userId) {
        return reminderRepository.findByUserIdAndIsReadFalse(userId).size();
    }

    @Transactional
    public void checkRemindersForUser(Long userId) {
        LocalDate today = LocalDate.now();
        List<Task> tasks = taskRepository.findByUserId(userId);
        
        for (Task task : tasks) {
            if (task.getCompleted()) continue;
            if (task.getDeadline() == null) continue;
            if (task.getRemindDays() == null || task.getRemindDays() <= 0) continue;
            
            LocalDate startRemindDate = task.getDeadline().minusDays(task.getRemindDays());
            
            if (!today.isBefore(startRemindDate) && !today.isAfter(task.getDeadline())) {
                // 修复：使用 Repository 方法直接查询
                boolean exists = reminderRepository.existsByTaskIdAndRemindDate(task.getId(), today);
                if (!exists) {
                    saveReminderForTask(task, today);
                    System.out.println("✅ 已创建提醒: " + task.getName());
                }
            }
        }
    }

    @Transactional
    public void clearRemindersByTaskId(Long taskId) {
        reminderRepository.deleteByTaskId(taskId);
    }
}