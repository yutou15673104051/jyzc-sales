package com.sbwork.sciencepopularization.controller;

import com.sbwork.attachment.service.LocalAttachmentReadService;
import com.sbwork.base.controller.BaseController;
import com.sbwork.base.form.ReturnForm;
import com.sbwork.base.form.ReturnPage;
import com.sbwork.sciencepopularization.form.ScienceExamResultForm;
import com.sbwork.sciencepopularization.form.ScienceQuestionForm;
import com.sbwork.sciencepopularization.form.ScienceQuestionPublicForm;
import com.sbwork.sciencepopularization.searchForm.ScienceQuestionSearchForm;
import com.sbwork.sciencepopularization.service.ScienceQuestionService;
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
import java.util.List;

/**
 * 科普题库
 */
@Api(tags = "科普题库接口")
@Controller
@RequestMapping("scienceEdu/question")
public class ScienceQuestionController extends BaseController {

    @Resource
    private ScienceQuestionService scienceQuestionService;

    @Resource
    private SysAttachmentService sysAttachmentService;

    @Resource
    private LocalAttachmentReadService localAttachmentReadService;

    @ApiOperation(value = "按id获取")
    @PostMapping(value = "/get")
    @ResponseBody
    public ReturnForm<ScienceQuestionForm> get(@RequestParam("id") String id) {
        return new ReturnForm<>(scienceQuestionService.getById(id));
    }

    @ApiOperation(value = "分页列表")
    @PostMapping(value = "/list")
    @ResponseBody
    public ReturnForm<ReturnPage<ScienceQuestionForm>> list(ScienceQuestionSearchForm searchForm) {
        List<ScienceQuestionForm> result = scienceQuestionService.listPageBySearchForm(searchForm);
        return new ReturnForm<>(new ReturnPage<>(searchForm.getTotal(), result));
    }

    @ApiOperation(value = "新增或修改")
    @PostMapping(value = "/commit")
    @ResponseBody
    public ReturnForm<ScienceQuestionForm> commit(ScienceQuestionForm form) {
        return new ReturnForm<>(scienceQuestionService.commit(form));
    }

    @ApiOperation(value = "删除")
    @PostMapping(value = "/remove")
    @ResponseBody
    public ReturnForm<String> remove(@RequestParam("keyIds") String[] keyIds) {
        scienceQuestionService.remove(keyIds);
        return new ReturnForm<>("成功删除");
    }

    @ApiOperation(value = "批量启用")
    @PostMapping(value = "/batchEnable")
    @ResponseBody
    public ReturnForm<String> batchEnable(@RequestParam("keyIds") String[] keyIds) {
        scienceQuestionService.updateStatus(keyIds, ScienceQuestionService.STATUS_ON);
        return new ReturnForm<>("批量启用成功");
    }

    @ApiOperation(value = "批量停用")
    @PostMapping(value = "/batchDisable")
    @ResponseBody
    public ReturnForm<String> batchDisable(@RequestParam("keyIds") String[] keyIds) {
        scienceQuestionService.updateStatus(keyIds, ScienceQuestionService.STATUS_OFF);
        return new ReturnForm<>("批量停用成功");
    }

    @ApiOperation(value = "随机抽题，最多10道，不返回答案")
    @PostMapping(value = "/draw")
    @ResponseBody
    public ReturnForm<List<ScienceQuestionPublicForm>> draw(
            @RequestParam(value = "size", required = false) Integer size) {
        return new ReturnForm<>(scienceQuestionService.draw(size));
    }

    @ApiOperation(value = "判分，不保存答题记录")
    @PostMapping(value = "/grade")
    @ResponseBody
    public ReturnForm<ScienceExamResultForm> grade(@RequestParam("payload") String payload) {
        return new ReturnForm<>(scienceQuestionService.grade(payload));
    }

    @ApiOperation(value = "上传题干图片或视频")
    @PostMapping(value = "/uploadAttachment")
    @ResponseBody
    public ReturnForm<SysAttachmentForm> uploadAttachment(@RequestParam("file") MultipartFile file) {
        return new ReturnForm<>(sysAttachmentService.upload(file));
    }

    @ApiOperation(value = "读取题干媒体，视频支持分段")
    @GetMapping(value = "/readAttachment/{id}")
    public void readAttachment(@PathVariable("id") String id, HttpServletRequest request, HttpServletResponse response) {
        if (!loggedIn() && !scienceQuestionService.isPublicMedia(id)) {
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
}
