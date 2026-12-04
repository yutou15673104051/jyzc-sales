package com.sbwork.sales.form;

import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;

/**
 * jyzc-sales 目录里的一篇学习笔记。
 */
@Getter
@Setter
public class SalesKnowledgeForm implements Serializable {

    /** 相对知识目录的路径，用 / 分隔 */
    private String path;

    private String title;

    private String folder;

    /** 正文。列表接口不返回。 */
    private String content;
}
