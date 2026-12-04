package com.sbwork.sciencepopularization.persistence;

import com.sbwork.base.persistence.BaseMapper;
import com.sbwork.sciencepopularization.entity.SciencePromo;
import com.sbwork.sciencepopularization.searchForm.SciencePromoSearchForm;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

/**
 * 科普宣传材料 mapper
 */
@Repository
@Mapper
public interface SciencePromoMapper extends BaseMapper<SciencePromo, SciencePromoSearchForm> {
}
