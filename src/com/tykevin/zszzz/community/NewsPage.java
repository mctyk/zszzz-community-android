package com.tykevin.zszzz.community;

import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONObject;

public class NewsPage extends Page {

    private LinearLayout statusCard;
    private LinearLayout newsList;
    private boolean loaded = false;

    NewsPage(MainActivity a) {
        super(a);
    }

    @Override
    protected View onCreate() {
        ScrollView sv = new ScrollView(c);
        sv.setVerticalScrollBarEnabled(false);
        LinearLayout root = Ui.col(c);
        Ui.pad(root, c, 14, 4, 14, 12);
        sv.addView(root, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout hero = Ui.hero(c, "公告", "服务器动态与状态");
        root.addView(hero, Ui.lpW(ViewGroup.LayoutParams.WRAP_CONTENT));

        statusCard = Ui.col(c);
        statusCard.setBackground(Ui.glassStrong(18));
        Ui.pad(statusCard, c, 14, 12, 14, 12);
        root.addView(statusCard, Ui.lpW(ViewGroup.LayoutParams.WRAP_CONTENT));
        renderStatusLoading();

        LinearLayout secRow = Ui.section(c, "▤", "服务器公告", "");
        root.addView(secRow, Ui.lpW(ViewGroup.LayoutParams.WRAP_CONTENT));
        TextView refreshBtn = Ui.ghostButton(c, "刷新");
        LinearLayout refreshWrap = Ui.row(c);
        refreshWrap.setPadding(0, 0, Ui.dp(c, 20), 0);
        refreshWrap.addView(new View(c), new LinearLayout.LayoutParams(0, 1, 1f));
        refreshWrap.addView(refreshBtn);
        root.addView(refreshWrap, Ui.lpW(ViewGroup.LayoutParams.WRAP_CONTENT));
        refreshBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                loaded = false;
                load();
            }
        });

        newsList = Ui.col(c);
        root.addView(newsList, Ui.lpW(ViewGroup.LayoutParams.WRAP_CONTENT));
        return sv;
    }

    @Override
    void onShow() {
        if (!loaded) {
            loaded = true;
            load();
        }
    }

    private void renderStatusLoading() {
        statusCard.removeAllViews();
        statusCard.addView(Ui.tv(c, "服务器状态", 13, Ui.TEXT, true));
        statusCard.addView(Ui.tv(c, "正在获取…", 12, Ui.SUB, false));
    }

    private void load() {
        act.progressBegin();
        renderStatusLoading();
        act.bg(new Runnable() {
            @Override
            public void run() {
                final JSONObject st = Net.get("api/system/status.php");
                final JSONObject news = Net.get("api/system/announcements.php");
                act.fg(new Runnable() {
                    @Override
                    public void run() {
                        renderStatus(st);
                        renderNews(news);
                        act.progressEnd();
                    }
                });
            }
        });
    }

    private void renderStatus(JSONObject d) {
        statusCard.removeAllViews();
        LinearLayout head = Ui.row(c);
        head.addView(Ui.tv(c, "服务器状态", 13.5f, Ui.TEXT, true));
        head.addView(new View(c), new LinearLayout.LayoutParams(0, 1, 1f));
        boolean okk = Net.ok(d);
        head.addView(Ui.pill(c, okk ? "在线" : "暂不可用", 0xFFFFFFFF, okk ? 0xFF35C08A : 0xFFB3A08C));
        statusCard.addView(head);

        if (!okk) {
            TextView t = Ui.tv(c, "状态接口暂时没有数据（官网状态服务返回异常），稍后再看。", 12, Ui.SUB, false);
            t.setPadding(0, Ui.dp(c, 6), 0, 0);
            statusCard.addView(t);
            return;
        }
        JSONObject s = d.optJSONObject("server");
        if (s == null) s = d;
        LinearLayout row = Ui.row(c);
        row.setPadding(0, Ui.dp(c, 8), 0, 0);
        row.addView(statBox("在线", s.optString("online", s.optString("players_online", "?"))));
        row.addView(statBox("上限", s.optString("max", s.optString("players_max", "?"))));
        row.addView(statBox("TPS", s.optString("tps", "?")));
        row.addView(statBox("版本", s.optString("version", "?")));
        statusCard.addView(row, Ui.lpW(ViewGroup.LayoutParams.WRAP_CONTENT));

        String ver = s.optString("motd", "");
        if (ver.length() > 0) {
            TextView t = Ui.tv(c, ver.replaceAll("<[^>]+>", ""), 11.5f, Ui.SUB, false);
            t.setPadding(0, Ui.dp(c, 8), 0, 0);
            statusCard.addView(t);
        }
    }

    private View statBox(String label, String value) {
        LinearLayout box = Ui.col(c);
        box.setPadding(0, 0, Ui.dp(c, 18), 0);
        box.addView(Ui.tv(c, value, 17, Ui.ACCENT, true));
        box.addView(Ui.tv(c, label, 10.5f, Ui.SUB, false));
        return box;
    }

    private void renderNews(JSONObject d) {
        newsList.removeAllViews();
        if (!Net.ok(d)) {
            newsList.addView(Ui.tv(c, "公告加载失败", 12.5f, Ui.SUB, false));
            return;
        }
        JSONArray arr = d.optJSONArray("items");
        int n = arr == null ? 0 : arr.length();
        if (n == 0) {
            newsList.addView(Ui.tv(c, "暂无公告", 12.5f, Ui.SUB, false));
            return;
        }
        for (int k = 0; k < n; k++) {
            JSONObject it = arr.optJSONObject(k);
            if (it == null) continue;
            newsList.addView(newsCard(it));
        }
    }

    private View newsCard(final JSONObject it) {
        LinearLayout card = Ui.col(c);
        card.setBackground(Ui.glassStrong(16));
        Ui.pad(card, c, 13, 11, 13, 11);
        LinearLayout.LayoutParams clp = Ui.lpW(ViewGroup.LayoutParams.WRAP_CONTENT);
        clp.bottomMargin = Ui.dp(c, 8);

        LinearLayout top = Ui.row(c);
        String tag = it.optString("tag", "");
        if (tag.length() > 0) {
            TextView pill = Ui.pill(c, tagLabel(tag), 0xFF3C6BA8, 0x265FD3A8);
            LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            plp.rightMargin = Ui.dp(c, 6);
            top.addView(pill, plp);
        }
        top.addView(Ui.tv(c, it.optString("date", ""), 10.5f, Ui.SUB, false));
        if (it.optBoolean("pinned")) {
            TextView pin = Ui.pill(c, "置顶", 0xFFFFFFFF, 0xFFE06C4A);
            LinearLayout.LayoutParams plp2 = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            plp2.leftMargin = Ui.dp(c, 6);
            top.addView(pin, plp2);
        }
        card.addView(top);

        TextView title = Ui.tv(c, it.optString("title", ""), 14.5f, Ui.TEXT, true);
        title.setPadding(0, Ui.dp(c, 5), 0, Ui.dp(c, 4));
        card.addView(title);

        final TextView body = Ui.tv(c, it.optString("content", ""), 12.5f, 0xFFD5E6F5, false);
        body.setLineSpacing(Ui.dp(c, 1.5f), 1.12f);
        body.setMaxLines(3);
        card.addView(body);

        final TextView more = Ui.tv(c, "展开 ▾", 11, Ui.ACCENT, true);
        more.setPadding(0, Ui.dp(c, 4), 0, 0);
        card.addView(more);
        card.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                boolean expanded = body.getMaxLines() == Integer.MAX_VALUE;
                body.setMaxLines(expanded ? 3 : Integer.MAX_VALUE);
                more.setText(expanded ? "展开 ▾" : "收起 ▴");
            }
        });

        card.setLayoutParams(clp);
        return card;
    }

    private String tagLabel(String tag) {
        if ("update".equals(tag)) return "更新";
        if ("event".equals(tag)) return "活动";
        if ("fix".equals(tag)) return "修复";
        return tag;
    }
}
