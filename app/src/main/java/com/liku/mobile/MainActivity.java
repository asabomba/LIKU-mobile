package com.liku.mobile;

import android.app.*;
import android.os.*;
import android.view.*;
import android.view.inputmethod.*;
import android.webkit.*;
import android.widget.*;
import android.graphics.Color;

public class MainActivity extends Activity {
    EditText address;
    WebView browser;

    @Override
    public void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);

        LinearLayout layout = new LinearLayout(this);
        layout.setOrientation(LinearLayout.VERTICAL);
        layout.setBackgroundColor(Color.WHITE);

        LinearLayout bar = new LinearLayout(this);
        bar.setPadding(8, 8, 8, 8);

        address = new EditText(this);
        address.setSingleLine(true);
        address.setHint("Wpisz adres strony");
        address.setText("https://www.google.com");
        bar.addView(address, new LinearLayout.LayoutParams(0, 50, 1));

        Button go = new Button(this);
        go.setText("IDŹ");
        bar.addView(go);

        layout.addView(bar);
        browser = new WebView(this);
        browser.getSettings().setJavaScriptEnabled(true);
        browser.getSettings().setDomStorageEnabled(true);
        browser.setWebViewClient(new WebViewClient());
        layout.addView(browser, new LinearLayout.LayoutParams(-1, 0, 1));

        setContentView(layout);
        browser.loadUrl("https://www.google.com");

        go.setOnClickListener(v -> openPage());

        address.setOnEditorActionListener((v, actionId, event) -> {
            openPage();
            return true;
        });
    }

    void openPage() {
        String url = address.getText().toString().trim();
        if (!url.startsWith("http://") && !url.startsWith("https://")) {
            url = "https://" + url;
        }
        browser.loadUrl(url);
        ((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE))
            .hideSoftInputFromWindow(address.getWindowToken(), 0);
    }

    @Override
    public void onBackPressed() {
        if (browser != null && browser.canGoBack()) {
            browser.goBack();
        } else {
            super.onBackPressed();
        }
    }
}
