package com.scu.gkvr_system_backend.mapper;

import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import com.scu.gkvr_system_backend.pojo.UserInfo;
import org.apache.ibatis.annotations.Select;

import java.util.Collection;
import java.util.List;

public interface UserInfoMapper extends BaseMapper<UserInfo> {

    @Select("select * from `user_info`")
    List<UserInfo> selectAll(UserInfo userinfo);
}
