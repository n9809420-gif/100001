package com.example.taskmanager.controller;

import com.example.taskmanager.entity.Reminder;
import com.example.taskmanager.service.ReminderService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/reminder")
@CrossOrigin(origins = "*")
public class ReminderController {

    @Autowired
    private ReminderService reminderService;

    @GetMapping("/unread/{userId}")
    public ResponseEntity<Map<String, Object>> getUnreadReminders(@PathVariable Long userId) {
        Map<String, Object> response = new HashMap<>();
        List<Reminder> reminders = reminderService.getUnreadReminders(userId);
        response.put("success", true);
        response.put("reminders", reminders);
        response.put("count", reminders.size());
        return ResponseEntity.ok(response);
    }

    @PutMapping("/mark-read/{userId}")
    public ResponseEntity<Map<String, Object>> markRemindersAsRead(@PathVariable Long userId) {
        Map<String, Object> response = new HashMap<>();
        reminderService.markRemindersAsRead(userId);
        response.put("success", true);
        response.put("message", "所有提醒已标记为已读");
        return ResponseEntity.ok(response);
    }
    
    @GetMapping("/count/{userId}")
    public ResponseEntity<Map<String, Object>> getUnreadCount(@PathVariable Long userId) {
        Map<String, Object> response = new HashMap<>();
        int count = reminderService.getUnreadReminderCount(userId);
        response.put("success", true);
        response.put("count", count);
        return ResponseEntity.ok(response);
    }

    @GetMapping("/force-check/{userId}")
    public ResponseEntity<Map<String, Object>> forceCheckReminders(@PathVariable Long userId) {
        Map<String, Object> response = new HashMap<>();
        reminderService.checkRemindersForUser(userId);
        response.put("success", true);
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/clear/{taskId}")
    public ResponseEntity<Map<String, Object>> clearReminders(@PathVariable Long taskId) {
        Map<String, Object> response = new HashMap<>();
        reminderService.clearRemindersByTaskId(taskId);
        response.put("success", true);
        response.put("message", "已清空任务提醒");
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/clear-all/{userId}")
public ResponseEntity<Map<String, Object>> clearAllReminders(@PathVariable Long userId) {
    Map<String, Object> response = new HashMap<>();
    List<Reminder> reminders = reminderService.getUnreadReminders(userId);
    for (Reminder reminder : reminders) {
        reminderService.clearRemindersByTaskId(reminder.getTaskId());
    }
    response.put("success", true);
    response.put("message", "已清空所有提醒");
    return ResponseEntity.ok(response);
}
}