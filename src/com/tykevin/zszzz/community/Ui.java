package com.tykevin.zszzz.community;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.FrameLayout;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.Toast;

/** 深色 + 墨绿：大圆角、大标题、药丸导航 */
public class Ui {

    // 文字
    public static final int TEXT = 0xFFF2F5F3;
    public static final int TEXT2 = 0xFFDDE5E0;
    public static final int SUB = 0xFF8C9992;
    public static final int DIM = 0xFF6E7B75;
    // 色
    public static final int ACCENT = 0xFF4E8A6A;      // 提亮的墨绿（按钮/选中）
    public static final int ACCENT_DEEP = 0xFF2F6249; // 深墨绿
    public static final int ACCENT_SOFT = 0xFF8FC7A9; // 浅绿文字
    public static final int BLUE = 0xFF7FA8D0;
    public static final int GREEN = 0xFF4E8A6A;
    public static final int DANGER = 0xFFFF8A8A;
    // 底色（三层递进）
    public static final int BG0 = 0xFF0B0B0D;
    public static final int CARD = 0xFF141519;
    public static final int CARD2 = 0xFF111216;
    public static final int FIELD = 0xFF16181C;
    public static final int LINE = 0xFF1B1D22;
    public static final int BUBBLE = 0xFF17191D;

    public static float density = 3f;

    public static void init(Context c) {
        density = c.getResources().getDisplayMetrics().density;
    }

    public static int px(float dpVal) {
        return (int) (dpVal * density + 0.5f);
    }

    public static int dp(Context c, float v) {
        return (int) (v * c.getResources().getDisplayMetrics().density + 0.5f);
    }

    public static GradientDrawable fill(int color, float radiusDp) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setShape(GradientDrawable.RECTANGLE);
        d.setCornerRadius(px(radiusDp));
        return d;
    }

    public static GradientDrawable round(int color) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(color);
        d.setShape(GradientDrawable.OVAL);
        return d;
    }

    public static GradientDrawable grad(int c1, int c2, float radiusDp) {
        GradientDrawable d = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{c1, c2});
        d.setGradientType(GradientDrawable.LINEAR_GRADIENT);
        d.setCornerRadius(px(radiusDp));
        return d;
    }

    /** 卡片：深色底 + 26dp 大圆角 */
    public static GradientDrawable card() {
        GradientDrawable d = new GradientDrawable();
        d.setColor(CARD);
        d.setCornerRadius(px(26));
        return d;
    }

    public static GradientDrawable glass(float radiusDp) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(CARD);
        d.setCornerRadius(px(radiusDp));
        return d;
    }

    public static GradientDrawable glassStrong(float radiusDp) {
        GradientDrawable d = new GradientDrawable();
        d.setColor(CARD);
        d.setCornerRadius(px(radiusDp));
        d.setStroke(1, LINE);
        return d;
    }

    public static TextView tv(Context c, String text, float sp, int color, boolean bold) {
        TextView t = new TextView(c);
        t.setText(text);
        t.setTextSize(sp);
        t.setTextColor(color);
        if (bold) t.setTypeface(Typeface.DEFAULT_BOLD);
        return t;
    }

    public static TextView title(Context c, String text) {
        return tv(c, text, 18, TEXT, true);
    }

    public static TextView sub(Context c, String text) {
        return tv(c, text, 12, SUB, false);
    }

    /** 页面顶部大标题 + 副标题 */
    public static LinearLayout hero(Context c, String title, String subtitle) {
        LinearLayout box = col(c);
        box.setPadding(dp(c, 20), dp(c, 10), dp(c, 20), dp(c, 2));
        TextView t = tv(c, title, 30, TEXT, true);
        t.setLetterSpacing(-0.02f);
        box.addView(t);
        if (subtitle != null && subtitle.length() > 0) {
            TextView s = tv(c, subtitle, 12.5f, SUB, false);
            s.setPadding(0, dp(c, 4), 0, 0);
            box.addView(s);
        }
        return box;
    }

    /** 分区标题：小圆角方块图标 + 粗体标题 + 右侧操作 */
    public static LinearLayout section(Context c, String glyph, String title, String action) {
        LinearLayout row = row(c);
        row.setPadding(dp(c, 20), dp(c, 18), dp(c, 20), dp(c, 8));
        TextView chip = tv(c, glyph, 12, ACCENT_SOFT, false);
        chip.setGravity(Gravity.CENTER);
        chip.setBackground(fill(0xFF1C1F23, 8));
        row.addView(chip, new LinearLayout.LayoutParams(dp(c, 24), dp(c, 24)));
        TextView t = tv(c, title, 15, TEXT, true);
        LinearLayout.LayoutParams tlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        tlp.leftMargin = dp(c, 9);
        row.addView(t, tlp);
        if (action != null && action.length() > 0) {
            row.addView(new View(c), new LinearLayout.LayoutParams(0, 1, 1f));
            TextView a = tv(c, action, 11.5f, 0xFF5F8C73, true);
            row.addView(a);
        }
        return row;
    }

    /** 搜索框（药丸） */
    public static LinearLayout searchBox(Context c, String hint) {
        LinearLayout box = row(c);
        box.setBackground(fill(FIELD, 26));
        box.setPadding(dp(c, 18), 0, dp(c, 18), 0);
        TextView ic = tv(c, "⌕", 16, SUB, true);
        box.addView(ic);
        TextView h = tv(c, hint, 13.5f, DIM, false);
        LinearLayout.LayoutParams hlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        hlp.leftMargin = dp(c, 10);
        box.addView(h, hlp);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(c, 52));
        box.setLayoutParams(lp);
        return box;
    }

    public static TextView pill(Context c, String text, int fg, int bg) {
        TextView t = tv(c, text, 10.5f, fg, true);
        t.setBackground(fill(bg, 20));
        t.setPadding(dp(c, 9), dp(c, 3), dp(c, 9), dp(c, 3));
        t.setGravity(Gravity.CENTER);
        return t;
    }

    /** 主按钮：墨绿渐变 + 深色字 */
    public static TextView primaryButton(Context c, String text) {
        TextView t = tv(c, text, 14, 0xFFF4FBF7, true);
        t.setBackground(grad(0xFF4E8A6A, 0xFF2F6249, 22));
        t.setGravity(Gravity.CENTER);
        t.setPadding(dp(c, 18), dp(c, 12), dp(c, 18), dp(c, 12));
        t.setClickable(true);
        t.setFocusable(true);
        return t;
    }

    public static TextView ghostButton(Context c, String text) {
        TextView t = tv(c, text, 13, ACCENT_SOFT, true);
        GradientDrawable d = fill(0xFF1E3A2D, 18);
        t.setBackground(d);
        t.setGravity(Gravity.CENTER);
        t.setPadding(dp(c, 15), dp(c, 10), dp(c, 15), dp(c, 10));
        t.setClickable(true);
        return t;
    }

    /** 头像方块（圆角 14dp） */
    public static TextView avatar(Context c, String name, int sizeDp, boolean member) {
        String ch = "?";
        if (name != null && name.trim().length() > 0) {
            ch = name.trim().substring(0, 1).toUpperCase();
        }
        TextView t = tv(c, ch, sizeDp * 0.4f, 0xFF07130D, true);
        t.setGravity(Gravity.CENTER);
        t.setBackground(grad(member ? 0xFF5CA983 : 0xFF7FA8D0, member ? 0xFF2F6249 : 0xFF3E6E93, sizeDp * 0.34f));
        t.setLayoutParams(new LinearLayout.LayoutParams(dp(c, sizeDp), dp(c, sizeDp)));
        return t;
    }

    /** 悬浮按钮（54dp 圆角方） */
    public static TextView fab(Context c, String glyph) {
        TextView t = tv(c, glyph, 22, 0xFFEAF7F0, false);
        t.setGravity(Gravity.CENTER);
        t.setBackground(grad(0xFF4E8A6A, 0xFF2F6249, 19));
        t.setElevation(dp(c, 8));
        t.setClickable(true);
        t.setLayoutParams(new FrameLayout.LayoutParams(dp(c, 54), dp(c, 54)));
        return t;
    }

    public static LinearLayout row(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.HORIZONTAL);
        l.setGravity(Gravity.CENTER_VERTICAL);
        return l;
    }

    public static LinearLayout col(Context c) {
        LinearLayout l = new LinearLayout(c);
        l.setOrientation(LinearLayout.VERTICAL);
        return l;
    }

    public static void pad(View v, Context c, float l, float t, float r, float b) {
        v.setPadding(dp(c, l), dp(c, t), dp(c, r), dp(c, b));
    }

    public static LinearLayout.LayoutParams lp(int w, int h) {
        return new LinearLayout.LayoutParams(w, h);
    }

    public static LinearLayout.LayoutParams lpW(int h) {
        return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, h);
    }

    public static LinearLayout.LayoutParams lpWeight() {
        return new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f);
    }

    public static void toast(Context c, String msg) {
        try {
            Toast.makeText(c, msg, Toast.LENGTH_SHORT).show();
        } catch (Exception ignored) {
        }
    }

    public static void divider(Context c, LinearLayout parent, float padH) {
        View v = new View(c);
        v.setBackgroundColor(LINE);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                Math.max(1, dp(c, 0.7f)));
        lp.leftMargin = dp(c, padH);
        lp.rightMargin = dp(c, padH);
        v.setLayoutParams(lp);
        parent.addView(v);
    }

    /** 顶部加载进度条：快速涨到 99%，数据到位后跑满再淡出 */
    public static class Prog {
        private final LinearLayout root;
        private final FrameLayout track;
        private final View fill;
        private final android.os.Handler h = new android.os.Handler(android.os.Looper.getMainLooper());
        private int shown = 0;
        private int active = 0;
        private boolean visible = false;
        private boolean running = false;
        private final Runnable tick = new Runnable() {
            @Override
            public void run() {
                if (shown >= 99) {
                    running = false;
                    return;
                }
                int step = Math.max(1, (99 - shown) / 7);
                shown = Math.min(99, shown + step);
                render();
                h.postDelayed(this, 70);
            }
        };

        public Prog(Context c) {
            root = new LinearLayout(c);
            root.setOrientation(LinearLayout.VERTICAL);
            track = new FrameLayout(c);
            track.setBackground(fill(0xFF1C1F23, 2));
            fill = new View(c);
            fill.setBackground(grad(0xFF4E8A6A, 0xFF8FC7A9, 2));
            track.addView(fill, new FrameLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT));
            root.addView(track, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(c, 2.5f)));
            root.setPadding(dp(c, 20), 0, dp(c, 20), 0);
            root.setVisibility(View.GONE);
        }

        public View view() {
            return root;
        }

        private void render() {
            final int w = track.getWidth();
            if (w <= 0) {
                track.post(new Runnable() {
                    @Override
                    public void run() {
                        render();
                    }
                });
                return;
            }
            FrameLayout.LayoutParams lp = (FrameLayout.LayoutParams) fill.getLayoutParams();
            lp.width = Math.max(0, (int) (w * (shown / 100f)));
            lp.height = ViewGroup.LayoutParams.MATCH_PARENT;
            fill.setLayoutParams(lp);
        }

        public void begin() {
            active++;
            if (shown < 5) shown = 5;
            root.setVisibility(View.VISIBLE);
            root.setAlpha(1f);
            visible = true;
            render();
            if (!running) {
                running = true;
                h.removeCallbacks(tick);
                h.postDelayed(tick, 60);
            }
        }

        public void finish() {
            if (active > 0) active--;
            if (active > 0) {
                if (shown > 90) shown = 12;
                render();
                if (!running) {
                    running = true;
                    h.removeCallbacks(tick);
                    h.postDelayed(tick, 60);
                }
                return;
            }
            running = false;
            h.removeCallbacks(tick);
            shown = 100;
            render();
            h.postDelayed(new Runnable() {
                @Override
                public void run() {
                    if (active > 0) {
                        shown = 12;
                        render();
                        return;
                    }
                    android.animation.ObjectAnimator anim =
                            android.animation.ObjectAnimator.ofFloat(root, "alpha", 1f, 0f);
                    anim.setDuration(220);
                    anim.addListener(new android.animation.AnimatorListenerAdapter() {
                        @Override
                        public void onAnimationEnd(android.animation.Animator a) {
                            if (active == 0) {
                                FrameLayout.LayoutParams zlp = (FrameLayout.LayoutParams) fill.getLayoutParams();
                                zlp.width = 0;
                                fill.setLayoutParams(zlp);
                                root.setVisibility(View.GONE);
                                root.setAlpha(1f);
                                visible = false;
                                shown = 0;
                            }
                        }
                    });
                    anim.start();
                }
            }, 180);
        }
    }

    /** 防连点 */
    public static class Busy {
        private boolean on = false;
        private long last = 0;

        public synchronized boolean enter() {
            long now = System.currentTimeMillis();
            if (on) return false;
            if (now - last < 900) return false;
            on = true;
            return true;
        }

        public synchronized void exit() {
            on = false;
            last = System.currentTimeMillis();
        }
    }

    public static void btn(TextView b, boolean busy, String busyText, String normalText) {
        if (b == null) return;
        b.setEnabled(!busy);
        b.setAlpha(busy ? 0.55f : 1f);
        b.setText(busy ? busyText : normalText);
    }

    public static String timeAgo(long ts) {
        if (ts <= 0) return "";
        long now = System.currentTimeMillis() / 1000L;
        long d = now - ts;
        if (d < 0) d = 0;
        if (d < 60) return "刚刚";
        if (d < 3600) return (d / 60) + " 分钟前";
        if (d < 86400) return (d / 3600) + " 小时前";
        if (d < 86400L * 30) return (d / 86400) + " 天前";
        if (d < 86400L * 365) return (d / (86400L * 30)) + " 个月前";
        return (d / (86400L * 365)) + " 年前";
    }

    public static String hhmm(long ts) {
        java.text.SimpleDateFormat f = new java.text.SimpleDateFormat("HH:mm", java.util.Locale.CHINA);
        return f.format(new java.util.Date(ts * 1000L));
    }
}
