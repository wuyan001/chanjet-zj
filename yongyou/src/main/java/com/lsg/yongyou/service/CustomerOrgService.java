package com.lsg.yongyou.service;

import com.lsg.yongyou.bean.CustomerOrg;
import com.baomidou.mybatisplus.extension.service.IService;

/**
* @author HP
* @description 针对表【org】的数据库操作Service
* @createDate 2025-06-29 12:42:37
*/
public interface CustomerOrgService extends IService<CustomerOrg> {

    CustomerOrg queryPahtAttrByCode(String appKey, String soldToCustCode);
    CustomerOrg getByOtherKey(long otherKey, String appKey);

}
