package com.tianji.promotion.domain.vo;


import io.swagger.annotations.ApiModel;
import io.swagger.annotations.ApiModelProperty;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

@Data
@ApiModel(description = "兑换码VO")
@NoArgsConstructor
@AllArgsConstructor
public class ExchangeCodeVO {
    @ApiModelProperty(value = "兑换码ID")
    private Integer id;

    @ApiModelProperty(value = "兑换码")
    private String code;
}
