package com.tykevin.zszzz.community;

import android.app.Activity;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.CookieManager;
import android.webkit.WebChromeClient;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.ValueCallback;
import android.webkit.WebViewClient;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.json.JSONObject;

/** 通过官网网页完成 VAPTCHA 人机验证 + 邮箱验证码注册 / 登录，成功后回写会话 */
public class AuthWebActivity extends Activity {

    private WebView web;
    private final Handler h = new Handler(Looper.getMainLooper());
    private String mode = "register";
    private boolean finished = false;
    private boolean opened = false;
    private int jsTries = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Ui.init(this);
        Net.init(this);
        if (getIntent() != null && getIntent().getStringExtra("mode") != null) {
            mode = getIntent().getStringExtra("mode");
        }
        setContentView(build());

        CookieManager cm = CookieManager.getInstance();
        cm.setAcceptCookie(true);
        cm.setAcceptThirdPartyCookies(web, true);

        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setDatabaseEnabled(true);
        s.setJavaScriptCanOpenWindowsAutomatically(true);
        s.setSupportMultipleWindows(false);
        s.setAllowFileAccess(false);
        s.setMixedContentMode(WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE);
        web.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                Net.log("web-auth: page " + url);
                if (url != null && (url.contains("gate.php") || url.contains("/cdn-cgi/"))) {
                    Ui.toast(AuthWebActivity.this, "请先完成上方网站安全验证，通过后会自动进入登录");
                    return;
                }
                openAuthModal();
                startPolling();
            }
        });
        web.setWebChromeClient(new WebChromeClient());
        Net.pushCookiesTo(cm);
        web.loadUrl(Net.HOST + "/#/community");
    }

    private View build() {
        LinearLayout root = Ui.col(this);
        root.setPadding(0, statusBarHeight(), 0, 0);

        LinearLayout bar = Ui.row(this);
        bar.setBackgroundColor(0x14FFFFFF);
        Ui.pad(bar, this, 14, 10, 14, 10);
        TextView back = Ui.tv(this, "‹ 返回", 14, Ui.ACCENT, true);
        bar.addView(back);
        back.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        LinearLayout col = Ui.col(this);
        col.setPadding(Ui.dp(this, 12), 0, 0, 0);
        col.addView(Ui.tv(this, "register".equals(mode) ? "注册账号" : "登录账号", 15, Ui.TEXT, true));
        col.addView(Ui.tv(this, "在网页里完成验证，成功后自动返回 App", 10.5f, Ui.SUB, false));
        bar.addView(col, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        LinearLayout.LayoutParams blp = Ui.lpW(ViewGroup.LayoutParams.WRAP_CONTENT);
        root.addView(bar, blp);

        web = new WebView(this);
        root.addView(web, Ui.lpWeight());

        LinearLayout foot = Ui.row(this);
        foot.setGravity(Gravity.CENTER);
        foot.setBackgroundColor(0xE60D1420);
        // 关键：底部要避开系统手势/导航条，否则点击根本到不了控件
        Ui.pad(foot, this, 12, 12, 12, 14 + navBarHeight());
        // 用整行可点，命中面积更大
        foot.setClickable(true);
        final TextView done = Ui.tv(this, "已完成？点我返回", 13, Ui.ACCENT, true);
        done.setPadding(Ui.dp(this, 24), Ui.dp(this, 10), Ui.dp(this, 24), Ui.dp(this, 10));
        foot.addView(done);
        View.OnClickListener confirm = new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                Ui.toast(AuthWebActivity.this, "正在确认登录状态…");
                done.setText("确认中…");
                checkLogin();
                h.postDelayed(new Runnable() {
                    @Override
                    public void run() {
                        if (!finished && done != null) done.setText("已完成？点我返回");
                    }
                }, 8000);
            }
        };
        done.setOnClickListener(confirm);
        foot.setOnClickListener(confirm);
        root.addView(foot, Ui.lpW(ViewGroup.LayoutParams.WRAP_CONTENT));
        return root;
    }

    private int statusBarHeight() {
        int res = getResources().getIdentifier("status_bar_height", "dimen", "android");
        return res > 0 ? getResources().getDimensionPixelSize(res) : Ui.dp(this, 24);
    }

    private int navBarHeight() {
        int res = getResources().getIdentifier("navigation_bar_height", "dimen", "android");
        return res > 0 ? getResources().getDimensionPixelSize(res) : Ui.dp(this, 24);
    }

    private void openAuthModal() {
        if (opened || web == null) return;
        final String js = "(function(){try{if(window.WM&&WM.auth){WM.auth.open('" + mode
                + "');return 'OK'}return ''}catch(e){return ''}})()";
        web.evaluateJavascript(js, null);
        jsTries++;
        if (jsTries < 12) {
            h.postDelayed(new Runnable() {
                @Override
                public void run() {
                    if (!finished) openAuthModal();
                }
            }, 700);
        }
    }

    private void startPolling() {
        h.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (finished) return;
                // 只做轻量 JS 检测，避免每 2 秒切一次会话导致 CSRF 失效
                checkJsUser();
                h.postDelayed(this, 2500);
            }
        }, 1500);
    }

    private void checkJsUser() {
        if (web == null || finished) return;
        web.evaluateJavascript(
                "(function(){try{return (window.WM&&WM.auth&&WM.auth.user)?'yes':'no'}catch(e){return 'no'}})()",
                new ValueCallback<String>() {
                    @Override
                    public void onReceiveValue(String v) {
                        if (v != null && v.contains("yes") && !finished) {
                            adoptWebCookies();
                            verifySession();
                        }
                    }
                });
    }

    /** 把 WebView 的 cookie 同步到原生会话 */
    private void adoptWebCookies() {
        try {
            String all = CookieManager.getInstance().getCookie(Net.HOST);
            if (all != null && all.length() > 0) {
                String[] parts = all.split(";");
                for (int k = 0; k < parts.length; k++) {
                    String p = parts[k].trim();
                    int eq = p.indexOf('=');
                    if (eq <= 0) continue;
                    Net.adoptCookie(p.substring(0, eq), p.substring(eq + 1), "zszzz.xyz");
                }
            }
        } catch (Exception ignored) {
        }
    }

    private void verifySession() {
        new Thread(new Runnable() {
            @Override
            public void run() {
                final JSONObject d = Net.get("api/auth/me.php");
                final JSONObject u = d.optJSONObject("user");
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (u != null && u.optString("username", "").length() > 0) {
                            Net.saveUser(u);
                            finished = true;
                            Ui.toast(AuthWebActivity.this, "已登录：" + u.optString("display", u.optString("username")));
                            if (MainActivity.get() != null) MainActivity.get().refreshMe(null);
                            finish();
                        } else {
                            Ui.toast(AuthWebActivity.this, "还没检测到登录：请在上方网页里完成登录/注册后，再点一次返回");
                        }
                    }
                });
            }
        }).start();
    }

    private void checkLogin() {
        try {
            String all = CookieManager.getInstance().getCookie(Net.HOST);
            if (all != null && all.length() > 0) {
                String[] parts = all.split(";");
                for (int k = 0; k < parts.length; k++) {
                    String p = parts[k].trim();
                    int eq = p.indexOf('=');
                    if (eq <= 0) continue;
                    Net.adoptCookie(p.substring(0, eq), p.substring(eq + 1), "zszzz.xyz");
                }
            }
        } catch (Exception ignored) {
        }
        if (web != null) {
            web.evaluateJavascript("(function(){try{return (window.WM&&WM.auth&&WM.auth.user)?'yes':'no'}catch(e){return 'no'}})()", null);
        }
        new Thread(new Runnable() {
            @Override
            public void run() {
                final JSONObject d = Net.get("api/auth/me.php");
                final JSONObject u = d.optJSONObject("user");
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        if (u != null && u.optString("username", "").length() > 0) {
                            Net.saveUser(u);
                            finished = true;
                            Ui.toast(AuthWebActivity.this, "已登录：" + u.optString("display", u.optString("username")));
                            if (MainActivity.get() != null) MainActivity.get().refreshMe(null);
                            finish();
                        }
                    }
                });
            }
        }).start();
    }

    @Override
    protected void onDestroy() {
        super.onDestroy();
        h.removeCallbacksAndMessages(null);
        if (web != null) {
            web.destroy();
            web = null;
        }
    }
}
