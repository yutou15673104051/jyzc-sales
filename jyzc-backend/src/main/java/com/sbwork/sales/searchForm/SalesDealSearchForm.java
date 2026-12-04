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
 * 成交业务搜索
 */
@DefaultOrder(fieldName = {"dealDate"}, type = {OrderBy.OrderByType.DESC})
@Getter
@Setter
public class SalesDealSearchForm extends Page implements Serializable {

    @ApiModelProperty(value = "删除标志")
    @Query(value = QueryType.equal)
    private Boolean deleteFlag;

    @ApiModelProperty(value = "标题")
    @Query(value = QueryType.like)
    private String title;

    @ApiModelProperty(value = "楼盘名称")
    @Query(value = QueryType.like)
    private String estateName;

    @ApiModelProperty(value = "业务模式")
    @Query(value = QueryType.equal)
    private String bizMode;

    @ApiModelProperty(value = "状态")
    @Query(value = QueryType.equal)
    private String status;
}
