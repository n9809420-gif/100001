package com.example.taskmanager.service;

import com.example.taskmanager.entity.DailyTask;
import com.example.taskmanager.repository.DailyTaskRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDate;
import java.util.List;

@Service
public class DailyTaskService {

    @Autowired
    private DailyTaskRepository dailyTaskRepository;

    public DailyTask getDailyTask(Long taskId, LocalDate date) {
        return dailyTaskRepository.findByTaskIdAndDate(taskId, date).orElse(null);
    }

    public List<DailyTask> getDailyTasks(Long userId, LocalDate date) {
        return dailyTaskRepository.findByUserIdAndDate(userId, date);
    }

    public DailyTask saveDailyTask(Long taskId, Long userId, LocalDate date, Double hoursSpent, Double plannedHours) {
        DailyTask dailyTask = dailyTaskRepository.findByTaskIdAndDate(taskId, date)
                .orElse(new DailyTask());
        
        dailyTask.setTaskId(taskId);
        dailyTask.setUserId(userId);
        dailyTask.setDate(date);
        
        if (hoursSpent != null) {
            dailyTask.setHoursSpent(hoursSpent);
        }
        if (plannedHours != null) {
            dailyTask.setPlannedHours(plannedHours);
        }
        
        return dailyTaskRepository.save(dailyTask);
    }

    public Double getTotalHoursSpent(Long taskId) {
        return dailyTaskRepository.sumHoursSpentByTaskId(taskId);
    }

    public Double getTotalHoursSpentUpToDate(Long taskId, LocalDate date) {
        return dailyTaskRepository.sumHoursSpentByTaskIdUpToDate(taskId, date);
    }

    public Double getTotalPlannedHours(Long userId, LocalDate date) {
        return dailyTaskRepository.sumPlannedHoursByUserIdAndDate(userId, date);
    }

    public List<DailyTask> getDailyTasksBetween(Long userId, LocalDate startDate, LocalDate endDate) {
        return dailyTaskRepository.findByUserIdAndDateBetween(userId, startDate, endDate);
    }
}