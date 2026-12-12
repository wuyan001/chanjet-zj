package com.lsg.yongyou.utils;

import cn.hutool.core.util.StrUtil;
import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.lsg.yongyou.bean.Goods;
import com.lsg.yongyou.dto.GoodsUomOption;
import com.lsg.yongyou.dto.HycGoodsDto;

import java.math.BigDecimal;
import java.math.RoundingMode;
import java.util.*;

/**
 * 好业财多计量货品单位提取、换算比例与价格计算工具
 */
public class HycGoodsUomUtils {

    /**
     * 将好业财货品 DTO 的多计量、辅单位、换算比例与价格写入本地 Goods 实体
     */
    public static void enrichGoodsFromHycDto(Goods goods, HycGoodsDto dto) {
        boolean multiUom = Boolean.TRUE.equals(dto.getIsMultiUomEnabled());
        boolean floating = Boolean.TRUE.equals(dto.getAuxUomIsFloating()) || Boolean.TRUE.equals(dto.getIsFloating());

        goods.setIsMultiUomEnabled(multiUom);
        goods.setAuxUomIsFloating(multiUom && floating);

        // 1. 提取 priceBaseComp 按单位ID/名称映射零售价
        Map<Long, BigDecimal> priceByUomId = new HashMap<>();
        Map<String, BigDecimal> priceByUomName = new HashMap<>();
        if (dto.getPriceBaseComp() != null) {
            for (HycGoodsDto.PriceBaseComp comp : dto.getPriceBaseComp()) {
                if (comp == null || comp.getUomId() == null) {
                    continue;
                }
                BigDecimal unitPrice = comp.getRetailPrice();
                if (unitPrice != null) {
                    if (comp.getUomId().getId() != null) {
                        priceByUomId.put(comp.getUomId().getId(), unitPrice);
                    }
                    if (!StrUtil.isEmptyIfStr(comp.getUomId().getUomName())) {
                        priceByUomName.put(comp.getUomId().getUomName(), unitPrice);
                    }
                }
            }
        }

        // 2. 主单位与主单位零售价
        Long baseUomId = dto.getBaseUomId() != null ? dto.getBaseUomId().getId() : null;
        String baseUomName = dto.getBaseUomId() != null ? dto.getBaseUomId().getUomName() : null;
        BigDecimal basePrice = dto.getBaseUomRetailPrice();
        if (basePrice == null || basePrice.compareTo(BigDecimal.ZERO) == 0) {
            BigDecimal compBasePrice = lookupPrice(priceByUomId, priceByUomName, baseUomId, baseUomName);
            if (compBasePrice != null) {
                basePrice = compBasePrice;
            }
        }
        goods.setBaseUomRetailPrice(basePrice);

        // 3. 构建可选单位列表（主单位排首位）
        List<GoodsUomOption> options = new ArrayList<>();
        Map<String, GoodsUomOption> optionByName = new LinkedHashMap<>();
        if (!StrUtil.isEmptyIfStr(baseUomName)) {
            GoodsUomOption baseOpt = new GoodsUomOption();
            baseOpt.setUomId(baseUomId);
            baseOpt.setUomName(baseUomName);
            baseOpt.setBase(true);
            baseOpt.setFloating(false);
            baseOpt.setConversionRate(BigDecimal.ONE);
            baseOpt.setRetailPrice(basePrice != null ? basePrice.setScale(4, RoundingMode.HALF_UP) : null);
            options.add(baseOpt);
            optionByName.put(baseUomName, baseOpt);
        }

        // 4. 提取辅单位及换算率
        goods.setAuxUomId(null);
        goods.setAuxUomName(null);
        goods.setConversionRate(null);
        goods.setAuxUomRetailPrice(null);

        if (multiUom) {
            List<HycGoodsDto.ProductUomGroupItem> groupItems = parseProductUomGroup(dto.getProductUomGroup());

            // 4.1 优先提取 auxUomId + auxUomConversionRate
            if (dto.getAuxUomId() != null && !StrUtil.isEmptyIfStr(dto.getAuxUomId().getUomName())) {
                String auxName = dto.getAuxUomId().getUomName();
                Long auxId = dto.getAuxUomId().getId();
                BigDecimal rate = dto.getAuxUomConversionRate();
                if (rate == null || rate.compareTo(BigDecimal.ZERO) <= 0) {
                    rate = findRateInGroup(groupItems, auxId, auxName);
                }
                BigDecimal auxPrice = resolveUnitRetailPrice(priceByUomId, priceByUomName, auxId, auxName, basePrice, rate);

                goods.setAuxUomId(auxId);
                goods.setAuxUomName(auxName);
                goods.setConversionRate(rate);
                goods.setAuxUomRetailPrice(auxPrice);

                if (!optionByName.containsKey(auxName)) {
                    GoodsUomOption auxOpt = new GoodsUomOption();
                    auxOpt.setUomId(auxId);
                    auxOpt.setUomName(auxName);
                    auxOpt.setBase(false);
                    auxOpt.setFloating(floating);
                    auxOpt.setConversionRate(rate);
                    auxOpt.setRetailPrice(auxPrice);
                    options.add(auxOpt);
                    optionByName.put(auxName, auxOpt);
                }
            }

            // 4.2 补充 productUomGroup 中的其他包装/辅助计量单位
            for (HycGoodsDto.ProductUomGroupItem item : groupItems) {
                if (item == null || item.getFromUomId() == null || StrUtil.isEmptyIfStr(item.getFromUomId().getUomName())) {
                    continue;
                }
                String uomName = item.getFromUomId().getUomName();
                Long uomId = item.getFromUomId().getId();
                if (optionByName.containsKey(uomName)) {
                    continue;
                }
                BigDecimal effectiveRate = computeEffectiveRate(item, baseUomId, baseUomName, optionByName);
                BigDecimal unitPrice = resolveUnitRetailPrice(priceByUomId, priceByUomName, uomId, uomName, basePrice, effectiveRate);

                GoodsUomOption opt = new GoodsUomOption();
                opt.setUomId(uomId);
                opt.setUomName(uomName);
                opt.setBase(false);
                opt.setFloating(floating);
                opt.setConversionRate(effectiveRate);
                opt.setRetailPrice(unitPrice);
                options.add(opt);
                optionByName.put(uomName, opt);

                // 如果 auxUomId 未返回，用第一个非主单位回填 aux 字段
                if (StrUtil.isEmptyIfStr(goods.getAuxUomName())) {
                    goods.setAuxUomId(uomId);
                    goods.setAuxUomName(uomName);
                    goods.setConversionRate(effectiveRate);
                    goods.setAuxUomRetailPrice(unitPrice);
                }
            }
        }

        // 5. 默认销售单位
        String salesUom = null;
        if (dto.getSalesUomId() != null && !StrUtil.isEmptyIfStr(dto.getSalesUomId().getUomName())) {
            salesUom = dto.getSalesUomId().getUomName();
        } else if (dto.getRetailSalesUomId() != null && !StrUtil.isEmptyIfStr(dto.getRetailSalesUomId().getUomName())) {
            salesUom = dto.getRetailSalesUomId().getUomName();
        } else {
            salesUom = baseUomName;
        }
        goods.setSalesUomName(salesUom);
        goods.setUomGroupJson(options.isEmpty() ? null : JSON.toJSONString(options));
        goods.setUomOptions(options);
    }

    /**
     * 为从数据库查出的 Goods 组装可选单位列表（供 Web 与 Android 消费）
     */
    public static List<GoodsUomOption> buildUomOptions(Goods goods) {
        if (goods == null) {
            return Collections.emptyList();
        }
        if (!StrUtil.isEmptyIfStr(goods.getUomGroupJson())) {
            try {
                List<GoodsUomOption> parsed = JSON.parseArray(goods.getUomGroupJson(), GoodsUomOption.class);
                if (parsed != null && !parsed.isEmpty()) {
                    // 兜底补全缺失价格
                    for (GoodsUomOption opt : parsed) {
                        if (opt.getRetailPrice() == null && goods.getBaseUomRetailPrice() != null) {
                            BigDecimal rate = opt.isBase() ? BigDecimal.ONE : opt.getConversionRate();
                            if (rate != null && rate.compareTo(BigDecimal.ZERO) > 0) {
                                opt.setRetailPrice(goods.getBaseUomRetailPrice().multiply(rate).setScale(4, RoundingMode.HALF_UP));
                            }
                        }
                    }
                    return parsed;
                }
            } catch (Exception ignored) {
                // 解析失败时走下方字段回退构建
            }
        }

        List<GoodsUomOption> options = new ArrayList<>();
        if (!StrUtil.isEmptyIfStr(goods.getBaseUomName())) {
            GoodsUomOption base = new GoodsUomOption();
            base.setUomName(goods.getBaseUomName());
            base.setBase(true);
            base.setFloating(false);
            base.setConversionRate(BigDecimal.ONE);
            base.setRetailPrice(goods.getBaseUomRetailPrice());
            options.add(base);
        }

        if (Boolean.TRUE.equals(goods.getIsMultiUomEnabled())
                && !StrUtil.isEmptyIfStr(goods.getAuxUomName())
                && !goods.getAuxUomName().equals(goods.getBaseUomName())) {
            GoodsUomOption aux = new GoodsUomOption();
            aux.setUomId(goods.getAuxUomId());
            aux.setUomName(goods.getAuxUomName());
            aux.setBase(false);
            aux.setFloating(Boolean.TRUE.equals(goods.getAuxUomIsFloating()));
            aux.setConversionRate(goods.getConversionRate());
            BigDecimal auxPrice = goods.getAuxUomRetailPrice();
            if (auxPrice == null && goods.getBaseUomRetailPrice() != null
                    && goods.getConversionRate() != null && goods.getConversionRate().compareTo(BigDecimal.ZERO) > 0) {
                auxPrice = goods.getBaseUomRetailPrice().multiply(goods.getConversionRate()).setScale(4, RoundingMode.HALF_UP);
            }
            aux.setRetailPrice(auxPrice);
            options.add(aux);
        }
        return options;
    }

    /**
     * 按单位名称匹配可选单位
     */
    public static GoodsUomOption findUomOption(Goods goods, String uomName) {
        if (goods == null || StrUtil.isEmptyIfStr(uomName)) {
            return null;
        }
        for (GoodsUomOption opt : buildUomOptions(goods)) {
            if (uomName.equals(opt.getUomName())) {
                return opt;
            }
        }
        return null;
    }

    /**
     * 服务端按换算比例 / 价格表计算指定单位的单价
     */
    public static BigDecimal resolveUnitPrice(Goods goods, String uomName) {
        GoodsUomOption opt = findUomOption(goods, uomName);
        if (opt != null) {
            if (opt.getRetailPrice() != null) {
                return opt.getRetailPrice().setScale(2, RoundingMode.HALF_UP);
            }
            if (goods.getBaseUomRetailPrice() != null && opt.getConversionRate() != null
                    && opt.getConversionRate().compareTo(BigDecimal.ZERO) > 0) {
                return goods.getBaseUomRetailPrice().multiply(opt.getConversionRate()).setScale(2, RoundingMode.HALF_UP);
            }
        }
        return goods != null && goods.getBaseUomRetailPrice() != null
                ? goods.getBaseUomRetailPrice().setScale(2, RoundingMode.HALF_UP)
                : BigDecimal.ZERO;
    }

    private static List<HycGoodsDto.ProductUomGroupItem> parseProductUomGroup(Object raw) {
        if (raw == null) {
            return Collections.emptyList();
        }
        List<HycGoodsDto.ProductUomGroupItem> list = new ArrayList<>();
        try {
            Object jsonObj = JSON.toJSON(raw);
            if (jsonObj instanceof JSONArray arr) {
                for (int i = 0; i < arr.size(); i++) {
                    JSONObject obj = arr.getJSONObject(i);
                    if (obj != null) {
                        list.add(obj.toJavaObject(HycGoodsDto.ProductUomGroupItem.class));
                    }
                }
            } else if (jsonObj instanceof JSONObject obj) {
                list.add(obj.toJavaObject(HycGoodsDto.ProductUomGroupItem.class));
            }
        } catch (Exception ignored) {
            // 忽略异常结构，避免中断主数据同步
        }
        return list;
    }

    private static BigDecimal findRateInGroup(List<HycGoodsDto.ProductUomGroupItem> items, Long uomId, String uomName) {
        for (HycGoodsDto.ProductUomGroupItem item : items) {
            if (item == null || item.getFromUomId() == null) {
                continue;
            }
            boolean matchId = uomId != null && uomId.equals(item.getFromUomId().getId());
            boolean matchName = !StrUtil.isEmptyIfStr(uomName) && uomName.equals(item.getFromUomId().getUomName());
            if ((matchId || matchName) && item.getConversionRate() != null && item.getConversionRate().compareTo(BigDecimal.ZERO) > 0) {
                return item.getConversionRate();
            }
        }
        return null;
    }

    private static BigDecimal computeEffectiveRate(
            HycGoodsDto.ProductUomGroupItem item,
            Long baseUomId,
            String baseUomName,
            Map<String, GoodsUomOption> knownOptions
    ) {
        BigDecimal rate = item.getConversionRate();
        if (rate == null || rate.compareTo(BigDecimal.ZERO) <= 0) {
            return null;
        }
        HycGoodsDto.UomId toUom = item.getToUomId();
        if (toUom == null) {
            return rate;
        }
        boolean toIsBase = (baseUomId != null && baseUomId.equals(toUom.getId()))
                || (!StrUtil.isEmptyIfStr(baseUomName) && baseUomName.equals(toUom.getUomName()));
        if (toIsBase) {
            return rate;
        }
        if (!StrUtil.isEmptyIfStr(toUom.getUomName())) {
            GoodsUomOption targetOpt = knownOptions.get(toUom.getUomName());
            if (targetOpt != null && targetOpt.getConversionRate() != null && targetOpt.getConversionRate().compareTo(BigDecimal.ZERO) > 0) {
                return rate.multiply(targetOpt.getConversionRate());
            }
        }
        return rate;
    }

    private static BigDecimal lookupPrice(
            Map<Long, BigDecimal> priceByUomId,
            Map<String, BigDecimal> priceByUomName,
            Long uomId,
            String uomName
    ) {
        if (uomId != null && priceByUomId.containsKey(uomId)) {
            return priceByUomId.get(uomId);
        }
        if (!StrUtil.isEmptyIfStr(uomName) && priceByUomName.containsKey(uomName)) {
            return priceByUomName.get(uomName);
        }
        return null;
    }

    private static BigDecimal resolveUnitRetailPrice(
            Map<Long, BigDecimal> priceByUomId,
            Map<String, BigDecimal> priceByUomName,
            Long uomId,
            String uomName,
            BigDecimal basePrice,
            BigDecimal conversionRate
    ) {
        BigDecimal direct = lookupPrice(priceByUomId, priceByUomName, uomId, uomName);
        if (direct != null) {
            return direct.setScale(4, RoundingMode.HALF_UP);
        }
        if (basePrice != null && conversionRate != null && conversionRate.compareTo(BigDecimal.ZERO) > 0) {
            return basePrice.multiply(conversionRate).setScale(4, RoundingMode.HALF_UP);
        }
        return null;
    }
}
