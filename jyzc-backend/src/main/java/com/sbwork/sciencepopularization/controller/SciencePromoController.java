package com.sbwork.sciencepopularization.controller;

import com.sbwork.attachment.service.LocalAttachmentReadService;
import com.sbwork.base.controller.BaseController;
import com.sbwork.base.form.ReturnForm;
import com.sbwork.base.form.ReturnPage;
import com.sbwork.sciencepopularization.form.SciencePromoForm;
import com.sbwork.sciencepopularization.searchForm.SciencePromoSearchForm;
import com.sbwork.sciencepopularization.service.SciencePromoService;
import com.sbwork.login.shiro.util.SessionAttributeUtil;
import com.sbwork.sys.form.SysAttachmentForm;
import com.sbwork.sys.service.SysAttachmentService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.GetMapping;
import org.springframework.web.bind.annotation.PathVariable;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import javax.servlet.http.HttpServletRequest;
import javax.servlet.http.HttpServletResponse;
import java.util.ArrayList;
import java.util.List;

/**
 * 科普宣传材料
 */
@Api(tags = "科普宣传材料接口")
@Controller
@RequestMapping("scienceEdu/promo")
public class SciencePromoController extends BaseController {

    @Resource
    private SciencePromoService sciencePromoService;

    @Resource
    private SysAttachmentService sysAttachmentService;

    @Resource
    private LocalAttachmentReadService localAttachmentReadService;

    @ApiOperation(value = "按id获取")
    @PostMapping(value = "/get")
    @ResponseBody
    public ReturnForm<SciencePromoForm> get(@RequestParam("id") String id) {
        return new ReturnForm<>(sciencePromoService.getById(id));
    }

    @ApiOperation(value = "管理端分页列表")
    @PostMapping(value = "/list")
    @ResponseBody
    public ReturnForm<ReturnPage<SciencePromoForm>> list(SciencePromoSearchForm searchForm) {
        List<SciencePromoForm> result = sciencePromoService.listPageBySearchForm(searchForm);
        return new ReturnForm<>(new ReturnPage<>(searchForm.getTotal(), result));
    }

    @ApiOperation(value = "前台已发布列表")
    @PostMapping(value = "/listPublished")
    @ResponseBody
    public ReturnForm<List<SciencePromoForm>> listPublished(SciencePromoSearchForm searchForm) {
        return new ReturnForm<>(sciencePromoService.listPublished(searchForm));
    }

    @ApiOperation(value = "前台按id获取已发布内容")
    @PostMapping(value = "/getPublished")
    @ResponseBody
    public ReturnForm<SciencePromoForm> getPublished(@RequestParam("id") String id) {
        return new ReturnForm<>(sciencePromoService.getPublished(id));
    }

    @ApiOperation(value = "新增或修改")
    @PostMapping(value = "/commit")
    @ResponseBody
    public ReturnForm<SciencePromoForm> commit(SciencePromoForm form) {
        return new ReturnForm<>(sciencePromoService.commit(form));
    }

    @ApiOperation(value = "删除")
    @PostMapping(value = "/remove")
    @ResponseBody
    public ReturnForm<String> remove(@RequestParam("keyIds") String[] keyIds) {
        sciencePromoService.remove(keyIds);
        return new ReturnForm<>("成功删除");
    }

    @ApiOperation(value = "上传封面或正文插图")
    @PostMapping(value = "/uploadAttachment")
    @ResponseBody
    public ReturnForm<SysAttachmentForm> uploadAttachment(@RequestParam("file") MultipartFile file) {
        return new ReturnForm<>(sysAttachmentService.upload(file));
    }

    @ApiOperation(value = "读取附件")
    @GetMapping(value = "/readAttachment/{id}")
    public void readAttachment(@PathVariable("id") String id, HttpServletRequest request, HttpServletResponse response) {
        if (!loggedIn() && !sciencePromoService.isPublishedAttachment(id)) {
            response.setStatus(HttpServletResponse.SC_NOT_FOUND);
            return;
        }
        localAttachmentReadService.read(id, request, response);
    }

    private boolean loggedIn() {
        try {
            return SessionAttributeUtil.getSessionUser() != null;
        } catch (Exception ex) {
            return false;
        }
    }

    @ApiOperation(value = "按附件id批量查询")
    @PostMapping(value = "/getAttachments")
    @ResponseBody
    public ReturnForm<List<SysAttachmentForm>> getAttachments(
            @RequestParam(value = "attachmentIds", required = false) String[] attachmentIds) {
        if (attachmentIds == null || attachmentIds.length == 0) {
            return new ReturnForm<>(new ArrayList<>());
        }
        List<SysAttachmentForm> list = sysAttachmentService.gets(attachmentIds);
        return new ReturnForm<>(list == null ? new ArrayList<>() : list);
    }
}
