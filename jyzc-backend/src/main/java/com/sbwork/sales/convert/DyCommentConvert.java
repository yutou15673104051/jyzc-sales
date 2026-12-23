package com.sbwork.sales.convert;

import com.sbwork.base.convert.BaseConvert;
import com.sbwork.sales.entity.DyComment;
import com.sbwork.sales.form.DyCommentForm;
import com.sbwork.sales.support.VideoPlatform;
import com.sbwork.sales.support.XhsPublishTime;
import org.springframework.stereotype.Component;

/**
 * 抖音评论转换。时间字段在库里是日期，返回给表格的是文本。
 */
@Component
public class DyCommentConvert extends BaseConvert<DyComment, DyCommentForm> {

    @Override
    protected void afterConvertToForm(DyComment entity, DyCommentForm form) {
        if (entity == null || form == null) {
            return;
        }
        form.setCommentTimeLabel(XhsPublishTime.label(entity.getCommentTime()));
        form.setNickname(entity.getNickname() == null ? "" : entity.getNickname());
        form.setContent(entity.getContent() == null ? "" : entity.getContent());
        form.setIpLocation(entity.getIpLocation() == null ? "" : entity.getIpLocation());
        form.setVideoTitle(entity.getVideoTitle() == null ? "" : entity.getVideoTitle());
        form.setVideoUrl(entity.getVideoUrl() == null ? "" : entity.getVideoUrl());
        form.setPlatform(VideoPlatform.normalize(entity.getPlatform()));
        form.setPlatformLabel(VideoPlatform.label(entity.getPlatform()));
        if (form.getStatus() == null || form.getStatus().isEmpty()) {
            form.setStatus("未读");
        }
    }

    @Override
    protected void afterConvertToEntity(DyCommentForm form, DyComment entity) {
    }
}
