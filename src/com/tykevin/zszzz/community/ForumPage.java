package com.tykevin.zszzz.community;

import android.graphics.Typeface;
import android.text.InputFilter;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.util.ArrayList;
import java.util.List;

public class ForumPage extends Page {

    private FrameLayout root;
    private LinearLayout listPane;
    private LinearLayout stream;
    private LinearLayout chipRow;
    private LinearLayout editor;
    private LinearLayout detailPane;
    private LinearLayout detailBody;
    private LinearLayout replyBox;
    private EditText replyInput;
    private LinearLayout pager;
    private TextView loadMore;

    private String cat = "all";
    private int page = 1;
    private int pages = 1;
    private JSONObject categories;
    private boolean loading = false;
    private long openId = 0;
    private final List<String> catKeys = new ArrayList<String>();

    private EditText edTitle, edContent;
    private String edCat = "general";
    private LinearLayout edCatRow;
    private TextView pubBtn, replySend;
    private final Ui.Busy postBusy = new Ui.Busy();
    private final Ui.Busy replyBusy = new Ui.Busy();
    private final Ui.Busy likeBusy = new Ui.Busy();

    ForumPage(MainActivity a) {
        super(a);
    }

    @Override
    protected View onCreate() {
        root = new FrameLayout(c);

        final android.widget.TextView fab = Ui.fab(c, "＋");
        FrameLayout.LayoutParams flp = new FrameLayout.LayoutParams(Ui.dp(c, 54), Ui.dp(c, 54),
                android.view.Gravity.BOTTOM | android.view.Gravity.END);
        flp.rightMargin = Ui.dp(c, 18);
        flp.bottomMargin = Ui.dp(c, 18);
        root.addView(fab, flp);
        fab.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (Net.user == null) {
                    act.toast("发帖需要先登录");
                    return;
                }
                toggleEditor(true);
            }
        });

        listPane = Ui.col(c);
        Ui.pad(listPane, c, 14, 4, 14, 0);

        listPane.addView(Ui.hero(c, "论坛", "沉淀经验，也留下故事"), Ui.lpW(ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout searchWrap = Ui.col(c);
        searchWrap.setPadding(Ui.dp(c, 20), Ui.dp(c, 4), Ui.dp(c, 20), 0);
        searchWrap.addView(Ui.searchBox(c, "搜索帖子标题（本地筛选）"));
        listPane.addView(searchWrap, Ui.lpW(ViewGroup.LayoutParams.WRAP_CONTENT));

        HorizontalScrollView hs = new HorizontalScrollView(c);
        hs.setHorizontalScrollBarEnabled(false);
        chipRow = Ui.row(c);
        chipRow.setPadding(0, Ui.dp(c, 8), 0, Ui.dp(c, 4));
        hs.addView(chipRow);
        listPane.addView(hs, Ui.lpW(ViewGroup.LayoutParams.WRAP_CONTENT));

        ScrollView sv = new ScrollView(c);
        sv.setVerticalScrollBarEnabled(false);
        stream = Ui.col(c);
        stream.setPadding(0, Ui.dp(c, 4), 0, Ui.dp(c, 10));
        sv.addView(stream, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        listPane.addView(sv, Ui.lpWeight());

        pager = Ui.row(c);
        pager.setGravity(Gravity.CENTER);
        Ui.pad(pager, c, 0, 4, 0, 8);
        listPane.addView(pager, Ui.lpW(ViewGroup.LayoutParams.WRAP_CONTENT));

        editor = buildEditor();
        editor.setVisibility(View.GONE);
        listPane.addView(editor, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));

        detailPane = buildDetail();
        detailPane.setVisibility(View.GONE);

        root.addView(listPane, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        root.addView(detailPane, new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.MATCH_PARENT));
        return root;
    }

    /* ---------------- 发帖编辑器 ---------------- */
    private LinearLayout buildEditor() {
        LinearLayout box = Ui.col(c);
        box.setBackground(Ui.glassStrong(16));
        Ui.pad(box, c, 12, 10, 12, 10);
        LinearLayout.LayoutParams blp = Ui.lpW(ViewGroup.LayoutParams.WRAP_CONTENT);
        blp.bottomMargin = Ui.dp(c, 8);

        box.addView(Ui.tv(c, "发布新帖", 13, Ui.TEXT, true));
        edTitle = new EditText(c);
        edTitle.setHint("标题（2–60 字）");
        edTitle.setTextSize(14);
        edTitle.setSingleLine(true);
        edTitle.setTextColor(Ui.TEXT);
        edTitle.setHintTextColor(0x667FA8D0);
        edTitle.setBackground(Ui.fill(0x0FFFFFFF, 12));
        edTitle.setPadding(Ui.dp(c, 10), Ui.dp(c, 8), Ui.dp(c, 10), Ui.dp(c, 8));
        edTitle.setFilters(new InputFilter[]{new InputFilter.LengthFilter(60)});
        LinearLayout.LayoutParams tlp = Ui.lpW(ViewGroup.LayoutParams.WRAP_CONTENT);
        tlp.topMargin = Ui.dp(c, 6);
        box.addView(edTitle, tlp);

        edCatRow = Ui.row(c);
        edCatRow.setPadding(0, Ui.dp(c, 6), 0, 0);
        box.addView(edCatRow, Ui.lpW(ViewGroup.LayoutParams.WRAP_CONTENT));

        edContent = new EditText(c);
        edContent.setHint("正文…（支持基础 Markdown）");
        edContent.setTextSize(14);
        edContent.setTextColor(Ui.TEXT);
        edContent.setHintTextColor(0x667FA8D0);
        edContent.setMinLines(4);
        edContent.setMaxLines(10);
        edContent.setGravity(Gravity.TOP);
        edContent.setBackground(Ui.fill(0x0FFFFFFF, 12));
        edContent.setPadding(Ui.dp(c, 10), Ui.dp(c, 8), Ui.dp(c, 10), Ui.dp(c, 8));
        edContent.setFilters(new InputFilter[]{new InputFilter.LengthFilter(5000)});
        LinearLayout.LayoutParams clp = Ui.lpW(ViewGroup.LayoutParams.WRAP_CONTENT);
        clp.topMargin = Ui.dp(c, 6);
        box.addView(edContent, clp);

        LinearLayout btns = Ui.row(c);
        btns.setGravity(Gravity.END);
        btns.setPadding(0, Ui.dp(c, 8), 0, 0);
        TextView cancel = Ui.ghostButton(c, "取消");
        pubBtn = Ui.primaryButton(c, "发布");
        TextView submit = pubBtn;
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.leftMargin = Ui.dp(c, 8);
        btns.addView(cancel);
        btns.addView(submit, slp);
        box.addView(btns, Ui.lpW(ViewGroup.LayoutParams.WRAP_CONTENT));

        cancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                toggleEditor(false);
            }
        });
        submit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                publish();
            }
        });
        return box;
    }

    private void renderEditorCats() {
        if (edCatRow == null) return;
        edCatRow.removeAllViews();
        for (int k = 0; k < catKeys.size(); k++) {
            final String key = catKeys.get(k);
            if ("all".equals(key)) continue;
            final String label = categories.optString(key, key);
            final TextView chip = Ui.pill(c, label, key.equals(edCat) ? 0xFFFFFFFF : Ui.ACCENT,
                    key.equals(edCat) ? 0xFF4A86E8 : 0x265FD3A8);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.rightMargin = Ui.dp(c, 5);
            chip.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    edCat = key;
                    renderEditorCats();
                }
            });
            edCatRow.addView(chip, lp);
        }
    }

    private void toggleEditor(boolean show) {
        editor.setVisibility(show ? View.VISIBLE : View.GONE);
        if (show) {
            edTitle.setText("");
            edContent.setText("");
            renderEditorCats();
        }
    }

    private void publish() {
        if (!postBusy.enter()) return;
        final String title = edTitle.getText().toString().trim();
        final String content = edContent.getText().toString().trim();
        if (title.length() < 2) {
            postBusy.exit();
            act.toast("标题太短");
            return;
        }
        if (content.length() < 2) {
            postBusy.exit();
            act.toast("正文太短");
            return;
        }
        Ui.btn(pubBtn, true, "发布中…", "发布");
        act.bg(new Runnable() {
            @Override
            public void run() {
                JSONObject body = new JSONObject();
                try {
                    body.put("title", title);
                    body.put("content", content);
                    body.put("category", edCat);
                } catch (Exception ignored) {
                }
                final JSONObject d = Net.post("api/community/forum-create.php", body);
                act.fg(new Runnable() {
                    @Override
                    public void run() {
                        postBusy.exit();
                        Ui.btn(pubBtn, false, "发布中…", "发布");
                        if (Net.ok(d)) {
                            act.toast("发布成功");
                            toggleEditor(false);
                            load(1);
                        } else {
                            act.toast(Net.err(d));
                        }
                    }
                });
            }
        });
    }

    /* ---------------- 帖子详情 ---------------- */
    private LinearLayout buildDetail() {
        LinearLayout pane = Ui.col(c);
        ScrollView sv = new ScrollView(c);
        sv.setVerticalScrollBarEnabled(false);
        detailBody = Ui.col(c);
        Ui.pad(detailBody, c, 14, 4, 14, 14);
        sv.addView(detailBody, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        pane.addView(sv, Ui.lpWeight());

        replyBox = Ui.col(c);
        replyBox.setBackground(Ui.glassStrong(16));
        Ui.pad(replyBox, c, 10, 8, 10, 8);
        LinearLayout.LayoutParams rlp = Ui.lpW(ViewGroup.LayoutParams.WRAP_CONTENT);
        rlp.leftMargin = Ui.dp(c, 12);
        rlp.rightMargin = Ui.dp(c, 12);
        rlp.bottomMargin = Ui.dp(c, 10);
        LinearLayout rr = Ui.row(c);
        replyInput = new EditText(c);
        replyInput.setHint("写回复…");
        replyInput.setTextSize(13.5f);
        replyInput.setTextColor(Ui.TEXT);
        replyInput.setHintTextColor(0x667FA8D0);
        replyInput.setBackground(Ui.fill(0x0FFFFFFF, 12));
        replyInput.setPadding(Ui.dp(c, 10), Ui.dp(c, 8), Ui.dp(c, 10), Ui.dp(c, 8));
        replyInput.setMinLines(1);
        replyInput.setMaxLines(3);
        rr.addView(replyInput, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        replySend = Ui.primaryButton(c, "回复");
        TextView send = replySend;
        LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.leftMargin = Ui.dp(c, 7);
        rr.addView(send, slp);
        send.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                reply();
            }
        });
        replyBox.addView(rr, Ui.lpW(ViewGroup.LayoutParams.WRAP_CONTENT));
        pane.addView(replyBox, rlp);
        return pane;
    }

    private void reply() {
        if (!replyBusy.enter()) return;
        if (Net.user == null) {
            act.toast("登录后才能回复");
            return;
        }
        final String content = replyInput.getText().toString().trim();
        if (content.length() < 2) {
            replyBusy.exit();
            act.toast("回复内容太短");
            return;
        }
        Ui.btn(replySend, true, "发送中…", "回复");
        final long id = openId;
        act.bg(new Runnable() {
            @Override
            public void run() {
                JSONObject body = new JSONObject();
                try {
                    body.put("thread_id", id);
                    body.put("content", content);
                } catch (Exception ignored) {
                }
                final JSONObject d = Net.post("api/community/forum-reply.php", body);
                act.fg(new Runnable() {
                    @Override
                    public void run() {
                        replyBusy.exit();
                        Ui.btn(replySend, false, "发送中…", "回复");
                        if (Net.ok(d)) {
                            replyInput.setText("");
                            openThread(id);
                        } else {
                            act.toast(Net.err(d));
                        }
                    }
                });
            }
        });
    }

    public void openThreadById(final long id) {
        openThread(id);
    }

    private void openThread(final long id) {
        openId = id;
        act.progressBegin();
        detailPane.setVisibility(View.VISIBLE);
        listPane.setVisibility(View.GONE);
        detailBody.removeAllViews();
        detailBody.addView(Ui.tv(c, "加载中…", 13, Ui.SUB, false));
        act.bg(new Runnable() {
            @Override
            public void run() {
                final JSONObject d = Net.get("api/community/forum-thread.php?id=" + id);
                act.fg(new Runnable() {
                    @Override
                    public void run() {
                        renderThread(d);
                        act.progressEnd();
                    }
                });
            }
        });
    }

    private void renderThread(JSONObject d) {
        detailBody.removeAllViews();
        if (!Net.ok(d)) {
            detailBody.addView(Ui.tv(c, Net.err(d), 13, Ui.SUB, false));
            return;
        }
        final JSONObject t = d.optJSONObject("thread");
        if (t == null) return;

        TextView back = Ui.tv(c, "‹ 返回列表", 13, Ui.ACCENT, true);
        back.setPadding(0, 0, 0, Ui.dp(c, 8));
        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                closeDetail();
            }
        });
        detailBody.addView(back);

        LinearLayout card = Ui.col(c);
        card.setBackground(Ui.card());
        Ui.pad(card, c, 14, 14, 14, 14);

        LinearLayout meta = Ui.row(c);
        meta.addView(Ui.pill(c, t.optString("category_label", "综合讨论"), Ui.ACCENT, 0x265FD3A8));
        meta.addView(new View(c), new LinearLayout.LayoutParams(0, 1, 1f));
        meta.addView(Ui.tv(c, t.optString("time", ""), 10.5f, Ui.SUB, false));
        card.addView(meta);

        TextView title = Ui.tv(c, t.optString("title", ""), 18, Ui.TEXT, true);
        title.setPadding(0, Ui.dp(c, 8), 0, Ui.dp(c, 4));
        card.addView(title);

        String by = t.optString("author", "?") + " · " + t.optInt("views") + " 浏览 · " + t.optInt("replies") + " 回复";
        card.addView(Ui.tv(c, by, 11, Ui.SUB, false));

        TextView content = Ui.tv(c, t.optString("content", ""), 14, 0xFFD5E6F5, false);
        content.setLineSpacing(Ui.dp(c, 2), 1.15f);
        content.setTextIsSelectable(true);
        content.setPadding(0, Ui.dp(c, 10), 0, Ui.dp(c, 6));
        card.addView(content);

        LinearLayout likeRow = Ui.row(c);
        final TextView like = Ui.tv(c, (t.optBoolean("liked") ? "❤ " : "♡ ") + t.optInt("likes"), 12.5f,
                t.optBoolean("liked") ? 0xFFE0556B : Ui.SUB, true);
        like.setBackground(Ui.fill(0x14E0556B, 10));
        like.setPadding(Ui.dp(c, 12), Ui.dp(c, 6), Ui.dp(c, 12), Ui.dp(c, 6));
        like.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                likeThread(openId, like);
            }
        });
        likeRow.addView(like);
        card.addView(likeRow);
        detailBody.addView(card, Ui.lpW(ViewGroup.LayoutParams.WRAP_CONTENT));

        JSONArray posts = d.optJSONArray("posts");
        int n = posts == null ? 0 : posts.length();
        TextView sub = Ui.tv(c, "回复（" + t.optInt("replies") + "）", 13, Ui.TEXT, true);
        sub.setPadding(0, Ui.dp(c, 12), 0, Ui.dp(c, 6));
        detailBody.addView(sub);

        if (n == 0) {
            detailBody.addView(Ui.tv(c, "还没有回复，来说两句吧", 12.5f, Ui.SUB, false));
        }
        for (int k = 0; k < n; k++) {
            JSONObject p = posts.optJSONObject(k);
            if (p == null) continue;
            LinearLayout row = Ui.row(c);
            row.setGravity(Gravity.TOP);
            row.setBackground(Ui.fill(0x14FFFFFF, 14));
            Ui.pad(row, c, 10, 9, 10, 9);
            LinearLayout.LayoutParams rlp = Ui.lpW(ViewGroup.LayoutParams.WRAP_CONTENT);
            rlp.topMargin = Ui.dp(c, 6);
            String author = p.optString("author", p.optString("display", "?"));
            row.addView(Ui.avatar(c, author, 26, true));
            LinearLayout body = Ui.col(c);
            body.setPadding(Ui.dp(c, 8), 0, 0, 0);
            LinearLayout m2 = Ui.row(c);
            m2.addView(Ui.tv(c, author, 12, 0xFFBBD6EE, true));
            TextView tm = Ui.tv(c, p.optString("ago", p.optString("time", "")), 10, Ui.SUB, false);
            LinearLayout.LayoutParams tlp2 = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            tlp2.leftMargin = Ui.dp(c, 6);
            m2.addView(tm, tlp2);
            body.addView(m2);
            TextView pc = Ui.tv(c, p.optString("content", ""), 13, 0xFFD5E6F5, false);
            pc.setPadding(0, Ui.dp(c, 3), 0, 0);
            pc.setTextIsSelectable(true);
            body.addView(pc);
            row.addView(body, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            detailBody.addView(row, rlp);
        }

        if (d.optInt("pages", 1) > 1) {
            detailBody.addView(Ui.tv(c, "共 " + d.optInt("pages") + " 页回复，App 端显示第 " + d.optInt("page") + " 页",
                    11, Ui.SUB, false));
        }
        if (Net.user == null) {
            replyBox.setVisibility(View.VISIBLE);
            replyInput.setHint("登录后可回复");
        } else if (t.optBoolean("locked")) {
            replyInput.setHint("该帖已锁定，无法回复");
        } else {
            replyInput.setHint("写回复…");
        }
    }

    private void likeThread(long id, final TextView btn) {
        if (!likeBusy.enter()) return;
        if (Net.user == null) {
            likeBusy.exit();
            act.toast("登录后才能点赞");
            return;
        }
        act.bg(new Runnable() {
            @Override
            public void run() {
                JSONObject body = new JSONObject();
                try {
                    body.put("thread_id", id);
                } catch (Exception ignored) {
                }
                final JSONObject d = Net.post("api/community/forum-like.php", body);
                act.fg(new Runnable() {
                    @Override
                    public void run() {
                        likeBusy.exit();
                        if (Net.ok(d)) {
                            boolean liked = d.optBoolean("liked", false);
                            btn.setText((liked ? "❤ " : "♡ ") + d.optInt("likes"));
                            btn.setTextColor(liked ? 0xFFE0556B : Ui.SUB);
                        } else {
                            act.toast(Net.err(d));
                        }
                    }
                });
            }
        });
    }

    private void closeDetail() {
        detailPane.setVisibility(View.GONE);
        listPane.setVisibility(View.VISIBLE);
        openId = 0;
    }

    /* ---------------- 列表 ---------------- */
    @Override
    void onShow() {
        if (stream.getChildCount() == 0) load(1);
    }

    @Override
    void onUserChanged() {
        if (replyBox != null) {
            replyBox.setVisibility(Net.user == null ? View.VISIBLE : View.GONE);
        }
    }

    @Override
    boolean onBack() {
        if (detailPane.getVisibility() == View.VISIBLE) {
            closeDetail();
            return true;
        }
        if (editor.getVisibility() == View.VISIBLE) {
            toggleEditor(false);
            return true;
        }
        return false;
    }

    private String keyword = "";

    private void load(final int p) {
        if (loading) return;
        loading = true;
        act.progressBegin();
        if (stream.getChildCount() == 0) stream.addView(Ui.tv(c, "加载中…", 13, Ui.SUB, false));
        act.bg(new Runnable() {
            @Override
            public void run() {
                final JSONObject d = Net.get("api/community/forum-list.php?page=" + p
                        + "&category=" + android.net.Uri.encode(cat));
                act.fg(new Runnable() {
                    @Override
                    public void run() {
                        loading = false;
                        renderList(d, p);
                        act.progressEnd();
                    }
                });
            }
        });
    }

    private void renderList(JSONObject d, int p) {
        stream.removeAllViews();
        if (!Net.ok(d)) {
            stream.addView(Ui.tv(c, Net.err(d), 13, Ui.SUB, false));
            return;
        }
        page = d.optInt("page", p);
        pages = Math.max(1, d.optInt("pages", 1));
        categories = d.optJSONObject("categories");
        if (categories != null) {
            catKeys.clear();
            java.util.Iterator<String> it = categories.keys();
            while (it.hasNext()) catKeys.add(it.next());
            java.util.Collections.sort(catKeys);
            renderChips();
        }

        JSONArray arr = d.optJSONArray("threads");
        int n = arr == null ? 0 : arr.length();
        if (n == 0) {
            stream.addView(Ui.tv(c, "这个分类还没有帖子，来发第一帖吧", 13, Ui.SUB, false));
        }
        for (int k = 0; k < n; k++) {
            JSONObject t = arr.optJSONObject(k);
            if (t == null) continue;
            stream.addView(threadCard(t, k + 1));
        }
        renderPager();
    }

    private void renderChips() {
        chipRow.removeAllViews();
        for (int k = 0; k < catKeys.size(); k++) {
            final String key = catKeys.get(k);
            String label = categories.optString(key, key);
            boolean on = key.equals(cat);
            TextView chip = Ui.tv(c, label, 12, on ? 0xFFFFFFFF : 0xFFBBD6EE, on);
            chip.setBackground(on ? Ui.grad(Ui.BLUE, Ui.ACCENT, 11) : Ui.fill(0x1AFFFFFF, 11));
            chip.setPadding(Ui.dp(c, 12), Ui.dp(c, 6), Ui.dp(c, 12), Ui.dp(c, 6));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.rightMargin = Ui.dp(c, 6);
            chip.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    cat = key;
                    renderChips();
                    stream.removeAllViews();
                    load(1);
                }
            });
            chipRow.addView(chip, lp);
        }
    }

    private View threadCard(JSONObject t) {
        return threadCard(t, 0);
    }

    private View threadCard(JSONObject t, int seq) {
        LinearLayout card = Ui.col(c);
        card.setBackground(Ui.card());
        Ui.pad(card, c, 12, 10, 12, 10);
        LinearLayout.LayoutParams clp = Ui.lpW(ViewGroup.LayoutParams.WRAP_CONTENT);
        clp.bottomMargin = Ui.dp(c, 8);

        LinearLayout top = Ui.row(c);
        if (t.optBoolean("pinned")) {
            TextView pin = Ui.pill(c, "置顶", 0xFFFFFFFF, 0xFFE06C4A);
            LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT);
            plp.rightMargin = Ui.dp(c, 5);
            top.addView(pin, plp);
        }
        TextView idx = Ui.tv(c, seq > 0 ? String.format(java.util.Locale.CHINA, "%02d", seq) : "·", 11.5f, Ui.ACCENT_SOFT, true);
        idx.setGravity(android.view.Gravity.CENTER);
        idx.setBackground(Ui.fill(0xFF1C1F23, 9));
        LinearLayout.LayoutParams ilp = new LinearLayout.LayoutParams(Ui.dp(c, 26), Ui.dp(c, 26));
        ilp.rightMargin = Ui.dp(c, 10);
        top.addView(idx, ilp);
        TextView title = Ui.tv(c, t.optString("title", ""), 14.5f, Ui.TEXT, true);
        title.setMaxLines(2);
        top.addView(title, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView catPill = Ui.pill(c, t.optString("category_label", ""), Ui.ACCENT, 0x265FD3A8);
        LinearLayout.LayoutParams cplp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        cplp.leftMargin = Ui.dp(c, 6);
        top.addView(catPill, cplp);
        card.addView(top);

        String ex = t.optString("excerpt", "");
        if (ex.length() > 0) {
            TextView e = Ui.tv(c, ex, 12, 0xFF9FC0DC, false);
            e.setMaxLines(2);
            e.setPadding(0, Ui.dp(c, 5), 0, 0);
            card.addView(e);
        }

        LinearLayout foot = Ui.row(c);
        foot.setPadding(0, Ui.dp(c, 7), 0, 0);
        foot.addView(Ui.tv(c, t.optString("author", "?"), 11, 0xFFBBD6EE, true));
        TextView dot = Ui.tv(c, " · " + t.optString("ago", ""), 10.5f, Ui.SUB, false);
        foot.addView(dot);
        foot.addView(new View(c), new LinearLayout.LayoutParams(0, 1, 1f));
        foot.addView(Ui.tv(c, t.optInt("replies") + " 回复 · " + t.optInt("views") + " 浏览", 10.5f, Ui.SUB, false));
        card.addView(foot);

        card.setClickable(true);
        card.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                openThread(t.optLong("id", 0));
            }
        });
        card.setLayoutParams(clp);
        return card;
    }

    private void renderPager() {
        pager.removeAllViews();
        if (pages <= 1) return;
        TextView prev = Ui.ghostButton(c, "‹ 上一页");
        TextView next = Ui.ghostButton(c, "下一页 ›");
        TextView info = Ui.tv(c, page + " / " + pages, 11.5f, Ui.SUB, false);
        info.setPadding(Ui.dp(c, 12), 0, Ui.dp(c, 12), 0);
        if (page <= 1) prev.setAlpha(0.4f);
        if (page >= pages) next.setAlpha(0.4f);
        prev.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (page > 1) load(page - 1);
            }
        });
        next.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (page < pages) load(page + 1);
            }
        });
        pager.addView(prev);
        pager.addView(info);
        pager.addView(next);
    }
}
