package com.dhds.dhds;

import android.content.Context;
import android.graphics.Rect;
import android.view.View;

import androidx.annotation.DimenRes;
import androidx.annotation.NonNull;
import androidx.recyclerview.widget.RecyclerView;

public class ItemOffSetDecoration extends RecyclerView.ItemDecoration{
    private int mItemOffSet;
    public ItemOffSetDecoration(int ItemOffSet){
        mItemOffSet = ItemOffSet;
    }
    public ItemOffSetDecoration(@NonNull Context context, @DimenRes int itemOffSetId){
        this(context.getResources().getDimensionPixelSize(itemOffSetId));
    }

    @Override
    public void getItemOffsets(@NonNull Rect outRect, @NonNull View view, @NonNull RecyclerView parent, @NonNull RecyclerView.State state) {
        super.getItemOffsets(outRect, view, parent, state);
        outRect.set(0,mItemOffSet,mItemOffSet,mItemOffSet);
    }
}
