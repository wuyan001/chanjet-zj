package com.lsg.yongyou.mapper;

import com.lsg.yongyou.bean.ItemBomBean;
import com.baomidou.mybatisplus.core.mapper.BaseMapper;
import org.apache.ibatis.annotations.Param;
import org.apache.ibatis.annotations.Select;

import java.util.List;

/**
* @author lsg
* @description 针对表【item_bom】的数据库操作Mapper
* @createDate 2026-09-19 10:32:04
* @Entity com.lsg.yongyou.bean.ItemBom
*/
public interface ItemBomMapper extends BaseMapper<ItemBomBean> {

    @Select("select *  from  item_bom where goodsCode = #{goodsCode}")
    List<ItemBomBean> listCutProduct(String goodsCode);


    @Select("<script>" +
            "select * from item_bom where id in " +
            "<foreach collection='listPids' item='pid' open='(' separator=',' close=')'>" +
            "#{pid}" +
            "</foreach>" +
            "</script>")
    List<ItemBomBean> listByIds(@Param("listPids") List<Long> listPids);
}




