package com.tykevin.zszzz.community;

import android.view.View;

public abstract class Page {
    protected MainActivity act;
    protected android.content.Context c;
    private View root;

    Page(MainActivity a) {
        this.act = a;
        this.c = a;
    }

    public final View root() {
        if (root == null) root = onCreate();
        return root;
    }

    protected abstract View onCreate();

    void onShow() {
    }

    void onHide() {
    }

    void onUserChanged() {
    }

    /** 返回 true 表示消费了返回键 */
    boolean onBack() {
        return false;
    }
}
