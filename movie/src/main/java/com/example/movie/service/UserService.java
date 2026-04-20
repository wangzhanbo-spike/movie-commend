package com.example.movie.service;

import com.example.movie.entity.User;
import com.example.movie.mapper.UserMapper;
import com.example.movie.utils.Md5Utils;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.time.LocalDateTime;

@Service
public class UserService {

    @Autowired
    private UserMapper userMapper;
    
    @Autowired
    private EmailService emailService;

    public void sendCode(String email) {
        if (userMapper.findByEmail(email) != null) {
            throw new RuntimeException("该邮箱已被注册");
        }
        emailService.sendVerificationCode(email);
    }

    public void sendResetCode(String email) {
        if (userMapper.findByEmail(email) == null) {
            throw new RuntimeException("该邮箱尚未注册");
        }
        emailService.sendVerificationCode(email);
    }

    public void resetPassword(String email, String newPassword, String code) {
        if (!emailService.verifyCode(email, code)) {
            throw new RuntimeException("验证码错误或已过期");
        }
        User user = userMapper.findByEmail(email);
        if (user == null) {
            throw new RuntimeException("该邮箱尚未注册");
        }
        userMapper.updatePassword(user.getId(), Md5Utils.encrypt(newPassword));
    }

    public User register(String email, String username, String password, String code) {
        if (!emailService.verifyCode(email, code)) {
            throw new RuntimeException("验证码错误或已过期");
        }
        if (userMapper.findByEmail(email) != null) {
            throw new RuntimeException("该邮箱已被注册");
        }
        if (userMapper.findByUsername(username) != null) {
            throw new RuntimeException("该用户名已被注册");
        }
        User user = new User();
        user.setEmail(email);
        user.setUsername(username);
        // 使用 MD5 加盐机制加密存储安全密码
        user.setPassword(Md5Utils.encrypt(password));
        // 分配默认昵称和头像图
        user.setNickname("用户_" + (System.currentTimeMillis() % 100000));
        user.setAvatar("/file/default-avatar.png");
        user.setRole("ROLE_USER");
        user.setCreatedAt(LocalDateTime.now());
        userMapper.insert(user);
        return user;
    }

    public User login(String email, String password) {
        User user = userMapper.findByEmail(email);
        if (user == null || !user.getPassword().equals(Md5Utils.encrypt(password))) {
            throw new RuntimeException("邮箱不存在或密码错误");
        }
        return user;
    }
}
