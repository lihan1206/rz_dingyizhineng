package com.dingyi.intelligentquery.service;

import com.dingyi.intelligentquery.entity.User;
import com.dingyi.intelligentquery.repository.UserRepository;
import org.springframework.stereotype.Service;
import java.util.Optional;
import java.util.regex.Pattern;

@Service
public class AuthService {
    private final UserRepository userRepository;
    private static final String PWD_PATTERN = "^(?=.*[a-z])(?=.*[A-Z])(?=.*\\d)(?=.*[!@#$%^&*()_+\\-=\\[\\]{};':\"\\\\|,.<>\\/?]).{8,}$";

    public AuthService(UserRepository userRepository) {
        this.userRepository = userRepository;
    }

    public boolean validatePasswordComplexity(String password) {
        if (password == null) return false;
        return Pattern.matches(PWD_PATTERN, password);
    }

    public Optional<User> login(String username, String password) {
        return userRepository.findByUsername(username)
                .filter(u -> u.getPassword().equals(password) && "启用".equals(u.getStatus()));
    }

    public User register(User user) {
        if (!validatePasswordComplexity(user.getPassword())) {
            throw new IllegalArgumentException("密码必须至少8位，包含大小写字母、数字和特殊字符");
        }
        return userRepository.save(user);
    }
    
    public User updatePassword(Integer userId, String newPassword) {
        if (!validatePasswordComplexity(newPassword)) {
            throw new IllegalArgumentException("新密码不符合复杂度要求");
        }
        User user = userRepository.findById(userId).orElseThrow();
        user.setPassword(newPassword);
        return userRepository.save(user);
    }
}
