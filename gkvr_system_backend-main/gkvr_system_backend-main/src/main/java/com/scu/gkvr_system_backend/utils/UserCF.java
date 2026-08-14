package com.scu.gkvr_system_backend.utils;
import com.scu.gkvr_system_backend.pojo.RelateDTO;
import com.scu.gkvr_system_backend.pojo.UserInfo;
import java.util.*;
import java.util.stream.Collectors;

public class UserCF {
    private final Map<String, Integer> userScores;  // 用户名 -> 高考分数
    private final Map<String, Map<String, Integer>> userSchoolWeights; // 用户名 -> 学校权重映射

    public UserCF(List<UserInfo> users, List<RelateDTO> relateData) {
        // 初始化用户分数（过滤无用户名或无分数的记录，重名时保留第一条）
        this.userScores = users.stream()
                .filter(u -> u.getUsername() != null && u.getUserScore() != null)
                .collect(Collectors.toMap(
                        UserInfo::getUsername,
                        UserInfo::getUserScore,
                        (existing, replacement) -> existing));

        // 初始化用户-学校权重映射
        this.userSchoolWeights = new HashMap<>();
        for (RelateDTO dto : relateData) {
            userSchoolWeights.computeIfAbsent(dto.getUserName(), k -> new HashMap<>())
                    .merge(dto.getSchoolName(), dto.getIndex(), Integer::sum);
        }
    }

    // 计算用户相似度（基于分数差异）
    private double calculateSimilarity(String user1, String user2) {
        // 检查是否存在这两个用户
        Integer score1 = userScores.get(user1);
        Integer score2 = userScores.get(user2);

        // 如果其中一个用户没有分数信息，则视为相似度为 0
        if (score1 == null || score2 == null) {
            return 0.0;
        }

        double diff = Math.abs(score1 - score2);
        return 1.0 / (1.0 + diff); // 分数越接近，相似度越高
    }


    // 获取最近邻用户
    public List<String> getNearestNeighbors(String targetUser, int k) {
        return userScores.keySet().stream()
                .filter(user -> !user.equals(targetUser))
                .sorted(Comparator.comparingDouble(user ->
                        -calculateSimilarity(targetUser, user))) // 按相似度降序排序
                .limit(k)
                .collect(Collectors.toList());
    }

    // 生成推荐学校列表（按邻居相似度加权）
    public List<String> recommendSchools(String targetUser, int kNeighbors) {
        Set<String> targetUserSchools = userSchoolWeights.getOrDefault(targetUser, new HashMap<>())
                .keySet();

        Map<String, Double> schoolScores = new HashMap<>();
        List<String> neighbors = getNearestNeighbors(targetUser, kNeighbors);

        for (String neighbor : neighbors) {
            // 相似度越高，邻居填报的学校对推荐结果贡献越大
            double similarity = calculateSimilarity(targetUser, neighbor);
            if (similarity <= 0) {
                continue;
            }
            Map<String, Integer> schools = userSchoolWeights.getOrDefault(neighbor, new HashMap<>());
            for (Map.Entry<String, Integer> entry : schools.entrySet()) {
                String school = entry.getKey();
                if (!targetUserSchools.contains(school)) {
                    schoolScores.merge(school, similarity * entry.getValue(), Double::sum);
                }
            }
        }

        // 按加权得分降序排序推荐学校
        return schoolScores.entrySet().stream()
                .sorted(Map.Entry.<String, Double>comparingByValue().reversed())
                .map(Map.Entry::getKey)
                .collect(Collectors.toList());
    }
}