package com.sbwork.sales.service;

import com.sbwork.base.service.BaseService;
import com.sbwork.sales.convert.SalesDealConvert;
import com.sbwork.sales.entity.SalesDeal;
import com.sbwork.sales.entity.SalesEstate;
import com.sbwork.sales.form.SalesDealForm;
import com.sbwork.sales.persistence.SalesDealMapper;
import com.sbwork.sales.persistence.SalesEstateMapper;
import com.sbwork.sales.searchForm.SalesDealSearchForm;
import com.sbwork.sales.support.SalesFiles;
import com.sbwork.sys.service.SysAttachmentService;
import org.apache.commons.lang.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;

/**
 * 成交业务
 */
@Service
public class SalesDealService implements BaseService<SalesDealSearchForm, SalesDealForm> {

    public static final String STATUS_DRAFT = "草稿";
    public static final String STATUS_PUBLISHED = "已发布";

    @Resource
    private SalesDealMapper salesDealMapper;

    @Resource
    private SalesEstateMapper salesEstateMapper;

    @Resource
    private SalesDealConvert salesDealConvert;

    @Resource
    private SysAttachmentService sysAttachmentService;

    public SalesDealForm getById(String id) {
        return salesDealConvert.convertToForm(salesDealMapper.getByKeyId(id));
    }

    public SalesDealForm getPublished(String id) {
        if (StringUtils.isBlank(id)) {
            return null;
        }
        SalesDealForm form = getById(id.trim());
        if (form == null || Boolean.TRUE.equals(form.getDeleteFlag())) {
            return null;
        }
        if (!STATUS_PUBLISHED.equals(form.getStatus())) {
            return null;
        }
        return form;
    }

    public List<SalesDealForm> listPublished() {
        SalesDealSearchForm searchForm = new SalesDealSearchForm();
        searchForm.setDeleteFlag(false);
        searchForm.setStatus(STATUS_PUBLISHED);
        searchForm.setSearchAll(true);
        return listPageBySearchForm(searchForm);
    }

    @Override
    public List<SalesDealForm> listPageBySearchForm(SalesDealSearchForm searchForm) {
        if (searchForm.getDeleteFlag() == null) {
            searchForm.setDeleteFlag(false);
        }
        return salesDealConvert.convertToFormList(salesDealMapper.getBySearchForm(searchForm));
    }

    @Override
    @Transactional(transactionManager = "transactionManager", rollbackFor = Exception.class)
    public SalesDealForm commit(SalesDealForm form) {
        if (form.getDeleteFlag() == null) {
            form.setDeleteFlag(false);
        }
        if (StringUtils.isBlank(form.getStatus())) {
            form.setStatus(STATUS_DRAFT);
        }
        form.setCoverFile(SalesFiles.blankToNull(form.getCoverFile()));
        form.setContent(SalesFiles.blankToNull(form.getContent()));
        if (StringUtils.isNotBlank(form.getEstateId())) {
            SalesEstate estate = salesEstateMapper.getByKeyId(form.getEstateId().trim());
            if (estate != null) {
                form.setEstateName(estate.getName());
            }
        }
        String previousCover = null;
        SalesDeal entity = salesDealConvert.convertToEntity(form);
        if (StringUtils.isBlank(entity.getId())) {
            entity.setId(null);
            if (entity.getVersion() == null) {
                entity.setVersion(0);
            }
            salesDealMapper.insert(entity);
        } else {
            SalesDeal old = salesDealMapper.getByKeyId(entity.getId());
            if (old != null) {
                previousCover = old.getCoverFile();
            }
            salesDealMapper.update(entity);
        }
        SalesFiles.confirm(sysAttachmentService, previousCover, entity.getCoverFile());
        return salesDealConvert.convertToForm(entity);
    }

    @Override
    public void remove(String... ids) {
        for (String id : ids) {
            SalesDeal old = salesDealMapper.getByKeyId(id);
            if (old != null) {
                SalesFiles.confirm(sysAttachmentService, old.getCoverFile(), null);
            }
            salesDealMapper.deleteByKeyId(id);
        }
    }
}
