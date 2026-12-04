package com.sbwork.sales.service;

import com.sbwork.sales.convert.SalesMaterialConvert;
import com.sbwork.sales.form.SalesMaterialForm;
import com.sbwork.sales.persistence.SalesMaterialMapper;
import com.sbwork.sales.searchForm.SalesMaterialSearchForm;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.List;

/**
 * 公司业务说明。前台只读已发布内容。
 */
@Service
public class SalesMaterialService {

    public static final String STATUS_PUBLISHED = "已发布";

    @Resource
    private SalesMaterialMapper salesMaterialMapper;

    @Resource
    private SalesMaterialConvert salesMaterialConvert;

    public List<SalesMaterialForm> listPublished() {
        SalesMaterialSearchForm searchForm = new SalesMaterialSearchForm();
        searchForm.setDeleteFlag(false);
        searchForm.setStatus(STATUS_PUBLISHED);
        searchForm.setSearchAll(true);
        return salesMaterialConvert.convertToFormList(salesMaterialMapper.getBySearchForm(searchForm));
    }
}
