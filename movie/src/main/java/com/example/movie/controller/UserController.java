package com.example.movie.controller;

import com.example.movie.common.Result;
import com.example.movie.entity.User;
import com.example.movie.mapper.UserMapper;
import com.example.movie.service.UserService;
import com.example.movie.utils.JwtUtils;
import io.jsonwebtoken.Claims;
import jakarta.validation.Valid;
import jakarta.validation.constraints.Email;
import jakarta.validation.constraints.NotBlank;
import jakarta.validation.constraints.Pattern;
import lombok.Data;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;
import org.springframework.web.multipart.MultipartFile;

import java.io.File;
import java.io.IOException;
import java.util.HashMap;
import java.util.Map;
import java.util.UUID;

@RestController
@RequestMapping("/api/user")
public class UserController {

    @Autowired
    private UserService userService;

    @Autowired
    private UserMapper userMapper;

    @Data
    public static class CodeRequest {
        @NotBlank(message = "邮箱不能为空")
        @Email(message = "邮箱格式错误")
        private String email;
    }

    @Data
    public static class RegisterRequest {
        @NotBlank(message = "邮箱不能为空")
        @Email(message = "邮箱格式错误")
        private String email;
        
        @NotBlank(message = "用户名不能为空")
        private String username;
        
        @NotBlank(message = "密码不能为空")
        @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d)[A-Za-z\\d]{6,}$", message = "密码必须包含字母和数字，至少6位")
        private String password;
        
        @NotBlank(message = "验证码不能为空")
        private String code;
    }

    @Data
    public static class LoginRequest {
        @NotBlank(message = "邮箱不能为空")
        private String email;
        @NotBlank(message = "密码不能为空")
        private String password;
    }

    @Data
    public static class ResetPasswordRequest {
        @NotBlank(message = "邮箱不能为空")
        @Email(message = "邮箱格式错误")
        private String email;

        @NotBlank(message = "验证码不能为空")
        private String code;

        @NotBlank(message = "新密码不能为空")
        @Pattern(regexp = "^(?=.*[A-Za-z])(?=.*\\d)[A-Za-z\\d]{6,}$", message = "密码必须包含字母和数字，至少6位")
        private String newPassword;
    }

    @PostMapping("/sendCode")
    public Result<String> sendCode(@Valid @RequestBody CodeRequest request) {
        userService.sendCode(request.getEmail());
        return Result.success("验证码发送成功，请检查邮箱");
    }

    @PostMapping("/sendResetCode")
    public Result<String> sendResetCode(@Valid @RequestBody CodeRequest request) {
        userService.sendResetCode(request.getEmail());
        return Result.success("重置验证码已发送，请检查邮箱");
    }

    @PostMapping("/resetPassword")
    public Result<String> resetPassword(@Valid @RequestBody ResetPasswordRequest request) {
        userService.resetPassword(request.getEmail(), request.getNewPassword(), request.getCode());
        return Result.success("密码重置成功，请使用新密码登录");
    }

    @PostMapping("/register")
    public Result<User> register(@Valid @RequestBody RegisterRequest body) {
        User user = userService.register(body.getEmail(), body.getUsername(), body.getPassword(), body.getCode());
        return Result.success(user);
    }

    @PostMapping("/login")
    public Result<Map<String, Object>> login(@Valid @RequestBody LoginRequest body) {
        User user = userService.login(body.getEmail(), body.getPassword());
        
        // 登录成功后签发含有用户 ID 等主干信息的 Token
        Map<String, Object> payload = new HashMap<>();
        payload.put("id", user.getId());
        payload.put("email", user.getEmail());
        payload.put("role", user.getRole());
        String token = JwtUtils.generateToken(payload);
        
        // 合并封装返回结果下发给浏览器前端
        Map<String, Object> res = new HashMap<>();
        res.put("token", token);
        res.put("user", user);
        return Result.success(res);
    }

    @GetMapping("/profile")
    public Result<User> getProfile(@RequestHeader("Authorization") String authorization) {
        Long userId = getCurrentUserId(authorization);
        User user = userMapper.findById(userId);
        if (user != null) user.setPassword(null);
        return Result.success(user);
    }

    @PutMapping("/profile")
    public Result<User> updateProfile(@RequestHeader("Authorization") String authorization,
                                       @RequestBody Map<String, String> body) {
        Long userId = getCurrentUserId(authorization);
        User user = new User();
        user.setId(userId);
        user.setNickname(body.get("nickname"));
        userMapper.updateProfile(user);
        User updated = userMapper.findById(userId);
        if (updated != null) updated.setPassword(null);
        return Result.success(updated);
    }

    @PostMapping("/avatar")
    public Result<Map<String, String>> uploadAvatar(
            @RequestHeader("Authorization") String authorization,
            @RequestParam("file") MultipartFile file) throws IOException {
        Long userId = getCurrentUserId(authorization);

        if (file.isEmpty()) {
            throw new RuntimeException("请选择头像文件");
        }

        // 限制文件大小 2MB
        if (file.getSize() > 2 * 1024 * 1024) {
            throw new RuntimeException("头像文件不能超过 2MB");
        }

        // 生成唯一文件名
        String originalName = file.getOriginalFilename();
        String ext = originalName != null && originalName.contains(".")
                ? originalName.substring(originalName.lastIndexOf(".")) : ".jpg";
        String fileName = userId + "_" + UUID.randomUUID().toString().substring(0, 8) + ext;

        // 保存到 file/avatar 目录（绝对路径）
        String basePath = "d:/bishe/movie/file/avatar/";
        File dest = new File(basePath + fileName);
        dest.getParentFile().mkdirs();
        file.transferTo(dest.getAbsoluteFile());

        // 更新数据库
        String avatarUrl = "/file/avatar/" + fileName;
        User user = new User();
        user.setId(userId);
        user.setAvatar(avatarUrl);
        userMapper.updateProfile(user);

        Map<String, String> res = new HashMap<>();
        res.put("avatar", avatarUrl);
        return Result.success(res);
    }

    private Long getCurrentUserId(String authorization) {
        String token = authorization.substring(7);
        Claims claims = JwtUtils.parseToken(token);
        if (claims == null || claims.get("id") == null) {
            throw new RuntimeException("登录状态已失效");
        }
        return Long.valueOf(claims.get("id").toString());
    }
}
