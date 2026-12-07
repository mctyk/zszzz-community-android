package com.tykevin.zszzz.community;

import android.app.Activity;
import android.content.Context;
import android.graphics.Color;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.json.JSONObject;

import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;

public class MainActivity extends Activity {

    public static MainActivity current;

    private final Handler ui = new Handler(Looper.getMainLooper());
    private final ExecutorService pool = Executors.newFixedThreadPool(3);

    private FrameLayout host;
    private final LinearLayout[] navItems = new LinearLayout[5];
    private final android.widget.ImageView[] navIcons = new android.widget.ImageView[5];
    private final TextView[] navLabels = new TextView[5];
    private final String[] tabNames = {"首页", "论坛", "公告", "消息", "我的"};

    private Page[] pages;
    private int cur = -1;

    public TextView unreadPill;
    private Ui.Prog progBar;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        current = this;
        Ui.init(this);
        Net.init(this);
        setContentView(buildShell());

        pages = new Page[]{
                new HomePage(this),
                new ForumPage(this),
                new NewsPage(this),
                new NotifyPage(this),
                new MePage(this)
        };
        for (int k = 0; k < pages.length; k++) {
            View v = pages[k].root();
            v.setVisibility(View.GONE);
            host.addView(v, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        }
        select(0);
        refreshMe(null);
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        if (current == this) current = null;
        if (pages != null) for (int k = 0; k < pages.length; k++) pages[k].onHide();
        pool.shutdownNow();
    }

    /* ---------------- 界面骨架 ---------------- */
    private View buildShell() {
        LinearLayout root = Ui.col(this);
        root.setFitsSystemWindows(true);
        root.setPadding(0, statusBarHeight(), 0, 0);

        // 顶部品牌栏改为每页大标题

        progBar = new Ui.Prog(this);
        root.addView(progBar.view(), Ui.lpW(ViewGroup.LayoutParams.WRAP_CONTENT));

        host = new FrameLayout(this);
        root.addView(host, Ui.lpWeight());

        LinearLayout navWrap = Ui.col(this);
        Ui.pad(navWrap, this, 12, 0, 12, 12);
        LinearLayout nav = Ui.row(this);
        nav.setBackground(Ui.fill(0xFF0F1013, 24));
        nav.setElevation(Ui.dp(this, 6));
        Ui.pad(nav, this, 6, 6, 6, 6);
        final int[] iconRes = {R.drawable.ic_home, R.drawable.ic_forum, R.drawable.ic_news,
                R.drawable.ic_bell, R.drawable.ic_user};
        for (int k = 0; k < 5; k++) {
            final int idx = k;
            LinearLayout item = Ui.col(this);
            item.setGravity(Gravity.CENTER);
            item.setPadding(Ui.dp(this, 10), Ui.dp(this, 8), Ui.dp(this, 10), Ui.dp(this, 8));
            android.widget.ImageView ico = new android.widget.ImageView(this);
            ico.setImageResource(iconRes[k]);
            ico.setScaleType(android.widget.ImageView.ScaleType.FIT_CENTER);
            item.addView(ico, new LinearLayout.LayoutParams(Ui.dp(this, 22), Ui.dp(this, 22)));
            TextView label = Ui.tv(this, tabNames[k], 10.5f, Ui.SUB, false);
            label.setPadding(0, Ui.dp(this, 4), 0, 0);
            item.addView(label);
            item.setOnClickListener(new View.OnClickListener() {
                @Override
                public void onClick(View v) {
                    select(idx);
                }
            });
            nav.addView(item, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
            navItems[k] = item;
            navIcons[k] = ico;
            navLabels[k] = label;
        }
        navWrap.addView(nav, Ui.lpW(ViewGroup.LayoutParams.WRAP_CONTENT));
        root.addView(navWrap, Ui.lpW(ViewGroup.LayoutParams.WRAP_CONTENT));

        return root;
    }

    private int statusBarHeight() {
        int res = getResources().getIdentifier("status_bar_height", "dimen", "android");
        int h = res > 0 ? getResources().getDimensionPixelSize(res) : Ui.dp(this, 24);
        return h + Ui.dp(this, 2);
    }

    public void select(int idx) {
        if (idx == cur) return;
        if (cur >= 0 && pages != null) {
            pages[cur].onHide();
            pages[cur].root().setVisibility(View.GONE);
        }
        cur = idx;
        for (int k = 0; k < navItems.length; k++) {
            boolean on = k == idx;
            navIcons[k].setColorFilter(on ? 0xFFBFE3D1 : 0xFF6E7B75);
            navItems[k].setBackground(on ? Ui.fill(0xFF22392E, 20) : null);
            navLabels[k].setTextColor(on ? Ui.ACCENT : Ui.SUB);
            navLabels[k].setTypeface(null, on ? android.graphics.Typeface.BOLD : android.graphics.Typeface.NORMAL);
        }
        if (pages != null && idx < pages.length) {
            pages[idx].root().setVisibility(View.VISIBLE);
            pages[idx].onShow();
        }
    }

    @Override
    public void onBackPressed() {
        if (chatOverlay != null && chatOverlay.getVisibility() == View.VISIBLE) {
            closeChat();
            return;
        }
        if (pages != null && cur >= 0 && pages[cur].onBack()) return;
        super.onBackPressed();
    }

    /* ---------------- 线程与网络 ---------------- */
    public void bg(final Runnable r) {
        pool.execute(new Runnable() {
            @Override
            public void run() {
                try {
                    r.run();
                } catch (Throwable ignored) {
                }
            }
        });
    }

    public void fg(Runnable r) {
        ui.post(r);
    }

    private FrameLayout chatOverlay;
    private ChatPage chatPage;

    /** 打开聊天室（二级页，覆盖在当前页上） */
    public void openChat() {
        if (chatPage == null) chatPage = new ChatPage(this);
        if (chatOverlay == null) {
            chatOverlay = new FrameLayout(this);
            chatOverlay.setBackgroundColor(0xFF0B0B0D);
            host.addView(chatOverlay, new FrameLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        }
        chatOverlay.removeAllViews();
        chatOverlay.addView(chatPage.root(), new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));
        TextView back = Ui.tv(this, "‹ 返回", 13.5f, Ui.ACCENT_SOFT, true);
        back.setBackground(Ui.fill(0xFF1E3A2D, 18));
        Ui.pad(back, this, 14, 7, 14, 7);
        FrameLayout.LayoutParams blp = new FrameLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        blp.leftMargin = Ui.dp(this, 16);
        blp.topMargin = Ui.dp(this, 96);
        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                closeChat();
            }
        });
        chatOverlay.addView(back, blp);
        chatOverlay.setVisibility(View.VISIBLE);
        chatPage.onShow();
    }

    public void closeChat() {
        if (chatPage != null) chatPage.onHide();
        if (chatOverlay != null) chatOverlay.setVisibility(View.GONE);
    }

    public void progressBegin() {
        if (progBar != null) progBar.begin();
    }

    public void progressEnd() {
        if (progBar != null) progBar.finish();
    }

    public void toast(String msg) {
        Ui.toast(this, msg);
    }

    /** 刷新登录态；完成后在 UI 线程回调 */
    private int meRetry = 0;

    public void refreshMe(final Runnable done) {
        refreshMe(done, 0);
    }

    private boolean meInFlight = false;
    private long meLastAt = 0;

    public void refreshMe(final Runnable done, final int attempt) {
        if (attempt == 0) {
            long now = System.currentTimeMillis();
            if (meInFlight || now - meLastAt < 3000) {
                if (done != null) done.run();
                return;
            }
            meInFlight = true;
            meLastAt = now;
        }
        bg(new Runnable() {
            @Override
            public void run() {
                final JSONObject d = Net.get("api/auth/me.php");
                if (Net.ok(d)) {
                    Net.saveUser(d.optJSONObject("user"));
                    Net.log("me.php user=" + (Net.user == null ? "null" : Net.user.optString("username", "?")));
                    Net.config = d.optJSONObject("config");
                    final int unread = d.optInt("unread", 0);
                    fg(new Runnable() {
                        @Override
                        public void run() {
                            meInFlight = false;
                            setUnread(unread);
                            for (int k = 0; pages != null && k < pages.length; k++) pages[k].onUserChanged();
                            if (done != null) done.run();
                        }
                    });
                } else {
                    if (attempt == 0) meInFlight = false;
                    if (attempt < 3) {
                        fg(new Runnable() {
                            @Override
                            public void run() {
                                ui.postDelayed(new Runnable() {
                                    @Override
                                    public void run() {
                                        refreshMe(done, attempt + 1);
                                    }
                                }, 4000);
                            }
                        });
                    } else if (done != null) {
                        fg(done);
                    }
                }
            }
        });
    }

    public void setUnread(int n) {
        if (unreadPill == null) return;
        if (n <= 0) {
            unreadPill.setVisibility(View.INVISIBLE);
        } else {
            unreadPill.setVisibility(View.VISIBLE);
            unreadPill.setText("未读 " + n);
        }
    }

    public void setOnline(String text) {
        if (unreadPill == null) return;
        if (text == null || text.length() == 0) {
            unreadPill.setVisibility(View.INVISIBLE);
            return;
        }
        if (unreadPill.getText().toString().startsWith("未读")) return;
        unreadPill.setVisibility(View.VISIBLE);
        unreadPill.setText(text);
    }

    public MePage getMe() {
        if (pages == null) return null;
        for (int k = 0; k < pages.length; k++) {
            if (pages[k] instanceof MePage) return (MePage) pages[k];
        }
        return null;
    }

    @Override
    protected void onActivityResult(int requestCode, int resultCode, android.content.Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        MePage me = getMe();
        if (me != null) me.onActivityResult(requestCode, resultCode, data);
    }

    public ForumPage getForum() {
        if (pages == null) return null;
        for (int k = 0; k < pages.length; k++) {
            if (pages[k] instanceof ForumPage) return (ForumPage) pages[k];
        }
        return null;
    }

    @Override
    protected void onPause() {
        super.onPause();
        Net.flush();
    }

    @Override
    protected void onResume() {
        super.onResume();
        refreshMe(null);
    }

    public static MainActivity get() {
        return current;
    }

    public static Context ctx() {
        return current;
    }
}
