package com.sbwork.sales.controller;

import com.sbwork.base.controller.BaseController;
import com.sbwork.base.form.ReturnForm;
import com.sbwork.base.form.ReturnPage;
import com.sbwork.sales.form.SalesDealForm;
import com.sbwork.sales.searchForm.SalesDealSearchForm;
import com.sbwork.sales.service.SalesDealService;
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
 * 成交业务。前台宣传读已发布列表。
 */
@Api(tags = "成交业务")
@Controller
@RequestMapping("sales/deal")
public class SalesDealController extends BaseController {

    @Resource
    private SalesDealService salesDealService;

    @Resource
    private SysAttachmentService sysAttachmentService;

    @ApiOperation(value = "按id获取")
    @PostMapping(value = "/get")
    @ResponseBody
    public ReturnForm<SalesDealForm> get(@RequestParam("id") String id) {
        return new ReturnForm<>(salesDealService.getById(id));
    }

    @ApiOperation(value = "分页列表")
    @PostMapping(value = "/list")
    @ResponseBody
    public ReturnForm<ReturnPage<SalesDealForm>> list(SalesDealSearchForm searchForm) {
        List<SalesDealForm> result = salesDealService.listPageBySearchForm(searchForm);
        return new ReturnForm<>(new ReturnPage<>(searchForm.getTotal(), result));
    }

    @ApiOperation(value = "前台已发布列表")
    @PostMapping(value = "/listPublished")
    @ResponseBody
    public ReturnForm<List<SalesDealForm>> listPublished() {
        return new ReturnForm<>(salesDealService.listPublished());
    }

    @ApiOperation(value = "前台按id获取已发布内容")
    @PostMapping(value = "/getPublished")
    @ResponseBody
    public ReturnForm<SalesDealForm> getPublished(@RequestParam("id") String id) {
        return new ReturnForm<>(salesDealService.getPublished(id));
    }

    @ApiOperation(value = "新增或修改")
    @PostMapping(value = "/commit")
    @ResponseBody
    public ReturnForm<SalesDealForm> commit(SalesDealForm form) {
        return new ReturnForm<>(salesDealService.commit(form));
    }

    @ApiOperation(value = "删除")
    @PostMapping(value = "/remove")
    @ResponseBody
    public ReturnForm<String> remove(@RequestParam("keyIds") String[] keyIds) {
        salesDealService.remove(keyIds);
        return new ReturnForm<>("成功删除");
    }

    @ApiOperation(value = "上传封面")
    @PostMapping(value = "/uploadAttachment")
    @ResponseBody
    public ReturnForm<SysAttachmentForm> uploadAttachment(@RequestParam("file") MultipartFile file) {
        return new ReturnForm<>(sysAttachmentService.upload(file));
    }
}
