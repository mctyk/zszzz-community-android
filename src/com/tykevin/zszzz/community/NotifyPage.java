package com.tykevin.zszzz.community;

import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONObject;

public class NotifyPage extends Page {

    private LinearLayout list;
    private TextView summary;
    private ScrollView sv;
    private final Ui.Busy readBusy = new Ui.Busy();

    NotifyPage(MainActivity a) {
        super(a);
    }

    @Override
    protected View onCreate() {
        LinearLayout root = Ui.col(c);
        Ui.pad(root, c, 14, 4, 14, 0);

        root.addView(Ui.hero(c, "消息", "通知与回复提醒"), Ui.lpW(ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout head = Ui.row(c);
        head.addView(Ui.tv(c, "全部通知", 14, Ui.TEXT, true));
        head.addView(new View(c), new LinearLayout.LayoutParams(0, 1, 1f));
        TextView readAll = Ui.ghostButton(c, "全部已读");
        head.addView(readAll);
        readAll.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                markAllRead();
            }
        });
        root.addView(head, Ui.lpW(ViewGroup.LayoutParams.WRAP_CONTENT));

        summary = Ui.tv(c, "", 11.5f, Ui.SUB, false);
        summary.setPadding(0, Ui.dp(c, 4), 0, Ui.dp(c, 4));
        root.addView(summary, Ui.lpW(ViewGroup.LayoutParams.WRAP_CONTENT));

        sv = new ScrollView(c);
        sv.setVerticalScrollBarEnabled(false);
        list = Ui.col(c);
        list.setPadding(0, Ui.dp(c, 4), 0, Ui.dp(c, 12));
        sv.addView(list, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        root.addView(sv, Ui.lpWeight());
        return root;
    }

    @Override
    void onShow() {
        load();
    }

    @Override
    void onUserChanged() {
        if (root().getVisibility() == View.VISIBLE) load();
    }

    private void load() {
        list.removeAllViews();
        if (Net.user == null) {
            summary.setText("");
            list.addView(loginHint());
            return;
        }
        act.progressBegin();
        summary.setText("加载中…");
        act.bg(new Runnable() {
            @Override
            public void run() {
                final JSONObject d = Net.get("api/notify/list.php?limit=30");
                act.fg(new Runnable() {
                    @Override
                    public void run() {
                        render(d);
                        act.progressEnd();
                    }
                });
            }
        });
    }

    private View loginHint() {
        LinearLayout box = Ui.col(c);
        box.setBackground(Ui.glassStrong(16));
        Ui.pad(box, c, 16, 18, 16, 18);
        box.addView(Ui.tv(c, "登录后可以查看消息通知", 13.5f, Ui.TEXT, true));
        TextView go = Ui.ghostButton(c, "去登录");
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.topMargin = Ui.dp(c, 10);
        box.addView(go, lp);
        go.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                act.select(4);
            }
        });
        return box;
    }

    private void render(JSONObject d) {
        list.removeAllViews();
        if (!Net.ok(d)) {
            summary.setText("");
            list.addView(Ui.tv(c, Net.err(d), 13, Ui.SUB, false));
            return;
        }
        JSONArray arr = d.optJSONArray("items");
        int n = arr == null ? 0 : arr.length();
        int unread = d.optInt("unread", 0);
        summary.setText(unread > 0 ? ("有 " + unread + " 条未读") : "全部已读");
        act.setUnread(unread);
        if (n == 0) {
            list.addView(Ui.tv(c, "还没有通知", 13, Ui.SUB, false));
            return;
        }
        for (int k = 0; k < n; k++) {
            JSONObject it = arr.optJSONObject(k);
            if (it == null) continue;
            list.addView(item(it));
        }
    }

    private View item(final JSONObject n) {
        LinearLayout card = Ui.row(c);
        card.setGravity(android.view.Gravity.TOP);
        card.setBackground(Ui.glassStrong(15));
        Ui.pad(card, c, 12, 10, 12, 10);
        LinearLayout.LayoutParams clp = Ui.lpW(ViewGroup.LayoutParams.WRAP_CONTENT);
        clp.bottomMargin = Ui.dp(c, 7);

        String type = n.optString("type", "");
        String icon = "like".equals(type) ? "❤" : ("reply".equals(type) ? "💬" : "📢");
        TextView ic = Ui.tv(c, icon, 15, Ui.TEXT, false);
        ic.setPadding(0, 0, Ui.dp(c, 8), 0);
        card.addView(ic);

        LinearLayout body = Ui.col(c);
        String title = n.optString("title", "");
        if (title.length() == 0) title = "系统通知";
        LinearLayout tr = Ui.row(c);
        TextView t = Ui.tv(c, title, 13, Ui.TEXT, true);
        tr.addView(t, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        if (!n.optBoolean("read")) {
            TextView dot = Ui.tv(c, "●", 9, 0xFFE0556B, false);
            tr.addView(dot);
        }
        body.addView(tr);
        String text = n.optString("body", "");
        if (text.length() > 0) {
            TextView p = Ui.tv(c, text, 12, 0xFF9FC0DC, false);
            p.setMaxLines(3);
            body.addView(p);
        }
        String actor = n.optString("actor", "系统");
        body.addView(Ui.tv(c, actor + " · " + n.optString("ago", ""), 10.5f, Ui.SUB, false));
        card.addView(body, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        card.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openItem(n);
            }
        });
        card.setLayoutParams(clp);
        return card;
    }

    private void openItem(final JSONObject n) {
        final long id = n.optLong("id", 0);
        final long threadId = n.optLong("thread_id", 0);
        if (!n.optBoolean("read") && id > 0) {
            act.bg(new Runnable() {
                @Override
                public void run() {
                    JSONObject b = new JSONObject();
                    try {
                        b.put("id", id);
                    } catch (Exception ignored) {
                    }
                    Net.post("api/notify/read.php", b);
                }
            });
        }
        if (threadId > 0) {
            act.select(1);
            if (act != null && act.getForum() != null) {
                act.getForum().openThreadById(threadId);
            }
        } else {
            load();
        }
    }

    private void markAllRead() {
        if (!readBusy.enter()) return;
        if (Net.user == null) {
            readBusy.exit();
            act.toast("请先登录");
            return;
        }
        act.bg(new Runnable() {
            @Override
            public void run() {
                JSONObject b = new JSONObject();
                try {
                    b.put("all", 1);
                } catch (Exception ignored) {
                }
                final JSONObject d = Net.post("api/notify/read.php", b);
                act.fg(new Runnable() {
                    @Override
                    public void run() {
                        readBusy.exit();
                        if (Net.ok(d)) {
                            act.setUnread(0);
                            act.toast("已全部标为已读");
                            load();
                        } else {
                            act.toast(Net.err(d));
                        }
                    }
                });
            }
        });
    }
}
