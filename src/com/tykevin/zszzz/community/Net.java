package com.tykevin.zszzz.community;

import android.content.Context;
import android.content.SharedPreferences;

import org.json.JSONObject;

import java.io.ByteArrayOutputStream;
import java.io.InputStream;
import java.io.OutputStream;
import java.net.HttpCookie;
import java.net.HttpURLConnection;
import java.net.URL;
import java.util.ArrayList;
import java.util.List;

/** 站点接口客户端：自管 Cookie + CSRF + 重试 + 日志（不依赖 java.net.CookieManager） */
public class Net {

    public static final String BASE = "https://zszzz.xyz/";
    public static final String HOST = "https://zszzz.xyz";
    public static final String UA = "WMCApp/1.0 (Android; +https://zszzz.xyz)";

    private static final Object LOCK = new Object();
    private static final Object LOG_LOCK = new Object();

    public static String csrf = "";
    public static JSONObject user = null;
    public static JSONObject config = null;
    public static final StringBuilder LOG = new StringBuilder();

    private static SharedPreferences prefs;
    private static Context appCtx;
    private static boolean inited = false;
    private static String lastSid = "";
    private static final List<HttpCookie> jar = new ArrayList<HttpCookie>();

    public static void init(Context c) {
        if (inited) return;
        inited = true;
        appCtx = c.getApplicationContext();
        prefs = appCtx.getSharedPreferences("wm", Context.MODE_PRIVATE);
        csrf = prefs.getString("csrf", "");
        loadCookies();
        StringBuilder dbg = new StringBuilder();
        for (int k = 0; k < jar.size(); k++) {
            dbg.append(jar.get(k).getName()).append('=').append(shorten(jar.get(k).getValue())).append(' ');
        }
        log("init: 恢复 cookie " + jar.size() + " 条 | " + dbg);
        String u = prefs.getString("user_json", "");
        if (u != null && u.length() > 0) {
            try {
                user = new JSONObject(u);
                log("init: 恢复登录态 user=" + user.optString("username", "?"));
            } catch (Exception ignored) {
            }
        }
    }

    /* ---------------- 工具 ---------------- */
    public static boolean ok(JSONObject o) {
        return o != null && o.optBoolean("ok", false);
    }

    public static String err(JSONObject o) {
        if (o == null) return "未知错误";
        String m = o.optString("message", "");
        if (m.length() == 0) m = o.optString("error", "");
        return m.length() > 0 ? m : "请求失败";
    }

    public static String abs(String p) {
        if (p == null || p.length() == 0) return "";
        if (p.startsWith("http")) return p;
        if (p.startsWith("/")) return HOST + p;
        return BASE + p;
    }

    public static String longTime() {
        return new java.text.SimpleDateFormat("HH:mm:ss", java.util.Locale.CHINA).format(new java.util.Date());
    }

    public static String shorten(String v) {
        if (v == null) return "";
        return v.length() > 12 ? v.substring(0, 12) + "..(" + v.length() + ")" : v;
    }

    public static void log(String line) {
        LOG.append(line).append('\n');
        if (LOG.length() > 12000) LOG.delete(0, LOG.length() - 12000);
        if (appCtx == null) return;
        try {
            java.io.File f = new java.io.File(appCtx.getFilesDir(), "net.log");
            if (f.length() > 200000) f.delete();
            synchronized (LOG_LOCK) {
                java.io.FileWriter w = new java.io.FileWriter(f, true);
                w.write(longTime() + " " + line + "\n");
                w.close();
            }
        } catch (Exception ignored) {
        }
    }

    /* ---------------- Cookie 存取 ---------------- */
    private static String hostOf(String url) {
        try {
            return new URL(url).getHost();
        } catch (Exception e) {
            return "zszzz.xyz";
        }
    }

    private static boolean match(HttpCookie c, String url) {
        String host = hostOf(url);
        String dom = c.getDomain();
        if (dom != null && dom.length() > 0) {
            if (dom.startsWith(".")) dom = dom.substring(1);
            if (!(host.equals(dom) || host.endsWith("." + dom))) return false;
        }
        String cp = c.getPath();
        if (cp != null && cp.length() > 0) {
            String path = "/";
            try {
                path = new URL(url).getPath();
            } catch (Exception ignored) {
            }
            if (path == null || path.length() == 0) path = "/";
            if (!path.startsWith(cp)) return false;
        }
        return !c.hasExpired();
    }

    /** 组装本次请求的 Cookie 头；cf_clearance 是浏览器指纹绑定的，不带（API 不需要） */
    private static String cookieHeader(String url) {
        StringBuilder sb = new StringBuilder();
        for (int k = 0; k < jar.size(); k++) {
            HttpCookie c = jar.get(k);
            if ("cf_clearance".equals(c.getName())) continue;
            if (!match(c, url)) continue;
            if (sb.length() > 0) sb.append("; ");
            sb.append(c.getName()).append('=').append(c.getValue());
        }
        return sb.toString();
    }

    private static void putCookie(HttpCookie c, String url) {
        if (c == null) return;
        if (c.getDomain() == null || c.getDomain().length() == 0) c.setDomain(hostOf(url));
        if (c.getPath() == null || c.getPath().length() == 0) c.setPath("/");
        String name = c.getName();
        for (int k = 0; k < jar.size(); k++) {
            HttpCookie o = jar.get(k);
            if (o.getName().equals(name) && String.valueOf(o.getDomain()).equals(String.valueOf(c.getDomain()))
                    && String.valueOf(o.getPath()).equals(String.valueOf(c.getPath()))) {
                jar.remove(k);
                break;
            }
        }
        if (c.hasExpired()) return;
        jar.add(c);
    }

    private static void parseSetCookie(String url, List<String> headers) {
        if (headers == null) return;
        for (int k = 0; k < headers.size(); k++) {
            String line = headers.get(k);
            if (line == null || line.length() == 0) continue;
            try {
                List<HttpCookie> parsed = HttpCookie.parse(line);
                for (int j = 0; j < parsed.size(); j++) putCookie(parsed.get(j), url);
            } catch (Exception ignored) {
            }
        }
    }

    private static void saveCookies() {
        if (prefs == null) return;
        StringBuilder sb = new StringBuilder();
        String sid = "";
        for (int k = 0; k < jar.size(); k++) {
            HttpCookie h = jar.get(k);
            sb.append(h.getName()).append(';').append(h.getValue()).append(';')
                    .append(h.getDomain() == null ? "" : h.getDomain()).append(';')
                    .append(h.getPath() == null ? "/" : h.getPath()).append(';')
                    .append(h.getSecure() ? '1' : '0').append('\n');
            if ("WMCSESSID".equals(h.getName())) sid = h.getValue();
        }
        prefs.edit().putString("cookies", sb.toString()).putString("csrf", csrf).apply();
        if (!sid.equals(lastSid)) {
            lastSid = sid;
            log("SID -> " + shorten(sid) + " (共 " + jar.size() + " 条 cookie)");
        }
    }

    /** 缓存 / 清除登录用户，冷启动时先用缓存渲染，避免网络抖动被当成登出 */
    public static void saveUser(JSONObject u) {
        user = u;
        if (prefs == null) return;
        if (u == null) prefs.edit().remove("user_json").apply();
        else prefs.edit().putString("user_json", u.toString()).apply();
        log("user cached=" + (u == null ? "null" : u.optString("username", "?")));
    }

    public static void flush() {
        saveCookies();
    }

    private static void loadCookies() {
        try {
            String raw = prefs.getString("cookies", "");
            if (raw == null || raw.length() == 0) return;
            String[] lines = raw.split("\n");
            for (int k = 0; k < lines.length; k++) {
                String line = lines[k];
                if (line.length() == 0) continue;
                String[] p = line.split(";", -1);
                if (p.length < 5) continue;
                HttpCookie h = new HttpCookie(p[0], p[1]);
                if (p[2].length() > 0) h.setDomain(p[2]);
                h.setPath(p[3].length() > 0 ? p[3] : "/");
                h.setSecure("1".equals(p[4]));
                jar.add(h);
            }
        } catch (Exception ignored) {
        }
    }

    public static void clearSession() {
        csrf = "";
        user = null;
        jar.clear();
        prefs.edit().remove("cookies").remove("csrf").remove("user_json").apply();
        lastSid = "";
    }

    public static void adoptCookie(String name, String value, String domain) {
        HttpCookie h = new HttpCookie(name, value);
        if (domain != null && domain.length() > 0) h.setDomain(domain);
        h.setPath("/");
        h.setSecure(true);
        putCookie(h, HOST);
        saveCookies();
    }

    /** 把会话写进 WebView（备用网页登录用） */
    public static void pushCookiesTo(android.webkit.CookieManager wc) {
        if (wc == null) return;
        for (int k = 0; k < jar.size(); k++) {
            HttpCookie h = jar.get(k);
            wc.setCookie(HOST + "/", h.getName() + "=" + h.getValue() + "; path=/; domain=zszzz.xyz");
        }
        wc.flush();
    }

    /* ---------------- 请求 ---------------- */
    /** 快速 GET：只尝试一次，用于轮询（失败就让调用方下次再试，不占住锁） */
    public static JSONObject getOnce(String path) {
        return req(path, "GET", null, 1);
    }

    public static JSONObject get(String path) {
        return req(path, "GET", null, 2);
    }

    public static boolean isCsrfError(JSONObject o) {
        if (o == null) return false;
        if ("csrf".equals(o.optString("error", ""))) return true;
        return o.optString("message", "").contains("凭证已过期");
    }

    public static JSONObject post(String path, JSONObject body) {
        JSONObject r = null;
        for (int attempt = 0; attempt < 3; attempt++) {
            if (csrf == null || csrf.length() == 0 || attempt > 0) refreshCsrf();
            if (csrf == null || csrf.length() == 0) {
                r = fail("会话初始化失败，请检查网络后重试");
                if (attempt == 2) return r;
                continue;
            }
            r = req(path, "POST", body);
            if (!isCsrfError(r)) return r;
            log("csrf-retry " + path + " attempt=" + attempt);
        }
        return r;
    }

    public static boolean refreshCsrf() {
        JSONObject me = req("api/auth/me.php", "GET", null);
        if (!ok(me)) return false;
        saveUser(me.optJSONObject("user"));
        JSONObject cfg = me.optJSONObject("config");
        if (cfg != null) {
            config = cfg;
            String c2 = cfg.optString("csrf", "");
            if (c2.length() > 0) csrf = c2;
        }
        return csrf != null && csrf.length() > 0;
    }

    private static JSONObject fail(String msg) {
        JSONObject o = new JSONObject();
        try {
            o.put("ok", false);
            o.put("message", msg);
        } catch (Exception ignored) {
        }
        return o;
    }

    public static JSONObject req(String path, String method, JSONObject body) {
        return req(path, method, body, 2);
    }

    public static JSONObject req(String path, String method, JSONObject body, int attempts) {
        synchronized (LOCK) {
            Exception last = null;
            for (int attempt = 0; attempt < attempts; attempt++) {
                try {
                    return reqOnce(path, method, body);
                } catch (Exception e) {
                    last = e;
                    log("ERR#" + attempt + " " + method + " " + path + " " + e);
                    try {
                        Thread.sleep(400 + attempt * 700);
                    } catch (InterruptedException ignored) {
                    }
                }
            }
            return fail("网络连接失败：" + (last == null ? "未知" : last.getMessage()));
        }
    }

    private static JSONObject reqOnce(String path, String method, JSONObject body) throws Exception {
        HttpURLConnection c = null;
        String url = abs(path);
        try {
            c = (HttpURLConnection) new URL(url).openConnection();
            c.setRequestMethod(method);
            c.setConnectTimeout(8000);
            c.setReadTimeout(15000);
            c.setRequestProperty("User-Agent", UA);
            c.setRequestProperty("Accept", "application/json, text/plain, */*");
            c.setRequestProperty("Accept-Language", "zh-CN,zh;q=0.9");
            c.setRequestProperty("Referer", HOST + "/");
            String ck = cookieHeader(url);
            if (ck.length() > 0) c.setRequestProperty("Cookie", ck);
            if (csrf != null && csrf.length() > 0) c.setRequestProperty("X-CSRF-Token", csrf);
            if (body != null) {
                c.setDoOutput(true);
                c.setRequestProperty("Content-Type", "application/json; charset=utf-8");
                byte[] bytes = body.toString().getBytes("UTF-8");
                c.setFixedLengthStreamingMode(bytes.length);
                OutputStream os = c.getOutputStream();
                os.write(bytes);
                os.flush();
                os.close();
            }
            int code = c.getResponseCode();

            // 收 Set-Cookie
            java.util.Map<String, java.util.List<String>> hf = c.getHeaderFields();
            List<String> sc = new ArrayList<String>();
            for (java.util.Map.Entry<String, java.util.List<String>> e : hf.entrySet()) {
                if (e.getKey() != null && "set-cookie".equalsIgnoreCase(e.getKey())) sc.addAll(e.getValue());
            }
            parseSetCookie(url, sc);

            InputStream is = code >= 400 ? c.getErrorStream() : c.getInputStream();
            String txt = readAll(is);
            JSONObject o;
            try {
                o = new JSONObject(txt);
            } catch (Exception e) {
                o = fail("服务返回异常（HTTP " + code + "）");
            }
            String ncs = o.optString("csrf", "");
            JSONObject cfgObj = o.optJSONObject("config");
            if (cfgObj != null) {
                config = cfgObj;
                if (ncs.length() == 0) ncs = cfgObj.optString("csrf", "");
            }
            if (ncs.length() > 0) csrf = ncs;
            saveCookies();
            log(method + " " + path + " -> " + code + " ok=" + o.optBoolean("ok", false)
                    + " err=" + o.optString("error", "") + " sent=[" + shorten(ck) + "]");
            return o;
        } finally {
            if (c != null) c.disconnect();
        }
    }

    private static String readAll(InputStream is) throws Exception {
        if (is == null) return "";
        ByteArrayOutputStream bo = new ByteArrayOutputStream();
        byte[] buf = new byte[8192];
        int n;
        while ((n = is.read(buf)) > 0) bo.write(buf, 0, n);
        is.close();
        return new String(bo.toByteArray(), "UTF-8");
    }
}
