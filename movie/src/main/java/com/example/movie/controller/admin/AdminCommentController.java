package com.example.movie.controller.admin;

import com.example.movie.common.Result;
import com.example.movie.mapper.CommentMapper;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@RestController
@RequestMapping("/api/admin/comment")
public class AdminCommentController {

    @Autowired
    private CommentMapper commentMapper;

    @GetMapping("/list")
    public Result<Map<String, Object>> list(@RequestParam(defaultValue = "1") int pageNum,
                                             @RequestParam(defaultValue = "10") int pageSize) {
        int offset = (pageNum - 1) * pageSize;
        List<Map<String, Object>> comments = commentMapper.findAllPage(offset, pageSize);
        int total = commentMapper.countAll();
        Map<String, Object> res = new HashMap<>();
        res.put("records", comments);
        res.put("total", total);
        return Result.success(res);
    }

    @DeleteMapping("/{id}")
    public Result<String> delete(@PathVariable Long id) {
        commentMapper.deleteById(id);
        return Result.success("评论已删除");
    }
}
