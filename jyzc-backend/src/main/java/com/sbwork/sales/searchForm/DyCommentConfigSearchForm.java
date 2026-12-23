package com.sbwork.sales.searchForm;

import com.sbwork.base.persistence.annotate.DefaultOrder;
import com.sbwork.base.persistence.annotate.Query;
import com.sbwork.base.persistence.query.bean.QueryType;
import com.sbwork.systemConfig.plugin.bean.OrderBy;
import com.sbwork.systemConfig.plugin.bean.Page;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

/**
 * 评论 curl 配置。取最近保存的一条。
 */
@DefaultOrder(fieldName = {"saveTime"}, type = {OrderBy.OrderByType.DESC})
@Getter
@Setter
public class DyCommentConfigSearchForm extends Page implements Serializable {

    @Query(value = QueryType.equal)
    private Boolean deleteFlag;

    @Query(value = QueryType.equal)
    private String platform;
}
