package com.scu.gkvr_system_backend.pojo;

import lombok.Data;

@Data
public class RelateDTO {
    private String userName;

    private  String schoolName;

    private  Integer index;

    public RelateDTO(String userName, String schoolName, Integer index) {
        this.userName = userName;
        this.schoolName = schoolName;
        this.index = index;
    }
}
