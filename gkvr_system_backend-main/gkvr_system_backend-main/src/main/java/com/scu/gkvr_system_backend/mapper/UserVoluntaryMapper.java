package com.scu.gkvr_system_backend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.scu.gkvr_system_backend.pojo.UserVoluntary;
import org.apache.ibatis.annotations.Select;

import java.util.List;


public interface UserVoluntaryMapper extends BaseMapper<UserVoluntary> {

    @Select("select * from `user_voluntary`")
    List<UserVoluntary> selectAll(UserVoluntary userVoluntary);
}




