package com.example.traveljava.dto;

import jakarta.validation.constraints.Max;
import jakarta.validation.constraints.Min;
import lombok.Data;
import jakarta.validation.constraints.NotNull;

@Data
public class TravelResquestDTO {
    @NotNull(message = "城市不能为空")
    private String city;
    @NotNull(message = "天数不能为空")
    @Min(value = 1, message = "天数必须大于等于1")
    @Max(value = 30, message = "天数必须小于等于30")
    private Integer days;
    @NotNull(message = "预算不能为空")
    @Min(value = 100, message = "预算必须大于等于100")
    private Double totalBudget;
}
