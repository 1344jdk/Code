package com.scu.gkvr_system_backend.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.scu.gkvr_system_backend.mapper.MajorInfoMapper;
import com.scu.gkvr_system_backend.mapper.SchoolInfoMapper;
import com.scu.gkvr_system_backend.mapper.UserInfoMapper;
import com.scu.gkvr_system_backend.pojo.MajorInfo;
import com.scu.gkvr_system_backend.pojo.SchoolInfo;
import com.scu.gkvr_system_backend.pojo.UserInfo;
import com.scu.gkvr_system_backend.service.UserInfoService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.HashMap;
import java.util.List;
import java.util.Map;

@Service
public class UserInfoServiceImpl extends ServiceImpl<UserInfoMapper, UserInfo> implements UserInfoService {
    Map<String,Object> result = new HashMap<>();

    @Autowired
    SchoolInfoMapper schoolInfoMapper;

    @Autowired
    MajorInfoMapper majorInfoMapper;

    @Override
    public Map<String, Object> getUserInfo(String username){
        LambdaQueryWrapper<UserInfo> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UserInfo::getUsername, username);
        List<UserInfo> userInfo = this.baseMapper.selectList(queryWrapper);
        result.put("userInfo", userInfo);
        return result;
    }

    @Override
    public Boolean saveUserInfo(UserInfo userInfo) {
        // 检查大学和专业是否存在
        boolean universityExists = checkUniversityExists(userInfo.getUserSchool());
        boolean majorExists = checkMajorExists(userInfo.getUserMajor());

        // 如果大学或专业不存在，返回 false 并提示
        if (!universityExists || !majorExists) {
            result.put("message", "大学或专业不存在，请检查输入信息。");
            return false;
        }

        // 查询是否已经存在相同的用户名
        LambdaQueryWrapper<UserInfo> queryWrapper = new LambdaQueryWrapper<>();
        queryWrapper.eq(UserInfo::getUsername, userInfo.getUsername());
        UserInfo existingUser = this.baseMapper.selectOne(queryWrapper);

        // 如果用户名已存在，则进行更新操作
        if (existingUser != null) {
            // 创建一个更新对象，排除用户名字段
            UserInfo updateUser = new UserInfo();
            updateUser.setUserScore(userInfo.getUserScore());
            updateUser.setUserMajor(userInfo.getUserMajor());
            updateUser.setUserSchool(userInfo.getUserSchool());
            updateUser.setUserProvince(userInfo.getUserProvince());

            // 根据已有用户的 ID 更新其信息
            updateUser.setId(existingUser.getId()); // 确保更新正确的记录
            return this.baseMapper.updateById(updateUser) > 0;
        } else {
            // 如果用户名不存在，则插入新记录
            return this.baseMapper.insert(userInfo) > 0;
        }
    }

    // 检查大学是否存在（支持逗号分隔的多个大学，允许为空）
    private boolean checkUniversityExists(String universityNames) {
        if (universityNames == null || universityNames.trim().isEmpty()) {
            return true;
        }
        for (String name : universityNames.split("[,，]")) {
            String universityName = name.trim();
            if (universityName.isEmpty()) {
                continue;
            }
            Long count = schoolInfoMapper.selectCount(
                    new LambdaQueryWrapper<SchoolInfo>().eq(SchoolInfo::getSchoolName, universityName));
            if (count == null || count == 0) {
                return false;
            }
        }
        return true;
    }

    // 检查专业是否存在（支持逗号分隔的多个专业，允许为空）
    private boolean checkMajorExists(String majorNames) {
        if (majorNames == null || majorNames.trim().isEmpty()) {
            return true;
        }
        for (String name : majorNames.split("[,，]")) {
            String majorName = name.trim();
            if (majorName.isEmpty()) {
                continue;
            }
            Long count = majorInfoMapper.selectCount(
                    new LambdaQueryWrapper<MajorInfo>().eq(MajorInfo::getMajorName, majorName));
            if (count == null || count == 0) {
                return false;
            }
        }
        return true;
    }
}
