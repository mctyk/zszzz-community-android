package com.tykevin.zszzz.community;

import android.content.Intent;
import android.view.Gravity;
import android.view.View;
import android.view.ViewGroup;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ScrollView;
import android.widget.TextView;

import org.json.JSONArray;
import org.json.JSONObject;

public class MePage extends Page {

    private static final int REQ_LOGIN = 1001;
    private static final int REQ_REG_CODE = 1002;
    private static final int REQ_REGISTER = 1003;
    private static final int REQ_RESET_CODE = 1004;
    private static final int REQ_RESET = 1005;

    private LinearLayout root;
    private ScrollView sv;
    private String mode = "login";

    private EditText fAccount, fPassword, fUsername, fEmail, fCode, fNewPassword;
    private TextView codeBtn;
    private int countdown = 0;
    private final android.os.Handler h = new android.os.Handler(android.os.Looper.getMainLooper());
    private final Ui.Busy authBusy = new Ui.Busy();
    private final Ui.Busy saveBusy = new Ui.Busy();

    MePage(MainActivity a) {
        super(a);
    }

    @Override
    protected View onCreate() {
        sv = new ScrollView(c);
        sv.setVerticalScrollBarEnabled(false);
        root = Ui.col(c);
        Ui.pad(root, c, 14, 4, 14, 16);
        sv.addView(root, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT));
        return sv;
    }

    @Override
    void onShow() {
        render();
    }

    @Override
    void onUserChanged() {
        if (root.getVisibility() == View.VISIBLE) render();
    }

    private void render() {
        root.removeAllViews();
        if (Net.user == null) renderAuth();
        else renderProfile();
    }

    /* ================= 未登录：登录 / 注册 / 找回密码 ================= */
    private void renderAuth() {
        root.addView(Ui.hero(c, "我的", "登录后同步你的社区资料"), Ui.lpW(ViewGroup.LayoutParams.WRAP_CONTENT));
        LinearLayout card = Ui.col(c);
        card.setBackground(Ui.glassStrong(18));
        Ui.pad(card, c, 16, 16, 16, 16);

        card.addView(Ui.tv(c, "登录无名小服账号", 17, Ui.TEXT, true));
        TextView sub = Ui.tv(c, "登录后可发帖、回复、看通知，聊天额度也会更高", 11.5f, Ui.SUB, false);
        sub.setPadding(0, Ui.dp(c, 4), 0, Ui.dp(c, 14));
        card.addView(sub);

        TextView login = Ui.primaryButton(c, "登录 / 注册");
        card.addView(login, Ui.lpW(ViewGroup.LayoutParams.WRAP_CONTENT));
        login.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                act.startActivity(new Intent(act, AuthWebActivity.class).putExtra("mode", "login"));
            }
        });

        TextView reg = Ui.ghostButton(c, "注册新账号");
        LinearLayout.LayoutParams rlp = Ui.lpW(ViewGroup.LayoutParams.WRAP_CONTENT);
        rlp.topMargin = Ui.dp(c, 9);
        card.addView(reg, rlp);
        reg.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                act.startActivity(new Intent(act, AuthWebActivity.class).putExtra("mode", "register"));
            }
        });

        TextView note = Ui.tv(c, "登录与注册在站内网页完成（含 VAPTCHA 人机验证），成功后自动回到 App 并保持登录；忘记密码也在网页里点「找回密码」。",
                10.5f, Ui.SUB, false);
        note.setPadding(0, Ui.dp(c, 10), 0, 0);
        card.addView(note);

        root.addView(card, Ui.lpW(ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout tips = Ui.col(c);
        tips.setBackground(Ui.glass(16));
        Ui.pad(tips, c, 14, 12, 14, 12);
        LinearLayout.LayoutParams tlp = Ui.lpW(ViewGroup.LayoutParams.WRAP_CONTENT);
        tlp.topMargin = Ui.dp(c, 10);
        tips.addView(Ui.tv(c, "账号说明", 12.5f, Ui.TEXT, true));
        String[] lines = {"访客也能在聊天室发言，登录后额度更高（每分钟 60 条）",
                "发帖、回复、点赞、上传皮肤需要登录",
                "登录态会自动保存，重启 App 不需要重新登录" };
        for (int k = 0; k < lines.length; k++) {
            TextView l = Ui.tv(c, "· " + lines[k], 11.5f, Ui.SUB, false);
            l.setPadding(0, Ui.dp(c, 4), 0, 0);
            tips.addView(l);
        }
        root.addView(tips, tlp);
    }

    private TextView tab(String label, String m) {
        boolean on = m.equals(mode);
        TextView t = Ui.tv(c, label, 12.5f, on ? 0xFFFFFFFF : 0xFFBBD6EE, on);
        t.setBackground(on ? Ui.grad(Ui.BLUE, Ui.ACCENT, 10) : Ui.fill(0xB3FFFFFF, 10));
        t.setPadding(Ui.dp(c, 12), Ui.dp(c, 6), Ui.dp(c, 12), Ui.dp(c, 6));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.rightMargin = Ui.dp(c, 6);
        t.setLayoutParams(lp);
        t.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                mode = m;
                render();
            }
        });
        return t;
    }

    private EditText field(String hint, boolean pwd, String type) {
        EditText e = new EditText(c);
        e.setHint(hint);
        e.setTextSize(14);
        e.setTextColor(Ui.TEXT);
        e.setHintTextColor(0x667FA8D0);
        e.setSingleLine(true);
        e.setBackground(Ui.fill(0x0FFFFFFF, 12));
        e.setPadding(Ui.dp(c, 12), Ui.dp(c, 10), Ui.dp(c, 12), Ui.dp(c, 10));
        if (pwd) {
            e.setInputType(android.text.InputType.TYPE_CLASS_TEXT
                    | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
        } else if ("email".equals(type)) {
            e.setInputType(android.text.InputType.TYPE_CLASS_TEXT
                    | android.text.InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        } else if ("number".equals(type)) {
            e.setInputType(android.text.InputType.TYPE_CLASS_NUMBER);
        }
        return e;
    }

    /* ---------------- 动作 ---------------- */
    private String vid() {
        String v = "";
        if (Net.config != null) {
            JSONObject vap = Net.config.optJSONObject("vaptcha");
            if (vap != null) v = vap.optString("vid", "");
        }
        return v;
    }

    private String capMode() {
        String m = "invisible";
        if (Net.config != null) {
            JSONObject vap = Net.config.optJSONObject("vaptcha");
            if (vap != null) m = vap.optString("mode", "invisible");
        }
        return m;
    }

    private void runCaptcha(int reqCode, String path, JSONObject payload, String hintText) {
        if (!authBusy.enter()) return;
        act.toast(hintText);
        Intent i = new Intent(act, CaptchaActivity.class);
        i.putExtra(CaptchaActivity.EXTRA_VID, vid());
        i.putExtra(CaptchaActivity.EXTRA_MODE, capMode());
        i.putExtra(CaptchaActivity.EXTRA_PATH, path);
        i.putExtra(CaptchaActivity.EXTRA_PAYLOAD, payload.toString());
        act.startActivityForResult(i, reqCode);
    }

    private void doLogin() {
        String account = fAccount.getText().toString().trim();
        String password = fPassword.getText().toString();
        if (account.length() == 0 || password.length() == 0) {
            act.toast("请输入账号和密码");
            return;
        }
        JSONObject p = new JSONObject();
        try {
            p.put("account", account);
            p.put("password", password);
        } catch (Exception ignored) {
        }
        runCaptcha(REQ_LOGIN, "api/auth/login.php", p, "正在验证并登录…");
    }

    private void sendCode(String purpose) {
        if (countdown > 0) return;
        String email = fEmail.getText().toString().trim();
        if (!email.contains("@") || !email.contains(".")) {
            act.toast("请输入有效邮箱");
            return;
        }
        JSONObject p = new JSONObject();
        try {
            p.put("email", email);
            p.put("purpose", purpose);
        } catch (Exception ignored) {
        }
        runCaptcha("register".equals(purpose) ? REQ_REG_CODE : REQ_RESET_CODE,
                "api/auth/send-code.php", p, "正在发送验证码…");
    }

    private void doRegister() {
        String username = fUsername.getText().toString().trim();
        String email = fEmail.getText().toString().trim();
        String code = fCode.getText().toString().trim();
        String password = fPassword.getText().toString();
        if (username.length() < 3) {
            act.toast("用户名至少 3 位");
            return;
        }
        if (!email.contains("@")) {
            act.toast("请输入有效邮箱");
            return;
        }
        if (code.length() != 6) {
            act.toast("请输入 6 位验证码");
            return;
        }
        if (password.length() < 8) {
            act.toast("密码至少 8 位");
            return;
        }
        JSONObject p = new JSONObject();
        try {
            p.put("username", username);
            p.put("email", email);
            p.put("code", code);
            p.put("password", password);
        } catch (Exception ignored) {
        }
        runCaptcha(REQ_REGISTER, "api/auth/register.php", p, "正在注册…");
    }

    private void doReset() {
        String email = fEmail.getText().toString().trim();
        String code = fCode.getText().toString().trim();
        String password = fNewPassword.getText().toString();
        if (!email.contains("@")) {
            act.toast("请输入有效邮箱");
            return;
        }
        if (code.length() != 6) {
            act.toast("请输入 6 位验证码");
            return;
        }
        if (password.length() < 8) {
            act.toast("密码至少 8 位");
            return;
        }
        JSONObject p = new JSONObject();
        try {
            p.put("email", email);
            p.put("code", code);
            p.put("password", password);
        } catch (Exception ignored) {
        }
        runCaptcha(REQ_RESET, "api/auth/reset.php", p, "正在重置密码…");
    }

    /* ---------------- 验证返回 ---------------- */
    private boolean autoWebOnce = false;

    void onActivityResult(int requestCode, int resultCode, Intent data) {
        if (resultCode == android.app.Activity.RESULT_CANCELED && data == null) {
            authBusy.exit();
            if (!autoWebOnce) {
                autoWebOnce = true;
                act.toast("人机验证未完成，已为你打开网页版登录");
                act.startActivity(new Intent(act, AuthWebActivity.class).putExtra("mode", mode));
            }
            return;
        }
        authBusy.exit();
        String json = data == null ? null : data.getStringExtra("json");
        JSONObject d = null;
        if (json != null) {
            try {
                d = new JSONObject(json);
            } catch (Exception ignored) {
            }
        }
        boolean ok = Net.ok(d);
        if (requestCode == REQ_LOGIN) {
            if (ok) {
                JSONObject u = d.optJSONObject("user");
                if (u != null) Net.saveUser(u);
                act.toast("登录成功");
                act.refreshMe(null);
            } else {
                act.toast(friendly(d));
            }
        } else if (requestCode == REQ_REG_CODE || requestCode == REQ_RESET_CODE) {
            if (ok) {
                act.toast("验证码已发送，请查收邮箱");
                startCountdown();
            } else {
                act.toast(friendly(d));
            }
        } else if (requestCode == REQ_REGISTER) {
            if (ok) {
                act.toast("注册成功，正在登录…");
                act.bg(new Runnable() {
                    @Override
                    public void run() {
                        JSONObject body = new JSONObject();
                        try {
                            body.put("account", fUsername.getText().toString().trim());
                            body.put("password", fPassword.getText().toString());
                        } catch (Exception ignored) {
                        }
                        Net.post("api/auth/login.php", body);
                        act.fg(new Runnable() {
                            @Override
                            public void run() {
                                act.refreshMe(null);
                            }
                        });
                    }
                });
            } else {
                act.toast(friendly(d));
            }
        } else if (requestCode == REQ_RESET) {
            act.toast(ok ? "密码已重置，请用新密码登录" : friendly(d));
            if (ok) {
                mode = "login";
                render();
            }
        }
    }

    private String friendly(JSONObject d) {
        if (d == null) return "验证未完成";
        String err = d.optString("error", "");
        if ("captcha_failed".equals(err)) return "人机验证未通过，请重试";
        String msg = d.optString("message", "");
        return msg.length() > 0 ? msg : "操作失败";
    }

    private void startCountdown() {
        countdown = 60;
        tick();
    }

    private void tick() {
        if (codeBtn == null) return;
        if (countdown <= 0) {
            codeBtn.setText("获取验证码");
            codeBtn.setAlpha(1f);
            return;
        }
        codeBtn.setText(countdown + " 秒后重发");
        codeBtn.setAlpha(0.6f);
        countdown--;
        h.postDelayed(new Runnable() {
            @Override
            public void run() {
                tick();
            }
        }, 1000);
    }

    /* ================= 已登录：资料 ================= */
    private void renderProfile() {
        root.addView(Ui.hero(c, "我的", "你的社区资料与帖子"), Ui.lpW(ViewGroup.LayoutParams.WRAP_CONTENT));
        final JSONObject u = Net.user;
        String display = u.optString("display", "");
        if (display.length() == 0) display = u.optString("username", "");
        String name = u.optString("nickname", "");
        if (name.length() > 0) display = name;

        LinearLayout head = Ui.row(c);
        head.setBackground(Ui.glassStrong(18));
        Ui.pad(head, c, 14, 14, 14, 14);
        head.addView(Ui.avatar(c, display, 48, true));
        LinearLayout info = Ui.col(c);
        info.setPadding(Ui.dp(c, 12), 0, 0, 0);
        LinearLayout nr = Ui.row(c);
        nr.addView(Ui.tv(c, display, 16, Ui.TEXT, true));
        String role = u.optString("role", "");
        String title = u.optString("title", "");
        if (title.length() == 0) title = "super".equals(role) ? "站长" : ("admin".equals(role) ? "管理员" : "成员");
        TextView pill = Ui.pill(c, title, 0xFFFFFFFF, "super".equals(role) ? 0xFFE06C4A : 0xFF4A86E8);
        LinearLayout.LayoutParams plp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,
                ViewGroup.LayoutParams.WRAP_CONTENT);
        plp.leftMargin = Ui.dp(c, 6);
        nr.addView(pill, plp);
        info.addView(nr);
        String motto = u.optString("motto", "");
        info.addView(Ui.tv(c, motto.length() > 0 ? motto : "这个人很懒，什么都没写", 11.5f, Ui.SUB, false));
        info.addView(Ui.tv(c, "@" + u.optString("username", ""), 10.5f, Ui.SUB, false));
        head.addView(info, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        root.addView(head, Ui.lpW(ViewGroup.LayoutParams.WRAP_CONTENT));

        final LinearLayout statsBox = Ui.row(c);
        statsBox.setPadding(0, Ui.dp(c, 10), 0, 0);
        root.addView(statsBox, Ui.lpW(ViewGroup.LayoutParams.WRAP_CONTENT));

        LinearLayout edit = Ui.col(c);
        edit.setBackground(Ui.glass(16));
        Ui.pad(edit, c, 14, 12, 14, 12);
        LinearLayout.LayoutParams elp = Ui.lpW(ViewGroup.LayoutParams.WRAP_CONTENT);
        elp.topMargin = Ui.dp(c, 10);
        edit.addView(Ui.tv(c, "资料设置", 12.5f, Ui.TEXT, true));
        final EditText nick = field("昵称", false, "");
        nick.setText(u.optString("nickname", ""));
        final EditText mottoIn = field("签名", false, "");
        mottoIn.setText(u.optString("motto", ""));
        final EditText bio = field("简介", false, "");
        bio.setText(u.optString("bio", ""));
        final EditText site = field("博客 / 主页链接", false, "");
        site.setText(u.optString("website", ""));
        EditText[] fields = {nick, mottoIn, bio, site};
        for (int k = 0; k < fields.length; k++) {
            LinearLayout.LayoutParams lp = Ui.lpW(ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.topMargin = Ui.dp(c, 7);
            edit.addView(fields[k], lp);
        }
        TextView save = Ui.primaryButton(c, "保存资料");
        LinearLayout.LayoutParams slp = Ui.lpW(ViewGroup.LayoutParams.WRAP_CONTENT);
        slp.topMargin = Ui.dp(c, 10);
        edit.addView(save, slp);
        save.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                saveProfile(nick, mottoIn, bio, site);
            }
        });
        root.addView(edit, elp);

        LinearLayout mineBox = Ui.col(c);
        mineBox.setBackground(Ui.glass(16));
        Ui.pad(mineBox, c, 14, 12, 14, 12);
        LinearLayout.LayoutParams mlp = Ui.lpW(ViewGroup.LayoutParams.WRAP_CONTENT);
        mlp.topMargin = Ui.dp(c, 10);
        mineBox.addView(Ui.tv(c, "我的帖子", 12.5f, Ui.TEXT, true));
        root.addView(mineBox, mlp);

        TextView logout = Ui.tv(c, "退出登录", 13, Ui.DANGER, true);
        logout.setGravity(Gravity.CENTER);
        logout.setPadding(0, Ui.dp(c, 14), 0, Ui.dp(c, 6));
        logout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                doLogout();
            }
        });
        root.addView(logout, Ui.lpW(ViewGroup.LayoutParams.WRAP_CONTENT));

        loadStats(statsBox, mineBox);
    }

    private void loadStats(final LinearLayout statsBox, final LinearLayout mineBox) {
        act.progressBegin();
        final int uid = Net.user.optInt("id", 0);
        act.bg(new Runnable() {
            @Override
            public void run() {
                final JSONObject d = Net.get("api/community/forum-author.php?id=" + uid + "&limit=6");
                act.fg(new Runnable() {
                    @Override
                    public void run() {
                        act.progressEnd();
                        if (!Net.ok(d)) return;
                        JSONObject st = d.optJSONObject("stats");
                        statsBox.removeAllViews();
                        if (st != null) {
                            statsBox.addView(statCard("帖子", st.optInt("threads")));
                            statsBox.addView(statCard("回复", st.optInt("posts")));
                            statsBox.addView(statCard("获赞", st.optInt("likes")));
                            statsBox.addView(statCard("浏览", st.optInt("views")));
                        }
                        JSONArray arr = d.optJSONArray("threads");
                        int n = arr == null ? 0 : arr.length();
                        if (n == 0) {
                            mineBox.addView(Ui.tv(c, "还没有发过帖子", 12, Ui.SUB, false));
                            return;
                        }
                        for (int k = 0; k < n; k++) {
                            JSONObject t = arr.optJSONObject(k);
                            if (t == null) continue;
                            final long id = t.optLong("id", 0);
                            LinearLayout row = Ui.row(c);
                            row.setPadding(0, Ui.dp(c, 7), 0, Ui.dp(c, 7));
                            TextView name = Ui.tv(c, t.optString("title", ""), 13, 0xFFD5E6F5, false);
                            name.setMaxLines(1);
                            row.addView(name, new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                            row.addView(Ui.tv(c, t.optInt("views") + " 浏览", 10.5f, Ui.SUB, false));
                            row.setClickable(true);
                            row.setOnClickListener(new View.OnClickListener() {
                                @Override
                                public void onClick(View v) {
                                    act.select(1);
                                    if (act.getForum() != null) act.getForum().openThreadById(id);
                                }
                            });
                            mineBox.addView(row, Ui.lpW(ViewGroup.LayoutParams.WRAP_CONTENT));
                        }
                    }
                });
            }
        });
    }

    private View statCard(String label, int value) {
        LinearLayout box = Ui.col(c);
        box.setGravity(Gravity.CENTER);
        box.setBackground(Ui.glass(14));
        Ui.pad(box, c, 10, 9, 10, 9);
        box.addView(Ui.tv(c, String.valueOf(value), 16, Ui.ACCENT, true));
        box.addView(Ui.tv(c, label, 10.5f, Ui.SUB, false));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f);
        lp.rightMargin = Ui.dp(c, 7);
        box.setLayoutParams(lp);
        return box;
    }

    private void saveProfile(EditText nick, EditText motto, EditText bio, EditText site) {
        if (!saveBusy.enter()) return;
        JSONObject body = new JSONObject();
        try {
            body.put("nickname", nick.getText().toString().trim());
            body.put("motto", motto.getText().toString().trim());
            body.put("bio", bio.getText().toString().trim());
            body.put("website", site.getText().toString().trim());
        } catch (Exception ignored) {
        }
        act.bg(new Runnable() {
            @Override
            public void run() {
                final JSONObject d = Net.post("api/user/profile.php", body);
                act.fg(new Runnable() {
                    @Override
                    public void run() {
                        saveBusy.exit();
                        if (Net.ok(d)) {
                            JSONObject u = d.optJSONObject("user");
                            if (u != null) Net.saveUser(u);
                            act.toast("资料已保存");
                            act.refreshMe(null);
                        } else {
                            act.toast(Net.err(d));
                        }
                    }
                });
            }
        });
    }

    private void doLogout() {
        act.bg(new Runnable() {
            @Override
            public void run() {
                Net.post("api/auth/logout.php", new JSONObject());
                Net.clearSession();
                act.fg(new Runnable() {
                    @Override
                    public void run() {
                        act.toast("已退出登录");
                        act.refreshMe(null);
                        mode = "login";
                        render();
                    }
                });
            }
        });
    }
}
