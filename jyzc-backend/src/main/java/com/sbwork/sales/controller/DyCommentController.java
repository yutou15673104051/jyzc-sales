package com.sbwork.sales.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sbwork.base.form.ReturnForm;
import com.sbwork.base.form.ReturnPage;
import com.sbwork.sales.form.DyCommentConfigForm;
import com.sbwork.sales.form.DyCommentForm;
import com.sbwork.sales.form.DyCommentRefreshForm;
import com.sbwork.sales.form.DyCommentRefreshProgressForm;
import com.sbwork.sales.searchForm.DyCommentSearchForm;
import com.sbwork.sales.service.DyCommentService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.apache.commons.lang.StringUtils;
import org.springframework.stereotype.Controller;
import org.springframework.util.StreamUtils;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import java.nio.charset.StandardCharsets;
import java.util.ArrayList;
import java.util.List;

/**
 * 评论监控：保存评论 curl，刷新监控池里的一级评论。
 */
@Api(tags = "评论监控")
@Controller
@RequestMapping("sales/dyComment")
public class DyCommentController {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    @Resource
    private DyCommentService dyCommentService;

    @ApiOperation(value = "已保存的评论，按评论时间倒序")
    @PostMapping("/list")
    @ResponseBody
    public ReturnForm<ReturnPage<DyCommentForm>> list(DyCommentSearchForm searchForm) {
        List<DyCommentForm> rows = dyCommentService.listPageBySearchForm(searchForm);
        return new ReturnForm<ReturnPage<DyCommentForm>>(
                new ReturnPage<DyCommentForm>(searchForm.getTotal(), rows));
    }

    @ApiOperation(value = "未删除评论里的未读条数")
    @PostMapping("/unreadCount")
    @ResponseBody
    public ReturnForm<Integer> unreadCount() {
        return new ReturnForm<Integer>(dyCommentService.unreadCount());
    }

    @ApiOperation(value = "删除评论")
    @PostMapping("/remove")
    @ResponseBody
    public ReturnForm<String> remove(@RequestParam("keyIds") String[] keyIds) {
        dyCommentService.remove(keyIds);
        return new ReturnForm<String>("成功删除");
    }

    @ApiOperation(value = "批量标为已读")
    @PostMapping("/read")
    @ResponseBody
    public ReturnForm<String> markRead(HttpServletRequest request) {
        try {
            dyCommentService.markRead(readIds(request));
            return new ReturnForm<String>("已标为已读");
        } catch (IllegalArgumentException ex) {
            ReturnForm<String> failed = new ReturnForm<String>(false);
            failed.setErrorMessage(ex.getMessage());
            return failed;
        }
    }

    @ApiOperation(value = "变更评论状态")
    @PostMapping("/status")
    @ResponseBody
    public ReturnForm<String> changeStatus(@RequestParam(value = "id", required = false) String id,
                                            @RequestParam(value = "status", required = false) String status,
                                            HttpServletRequest request) {
        try {
            String[] fields = readStatus(id, status, request);
            dyCommentService.changeStatus(fields[0], fields[1]);
            return new ReturnForm<String>("已更新");
        } catch (IllegalArgumentException ex) {
            ReturnForm<String> failed = new ReturnForm<String>(false);
            failed.setErrorMessage(ex.getMessage());
            return failed;
        }
    }

    @ApiOperation(value = "已保存的评论 curl 摘要")
    @PostMapping("/curlInfo")
    @ResponseBody
    public ReturnForm<DyCommentConfigForm> curlInfo() {
        return new ReturnForm<DyCommentConfigForm>(dyCommentService.curlInfo());
    }

    @ApiOperation(value = "保存评论列表 curl")
    @PostMapping("/curl")
    @ResponseBody
    public ReturnForm<DyCommentConfigForm> saveCurl(@RequestParam(value = "curl", required = false) String curl,
                                                     HttpServletRequest request) {
        try {
            return new ReturnForm<DyCommentConfigForm>(dyCommentService.saveCurl(readCurl(curl, request)));
        } catch (IllegalArgumentException ex) {
            ReturnForm<DyCommentConfigForm> failed = new ReturnForm<DyCommentConfigForm>(false);
            failed.setErrorMessage(ex.getMessage());
            return failed;
        }
    }

    @ApiOperation(value = "刷新进行中的进度：已完成视频数 / 监控池总数")
    @PostMapping("/refreshProgress")
    @ResponseBody
    public ReturnForm<DyCommentRefreshProgressForm> refreshProgress() {
        return new ReturnForm<DyCommentRefreshProgressForm>(dyCommentService.refreshProgress());
    }

    @ApiOperation(value = "刷新执行统计：今天次数、最后时间、当天累计新增")
    @PostMapping("/refreshStat")
    @ResponseBody
    public ReturnForm<DyCommentRefreshForm> refreshStat() {
        return new ReturnForm<DyCommentRefreshForm>(dyCommentService.refreshStat());
    }

    @ApiOperation(value = "中断正在进行的评论刷新，已经入库的评论保留")
    @PostMapping("/cancelRefresh")
    @ResponseBody
    public ReturnForm<String> cancelRefresh() {
        dyCommentService.cancelRefresh();
        return new ReturnForm<String>("已停止拉取");
    }

    @ApiOperation(value = "按监控池刷新一级评论，每个视频最多 20 页")
    @PostMapping("/refresh")
    @ResponseBody
    public ReturnForm<DyCommentRefreshForm> refresh() {
        try {
            return new ReturnForm<DyCommentRefreshForm>(dyCommentService.refresh());
        } catch (IllegalArgumentException ex) {
            DyCommentRefreshForm failed = new DyCommentRefreshForm();
            failed.setError(ex.getMessage());
            return new ReturnForm<DyCommentRefreshForm>(failed);
        }
    }

    private String readCurl(String curl, HttpServletRequest request) {
        if (StringUtils.isNotBlank(curl)) {
            return curl;
        }
        try {
            String body = StreamUtils.copyToString(request.getInputStream(), StandardCharsets.UTF_8);
            if (StringUtils.isBlank(body)) {
                return "";
            }
            String trimmed = body.trim();
            if (trimmed.startsWith("{")) {
                return MAPPER.readTree(trimmed).path("curl").asText("");
            }
            return trimmed;
        } catch (Exception ex) {
            return "";
        }
    }

    private String[] readIds(HttpServletRequest request) {
        List<String> ids = new ArrayList<String>();
        String[] values = request.getParameterValues("ids");
        if (values != null) {
            for (String value : values) {
                addId(ids, value);
            }
        }
        if (!ids.isEmpty()) {
            return ids.toArray(new String[ids.size()]);
        }
        try {
            String body = StreamUtils.copyToString(request.getInputStream(), StandardCharsets.UTF_8);
            if (StringUtils.isBlank(body) || !body.trim().startsWith("{")) {
                return new String[0];
            }
            JsonNode node = MAPPER.readTree(body.trim()).path("ids");
            if (node.isArray()) {
                for (JsonNode item : node) {
                    addId(ids, item.asText(""));
                }
            } else {
                addId(ids, node.asText(""));
            }
        } catch (Exception ex) {
            return new String[0];
        }
        return ids.toArray(new String[ids.size()]);
    }

    private void addId(List<String> ids, String value) {
        if (StringUtils.isBlank(value)) {
            return;
        }
        String text = value.trim();
        if (text.startsWith("[")) {
            try {
                JsonNode node = MAPPER.readTree(text);
                if (node.isArray()) {
                    for (JsonNode item : node) {
                        addId(ids, item.asText(""));
                    }
                    return;
                }
            } catch (Exception ex) {
                return;
            }
        }
        if (text.indexOf(',') >= 0) {
            for (String part : text.split(",")) {
                if (StringUtils.isNotBlank(part)) {
                    ids.add(part.trim());
                }
            }
            return;
        }
        ids.add(text);
    }

    private String[] readStatus(String id, String status, HttpServletRequest request) {
        if (StringUtils.isNotBlank(id) || StringUtils.isNotBlank(status)) {
            return new String[]{id == null ? "" : id.trim(), status == null ? "" : status.trim()};
        }
        try {
            String body = StreamUtils.copyToString(request.getInputStream(), StandardCharsets.UTF_8);
            if (StringUtils.isBlank(body) || !body.trim().startsWith("{")) {
                return new String[]{"", ""};
            }
            JsonNode node = MAPPER.readTree(body.trim());
            return new String[]{node.path("id").asText("").trim(), node.path("status").asText("").trim()};
        } catch (Exception ex) {
            return new String[]{"", ""};
        }
    }
}
