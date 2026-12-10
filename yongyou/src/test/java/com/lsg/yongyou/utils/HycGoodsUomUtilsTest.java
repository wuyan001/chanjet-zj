package com.lsg.yongyou.utils;

import com.lsg.yongyou.bean.Goods;
import com.lsg.yongyou.dto.GoodsUomOption;
import com.lsg.yongyou.dto.HycGoodsDto;
import org.junit.jupiter.api.Test;

import java.math.BigDecimal;
import java.util.List;

import static org.junit.jupiter.api.Assertions.*;

class HycGoodsUomUtilsTest {

    @Test
    void enrichGoodsFromHycDto_multiUomFixedWithConversionPricing() {
        HycGoodsDto dto = new HycGoodsDto();
        dto.setId(1001L);
        dto.setCode("G001");
        dto.setName("生菜");
        dto.setIsMultiUomEnabled(true);
        dto.setIsFloating(false);
        dto.setBaseUomRetailPrice(new BigDecimal("2.50"));

        HycGoodsDto.BaseUomId baseUom = new HycGoodsDto.BaseUomId();
        baseUom.setId(10L);
        baseUom.setUomName("斤");
        dto.setBaseUomId(baseUom);

        HycGoodsDto.UomId auxUom = new HycGoodsDto.UomId();
        auxUom.setId(20L);
        auxUom.setUomName("件");
        dto.setAuxUomId(auxUom);
        dto.setAuxUomConversionRate(new BigDecimal("40"));

        Goods goods = new Goods();
        goods.setBaseUomName("斤");
        HycGoodsUomUtils.enrichGoodsFromHycDto(goods, dto);

        assertEquals(Boolean.TRUE, goods.getIsMultiUomEnabled());
        assertEquals(Boolean.FALSE, goods.getAuxUomIsFloating());
        assertEquals("件", goods.getAuxUomName());
        assertEquals(0, new BigDecimal("40").compareTo(goods.getConversionRate()));
        assertEquals(0, new BigDecimal("100.00").compareTo(goods.getAuxUomRetailPrice()));

        List<GoodsUomOption> options = HycGoodsUomUtils.buildUomOptions(goods);
        assertEquals(2, options.size());
        assertEquals(0, new BigDecimal("2.50").compareTo(HycGoodsUomUtils.resolveUnitPrice(goods, "斤")));
        assertEquals(0, new BigDecimal("100.00").compareTo(HycGoodsUomUtils.resolveUnitPrice(goods, "件")));
    }

    @Test
    void enrichGoodsFromHycDto_priceBaseCompOverridesConversionPriceAndSupportsFloating() {
        HycGoodsDto dto = new HycGoodsDto();
        dto.setIsMultiUomEnabled(true);
        dto.setAuxUomIsFloating(true);

        HycGoodsDto.BaseUomId baseUom = new HycGoodsDto.BaseUomId();
        baseUom.setId(10L);
        baseUom.setUomName("斤");
        dto.setBaseUomId(baseUom);

        HycGoodsDto.UomId auxUom = new HycGoodsDto.UomId();
        auxUom.setId(20L);
        auxUom.setUomName("头");
        dto.setAuxUomId(auxUom);
        dto.setAuxUomConversionRate(new BigDecimal("100"));

        HycGoodsDto.PriceBaseComp baseComp = new HycGoodsDto.PriceBaseComp();
        HycGoodsDto.UomId compBaseUom = new HycGoodsDto.UomId();
        compBaseUom.setId(10L);
        compBaseUom.setUomName("斤");
        baseComp.setUomId(compBaseUom);
        baseComp.setRetailPrice(new BigDecimal("12.00"));

        HycGoodsDto.PriceBaseComp auxComp = new HycGoodsDto.PriceBaseComp();
        HycGoodsDto.UomId compAuxUom = new HycGoodsDto.UomId();
        compAuxUom.setId(20L);
        compAuxUom.setUomName("头");
        auxComp.setUomId(compAuxUom);
        auxComp.setRetailPrice(new BigDecimal("1180.00"));

        dto.setPriceBaseComp(List.of(baseComp, auxComp));

        Goods goods = new Goods();
        goods.setBaseUomName("斤");
        HycGoodsUomUtils.enrichGoodsFromHycDto(goods, dto);

        assertEquals(Boolean.TRUE, goods.getAuxUomIsFloating());
        assertEquals(0, new BigDecimal("12.00").compareTo(goods.getBaseUomRetailPrice()));
        assertEquals(0, new BigDecimal("1180.00").compareTo(goods.getAuxUomRetailPrice()));
        assertEquals(0, new BigDecimal("1180.00").compareTo(HycGoodsUomUtils.resolveUnitPrice(goods, "头")));
    }

    @Test
    void enrichGoodsFromHycDto_singleUomLockedToBase() {
        HycGoodsDto dto = new HycGoodsDto();
        dto.setIsMultiUomEnabled(false);
        dto.setBaseUomRetailPrice(new BigDecimal("15.50"));

        HycGoodsDto.BaseUomId baseUom = new HycGoodsDto.BaseUomId();
        baseUom.setId(1L);
        baseUom.setUomName("个");
        dto.setBaseUomId(baseUom);

        Goods goods = new Goods();
        goods.setBaseUomName("个");
        HycGoodsUomUtils.enrichGoodsFromHycDto(goods, dto);

        assertEquals(Boolean.FALSE, goods.getIsMultiUomEnabled());
        assertNull(goods.getAuxUomName());
        List<GoodsUomOption> options = HycGoodsUomUtils.buildUomOptions(goods);
        assertEquals(1, options.size());
        assertEquals("个", options.get(0).getUomName());
    }
}
