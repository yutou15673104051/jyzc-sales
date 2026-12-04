package com.sbwork.sales.controller;

import com.sbwork.base.controller.BaseController;
import com.sbwork.base.form.ReturnForm;
import com.sbwork.base.form.ReturnPage;
import com.sbwork.sales.form.SalesEstateForm;
import com.sbwork.sales.searchForm.SalesEstateSearchForm;
import com.sbwork.sales.service.SalesEstateService;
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
 * 楼盘名录
 */
@Api(tags = "楼盘名录")
@Controller
@RequestMapping("sales/estate")
public class SalesEstateController extends BaseController {

    @Resource
    private SalesEstateService salesEstateService;

    @Resource
    private SysAttachmentService sysAttachmentService;

    @ApiOperation(value = "按id获取")
    @PostMapping(value = "/get")
    @ResponseBody
    public ReturnForm<SalesEstateForm> get(@RequestParam("id") String id) {
        return new ReturnForm<>(salesEstateService.getById(id));
    }

    @ApiOperation(value = "分页列表")
    @PostMapping(value = "/list")
    @ResponseBody
    public ReturnForm<ReturnPage<SalesEstateForm>> list(SalesEstateSearchForm searchForm) {
        List<SalesEstateForm> result = salesEstateService.listPageBySearchForm(searchForm);
        return new ReturnForm<>(new ReturnPage<>(searchForm.getTotal(), result));
    }

    @ApiOperation(value = "新增或修改")
    @PostMapping(value = "/commit")
    @ResponseBody
    public ReturnForm<SalesEstateForm> commit(SalesEstateForm form) {
        return new ReturnForm<>(salesEstateService.commit(form));
    }

    @ApiOperation(value = "删除")
    @PostMapping(value = "/remove")
    @ResponseBody
    public ReturnForm<String> remove(@RequestParam("keyIds") String[] keyIds) {
        salesEstateService.remove(keyIds);
        return new ReturnForm<>("成功删除");
    }

    @ApiOperation(value = "上传封面")
    @PostMapping(value = "/uploadAttachment")
    @ResponseBody
    public ReturnForm<SysAttachmentForm> uploadAttachment(@RequestParam("file") MultipartFile file) {
        return new ReturnForm<>(sysAttachmentService.upload(file));
    }
}
