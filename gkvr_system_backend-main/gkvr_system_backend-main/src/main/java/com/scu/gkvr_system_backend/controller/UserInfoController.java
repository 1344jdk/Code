package com.scu.gkvr_system_backend.controller;

import com.scu.gkvr_system_backend.pojo.UserInfo;
import com.scu.gkvr_system_backend.service.UserInfoService;
import com.scu.gkvr_system_backend.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.web.bind.annotation.*;

import java.util.HashMap;
import java.util.Map;

@RestController
@RequestMapping("/userinfo")
@CrossOrigin
public class UserInfoController {
    @Autowired
   private UserInfoService userInfoService;

    @GetMapping("/getInfo")
    public Result<Map<String,Object>> getUserInfo(@RequestParam String username){
        Map<String,Object> data = userInfoService.getUserInfo(username);
        if (data != null) {
            return Result.success(data);
        }
        return Result.fail("查询失败");
    }

    @PostMapping("/saveInfo")
    public Result<Map<String,Object>> saveUserInfo(@RequestBody UserInfo userInfo){
        Boolean result = userInfoService.saveUserInfo(userInfo);
        System.out.println(userInfo);
        if (result) {
            return Result.success("添加成功");

        }
        return Result.fail("添加失败");
    }
}

