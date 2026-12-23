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
 * 评论刷新记录搜索。
 */
@DefaultOrder(fieldName = {"executeTime"}, type = {OrderBy.OrderByType.DESC})
@Getter
@Setter
public class DyCommentRefreshLogSearchForm extends Page implements Serializable {

    @ApiModelProperty(value = "删除标志")
    @Query(value = QueryType.equal)
    private Boolean deleteFlag;
}
