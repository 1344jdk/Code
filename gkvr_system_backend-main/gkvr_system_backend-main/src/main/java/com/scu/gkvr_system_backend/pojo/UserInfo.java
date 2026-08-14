package com.scu.gkvr_system_backend.pojo;

import com.baomidou.mybatisplus.annotation.IdType;
import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.util.stream.DoubleStream;

@Data
@TableName(value = "user_info")
public class UserInfo {
@TableId(type = IdType.AUTO)
    private Integer id;

    private String username;

    private Integer userScore ;

    private String userMajor ;

    private String userSchool;

    private String userProvince;



}
