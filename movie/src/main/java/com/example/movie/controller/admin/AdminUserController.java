package com.example.movie.controller.admin;

import com.example.movie.common.Result;
import com.example.movie.entity.User;
import com.example.movie.mapper.UserMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/user")
public class AdminUserController {

    @Autowired
    private UserMapper userMapper;

    @GetMapping("/list")
    public Result<Map<String, Object>> list(@RequestParam(defaultValue = "") String keyword,
                                             @RequestParam(defaultValue = "1") int pageNum,
                                             @RequestParam(defaultValue = "10") int pageSize) {
        int offset = (pageNum - 1) * pageSize;
        List<User> users = userMapper.findPage(keyword, offset, pageSize);
        // 脱敏：不向管理端下发密码
        users.forEach(u -> u.setPassword(null));
        int total = userMapper.countUsers(keyword);
        Map<String, Object> res = new HashMap<>();
        res.put("records", users);
        res.put("total", total);
        return Result.success(res);
    }

    @PutMapping("/{id}/ban")
    public Result<String> ban(@PathVariable Long id) {
        userMapper.updateRole(id, "ROLE_BANNED");
        return Result.success("已禁用该用户");
    }

    @PutMapping("/{id}/unban")
    public Result<String> unban(@PathVariable Long id) {
        userMapper.updateRole(id, "ROLE_USER");
        return Result.success("已解禁该用户");
    }
}
