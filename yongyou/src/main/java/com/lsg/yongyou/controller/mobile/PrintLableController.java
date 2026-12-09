package com.lsg.yongyou.controller.mobile;


import com.baomidou.mybatisplus.core.conditions.update.LambdaUpdateWrapper;
import com.lsg.yongyou.bean.Label;
import com.lsg.yongyou.bean.LableWidget;
import com.lsg.yongyou.bean.User;
import com.lsg.yongyou.service.LabelService;
import com.lsg.yongyou.service.LableWidgetService;
import com.lsg.yongyou.utils.LansTools;
import com.lsg.yongyou.utils.Result;
import org.springframework.beans.factory.annotation.Autowired;
import org.springframework.transaction.annotation.Transactional;
import org.springframework.web.bind.annotation.*;

import java.util.List;

@RestController
@RequestMapping("printlabel")

public class PrintLableController {
    @Autowired
    LabelService labelService;
    @Autowired
    LableWidgetService lableWidgetService;

    @PostMapping("saveOrUpdate")
    @Transactional
    public Result saveOrUpdate(@RequestBody Label label) {
        User user = LansTools.getUser();
         //1.将本地的都删除掉
        boolean remove = labelService.remove(new LambdaUpdateWrapper<Label>().eq(Label::getOrgId, user.getAppkey()));
        //2.重新添加
        label.setOrgId(user.getAppkey());
        boolean save = labelService.saveOrUpdate(label);
        label.getWidgets().forEach(widget -> {
            widget.setLabelId(label.getId());
        });
        boolean save1 = lableWidgetService.saveOrUpdateBatch(label.getWidgets());

        return  Result.success();
    }

    @GetMapping("getLableByOrgId")
    public Result getLableByOrgId(){
        User user = LansTools.getUser();
        List<Label> list = labelService.list(new LambdaUpdateWrapper<Label>().eq(Label::getOrgId, user.getAppkey()));
        list.forEach(label -> {
            List<LableWidget> list_item = lableWidgetService.list(new LambdaUpdateWrapper<LableWidget>().eq(LableWidget::getLabelId, label.getId()));
            label.setWidgets(list_item);
        });
        return  Result.success(list);
    }
}






































