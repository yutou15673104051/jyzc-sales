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
 * 公司业务说明搜索
 */
@DefaultOrder(fieldName = {"sortNo"}, type = {OrderBy.OrderByType.ASC})
@Getter
@Setter
public class SalesMaterialSearchForm extends Page implements Serializable {

    @ApiModelProperty(value = "删除标志")
    @Query(value = QueryType.equal)
    private Boolean deleteFlag;

    @ApiModelProperty(value = "分类")
    @Query(value = QueryType.equal)
    private String category;

    @ApiModelProperty(value = "状态")
    @Query(value = QueryType.equal)
    private String status;
}
