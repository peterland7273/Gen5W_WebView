package com.gen5w.browser;

import android.app.Activity;
import android.app.AlertDialog;
import android.content.Context;
import android.content.DialogInterface;
import android.os.Bundle;
import android.view.KeyEvent;
import android.view.View;
import android.view.WindowManager;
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

public class MainActivity extends Activity {

    private static final String HOME_URL = "https://m.youtube.com";
    private static GeckoRuntime sRuntime;

    private GeckoView geckoView;
    private GeckoSession geckoSession;
    private ProgressBar progressBar;
    private LinearLayout toolbar;
    private Button btnBack;
    private Button btnExitFullscreen;

    private boolean canGoBack = false;

    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        getWindow().addFlags(WindowManager.LayoutParams.FLAG_KEEP_SCREEN_ON);
        setContentView(R.layout.activity_main);

        geckoView = findViewById(R.id.geckoview);
        progressBar = findViewById(R.id.progress_bar);
        toolbar = findViewById(R.id.toolbar);
        btnBack = findViewById(R.id.btn_back);
        btnExitFullscreen = findViewById(R.id.btn_exit_fullscreen);

        Button btnHome = findViewById(R.id.btn_home);
        Button btnSearch = findViewById(R.id.btn_search);
        Button btnReload = findViewById(R.id.btn_reload);
        Button btnFullscreen = findViewById(R.id.btn_fullscreen);
        Button btnExit = findViewById(R.id.btn_exit);

        if (sRuntime == null) {
            GeckoRuntimeSettings.Builder runtimeSettings = new GeckoRuntimeSettings.Builder()
                    .javaScriptEnabled(true)
                    .allowInsecureConnections(GeckoRuntimeSettings.ALLOW_ALL)
                    .consoleOutput(false);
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

        btnHome.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                geckoSession.loadUri(HOME_URL);
            }
        });

        btnSearch.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                showSearchDialog();
            }
        });

        btnReload.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View v) {
                geckoSession.reload();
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
            public void onCanGoBack(GeckoSession session, boolean canBack) {
                canGoBack = canBack;
                btnBack.setEnabled(canBack);
                btnBack.setAlpha(canBack ? 1.0f : 0.35f);
            }

            @Override
            public GeckoResult<GeckoSession> onNewSession(GeckoSession session, String uri) {
                if (uri != null) {
                    session.loadUri(uri);
                }
                return null;
            }

            @Override
            public GeckoResult<String> onLoadError(GeckoSession session, String uri, WebRequestError error) {
                Toast.makeText(
                        MainActivity.this,
                        "Error " + error.code,
                        Toast.LENGTH_SHORT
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

    private void showSearchDialog() {
        final EditText input = new EditText(this);
        input.setHint("유튜브 제목 / 검색어 입력");
        input.setSingleLine(true);
        input.setImeOptions(EditorInfo.IME_ACTION_SEARCH);

        final AlertDialog dialog = new AlertDialog.Builder(this)
                .setTitle("YouTube 검색")
                .setView(input)
                .setPositiveButton("검색", new DialogInterface.OnClickListener() {
                    @Override
                    public void onClick(DialogInterface d, int which) {
                        searchYoutube(input.getText().toString().trim());
                    }
                })
                .setNegativeButton("취소", null)
                .create();

        input.setOnEditorActionListener(new TextView.OnEditorActionListener() {
            @Override
            public boolean onEditorAction(TextView v, int actionId, KeyEvent event) {
                if (actionId == EditorInfo.IME_ACTION_SEARCH
                        || actionId == EditorInfo.IME_ACTION_DONE
                        || (event != null && event.getKeyCode() == KeyEvent.KEYCODE_ENTER
                        && event.getAction() == KeyEvent.ACTION_DOWN)) {
                    searchYoutube(input.getText().toString().trim());
                    dialog.dismiss();
                    return true;
                }
                return false;
            }
        });

        dialog.show();
        input.requestFocus();
        InputMethodManager imm = (InputMethodManager) getSystemService(Context.INPUT_METHOD_SERVICE);
        if (imm != null) {
            imm.toggleSoftInput(InputMethodManager.SHOW_FORCED, 0);
        }
    }

    private void searchYoutube(String query) {
        if (query.isEmpty()) {
            return;
        }
        try {
            String url = "https://m.youtube.com/results?search_query=" + URLEncoder.encode(query, "UTF-8");
            geckoSession.loadUri(url);
        } catch (Exception e) {
            geckoSession.loadUri(HOME_URL);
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