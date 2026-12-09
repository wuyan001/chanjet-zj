package com.lsg.yongyou;

import com.alibaba.fastjson.JSONObject;
import com.alibaba.fastjson2.JSON;
import com.alibaba.fastjson2.JSONReader;
import com.alibaba.fastjson2.JSONWriter;
import com.lsg.yongyou.dto.ResponseToken;
import com.lsg.yongyou.utils.DateUtils;
import lombok.AllArgsConstructor;
import lombok.Data;
import lombok.RequiredArgsConstructor;
import lombok.extern.slf4j.Slf4j;

import java.beans.ConstructorProperties;
import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Map;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import java.util.stream.Collectors;


@Slf4j
public class Test {
    public static void main(String[] args) {

        TestBean bean = new TestBean();
        bean.setName("lsg");
        bean.setAge(10);
        TestBean.Address address = new TestBean.Address();
        address.setSheng("sheng");
        address.setShi("shi");
//        address.setQu("qu");
        address.setXian("xian");

        bean.setAddress(address);
        String jsonString = JSON.toJSONString(bean, JSONWriter.Feature.WriteMapNullValue);
//        String jsonString = JSON.toJSONString(bean, JSONWriter.Feature.WriteNulls);

        Object parse = JSON.parse(jsonString, JSONReader.Feature.ErrorOnEnumNotMatch);
        TestBean bean2 =  JSON.parseObject(jsonString, TestBean.class,JSONReader.Feature.FieldBased);
        System.out.println(jsonString);
    }


}
