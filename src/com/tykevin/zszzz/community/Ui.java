package com.tykevin.zszzz.community;

import android.content.Context;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.LinearLayout;
import android.widget.TextView;
import android.widget.FrameLayout;
import android.widget.Toast;

/** 深空玻璃主题组件 */
public class Ui {

    // 文字
    public static final int TEXT = 0xFFEAF3FF;       // 主文字
    public static final int TEXT2 = 0xFFD5E6F5;      // 正文
    public static final int SUB = 0xFF9FC0DC;        // 次要
    public static final int DIM = 0xFF6E90AE;        // 更弱
    // 强调
    public static final int ACCENT = 0xFF5FD3A8;     // 绿松石
    public static final int ACCENT2 = 0xFF67AAFF;    // 蓝
    public static final int BLUE = 0xFF67AAFF;
    public static final int GREEN = 0xFF5FD3A8;
    public static final int DANGER = 0xFFFF7A7A;
    // 底色
    public static final int BG0 = 0xFF0D1420;
    public static final int BG1 = 0xFF16233A;
    public static final int CARD = 0x14FFFFFF;
    public static final int CARD_STRONG = 0x1FFFFFFF;
    public static final int BORDER = 0x1AFFFFFF;
    public static final int FIELD = 0x0FFFFFFF;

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
        GradientDrawable d = new GradientDrawable(GradientDrawable.Orientation.LEFT_RIGHT, new int[]{c1, c2});
        d.setGradientType(GradientDrawable.LINEAR_GRADIENT);
        d.setCornerRadius(px(radiusDp));
        return d;
    }

    public static GradientDrawable glass(float radiusDp) {
        GradientDrawable d = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{0x14FFFFFF, 0x0AFFFFFF});
        d.setCornerRadius(px(radiusDp));
        d.setStroke(1, 0x14FFFFFF);
        return d;
    }

    public static GradientDrawable glassStrong(float radiusDp) {
        GradientDrawable d = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{0x1FFFFFFF, 0x12FFFFFF});
        d.setCornerRadius(px(radiusDp));
        d.setStroke(1, 0x24FFFFFF);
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

    public static TextView pill(Context c, String text, int fg, int bg) {
        TextView t = tv(c, text, 10.5f, fg, true);
        t.setBackground(fill(bg, 7));
        t.setPadding(dp(c, 8), dp(c, 3), dp(c, 8), dp(c, 3));
        t.setGravity(Gravity.CENTER);
        return t;
    }

    public static TextView primaryButton(Context c, String text) {
        TextView t = tv(c, text, 14, 0xFF061712, true);
        t.setBackground(grad(0xFF5FD3A8, 0xFF35A98A, 12));
        t.setGravity(Gravity.CENTER);
        t.setPadding(dp(c, 18), dp(c, 11), dp(c, 18), dp(c, 11));
        t.setClickable(true);
        t.setFocusable(true);
        return t;
    }

    public static TextView ghostButton(Context c, String text) {
        TextView t = tv(c, text, 13, ACCENT, true);
        GradientDrawable d = fill(0x1F5FD3A8, 10);
        d.setStroke(1, 0x595FD3A8);
        t.setBackground(d);
        t.setGravity(Gravity.CENTER);
        t.setPadding(dp(c, 14), dp(c, 9), dp(c, 14), dp(c, 9));
        t.setClickable(true);
        return t;
    }

    public static TextView avatar(Context c, String name, int sizeDp, boolean member) {
        String ch = "?";
        if (name != null && name.trim().length() > 0) {
            ch = name.trim().substring(0, 1).toUpperCase();
        }
        TextView t = tv(c, ch, sizeDp * 0.42f, 0xFF04140E, true);
        t.setGravity(Gravity.CENTER);
        t.setBackground(grad(member ? 0xFF5FD3A8 : 0xFF67AAFF, member ? 0xFF35A98A : 0xFF4A86E8, sizeDp / 2f));
        t.setLayoutParams(new LinearLayout.LayoutParams(dp(c, sizeDp), dp(c, sizeDp)));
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
        v.setBackgroundColor(0x14FFFFFF);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                Math.max(1, dp(c, 0.7f)));
        lp.leftMargin = dp(c, padH);
        lp.rightMargin = dp(c, padH);
        v.setLayoutParams(lp);
        parent.addView(v);
    }

    /** 顶部加载进度条：快速涨到 99%，数据到位后跑满再淡出 */
    public static class Prog {
        private final Context c;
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
            this.c = c;
            root = new LinearLayout(c);
            root.setOrientation(LinearLayout.VERTICAL);
            int ph = dp(c, 2.5f);
            track = new FrameLayout(c);
            GradientDrawable td = fill(0x1AFFFFFF, 2);
            track.setBackground(td);
            fill = new View(c);
            GradientDrawable fd = grad(0xFF5FD3A8, 0xFF67AAFF, 2);
            fill.setBackground(fd);
            track.addView(fill, new FrameLayout.LayoutParams(0, ViewGroup.LayoutParams.MATCH_PARENT));
            root.addView(track, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ph));
            root.setPadding(dp(c, 16), 0, dp(c, 16), 0);
            root.setVisibility(View.GONE);
        }

        public View view() {
            return root;
        }

        private void render() {
            if (track == null) return;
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

        /** 开始一次加载 */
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

        /** 一次加载结束 */
        public void finish() {
            if (active > 0) active--;
            if (active > 0) {
                // 还有别的加载在跑：回到低位重新涨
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
                    android.animation.ObjectAnimator anim = android.animation.ObjectAnimator.ofFloat(root, "alpha", 1f, 0f);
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

    /** 防连点：请求期间锁住，成功后还有 900ms 冷却 */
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

    /** 提交按钮的忙碌态 */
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
