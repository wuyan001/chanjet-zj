package com.lans.sorting.views;

import android.content.Context;
import android.content.res.TypedArray;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Paint;
import android.graphics.Rect;
import android.graphics.Typeface;
import android.util.AttributeSet;
import android.widget.ProgressBar;


import com.lans.sorting.R;


/**
 * Created by admin on 2017/11/15.
 */

public class MyProgressBar extends ProgressBar {
    private Paint mPaint;
    private String text = "";
    /**
     * 模式
     * 0.文字在中间固定
     * 1.文字在中间并随进度移动
     * 2.文字在进度条上方,并随进度移动
     * 3.不要文字
     */
    private int mode = 1;
    /**
     * 文字移动的实时x轴位置
     */
    private float scrollDistance;

    public MyProgressBar(Context context) {
        super(context);
//        setProgressDrawable(ContextCompat.getDrawable(getContext(), R.drawable.progress_bar_radius_background));
        initText();
    }

    public MyProgressBar(Context context, AttributeSet attrs) {
        super(context, attrs);
//        setProgressDrawable(ContextCompat.getDrawable(getContext(), R.drawable.progress_bar_radius_background));
        initText();
        initattrs(context, attrs);

    }


    public MyProgressBar(Context context, AttributeSet attrs, int defStyleAttr) {
        super(context, attrs, defStyleAttr);
//        setProgressDrawable(ContextCompat.getDrawable(getContext(), R.drawable.progress_bar_radius_background));
        initText();
        initattrs(context, attrs);

    }

    private void initattrs(Context context, AttributeSet attrs) {
        TypedArray typedArray = context.obtainStyledAttributes(attrs, R.styleable.MyProgressBar);
        mode = typedArray.getInt(R.styleable.MyProgressBar_mode, 1);
        typedArray.recycle();
    }

    /**
     * 超过最大值时候,onDraw方法不调用了
     *
     * @param canvas
     */
    @Override
    protected synchronized void onDraw(Canvas canvas) {
        // TODO Auto-generated method stub
        super.onDraw(canvas);
        //this.setText();
        Rect rect = new Rect();
        this.mPaint.getTextBounds(this.text, 0, this.text.length(), rect);
        int x = (getWidth() / 2) - rect.centerX();
        int y = (getHeight() / 2) - rect.centerY();
        if (mode == 1) {
            canvas.drawText(this.text, x, y, this.mPaint);
        } else if (mode == 2) {
            scrollDistance = (float) ((1.0 / this.getMax()) * getWidth() * this.getProgress());
            if (rect.width() + scrollDistance < this.getWidth()) {
                canvas.drawText(this.text, scrollDistance, y, this.mPaint);
            } else {
                canvas.drawText(this.text, this.getWidth() - rect.width(), y, this.mPaint);
            }
        }
    }


    private void setText(int pressed) {
        this.text= pressed + "/" +this.getMax();
    }
    @Override
    public synchronized void setProgress(int progress) {
        setText(progress);
        super.setProgress(progress);
    }
    private void initText() {
        this.mPaint = new Paint();
        mPaint.setTypeface(Typeface.defaultFromStyle(Typeface.BOLD));
        mPaint.setFakeBoldText(true);
//        this.mPaint.setColor(Color.GREEN);
        this.mPaint.setColor(Color.WHITE);
    }


}
