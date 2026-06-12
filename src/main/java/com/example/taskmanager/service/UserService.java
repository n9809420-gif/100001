package com.example.taskmanager.service;

import com.example.taskmanager.entity.User;
import com.example.taskmanager.repository.UserRepository;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

@Service
public class UserService {

    @Autowired
    private UserRepository userRepository;

    public User login(String username, String password) {
        return userRepository.findByUsername(username)
                .filter(user -> user.getPassword().equals(password))
                .orElse(null);
    }

    public boolean register(String username, String password, String question1, String answer1, 
                           String question2, String answer2) {
        if (userRepository.existsByUsername(username)) {
            return false;
        }
        
        if (!validateUsername(username)) {
            return false;
        }
        
        if (!validatePassword(password)) {
            return false;
        }
        
        User user = new User();
        user.setUsername(username);
        user.setPassword(password);
        user.setQuestion1(question1);
        user.setAnswer1(answer1);
        user.setQuestion2(question2);
        user.setAnswer2(answer2);
        
        userRepository.save(user);
        return true;
    }

    public User findByUsername(String username) {
        return userRepository.findByUsername(username).orElse(null);
    }

    public boolean validateSecurityAnswers(String username, String answer1, String answer2) {
        User user = userRepository.findByUsername(username).orElse(null);
        if (user == null) {
            return false;
        }
        return user.getAnswer1().equals(answer1) && user.getAnswer2().equals(answer2);
    }

    public boolean resetPassword(String username, String newPassword) {
        User user = userRepository.findByUsername(username).orElse(null);
        if (user == null) {
            return false;
        }
        
        if (!validatePassword(newPassword)) {
            return false;
        }
        
        user.setPassword(newPassword);
        userRepository.save(user);
        return true;
    }

    public boolean validateUsername(String username) {
        if (username == null || username.isEmpty()) {
            return false;
        }
        if (username.length() > 8) {
            return false;
        }
        return username.matches("^[a-zA-Z][a-zA-Z0-9]*$");
    }

    public boolean validatePassword(String password) {
        if (password == null || password.length() != 8) {
            return false;
        }
        return password.matches("^[a-zA-Z][a-zA-Z0-9!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>/?]*$");
    }
}