# 好业财手工创建销售订单接口契约（Web & Android 共用）

> 适用范围：仅 `UserType.HYC (1)` 好业财产品租户；所有接口均沿用现有 JWT 认证头（`token`）。

---

## 1. 获取建单能力配置与可选仓库

- **Web 路径**：`GET /ordersale/createConfig`
- **Android 路径**：`GET /mordersale/order/createConfig`（与 Web 路径完全等价）

### 响应示例
```json
{
  "code": 200,
  "data": {
    "supported": true,
    "userType": 1,
    "openDoubleUnit": true,
    "warehouses": [
      { "warehouseCode": "001", "warehouseName": "生鲜仓" }
    ]
  }
}
```

---

## 2. 搜索客户

- **路径**：`GET /org/search?keyword=关键词&limit=50`
- **说明**：在当前租户 `customer_org` 中按客户名称/编码模糊查询，自动过滤纯供应商。

---

## 3. 搜索货品（含多计量、换算比例与价格）

- **路径**：`GET /goods/search?keyword=关键词&limit=50`
- **说明**：返回 `Goods` 列表，每条均附带 `isMultiUomEnabled`、`auxUomIsFloating`、`auxUomName`、`conversionRate`、`baseUomRetailPrice`、`auxUomRetailPrice` 与可直接渲染下拉的 `uomOptions`。

### 单条货品关键字段示例
```json
{
  "code": "P001",
  "name": "白条猪",
  "specNo": "鲜",
  "baseUomName": "斤",
  "baseUomRetailPrice": 12.50,
  "isMultiUomEnabled": true,
  "auxUomIsFloating": true,
  "auxUomName": "头",
  "salesUomName": "头",
  "conversionRate": 120.000000,
  "auxUomRetailPrice": 1500.0000,
  "defaultWarehouseCode": "001",
  "defaultWarehouseName": "生鲜仓",
  "uomOptions": [
    {
      "uomId": 1001,
      "uomName": "斤",
      "base": true,
      "floating": false,
      "conversionRate": 1,
      "retailPrice": 12.5000
    },
    {
      "uomId": 1002,
      "uomName": "头",
      "base": false,
      "floating": true,
      "conversionRate": 120,
      "retailPrice": 1500.0000
    }
  ]
}
```

---

## 4. 手工创建销售订单（写回好业财并落库）

- **Web 路径**：`POST /ordersale/create`
- **Android 路径**：`POST /mordersale/order/create`（`sourceChannel` 缺省自动置为 `"ANDROID"`）

### 请求体（`application/json`）
```json
{
  "clientRequestId": "550e8400-e29b-41d4-a716-446655440000",
  "sourceChannel": "ANDROID",
  "bizDate": "2026-12-10",
  "expectedDeliveryDate": "2026-12-11",
  "soldToCustCode": "C0001",
  "soldToCustName": "测试客户",
  "warehouseCode": "001",
  "warehouseName": "生鲜仓",
  "expenseNoteTypeEnum": "NO_INVOICE",
  "comments": "手工补单",
  "items": [
    {
      "productCode": "P001",
      "warehouseCode": "001",
      "warehouseName": "生鲜仓",
      "transUomName": "头",
      "transQty": 2,
      "trans2UomName": "斤",
      "trans2Qty": 240,
      "price": 1500.00,
      "isFreeGift": 0,
      "comments": ""
    }
  ]
}
```

### 关键规则说明
1. **幂等防重**：客户端每次提交生成 UUID 作为 `clientRequestId`；网络超时未收到响应时使用同一 `clientRequestId` 重试，后端基于本地记录与好业财 `sale.e1005` 恢复机制确保不重复建单。
2. **双单位传参**：
   - 单计量商品：强制使用 `baseUomName`。
   - 多计量固定换算：只需传 `transUomName` + `transQty`，后端写回好业财不传 `trans2Qty`/`trans2Uom`（由好业财按固定换算率推算）。
   - 多计量浮动换算（`auxUomIsFloating=true`）：可同时传 `trans2UomName` + `trans2Qty`。
3. **计价**：`price` 选填；未传时后端按 `priceBaseComp` 优先、缺失则按 `baseUomRetailPrice × conversionRate` 计算；`isFreeGift = 1` 时单价与金额强制归零。
4. **单据互通**：创建成功后，本地 `order_sale.documentOrigin` 标记为 `MANUAL_WEB` 或 `MANUAL_ANDROID`，并反查补齐好业财权威 `code` 及每行明细 `otherKey`，可直接进入现有 Web/Android 分拣、拆单、打印与销货单/销售出库单回传流程，且不会被 `listSaledOrder` 拉取同步误删或重建。
