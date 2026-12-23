package com.sbwork.sales.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sbwork.base.form.ReturnForm;
import com.sbwork.base.form.ReturnPage;
import com.sbwork.sales.form.DyCollectionImportForm;
import com.sbwork.sales.form.DyMonitorBatchForm;
import com.sbwork.sales.form.DyMonitorForm;
import com.sbwork.sales.searchForm.DyMonitorSearchForm;
import com.sbwork.sales.service.DyMonitorService;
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
 * 监控池：加入、移出、列表。
 */
@Api(tags = "监控池")
@Controller
@RequestMapping("sales/dyMonitor")
public class DyMonitorController {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    @Resource
    private DyMonitorService dyMonitorService;

    @ApiOperation(value = "监控池，按加入时间倒序")
    @PostMapping("/list")
    @ResponseBody
    public ReturnForm<ReturnPage<DyMonitorForm>> list(DyMonitorSearchForm searchForm) {
        List<DyMonitorForm> rows = dyMonitorService.listPageBySearchForm(searchForm);
        return new ReturnForm<ReturnPage<DyMonitorForm>>(
                new ReturnPage<DyMonitorForm>(searchForm.getTotal(), rows));
    }

    @ApiOperation(value = "把已入库的抖音视频加入监控池")
    @PostMapping("/add")
    @ResponseBody
    public ReturnForm<String> add(@RequestParam(value = "id", required = false) String id,
                                   HttpServletRequest request) {
        try {
            dyMonitorService.add(readId(id, request));
            return new ReturnForm<String>("已加入监控池");
        } catch (IllegalArgumentException ex) {
            ReturnForm<String> failed = new ReturnForm<String>(false);
            failed.setErrorMessage(ex.getMessage());
            return failed;
        }
    }

    @ApiOperation(value = "把多条已入库的抖音视频加入监控池，已在池里的跳过")
    @PostMapping("/batchAdd")
    @ResponseBody
    public ReturnForm<DyMonitorBatchForm> batchAdd(HttpServletRequest request) {
        try {
            return new ReturnForm<DyMonitorBatchForm>(dyMonitorService.addBatch(readIds(request)));
        } catch (IllegalArgumentException ex) {
            ReturnForm<DyMonitorBatchForm> failed = new ReturnForm<DyMonitorBatchForm>(false);
            failed.setErrorMessage(ex.getMessage());
            return failed;
        }
    }

    @ApiOperation(value = "按收藏列表 curl 导入监控池，已在池里的跳过")
    @PostMapping("/importCollection")
    @ResponseBody
    public ReturnForm<DyCollectionImportForm> importCollection(@RequestParam(value = "curl", required = false) String curl,
                                                                HttpServletRequest request) {
        try {
            return new ReturnForm<DyCollectionImportForm>(dyMonitorService.importCollection(readCurl(curl, request)));
        } catch (IllegalArgumentException ex) {
            ReturnForm<DyCollectionImportForm> failed = new ReturnForm<DyCollectionImportForm>(false);
            failed.setErrorMessage(ex.getMessage());
            return failed;
        }
    }

    @ApiOperation(value = "移出监控池，并删除该视频已入库的评论")
    @PostMapping("/remove")
    @ResponseBody
    public ReturnForm<String> remove(@RequestParam(value = "id", required = false) String id,
                                      HttpServletRequest request) {
        try {
            dyMonitorService.remove(readId(id, request));
            return new ReturnForm<String>("已移出监控池");
        } catch (IllegalArgumentException ex) {
            ReturnForm<String> failed = new ReturnForm<String>(false);
            failed.setErrorMessage(ex.getMessage());
            return failed;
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

    private String readId(String id, HttpServletRequest request) {
        if (StringUtils.isNotBlank(id)) {
            return id.trim();
        }
        try {
            String body = StreamUtils.copyToString(request.getInputStream(), StandardCharsets.UTF_8);
            if (StringUtils.isBlank(body) || !body.trim().startsWith("{")) {
                return "";
            }
            JsonNode node = MAPPER.readTree(body.trim());
            String value = node.path("id").asText("").trim();
            if (!value.isEmpty()) {
                return value;
            }
            return node.path("sourceId").asText("").trim();
        } catch (Exception ex) {
            return "";
        }
    }
}
