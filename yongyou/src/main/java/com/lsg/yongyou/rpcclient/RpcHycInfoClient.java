package com.lsg.yongyou.rpcclient;

import com.alibaba.fastjson.JSON;
import com.alibaba.fastjson.JSONArray;
import com.alibaba.fastjson.JSONObject;
import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.lsg.yongyou.bean.CustomerOrg;
import com.lsg.yongyou.bean.Token;
import com.lsg.yongyou.dto.YYInfoParams;
import com.lsg.yongyou.dto.YYParams;
import com.lsg.yongyou.service.CustomerOrgService;
import com.lsg.yongyou.service.TokenService;
import com.lsg.yongyou.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.http.MediaType;
import org.springframework.http.ResponseEntity;
import org.springframework.stereotype.Service;
import org.springframework.web.client.RestClient;

import java.util.List;


@Service
public class RpcHycInfoClient {
    @Autowired
    RestClient restClient;
    @Autowired
    TokenService tokenService;
    @Autowired
    CustomerOrgService customerOrgService;


    public Result requestOrg(String appkey, int pageNo, int totalPage) {
        try {
            //1.获取token
//            System.out.println("pageNo::"+pageNo);
            Result result_token = tokenService.getToken(appkey);
            if (result_token.getCode() != 200) {
                return result_token;
            }
            Token token = (Token) result_token.getData();
            //2.获取单据
            String uri = "accounting/openapi/cc/party/custvendor/query/" + token.getBookid();

            //3.将本地的往来单位查出来
//            List<CustomerOrg> list_customer_org_local = customerOrgService.list(new LambdaQueryWrapper<CustomerOrg>().eq(CustomerOrg::getAppkey, appkey));

            do {
                YYInfoParams params = new YYInfoParams();
                params.setPageNo(pageNo); //刚开始为1
                params.setPageSize(6666); //对方接口---最大是1000--所以这里的pageSize无用
                ResponseEntity<String> response = restClient.post().uri(uri).accept(MediaType.APPLICATION_JSON)
                        .header("openToken", token.getToken())
                        .header("appKey", token.getAppKey())
                        .header("appSecret", token.getAppSecret())
                        .body(params)
                        .retrieve().toEntity(String.class);
                String body = response.getBody();
                if (!response.getStatusCode().is2xxSuccessful()) {
                    return Result.error(response.getBody());
                }
                // System.out.println(body);
                JSONObject jsonBody = JSON.parseObject(body);
                String success = jsonBody.getString("success");
                if (!success.equals("true")) {
                    return Result.error(response.getBody());
                }
                JSONObject json_data = jsonBody.getJSONObject("data");
                JSONArray json_rows = json_data.getJSONArray("rows");
                Integer count = json_data.getInteger("count");
//                        System.out.println("数量:;"+count);
                List<CustomerOrg> list_Customer_org = JSON.parseArray(json_rows.toString(), CustomerOrg.class);
//                System.out.println("一共请求到:"+list_Customer_org.size()+"条数据");  //414

                //先进行删除---本地有--但是云端没有的---删除掉
                //将本地的往来单位查出来
//                List<CustomerOrg> list_customer_org_local = customerOrgService.lambdaQuery().eq(CustomerOrg::getAppkey, appkey).list();
//                List<String> list_request_code = list_Customer_org.stream().map(CustomerOrg::getCode).toList();
//                for (CustomerOrg item : list_customer_org_local) {
//                    if (!list_request_code.contains(item.getCode())) { //不包含--将他删除掉
//                        customerOrgService.removeById(item.getId());
//                    }
//                }




                if (pageNo == 1) {
                    totalPage = (int) Math.ceil((double) count / list_Customer_org.size());
                }
//                        System.out.println("数据条目::"+list_org.size());
                int add_count = 0;
                for (CustomerOrg item : list_Customer_org) {
                    //查看本地是否已经有了此数据
                    CustomerOrg customerOrg_local = customerOrgService.getOneOpt(new LambdaQueryWrapper<CustomerOrg>().eq(CustomerOrg::getAppkey, appkey).eq(CustomerOrg::getCode, item.getCode())).orElse(null);
                    if (customerOrg_local == null) {
                        //本地没有,新增
                        item.setOtherKey(item.getId());
                        item.setId(null);
                        item.setAppkey(appkey);
                        customerOrgService.save(item);
                        add_count++;
                    }else{
                        //校验名称是否相同
                        if (!customerOrg_local.getName().equals(item.getName())) {
                            //名称不同,则更新
                            customerOrg_local.setName(item.getName());
                            customerOrgService.updateById(customerOrg_local);
                        }
                    }
                }
                pageNo++;

            } while (pageNo <= totalPage);
            return Result.success();
        } catch (Exception e) {
            if (e.toString().contains("openToken已失效")) {
//                restToken(appkey);
                tokenService.getToken_rpc(appkey);
            }
            return Result.error(e.toString());
        }
    }

//    private void restToken(String appkey) {
//        //失效了,然后重新刷新获取
//        Result result_token = tokenService.getToken(appkey);
//        if (result_token.getCode() == 200) {
//            Token token = (Token) result_token.getData();
//            //将token和RefreshToken都只为null
//            tokenService.update(new LambdaUpdateWrapper<Token>()
//                    .set(Token::getToken, null)
//                    .set(Token::getRefreshToken, null)
//                    .eq(Token::getId, token.getId()));
//        }
//    }
}





















































