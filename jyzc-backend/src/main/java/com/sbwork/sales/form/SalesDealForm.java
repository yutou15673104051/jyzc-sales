package com.sbwork.sales.form;

import com.sbwork.base.form.BaseForm;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

/**
 * 成交业务
 */
@Getter
@Setter
public class SalesDealForm extends BaseForm implements Serializable {

    @ApiModelProperty(value = "主键")
    private String id;

    @ApiModelProperty(value = "乐观锁")
    private Integer version;

    @ApiModelProperty(value = "删除标志")
    private Boolean deleteFlag;

    @ApiModelProperty(value = "租户code")
    private String tenantCode;

    @ApiModelProperty(value = "关联楼盘")
    private String estateId;

    @ApiModelProperty(value = "楼盘名称")
    private String estateName;

    @ApiModelProperty(value = "成交日期")
    private String dealDate;

    @ApiModelProperty(value = "成交价")
    private String dealPrice;

    @ApiModelProperty(value = "建筑面积")
    private String areaSize;

    @ApiModelProperty(value = "业务模式")
    private String bizMode;

    @ApiModelProperty(value = "标题")
    private String title;

    @ApiModelProperty(value = "正文")
    private String content;

    @ApiModelProperty(value = "封面附件id")
    private String coverFile;

    @ApiModelProperty(value = "状态")
    private String status;
}
