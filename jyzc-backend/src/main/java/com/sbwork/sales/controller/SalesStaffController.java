package com.sbwork.sales.controller;

import com.sbwork.base.controller.BaseController;
import com.sbwork.base.form.ReturnForm;
import com.sbwork.base.form.ReturnPage;
import com.sbwork.sales.form.SalesStaffForm;
import com.sbwork.sales.searchForm.SalesStaffSearchForm;
import com.sbwork.sales.service.SalesStaffService;
import com.sbwork.sys.form.SysAttachmentForm;
import com.sbwork.sys.service.SysAttachmentService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;
import org.springframework.web.multipart.MultipartFile;

import javax.annotation.Resource;
import java.util.List;

/**
 * 销售人员名录
 */
@Api(tags = "销售人员名录")
@Controller
@RequestMapping("sales/staff")
public class SalesStaffController extends BaseController {

    @Resource
    private SalesStaffService salesStaffService;

    @Resource
    private SysAttachmentService sysAttachmentService;

    @ApiOperation(value = "按id获取")
    @PostMapping(value = "/get")
    @ResponseBody
    public ReturnForm<SalesStaffForm> get(@RequestParam("id") String id) {
        return new ReturnForm<>(salesStaffService.getById(id));
    }

    @ApiOperation(value = "分页列表")
    @PostMapping(value = "/list")
    @ResponseBody
    public ReturnForm<ReturnPage<SalesStaffForm>> list(SalesStaffSearchForm searchForm) {
        List<SalesStaffForm> result = salesStaffService.listPageBySearchForm(searchForm);
        return new ReturnForm<>(new ReturnPage<>(searchForm.getTotal(), result));
    }

    @ApiOperation(value = "新增或修改")
    @PostMapping(value = "/commit")
    @ResponseBody
    public ReturnForm<SalesStaffForm> commit(SalesStaffForm form) {
        return new ReturnForm<>(salesStaffService.commit(form));
    }

    @ApiOperation(value = "删除")
    @PostMapping(value = "/remove")
    @ResponseBody
    public ReturnForm<String> remove(@RequestParam("keyIds") String[] keyIds) {
        salesStaffService.remove(keyIds);
        return new ReturnForm<>("成功删除");
    }

    @ApiOperation(value = "上传照片")
    @PostMapping(value = "/uploadAttachment")
    @ResponseBody
    public ReturnForm<SysAttachmentForm> uploadAttachment(@RequestParam("file") MultipartFile file) {
        return new ReturnForm<>(sysAttachmentService.upload(file));
    }
}
