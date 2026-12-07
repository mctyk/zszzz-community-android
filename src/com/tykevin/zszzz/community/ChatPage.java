package com.tykevin.zszzz.community;

import android.graphics.Typeface;
import android.os.Handler;
import android.os.Looper;
import android.text.InputFilter;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.view.inputmethod.EditorInfo;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONObject;

public class ChatPage extends Page {

    private ScrollView scroll;
    private LinearLayout list;
    private TextView online, quotaText, sendBtn;
    private EditText nickInput, msgInput;
    private LinearLayout nickWrap;

    private final Handler h = new Handler(Looper.getMainLooper());
    private long lastId = 0;
    private boolean visible = false;
    private boolean loading = false;
    private boolean atBottom = true;
    private final Ui.Busy sendBusy = new Ui.Busy();

    ChatPage(MainActivity a) {
        super(a);
    }

    @Override
    protected View onCreate() {
        LinearLayout root = Ui.col(c);
        Ui.pad(root, c, 14, 4, 14, 0);

        LinearLayout head = Ui.row(c);
        TextView t = Ui.tv(c, "实时聊天室", 15, Ui.TEXT, true);
        head.addView(t);
        View live = new View(c);
        live.setBackground(Ui.round(0xFF35C08A));
        live.setAlpha(1f);
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(Ui.dp(c, 6), Ui.dp(c, 6));
        dlp.leftMargin = Ui.dp(c, 7);
        head.addView(live, dlp);
        online = Ui.tv(c, "", 11.5f, Ui.SUB, false);
        LinearLayout.LayoutParams olp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        olp.leftMargin = Ui.dp(c, 8);
        head.addView(online, olp);
        head.addView(new View(c), new LinearLayout.LayoutParams(0, 1, 1f));
        quotaText = Ui.tv(c, "", 10.5f, Ui.SUB, false);
        head.addView(quotaText);
        root.addView(head, Ui.lpW(ViewGroup.LayoutParams.WRAP_CONTENT));

        scroll = new ScrollView(c);
        scroll.setVerticalScrollBarEnabled(false);
        scroll.setClipToPadding(false);
        Ui.pad(scroll, c, 2, 8, 2, 8);
        list = Ui.col(c);
        list.setPadding(0, Ui.dp(c, 4), 0, Ui.dp(c, 8));
        scroll.addView(list, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        scroll.setOnScrollChangeListener(new View.OnScrollChangeListener() {
            @Override
            public void onScrollChange(View v, int sx, int sy, int osx, int osy) {
                View child = scroll.getChildAt(0);
                if (child == null) return;
                atBottom = child.getBottom() - (scroll.getScrollY() + scroll.getHeight()) < Ui.dp(c, 90);
            }
        });
        root.addView(scroll, Ui.lpWeight());

        LinearLayout composer = Ui.col(c);
        composer.setBackground(Ui.glassStrong(16));
        Ui.pad(composer, c, 10, 8, 10, 8);
        LinearLayout.LayoutParams clp = Ui.lpW(ViewGroup.LayoutParams.WRAP_CONTENT);
        clp.bottomMargin = Ui.dp(c, 6);

        nickWrap = Ui.row(c);
        nickWrap.setVisibility(View.GONE);
        TextView nickLabel = Ui.tv(c, "昵称", 11, Ui.SUB, false);
        LinearLayout.LayoutParams nllp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        nllp.rightMargin = Ui.dp(c, 6);
        nickWrap.addView(nickLabel, nllp);
        nickInput = new EditText(c);
        nickInput.setHint("留空则显示为访客");
        nickInput.setTextSize(12);
        nickInput.setSingleLine(true);
        nickInput.setTextColor(Ui.TEXT);
        nickInput.setHintTextColor(0x667FA8D0);
        nickInput.setBackground(null);
        nickInput.setPadding(Ui.dp(c, 6), 0, 0, 0);
        nickInput.setFilters(new InputFilter[]{new InputFilter.LengthFilter(16)});
        nickWrap.addView(nickInput, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        composer.addView(nickWrap, Ui.lpW(ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout row = Ui.row(c);
        msgInput = new EditText(c);
        msgInput.setHint("说点什么…");
        msgInput.setTextSize(14);
        msgInput.setTextColor(Ui.TEXT);
        msgInput.setHintTextColor(0x667FA8D0);
        msgInput.setMinLines(1);
        msgInput.setMaxLines(3);
        msgInput.setBackground(Ui.fill(0x0FFFFFFF, 14));
        msgInput.setPadding(Ui.dp(c, 12), Ui.dp(c, 9), Ui.dp(c, 12), Ui.dp(c, 9));
        msgInput.setFilters(new InputFilter[]{new InputFilter.LengthFilter(300)});
        msgInput.setImeOptions(EditorInfo.IME_ACTION_SEND);
        msgInput.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, android.view.KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_SEND) {
                    send();
                    return true;
                }
                return false;
            }
        });
        row.addView(msgInput, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        sendBtn = Ui.primaryButton(c, "发送");
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.leftMargin = Ui.dp(c, 8);
        row.addView(sendBtn, slp);
        sendBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                send();
            }
        });
        composer.addView(row, Ui.lpW(ViewGroup.LayoutParams.WRAP_CONTENT));

        root.addView(composer, clp);
        updateIdentity();
        return root;
    }

    private void updateIdentity() {
        if (nickWrap == null) return;
        boolean guest = Net.user == null;
        nickWrap.setVisibility(guest ? View.VISIBLE : View.GONE);
    }

    @Override
    void onShow() {
        visible = true;
        updateIdentity();
        if (list.getChildCount() == 0) load(true);
        schedule(200);
    }

    @Override
    void onHide() {
        visible = false;
        h.removeCallbacksAndMessages(null);
    }

    @Override
    void onUserChanged() {
        updateIdentity();
    }

    private void schedule(long delay) {
        h.removeCallbacksAndMessages(null);
        // 兜底：万一 loading 卡住，10 秒后强制恢复
        h.postDelayed(new Runnable() {
            @Override
            public void run() {
                loading = false;
            }
        }, 10000);
        h.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (!visible) return;
                load(false);
            }
        }, delay);
    }

    private void load(final boolean reset) {
        if (loading) return;
        loading = true;
        if (reset) act.progressBegin();
        act.bg(new Runnable() {
            @Override
            public void run() {
                final JSONObject d = Net.getOnce("api/community/chat-list.php" + (reset ? "" : "?after=" + lastId));
                act.fg(new Runnable() {
                    @Override
                    public void run() {
                        loading = false;
                        apply(d, reset);
                        if (reset) act.progressEnd();
                        schedule(3000);
                    }
                });
            }
        });
    }

    private void apply(JSONObject d, boolean reset) {
        if (!visible) return;
        if (!Net.ok(d)) {
            if (reset && list.getChildCount() == 0) {
                list.addView(emptyView("连不上聊天室，点这里重试"));
            }
            return;
        }
        JSONArray arr = d.optJSONArray("messages");
        if (reset) {
            list.removeAllViews();
            lastId = 0;
        }
        int n = arr == null ? 0 : arr.length();
        if (n > 0) {
            View e = list.getChildAt(0);
            if (e != null && e.getTag() != null && "empty".equals(e.getTag())) list.removeAllViews();
            for (int k = 0; k < n; k++) {
                JSONObject m = arr.optJSONObject(k);
                if (m == null) continue;
                list.addView(bubble(m));
                lastId = Math.max(lastId, m.optLong("id", 0));
            }
        } else if (reset && list.getChildCount() == 0) {
            list.addView(emptyView("还没有人说话，来打个招呼吧 👋"));
        }
        int on = d.optInt("online", -1);
        if (on >= 0) {
            online.setText(" · " + on + " 人在线");
        }
        scrollToBottomIfNeeded();
    }

    private void scrollToBottomIfNeeded() {
        if (!atBottom) return;
        scroll.post(new Runnable() {
            @Override
            public void run() {
                View child = scroll.getChildAt(0);
                if (child != null) scroll.scrollTo(0, child.getHeight());
            }
        });
    }

    private TextView emptyView(final String text) {
        TextView t = Ui.tv(c, text, 13, Ui.SUB, false);
        t.setTag("empty");
        t.setClickable(true);
        t.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                list.removeAllViews();
                lastId = 0;
                loading = false;
                load(true);
            }
        });
        t.setGravity(Gravity.CENTER);
        t.setPadding(0, Ui.dp(c, 40), 0, Ui.dp(c, 40));
        return t;
    }

    private View bubble(JSONObject m) {
        String author = m.optString("author", "访客");
        String content = m.optString("content", "");
        boolean mine = m.optBoolean("mine", false);
        boolean member = m.optBoolean("member", false);
        String time = m.optString("time", "");

        LinearLayout row = Ui.row(c);
        row.setGravity(mine ? Gravity.END : Gravity.START);
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        rlp.bottomMargin = Ui.dp(c, 9);
        row.setLayoutParams(rlp);

        LinearLayout body = Ui.col(c);
        body.setGravity(mine ? Gravity.END : Gravity.START);

        LinearLayout meta = Ui.row(c);
        if (mine) meta.setGravity(Gravity.END);
        String whoText = mine ? "我" : author;
        TextView who = Ui.tv(c, whoText + (time.length() > 0 ? "  " + time : ""), 10.5f, 0xFF9FC0DC, true);
        who.setMaxLines(1);
        meta.addView(who);
        if (member) {
            TextView badge = Ui.pill(c, "注册", Ui.ACCENT, 0x265FD3A8);
            LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            blp.leftMargin = Ui.dp(c, 5);
            meta.addView(badge, blp);
        }
        if (mine) {
            LinearLayout.LayoutParams mlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            mlp.gravity = Gravity.END;
            body.addView(meta, mlp);
        } else {
            body.addView(meta);
        }

        TextView txt = Ui.tv(c, content, 13.5f, mine ? 0xFFFFFFFF : Ui.TEXT, false);
        txt.setTextIsSelectable(true);
        if (mine) {
            txt.setBackground(Ui.grad(Ui.BLUE, Ui.ACCENT, 13));
        } else {
            txt.setBackground(Ui.fill(0x14FFFFFF, 13));
        }
        txt.setPadding(Ui.dp(c, 11), Ui.dp(c, 8), Ui.dp(c, 11), Ui.dp(c, 8));
        txt.setMaxWidth(Ui.dp(c, 250));
        txt.setMinWidth(Ui.dp(c, 44));
        LinearLayout.LayoutParams xlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        xlp.topMargin = Ui.dp(c, 3);
        body.addView(txt, xlp);

        if (!mine) {
            LinearLayout.LayoutParams alp = new LinearLayout.LayoutParams(Ui.dp(c, 30), Ui.dp(c, 30));
            alp.rightMargin = Ui.dp(c, 8);
            alp.gravity = Gravity.TOP;
            row.addView(Ui.avatar(c, author, 30, member), alp);
            row.addView(body, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
        } else {
            row.addView(body, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT));
        }
        return row;
    }

    private void send() {
        final String content = msgInput.getText().toString().trim();
        if (content.length() == 0) {
            act.toast("先写点什么吧");
            return;
        }
        final String nick = nickInput.getText() == null ? "" : nickInput.getText().toString().trim();
        if (!sendBusy.enter()) return;
        Ui.btn(sendBtn, true, "发送中…", "发送");
        act.bg(new Runnable() {
            @Override
            public void run() {
                JSONObject body = new JSONObject();
                try {
                    body.put("content", content);
                    if (Net.user == null && nick.length() > 0) body.put("nickname", nick);
                } catch (Exception ignored) {
                }
                final JSONObject d = Net.post("api/community/chat-send.php", body);
                act.fg(new Runnable() {
                    @Override
                    public void run() {
                        sendBusy.exit();
                        Ui.btn(sendBtn, false, "发送中…", "发送");
                        if (Net.ok(d)) {
                            msgInput.setText("");
                            JSONObject msg = d.optJSONObject("message");
                            if (msg != null) {
                                View e = list.getChildAt(0);
                                if (e != null && "empty".equals(e.getTag())) list.removeAllViews();
                                list.addView(bubble(msg));
                                lastId = Math.max(lastId, msg.optLong("id", 0));
                                atBottom = true;
                                scrollToBottomIfNeeded();
                            }
                            renderQuota(d.optJSONObject("quota"));
                        } else {
                            String err = d.optString("error", "");
                            if ("hourly_limit".equals(err)) {
                                act.toast("本小时额度用完了，可到官网完成人机验证重置");
                            } else {
                                act.toast(Net.err(d));
                            }
                        }
                    }
                });
            }
        });
    }

    private void renderQuota(JSONObject q) {
        if (q == null) return;
        JSONObject minute = q.optJSONObject("minute");
        JSONObject hour = q.optJSONObject("hour");
        StringBuilder sb = new StringBuilder();
        if (minute != null) sb.append("本分钟 ").append(minute.optInt("used")).append("/").append(minute.optInt("limit"));
        if (hour != null) {
            if (sb.length() > 0) sb.append(" · ");
            sb.append("本小时 ").append(hour.optInt("used")).append("/").append(hour.optInt("limit"));
        }
        quotaText.setText(sb.toString());
    }
}
