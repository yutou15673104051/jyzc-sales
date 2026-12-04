package com.sbwork.sales.service;

import com.sbwork.base.service.BaseService;
import com.sbwork.sales.convert.SalesEstateConvert;
import com.sbwork.sales.entity.SalesEstate;
import com.sbwork.sales.form.SalesEstateForm;
import com.sbwork.sales.persistence.SalesEstateMapper;
import com.sbwork.sales.searchForm.SalesEstateSearchForm;
import com.sbwork.sales.support.SalesFiles;
import com.sbwork.sys.service.SysAttachmentService;
import org.apache.commons.lang.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;

/**
 * 楼盘名录
 */
@Service
public class SalesEstateService implements BaseService<SalesEstateSearchForm, SalesEstateForm> {

    public static final String STATUS_TALK = "在谈";

    @Resource
    private SalesEstateMapper salesEstateMapper;

    @Resource
    private SalesEstateConvert salesEstateConvert;

    @Resource
    private SysAttachmentService sysAttachmentService;

    public SalesEstateForm getById(String id) {
        return salesEstateConvert.convertToForm(salesEstateMapper.getByKeyId(id));
    }

    public List<SalesEstateForm> listAll() {
        SalesEstateSearchForm searchForm = new SalesEstateSearchForm();
        searchForm.setDeleteFlag(false);
        searchForm.setSearchAll(true);
        return listPageBySearchForm(searchForm);
    }

    @Override
    public List<SalesEstateForm> listPageBySearchForm(SalesEstateSearchForm searchForm) {
        if (searchForm.getDeleteFlag() == null) {
            searchForm.setDeleteFlag(false);
        }
        return salesEstateConvert.convertToFormList(salesEstateMapper.getBySearchForm(searchForm));
    }

    @Override
    @Transactional(transactionManager = "transactionManager", rollbackFor = Exception.class)
    public SalesEstateForm commit(SalesEstateForm form) {
        if (form.getDeleteFlag() == null) {
            form.setDeleteFlag(false);
        }
        if (StringUtils.isBlank(form.getStatus())) {
            form.setStatus(STATUS_TALK);
        }
        form.setCoverFile(SalesFiles.blankToNull(form.getCoverFile()));
        form.setSummary(SalesFiles.blankToNull(form.getSummary()));
        String previousCover = null;
        SalesEstate entity = salesEstateConvert.convertToEntity(form);
        if (StringUtils.isBlank(entity.getId())) {
            entity.setId(null);
            if (entity.getVersion() == null) {
                entity.setVersion(0);
            }
            salesEstateMapper.insert(entity);
        } else {
            SalesEstate old = salesEstateMapper.getByKeyId(entity.getId());
            if (old != null) {
                previousCover = old.getCoverFile();
            }
            salesEstateMapper.update(entity);
        }
        SalesFiles.confirm(sysAttachmentService, previousCover, entity.getCoverFile());
        return salesEstateConvert.convertToForm(entity);
    }

    @Override
    public void remove(String... ids) {
        for (String id : ids) {
            SalesEstate old = salesEstateMapper.getByKeyId(id);
            if (old != null) {
                SalesFiles.confirm(sysAttachmentService, old.getCoverFile(), null);
            }
            salesEstateMapper.deleteByKeyId(id);
        }
    }
}
