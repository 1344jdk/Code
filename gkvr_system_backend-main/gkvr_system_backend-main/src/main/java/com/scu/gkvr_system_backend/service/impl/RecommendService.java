package com.scu.gkvr_system_backend.service.impl;

import com.scu.gkvr_system_backend.mapper.SchoolInfoMapper;
import com.scu.gkvr_system_backend.mapper.UserInfoMapper;
import com.scu.gkvr_system_backend.mapper.UserVoluntaryMapper;
import com.scu.gkvr_system_backend.pojo.*;
import com.scu.gkvr_system_backend.utils.UserCF;
import jakarta.annotation.Resource;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

import java.util.*;
import java.util.stream.Collectors;

@Service
public class RecommendService {
    @Resource
    private UserVoluntaryMapper userVoluntaryMapper;
    @Autowired
    private UserInfoMapper userInfoMapper;

    @Autowired  // 新增ScLiScoreMapper注入
    private SchoolInfoMapper schoolInfoMapper;

    public List<SchoolInfo> recommendSchoolsWithDetails(String targetUserName, int k) {
        // 1. 获取推荐学校名称列表
        List<String> schoolNames = this.recommendSchools(targetUserName, k);

        // 2. 过滤空值并去重
        if (schoolNames == null || schoolNames.isEmpty()) {
            return Collections.emptyList();
        }
        Set<String> uniqueNames = new LinkedHashSet<>(schoolNames);

        // 3. 批量查询学校详细信息
        List<SchoolInfo> schoolInfos=schoolInfoMapper.selectBySchoolNames(new ArrayList<>(uniqueNames));

       return schoolInfos;
    }

    public List<String> recommendSchools(String targetUserName, int k) {


        // 1. 数据预处理：批量获取数据，减少数据库查询次数
        List<UserInfo> allUsers = userInfoMapper.selectAll(new UserInfo());
        List<UserVoluntary> allVoluntaries = userVoluntaryMapper.selectAll(new UserVoluntary());

        // 2. 构建用户-学校关系表（使用Map优化查询效率）
        Map<String, Map<String, Integer>> userSchoolWeights = buildUserSchoolWeights(allVoluntaries);


        // 3. 初始化协同过滤算法
        UserCF userCF = new UserCF(allUsers, convertToRelateDTO(userSchoolWeights));

        // 4. 生成推荐结果并过滤已填报学校
        List<String> recommendations = userCF.recommendSchools(targetUserName, k);
        Set<String> existingSchools = getExistingSchools(targetUserName, allVoluntaries);

        recommendations.removeAll(existingSchools);
        return recommendations;
    }

    // -------------------- 私有工具方法 --------------------
    // 构建用户-学校权重映射表（用户名 -> 学校名 -> 权重）
    private Map<String, Map<String, Integer>> buildUserSchoolWeights(List<UserVoluntary> voluntaries) {
        Map<String, Map<String, Integer>> weights = new HashMap<>();
        for (UserVoluntary voluntary : voluntaries) {
            weights.computeIfAbsent(voluntary.getUserName(), k -> new HashMap<>())
                    .merge(voluntary.getSchoolName(), 1, Integer::sum); // 每个志愿权重+1
        }
        return weights;
    }



    // 将权重映射表转换为RelateDTO列表
    private List<RelateDTO> convertToRelateDTO(Map<String, Map<String, Integer>> userSchoolWeights) {
        List<RelateDTO> relateData = new ArrayList<>();
        userSchoolWeights.forEach((userName, schools) ->
                schools.forEach((schoolName, weight) ->
                        relateData.add(new RelateDTO(userName, schoolName, weight))
                )
        );
        return relateData;
    }

    // 获取用户已填报的学校集合
    private Set<String> getExistingSchools(String targetUser, List<UserVoluntary> allVoluntaries) {
        return allVoluntaries.stream()
                .filter(v -> v.getUserName().equals(targetUser))
                .map(UserVoluntary::getSchoolName)
                .collect(Collectors.toSet());
    }
}