package com.sbwork.sales.persistence;

import com.sbwork.base.persistence.BaseMapper;
import com.sbwork.sales.entity.SalesMaterial;
import com.sbwork.sales.searchForm.SalesMaterialSearchForm;
import org.apache.ibatis.annotations.Mapper;
import org.springframework.stereotype.Repository;

/**
 * 公司业务说明
 */
@Repository
@Mapper
public interface SalesMaterialMapper extends BaseMapper<SalesMaterial, SalesMaterialSearchForm> {
}
