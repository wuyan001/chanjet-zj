package com.lsg.yongyou.dto;

import lombok.Data;

@Data
public class HycWarehouseDto {
    /**
     * 主键 ID
     */
    private Long id;

    /**
     * 仓库编码
     */
    private String code;

    /**
     * 仓库名称
     */
    private String name;

    /**
     * 仓库分类信息
     */
    private WarehouseCategoryDto warehouseCategoryId;

    /**
     * 备注信息
     */
    private String comments;

    /**
     * 状态枚举
     */
    private StatusEnumDto statusEnum;

    /**
     * 仓库分类内部类
     */
    @Data
    public static class WarehouseCategoryDto {

        /**
         * 分类 ID
         */
        private Long id;

        /**
         * 分类编码
         */
        private String code;

        /**
         * 分类名称
         */
        private String name;
    }

    /**
     * 状态枚举内部类
     */
    @Data
    public static class StatusEnumDto {

        /**
         * 状态名称/标签（如：启用）
         */
        private String label;

        /**
         * 状态值（如：A）
         */
        private String value;
    }
}
