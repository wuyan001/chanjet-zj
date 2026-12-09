package com.lsg.yongyou;

import lombok.Data;

@Data
public class TestBean {
    private String name;
    private int age;
    private  Address address;




    @Data
    public static  class Address{
        private String sheng;
        private String  shi;
        private String  qu;
        private String xian;
    }


}
