package com.gen5w.browser;

import android.app.Activity;
import android.content.Context;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.view.inputmethod.EditorInfo;
import android.view.inputmethod.InputMethodManager;
import android.widget.Button;
import android.widget.EditText;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.TextView;
import android.widget.Toast;

import org.mozilla.geckoview.GeckoResult;
import org.mozilla.geckoview.GeckoRuntime;
import org.mozilla.geckoview.GeckoRuntimeSettings;
import org.mozilla.geckoview.GeckoSession;
import org.mozilla.geckoview.GeckoSessionSettings;
import org.mozilla.geckoview.GeckoView;
import org.mozilla.geckoview.WebRequestError;

import java.net.URLEncoder;
import java.nio.charset.StandardCharsets;

public class MainActivity extends Activity {

    private static final String HOME_URL = "https://www.google.com";
    private static GeckoRuntime sRuntime;

    private GeckoView geckoView;
    private GeckoSession geckoSession;
    private EditText etUrl;
    private ProgressBar progressBar;
    private LinearLayout toolbar;
    private Button btnBack;
    private Button btnForward;
    private Button btnExitFullscreen;

    private boolean canGoBack = false;
    private boolean canGoForward = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        setContentView(R.layout.activity_main);

        geckoView = findViewById(R.id.geckoview);
        etUrl = findViewById(R.id.et_url);
        progressBar = findViewById(R.id.progress_bar);
        toolbar = findViewById(R.id.toolbar);
        btnBack = findViewById(R.id.btn_back);
        btnForward = findViewById(R.id.btn_forward);
        btnExitFullscreen = findViewById(R.id.btn_exit_fullscreen);

        Button btnReload = findViewById(R.id.btn_reload);
        Button btnGo = findViewById(R.id.btn_go);
        Button btnHome = findViewById(R.id.btn_home);
        Button btnFullscreen = findViewById(R.id.btn_fullscreen);
        Button btnExit = findViewById(R.id.btn_exit);

        if (sRuntime == null) {
            GeckoRuntimeSettings.Builder runtimeSettings = new GeckoRuntimeSettings.Builder()
                    .javaScriptEnabled(true)
                    .allowInsecureConnections(GeckoRuntimeSettings.ALLOW_ALL)
                    .consoleOutput(true);
            sRuntime = GeckoRuntime.create(getApplicationContext(), runtimeSettings.build());
        }

        GeckoSessionSettings.Builder sessionSettings = new GeckoSessionSettings.Builder()
                .usePrivateMode(false);
        geckoSession = new GeckoSession(sessionSettings.build());

        setupDelegates();
        geckoSession.open(sRuntime);
        geckoView.setSession(geckoSession);
        geckoSession.loadUri(HOME_URL);

        btnBack.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (canGoBack) {
                    geckoSession.goBack();
                }
            }
        });

        btnForward.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                if (canGoForward) {
                    geckoSession.goForward();
                }
            }
        });

        btnReload.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                geckoSession.reload();
            }
        });

        btnGo.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                navigateFromInput();
            }
        });

        btnHome.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                geckoSession.loadUri(HOME_URL);
            }
        });

        btnFullscreen.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                toolbar.setVisibility(View.GONE);
                btnExitFullscreen.setVisibility(View.VISIBLE);
            }
        });

        btnExitFullscreen.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                toolbar.setVisibility(View.VISIBLE);
                btnExitFullscreen.setVisibility(View.GONE);
            }
        });

        btnExit.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                finish();
            }
        });

        etUrl.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_GO
                        || actionId == EditorInfo.IME_ACTION_DONE
                        || (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER
                        && event.getAction() == KeyEvent.ACTION_DOWN)) {
                    navigateFromInput();
                    return true;
                }
                return false;
            }
        });
    }

    private void setupDelegates() {
        geckoSession.setPermissionDelegate(new GeckoSession.PermissionDelegate() {
            @Override
            public GeckoResult<Integer> onContentPermissionRequest(
                    GeckoSession session, ContentPermission perm) {
                return GeckoResult.fromValue(ContentPermission.VALUE_ALLOW);
            }
        });

        geckoSession.setNavigationDelegate(new GeckoSession.NavigationDelegate() {
            @Override
            public void onLocationChange(GeckoSession session, String url, java.util.List<GeckoSession.PermissionDelegate.ContentPermission> perms) {
                if (url != null && !etUrl.hasFocus()) {
                    etUrl.setText(url);
                }
            }

            @Override
            public void onCanGoBack(GeckoSession session, boolean canBack) {
                canGoBack = canBack;
                btnBack.setEnabled(canBack);
                btnBack.setAlpha(canBack ? 1.0f : 0.4f);
            }

            @Override
            public void onCanGoForward(GeckoSession session, boolean canForward) {
                canGoForward = canForward;
                btnForward.setEnabled(canForward);
                btnForward.setAlpha(canForward ? 1.0f : 0.4f);
            }

            @Override
            public GeckoResult<String> onLoadError(GeckoSession session, String uri, WebRequestError error) {
                Toast.makeText(
                        MainActivity.this,
                        "Error " + error.code + " : " + (uri != null ? uri : ""),
                        Toast.LENGTH_LONG
                ).show();
                return null;
            }
        });

        geckoSession.setProgressDelegate(new GeckoSession.ProgressDelegate() {
            @Override
            public void onProgressChange(GeckoSession session, int progress) {
                if (progress > 0 && progress < 100) {
                    progressBar.setVisibility(View.VISIBLE);
                    progressBar.setProgress(progress);
                } else {
                    progressBar.setVisibility(View.GONE);
                }
            }
        });
    }

    private void navigateFromInput() {
        String input = etUrl.getText().toString().trim();
        if (input.isEmpty()) {
            return;
        }
        hideKeyboard();
        geckoView.requestFocus();

        String targetUrl;
        if (input.startsWith("http://") || input.startsWith("https://")) {
            targetUrl = input;
        } else if (!input.contains(" ") && input.contains(".")) {
            if (input.startsWith("192.168.") || input.startsWith("172.") || input.startsWith("10.") || input.startsWith("localhost")) {
                targetUrl = "http://" + input;
            } else {
                targetUrl = "https://" + input;
            }
        } else {
            try {
                targetUrl = "https://www.google.com/search?q=" + URLEncoder.encode(input, StandardCharsets.UTF_8.name());
            } catch (Exception e) {
                targetUrl = "https://www.google.com";
            }
        }
        geckoSession.loadUri(targetUrl);
    }

    private void hideKeyboard() {
        InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.hideSoftInputFromWindow(etUrl.getWindowToken(), 0);
        }
    }

    @Override
    public void onBackPressed() {
        if (canGoBack) {
            geckoSession.goBack();
        } else {
            super.onBackPressed();
        }
    }

    @Override
    protected void onDestroy() {
        if (geckoSession != null) {
            geckoSession.close();
        }
        super.onDestroy();
    }
}