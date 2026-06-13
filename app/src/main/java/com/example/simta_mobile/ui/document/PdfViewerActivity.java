package com.example.simta_mobile.ui.document;

import android.annotation.SuppressLint;
import android.os.Bundle;
import android.webkit.WebChromeClient;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.Toast;

import androidx.appcompat.app.AppCompatActivity;

import com.example.simta_mobile.databinding.ActivityPdfViewerBinding;

public class PdfViewerActivity extends AppCompatActivity {
    private ActivityPdfViewerBinding binding;

    @SuppressLint("SetJavaScriptEnabled")
    @Override
    protected void onCreate(Bundle savedInstanceState) {
        super.onCreate(savedInstanceState);
        binding = ActivityPdfViewerBinding.inflate(getLayoutInflater());
        setContentView(binding.getRoot());

        binding.toolbar.setNavigationOnClickListener(v -> finish());

        String pdfUrl = getIntent().getStringExtra("PDF_URL");
        if (pdfUrl == null || pdfUrl.isEmpty()) {
            Toast.makeText(this, "URL PDF tidak valid", Toast.LENGTH_SHORT).show();
            finish();
            return;
        }

        binding.webView.getSettings().setJavaScriptEnabled(true);
        binding.webView.getSettings().setSupportZoom(true);
        binding.webView.getSettings().setBuiltInZoomControls(true);
        binding.webView.getSettings().setDisplayZoomControls(false);

        binding.webView.setWebViewClient(new WebViewClient() {
            @Override
            public void onPageFinished(WebView view, String url) {
                super.onPageFinished(view, url);
                binding.progressBar.setVisibility(android.view.View.GONE);
            }
        });

        binding.webView.setWebChromeClient(new WebChromeClient());

        // Use Google Docs viewer to display PDF in WebView
        String googleDocsUrl = "https://docs.google.com/gview?embedded=true&url=" + pdfUrl;
        binding.webView.loadUrl(googleDocsUrl);
    }
}
