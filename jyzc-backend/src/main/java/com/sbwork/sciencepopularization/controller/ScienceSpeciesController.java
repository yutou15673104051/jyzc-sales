package com.sbwork.sciencepopularization.controller;

import com.sbwork.base.controller.BaseController;
import com.sbwork.base.form.ReturnForm;
import com.sbwork.sciencepopularization.form.ScienceHomeSummaryForm;
import com.sbwork.sciencepopularization.form.ScienceSpeciesDetailForm;
import com.sbwork.sciencepopularization.form.ScienceTaxonNodeForm;
import com.sbwork.sciencepopularization.service.ScienceSpeciesService;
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
 * 销售学习首页，以及人员、楼盘名录。
 */
@Api(tags = "销售学习名录")
@Controller
@RequestMapping("scienceEdu/species")
public class ScienceSpeciesController extends BaseController {

    @Resource
    private ScienceSpeciesService scienceSpeciesService;

    @ApiOperation(value = "首页数量")
    @PostMapping(value = "/summary")
    @ResponseBody
    public ReturnForm<ScienceHomeSummaryForm> summary() {
        return new ReturnForm<>(scienceSpeciesService.summary());
    }

    @ApiOperation(value = "名录分组，kind=staff 或 estate")
    @PostMapping(value = "/tree")
    @ResponseBody
    public ReturnForm<List<ScienceTaxonNodeForm>> tree(@RequestParam("kind") String kind) {
        return new ReturnForm<>(scienceSpeciesService.tree(kind));
    }

    @ApiOperation(value = "物种详情")
    @PostMapping(value = "/detail")
    @ResponseBody
    public ReturnForm<ScienceSpeciesDetailForm> detail(@RequestParam("kind") String kind,
                                                       @RequestParam("id") String id) {
        return new ReturnForm<>(scienceSpeciesService.detail(kind, id));
    }
}
