package com.scu.gkvr_system_backend.service;

import com.baomidou.mybatisplus.extension.service.IService;
import com.scu.gkvr_system_backend.pojo.UserInfo;

import java.util.Map;

public interface UserInfoService extends IService<UserInfo> {
    Map<String, Object> getUserInfo(String username);
    Boolean saveUserInfo(UserInfo userInfo);
}
