package com.sbwork.sales.service;

import com.sbwork.base.service.BaseService;
import com.sbwork.sales.convert.SalesStaffConvert;
import com.sbwork.sales.entity.SalesStaff;
import com.sbwork.sales.form.SalesStaffForm;
import com.sbwork.sales.persistence.SalesStaffMapper;
import com.sbwork.sales.searchForm.SalesStaffSearchForm;
import com.sbwork.sales.support.SalesFiles;
import com.sbwork.sys.service.SysAttachmentService;
import org.apache.commons.lang.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.List;

/**
 * 销售人员名录
 */
@Service
public class SalesStaffService implements BaseService<SalesStaffSearchForm, SalesStaffForm> {

    public static final String STATUS_ON = "在职";

    @Resource
    private SalesStaffMapper salesStaffMapper;

    @Resource
    private SalesStaffConvert salesStaffConvert;

    @Resource
    private SysAttachmentService sysAttachmentService;

    public SalesStaffForm getById(String id) {
        return salesStaffConvert.convertToForm(salesStaffMapper.getByKeyId(id));
    }

    public List<SalesStaffForm> listAll() {
        SalesStaffSearchForm searchForm = new SalesStaffSearchForm();
        searchForm.setDeleteFlag(false);
        searchForm.setSearchAll(true);
        return listPageBySearchForm(searchForm);
    }

    @Override
    public List<SalesStaffForm> listPageBySearchForm(SalesStaffSearchForm searchForm) {
        if (searchForm.getDeleteFlag() == null) {
            searchForm.setDeleteFlag(false);
        }
        return salesStaffConvert.convertToFormList(salesStaffMapper.getBySearchForm(searchForm));
    }

    @Override
    @Transactional(transactionManager = "transactionManager", rollbackFor = Exception.class)
    public SalesStaffForm commit(SalesStaffForm form) {
        if (form.getDeleteFlag() == null) {
            form.setDeleteFlag(false);
        }
        if (StringUtils.isBlank(form.getWorkStatus())) {
            form.setWorkStatus(STATUS_ON);
        }
        form.setPhoto(SalesFiles.blankToNull(form.getPhoto()));
        form.setSummary(SalesFiles.blankToNull(form.getSummary()));
        String previousPhoto = null;
        SalesStaff entity = salesStaffConvert.convertToEntity(form);
        if (StringUtils.isBlank(entity.getId())) {
            entity.setId(null);
            if (entity.getVersion() == null) {
                entity.setVersion(0);
            }
            salesStaffMapper.insert(entity);
        } else {
            SalesStaff old = salesStaffMapper.getByKeyId(entity.getId());
            if (old != null) {
                previousPhoto = old.getPhoto();
            }
            salesStaffMapper.update(entity);
        }
        SalesFiles.confirm(sysAttachmentService, previousPhoto, entity.getPhoto());
        return salesStaffConvert.convertToForm(entity);
    }

    @Override
    public void remove(String... ids) {
        for (String id : ids) {
            SalesStaff old = salesStaffMapper.getByKeyId(id);
            if (old != null) {
                SalesFiles.confirm(sysAttachmentService, old.getPhoto(), null);
            }
            salesStaffMapper.deleteByKeyId(id);
        }
    }
}
