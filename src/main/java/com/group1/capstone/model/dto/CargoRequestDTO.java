package com.group1.capstone.model.dto;

import lombok.Data;

@Data
public class CargoRequestDTO {
    private String name;
    private String descriptions;
    private float weight;
    private int statusId;
    private String originPortCode;
    private String destinationPortCode;
    private int shipperId;
    private int consigneeId;
}
