package com.tykevin.zszzz.community;

import android.app.Activity;
import android.content.Intent;
import android.os.Bundle;
import android.os.Handler;
import android.os.Looper;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.webkit.CookieManager;
import android.webkit.ValueCallback;
import android.webkit.ConsoleMessage;
import android.webkit.WebChromeClient;
import android.webkit.WebResourceError;
import android.webkit.WebResourceRequest;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.LinearLayout;
import android.widget.TextView;

import org.json.JSONObject;

/**
 * 人机验证：优先在本地的 assets/captcha.html 里跑 VAPTCHA（不经过站点入口验证页），
 * 失败时再退回真实站点页面。拿到 token 后由原生调用 auth 接口。
 */
public class CaptchaActivity extends Activity {

    public static final String EXTRA_VID = "vid";
    public static final String EXTRA_MODE = "capmode";
    public static final String EXTRA_PATH = "path";
    public static final String EXTRA_PAYLOAD = "payload";

    private final Handler h = new Handler(Looper.getMainLooper());
    private WebView web;
    private TextView hint;
    private String vid = "";
    private String capMode = "invisible";
    private String path = "";
    private String payload = "{}";
    private boolean finished = false;
    private boolean assetMode = true;
    private boolean polling = false;
    private String bootedUrl = "";
    private long startedAt = 0;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        Ui.init(this);
        Net.init(this);
        Intent it = getIntent();
        if (it != null) {
            vid = it.getStringExtra(EXTRA_VID);
            capMode = it.getStringExtra(EXTRA_MODE);
            path = it.getStringExtra(EXTRA_PATH);
            payload = it.getStringExtra(EXTRA_PAYLOAD);
        }
        if (vid == null || vid.length() == 0) vid = "id_aa7f636500e5c92";
        if (capMode == null || capMode.length() == 0) capMode = "invisible";
        if (payload == null || payload.length() == 0) payload = "{}";
        startedAt = System.currentTimeMillis();
        setContentView(build());

        CookieManager cm = CookieManager.getInstance();
        cm.setAcceptCookie(true);
        cm.setAcceptThirdPartyCookies(web, true);
        WebSettings s = web.getSettings();
        s.setJavaScriptEnabled(true);
        s.setDomStorageEnabled(true);
        s.setAllowFileAccess(true);
        s.setAllowContentAccess(true);
        s.setJavaScriptCanOpenWindowsAutomatically(true);
        s.setSupportMultipleWindows(false);
        s.setMixedContentMode(WebSettings.MIXED_CONTENT_COMPATIBILITY_MODE);
        // 本地页面需要能加载 https 的 VAPTCHA SDK
        s.setAllowFileAccessFromFileURLs(true);
        s.setAllowUniversalAccessFromFileURLs(true);
        // 页面里的 JS 错误与资源加载失败都写进日志，便于定位验证失败原因
        web.setWebChromeClient(new WebChromeClient() {
            @Override
            public boolean onConsoleMessage(ConsoleMessage m) {
                if (m != null) Net.log("captcha console: " + m.messageLevel() + " " + m.message());
                return false;
            }
        });
        web.setWebViewClient(new WebViewClient() {
            @Override
            public void onReceivedError(WebView v, WebResourceRequest req, WebResourceError err) {
                if (req != null && err != null) {
                    Net.log("captcha res-error: " + req.getUrl() + " " + err.getDescription());
                }
            }
            @Override
            public void onPageFinished(WebView v, String url) {
                Net.log("captcha: page " + url);
                if (url != null && url.startsWith("file:")) {
                    startLocalCaptcha();
                } else if (isGateUrl(url)) {
                    if (hint != null) hint.setText("请先完成上方网站安全验证，通过后会自动继续");
                } else {
                    startSiteCaptcha(url);
                }
                startPoll();
            }
        });
        Net.pushCookiesTo(cm);
        loadEntry();
    }

    private void loadEntry() {
        if (assetMode) {
            if (hint != null) hint.setText("正在准备人机验证…");
            web.loadUrl("file:///android_asset/captcha.html");
        } else {
            if (hint != null) hint.setText("正在打开验证页面…");
            web.loadUrl(Net.HOST + "/#/home");
        }
    }

    private View build() {
        LinearLayout root = Ui.col(this);
        root.setPadding(0, statusBarHeight(), 0, 0);
        root.setBackgroundColor(0xF4F9FF);

        LinearLayout bar = Ui.row(this);
        Ui.pad(bar, this, 14, 12, 14, 10);
        LinearLayout col = Ui.col(this);
        col.addView(Ui.tv(this, "人机验证", 16, Ui.TEXT, true));
        hint = Ui.tv(this, "正在准备人机验证…", 11.5f, Ui.SUB, false);
        col.addView(hint);
        bar.addView(col, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        root.addView(bar, Ui.lpW(ViewGroup.LayoutParams.WRAP_CONTENT));

        web = new WebView(this);
        root.addView(web, Ui.lpWeight());

        LinearLayout foot = Ui.row(this);
        foot.setGravity(Gravity.CENTER);
        Ui.pad(foot, this, 14, 10, 14, 10 + navBarHeight());
        TextView cancel = Ui.ghostButton(this, "取消");
        TextView webBtn = Ui.ghostButton(this, "改用网页版登录");
        LinearLayout.LayoutParams wlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        wlp.leftMargin = Ui.dp(this, 10);
        foot.addView(cancel);
        foot.addView(webBtn, wlp);
        cancel.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });
        webBtn.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finished = true;
                startActivity(new Intent(CaptchaActivity.this, AuthWebActivity.class).putExtra("mode", "login"));
                finish();
            }
        });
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

    private boolean isGateUrl(String url) {
        if (url == null) return false;
        return url.contains("gate.php") || url.contains("/cdn-cgi/") || url.contains("challenges.cloudflare.com");
    }

    /** 本地页面：不需要过站点验证 */
    private void startLocalCaptcha() {
        if (web == null) return;
        if ("local".equals(bootedUrl)) return;
        bootedUrl = "local";
        String js = "window.__start && window.__start('" + vid + "','" + capMode + "')";
        web.evaluateJavascript(js, null);
    }

    /** 兜底：在真实站点页面注入 SDK（页面已通过 gate 时） */
    private void startSiteCaptcha(String url) {
        if (web == null) return;
        if (url != null && url.equals(bootedUrl)) return;
        bootedUrl = url;
        Net.log("captcha: site-mode boot " + url);
        String js = "(function(){"
                + "if(window.__wmCapBoot){return 'dup'}window.__wmCapBoot=1;"
                + "function merge(out,s){if(!s)return;"
                + "if(typeof s==='string'){if(!out.token)out.token=s;return;}"
                + "if(typeof s!=='object')return;"
                + "if(!out.token&&typeof s.token==='string')out.token=s.token;"
                + "if(!out.knock&&typeof s.knock==='string')out.knock=s.knock;"
                + "if(!out.dfu&&typeof s.dfu==='string')out.dfu=s.dfu;"
                + "if(!out.ip&&typeof s.ip==='string')out.ip=s.ip;"
                + "if(s.data)merge(out,s.data);if(s.result)merge(out,s.result);}"
                + "function boot(){"
                + "if(!window.vaptcha){setTimeout(boot,400);return;}"
                + "try{window.vaptcha({vid:'" + vid + "',mode:'" + capMode + "',scene:0,lang:'zh-CN',offline:false})"
                + ".then(function(ins){"
                + "  var realOpen=window.open;window.open=function(){return null;};"
                + "  var pr;try{pr=ins.validate();}catch(e){window.open=realOpen;window.__capResult={error:'validate: '+e};return;}"
                + "  Promise.resolve(pr).then(function(ret){window.open=realOpen;"
                + "    var out={token:'',knock:'',dfu:'',ip:''};merge(out,ret);"
                + "    try{if(ins.getToken)merge(out,ins.getToken());}catch(e){}"
                + "    try{merge(out,ins);}catch(e){}"
                + "    window.__capResult=out;"
                + "  }).catch(function(e){window.open=realOpen;window.__capResult={error:'validate: '+(e&&e.message||e)};});"
                + "}).catch(function(e){window.__capResult={error:'init: '+(e&&e.message||e)};});"
                + "}catch(e){window.__capResult={error:'init: '+e};}}"
                + "var sc=document.createElement('script');sc.src='https://c4.vaptcha.com/src/v4.js';"
                + "sc.onload=function(){boot();};sc.onerror=function(){window.__capResult={error:'sdk: 组件加载失败'};};"
                + "document.head.appendChild(sc);return 'started';})()";
        web.evaluateJavascript(js, null);
    }

    private void startPoll() {
        if (polling) return;
        polling = true;
        h.postDelayed(new Runnable() {
            @Override
            public void run() {
                if (finished) return;
                if (web == null) return;
                web.evaluateJavascript("window.__capResult?JSON.stringify(window.__capResult):''",
                        new ValueCallback<String>() {
                            @Override
                            public void onReceiveValue(String v) {
                                handleResult(v);
                            }
                        });
                if (!finished) {
                    if (System.currentTimeMillis() - startedAt > 120000) {
                        fail("验证超时，请重试");
                    } else {
                        h.postDelayed(this, 600);
                    }
                }
            }
        }, 900);
    }

    private void handleResult(String raw) {
        if (raw == null || finished) return;
        String s = raw.trim();
        if (s.startsWith("\"") && s.endsWith("\"") && s.length() > 1) {
            s = s.substring(1, s.length() - 1).replace("\\\"", "\"");
        }
        if (s.length() == 0 || "null".equals(s)) return;
        JSONObject o;
        try {
            o = new JSONObject(s);
        } catch (Exception e) {
            return;
        }
        String err = o.optString("error", "");
        if (err.length() > 0) {
            Net.log("captcha: result error " + err);
            if (assetMode && (err.startsWith("sdk") || err.startsWith("init"))) {
                // 本地页面跑不起来时，退回真实站点页面
                assetMode = false;
                bootedUrl = "";
                polling = false;
                h.removeCallbacksAndMessages(null);
                if (hint != null) hint.setText("本地验证组件不可用，正在改用网页方式…");
                Net.log("captcha: fallback to site page");
                loadEntry();
                startPoll();
                return;
            }
            if (hint != null) hint.setText("验证没通过：" + err);
            fail("验证失败：" + err);
            return;
        }
        String token = o.optString("token", "");
        if (token.length() == 0) return;
        Net.log("captcha: token ok len=" + token.length());
        submit(token, o.optString("knock", ""), o.optString("dfu", ""), o.optString("ip", ""));
    }

    private void submit(final String token, final String knock, final String dfu, final String ip) {
        finished = true;
        if (hint != null) hint.setText("验证通过，正在提交…");
        new Thread(new Runnable() {
            @Override
            public void run() {
                JSONObject body;
                try {
                    body = new JSONObject(payload);
                } catch (Exception e) {
                    body = new JSONObject();
                }
                try {
                    body.put("token", token);
                    body.put("knock", knock);
                    body.put("dfu", dfu);
                    if (ip.length() > 0) body.put("ip", ip);
                } catch (Exception ignored) {
                }
                final JSONObject d = Net.post(path, body);
                runOnUiThread(new Runnable() {
                    @Override
                    public void run() {
                        Intent out = new Intent();
                        out.putExtra("json", d.toString());
                        setResult(RESULT_OK, out);
                        finish();
                    }
                });
            }
        }).start();
    }

    private void fail(String msg) {
        if (finished) return;
        finished = true;
        Ui.toast(this, msg);
        setResult(RESULT_CANCELED);
        finish();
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
