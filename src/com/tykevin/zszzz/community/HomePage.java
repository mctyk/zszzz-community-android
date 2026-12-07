package com.tykevin.zszzz.community;

import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONObject;

/** 社区首页：搜索 + 最近对话 + 常用入口 + 论坛热帖 */
public class HomePage extends Page {

    private LinearLayout root;
    private LinearLayout chatBox, hotBox;
    private boolean loaded = false;

    HomePage(MainActivity a) {
        super(a);
    }

    @Override
    protected View onCreate() {
        ScrollView sv = new ScrollView(c);
        sv.setVerticalScrollBarEnabled(false);
        root = Ui.col(c);
        Ui.pad(root, c, 0, 0, 0, Ui.dp(c, 20));
        sv.addView(root, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        root.addView(Ui.hero(c, "社区", "聊聊今天，看看大家在做什么"), Ui.lpW(ViewGroup.LayoutParams.WRAP_CONTENT));

        // 搜索框（点它跳到论坛）
        LinearLayout searchWrap = Ui.col(c);
        searchWrap.setPadding(Ui.dp(c, 20), Ui.dp(c, 4), Ui.dp(c, 20), 0);
        LinearLayout search = Ui.searchBox(c, "搜索帖子标题");
        search.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                act.select(1);
            }
        });
        searchWrap.addView(search);
        root.addView(searchWrap, Ui.lpW(ViewGroup.LayoutParams.WRAP_CONTENT));

        root.addView(Ui.section(c, "◷", "最近对话", "全部 ›"), Ui.lpW(ViewGroup.LayoutParams.WRAP_CONTENT));
        chatBox = Ui.col(c);
        Ui.pad(chatBox, c, 20, 0, 20, 0);
        root.addView(chatBox, Ui.lpW(ViewGroup.LayoutParams.WRAP_CONTENT));

        root.addView(Ui.section(c, "✦", "常用入口", ""), Ui.lpW(ViewGroup.LayoutParams.WRAP_CONTENT));
        root.addView(buildGrid(), Ui.lpW(ViewGroup.LayoutParams.WRAP_CONTENT));

        root.addView(Ui.section(c, "#", "论坛热帖", "更多 ›"), Ui.lpW(ViewGroup.LayoutParams.WRAP_CONTENT));
        hotBox = Ui.col(c);
        Ui.pad(hotBox, c, 20, 0, 20, 0);
        root.addView(hotBox, Ui.lpW(ViewGroup.LayoutParams.WRAP_CONTENT));
        return sv;
    }

    private View buildGrid() {
        LinearLayout wrap = Ui.row(c);
        wrap.setBackground(Ui.fill(Ui.CARD2, 26));
        Ui.pad(wrap, c, 14, 16, 14, 16);
        LinearLayout.LayoutParams wlp = Ui.lpW(ViewGroup.LayoutParams.WRAP_CONTENT);
        wlp.leftMargin = Ui.dp(c, 20);
        wlp.rightMargin = Ui.dp(c, 20);
        wrap.setLayoutParams(wlp);

        String[] names = {"聊天室", "论坛", "公告", "我的"};
        String[] glyphs = {"💬", "▤", "📢", "⚙"};
        int[] colors = {0xFF3E7F63, 0xFF3A5A78, 0xFF5E5140, 0xFF4A4256};
        int[] colors2 = {0xFF23483A, 0xFF233748, 0xFF3A3227, 0xFF2E2A38};
        for (int k = 0; k < names.length; k++) {
            final int idx = k;
            LinearLayout tile = Ui.col(c);
            tile.setGravity(Gravity.CENTER);
            TextView sq = Ui.tv(c, glyphs[k], 20, 0xFFFFFFFF, false);
            sq.setGravity(Gravity.CENTER);
            sq.setBackground(Ui.grad(colors[k], colors2[k], 16));
            tile.addView(sq, new LinearLayout.LayoutParams(Ui.dp(c, 52), Ui.dp(c, 52)));
            TextView label = Ui.tv(c, names[k], 10.5f, 0xFFC4CEC9, false);
            label.setPadding(0, Ui.dp(c, 7), 0, 0);
            tile.addView(label);
            tile.setClickable(true);
            tile.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    if (idx == 0) act.openChat();
                    else act.select(idx);
                }
            });
            wrap.addView(tile, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        }
        return wrap;
    }

    @Override
    void onShow() {
        load();
    }

    private void load() {
        act.progressBegin();
        act.bg(new Runnable() {
            @Override
            public void run() {
                final JSONObject chat = Net.getOnce("api/community/chat-list.php");
                final JSONObject hot = Net.get("api/community/forum-hot.php");
                act.fg(new Runnable() {
                    @Override
                    public void run() {
                        act.progressEnd();
                        renderChat(chat);
                        renderHot(hot);
                    }
                });
            }
        });
    }

    private void renderChat(JSONObject d) {
        chatBox.removeAllViews();
        JSONArray arr = d != null ? d.optJSONArray("messages") : null;
        int n = arr == null ? 0 : arr.length();
        LinearLayout card = Ui.col(c);
        card.setBackground(Ui.card());
        Ui.pad(card, c, 16, 14, 16, 14);
        if (n == 0) {
            card.addView(Ui.tv(c, "聊天室还没人说话", 12.5f, Ui.SUB, false));
        } else {
            int from = Math.max(0, n - 2);
            for (int k = from; k < n; k++) {
                JSONObject m = arr.optJSONObject(k);
                if (m == null) continue;
                LinearLayout row = Ui.row(c);
                if (k > from) row.setPadding(0, Ui.dp(c, 12), 0, 0);
                row.addView(Ui.avatar(c, m.optString("author", "?"), 40, m.optBoolean("member")));
                LinearLayout body = Ui.col(c);
                body.setPadding(Ui.dp(c, 12), 0, 0, 0);
                body.addView(Ui.tv(c, m.optString("author", "访客"), 14, Ui.TEXT, true));
                TextView msg = Ui.tv(c, m.optString("content", ""), 12.5f, 0xFFA9B5AF, false);
                msg.setMaxLines(2);
                body.addView(msg);
                row.addView(body, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                row.addView(Ui.tv(c, m.optString("time", ""), 10.5f, Ui.DIM, false));
                card.addView(row, Ui.lpW(ViewGroup.LayoutParams.WRAP_CONTENT));
            }
        }
        card.setClickable(true);
        card.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                act.openChat();
            }
        });
        chatBox.addView(card, Ui.lpW(ViewGroup.LayoutParams.WRAP_CONTENT));
    }

    private void renderHot(JSONObject d) {
        hotBox.removeAllViews();
        JSONArray arr = d != null ? d.optJSONArray("items") : null;
        int n = arr == null ? 0 : arr.length();
        if (n == 0) {
            LinearLayout card = Ui.col(c);
            card.setBackground(Ui.card());
            Ui.pad(card, c, 16, 14, 16, 14);
            card.addView(Ui.tv(c, "还没有热帖", 12.5f, Ui.SUB, false));
            hotBox.addView(card, Ui.lpW(ViewGroup.LayoutParams.WRAP_CONTENT));
            return;
        }
        int show = Math.min(3, n);
        for (int k = 0; k < show; k++) {
            final JSONObject it = arr.optJSONObject(k);
            if (it == null) continue;
            LinearLayout card = Ui.row(c);
            card.setBackground(Ui.card());
            Ui.pad(card, c, 16, 14, 16, 14);
            LinearLayout.LayoutParams clp = Ui.lpW(ViewGroup.LayoutParams.WRAP_CONTENT);
            clp.topMargin = Ui.dp(c, 8);
            TextView idx = Ui.tv(c, String.format(java.util.Locale.CHINA, "%02d", k + 1), 11.5f, Ui.ACCENT_SOFT, true);
            idx.setGravity(Gravity.CENTER);
            idx.setBackground(Ui.fill(0xFF1C1F23, 9));
            LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(Ui.dp(c, 26), Ui.dp(c, 26));
            ilp.rightMargin = Ui.dp(c, 10);
            card.addView(idx, ilp);
            LinearLayout body = Ui.col(c);
            body.addView(Ui.tv(c, it.optString("title", ""), 14, Ui.TEXT, true));
            body.addView(Ui.tv(c, it.optString("author", "") + " · " + it.optInt("views") + " 浏览 · "
                    + it.optInt("replies") + " 回复", 11, Ui.DIM, false));
            card.addView(body, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            card.setClickable(true);
            card.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    act.select(1);
                    if (act.getForum() != null) act.getForum().openThreadById(it.optLong("id", 0));
                }
            });
            hotBox.addView(card, clp);
        }
    }
}
