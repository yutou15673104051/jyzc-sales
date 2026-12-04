package com.sbwork.sales.controller;

import com.sbwork.base.controller.BaseController;
import com.sbwork.base.form.ReturnForm;
import com.sbwork.sales.form.SalesKnowledgeForm;
import com.sbwork.sales.service.SalesKnowledgeService;
import io.swagger.annotations.Api;
import io.swagger.annotations.ApiOperation;
import org.springframework.stereotype.Controller;
import org.springframework.web.bind.annotation.PostMapping;
import org.springframework.web.bind.annotation.RequestMapping;
import org.springframework.web.bind.annotation.RequestParam;
import org.springframework.web.bind.annotation.ResponseBody;

import javax.annotation.Resource;
import java.util.List;

/**
 * 常用知识。内容来自 jyzc-sales 目录。
 */
@Api(tags = "销售知识")
@Controller
@RequestMapping("sales/knowledge")
public class SalesKnowledgeController extends BaseController {

    @Resource
    private SalesKnowledgeService salesKnowledgeService;

    @ApiOperation(value = "笔记列表")
    @PostMapping(value = "/list")
    @ResponseBody
    public ReturnForm<List<SalesKnowledgeForm>> list() {
        return new ReturnForm<>(salesKnowledgeService.list());
    }

    @ApiOperation(value = "笔记正文")
    @PostMapping(value = "/detail")
    @ResponseBody
    public ReturnForm<SalesKnowledgeForm> detail(@RequestParam("path") String path) {
        return new ReturnForm<>(salesKnowledgeService.detail(path));
    }
}
