package com.sbwork.sciencepopularization.persistence;

import com.sbwork.base.persistence.BaseMapper;
import com.sbwork.sciencepopularization.entity.ScienceQuestion;
import com.sbwork.sciencepopularization.searchForm.ScienceQuestionSearchForm;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

/**
 * 科普题库 mapper
 */
@Repository
@Mapper
public interface ScienceQuestionMapper extends BaseMapper<ScienceQuestion, ScienceQuestionSearchForm> {
}
