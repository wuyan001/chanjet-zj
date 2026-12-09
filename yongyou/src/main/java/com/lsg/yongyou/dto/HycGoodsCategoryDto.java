package com.lsg.yongyou.dto;

import lombok.Data;

@Data
public class HycGoodsCategoryDto {
    /** 主键 ID */
    private Long id;

    /** 分类编码 */
    private String code;

    /** 分类名称 */
    private String name;

    /** 父级编码 */
    private String parentIdcode;

    /** 树路径（如：0008^0010^） */
    private String treePath;

    /** 树层级 */
    private Integer treeLevel;

    /** 父级信息 */
    private ParentVO parentId;

    /**
     * 父级信息 VO
     */
    @Data
    public static class ParentVO {

        /** 父级编码 */
        private String code;

        /** 父级名称 */
        private String name;
    }
}
