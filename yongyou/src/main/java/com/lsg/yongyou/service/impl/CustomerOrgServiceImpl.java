package com.lsg.yongyou.service.impl;

import com.baomidou.mybatisplus.core.conditions.query.LambdaQueryWrapper;
import com.baomidou.mybatisplus.extension.service.impl.ServiceImpl;
import com.lsg.yongyou.bean.CustomerOrg;
import com.lsg.yongyou.bean.Path;
import com.lsg.yongyou.service.CustomerOrgService;
import com.lsg.yongyou.mapper.OrgMapper;
import com.lsg.yongyou.service.PathService;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.stereotype.Service;

/**
* @author HP
* @description 针对表【org】的数据库操作Service实现
* @createDate 2025-06-29 12:42:37
*/
@Service
public class CustomerOrgServiceImpl extends ServiceImpl<OrgMapper, CustomerOrg>
    implements CustomerOrgService {
    @Autowired
    PathService pathService;

    @Override
    public CustomerOrg queryPahtAttrByCode(String appKey, String soldToCustCode) {
        CustomerOrg customerOrg = getOneOpt(new LambdaQueryWrapper<CustomerOrg>().eq(CustomerOrg::getCode, soldToCustCode).eq(CustomerOrg::getAppkey,appKey)).orElse(null);
        if (customerOrg != null){
            Path path = pathService.getOneOpt(new LambdaQueryWrapper<Path>().eq(Path::getId, customerOrg.getPathId())).orElse(null);
            if (path != null){
                customerOrg.setPathName(path.getName());
            }
            return customerOrg;
        }
        return null;
    }

    @Override
    public CustomerOrg getByOtherKey(long otherKey, String appKey) {
        CustomerOrg customerOrg = getOneOpt(new LambdaQueryWrapper<CustomerOrg>().eq(CustomerOrg::getOtherKey, otherKey).eq(CustomerOrg::getAppkey, appKey)).orElse(null);
        return customerOrg;
    }


}




