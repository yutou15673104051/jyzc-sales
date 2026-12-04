package com.sbwork.sales.form;

import com.sbwork.base.form.BaseForm;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

/**
 * 销售人员
 */
@Getter
@Setter
public class SalesStaffForm extends BaseForm implements Serializable {

    @ApiModelProperty(value = "主键")
    private String id;

    @ApiModelProperty(value = "乐观锁")
    private Integer version;

    @ApiModelProperty(value = "删除标志")
    private Boolean deleteFlag;

    @ApiModelProperty(value = "租户code")
    private String tenantCode;

    @ApiModelProperty(value = "姓名")
    private String name;

    @ApiModelProperty(value = "手机")
    private String mobile;

    @ApiModelProperty(value = "岗位")
    private String jobTitle;

    @ApiModelProperty(value = "所属门店")
    private String storeName;

    @ApiModelProperty(value = "在职状态")
    private String workStatus;

    @ApiModelProperty(value = "擅长业务")
    private String skills;

    @ApiModelProperty(value = "简介")
    private String summary;

    @ApiModelProperty(value = "照片附件id")
    private String photo;
}
