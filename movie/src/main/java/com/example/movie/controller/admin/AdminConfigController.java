package com.example.movie.controller.admin;

import com.example.movie.common.Result;
import com.example.movie.entity.SysConfig;
import com.example.movie.mapper.SysConfigMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/config")
public class AdminConfigController {

    @Autowired
    private SysConfigMapper sysConfigMapper;

    @GetMapping("/list")
    public Result<List<SysConfig>> list() {
        return Result.success(sysConfigMapper.findAll());
    }

    @PutMapping
    public Result<String> update(@RequestBody Map<String, String> body) {
        String key = body.get("configKey");
        String value = body.get("configValue");
        if (key == null || value == null) {
            throw new RuntimeException("配置键和值不能为空");
        }
        sysConfigMapper.updateValue(key, value);
        return Result.success("配置修改成功（部分配置需重启生效）");
    }
}
