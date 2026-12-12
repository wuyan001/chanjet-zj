-- 好业财手动创建销售订单 + 货品多计量主数据补全 DDL
-- 兼容现有 T+ 及其他模块：所有新增列均为可空或带安全默认值

-- 1. 货品表扩展多计量、辅单位、换算比例与辅单位零售价
ALTER TABLE goods
    ADD COLUMN isMultiUomEnabled TINYINT(1) DEFAULT 0 COMMENT '是否启用多计量(好业财)',
    ADD COLUMN auxUomIsFloating TINYINT(1) DEFAULT 0 COMMENT '辅单位是否浮动换算(好业财)',
    ADD COLUMN auxUomId BIGINT DEFAULT NULL COMMENT '辅计量单位ID(好业财)',
    ADD COLUMN auxUomName VARCHAR(64) DEFAULT NULL COMMENT '辅计量单位名称(好业财)',
    ADD COLUMN salesUomName VARCHAR(64) DEFAULT NULL COMMENT '默认销售计量单位名称(好业财)',
    ADD COLUMN conversionRate DECIMAL(18, 6) DEFAULT NULL COMMENT '辅单位相对主单位换算比例(1辅=N主)',
    ADD COLUMN auxUomRetailPrice DECIMAL(18, 4) DEFAULT NULL COMMENT '辅计量单位零售价(好业财)',
    ADD COLUMN uomGroupJson TEXT DEFAULT NULL COMMENT '多计量单位与换算配置JSON(好业财)';

-- 2. 销售订单表扩展单据来源与客户端幂等请求ID
ALTER TABLE order_sale
    ADD COLUMN documentOrigin VARCHAR(32) DEFAULT 'HYC_PULL' COMMENT '单据来源: HYC_PULL/MANUAL_WEB/MANUAL_ANDROID',
    ADD COLUMN clientRequestId VARCHAR(64) DEFAULT NULL COMMENT '客户端幂等请求ID';

-- 历史订单回填默认来源
UPDATE order_sale
SET documentOrigin = 'HYC_PULL'
WHERE documentOrigin IS NULL;

-- 幂等查询索引
CREATE INDEX idx_order_sale_app_req ON order_sale (appKey, clientRequestId);
