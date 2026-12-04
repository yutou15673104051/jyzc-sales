package com.sbwork.sciencepopularization.service;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sbwork.base.service.BaseService;
import com.sbwork.sciencepopularization.convert.SciencePromoConvert;
import com.sbwork.sciencepopularization.entity.SciencePromo;
import com.sbwork.sciencepopularization.form.SciencePromoForm;
import com.sbwork.sciencepopularization.persistence.SciencePromoMapper;
import com.sbwork.sciencepopularization.searchForm.SciencePromoSearchForm;
import com.sbwork.sys.service.SysAttachmentService;
import org.apache.commons.lang.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.LinkedHashSet;
import java.util.List;

/**
 * 科普宣传材料
 */
@Service
public class SciencePromoService implements BaseService<SciencePromoSearchForm, SciencePromoForm> {

    public static final String STATUS_DRAFT = "草稿";
    public static final String STATUS_PUBLISHED = "已发布";
    public static final String STATUS_OFF = "已下架";

    /** 置顶。升序时排在前面。 */
    public static final int TOP_YES = 0;
    /** 不置顶。 */
    public static final int TOP_NO = 1;

    private static final ObjectMapper MAPPER = new ObjectMapper();

    @Resource
    private SciencePromoMapper sciencePromoMapper;

    @Resource
    private SciencePromoConvert sciencePromoConvert;

    @Resource
    private SysAttachmentService sysAttachmentService;

    public SciencePromoForm getById(String id) {
        return sciencePromoConvert.convertToForm(sciencePromoMapper.getByKeyId(id));
    }

    /**
     * 游客只能看未删除的已发布内容。
     */
    public SciencePromoForm getPublished(String id) {
        if (StringUtils.isBlank(id)) {
            return null;
        }
        SciencePromoForm form = getById(id.trim());
        if (form == null || Boolean.TRUE.equals(form.getDeleteFlag())) {
            return null;
        }
        if (!STATUS_PUBLISHED.equals(form.getStatus())) {
            return null;
        }
        return form;
    }

    /**
     * 附件是否被某条已发布宣传引用。
     */
    public boolean isPublishedAttachment(String fileId) {
        if (StringUtils.isBlank(fileId)) {
            return false;
        }
        String target = fileId.trim();
        List<SciencePromoForm> list = listPublished(new SciencePromoSearchForm());
        for (SciencePromoForm item : list) {
            if (item != null && attachmentIds(item.getCoverFile(), item.getContent()).contains(target)) {
                return true;
            }
        }
        return false;
    }

    @Override
    public List<SciencePromoForm> listPageBySearchForm(SciencePromoSearchForm searchForm) {
        if (searchForm.getDeleteFlag() == null) {
            searchForm.setDeleteFlag(false);
        }
        List<SciencePromo> list = sciencePromoMapper.getBySearchForm(searchForm);
        return sciencePromoConvert.convertToFormList(list);
    }

    /**
     * 前台只看已发布。顺序由搜索类上的默认排序决定：置顶在前，同组按发布日期从新到旧。
     */
    public List<SciencePromoForm> listPublished(SciencePromoSearchForm searchForm) {
        if (searchForm == null) {
            searchForm = new SciencePromoSearchForm();
        }
        searchForm.setDeleteFlag(false);
        searchForm.setStatus(STATUS_PUBLISHED);
        searchForm.setSearchAll(true);
        return listPageBySearchForm(searchForm);
    }

    @Override
    @Transactional(transactionManager = "transactionManager", rollbackFor = Exception.class)
    public SciencePromoForm commit(SciencePromoForm form) {
        if (form.getDeleteFlag() == null) {
            form.setDeleteFlag(false);
        }
        if (StringUtils.isBlank(form.getStatus())) {
            form.setStatus(STATUS_DRAFT);
        }
        form.setTopFlag(form.getTopFlag() != null && form.getTopFlag() == TOP_YES ? TOP_YES : TOP_NO);
        form.setCoverFile(blankToNull(form.getCoverFile()));
        form.setContent(blankToNull(form.getContent()));
        String previousFiles = null;
        SciencePromo entity = sciencePromoConvert.convertToEntity(form);
        if (StringUtils.isBlank(entity.getId())) {
            entity.setId(null);
            if (entity.getVersion() == null) {
                entity.setVersion(0);
            }
            sciencePromoMapper.insert(entity);
        } else {
            SciencePromo old = sciencePromoMapper.getByKeyId(entity.getId());
            if (old != null) {
                previousFiles = joinIds(attachmentIds(old.getCoverFile(), old.getContent()));
            }
            sciencePromoMapper.update(entity);
        }
        confirmFiles(previousFiles, joinIds(attachmentIds(entity.getCoverFile(), entity.getContent())));
        return sciencePromoConvert.convertToForm(entity);
    }

    @Override
    public void remove(String... ids) {
        List<String> removed = new ArrayList<>();
        for (String id : ids) {
            SciencePromo old = sciencePromoMapper.getByKeyId(id);
            if (old != null) {
                removed.addAll(attachmentIds(old.getCoverFile(), old.getContent()));
            }
            sciencePromoMapper.deleteByKeyId(id);
        }
        confirmFiles(joinIds(removed), null);
    }

    private List<String> attachmentIds(String coverFile, String content) {
        LinkedHashSet<String> ids = new LinkedHashSet<>();
        if (StringUtils.isNotBlank(coverFile)) {
            ids.add(coverFile.trim());
        }
        if (StringUtils.isBlank(content)) {
            return new ArrayList<>(ids);
        }
        try {
            JsonNode root = MAPPER.readTree(content);
            if (root != null && root.isArray()) {
                for (JsonNode node : root) {
                    if (node == null || !"img".equals(node.path("type").asText())) {
                        continue;
                    }
                    String fileId = node.path("fileId").asText("");
                    if (StringUtils.isNotBlank(fileId)) {
                        ids.add(fileId.trim());
                    }
                }
            }
        } catch (Exception ignored) {
            // 正文不是合法 JSON 时忽略插图附件
        }
        return new ArrayList<>(ids);
    }

    private void confirmFiles(String previousFiles, String currentFiles) {
        List<String> previous = splitIds(previousFiles);
        List<String> current = splitIds(currentFiles);
        List<String> removed = new ArrayList<>();
        for (String id : previous) {
            if (!current.contains(id)) {
                removed.add(id);
            }
        }
        List<String> confirmIds = new ArrayList<>();
        for (String id : current) {
            if (sysAttachmentService.getById(id) != null) {
                confirmIds.add(id);
            }
        }
        if (removed.isEmpty() && confirmIds.isEmpty()) {
            return;
        }
        sysAttachmentService.confirms(
                removed.isEmpty() ? null : removed.toArray(new String[0]),
                confirmIds.isEmpty() ? null : confirmIds.toArray(new String[0])
        );
    }

    private List<String> splitIds(String raw) {
        List<String> ids = new ArrayList<>();
        if (StringUtils.isBlank(raw)) {
            return ids;
        }
        for (String part : raw.split("[,;]")) {
            if (StringUtils.isNotBlank(part) && !ids.contains(part.trim())) {
                ids.add(part.trim());
            }
        }
        return ids;
    }

    private String joinIds(List<String> ids) {
        if (ids == null || ids.isEmpty()) {
            return null;
        }
        return StringUtils.join(ids.iterator(), ",");
    }

    private String blankToNull(String value) {
        return StringUtils.isBlank(value) ? null : value.trim();
    }
}
