package com.scu.gkvr_system_backend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.scu.gkvr_system_backend.pojo.ScLiScore;
import com.scu.gkvr_system_backend.pojo.SchoolInfo;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;


public interface SchoolInfoMapper extends BaseMapper<SchoolInfo> {
    @Select("<script>" +
            "SELECT * FROM school_info " +
            "WHERE school_name IN " +
            "<foreach item='name' collection='list' open='(' separator=',' close=')'>" +
            "#{name}" +
            "</foreach>" +
            "</script>")
    List<SchoolInfo> selectBySchoolNames(@Param("list") List<String> schoolNames);
}




