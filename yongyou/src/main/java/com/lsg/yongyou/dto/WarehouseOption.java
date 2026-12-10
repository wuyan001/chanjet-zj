package com.lsg.yongyou.dto;

import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.NoArgsConstructor;

/**
 * 仓库下拉选项
 */
@Data
@NoArgsConstructor
@AllArgsConstructor
public class WarehouseOption {
    private String warehouseCode;
    private String warehouseName;
}
