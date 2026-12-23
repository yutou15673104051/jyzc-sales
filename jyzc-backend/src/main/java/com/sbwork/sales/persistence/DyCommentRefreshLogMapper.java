package com.sbwork.sales.persistence;

import com.sbwork.base.persistence.BaseMapper;
import com.sbwork.sales.entity.DyCommentRefreshLog;
import com.sbwork.sales.searchForm.DyCommentRefreshLogSearchForm;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

/**
 * 抖音评论刷新记录
 */
@Repository
@Mapper
public interface DyCommentRefreshLogMapper extends BaseMapper<DyCommentRefreshLog, DyCommentRefreshLogSearchForm> {
}
