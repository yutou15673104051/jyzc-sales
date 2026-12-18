package com.sbwork.sales.controller;

import com.fasterxml.jackson.databind.JsonNode;
import com.fasterxml.jackson.databind.ObjectMapper;
import com.sbwork.base.form.ReturnForm;
import com.sbwork.base.form.ReturnPage;
import com.sbwork.sales.searchForm.XhsNoteSearchForm;
import com.sbwork.sales.form.XhsNoteForm;
import com.sbwork.sales.form.XhsNoteImportForm;
import com.sbwork.sales.service.XhsNoteService;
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
import java.util.List;
/**
 * 粘贴小红书搜索 curl，请求后把笔记入库。
 */
@Api(tags = "小红书笔记")
@Controller
@RequestMapping("sales/xhsNote")
public class XhsNoteController {

    private static final ObjectMapper MAPPER = new ObjectMapper();

    @Resource
    private XhsNoteService xhsNoteService;

    @ApiOperation(value = "已保存的笔记，按发布时间倒序")
    @PostMapping("/list")
    @ResponseBody
    public ReturnForm<ReturnPage<XhsNoteForm>> list(XhsNoteSearchForm searchForm) {
        List<XhsNoteForm> rows = xhsNoteService.listPageBySearchForm(searchForm);
        return new ReturnForm<ReturnPage<XhsNoteForm>>(
                new ReturnPage<XhsNoteForm>(searchForm.getTotal(), rows));
    }

    @ApiOperation(value = "变更联系状态")
    @PostMapping("/status")
    @ResponseBody
    public ReturnForm<String> changeStatus(@RequestParam(value = "id", required = false) String id,
                                            @RequestParam(value = "status", required = false) String status,
                                            HttpServletRequest request) {
        try {
            String[] fields = readStatus(id, status, request);
            xhsNoteService.changeStatus(fields[0], fields[1]);
            return new ReturnForm<String>("已更新");
        } catch (IllegalArgumentException ex) {
            ReturnForm<String> failed = new ReturnForm<String>(false);
            failed.setErrorMessage(ex.getMessage());
            return failed;
        }
    }

    @ApiOperation(value = "逻辑删除，列表不再显示")
    @PostMapping("/remove")
    @ResponseBody
    public ReturnForm<String> remove(@RequestParam(value = "id", required = false) String id,
                                      HttpServletRequest request) {
        try {
            xhsNoteService.remove(readId(id, request));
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
    public ReturnForm<XhsNoteImportForm> importNotes(@RequestParam(value = "curl", required = false) String curl,
                                                      @RequestParam(value = "keyword", required = false) String keyword,
                                                      HttpServletRequest request) {
        try {
            String[] fields = readFields(curl, keyword, request);
            return new ReturnForm<XhsNoteImportForm>(xhsNoteService.importCurl(fields[0], fields[1]));
        } catch (IllegalArgumentException ex) {
            XhsNoteImportForm failed = new XhsNoteImportForm();
            failed.setError(ex.getMessage());
            return new ReturnForm<XhsNoteImportForm>(failed);
        }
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
            return MAPPER.readTree(body.trim()).path("id").asText("").trim();
        } catch (Exception ex) {
            return "";
        }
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
