package com.example.kataloglaptop;

import android.content.Intent;
import android.graphics.Paint;
import android.graphics.Typeface;
import android.os.Bundle;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ForegroundColorSpan;
import android.text.style.StyleSpan;
import android.view.ViewGroup;
import android.widget.Button;
import android.widget.LinearLayout;
import android.widget.EditText;
import android.widget.TextView;
import android.widget.Toast;

import androidx.appcompat.app.AlertDialog;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;

import org.json.JSONException;
import org.json.JSONObject;

/** Layar 1 - Masuk. */
public class LoginActivity extends AppCompatActivity {

    private EditText etEmail;
    private EditText etPassword;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_login);
        AppState.appContext = getApplicationContext();
        AdminStore.init(getApplicationContext());

        etEmail = findViewById(R.id.et_email);
        etPassword = findViewById(R.id.et_password);
        Button btnLogin = findViewById(R.id.btn_login);
        TextView tvRegister = findViewById(R.id.tv_register);
        TextView tvAdmin = findViewById(R.id.tv_admin);

        // "Belum punya akun? Daftar dulu" dengan "Daftar dulu" berwarna oranye
        String full = "Belum punya akun? Daftar dulu";
        int start = full.indexOf("Daftar dulu");
        SpannableString span = new SpannableString(full);
        span.setSpan(new ForegroundColorSpan(ContextCompat.getColor(this, R.color.orange)),
                start, full.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        span.setSpan(new StyleSpan(Typeface.BOLD),
                start, full.length(), Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
        tvRegister.setText(span);

        tvAdmin.setPaintFlags(tvAdmin.getPaintFlags() | Paint.UNDERLINE_TEXT_FLAG);

        btnLogin.setOnClickListener(v -> attemptLogin());

        tvRegister.setOnClickListener(v -> showRegisterDialog());

        tvAdmin.setOnClickListener(v -> {
            if (ServerApi.isConfigured()) {
                attemptLogin();
            } else if (!openAdminIfCredentials()) {
                Toast.makeText(this, "Isi email dan kata sandi admin dulu (demo: "
                        + AppState.ADMIN_EMAIL + " / " + AppState.ADMIN_PASSWORD + ")",
                        Toast.LENGTH_LONG).show();
            }
        });
    }

    private void attemptLogin() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString();

        if (!email.contains("@") || email.startsWith("@") || email.endsWith("@")) {
            etEmail.setError("Masukkan email yang valid");
            etEmail.requestFocus();
            return;
        }
        if (password.length() < 6) {
            etPassword.setError("Kata sandi minimal 6 karakter");
            etPassword.requestFocus();
            return;
        }

        if (ServerApi.isConfigured()) {
            serverLogin(email, password);
            return;
        }

        if (openAdminIfCredentials()) return;

        // Mode offline: autentikasi sungguhan belum ada: ini hanya validasi bentuk input (mode demo).
        String name = email.substring(0, email.indexOf('@'));
        if (!name.isEmpty()) {
            name = Character.toUpperCase(name.charAt(0)) + name.substring(1);
        }
        AppState.buyerName = name.isEmpty() ? "Pembeli" : name;

        startActivity(new Intent(this, NeedActivity.class));
        finish();
    }

    /** Masuk ke mode admin bila email & kata sandi cocok dengan akun admin demo. */
    private boolean openAdminIfCredentials() {
        String email = etEmail.getText().toString().trim();
        String password = etPassword.getText().toString();
        if (email.equalsIgnoreCase(AppState.ADMIN_EMAIL)
                && password.equals(AppState.ADMIN_PASSWORD)) {
            startActivity(new Intent(this, AdminDashboardActivity.class));
            finish();
            return true;
        }
        return false;
    }

    // ------------------------------------------------------------ login ke server

    private void serverLogin(final String email, final String password) {
        final Button btn = findViewById(R.id.btn_login);
        btn.setEnabled(false);
        JSONObject body = new JSONObject();
        try {
            body.put("email", email);
            body.put("password", password);
        } catch (JSONException ignored) {
        }
        ServerApi.post("login.php", body, (networkOk, res, error) -> {
            btn.setEnabled(true);
            if (!networkOk) {
                // Server tidak terjangkau -> mode offline (akun demo)
                AppState.serverOnline = false;
                Toast.makeText(this, "Server tidak terhubung, masuk mode offline",
                        Toast.LENGTH_LONG).show();
                offlineLogin(email, password);
                return;
            }
            if (!res.optBoolean("ok", false)) {
                etPassword.setError(res.optString("message", "Email atau kata sandi salah"));
                etPassword.requestFocus();
                return;
            }
            AppState.serverOnline = true;
            AppState.buyerName = res.optString("name", "Pembeli");
            if ("admin".equals(res.optString("role"))) {
                AppState.adminToken = res.optString("token", "");
                startActivity(new Intent(this, AdminDashboardActivity.class));
            } else {
                AppState.adminToken = "";
                startActivity(new Intent(this, NeedActivity.class));
            }
            finish();
        });
    }

    private void offlineLogin(String email, String password) {
        if (openAdminIfCredentials()) return;
        String name = email.substring(0, email.indexOf('@'));
        if (!name.isEmpty()) {
            name = Character.toUpperCase(name.charAt(0)) + name.substring(1);
        }
        AppState.buyerName = name.isEmpty() ? "Pembeli" : name;
        startActivity(new Intent(this, NeedActivity.class));
        finish();
    }

    // ------------------------------------------------------------- daftar akun

    private void showRegisterDialog() {
        if (!ServerApi.isConfigured()) {
            Toast.makeText(this, "Pendaftaran butuh server (isi AppState.API_BASE)",
                    Toast.LENGTH_LONG).show();
            return;
        }
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        int pad = (int) (20 * getResources().getDisplayMetrics().density);
        box.setPadding(pad, pad / 2, pad, 0);

        final EditText etName = new EditText(this);
        etName.setHint("Nama");
        final EditText etMail = new EditText(this);
        etMail.setHint("Email");
        etMail.setInputType(android.text.InputType.TYPE_CLASS_TEXT
                | android.text.InputType.TYPE_TEXT_VARIATION_EMAIL_ADDRESS);
        final EditText etPass = new EditText(this);
        etPass.setHint("Kata sandi (min. 6 karakter)");
        etPass.setInputType(android.text.InputType.TYPE_CLASS_TEXT
                | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
        for (EditText e : new EditText[]{etName, etMail, etPass}) {
            box.addView(e, new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        }

        new AlertDialog.Builder(this)
                .setTitle("Daftar akun")
                .setView(box)
                .setNegativeButton("Batal", null)
                .setPositiveButton("Daftar", (d, w) -> {
                    JSONObject body = new JSONObject();
                    try {
                        body.put("name", etName.getText().toString().trim());
                        body.put("email", etMail.getText().toString().trim());
                        body.put("password", etPass.getText().toString());
                    } catch (JSONException ignored) {
                    }
                    ServerApi.post("register.php", body, (ok, res, error) -> {
                        if (!ok) {
                            Toast.makeText(this, "Server tidak terhubung", Toast.LENGTH_LONG).show();
                        } else if (res.optBoolean("ok", false)) {
                            etEmail.setText(etMail.getText().toString().trim());
                            etPassword.setText("");
                            Toast.makeText(this, "Akun dibuat. Silakan masuk.",
                                    Toast.LENGTH_LONG).show();
                        } else {
                            Toast.makeText(this, res.optString("message", "Gagal mendaftar"),
                                    Toast.LENGTH_LONG).show();
                        }
                    });
                })
                .show();
    }
}
