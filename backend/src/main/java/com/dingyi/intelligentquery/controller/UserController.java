package com.dingyi.intelligentquery.controller;

import com.dingyi.intelligentquery.entity.User;
import com.dingyi.intelligentquery.service.AuthService;
import com.dingyi.intelligentquery.service.HospitalService;
import com.dingyi.intelligentquery.repository.UserRepository;
import jakarta.servlet.http.HttpServletRequest;
import org.springframework.http.ResponseEntity;
import org.springframework.web.bind.annotation.*;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/auth")
@CrossOrigin(origins = "*")
public class UserController {
    private final AuthService authService;
    private final HospitalService hospitalService;
    private final UserRepository userRepository;

    public UserController(AuthService authService, HospitalService hospitalService, UserRepository userRepository) {
        this.authService = authService;
        this.hospitalService = hospitalService;
        this.userRepository = userRepository;
    }

    @PostMapping("/login")
    public ResponseEntity<?> login(@RequestBody Map<String, String> credentials, HttpServletRequest request) {
        String username = credentials.get("username");
        String password = credentials.get("password");
        
        return authService.login(username, password)
                .<ResponseEntity<?>>map(user -> {
                    hospitalService.logOperation(username, "登录", "用户认证", "用户登录成功", request.getRemoteAddr());
                    return ResponseEntity.ok(user);
                })
                .orElseGet(() -> ResponseEntity.status(401).body(Map.of("message", "用户名或密码错误")));
    }

    @GetMapping("/users")
    public List<User> getUsers() {
        return userRepository.findAll();
    }

    @PostMapping("/users")
    public ResponseEntity<?> saveUser(@RequestBody User user, HttpServletRequest request) {
        try {
            User saved = authService.register(user);
            hospitalService.logOperation("admin", "创建用户", "用户管理", "创建用户: " + user.getUsername(), request.getRemoteAddr());
            return ResponseEntity.ok(saved);
        } catch (IllegalArgumentException e) {
            return ResponseEntity.badRequest().body(Map.of("message", e.getMessage()));
        }
    }

    @DeleteMapping("/users/{id}")
    public void deleteUser(@PathVariable Integer id, HttpServletRequest request) {
        userRepository.deleteById(id);
        hospitalService.logOperation("admin", "删除用户", "用户管理", "删除用户ID: " + id, request.getRemoteAddr());
    }
}
