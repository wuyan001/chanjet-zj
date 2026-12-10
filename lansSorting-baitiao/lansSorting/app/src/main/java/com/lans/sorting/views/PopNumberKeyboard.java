package com.lans.sorting.views;

import android.app.Activity;
import android.graphics.drawable.ColorDrawable;
import android.text.TextUtils;
import android.view.Gravity;
import android.view.View;
import android.widget.Button;
import android.widget.PopupWindow;
import android.widget.TextView;

import androidx.constraintlayout.widget.Group;

import com.lans.sorting.R;
import com.lans.sorting.utils.DensityUtils;

/**
 * mode:
 * 0,默认,带有小数位
 * 1,不带小数位,只有正数
 */
public class PopNumberKeyboard extends PopupWindow implements View.OnClickListener {

    CallbackSure callbackSure;
    CallbackSureStr callbackSureStr;

    private String initValue;//初始值
    private Button mBt0;
    private Button mBt1;
    private Button mBt2;
    private Button mBt3;
    private Button mBt4;
    private Button mBt5;
    private Button mBt6;
    private Button mBt7;
    private Button mBt8;
    private Button mBt9;
    private Button mBtDoint;
    private Button mBtDelete;
    private Button mBtEnter;
    private TextView tvArg2;
    private TextView tv_arg1;
    private Group group_mode;

    private Activity mActivity;
    public PopNumberKeyboard(Builder builder) {
        setFocusable(true);
        setTouchable(true);
        setOutsideTouchable(true);
        setBackgroundDrawable(new ColorDrawable());
        setAnimationStyle(R.style.popwin_anim_style);

      int  wpx = (int) (DensityUtils.getScreenSize(false) * 0.6);
        setWidth(wpx);
        setHeight(wpx);

        if (builder.onDismissListener != null) {
            setOnDismissListener(builder.onDismissListener);
        }

        setview(builder);
        initValue = builder.arg2;
        callbackSure = builder.sure;
        callbackSureStr = builder.sureStr;
    }
    private void setview(Builder builder) {
        this.mActivity = builder.activity;
        View view = View.inflate(mActivity, R.layout.pop_number_keyboard, null);
        setContentView(view);
         initView(view);
        if (builder.mode == 1) {
            group_mode.setVisibility(View.GONE);
        }
        tv_arg1.setText(builder.arg1);
        tvArg2.setText(builder.arg2);

    }

    private void initView(View view) {
        mBt0 = view.findViewById(R.id.bt_0);
        mBt1 = view.findViewById(R.id.bt_1);
        mBt2 = view.findViewById(R.id.bt_2);
        mBt3 = view.findViewById(R.id.bt_3);
        mBt4 = view.findViewById(R.id.bt_4);
        mBt5 = view.findViewById(R.id.bt_5);
        mBt6 = view.findViewById(R.id.bt_6);
        mBt7 = view.findViewById(R.id.bt_7);
        mBt8 = view.findViewById(R.id.bt_8);
        mBt9 = view.findViewById(R.id.bt_9);
        mBtDoint = view.findViewById(R.id.bt_doint);
        mBtDelete = view.findViewById(R.id.bt_delete);
        mBtEnter = view.findViewById(R.id.bt_enter);
        tvArg2 = view.findViewById(R.id.tv_arg2);
        tv_arg1 = view.findViewById(R.id.tv_arg1);
        group_mode = view.findViewById(R.id.group_mode);
        mBt0.setOnClickListener(this);
        mBt1.setOnClickListener(this);
        mBt2.setOnClickListener(this);
        mBt3.setOnClickListener(this);
        mBt4.setOnClickListener(this);
        mBt5.setOnClickListener(this);
        mBt6.setOnClickListener(this);
        mBt7.setOnClickListener(this);
        mBt8.setOnClickListener(this);
        mBt9.setOnClickListener(this);
        mBtDoint.setOnClickListener(this);
        mBtDelete.setOnClickListener(this);
        mBtEnter.setOnClickListener(this);

    }
    @Override
    public void onClick(View view) {
        if (view.getId() == R.id.bt_delete){
            tvArg2.setText("");
        }else if (view.getId() == R.id.bt_enter){
              enterNum();
        }else{
            setNum(view);
        }
    }

    private void enterNum() {
        String content = tvArg2.getText().toString();
        if (TextUtils.isEmpty(content)) {
            content = "0";
        } else if (content.endsWith(".")) {
            content = content.substring(0, content.length() - 1);

        }
        double data = Double.parseDouble(content);

        //校验---是否可输入0
//        if (data == 0) {
//            T.showShortCenter("数字无效,请重新输入");
//        } else {
//            dismiss();
//            callbackSure.sure(data);
//        }


        dismiss();
        if (callbackSure != null){
            callbackSure.sure(data);
        }
        if (callbackSureStr !=null){
            callbackSureStr.sure(content);
        }
    }

    private void setNum(View view) {
        String content = tvArg2.getText().toString();
        String num = ((TextView) view).getText().toString();

        if (content.endsWith(".") && num.equals(".")) {
            return;
        }
        if (callbackSureStr !=null){
            tvArg2.append(num); //输入什么就是什么
        }else{
            if (content.length() == 0  && num.equals("0")) {
                tvArg2.setText("0.");
                return;
            }

            if (content.equals(initValue)) {
                initValue = "-1";//修改默认值
                if (num.equals(".") || num.equals("0")) {
                    tvArg2.setText("0.");
                } else {
                    tvArg2.setText(num);
                }
            } else {
                if (TextUtils.isEmpty(content) && num.equals(".")) {
                    tvArg2.setText("0.");
                } else {
                    tvArg2.append(num);
                }

            }
        }

    }

    public void showPop() {
        if (this.isShowing()) {
            dismiss();
        }
        showAtLocation(mActivity.getWindow().getDecorView(), Gravity.CENTER, 0, 0);
    }



    public static class Builder {
        private Activity activity;
        private int mode = 1;
        private String arg1;
        private String arg2;
        private OnDismissListener onDismissListener;
        private CallbackSure sure;
        private CallbackSureStr sureStr;

        public Builder(Activity activity) {
            this.activity = activity;
        }

        public Builder setCallEnter(CallbackSure sure) {
            this.sure = sure;
            return this;
        }

        public Builder setCallStrEnter(CallbackSureStr sure) {
            this.sureStr = sure;
            return this;
        }

        public Builder setOnDismissListener(OnDismissListener onDismissListener) {
            this.onDismissListener = onDismissListener;
            return this;
        }

        public Builder setArg1(String arg) {
            this.arg1 = arg;
            return this;
        }

        public Builder setArg2(String arg) {
            this.arg2 = arg;
            return this;
        }
        public Builder setDecimalMode() {
            this.mode = 2;
            return this;
        }
        public PopNumberKeyboard build() {
            return new PopNumberKeyboard(this);
        }

    }

    public interface CallbackSure {
        void sure(double sure_num);
    }
    public interface CallbackSureStr {
        void sure(String sure_num);
    }
}
