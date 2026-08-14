package com.scu.gkvr_system_backend.controller;

import com.scu.gkvr_system_backend.pojo.SchoolInfo;
import com.scu.gkvr_system_backend.service.impl.RecommendService;
import com.scu.gkvr_system_backend.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.List;


@RestController
@RequestMapping("/Recommend")
@CrossOrigin
public class RecommendController {
    @Autowired
    private RecommendService recommendService;

    @GetMapping("/School")
    public Result<List<SchoolInfo>> getAllSchools(@RequestParam String username, @RequestParam(defaultValue = "5") int k) {
        List<SchoolInfo> data = recommendService.recommendSchoolsWithDetails(username, k); // 假设返回的是 List<String>
        if (data != null) {
            return Result.success(data);
        }
        return Result.fail("查询失败");
    }

}
