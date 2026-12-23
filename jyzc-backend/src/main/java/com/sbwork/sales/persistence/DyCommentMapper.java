package com.sbwork.sales.persistence;

import com.sbwork.base.persistence.BaseMapper;
import com.sbwork.sales.entity.DyComment;
import com.sbwork.sales.searchForm.DyCommentSearchForm;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

/**
 * 抖音评论
 */
@Repository
@Mapper
public interface DyCommentMapper extends BaseMapper<DyComment, DyCommentSearchForm> {
}
