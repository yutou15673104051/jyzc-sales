package com.sbwork.sales.controller;

import com.sbwork.base.controller.BaseController;
import com.sbwork.base.form.ReturnForm;
import com.sbwork.sales.form.SalesMaterialForm;
import com.sbwork.sales.service.SalesMaterialService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.annotation.Resource;
import java.util.List;

/**
 * 公司业务说明。前台销售学习页读取。
 */
@Api(tags = "公司业务说明")
@Controller
@RequestMapping("sales/material")
public class SalesMaterialController extends BaseController {

    @Resource
    private SalesMaterialService salesMaterialService;

    @ApiOperation(value = "前台已发布列表")
    @PostMapping(value = "/listPublished")
    @ResponseBody
    public ReturnForm<List<SalesMaterialForm>> listPublished() {
        return new ReturnForm<>(salesMaterialService.listPublished());
    }
}
