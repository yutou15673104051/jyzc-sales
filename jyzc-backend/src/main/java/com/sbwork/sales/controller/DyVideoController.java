package com.sbwork.sales.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sbwork.base.form.ReturnForm;
import com.sbwork.base.form.ReturnPage;
import com.sbwork.sales.form.DyVideoForm;
import com.sbwork.sales.form.DyVideoImportForm;
import com.sbwork.sales.searchForm.DyVideoSearchForm;
import com.sbwork.sales.service.DyVideoService;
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
 * 粘贴抖音综合搜索 curl，请求后把视频入库。
 */
@Api(tags = "抖音视频")
@Controller
@RequestMapping("sales/dyVideo")
public class DyVideoController {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    @Resource
    private DyVideoService dyVideoService;

    @ApiOperation(value = "已保存的视频，按发布时间倒序")
    @PostMapping("/list")
    @ResponseBody
    public ReturnForm<ReturnPage<DyVideoForm>> list(DyVideoSearchForm searchForm) {
        List<DyVideoForm> rows = dyVideoService.listPageBySearchForm(searchForm);
        return new ReturnForm<ReturnPage<DyVideoForm>>(
                new ReturnPage<DyVideoForm>(searchForm.getTotal(), rows));
    }

    @ApiOperation(value = "变更联系状态")
    @PostMapping("/status")
    @ResponseBody
    public ReturnForm<String> changeStatus(@RequestParam(value = "id", required = false) String id,
                                            @RequestParam(value = "status", required = false) String status,
                                            HttpServletRequest request) {
        try {
            String[] fields = readStatus(id, status, request);
            dyVideoService.changeStatus(fields[0], fields[1]);
            return new ReturnForm<String>("已更新");
        } catch (IllegalArgumentException ex) {
            ReturnForm<String> failed = new ReturnForm<String>(false);
            failed.setErrorMessage(ex.getMessage());
            return failed;
        }
    }

    @ApiOperation(value = "逻辑删除，列表不再显示。可传单条 id，也可传多条 ids")
    @PostMapping("/remove")
    @ResponseBody
    public ReturnForm<String> remove(@RequestParam(value = "id", required = false) String id,
                                      HttpServletRequest request) {
        try {
            dyVideoService.remove(readRemoveIds(id, request));
            return new ReturnForm<String>("已移除");
        } catch (IllegalArgumentException ex) {
            ReturnForm<String> failed = new ReturnForm<String>(false);
            failed.setErrorMessage(ex.getMessage());
            return failed;
        }
    }

    @ApiOperation(value = "用粘贴的 curl 搜索并保存")
    @PostMapping("/import")
    @ResponseBody
    public ReturnForm<DyVideoImportForm> importVideos(@RequestParam(value = "curl", required = false) String curl,
                                                       @RequestParam(value = "keyword", required = false) String keyword,
                                                       HttpServletRequest request) {
        try {
            String[] fields = readFields(curl, keyword, request);
            return new ReturnForm<DyVideoImportForm>(dyVideoService.importCurl(fields[0], fields[1]));
        } catch (IllegalArgumentException ex) {
            DyVideoImportForm failed = new DyVideoImportForm();
            failed.setError(ex.getMessage());
            return new ReturnForm<DyVideoImportForm>(failed);
        }
    }

    private String[] readRemoveIds(String id, HttpServletRequest request) {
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
        if (StringUtils.isNotBlank(id)) {
            return new String[]{id.trim()};
        }
        try {
            String body = StreamUtils.copyToString(request.getInputStream(), StandardCharsets.UTF_8);
            if (StringUtils.isBlank(body) || !body.trim().startsWith("{")) {
                return new String[0];
            }
            JsonNode node = MAPPER.readTree(body.trim());
            JsonNode list = node.path("ids");
            if (list.isArray()) {
                for (JsonNode item : list) {
                    addId(ids, item.asText(""));
                }
            } else {
                addId(ids, list.asText(""));
            }
            if (ids.isEmpty()) {
                addId(ids, node.path("id").asText(""));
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

    private String[] readFields(String curl, String keyword, HttpServletRequest request) {
        if (StringUtils.isNotBlank(curl)) {
            return new String[]{curl, keyword == null ? "" : keyword};
        }
        try {
            String body = StreamUtils.copyToString(request.getInputStream(), StandardCharsets.UTF_8);
            if (StringUtils.isBlank(body)) {
                return new String[]{"", ""};
            }
            String trimmed = body.trim();
            if (trimmed.startsWith("{")) {
                JsonNode node = MAPPER.readTree(trimmed);
                return new String[]{node.path("curl").asText(""), node.path("keyword").asText("")};
            }
            return new String[]{trimmed, keyword == null ? "" : keyword};
        } catch (Exception ex) {
            return new String[]{"", ""};
        }
    }
}
