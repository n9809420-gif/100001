package com.example.taskmanager.controller;

import com.example.taskmanager.dto.ForgetPasswordRequest;
import com.example.taskmanager.dto.LoginRequest;
import com.example.taskmanager.dto.RegisterRequest;
import com.example.taskmanager.entity.User;
import com.example.taskmanager.service.UserService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/api/user")
@CrossOrigin(origins = "*")
public class UserController {

    @Autowired
    private UserService userService;

    @PostMapping("/login")
    public ResponseEntity<Map<String, Object>> login(@RequestBody LoginRequest request) {
        Map<String, Object> response = new HashMap<>();
        
        User user = userService.login(request.getUsername(), request.getPassword());
        if (user != null) {
            response.put("success", true);
            response.put("userId", user.getId());
            response.put("username", user.getUsername());
        } else {
            response.put("success", false);
            response.put("message", "用户名或密码不正确");
        }
        
        return ResponseEntity.ok(response);
    }

    @PostMapping("/register")
    public ResponseEntity<Map<String, Object>> register(@RequestBody RegisterRequest request) {
        Map<String, Object> response = new HashMap<>();
        
        if (!request.getPassword().equals(request.getConfirmPassword())) {
            response.put("success", false);
            response.put("message", "两次密码输入不一致");
            return ResponseEntity.ok(response);
        }
        
        if (!userService.validateUsername(request.getUsername())) {
            response.put("success", false);
            response.put("message", "用户名格式不正确：首位是字母，后面可为字母或数字，长度不超过8位");
            return ResponseEntity.ok(response);
        }
        
        if (!userService.validatePassword(request.getPassword())) {
            response.put("success", false);
            response.put("message", "密码格式不正确：首位是字母，后面可为字母、数字或符号，长度8位");
            return ResponseEntity.ok(response);
        }
        
        boolean success = userService.register(
                request.getUsername(),
                request.getPassword(),
                request.getQuestion1(),
                request.getAnswer1(),
                request.getQuestion2(),
                request.getAnswer2()
        );
        
        if (success) {
            response.put("success", true);
            response.put("message", "用户注册成功");
        } else {
            response.put("success", false);
            response.put("message", "用户名已存在");
        }
        
        return ResponseEntity.ok(response);
    }

    @PostMapping("/get-security-questions")
    public ResponseEntity<Map<String, Object>> getSecurityQuestions(@RequestBody Map<String, String> request) {
        Map<String, Object> response = new HashMap<>();
        
        String username = request.get("username");
        User user = userService.findByUsername(username);
        
        if (user != null) {
            response.put("success", true);
            response.put("question1", user.getQuestion1());
            response.put("question2", user.getQuestion2());
        } else {
            response.put("success", false);
            response.put("message", "用户名不存在");
        }
        
        return ResponseEntity.ok(response);
    }

    @PostMapping("/verify-security-answers")
    public ResponseEntity<Map<String, Object>> verifySecurityAnswers(@RequestBody ForgetPasswordRequest request) {
        Map<String, Object> response = new HashMap<>();
        
        boolean valid = userService.validateSecurityAnswers(
                request.getUsername(),
                request.getAnswer1(),
                request.getAnswer2()
        );
        
        if (valid) {
            response.put("success", true);
        } else {
            response.put("success", false);
            response.put("message", "问题答案不正确");
        }
        
        return ResponseEntity.ok(response);
    }

    @PostMapping("/reset-password")
    public ResponseEntity<Map<String, Object>> resetPassword(@RequestBody ForgetPasswordRequest request) {
        Map<String, Object> response = new HashMap<>();
        
        if (!request.getNewPassword().equals(request.getConfirmPassword())) {
            response.put("success", false);
            response.put("message", "两次密码输入不一致");
            return ResponseEntity.ok(response);
        }
        
        boolean success = userService.resetPassword(request.getUsername(), request.getNewPassword());
        
        if (success) {
            response.put("success", true);
            response.put("message", "新密码设定成功");
        } else {
            response.put("success", false);
            response.put("message", "密码格式不正确");
        }
        
        return ResponseEntity.ok(response);
    }
}