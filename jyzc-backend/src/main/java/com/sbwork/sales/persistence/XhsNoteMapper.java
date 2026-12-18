package com.sbwork.sales.persistence;

import com.sbwork.base.persistence.BaseMapper;
import com.sbwork.sales.entity.XhsNote;
import com.sbwork.sales.searchForm.XhsNoteSearchForm;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

/**
 * 小红书笔记
 */
@Repository
@Mapper
public interface XhsNoteMapper extends BaseMapper<XhsNote, XhsNoteSearchForm> {
}
