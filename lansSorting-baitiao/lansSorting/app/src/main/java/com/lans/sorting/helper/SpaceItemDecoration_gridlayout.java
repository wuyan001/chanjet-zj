package com.lans.sorting.helper;

import android.graphics.Rect;
import android.view.View;

import androidx.recyclerview.widget.RecyclerView;

/**
 * Created by admin on 2018/7/26.
 */

public class SpaceItemDecoration_gridlayout extends RecyclerView.ItemDecoration {
    int space;
    int spanCount;
    public SpaceItemDecoration_gridlayout(int space, int spanCount) {
        this.space = space;
        this.spanCount = spanCount;
    }

    @Override
    public void getItemOffsets(Rect outRect, View view, RecyclerView parent, RecyclerView.State state) {
        if (parent.getChildLayoutPosition(view)<spanCount){
            outRect.top = 0;
            outRect.left = space;
        }else{
            outRect.top = space;
            outRect.left = space;
        }

        if (parent.getChildLayoutPosition(view) % spanCount == 0){
            outRect.left = 0;
        }
    }
}