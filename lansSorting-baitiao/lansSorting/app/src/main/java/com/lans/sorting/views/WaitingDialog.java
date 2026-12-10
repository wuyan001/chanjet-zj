package com.lans.sorting.views;

import android.content.Context;
import android.os.Bundle;
import android.view.WindowManager;

import androidx.appcompat.app.AlertDialog;

import com.lans.sorting.R;


/**
 * Created by Administrator on 2018/7/18.
 */

public class WaitingDialog extends AlertDialog {

    public WaitingDialog(Context context) {
        super(context, R.style.WaitingDialog);
    }

    public WaitingDialog(Context context, int theme) {
        super(context, theme);
    }

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.dialog_waiting);
        //设置不可取消，点击其他区域不能取消，实际中可以抽出去封装供外部设置
        setCancelable(true); //设置为可取消
        setCanceledOnTouchOutside(true);

        //dialog占整体,但内容只显示一部分
        WindowManager.LayoutParams params = getWindow().getAttributes();
        params.width = WindowManager.LayoutParams.MATCH_PARENT;
        params.height = WindowManager.LayoutParams.MATCH_PARENT;
        //params.type = WindowManager.LayoutParams.TYPE_TOAST;
        getWindow().setAttributes(params);
    }

}
