package com.lsg.yongyou.rpcclient;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.lsg.yongyou.bean.CustomerOrg;
import com.lsg.yongyou.bean.Token;
import com.lsg.yongyou.service.CustomerOrgService;
import com.lsg.yongyou.service.TokenService;
import com.lsg.yongyou.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;


@Service
public class RpcTPluscInfoClient {
    @Autowired
    RestClient restClient;
    @Autowired
    CustomerOrgService customerOrgService;

    @Autowired
    TokenService tokenService;


    public Result requestOrg(String appkey, int pageNo, int totalPage) {
        try {
            Result result_token = tokenService.getToken(appkey);
            if (result_token.getCode() != 200) {
                return result_token;
            }
            Token token = (Token) result_token.getData();
            //2.获取单据
//            String param = "{\n" +
//                    "  \"param\": {\n" +
//                    "    \"selectfields\": \"id,code,name\"\n" +
//                    "  }\n" +
//                    "}";

            String param = """
                    {
                        "param": {
                          "PageSize": 6666,
                            "selectfields": "id,code,name,ts,PartnerType.ID,PartnerType.Code,PartnerType.Name"
                        }
                    }
                    """;



            ResponseEntity<String> response = restClient.post().uri("/tplus/api/v2/partner/Query").accept(MediaType.APPLICATION_JSON)
                    .header("openToken", token.getToken())
                    .header("appKey", token.getAppKey())
                    .header("appSecret", token.getAppSecret())
                    .header("Content-Type", "application/json")
                    .body(param)
                    .retrieve().toEntity(String.class);
            String body = response.getBody();
            if (!response.getStatusCode().is2xxSuccessful()) {
                return Result.error(response.getBody());
            }
            JSONArray jsonArray = JSON.parseArray(body);
            jsonArray.forEach(item -> {
                JSONObject jsonObject = (JSONObject) item;
                long otherKey = jsonObject.getLongValue("id");
                //校验本地是否存在
                CustomerOrg customer_Customer_Org_local = customerOrgService.getByOtherKey(otherKey, appkey);
                String name = jsonObject.getString("name");
                //设置属性---是客户还是供应商,还是都可以
                JSONObject jsonObject_partnerType = jsonObject.getJSONObject("PartnerType");
                String partnerTypeName = null;
                if (jsonObject_partnerType != null) {
                     partnerTypeName = jsonObject_partnerType.getString("Name");
                }
                if (customer_Customer_Org_local == null){
                    //本地没有,新增
                    CustomerOrg customer = new CustomerOrg();
                    String code = jsonObject.getString("code");
                    customer.setName(name);
                    customer.setCode(code);
                    customer.setPartnerTypeName(partnerTypeName);
                    customer.setOtherKey(otherKey);
                    customer.setAppkey(appkey);
                    customerOrgService.save(customer);
                }else{
                    customer_Customer_Org_local.setName(name);
                    customer_Customer_Org_local.setPartnerTypeName(partnerTypeName);
                    customerOrgService.updateById(customer_Customer_Org_local);
                }

            });
            pageNo++;
            return Result.success();
        } catch (Exception e) {
            if (e.toString().contains("openToken已失效")) { //需要的是远程token
                tokenService.getToken_rpc(appkey);
            }
            return Result.error(e.toString());
        }
    }

}





















































