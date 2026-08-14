package com.scu.gkvr_system_backend.pojo;

import com.baomidou.mybatisplus.annotation.TableId;
import com.baomidou.mybatisplus.annotation.TableName;
import lombok.Data;

import java.io.Serial;
import java.io.Serializable;

/**
 * @TableName sc_li_score
 */
@TableName(value = "sc_li_score")
@Data
public class ScLiScore implements Serializable {
    @TableId
    private Integer id;

    private Integer schoolId;

    private String schoolName;

    private Integer score2024;

    private Integer rank2024;

    private Integer score2023;

    private Integer rank2023;

    private Integer score2022;

    private Integer rank2022;

    private Integer predictScore;

    private Integer predictRank;

    @Serial
    private static final long serialVersionUID = 1L;
}
