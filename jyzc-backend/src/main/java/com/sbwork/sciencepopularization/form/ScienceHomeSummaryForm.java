package com.sbwork.sciencepopularization.form;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

/**
 * 销售学习首页数量
 */
@Getter
@Setter
public class ScienceHomeSummaryForm implements Serializable {

    private Integer staffCount;

    private Integer estateCount;

    private Integer dealCount;

    private Integer knowledgeCount;

    private Integer questionCount;
}
