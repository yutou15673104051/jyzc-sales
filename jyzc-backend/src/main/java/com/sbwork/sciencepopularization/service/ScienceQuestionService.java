package com.sbwork.sciencepopularization.service;

import com.sbwork.base.service.BaseService;
import com.sbwork.sciencepopularization.convert.ScienceQuestionConvert;
import com.sbwork.sciencepopularization.entity.ScienceQuestion;
import com.sbwork.sciencepopularization.form.ScienceExamResultForm;
import com.sbwork.sciencepopularization.form.ScienceQuestionForm;
import com.sbwork.sciencepopularization.form.ScienceQuestionPublicForm;
import com.sbwork.sciencepopularization.persistence.ScienceQuestionMapper;
import com.sbwork.sciencepopularization.searchForm.ScienceQuestionSearchForm;
import com.sbwork.sys.service.SysAttachmentService;
import org.apache.commons.lang.StringUtils;
import org.springframework.stereotype.Service;
import org.springframework.transaction.annotation.Transactional;

import javax.annotation.Resource;
import java.util.ArrayList;
import java.util.Collections;
import java.util.List;

/**
 * 科普题库。抽题和判分都不写答题记录。
 */
@Service
public class ScienceQuestionService implements BaseService<ScienceQuestionSearchForm, ScienceQuestionForm> {

    public static final String STATUS_ON = "启用";
    public static final String STATUS_OFF = "停用";
    public static final String MEDIA_NONE = "无";
    public static final int DRAW_SIZE = 10;
    public static final int SCORE_EACH = 10;

    @Resource
    private ScienceQuestionMapper scienceQuestionMapper;

    @Resource
    private ScienceQuestionConvert scienceQuestionConvert;

    @Resource
    private SysAttachmentService sysAttachmentService;

    public ScienceQuestionForm getById(String id) {
        return scienceQuestionConvert.convertToForm(scienceQuestionMapper.getByKeyId(id));
    }

    /**
     * 附件是否属于启用中的题目。
     */
    public boolean isPublicMedia(String fileId) {
        if (StringUtils.isBlank(fileId)) {
            return false;
        }
        String target = fileId.trim();
        ScienceQuestionSearchForm searchForm = new ScienceQuestionSearchForm();
        searchForm.setDeleteFlag(false);
        searchForm.setStatus(STATUS_ON);
        searchForm.setSearchAll(true);
        List<ScienceQuestionForm> list = listPageBySearchForm(searchForm);
        for (ScienceQuestionForm item : list) {
            if (item != null && target.equals(StringUtils.trimToEmpty(item.getMediaFile()))) {
                return true;
            }
        }
        return false;
    }

    @Override
    public List<ScienceQuestionForm> listPageBySearchForm(ScienceQuestionSearchForm searchForm) {
        if (searchForm.getDeleteFlag() == null) {
            searchForm.setDeleteFlag(false);
        }
        List<ScienceQuestion> list = scienceQuestionMapper.getBySearchForm(searchForm);
        return scienceQuestionConvert.convertToFormList(list);
    }

    @Override
    @Transactional(transactionManager = "transactionManager", rollbackFor = Exception.class)
    public ScienceQuestionForm commit(ScienceQuestionForm form) {
        if (form.getDeleteFlag() == null) {
            form.setDeleteFlag(false);
        }
        if (StringUtils.isBlank(form.getStatus())) {
            form.setStatus(STATUS_ON);
        }
        if (StringUtils.isBlank(form.getMediaType()) || MEDIA_NONE.equals(form.getMediaType())) {
            form.setMediaType(MEDIA_NONE);
            form.setMediaFile(null);
        } else {
            form.setMediaFile(blankToNull(form.getMediaFile()));
        }
        String previousFile = null;
        ScienceQuestion entity = scienceQuestionConvert.convertToEntity(form);
        if (StringUtils.isBlank(entity.getId())) {
            entity.setId(null);
            if (entity.getVersion() == null) {
                entity.setVersion(0);
            }
            scienceQuestionMapper.insert(entity);
        } else {
            ScienceQuestion old = scienceQuestionMapper.getByKeyId(entity.getId());
            if (old != null) {
                previousFile = old.getMediaFile();
            }
            scienceQuestionMapper.update(entity);
        }
        confirmFile(previousFile, entity.getMediaFile());
        return scienceQuestionConvert.convertToForm(entity);
    }

    /**
     * 批量改状态，只更新选中题目的启用或停用。
     */
    @Transactional(transactionManager = "transactionManager", rollbackFor = Exception.class)
    public void updateStatus(String[] ids, String status) {
        if (ids == null || (!STATUS_ON.equals(status) && !STATUS_OFF.equals(status))) {
            return;
        }
        for (String id : ids) {
            if (StringUtils.isBlank(id)) {
                continue;
            }
            ScienceQuestion old = scienceQuestionMapper.getByKeyId(id.trim());
            if (old == null || Boolean.TRUE.equals(old.getDeleteFlag()) || status.equals(old.getStatus())) {
                continue;
            }
            old.setStatus(status);
            scienceQuestionMapper.update(old);
        }
    }

    @Override
    public void remove(String... ids) {
        for (String id : ids) {
            ScienceQuestion old = scienceQuestionMapper.getByKeyId(id);
            if (old != null) {
                confirmFile(old.getMediaFile(), null);
            }
            scienceQuestionMapper.deleteByKeyId(id);
        }
    }

    /**
     * 从启用题目里随机抽，最多 10 道。题库不够就有多少抽多少。
     */
    public List<ScienceQuestionPublicForm> draw(Integer size) {
        int limit = size == null || size < 1 ? DRAW_SIZE : Math.min(size, DRAW_SIZE);
        ScienceQuestionSearchForm searchForm = new ScienceQuestionSearchForm();
        searchForm.setDeleteFlag(false);
        searchForm.setStatus(STATUS_ON);
        searchForm.setSearchAll(true);
        List<ScienceQuestionForm> all = listPageBySearchForm(searchForm);
        List<ScienceQuestionForm> usable = new ArrayList<>();
        for (ScienceQuestionForm item : all) {
            if (item != null && StringUtils.isNotBlank(item.getStem()) && item.getAnswerIndex() != null) {
                usable.add(item);
            }
        }
        Collections.shuffle(usable);
        if (usable.size() > limit) {
            usable = usable.subList(0, limit);
        }
        List<ScienceQuestionPublicForm> result = new ArrayList<>();
        for (ScienceQuestionForm item : usable) {
            result.add(toPublic(item));
        }
        return result;
    }

    /**
     * 按题库正确答案判分。payload 形如 [{"id":"...","selected":0}]。不保存记录。
     */
    public ScienceExamResultForm grade(String payload) {
        ScienceExamResultForm result = new ScienceExamResultForm();
        List<AnswerLine> lines = parsePayload(payload);
        int correct = 0;
        for (AnswerLine line : lines) {
            ScienceQuestionForm question = StringUtils.isBlank(line.id) ? null : getById(line.id);
            ScienceExamResultForm.Item item = new ScienceExamResultForm.Item();
            if (question == null) {
                item.setId(line.id);
                item.setStem("题目已不存在");
                item.setSelected(line.selected);
                item.setRight(false);
                result.getItems().add(item);
                continue;
            }
            boolean right = question.getAnswerIndex() != null && question.getAnswerIndex().equals(line.selected);
            if (right) {
                correct++;
            }
            item.setId(question.getId());
            item.setStem(question.getStem());
            item.setMediaType(question.getMediaType());
            item.setMediaFile(question.getMediaFile());
            item.setOptionA(question.getOptionA());
            item.setOptionB(question.getOptionB());
            item.setOptionC(question.getOptionC());
            item.setOptionD(question.getOptionD());
            item.setSelected(line.selected);
            item.setAnswerIndex(question.getAnswerIndex());
            item.setRight(right);
            item.setExplanation(question.getExplanation());
            result.getItems().add(item);
        }
        int total = result.getItems().size();
        result.setTotal(total);
        result.setCorrect(correct);
        result.setScore(correct * SCORE_EACH);
        result.setFullScore(total * SCORE_EACH);
        return result;
    }

    private ScienceQuestionPublicForm toPublic(ScienceQuestionForm source) {
        ScienceQuestionPublicForm form = new ScienceQuestionPublicForm();
        form.setId(source.getId());
        form.setStem(source.getStem());
        form.setMediaType(source.getMediaType());
        form.setMediaFile(source.getMediaFile());
        form.setOptionA(source.getOptionA());
        form.setOptionB(source.getOptionB());
        form.setOptionC(source.getOptionC());
        form.setOptionD(source.getOptionD());
        return form;
    }

    private List<AnswerLine> parsePayload(String payload) {
        List<AnswerLine> lines = new ArrayList<>();
        if (StringUtils.isBlank(payload)) {
            return lines;
        }
        String raw = payload.trim();
        if (raw.startsWith("[")) {
            raw = raw.substring(1, raw.endsWith("]") ? raw.length() - 1 : raw.length());
        }
        if (StringUtils.isBlank(raw)) {
            return lines;
        }
        String[] parts = raw.split("\\},\\s*\\{");
        for (String part : parts) {
            String piece = part.replace("{", "").replace("}", "");
            AnswerLine line = new AnswerLine();
            for (String field : piece.split(",")) {
                int colon = field.indexOf(':');
                if (colon < 0) {
                    continue;
                }
                String key = field.substring(0, colon).replace("\"", "").trim();
                String value = field.substring(colon + 1).replace("\"", "").trim();
                if ("id".equals(key) || "questionId".equals(key)) {
                    line.id = value;
                } else if ("selected".equals(key) || "optionIndex".equals(key)) {
                    try {
                        line.selected = Integer.valueOf(value);
                    } catch (NumberFormatException ignored) {
                        line.selected = null;
                    }
                }
            }
            if (StringUtils.isNotBlank(line.id)) {
                lines.add(line);
            }
        }
        return lines;
    }

    private void confirmFile(String previousFile, String currentFile) {
        List<String> removed = new ArrayList<>();
        List<String> confirmIds = new ArrayList<>();
        if (StringUtils.isNotBlank(previousFile) && !previousFile.equals(currentFile)) {
            removed.add(previousFile.trim());
        }
        if (StringUtils.isNotBlank(currentFile) && sysAttachmentService.getById(currentFile.trim()) != null) {
            confirmIds.add(currentFile.trim());
        }
        if (removed.isEmpty() && confirmIds.isEmpty()) {
            return;
        }
        sysAttachmentService.confirms(
                removed.isEmpty() ? null : removed.toArray(new String[0]),
                confirmIds.isEmpty() ? null : confirmIds.toArray(new String[0])
        );
    }

    private String blankToNull(String value) {
        return StringUtils.isBlank(value) ? null : value.trim();
    }

    private static class AnswerLine {
        private String id;
        private Integer selected;
    }
}
