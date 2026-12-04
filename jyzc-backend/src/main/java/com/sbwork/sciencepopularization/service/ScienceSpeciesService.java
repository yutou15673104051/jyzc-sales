package com.sbwork.sciencepopularization.service;

import com.sbwork.sales.form.SalesEstateForm;
import com.sbwork.sales.form.SalesStaffForm;
import com.sbwork.sales.service.SalesDealService;
import com.sbwork.sales.service.SalesEstateService;
import com.sbwork.sales.service.SalesKnowledgeService;
import com.sbwork.sales.service.SalesStaffService;
import com.sbwork.sciencepopularization.form.ScienceHomeSummaryForm;
import com.sbwork.sciencepopularization.form.ScienceSpeciesDetailForm;
import com.sbwork.sciencepopularization.form.ScienceTaxonNodeForm;
import com.sbwork.sciencepopularization.searchForm.ScienceQuestionSearchForm;
import org.apache.commons.lang.StringUtils;
import org.springframework.stereotype.Service;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Map;

/**
 * 前台人员名录、楼盘名录。按岗位或状态分组，不再使用动植物分类。
 */
@Service
public class ScienceSpeciesService {

    private static final String STAFF = "staff";
    private static final String ESTATE = "estate";
    private static final String[] ESTATE_STATUS = {"在谈", "在售", "已成交"};

    @Resource
    private SalesStaffService salesStaffService;

    @Resource
    private SalesEstateService salesEstateService;

    @Resource
    private SalesDealService salesDealService;

    @Resource
    private SalesKnowledgeService salesKnowledgeService;

    @Resource
    private ScienceQuestionService scienceQuestionService;

    public ScienceHomeSummaryForm summary() {
        ScienceHomeSummaryForm form = new ScienceHomeSummaryForm();
        form.setStaffCount(salesStaffService.listAll().size());
        form.setEstateCount(salesEstateService.listAll().size());
        form.setDealCount(salesDealService.listPublished().size());
        form.setKnowledgeCount(salesKnowledgeService.list().size());
        ScienceQuestionSearchForm questionSearch = new ScienceQuestionSearchForm();
        questionSearch.setDeleteFlag(false);
        questionSearch.setSearchAll(true);
        form.setQuestionCount(scienceQuestionService.listPageBySearchForm(questionSearch).size());
        return form;
    }

    public List<ScienceTaxonNodeForm> tree(String kind) {
        if (ESTATE.equals(kind)) {
            return estateTree(salesEstateService.listAll());
        }
        return staffTree(salesStaffService.listAll());
    }

    public ScienceSpeciesDetailForm detail(String kind, String id) {
        if (StringUtils.isBlank(id)) {
            return null;
        }
        if (ESTATE.equals(kind)) {
            return toEstate(salesEstateService.getById(id));
        }
        return toStaff(salesStaffService.getById(id));
    }

    private List<ScienceTaxonNodeForm> staffTree(List<SalesStaffForm> source) {
        Map<String, ScienceTaxonNodeForm> groups = new LinkedHashMap<>();
        for (SalesStaffForm item : source) {
            if (item == null || Boolean.TRUE.equals(item.getDeleteFlag())) {
                continue;
            }
            String groupName = StringUtils.isBlank(item.getJobTitle()) ? "未填岗位" : item.getJobTitle().trim();
            ScienceTaxonNodeForm group = groups.computeIfAbsent(groupName, name -> group(name, "岗位"));
            group.getChildren().add(leaf(item.getName(), item.getId()));
        }
        return new ArrayList<>(groups.values());
    }

    private List<ScienceTaxonNodeForm> estateTree(List<SalesEstateForm> source) {
        Map<String, ScienceTaxonNodeForm> groups = new LinkedHashMap<>();
        for (String status : ESTATE_STATUS) {
            groups.put(status, group(status, "状态"));
        }
        for (SalesEstateForm item : source) {
            if (item == null || Boolean.TRUE.equals(item.getDeleteFlag())) {
                continue;
            }
            String status = StringUtils.isBlank(item.getStatus()) ? "未填状态" : item.getStatus().trim();
            ScienceTaxonNodeForm group = groups.computeIfAbsent(status, name -> group(name, "状态"));
            group.getChildren().add(leaf(item.getName(), item.getId()));
        }
        List<ScienceTaxonNodeForm> result = new ArrayList<>();
        for (ScienceTaxonNodeForm group : groups.values()) {
            if (group.getChildren() != null && !group.getChildren().isEmpty()) {
                result.add(group);
            }
        }
        return result;
    }

    private ScienceSpeciesDetailForm toStaff(SalesStaffForm staff) {
        if (staff == null || Boolean.TRUE.equals(staff.getDeleteFlag())) {
            return null;
        }
        ScienceSpeciesDetailForm detail = new ScienceSpeciesDetailForm();
        detail.setId(staff.getId());
        detail.setKind(STAFF);
        detail.setName(staff.getName());
        addTag(detail, staff.getJobTitle());
        addTag(detail, staff.getStoreName());
        addTag(detail, staff.getWorkStatus());
        addTag(detail, staff.getSkills());
        addSection(detail, "手机", staff.getMobile());
        addSection(detail, "简介", staff.getSummary());
        detail.setFidStr(staff.getPhoto());
        return detail;
    }

    private ScienceSpeciesDetailForm toEstate(SalesEstateForm estate) {
        if (estate == null || Boolean.TRUE.equals(estate.getDeleteFlag())) {
            return null;
        }
        ScienceSpeciesDetailForm detail = new ScienceSpeciesDetailForm();
        detail.setId(estate.getId());
        detail.setKind(ESTATE);
        detail.setName(estate.getName());
        addTag(detail, estate.getDistrict());
        addTag(detail, estate.getStatus());
        addTag(detail, estate.getBizMode());
        addTag(detail, estate.getPropertyType());
        addSection(detail, "地址", estate.getAddress());
        addSection(detail, "户型", estate.getLayout());
        addSection(detail, "建筑面积", estate.getAreaSize());
        addSection(detail, "挂牌价", estate.getListPrice());
        addSection(detail, "简介", estate.getSummary());
        detail.setFidStr(estate.getCoverFile());
        return detail;
    }

    private ScienceTaxonNodeForm group(String name, String level) {
        ScienceTaxonNodeForm node = new ScienceTaxonNodeForm();
        node.setName(name);
        node.setLevel(level);
        node.setChildren(new ArrayList<>());
        return node;
    }

    private ScienceTaxonNodeForm leaf(String name, String id) {
        ScienceTaxonNodeForm node = new ScienceTaxonNodeForm();
        node.setName(name);
        node.setLevel("名称");
        node.setId(id);
        return node;
    }

    private void addTag(ScienceSpeciesDetailForm detail, String tag) {
        if (StringUtils.isNotBlank(tag)) {
            detail.getTags().add(tag.trim());
        }
    }

    private void addSection(ScienceSpeciesDetailForm detail, String title, String text) {
        if (StringUtils.isBlank(text)) {
            return;
        }
        ScienceSpeciesDetailForm.Section section = new ScienceSpeciesDetailForm.Section();
        section.setTitle(title);
        section.setText(text.trim());
        detail.getSections().add(section);
    }
}
