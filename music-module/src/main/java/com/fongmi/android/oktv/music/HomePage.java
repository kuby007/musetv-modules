package com.fongmi.android.oktv.music;

import android.graphics.Color;
import android.os.Bundle;
import android.view.View;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import com.fongmi.vodplus.module.ModulePage;
import com.fongmi.vodplus.module.PageHost;

/** 自有音乐首页（仅入口进入）：薄荷青绿底与播放层色调同系。 */
final class HomePage implements ModulePage {
    @Override public String title() { return "音乐"; }

    @Override public View createView(PageHost host, Bundle state) {
        LinearLayout body = new LinearLayout(host.context());
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(host, 20), dp(host, 18), dp(host, 20), dp(host, 24));
        body.setBackgroundColor(Color.rgb(232, 248, 243));
        body.addView(text(host, "音乐", 26, Color.rgb(8, 61, 52), true));
        body.addView(text(host, "推荐 · 榜单 · 歌单 · 频道 · 听书 · 歌手 · 我的", 15, Color.rgb(20, 120, 100), false));
        body.addView(card(host, "每日推荐", "从站源点歌直达播放界面，播放列表与音源由详情页提供。"));
        body.addView(card(host, "歌单推荐", "歌词与图片由本模块呈现；听书同走插件播放界面。"));
        body.addView(card(host, "我的", "收藏、历史与队列沿用宿主数据，不另建账号体系。"));
        ScrollView scroll = new ScrollView(host.context());
        scroll.addView(body);
        return scroll;
    }

    private TextView card(PageHost host, String title, String desc) {
        TextView view = text(host, title + "\n" + desc, 16, Color.rgb(8, 61, 52), false);
        view.setPadding(dp(host, 16), dp(host, 14), dp(host, 16), dp(host, 14));
        view.setBackgroundColor(Color.WHITE);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(-1, -2);
        lp.setMargins(0, dp(host, 12), 0, 0);
        view.setLayoutParams(lp);
        return view;
    }

    private TextView text(PageHost host, String value, int sp, int color, boolean bold) {
        TextView view = new TextView(host.context());
        view.setText(value);
        view.setTextSize(sp);
        view.setTextColor(color);
        if (bold) view.setTypeface(android.graphics.Typeface.DEFAULT_BOLD);
        return view;
    }

    private int dp(PageHost host, int value) {
        return Math.round(host.context().getResources().getDisplayMetrics().density * value);
    }
}
