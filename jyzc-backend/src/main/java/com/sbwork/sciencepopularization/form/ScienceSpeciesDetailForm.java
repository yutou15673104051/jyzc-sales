package com.sbwork.sciencepopularization.form;

import io.swagger.annotations.ApiModelProperty;
import lombok.Getter;
import lombok.Setter;

import java.io.Serializable;
import java.util.ArrayList;
import java.util.List;

/**
 * 动植物科普详情
 */
@Getter
@Setter
public class ScienceSpeciesDetailForm implements Serializable {

    private String id;

    @ApiModelProperty(value = "plant 或 animal")
    private String kind;

    private String name;

    private String latin;

    private String className;

    private String familyName;

    private String genusName;

    private String protectLevel;

    private List<String> tags = new ArrayList<>();

    private List<Section> sections = new ArrayList<>();

    private String fileList;

    private String fidStr;

    private String videoList;

    private String videoFidStr;

    @Getter
    @Setter
    public static class Section implements Serializable {
        private String title;
        private String text;
    }
}
