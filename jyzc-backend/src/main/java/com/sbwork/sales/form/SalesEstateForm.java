package com.sbwork.sales.form;

import com.sbwork.base.form.BaseForm;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

/**
 * 楼盘
 */
@Getter
@Setter
public class SalesEstateForm extends BaseForm implements Serializable {

    @ApiModelProperty(value = "主键")
    private String id;

    @ApiModelProperty(value = "乐观锁")
    private Integer version;

    @ApiModelProperty(value = "删除标志")
    private Boolean deleteFlag;

    @ApiModelProperty(value = "租户code")
    private String tenantCode;

    @ApiModelProperty(value = "楼盘名称")
    private String name;

    @ApiModelProperty(value = "区域")
    private String district;

    @ApiModelProperty(value = "地址")
    private String address;

    @ApiModelProperty(value = "物业类型")
    private String propertyType;

    @ApiModelProperty(value = "户型")
    private String layout;

    @ApiModelProperty(value = "建筑面积")
    private String areaSize;

    @ApiModelProperty(value = "挂牌价")
    private String listPrice;

    @ApiModelProperty(value = "业务模式")
    private String bizMode;

    @ApiModelProperty(value = "状态")
    private String status;

    @ApiModelProperty(value = "封面附件id")
    private String coverFile;

    @ApiModelProperty(value = "简介")
    private String summary;
}
