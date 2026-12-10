package com.lans.sorting.bean

import java.math.BigDecimal

data class ItemBomBean(
    var id: Long = 0L,

    var goodsId: Long? = 0L,

    var pid: Long? = 0L,

    var goodsName: String? = "",

    var goodsCode: String? = "",

    var appKey: String? = "",

    /** 主单位id */
    var uomId: Long? = 0L,

    /** 主单位名称 */
    var uomName: String? = "",

    /** 生产数量——指的是父组件的数量 */
    var productionQty: BigDecimal? = BigDecimal.ZERO,

    /** 需用数量——指的是生产父组件数量所需要的子组件的数量 */
    var requiredQty: BigDecimal = BigDecimal.ZERO,
    /**相当于订货量*/
    var requiredQty2: BigDecimal = BigDecimal.ZERO,

    /** 成本金额 */
    var amount: BigDecimal? = BigDecimal.ZERO,
    /**比例:requiredQty/productionQty     那么新的requireQty2--所对应的数据---直接用ratio*requiredQty2*ratio就可以了*/
    var ratio: BigDecimal? = BigDecimal.ZERO,

    /** 成本单价——这个是固定的，金额是依据需用数量进行变化的 */
    var unitCost: BigDecimal? = BigDecimal.ZERO,

    /** 仓库编码 */
    var warehouseCode: String? = "",

    /** 仓库名称 */
    var warehouseName: String? = "",

    /** 子节点 */
    var children: List<ItemBomBean>? = emptyList(),

    // 新增的字段
    var isWeigh: Boolean = false,
    var productSpecNo: String? = "",
    var actualQuantity: BigDecimal? = BigDecimal.ZERO, // 分拣的数量
    var actualWeight: BigDecimal? = BigDecimal.ZERO,   // 分拣的重量
    var finishTime:String?=""//分拣时间
)