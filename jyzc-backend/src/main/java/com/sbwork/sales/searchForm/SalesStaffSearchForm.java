package com.sbwork.sales.searchForm;

import com.sbwork.base.persistence.annotate.DefaultOrder;
import com.sbwork.base.persistence.annotate.Query;
import com.sbwork.base.persistence.query.bean.QueryType;
import com.sbwork.systemConfig.plugin.bean.OrderBy;
import com.sbwork.systemConfig.plugin.bean.Page;
import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

/**
 * 销售人员搜索
 */
@DefaultOrder(fieldName = {"name"}, type = {OrderBy.OrderByType.ASC})
@Getter
@Setter
public class SalesStaffSearchForm extends Page implements Serializable {

    @ApiModelProperty(value = "删除标志")
    @Query(value = QueryType.equal)
    private Boolean deleteFlag;

    @ApiModelProperty(value = "姓名")
    @Query(value = QueryType.like)
    private String name;

    @ApiModelProperty(value = "岗位")
    @Query(value = QueryType.like)
    private String jobTitle;

    @ApiModelProperty(value = "在职状态")
    @Query(value = QueryType.equal)
    private String workStatus;
}
