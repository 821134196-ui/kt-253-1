package com.fishery.statistics.dto;

import lombok.Data;

import java.io.Serializable;

@Data
public class VoyageStatusCount implements Serializable {

    private Integer status;
    private String statusName;
    private Long count;
}
