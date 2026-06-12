package com.example.taskmanager.controller;

import com.example.taskmanager.entity.Task;
import com.example.taskmanager.service.TaskService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.format.annotation.DateTimeFormat;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.time.LocalDate;
import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/task")
@CrossOrigin(origins = "*")
public class TaskController {

    @Autowired
    private TaskService taskService;

    @GetMapping("/parent/{userId}")
    public ResponseEntity<List<Task>> getParentTasks(@PathVariable Long userId) {
        return ResponseEntity.ok(taskService.getParentTasks(userId));
    }

    @GetMapping("/subtasks/{userId}/{parentId}")
    public ResponseEntity<List<Task>> getSubtasks(@PathVariable Long userId, @PathVariable Long parentId) {
        return ResponseEntity.ok(taskService.getSubtasks(userId, parentId));
    }

    @GetMapping("/all/{userId}")
    public ResponseEntity<List<Task>> getAllTasks(@PathVariable Long userId) {
        return ResponseEntity.ok(taskService.getAllTasks(userId));
    }

    @GetMapping("/{id}")
    public ResponseEntity<Task> getTaskById(@PathVariable Long id) {
        Task task = taskService.getTaskById(id);
        if (task != null) {
            return ResponseEntity.ok(task);
        }
        return ResponseEntity.notFound().build();
    }

    @PostMapping("/create")
    public ResponseEntity<Map<String, Object>> createTask(@RequestBody Map<String, Object> request) {
        Map<String, Object> response = new HashMap<>();
        
        Long userId = Long.parseLong(request.get("userId").toString());
        String name = (String) request.get("name");
        Long parentId = request.get("parentId") != null ? Long.parseLong(request.get("parentId").toString()) : null;
        
        Task task = taskService.createTask(userId, name, parentId);
        
        response.put("success", true);
        response.put("task", task);
        return ResponseEntity.ok(response);
    }

    @PutMapping("/update/{id}")
    public ResponseEntity<Map<String, Object>> updateTask(
            @PathVariable Long id,
            @RequestBody Map<String, Object> request) {
        
        Map<String, Object> response = new HashMap<>();
        
        String name = (String) request.get("name");
        String deadlineStr = (String) request.get("deadline");
        LocalDate deadline = deadlineStr != null && !deadlineStr.isEmpty() ? LocalDate.parse(deadlineStr) : null;
        Boolean isImportant = request.get("isImportant") != null ? (Boolean) request.get("isImportant") : null;
        Double estimatedHours = request.get("estimatedHours") != null ? Double.parseDouble(request.get("estimatedHours").toString()) : null;
        Integer remindDays = request.get("remindDays") != null ? Integer.parseInt(request.get("remindDays").toString()) : null;  // 新增这一行
        
        Task task = taskService.updateTask(id, name, deadline, isImportant, estimatedHours, remindDays);  // 加上 remindDays 参数
        
        if (task != null) {
            response.put("success", true);
            response.put("task", task);
        } else {
            response.put("success", false);
            response.put("message", "任务不存在");
        }
        
        return ResponseEntity.ok(response);
    }

    @DeleteMapping("/delete/{id}")
    public ResponseEntity<Map<String, Object>> deleteTask(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        
        taskService.deleteTask(id);
        response.put("success", true);
        response.put("message", "删除成功");
        
        return ResponseEntity.ok(response);
    }

    @GetMapping("/uncompleted/{userId}")
    public ResponseEntity<List<Task>> getUncompletedTasks(@PathVariable Long userId) {
        return ResponseEntity.ok(taskService.getUncompletedTasks(userId));
    }

    @PostMapping("/complete/{id}")
    public ResponseEntity<Map<String, Object>> completeTask(@PathVariable Long id) {
        Map<String, Object> response = new HashMap<>();
        
        taskService.completeTask(id);
        response.put("success", true);
        response.put("message", "任务已完成");
        
        return ResponseEntity.ok(response);
    }
}