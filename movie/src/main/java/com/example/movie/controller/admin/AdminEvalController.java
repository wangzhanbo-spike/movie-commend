package com.example.movie.controller.admin;

import com.example.movie.common.Result;
import com.example.movie.service.AlgorithmEvaluationService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RestController;

import java.util.Map;

@RestController
@RequestMapping("/api/admin/eval")
public class AdminEvalController {

    @Autowired
    private AlgorithmEvaluationService evaluationService;

    /**
     * 一键运行推荐算法离线评估
     * 返回 Cosine 和 Pearson 两种相似度方法的 MAE / RMSE / Precision@K / Recall@K / F1 对比数据
     */
    @GetMapping("/run")
    public Result<Map<String, Object>> runEvaluation() {
        return Result.success(evaluationService.evaluate());
    }
}
