package com.example.taskmanager.service;

import com.example.taskmanager.entity.Task;
import com.example.taskmanager.entity.Reminder;
import com.example.taskmanager.repository.TaskRepository;
import com.example.taskmanager.repository.ReminderRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import java.time.LocalDate;
import java.util.List;

@Service
public class TaskService {

    @Autowired
    private TaskRepository taskRepository;
    
    @Autowired
    private ReminderRepository reminderRepository;

    public List<Task> getParentTasks(Long userId) {
        return taskRepository.findByUserIdAndParentIdIsNull(userId);
    }

    public List<Task> getSubtasks(Long userId, Long parentId) {
        return taskRepository.findByUserIdAndParentId(userId, parentId);
    }

    public List<Task> getAllTasks(Long userId) {
        return taskRepository.findByUserId(userId);
    }

    public Task getTaskById(Long id) {
        return taskRepository.findById(id).orElse(null);
    }

    @Transactional
    public Task createTask(Long userId, String name, Long parentId) {
        Task task = new Task();
        task.setUserId(userId);
        task.setName(name);
        task.setParentId(parentId);
        task.setCompleted(false);
        task.setEstimatedHours(0.0);
        task.setIsImportant(false);
        
        Task savedTask = taskRepository.save(task);
        
        if (parentId != null) {
            updateParentTask(parentId);
        }
        
        return savedTask;
    }

    @Transactional
public Task updateTask(Long id, String name, LocalDate deadline, Boolean isImportant, Double estimatedHours, Integer remindDays) {
    Task task = taskRepository.findById(id).orElse(null);
    if (task == null) {
        return null;
    }
    
    // 记录修改前的值
    LocalDate oldDeadline = task.getDeadline();
    Integer oldRemindDays = task.getRemindDays();
    
    if (name != null) {
        task.setName(name);
    }
    if (deadline != null) {
        task.setDeadline(deadline);
    }
    if (isImportant != null) {
        task.setIsImportant(isImportant);
    }
    if (estimatedHours != null) {
        task.setEstimatedHours(estimatedHours);
    }
    if (remindDays != null) {
        task.setRemindDays(remindDays);
    }
    
    Task savedTask = taskRepository.save(task);
    
    // 判断截止日期或提醒天数是否发生变化
    boolean deadlineChanged = (oldDeadline != null && deadline != null && !oldDeadline.equals(deadline)) ||
                            (oldDeadline == null && deadline != null) ||
                            (oldDeadline != null && deadline == null);
    boolean remindDaysChanged = (oldRemindDays != null && remindDays != null && !oldRemindDays.equals(remindDays)) ||
                                (oldRemindDays == null && remindDays != null) ||
                                (oldRemindDays != null && remindDays == null);
    
    // 如果提醒相关的信息发生变化，重新生成提醒
    if (deadlineChanged || remindDaysChanged) {
        regenerateRemindersForTask(task);
        System.out.println("【提醒】任务 \"" + task.getName() + "\" 的截止日期或提醒天数已修改，已重新生成提醒");
    }
    
    if (task.getParentId() != null) {
        updateParentTask(task.getParentId());
    }
    
    return savedTask;
}

/**
 * 重新生成任务的提醒（先删除旧的，再生成今天的提醒）
 */
private void regenerateRemindersForTask(Task task) {
    // 1. 删除该任务的所有旧提醒
    reminderRepository.deleteByTaskId(task.getId());
    
    // 2. 只生成今天的提醒（如果今天在提醒范围内）
    generateTodayReminderForTask(task);
}

/**
 * 只为今天生成提醒（如果今天在提醒范围内）
 */
private void generateTodayReminderForTask(Task task) {
    if (task.getCompleted()) return;
    if (task.getDeadline() == null) return;
    if (task.getRemindDays() == null || task.getRemindDays() <= 0) return;
    
    LocalDate today = LocalDate.now();
    LocalDate startRemindDate = task.getDeadline().minusDays(task.getRemindDays());
    LocalDate endRemindDate = task.getDeadline();
    
    // 检查今天是否在提醒范围内
    if (!today.isBefore(startRemindDate) && !today.isAfter(endRemindDate)) {
        saveReminderForTask(task, today);
        long daysLeft = java.time.temporal.ChronoUnit.DAYS.between(today, task.getDeadline());
        System.out.println("【提醒】为任务 \"" + task.getName() + "\" 生成今日提醒，距离截止日期还有 " + daysLeft + " 天");
    }
}

/**
 * 保存提醒
 */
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

    @Transactional
    public void deleteTask(Long id) {
        Task task = taskRepository.findById(id).orElse(null);
        if (task == null) {
            return;
        }
        
        Long parentId = task.getParentId();
        
        // 先删除该任务的所有提醒
        reminderRepository.deleteByTaskId(id);
        
        // 递归删除子任务
        List<Task> subtasks = taskRepository.findByUserIdAndParentId(task.getUserId(), id);
        for (Task subtask : subtasks) {
            deleteTask(subtask.getId());
        }
        
        taskRepository.delete(task);
        
        if (parentId != null) {
            updateParentTask(parentId);
        }
    }

    private void updateParentTask(Long parentId) {
        LocalDate maxDeadline = taskRepository.findMaxDeadlineByParentId(parentId);
        Double totalHours = taskRepository.sumEstimatedHoursByParentId(parentId);
        
        Task parent = taskRepository.findById(parentId).orElse(null);
        if (parent != null) {
            parent.setDeadline(maxDeadline);
            parent.setEstimatedHours(totalHours);
            taskRepository.save(parent);
        }
    }

    public List<Task> getUncompletedTasks(Long userId) {
        return taskRepository.findByUserIdAndCompletedFalse(userId);
    }

    @Transactional
    public void completeTask(Long id) {
        Task task = taskRepository.findById(id).orElse(null);
        if (task != null) {
            task.setCompleted(true);
            taskRepository.save(task);
            
            // 任务完成后，删除该任务的所有提醒
            reminderRepository.deleteByTaskId(id);
            System.out.println("【提醒】任务 \"" + task.getName() + "\" 已完成，已删除相关提醒");
        }
    }
}