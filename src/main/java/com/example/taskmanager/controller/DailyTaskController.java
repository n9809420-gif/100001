package com.example.taskmanager.controller;

import com.example.taskmanager.entity.DailyTask;
import com.example.taskmanager.service.DailyTaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/daily-task")
@CrossOrigin(origins = "*")
public class DailyTaskController {

    @Autowired
    private DailyTaskService dailyTaskService;

    @GetMapping("/{taskId}/{date}")
    public ResponseEntity<DailyTask> getDailyTask(
            @PathVariable Long taskId,
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        DailyTask dailyTask = dailyTaskService.getDailyTask(taskId, date);
        if (dailyTask != null) {
            return ResponseEntity.ok(dailyTask);
        }
        return ResponseEntity.notFound().build();
    }

    @GetMapping("/user/{userId}/{date}")
    public ResponseEntity<List<DailyTask>> getDailyTasksByUser(
            @PathVariable Long userId,
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        return ResponseEntity.ok(dailyTaskService.getDailyTasks(userId, date));
    }

    @PostMapping("/save")
    public ResponseEntity<Map<String, Object>> saveDailyTask(@RequestBody Map<String, Object> request) {
        Map<String, Object> response = new HashMap<>();
        
        Long taskId = Long.parseLong(request.get("taskId").toString());
        Long userId = Long.parseLong(request.get("userId").toString());
        String dateStr = (String) request.get("date");
        LocalDate date = LocalDate.parse(dateStr);
        
        Double hoursSpent = request.get("hoursSpent") != null ? Double.parseDouble(request.get("hoursSpent").toString()) : null;
        Double plannedHours = request.get("plannedHours") != null ? Double.parseDouble(request.get("plannedHours").toString()) : null;
        
        DailyTask dailyTask = dailyTaskService.saveDailyTask(taskId, userId, date, hoursSpent, plannedHours);
        
        response.put("success", true);
        response.put("dailyTask", dailyTask);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/hours-spent/{taskId}")
    public ResponseEntity<Map<String, Object>> getTotalHoursSpent(@PathVariable Long taskId) {
        Map<String, Object> response = new HashMap<>();
        response.put("hoursSpent", dailyTaskService.getTotalHoursSpent(taskId));
        return ResponseEntity.ok(response);
    }

    @GetMapping("/hours-spent/{taskId}/{date}")
    public ResponseEntity<Map<String, Object>> getTotalHoursSpentUpToDate(
            @PathVariable Long taskId,
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        Map<String, Object> response = new HashMap<>();
        response.put("hoursSpent", dailyTaskService.getTotalHoursSpentUpToDate(taskId, date));
        return ResponseEntity.ok(response);
    }

    @GetMapping("/planned-hours/{userId}/{date}")
    public ResponseEntity<Map<String, Object>> getTotalPlannedHours(
            @PathVariable Long userId,
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate date) {
        Map<String, Object> response = new HashMap<>();
        response.put("totalPlannedHours", dailyTaskService.getTotalPlannedHours(userId, date));
        return ResponseEntity.ok(response);
    }

    @GetMapping("/calendar/{userId}/{startDate}/{endDate}")
    public ResponseEntity<List<DailyTask>> getCalendarData(
            @PathVariable Long userId,
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate startDate,
            @PathVariable @DateTimeFormat(iso = DateTimeFormat.ISO.DATE) LocalDate endDate) {
        return ResponseEntity.ok(dailyTaskService.getDailyTasksBetween(userId, startDate, endDate));
    }
}