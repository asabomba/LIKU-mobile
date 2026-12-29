package com.liku.mobile;

import android.app.*;
import android.os.*;
import android.view.*;
import android.view.inputmethod.*;
import android.webkit.*;
import android.widget.*;
import android.graphics.Color;
import java.util.ArrayList;

public class MainActivity extends Activity {
    LinearLayout root, tabs;
    FrameLayout pages;
    EditText address;
    WebView browser;
    ArrayList<WebView> list = new ArrayList<>();

    public void onCreate(Bundle state) {
        super.onCreate(state);

        root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);

        pages = new FrameLayout(this);
        root.addView(pages, new LinearLayout.LayoutParams(-1, 0, 1));

        LinearLayout bar = new LinearLayout(this);
        bar.setPadding(8, 4, 8, 4);

        address = new EditText(this);
        address.setSingleLine(true);
        address.setHint("Wpisz URL");
        bar.addView(address, new LinearLayout.LayoutParams(0, -2, 1));

        Button go = new Button(this);
        go.setText("IDŹ");
        bar.addView(go);
        root.addView(bar);

        HorizontalScrollView scroll = new HorizontalScrollView(this);
        tabs = new LinearLayout(this);
        scroll.addView(tabs);
        root.addView(scroll);

        Button plus = new Button(this);
        plus.setText("+ Nowa karta");
        root.addView(plus);

        setContentView(root);

        go.setOnClickListener(v -> openPage());
        plus.setOnClickListener(v -> newTab());
        address.setOnEditorActionListener((v, a, e) -> {
            openPage();
            return true;
        });

        newTab();
    }

    void newTab() {
        WebView w = new WebView(this);
        w.getSettings().setJavaScriptEnabled(true);
        w.getSettings().setDomStorageEnabled(true);
        w.setWebViewClient(new WebViewClient() {
            public void onPageFinished(WebView view, String url) {
                if (browser == view) address.setText(url);
            }
        });
        list.add(w);
        pages.addView(w);
        showTab(w);
        w.loadUrl("https://www.google.com");
    }

    void showTab(WebView w) {
        browser = w;
        for (WebView item : list)
            item.setVisibility(item == w ? View.VISIBLE : View.GONE);
        address.setText(w.getUrl());
        refreshTabs();
    }

    void refreshTabs() {
        tabs.removeAllViews();
        for (WebView w : list) {
            LinearLayout tab = new LinearLayout(this);
            Button select = new Button(this);
            select.setText("Karta " + (list.indexOf(w) + 1));
            select.setOnClickListener(v -> showTab(w));
            tab.addView(select);

            Button close = new Button(this);
            close.setText("×");
            close.setOnClickListener(v -> {
                list.remove(w);
                pages.removeView(w);
                w.destroy();
                if (list.isEmpty()) newTab();
                else showTab(list.get(list.size() - 1));
            });
            tab.addView(close);
            tabs.addView(tab);
        }
    }

    void openPage() {
        String url = address.getText().toString().trim();
        if (url.isEmpty()) return;
        if (!url.startsWith("https://") && !url.startsWith("http://"))
            url = "https://" + url;
        browser.loadUrl(url);
        ((InputMethodManager)getSystemService(INPUT_METHOD_SERVICE))
            .hideSoftInputFromWindow(address.getWindowToken(), 0);
        address.clearFocus();
    }

    @Override
    public void onBackPressed() {
        if (browser != null && browser.canGoBack()) browser.goBack();
        else super.onBackPressed();
    }
}
