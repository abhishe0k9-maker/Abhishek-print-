package com.abhishek.smarttankpro;

import android.Manifest;
import android.app.AlertDialog;
import android.app.PendingIntent;
import android.content.*;
import android.content.pm.PackageManager;
import android.content.res.ColorStateList;
import android.graphics.*;
import android.graphics.drawable.*;
import android.graphics.pdf.PdfDocument;
import android.graphics.pdf.PdfRenderer;
import android.hardware.usb.*;
import android.net.ConnectivityManager;
import android.net.Network;
import android.net.NetworkCapabilities;
import android.net.Uri;
import android.net.http.SslError;
import android.net.nsd.NsdManager;
import android.net.nsd.NsdServiceInfo;
import android.os.*;
import android.provider.MediaStore;
import android.provider.Settings;
import android.text.TextUtils;
import android.transition.AutoTransition;
import android.transition.TransitionManager;
import android.view.*;
import android.util.Base64;
import android.webkit.CookieManager;
import android.webkit.SslErrorHandler;
import android.webkit.WebSettings;
import android.webkit.WebView;
import android.webkit.WebViewClient;
import android.widget.*;
import androidx.activity.OnBackPressedCallback;
import androidx.activity.result.ActivityResultLauncher;
import androidx.activity.result.contract.ActivityResultContracts;
import androidx.appcompat.app.AppCompatActivity;
import androidx.core.content.ContextCompat;
import androidx.core.content.FileProvider;
import java.io.*;
import java.net.HttpURLConnection;
import java.net.URL;
import java.nio.ByteBuffer;
import java.nio.ByteOrder;
import java.nio.charset.StandardCharsets;
import java.security.SecureRandom;
import java.security.cert.X509Certificate;
import java.util.*;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import javax.net.ssl.HttpsURLConnection;
import javax.net.ssl.SSLContext;
import javax.net.ssl.SSLSocketFactory;
import javax.net.ssl.TrustManager;
import android.security.keystore.KeyGenParameterSpec;
import android.security.keystore.KeyProperties;
import java.security.KeyStore;
import java.text.SimpleDateFormat;
import java.util.concurrent.ExecutorService;
import java.util.concurrent.Executors;
import javax.crypto.Cipher;
import javax.crypto.KeyGenerator;
import javax.crypto.SecretKey;
import javax.crypto.spec.GCMParameterSpec;
import android.animation.ObjectAnimator;
import android.animation.ValueAnimator;
import android.view.animation.DecelerateInterpolator;
import android.view.animation.OvershootInterpolator;
import com.google.mlkit.vision.common.InputImage;
import com.google.mlkit.vision.segmentation.Segmentation;
import com.google.mlkit.vision.segmentation.SegmentationMask;
import com.google.mlkit.vision.segmentation.Segmenter;
import com.google.mlkit.vision.segmentation.selfie.SelfieSegmenterOptions;
import com.google.mlkit.vision.text.TextRecognition;
import com.google.mlkit.vision.text.TextRecognizer;
import com.google.mlkit.vision.text.devanagari.DevanagariTextRecognizerOptions;
import com.google.mlkit.vision.text.latin.TextRecognizerOptions;
import com.google.zxing.BarcodeFormat;
import com.google.zxing.EncodeHintType;
import com.google.zxing.MultiFormatWriter;
import com.google.zxing.common.BitMatrix;
import com.tom_roush.pdfbox.android.PDFBoxResourceLoader;
import com.tom_roush.pdfbox.pdmodel.PDDocument;
import com.tom_roush.pdfbox.pdmodel.encryption.InvalidPasswordException;
import org.json.JSONArray;
import org.json.JSONObject;
import android.net.NetworkRequest;
import androidx.activity.result.IntentSenderRequest;
import com.google.android.material.bottomsheet.BottomSheetBehavior;
import com.google.android.material.bottomsheet.BottomSheetDialog;
import com.google.mlkit.vision.documentscanner.GmsDocumentScanner;
import com.google.mlkit.vision.documentscanner.GmsDocumentScannerOptions;
import com.google.mlkit.vision.documentscanner.GmsDocumentScanning;
import com.google.mlkit.vision.documentscanner.GmsDocumentScanningResult;
import javax.net.ssl.X509TrustManager;

public class MainActivity extends AppCompatActivity {
    private String connMode = "Wi-Fi", printerIp = "192.168.1.100", printerName = "HP Smart Tank 589";
    private int colorMode = 0, presetMode = 0, copyCount = 1, orientationMode = 0;
    private boolean inkSaverOn = false, advancedOpen = false, editorOpen = false, darkUi = false, hindiUi = false;
    private boolean collateCopies = true, pageNumEnabled = false, maskIdDigits = false, shadowFixOn = false;
    private String watermarkText = "", headerFooterText = "", lastLoadedUriStr = "";

    private int editBright = 0, editContrast = 100, editSat = 100, editWarmth = 0, bgCleanMode = 0, rotationDeg = 0, bgTol = 92;

    private LinearLayout outerRoot, rootBox, stickyBar, advContentBox, editorBox, recentRowBox, thumbStripBox, idToolsRow1, idToolsRow2;
    private ScrollView mainScroll;
    private TextView statusTxt, pageTxt, badgeTxt, copyValTxt, advToggleTxt, editToggleTxt, estBadgeTxt;
    private ImageView previewImg;
    private EditText pageRangeEdit;
    private SeekBar sbBright, sbContrast, sbSat, sbWarmth, sbBgTol;
    private final Button[] modeBtns = new Button[3], colorBtns = new Button[3], presetBtns = new Button[3], orientBtns = new Button[2], bgBtns = new Button[6];
    private Button themeBtn, langBtn, allPagesBtn, clearDocBtn, zoomPreviewBtn, batchScanBtn, printCtaBtn;
    private CheckBox inkSaverCheck, revCheck, collateCheck;
    private Spinner sizeSp, qualSp, scaleSp, marginSp, duplexSp, multiSp;
    private final List<LinearLayout> themedCards = new ArrayList<>();
    private final List<TextView> sectionHeadings = new ArrayList<>();
    private View statusDot;
    private File unlockedPdfFile;
    private int unlockedPdfPickMode = 0; // 1 = Unlock password PDF from menu

    // v4.0 Modern 3-Tab Expressive UI, WYSIWYG Preview, Bottom Sheets & Dual-Network fields
    private FrameLayout appWrapper, tabContainer;
    private LinearLayout bottomNavBar, toastPillBox, updateBannerBox, emptyDashBox, workspaceBox;
    private LinearLayout smartAutoCard, smartAutoStrip, quickSummaryStrip, printerInkBox, printerPresetBox, printerHistoryBox;
    private LinearLayout printSettingsContainer, studioControlsContainer, toolsGridBox;
    private TextView toastPillTxt, updateBannerTxt, smartAutoTitle, printerLiveStatusTxt, paperMetaTxt;
    private ImageView studioPreviewImg;
    private final ScrollView[] tabViews = new ScrollView[3];
    private final LinearLayout[] navItems = new LinearLayout[3];
    private final LinearLayout[] navPills = new LinearLayout[3];
    private final ImageView[] navIcons = new ImageView[3];
    private final TextView[] navLabels = new TextView[3];
    private final List<Button> toolFilterBtns = new ArrayList<>();
    private final List<View> toolRows = new ArrayList<>();
    private int currentTab = 0;
    private int currentToolFilter = 0;
    private int currentDocKind = 0; // 0=Empty, 1=PDF, 2=Photo, 3=Scan, 4=IDCard
    private String pendingUpdateUrl = "";
    private ObjectAnimator ctaGlowAnim;
    private boolean xeroxAfterScan = false;
    private volatile Network activeCellularNetwork = null;
    private ConnectivityManager.NetworkCallback cellularNetCallback = null;
    private final List<Runnable> langUpdaters = new ArrayList<>();
    private final List<Runnable> themeUpdaters = new ArrayList<>();
    private volatile boolean cancelScanRequested = false;
    private volatile String activeScanJobUrl = null;
    // v5.0 Accent Palette, Connect/Disconnect UI & Interactive Drag Canvas
    private int accentTheme = 0; // 0=Ocean Blue, 1=Emerald Teal, 2=Royal Violet, 3=Sunset Coral
    private LinearLayout topHeaderBox, printerStatusCard;
    private Button openHeroBtnRef, connectToggleBtn;
    private TextView headerConnPill, printerConnSubTxt;
    private final Button[] accentBtns = new Button[4];
    private boolean printerConnected = false;
    private boolean manuallyDisconnected = false;
    // v5.1 Auto-Save & Auto-Restore Workspace Session (survives app switch & OS process kill!)
    private volatile boolean isRestoringState = false;
    private int activeSessionKind = 0; // 0=none, 1=pdf, 2=bitmap
    private String activeSessionLabel = "";
    private Bitmap persistedBmpRef = null;
    private final Object sessionFileLock = new Object();
    private long lastBackPressMs = 0L;

    private ParcelFileDescriptor pdfFd;
    private PdfRenderer pdfRen;
    private int curPage = 0, totalPages = 0;
    private final List<Bitmap> pdfThumbs = new ArrayList<>();
    private final List<Integer> pageOrder = new ArrayList<>();
    private final Map<Integer, Integer> pageRotations = new HashMap<>();
    private final Set<Integer> selectedPages = new LinkedHashSet<>();
    private final List<Integer> pageClipboard = new ArrayList<>();
    private String autoRangeText = null;
    private final List<Bitmap> scanBatchPages = new ArrayList<>();
    private Bitmap rawBmp, idFront, idBack, lastIdSourceBmp;
    private int pickTarget = 0; // 0=Normal, 1=AutoID, 2=IDBack2ndFile, 3=Passport
    private int multiPickMode = 0; // 1=Photos->PDF, 2=Merge PDFs
    private NsdManager nsdMgr;
    private NsdManager.DiscoveryListener ippListener, scanListener;
    private UsbDevice usbPrinter;
    private final Handler uiHandler = new Handler(Looper.getMainLooper());

    // Speed Patch: Dedicated background executors + thread-safe PdfRenderer lock
    private final ExecutorService pdfEx = Executors.newSingleThreadExecutor();
    private final ExecutorService thumbEx = Executors.newSingleThreadExecutor();
    private final ExecutorService previewEx = Executors.newSingleThreadExecutor();
    private final ExecutorService ioEx = Executors.newSingleThreadExecutor();
    private final Object pdfLock = new Object();
    private volatile int pageToken = 0, thumbToken = 0, previewToken = 0;
    private Bitmap previewBase, previewBaseOf;
    private volatile boolean cancelPrintRequested = false;
    private volatile HttpURLConnection activePrintConn = null;

    private final ActivityResultLauncher<String[]> multiPicker = registerForActivityResult(
            new ActivityResultContracts.OpenMultipleDocuments(), uris -> {
                if (uris != null && !uris.isEmpty()) {
                    if (multiPickMode == 1) buildPdfFromMultiplePhotos(uris);
                    else if (multiPickMode == 2) mergeMultiplePdfs(uris);
                }
            });

    private final ActivityResultLauncher<String[]> picker = registerForActivityResult(
            new ActivityResultContracts.OpenDocument(), uri -> {
                if (uri != null) {
                    try { getContentResolver().takePersistableUriPermission(uri, Intent.FLAG_GRANT_READ_URI_PERMISSION); } catch (Exception ignored) {}
                    if (unlockedPdfPickMode == 1) { unlockedPdfPickMode = 0; promptPdfPasswordAndUnlock(uri); return; }
                    if (pickTarget == 1) { autoExtractIdFromUri(uri); return; }
                    if (pickTarget == 2) { loadSecondIdBackUri(uri); return; }
                    saveRecentUri(uri);
                    loadUri(uri);
                }
            });

    private Uri camOutUri;
    private File camOutFile;

    private final ActivityResultLauncher<Intent> camLauncher = registerForActivityResult(
            new ActivityResultContracts.StartActivityForResult(), res -> {
                Bitmap b = null;
                if (res.getResultCode() == RESULT_OK) {
                    // Full-resolution photo saved by the camera app into our private cache
                    try { if (camOutUri != null) b = decodeSampledBitmap(camOutUri, 2400); }
                    catch (Exception | OutOfMemoryError ignored) {}
                    // Old fallback: tiny thumbnail returned in the result
                    if (b == null && res.getData() != null && res.getData().getExtras() != null) {
                        b = (Bitmap) res.getData().getExtras().get("data");
                    }
                }
                try { if (camOutFile != null) camOutFile.delete(); } catch (Exception ignored) {}
                camOutFile = null; camOutUri = null;
                if (b != null) {
                    closePdf(); totalPages = 1; rawBmp = b; resetEditsOnly(); setColor(2);
                    addPageToScanBatch(b);
                    updateLoadedUiState("Camera Scan Ready (Batch: " + scanBatchPages.size() + " pg)");
                    if (xeroxAfterScan) {
                        xeroxAfterScan = false;
                        bgCleanMode = 1; shadowFixOn = true; refreshBgBtnsUi(); applyEditsToPreview();
                        uiHandler.postDelayed(this::openInAppPrintSheet, 350);
                    }
                } else { xeroxAfterScan = false; }
            });

    private final ActivityResultLauncher<IntentSenderRequest> mlScanLauncher = registerForActivityResult(
            new ActivityResultContracts.StartIntentSenderForResult(), res -> {
                if (res.getResultCode() == RESULT_OK && res.getData() != null) {
                    GmsDocumentScanningResult scanRes = GmsDocumentScanningResult.fromActivityResultIntent(res.getData());
                    if (scanRes != null) {
                        boolean handled = false;
                        if (scanRes.getPdf() != null && scanRes.getPdf().getUri() != null) {
                            Uri pdfUri = scanRes.getPdf().getUri();
                            saveRecentUri(pdfUri);
                            loadUri(pdfUri);
                            handled = true;
                        } else if (scanRes.getPages() != null && !scanRes.getPages().isEmpty()) {
                            try {
                                List<GmsDocumentScanningResult.Page> pages = scanRes.getPages();
                                Bitmap first = decodeSampledBitmap(pages.get(0).getImageUri(), 2400);
                                if (first != null) {
                                    closePdf(); totalPages = 1; rawBmp = first; resetEditsOnly();
                                    for (GmsDocumentScanningResult.Page pg : pages) {
                                        try {
                                            Bitmap pb = decodeSampledBitmap(pg.getImageUri(), 2200);
                                            if (pb != null) addPageToScanBatch(pb);
                                        } catch (Exception ignored) {}
                                    }
                                    applyEditsToPreview();
                                    updateLoadedUiState("AI Smart Scan Ready (" + pages.size() + " pg)");
                                    handled = true;
                                }
                            } catch (Exception e) {
                                showFriendlyErrorSheet("Scan Could Not Load", "स्कैन लोड नहीं हुआ", explainFriendlyError(e, "Could not open the scanned pages. Please try scanning again.", "स्कैन किया गया पेज खुल नहीं पाया। कृपया दोबारा स्कैन करें।"), e, () -> launchAiSmartScan(false));
                            }
                        }
                        if (handled && xeroxAfterScan) {
                            xeroxAfterScan = false;
                            setColor(2);
                            bgCleanMode = 1; shadowFixOn = true; refreshBgBtnsUi(); applyEditsToPreview();
                            showCoolToast(tr("1-Tap Xerox ready! Tap Start Print.", "1-टैप ज़ेरॉक्स तैयार! प्रिंट दबाएँ।"));
                            uiHandler.postDelayed(this::openInAppPrintSheet, 350);
                        } else {
                            xeroxAfterScan = false;
                        }
                        return;
                    }
                }
                xeroxAfterScan = false;
            });

    private void launchAiSmartScan(boolean isXerox) {
        xeroxAfterScan = isXerox;
        try {
            GmsDocumentScannerOptions opts = new GmsDocumentScannerOptions.Builder()
                    .setGalleryImportAllowed(true)
                    .setPageLimit(isXerox ? 4 : 20)
                    .setResultFormats(GmsDocumentScannerOptions.RESULT_FORMAT_PDF, GmsDocumentScannerOptions.RESULT_FORMAT_JPEG)
                    .setScannerMode(GmsDocumentScannerOptions.SCANNER_MODE_FULL)
                    .build();
            GmsDocumentScanner scanner = GmsDocumentScanning.getClient(opts);
            scanner.getStartScanIntent(this)
                    .addOnSuccessListener(intentSender -> {
                        try {
                            mlScanLauncher.launch(new IntentSenderRequest.Builder(intentSender).build());
                        } catch (Exception e) {
                            xeroxAfterScan = false;
                            launchCamera();
                        }
                    })
                    .addOnFailureListener(e -> {
                        showCoolToast(tr("Opening Camera Scan...", "कैमरा स्कैन खुल रहा है..."));
                        launchCamera();
                    });
        } catch (Exception e) {
            launchCamera();
        }
    }

    private final ActivityResultLauncher<String> camPermLauncher = registerForActivityResult(
            new ActivityResultContracts.RequestPermission(), granted -> {
                if (granted) startCameraCapture();
                else Toast.makeText(this, "Camera permission required", Toast.LENGTH_SHORT).show();
            });

    private void launchCamera() {
        if (ContextCompat.checkSelfPermission(this, Manifest.permission.CAMERA) == PackageManager.PERMISSION_GRANTED)
            startCameraCapture();
        else camPermLauncher.launch(Manifest.permission.CAMERA);
    }

    private void startCameraCapture() {
        Intent it = new Intent(MediaStore.ACTION_IMAGE_CAPTURE);
        try {
            File dir = new File(getCacheDir(), "camera");
            dir.mkdirs();
            camOutFile = new File(dir, "scan_" + System.currentTimeMillis() + ".jpg");
            camOutUri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", camOutFile);
            it.putExtra(MediaStore.EXTRA_OUTPUT, camOutUri);
            it.addFlags(Intent.FLAG_GRANT_WRITE_URI_PERMISSION | Intent.FLAG_GRANT_READ_URI_PERMISSION);
        } catch (Exception e) {
            camOutUri = null; camOutFile = null;
        }
        camLauncher.launch(it);
    }

    private void setupCrashRecovery() {
        final Thread.UncaughtExceptionHandler prev = Thread.getDefaultUncaughtExceptionHandler();
        Thread.setDefaultUncaughtExceptionHandler((t, e) -> {
            try {
                getSharedPreferences("aman_print_prefs", MODE_PRIVATE).edit()
                        .putBoolean("crashed_last", true)
                        .putString("crash_msg", e.getClass().getSimpleName() + ": " + e.getMessage())
                        .putString("last_uri", lastLoadedUriStr)
                        .commit();
            } catch (Exception ignored) {}
            if (prev != null) prev.uncaughtException(t, e);
        });
    }

    private void cleanupOldTempCacheFiles() {
        ioEx.execute(() -> {
            try {
                File dir = new File(getCacheDir(), "camera");
                if (!dir.exists() || !dir.isDirectory()) return;
                File[] files = dir.listFiles();
                if (files == null || files.length == 0) return;
                long now = System.currentTimeMillis();
                long maxAgeMs = 12L * 60L * 60L * 1000L; // 12 hours
                Arrays.sort(files, (a, b) -> Long.compare(b.lastModified(), a.lastModified()));
                long totalSize = 0L;
                for (int i = 0; i < files.length; i++) {
                    File f = files[i];
                    if (f == null || !f.isFile()) continue;
                    if (unlockedPdfFile != null && f.equals(unlockedPdfFile)) continue;
                    String nm = f.getName();
                    boolean isTemp = nm.startsWith("web_") || nm.startsWith("unlocked_") || nm.startsWith("scan_");
                    if (!isTemp) continue;
                    boolean tooOld = (now - f.lastModified()) > maxAgeMs;
                    boolean overQuota = (i >= 3) && (totalSize > 20L * 1024L * 1024L);
                    if (tooOld || overQuota) {
                        try { f.delete(); } catch (Exception ignored) {}
                    } else {
                        totalSize += f.length();
                    }
                }
            } catch (Exception ignored) {}
        });
    }

    private void destroyWebViewSafely(WebView wv) {
        if (wv == null) return;
        try {
            wv.stopLoading();
            wv.setWebViewClient(new WebViewClient());
            wv.loadUrl("about:blank");
            if (wv.getParent() instanceof ViewGroup) ((ViewGroup) wv.getParent()).removeView(wv);
            wv.clearHistory();
            wv.removeAllViews();
            wv.destroy();
        } catch (Throwable ignored) {}
    }

    private String getInstalledVersionName() {
        try {
            android.content.pm.PackageInfo pi = getPackageManager().getPackageInfo(getPackageName(), 0);
            if (pi != null && pi.versionName != null && !pi.versionName.trim().isEmpty()) {
                return pi.versionName.trim();
            }
        } catch (Exception ignored) {}
        return "5.5";
    }

    private long getInstalledUpdateTimeMs() {
        try {
            android.content.pm.PackageInfo pi = getPackageManager().getPackageInfo(getPackageName(), 0);
            if (pi != null) return pi.lastUpdateTime;
        } catch (Exception ignored) {}
        return 0L;
    }

    private long parseIsoUtcMillis(String iso) {
        if (iso == null || iso.trim().isEmpty()) return 0L;
        try {
            SimpleDateFormat sdf = new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss'Z'", Locale.US);
            sdf.setTimeZone(TimeZone.getTimeZone("UTC"));
            Date d = sdf.parse(iso.trim());
            return d != null ? d.getTime() : 0L;
        } catch (Exception ignored) {
            return 0L;
        }
    }

    // =========================================================================
    // V5.3 FRIENDLY ERROR HANDLER (COPY ERROR DETAILS + TRY AGAIN) & ONBOARDING
    // =========================================================================
    private String explainFriendlyError(Throwable err, String fallbackEn, String fallbackHi) {
        String raw = (err != null && err.getMessage() != null) ? err.getMessage() : "";
        String low = raw.toLowerCase(Locale.US);
        if (err instanceof OutOfMemoryError || low.contains("outofmemory")) {
            return tr("Phone memory is low. Try a smaller photo or print fewer pages at once (e.g. 1-10).",
                    "फोन की मेमोरी कम पड़ रही है। थोड़ी छोटी फ़ोटो चुनें या एक बार में कम पेज प्रिंट करें (जैसे 1-10)।");
        }
        if (low.contains("timeout") || low.contains("timed out") || low.contains("econnrefused")
                || low.contains("enetunreach") || low.contains("ehostunreach") || low.contains("unknownhost")
                || low.contains("connectexception") || low.contains("failed to connect") || low.contains("socket")
                || low.contains("broken pipe") || low.contains("connection reset")) {
            return tr("Could not connect to the printer or network. Check that your printer is ON and your phone is on the same Wi-Fi or Wi-Fi Direct.",
                    "प्रिंटर या नेटवर्क से कनेक्शन नहीं हो पाया। जाँचें कि प्रिंटर चालू (ON) है और फोन उसी Wi-Fi या Wi-Fi Direct से जुड़ा है।");
        }
        if (low.contains("http 403") || low.contains("http 401")) {
            return tr("The printer blocked this request. Open Printer tab → HP EWS & PIN to check WebScan/Security settings.",
                    "प्रिंटर ने इस अनुरोध को रोक दिया। प्रिंटर टैब में HP EWS & PIN खोलकर WebScan/Security सेटिंग जाँचें।");
        }
        if (low.contains("http 409") || low.contains("http 503") || low.contains("busy")) {
            return tr("Printer is busy right now. Wait a few seconds and tap Try Again.",
                    "प्रिंटर अभी व्यस्त है। कुछ सेकंड रुककर फिर से कोशिश करें।");
        }
        if (low.contains("usb") && (low.contains("not connected") || low.contains("permission") || low.contains("interface"))) {
            return tr("USB printer not ready. Check your USB OTG cable and allow the USB permission popup.",
                    "USB प्रिंटर तैयार नहीं है। USB OTG केबल जाँचें और अनुमति वाले पॉपअप को Allow करें।");
        }
        if (low.contains("print rejected") || low.contains("ipp error")) {
            return tr("Printer could not accept this job. Check paper tray, ink/door alerts, and Wi-Fi connection.",
                    "प्रिंटर ने यह प्रिंट स्वीकार नहीं किया। पेपर ट्रे, ढक्कन/इंक अलर्ट और Wi-Fi कनेक्शन जाँचें।");
        }
        if (low.contains("permission") || low.contains("securityexception")) {
            return tr("File access permission expired. Please select the file again.",
                    "फ़ाइल पढ़ने की अनुमति खत्म हो गई है। कृपया फ़ाइल को दोबारा चुनें।");
        }
        return tr(fallbackEn, fallbackHi);
    }

    private void copyErrorDetailsToClipboard(String contextTitle, Throwable err) {
        try {
            String details = "Aman Print v" + getInstalledVersionName()
                    + " | Android " + Build.VERSION.RELEASE + " (SDK " + Build.VERSION.SDK_INT + ")"
                    + " | Device: " + Build.MANUFACTURER + " " + Build.MODEL
                    + " | Mode: " + connMode + " (" + printerIp + ")"
                    + "\nArea: " + contextTitle
                    + "\nError: " + (err != null ? (err.getClass().getSimpleName() + ": " + err.getMessage()) : "Unknown");
            ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
            if (cm != null) {
                cm.setPrimaryClip(ClipData.newPlainText("AmanPrint Error", details));
                showCoolToast(tr("Error details copied! You can paste and share them.", "एरर की जानकारी कॉपी हो गई! अब आप इसे पेस्ट करके भेज सकते हैं।"));
            }
        } catch (Exception ignored) {}
    }

    private void showFriendlyErrorSheet(String titleEn, String titleHi, String friendlyMsg, Throwable err, Runnable retryAction) {
        uiHandler.post(() -> {
            if (isFinishing() || isDestroyed()) return;
            SheetBundle sb = createModernSheet(
                    tr(titleEn, titleHi),
                    tr("Something needs your attention", "कृपया नीचे दी गई जानकारी देखें"), false);

            TextView msgTv = new TextView(this);
            msgTv.setText(friendlyMsg);
            msgTv.setTextSize(14); msgTv.setTypeface(null, Typeface.BOLD);
            msgTv.setTextColor(darkUi ? Color.parseColor("#FCA5A5") : Color.parseColor("#991B1B"));
            msgTv.setBackground(bg(darkUi ? Color.parseColor("#450A0A") : Color.parseColor("#FEF2F2"),
                    Color.parseColor("#F87171"), dp(1), 14));
            msgTv.setPadding(dp(14), dp(12), dp(14), dp(12));
            sb.body.addView(msgTv);

            if (err != null) {
                TextView techTv = new TextView(this);
                String shortTech = err.getClass().getSimpleName() + (err.getMessage() != null ? (": " + err.getMessage()) : "");
                if (shortTech.length() > 180) shortTech = shortTech.substring(0, 180) + "...";
                techTv.setText(tr("Technical detail: ", "तकनीकी जानकारी: ") + shortTech);
                techTv.setTextSize(12);
                techTv.setTextColor(darkUi ? Color.parseColor("#94A3B8") : Color.parseColor("#64748B"));
                techTv.setPadding(dp(4), dp(10), dp(4), dp(4));
                sb.body.addView(techTv);
            }

            sb.footer.setVisibility(View.VISIBLE);
            Button copyBtn = cleanBtn(tr("Copy Error", "एरर कॉपी करें"), "#F1F5F9", "#0F172A", v -> copyErrorDetailsToClipboard(titleEn, err));
            copyBtn.setLayoutParams(new LinearLayout.LayoutParams(0, dp(46), 1f));
            sb.footer.addView(copyBtn);
            gap(sb.footer, 8);
            if (retryAction != null) {
                sb.footer.addView(makeAccentCta(tr("Try Again", "फिर कोशिश करें"), v -> {
                    sb.sheet.dismiss();
                    retryAction.run();
                }));
            } else {
                sb.footer.addView(makeAccentCta(tr("OK", "ठीक है"), v -> sb.sheet.dismiss()));
            }
            sb.sheet.show();
        });
    }

    private void openOnboardingGuideSheet() {
        if (isFinishing() || isDestroyed()) return;
        SheetBundle sb = createModernSheet(
                tr("Welcome to Aman Print!", "Aman Print में आपका स्वागत है!"),
                tr("Print any PDF or photo in 3 simple steps", "3 आसान स्टेप में कोई भी PDF या फ़ोटो प्रिंट करें"), false);

        sb.body.addView(makeModernOptionCard(
                tr("1. Connect Your Printer", "1. अपना प्रिंटर जोड़ें"),
                tr("Open the Printer tab and pick Wi-Fi, Wi-Fi Direct, or USB OTG.", "Printer टैब खोलें और Wi-Fi, Wi-Fi Direct या USB OTG चुनें।"),
                7, "#DBEAFE", "#1D4ED8", v -> {
                    getSharedPreferences("aman_print_prefs", MODE_PRIVATE).edit().putBoolean("onboarding_done", true).apply();
                    sb.sheet.dismiss();
                    switchTab(2);
                }));
        sb.body.addView(makeModernOptionCard(
                tr("2. Open File or Scan", "2. फ़ाइल खोलें या स्कैन करें"),
                tr("Tap 'Open PDF or Photo', AI Smart Scan, or share from WhatsApp.", "'PDF या फ़ोटो खोलें', AI स्कैन दबाएँ या WhatsApp से शेयर करें।"),
                1, "#DCFCE7", "#15803D", v -> {
                    getSharedPreferences("aman_print_prefs", MODE_PRIVATE).edit().putBoolean("onboarding_done", true).apply();
                    sb.sheet.dismiss();
                    switchTab(0);
                }));
        sb.body.addView(makeModernOptionCard(
                tr("3. Preview & Tap PRINT NOW", "3. प्रीव्यू देखें और प्रिंट दबाएँ"),
                tr("Check copies, double-sided (Duplex), or drag photos on paper, then print.", "कॉपी, डुप्लेक्स या कागज़ पर फ़ोटो सेट करके PRINT NOW दबाएँ।"),
                6, "#EDE9FE", "#6D28D9", v -> {
                    getSharedPreferences("aman_print_prefs", MODE_PRIVATE).edit().putBoolean("onboarding_done", true).apply();
                    sb.sheet.dismiss();
                }));

        TextView privNote = new TextView(this);
        privNote.setText(tr("No ads, no account needed. Your documents stay on your phone.",
                "कोई विज्ञापन नहीं, कोई अकाउंट नहीं। आपकी फ़ाइलें आपके फोन में ही सुरक्षित रहती हैं।"));
        privNote.setTextSize(12);
        privNote.setTextColor(darkUi ? Color.parseColor("#94A3B8") : Color.parseColor("#475569"));
        privNote.setPadding(dp(4), dp(6), dp(4), dp(4));
        sb.body.addView(privNote);

        sb.footer.setVisibility(View.VISIBLE);
        sb.footer.addView(makeAccentCta(tr("Get Started", "शुरू करें"), v -> {
            getSharedPreferences("aman_print_prefs", MODE_PRIVATE).edit().putBoolean("onboarding_done", true).apply();
            sb.sheet.dismiss();
        }));
        sb.sheet.setOnDismissListener(d -> getSharedPreferences("aman_print_prefs", MODE_PRIVATE).edit().putBoolean("onboarding_done", true).apply());
        sb.sheet.show();
    }

    private void setupBackPressProtection() {
        getOnBackPressedDispatcher().addCallback(this, new OnBackPressedCallback(true) {
            @Override public void handleOnBackPressed() {
                if (currentTab != 0) {
                    switchTab(0);
                    return;
                }
                long now = System.currentTimeMillis();
                if (now - lastBackPressMs < 2200L) {
                    saveWorkspaceSession();
                    setEnabled(false);
                    finish();
                } else {
                    lastBackPressMs = now;
                    boolean hasDoc = (pdfRen != null || rawBmp != null);
                    showCoolToast(hasDoc
                            ? tr("Press Back again to exit (your document is auto-saved)", "बाहर निकलने के लिए दोबारा बैक दबाएँ (आपकी फ़ाइल सेव है)")
                            : tr("Press Back again to exit", "बाहर निकलने के लिए दोबारा बैक दबाएँ"));
                }
            }
        });
    }

    private String tr(String en, String hi) { return hindiUi ? hi : en; }

    private <T extends TextView> T bindTr(T tv, String en, String hi) {
        tv.setText(tr(en, hi));
        langUpdaters.add(() -> tv.setText(tr(en, hi)));
        return tv;
    }

    @Override protected void onCreate(Bundle savedInstanceState) {
        try { WebView.enableSlowWholeDocumentDraw(); } catch (Throwable ignored) {}
        super.onCreate(savedInstanceState);
        setupCrashRecovery();
        cleanupOldTempCacheFiles();
        SharedPreferences sp = getSharedPreferences("aman_print_prefs", MODE_PRIVATE);
        darkUi = sp.getBoolean("dark_ui", false);
        hindiUi = sp.getBoolean("hindi_ui", false);
        accentTheme = sp.getInt("accent_theme", 0);
        printerIp = sp.getString("last_printer_ip", printerIp);
        printerName = sp.getString("last_printer_name", printerName);
        connMode = sp.getString("last_conn_mode", connMode);

        if (savedInstanceState != null) {
            connMode = savedInstanceState.getString("connMode", connMode);
            printerIp = savedInstanceState.getString("printerIp", printerIp);
            printerName = savedInstanceState.getString("printerName", printerName);
            darkUi = savedInstanceState.getBoolean("darkUi", darkUi);
            hindiUi = savedInstanceState.getBoolean("hindiUi", hindiUi);
        }

        try { PDFBoxResourceLoader.init(getApplicationContext()); } catch (Exception ignored) {}
        buildUi();
        applyAppThemeUi();
        applyLanguageUi();
        animateCardsIn();
        showEmptyHintPreview();
        refreshRecentBar();
        bindToWifiNetwork(false); // Keep 5G/4G internet free; printer sockets route directly via Wi-Fi
        if ("Wi-Fi Direct".equals(connMode)) initDualNetworkCellular();
        startAutoDiscovery();
        autoSmartConnectPrinter();
        uiHandler.postDelayed(this::checkAppUpdateSilently, 2200);

        // Smart Session Restore vs New Incoming Share/View Intent
        Uri incomingUri = extractIntentUri(getIntent());
        boolean hasSavedSess = sp.getBoolean("sess_active", false);
        String savedSessUri = sp.getString("sess_uri", "");
        boolean restoredOk = false;

        if (incomingUri != null && (!hasSavedSess || !incomingUri.toString().equals(savedSessUri))) {
            handleIncomingIntent(getIntent());
        } else if (hasSavedSess) {
            restoredOk = restoreWorkspaceSession();
            if (!restoredOk && incomingUri != null) {
                handleIncomingIntent(getIntent());
            }
        } else if (incomingUri != null) {
            handleIncomingIntent(getIntent());
        }

        setupBackPressProtection();
        if (!sp.getBoolean("onboarding_done", false) && incomingUri == null && !restoredOk) {
            uiHandler.postDelayed(this::openOnboardingGuideSheet, 480);
        }

        if (sp.getBoolean("crashed_last", false)) {
            String recUri = sp.getString("last_uri", "");
            sp.edit().putBoolean("crashed_last", false).apply();
            if (!restoredOk && !recUri.isEmpty() && rawBmp == null && pdfRen == null) {
                new AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Light_Dialog_Alert)
                        .setTitle(tr("Recover Previous File?", "पिछली फ़ाइल वापस लाएँ?"))
                        .setMessage(tr("Aman Print recovered from an unexpected close. Restore your last document?", "ऐप अचानक बंद हो गई थी। क्या पिछला डॉक्यूमेंट वापस खोलें?"))
                        .setPositiveButton(tr("Restore", "वापस खोलें"), (d, w) -> {
                            try { loadUri(Uri.parse(recUri)); } catch (Exception ignored) {}
                        })
                        .setNegativeButton(tr("Ignore", "छोड़ें"), null).show();
            }
        }
    }

    @Override protected void onPause() {
        super.onPause();
        saveWorkspaceSession();
        if (pdfRen == null && rawBmp != null && rawBmp != persistedBmpRef) {
            persistActiveBitmapAsync(rawBmp);
        }
    }

    @Override protected void onStop() {
        super.onStop();
        saveWorkspaceSession();
    }

    @Override protected void onResume() {
        super.onResume();
        if ((pdfRen != null || rawBmp != null) && workspaceBox != null && workspaceBox.getVisibility() != View.VISIBLE) {
            setWorkspaceActive(true);
            applyEditsToPreview();
        }
    }

    @Override protected void onSaveInstanceState(Bundle out) {
        super.onSaveInstanceState(out);
        saveWorkspaceSession();
        out.putString("connMode", connMode);
        out.putString("printerIp", printerIp);
        out.putString("printerName", printerName);
        out.putBoolean("darkUi", darkUi);
        out.putBoolean("hindiUi", hindiUi);
    }

    @Override protected void onNewIntent(Intent intent) {
        super.onNewIntent(intent);
        setIntent(intent);
        handleIncomingIntent(intent);
    }

    private Uri extractIntentUri(Intent intent) {
        if (intent == null) return null;
        String action = intent.getAction();
        Uri sharedUri = null;
        if (Intent.ACTION_SEND.equals(action)) {
            sharedUri = intent.getParcelableExtra(Intent.EXTRA_STREAM);
            if (sharedUri == null && intent.getClipData() != null && intent.getClipData().getItemCount() > 0) {
                sharedUri = intent.getClipData().getItemAt(0).getUri();
            }
        } else if (Intent.ACTION_VIEW.equals(action)) {
            sharedUri = intent.getData();
        }
        return sharedUri;
    }

    private void handleIncomingIntent(Intent intent) {
        Uri sharedUri = extractIntentUri(intent);
        if (sharedUri != null) {
            pickTarget = 0;
            loadUri(sharedUri);
            Toast.makeText(this, tr("File loaded in Aman Print!", "फ़ाइल Aman Print में खुल गई!"), Toast.LENGTH_SHORT).show();
        }
    }

    // =========================================================================
    // V5.1 AUTOMATIC WORKSPACE SESSION SAVE & INSTANT RESTORE
    // Keeps PDF, Photo, Edits, Page Selection, Rotations & Print Settings alive
    // even when switching apps or when Android kills background apps!
    // =========================================================================
    private File getSessionPdfFile() { return new File(getFilesDir(), "session_active.pdf"); }
    private File getSessionImgFile() { return new File(getFilesDir(), "session_active.jpg"); }

    private void persistActivePdfAsync(Uri srcUri) {
        if (srcUri == null) return;
        final Uri uriCopy = srcUri;
        ioEx.execute(() -> {
            synchronized (sessionFileLock) {
                File tmp = new File(getFilesDir(), "session_active.pdf.tmp");
                File dst = getSessionPdfFile();
                try (InputStream is = getContentResolver().openInputStream(uriCopy);
                     FileOutputStream fos = new FileOutputStream(tmp)) {
                    if (is == null) return;
                    byte[] buf = new byte[16384]; int r;
                    while ((r = is.read(buf)) != -1) fos.write(buf, 0, r);
                    fos.flush();
                } catch (Exception e) {
                    try { tmp.delete(); } catch (Exception ignored) {}
                    return;
                }
                if (dst.exists()) dst.delete();
                tmp.renameTo(dst);
                File imgF = getSessionImgFile();
                if (imgF.exists()) imgF.delete();
            }
        });
    }

    private void persistActiveBitmapAsync(Bitmap bmp) {
        if (bmp == null || bmp.isRecycled()) return;
        persistedBmpRef = bmp;
        final Bitmap snap = bmp;
        ioEx.execute(() -> {
            synchronized (sessionFileLock) {
                File tmp = new File(getFilesDir(), "session_active.jpg.tmp");
                File dst = getSessionImgFile();
                try (FileOutputStream fos = new FileOutputStream(tmp)) {
                    if (snap.isRecycled()) return;
                    snap.compress(Bitmap.CompressFormat.JPEG, 94, fos);
                    fos.flush();
                } catch (Exception e) {
                    try { tmp.delete(); } catch (Exception ignored) {}
                    return;
                }
                if (dst.exists()) dst.delete();
                tmp.renameTo(dst);
                File pdfF = getSessionPdfFile();
                if (pdfF.exists()) pdfF.delete();
            }
        });
    }

    private void clearSavedWorkspaceSession() {
        activeSessionKind = 0;
        activeSessionLabel = "";
        persistedBmpRef = null;
        getSharedPreferences("aman_print_prefs", MODE_PRIVATE).edit()
                .putBoolean("sess_active", false)
                .remove("sess_uri")
                .remove("sess_label")
                .apply();
        ioEx.execute(() -> {
            synchronized (sessionFileLock) {
                try { getSessionPdfFile().delete(); } catch (Exception ignored) {}
                try { getSessionImgFile().delete(); } catch (Exception ignored) {}
            }
        });
    }

    private void saveWorkspaceSession() {
        try {
            SharedPreferences.Editor ed = getSharedPreferences("aman_print_prefs", MODE_PRIVATE).edit();
            boolean hasDoc = (pdfRen != null || rawBmp != null);
            ed.putBoolean("sess_active", hasDoc);
            if (!hasDoc) {
                ed.apply();
                return;
            }
            int kind = (pdfRen != null) ? 1 : 2;
            activeSessionKind = kind;
            ed.putInt("sess_kind", kind);
            ed.putString("sess_uri", lastLoadedUriStr != null ? lastLoadedUriStr : "");
            ed.putString("sess_label", activeSessionLabel != null ? activeSessionLabel : (pageTxt != null ? pageTxt.getText().toString() : ""));
            ed.putInt("sess_doc_kind", currentDocKind);
            ed.putInt("sess_tab", currentTab);
            ed.putInt("sess_cur_page", curPage);

            // Serialize PDF page order, selection & per-page rotations
            StringBuilder ordSb = new StringBuilder();
            for (int i = 0; i < pageOrder.size(); i++) {
                if (i > 0) ordSb.append(",");
                ordSb.append(pageOrder.get(i));
            }
            StringBuilder selSb = new StringBuilder();
            int si = 0;
            for (int p : selectedPages) {
                if (si++ > 0) selSb.append(",");
                selSb.append(p);
            }
            StringBuilder rotSb = new StringBuilder();
            int ri = 0;
            for (Map.Entry<Integer, Integer> entry : pageRotations.entrySet()) {
                if (entry.getValue() == null || entry.getValue() == 0) continue;
                if (ri++ > 0) rotSb.append(",");
                rotSb.append(entry.getKey()).append(":").append(entry.getValue());
            }
            ed.putString("sess_page_order", ordSb.toString());
            ed.putString("sess_sel_pages", selSb.toString());
            ed.putString("sess_page_rots", rotSb.toString());
            ed.putString("sess_page_range", pageRangeEdit != null ? pageRangeEdit.getText().toString() : "");
            ed.putString("sess_auto_range", autoRangeText != null ? autoRangeText : "");

            // Print Setup state
            ed.putInt("sess_colorMode", colorMode);
            ed.putInt("sess_presetMode", presetMode);
            ed.putInt("sess_copyCount", copyCount);
            ed.putInt("sess_orientMode", orientationMode);
            ed.putBoolean("sess_inkSaver", inkSaverOn);
            ed.putBoolean("sess_collate", collateCopies);
            ed.putBoolean("sess_rev", revCheck != null && revCheck.isChecked());
            ed.putInt("sess_sizeIdx", sizeSp != null ? sizeSp.getSelectedItemPosition() : 0);
            ed.putInt("sess_qualIdx", qualSp != null ? qualSp.getSelectedItemPosition() : 0);
            ed.putInt("sess_scaleIdx", scaleSp != null ? scaleSp.getSelectedItemPosition() : 0);
            ed.putInt("sess_marginIdx", marginSp != null ? marginSp.getSelectedItemPosition() : 0);
            ed.putInt("sess_duplexIdx", duplexSp != null ? duplexSp.getSelectedItemPosition() : 0);
            ed.putInt("sess_multiIdx", multiSp != null ? multiSp.getSelectedItemPosition() : 0);

            // Studio Edits state
            ed.putInt("sess_editBright", editBright);
            ed.putInt("sess_editContrast", editContrast);
            ed.putInt("sess_editSat", editSat);
            ed.putInt("sess_editWarmth", editWarmth);
            ed.putInt("sess_bgClean", bgCleanMode);
            ed.putInt("sess_rotDeg", rotationDeg);
            ed.putInt("sess_bgTol", bgTol);
            ed.putBoolean("sess_shadowFix", shadowFixOn);
            ed.putString("sess_watermark", watermarkText != null ? watermarkText : "");
            ed.putString("sess_headerFooter", headerFooterText != null ? headerFooterText : "");
            ed.putBoolean("sess_pageNum", pageNumEnabled);
            ed.putBoolean("sess_maskId", maskIdDigits);
            ed.apply();
        } catch (Exception ignored) {}
    }

    private void syncAllControlsFromState(int sizeIdx, int qualIdx, int scaleIdx, int marginIdx, int duplexIdx, int multiIdx,
                                          boolean revChecked, String pageRangeStr) {
        isRestoringState = true;
        try {
            if (copyValTxt != null) copyValTxt.setText(String.valueOf(copyCount));
            if (pageRangeEdit != null) pageRangeEdit.setText(pageRangeStr != null ? pageRangeStr : "");
            if (inkSaverCheck != null) inkSaverCheck.setChecked(inkSaverOn);
            if (collateCheck != null) collateCheck.setChecked(collateCopies);
            if (revCheck != null) revCheck.setChecked(revChecked);
            if (sizeSp != null && sizeIdx >= 0 && sizeIdx < sizeSp.getCount()) sizeSp.setSelection(sizeIdx, false);
            if (qualSp != null && qualIdx >= 0 && qualIdx < qualSp.getCount()) qualSp.setSelection(qualIdx, false);
            if (scaleSp != null && scaleIdx >= 0 && scaleIdx < scaleSp.getCount()) scaleSp.setSelection(scaleIdx, false);
            if (marginSp != null && marginIdx >= 0 && marginIdx < marginSp.getCount()) marginSp.setSelection(marginIdx, false);
            if (duplexSp != null && duplexIdx >= 0 && duplexIdx < duplexSp.getCount()) duplexSp.setSelection(duplexIdx, false);
            if (multiSp != null && multiIdx >= 0 && multiIdx < multiSp.getCount()) multiSp.setSelection(multiIdx, false);
            if (sbBright != null) sbBright.setProgress(Math.max(0, Math.min(200, editBright + 100)));
            if (sbContrast != null) sbContrast.setProgress(Math.max(0, Math.min(150, editContrast - 50)));
            if (sbSat != null) sbSat.setProgress(Math.max(0, Math.min(200, editSat)));
            if (sbWarmth != null) sbWarmth.setProgress(Math.max(0, Math.min(100, editWarmth + 50)));
            if (sbBgTol != null) sbBgTol.setProgress(Math.max(0, Math.min(180, bgTol - 20)));
            refreshPresetUi();
            refreshColorUi();
            refreshOrientUi();
            refreshBgBtnsUi();
        } finally {
            isRestoringState = false;
        }
    }

    private boolean restoreWorkspaceSession() {
        SharedPreferences sp = getSharedPreferences("aman_print_prefs", MODE_PRIVATE);
        if (!sp.getBoolean("sess_active", false)) return false;
        int kind = sp.getInt("sess_kind", 0);
        String savedUri = sp.getString("sess_uri", "");
        String savedLabel = sp.getString("sess_label", "");
        int savedDocKind = sp.getInt("sess_doc_kind", kind == 1 ? 1 : 2);
        int savedCurPage = sp.getInt("sess_cur_page", 0);

        // Restore all print & studio state BEFORE rendering!
        colorMode = sp.getInt("sess_colorMode", 0);
        presetMode = sp.getInt("sess_presetMode", 0);
        copyCount = Math.max(1, sp.getInt("sess_copyCount", 1));
        orientationMode = sp.getInt("sess_orientMode", 0);
        inkSaverOn = sp.getBoolean("sess_inkSaver", false);
        collateCopies = sp.getBoolean("sess_collate", true);
        boolean savedRev = sp.getBoolean("sess_rev", false);
        int savedSize = sp.getInt("sess_sizeIdx", 0);
        int savedQual = sp.getInt("sess_qualIdx", 0);
        int savedScale = sp.getInt("sess_scaleIdx", 0);
        int savedMargin = sp.getInt("sess_marginIdx", 0);
        int savedDuplex = sp.getInt("sess_duplexIdx", 0);
        int savedMulti = sp.getInt("sess_multiIdx", 0);

        editBright = sp.getInt("sess_editBright", 0);
        editContrast = sp.getInt("sess_editContrast", 100);
        editSat = sp.getInt("sess_editSat", 100);
        editWarmth = sp.getInt("sess_editWarmth", 0);
        bgCleanMode = sp.getInt("sess_bgClean", 0);
        rotationDeg = sp.getInt("sess_rotDeg", 0);
        bgTol = sp.getInt("sess_bgTol", 92);
        shadowFixOn = sp.getBoolean("sess_shadowFix", false);
        watermarkText = sp.getString("sess_watermark", "");
        headerFooterText = sp.getString("sess_headerFooter", "");
        pageNumEnabled = sp.getBoolean("sess_pageNum", false);
        maskIdDigits = sp.getBoolean("sess_maskId", false);
        String savedRange = sp.getString("sess_page_range", "");
        String savedAutoRange = sp.getString("sess_auto_range", "");
        autoRangeText = savedAutoRange.isEmpty() ? null : savedAutoRange;

        syncAllControlsFromState(savedSize, savedQual, savedScale, savedMargin, savedDuplex, savedMulti, savedRev, savedRange);

        if (kind == 1) {
            try {
                ParcelFileDescriptor fd = null;
                File localPdf = getSessionPdfFile();
                if (localPdf.exists() && localPdf.length() > 0) {
                    fd = ParcelFileDescriptor.open(localPdf, ParcelFileDescriptor.MODE_READ_ONLY);
                } else if (!savedUri.isEmpty()) {
                    fd = getContentResolver().openFileDescriptor(Uri.parse(savedUri), "r");
                }
                if (fd == null) return false;
                closePdf();
                synchronized (pdfLock) {
                    pdfFd = fd;
                    pdfRen = new PdfRenderer(pdfFd);
                    totalPages = pdfRen.getPageCount();
                }
                if (totalPages <= 0) { closePdf(); return false; }

                lastLoadedUriStr = savedUri;
                activeSessionKind = 1;
                activeSessionLabel = savedLabel;

                // Restore page order
                pageOrder.clear();
                String ordRaw = sp.getString("sess_page_order", "");
                if (!ordRaw.isEmpty()) {
                    for (String tok : ordRaw.split(",")) {
                        try {
                            int p = Integer.parseInt(tok.trim());
                            if (p >= 0 && p < totalPages) pageOrder.add(p);
                        } catch (Exception ignored) {}
                    }
                }
                if (pageOrder.isEmpty()) for (int i = 0; i < totalPages; i++) pageOrder.add(i);

                // Restore selected pages
                selectedPages.clear();
                String selRaw = sp.getString("sess_sel_pages", "");
                if (!selRaw.isEmpty()) {
                    for (String tok : selRaw.split(",")) {
                        try {
                            int p = Integer.parseInt(tok.trim());
                            if (p >= 0 && p < totalPages) selectedPages.add(p);
                        } catch (Exception ignored) {}
                    }
                }
                if (selectedPages.isEmpty()) selectedPages.addAll(pageOrder);

                // Restore per-page rotations
                pageRotations.clear();
                String rotRaw = sp.getString("sess_page_rots", "");
                if (!rotRaw.isEmpty()) {
                    for (String tok : rotRaw.split(",")) {
                        String[] kv = tok.split(":");
                        if (kv.length == 2) {
                            try {
                                int k = Integer.parseInt(kv[0].trim());
                                int v = Integer.parseInt(kv[1].trim());
                                if (k >= 0 && k < totalPages && v != 0) pageRotations.put(k, v);
                            } catch (Exception ignored) {}
                        }
                    }
                }

                // Restore range text again after closePdf() cleared autoRangeText
                autoRangeText = savedAutoRange.isEmpty() ? null : savedAutoRange;
                if (pageRangeEdit != null) pageRangeEdit.setText(savedRange);

                int targetPg = Math.max(0, Math.min(totalPages - 1, savedCurPage));
                allPagesBtn.setVisibility(View.VISIBLE);
                allPagesBtn.setText("Pages (" + pageOrder.size() + ")");
                clearDocBtn.setVisibility(View.VISIBLE);
                zoomPreviewBtn.setVisibility(View.VISIBLE);
                showPdfPage(targetPg);
                buildPdfThumbnails();
                updateEstBadge();
                setWorkspaceActive(true);
                updateCtaPulse(true);
                updateSmartAutoBar(1);
                refreshQuickSummaryChips();
                return true;
            } catch (Exception e) {
                closePdf();
                return false;
            }
        } else if (kind == 2) {
            try {
                Bitmap b = null;
                File localImg = getSessionImgFile();
                if (localImg.exists() && localImg.length() > 0) {
                    b = BitmapFactory.decodeFile(localImg.getAbsolutePath());
                }
                if (b == null && !savedUri.isEmpty()) {
                    b = decodeSampledBitmap(Uri.parse(savedUri), 2400);
                }
                if (b == null) return false;
                closePdf();
                totalPages = 1;
                rawBmp = b;
                persistedBmpRef = b;
                previewBaseOf = null;
                lastLoadedUriStr = savedUri;
                activeSessionKind = 2;
                activeSessionLabel = savedLabel.isEmpty() ? tr("Restored Document", "डॉक्यूमेंट तैयार") : savedLabel;
                applyEditsToPreview();
                setWorkspaceActive(true);
                if (pageTxt != null) pageTxt.setText(activeSessionLabel);
                if (clearDocBtn != null) clearDocBtn.setVisibility(View.VISIBLE);
                if (zoomPreviewBtn != null) zoomPreviewBtn.setVisibility(View.VISIBLE);
                updateEstBadge();
                updateCtaPulse(true);
                updateSmartAutoBar(savedDocKind > 0 ? savedDocKind : 2);
                refreshQuickSummaryChips();
                return true;
            } catch (Exception e) {
                return false;
            }
        }
        return false;
    }

    @Override protected void onDestroy() {
        super.onDestroy();
        cancelPrintRequested = true;
        uiHandler.removeCallbacks(hideToastRunnable);
        if (ctaGlowAnim != null) ctaGlowAnim.cancel();
        pdfEx.shutdownNow();
        thumbEx.shutdownNow();
        previewEx.shutdownNow();
        ioEx.shutdownNow();
        releaseDualNetworkCellular();
        bindToWifiNetwork(false);
        stopAutoDiscovery();
        closePdf();
    }

    private Network findWifiNetwork() {
        try {
            ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cm == null) return null;
            for (Network net : cm.getAllNetworks()) {
                NetworkCapabilities caps = cm.getNetworkCapabilities(net);
                if (caps != null && caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) return net;
            }
        } catch (Exception ignored) {}
        return null;
    }

    // Keeps 4G/5G Mobile Data awake alongside Wi-Fi Direct (192.168.223.1) so online & print work together!
    private void initDualNetworkCellular() {
        try {
            ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cm == null || cellularNetCallback != null) return;
            NetworkRequest req = new NetworkRequest.Builder()
                    .addTransportType(NetworkCapabilities.TRANSPORT_CELLULAR)
                    .addCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                    .build();
            cellularNetCallback = new ConnectivityManager.NetworkCallback() {
                @Override public void onAvailable(Network network) { activeCellularNetwork = network; }
                @Override public void onLost(Network network) {
                    if (network != null && network.equals(activeCellularNetwork)) activeCellularNetwork = null;
                }
            };
            cm.requestNetwork(req, cellularNetCallback);
        } catch (Exception ignored) {}
    }

    private void releaseDualNetworkCellular() {
        try {
            ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cm != null && cellularNetCallback != null) {
                cm.unregisterNetworkCallback(cellularNetCallback);
            }
        } catch (Exception ignored) {}
        cellularNetCallback = null;
        activeCellularNetwork = null;
    }

    private Network findInternetNetwork() {
        try {
            ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cm == null) return activeCellularNetwork;
            for (Network net : cm.getAllNetworks()) {
                NetworkCapabilities caps = cm.getNetworkCapabilities(net);
                if (caps != null && caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                        && caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_VALIDATED)) {
                    return net;
                }
            }
            if (activeCellularNetwork != null) return activeCellularNetwork;
            for (Network net : cm.getAllNetworks()) {
                NetworkCapabilities caps = cm.getNetworkCapabilities(net);
                if (caps != null && caps.hasCapability(NetworkCapabilities.NET_CAPABILITY_INTERNET)
                        && !caps.hasTransport(NetworkCapabilities.TRANSPORT_WIFI)) {
                    return net;
                }
            }
        } catch (Exception ignored) {}
        return activeCellularNetwork;
    }

    private boolean hasActiveInternet() {
        return findInternetNetwork() != null;
    }

    private void showOfflineInternetNotice(String featureName) {
        new AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Light_Dialog_Alert)
                .setTitle(tr("Internet Required for " + featureName, featureName + " के लिए इंटरनेट ज़रूरी है"))
                .setMessage(tr(
                        "You are currently offline (Wi-Fi Direct has no internet).\n\n"
                                + "• Turn ON 4G/5G Mobile Data to use " + featureName + " while staying connected to Wi-Fi Direct.\n"
                                + "• All Print, Scan, PDF, ID Card, Passport, QR & AI tools continue working 100% offline!",
                        "अभी इंटरनेट बंद है (Wi-Fi Direct में इंटरनेट नहीं होता)।\n\n"
                                + "• Wi-Fi Direct जुड़े रहते हुए " + featureName + " चलाने के लिए 4G/5G मोबाइल डेटा ON करें।\n"
                                + "• बाकी सभी Print, Scan, PDF, ID Card, Passport, QR और AI टूल्स बिना इंटरनेट के चलते रहेंगे!"))
                .setPositiveButton("OK", null).show();
    }

    // Used temporarily for HP EWS/WebScan WebView only; unbinds on dismiss so 5G/4G internet stays active
    private void bindToWifiNetwork(boolean enable) {
        try {
            ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cm == null) return;
            if (!enable) {
                cm.bindProcessToNetwork(null);
                return;
            }
            Network wifi = findWifiNetwork();
            if (wifi != null) cm.bindProcessToNetwork(wifi);
        } catch (Exception ignored) {}
    }

    private void bindToInternetNetwork() {
        try {
            ConnectivityManager cm = (ConnectivityManager) getSystemService(Context.CONNECTIVITY_SERVICE);
            if (cm == null) return;
            Network net = findInternetNetwork();
            cm.bindProcessToNetwork(net);
        } catch (Exception ignored) {}
    }

    // Trust self-signed HTTPS certificate of local HP Smart Tank 589 printer (192.168.x.x)
    private SSLSocketFactory getLocalPrinterSslFactory() {
        try {
            TrustManager[] tm = new TrustManager[]{new X509TrustManager() {
                @Override public void checkClientTrusted(X509Certificate[] c, String a) {}
                @Override public void checkServerTrusted(X509Certificate[] c, String a) {}
                @Override public X509Certificate[] getAcceptedIssuers() { return new X509Certificate[0]; }
            }};
            SSLContext sc = SSLContext.getInstance("TLS");
            sc.init(null, tm, new SecureRandom());
            return sc.getSocketFactory();
        } catch (Exception e) {
            return null;
        }
    }

    private boolean isLocalPrinterHost(String host) {
        if (host == null) return false;
        String h = host.toLowerCase(Locale.US).trim();
        return h.startsWith("192.168.") || h.startsWith("10.") || h.equals("127.0.0.1")
                || h.equals("localhost") || h.endsWith(".local")
                || h.matches("^172\\.(1[6-9]|2[0-9]|3[0-1])\\..*");
    }

    // Routes local printer requests over Wi-Fi socket directly WITHOUT blocking 5G mobile data
    private HttpURLConnection openPrinterHttp(String urlStr, String method, int connectMs, int readMs) throws IOException {
        URL url = new URL(urlStr);
        Network wifi = findWifiNetwork();
        HttpURLConnection conn = (HttpURLConnection) (wifi != null ? wifi.openConnection(url) : url.openConnection());
        if (conn instanceof HttpsURLConnection && isLocalPrinterHost(url.getHost())) {
            HttpsURLConnection https = (HttpsURLConnection) conn;
            SSLSocketFactory sf = getLocalPrinterSslFactory();
            if (sf != null) https.setSSLSocketFactory(sf);
            https.setHostnameVerifier((h, s) -> isLocalPrinterHost(h));
        }
        conn.setInstanceFollowRedirects(false);
        conn.setConnectTimeout(connectMs);
        conn.setReadTimeout(readMs);
        conn.setRequestMethod(method);
        return conn;
    }

    // Routes online features (Web Print, URL Download, GitHub Updater) over validated internet (5G/4G or Wi-Fi)
    private HttpURLConnection openInternetHttp(String urlStr, String method, int connectMs, int readMs) throws IOException {
        URL url = new URL(urlStr);
        Network net = findInternetNetwork();
        HttpURLConnection conn = (HttpURLConnection) (net != null ? net.openConnection(url) : url.openConnection());
        conn.setInstanceFollowRedirects(true);
        conn.setConnectTimeout(connectMs);
        conn.setReadTimeout(readMs);
        conn.setRequestMethod(method);
        conn.setRequestProperty("User-Agent", "AmanPrint/2.0 (Android)");
        return conn;
    }

    private SecretKey getOrCreatePinKey() throws Exception {
        KeyStore ks = KeyStore.getInstance("AndroidKeyStore");
        ks.load(null);
        if (ks.containsAlias("AmanPrintPinKey")) {
            return (SecretKey) ks.getKey("AmanPrintPinKey", null);
        }
        KeyGenerator kg = KeyGenerator.getInstance(KeyProperties.KEY_ALGORITHM_AES, "AndroidKeyStore");
        kg.init(new KeyGenParameterSpec.Builder("AmanPrintPinKey",
                KeyProperties.PURPOSE_ENCRYPT | KeyProperties.PURPOSE_DECRYPT)
                .setBlockModes(KeyProperties.BLOCK_MODE_GCM)
                .setEncryptionPaddings(KeyProperties.ENCRYPTION_PADDING_NONE)
                .setKeySize(256)
                .build());
        return kg.generateKey();
    }

    private String getSavedPin() {
        SharedPreferences sp = getSharedPreferences("aman_print_prefs", MODE_PRIVATE);
        String enc = sp.getString("printer_pin_enc", "");
        String ivStr = sp.getString("printer_pin_iv", "");
        if (!enc.isEmpty() && !ivStr.isEmpty() && Build.VERSION.SDK_INT >= 23) {
            try {
                Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
                cipher.init(Cipher.DECRYPT_MODE, getOrCreatePinKey(), new GCMParameterSpec(128, Base64.decode(ivStr, Base64.NO_WRAP)));
                return new String(cipher.doFinal(Base64.decode(enc, Base64.NO_WRAP)), StandardCharsets.UTF_8);
            } catch (Exception ignored) {}
        }
        String legacy = sp.getString("printer_pin", "");
        if (!legacy.isEmpty()) {
            savePrinterPin(legacy);
            sp.edit().remove("printer_pin").apply();
        }
        return legacy;
    }

    private void savePrinterPin(String pin) {
        SharedPreferences sp = getSharedPreferences("aman_print_prefs", MODE_PRIVATE);
        String clean = (pin == null) ? "" : pin.trim();
        if (clean.isEmpty()) {
            sp.edit().remove("printer_pin_enc").remove("printer_pin_iv").remove("printer_pin").apply();
            return;
        }
        if (Build.VERSION.SDK_INT >= 23) {
            try {
                Cipher cipher = Cipher.getInstance("AES/GCM/NoPadding");
                cipher.init(Cipher.ENCRYPT_MODE, getOrCreatePinKey());
                byte[] ct = cipher.doFinal(clean.getBytes(StandardCharsets.UTF_8));
                sp.edit().putString("printer_pin_enc", Base64.encodeToString(ct, Base64.NO_WRAP))
                        .putString("printer_pin_iv", Base64.encodeToString(cipher.getIV(), Base64.NO_WRAP))
                        .remove("printer_pin").apply();
                return;
            } catch (Exception ignored) {}
        }
        sp.edit().putString("printer_pin", clean).apply();
    }

    private Bitmap decodeSampledBitmap(Uri uri, int maxSide) throws IOException {
        BitmapFactory.Options opts = new BitmapFactory.Options();
        opts.inJustDecodeBounds = true;
        try (InputStream is = getContentResolver().openInputStream(uri)) {
            BitmapFactory.decodeStream(is, null, opts);
        }
        int sample = 1;
        int longest = Math.max(opts.outWidth, opts.outHeight);
        while (longest / sample > maxSide * 2) sample *= 2;
        BitmapFactory.Options decOpts = new BitmapFactory.Options();
        decOpts.inSampleSize = sample;
        decOpts.inPreferredConfig = Bitmap.Config.ARGB_8888;
        Bitmap decoded;
        try (InputStream is = getContentResolver().openInputStream(uri)) {
            decoded = BitmapFactory.decodeStream(is, null, decOpts);
        }
        if (decoded == null) return null;
        // Phone photos store rotation in EXIF; without this they print sideways.
        Matrix fix = exifFixMatrix(uri);
        if (fix != null) {
            try {
                return Bitmap.createBitmap(decoded, 0, 0, decoded.getWidth(), decoded.getHeight(), fix, true);
            } catch (OutOfMemoryError oom) {
                return decoded;
            }
        }
        return decoded;
    }

    private Matrix exifFixMatrix(Uri uri) {
        try (InputStream is = getContentResolver().openInputStream(uri)) {
            if (is == null) return null;
            android.media.ExifInterface exif = new android.media.ExifInterface(is);
            int o = exif.getAttributeInt(android.media.ExifInterface.TAG_ORIENTATION, android.media.ExifInterface.ORIENTATION_NORMAL);
            Matrix m = new Matrix();
            switch (o) {
                case android.media.ExifInterface.ORIENTATION_FLIP_HORIZONTAL: m.setScale(-1, 1); break;
                case android.media.ExifInterface.ORIENTATION_ROTATE_180: m.setRotate(180); break;
                case android.media.ExifInterface.ORIENTATION_FLIP_VERTICAL: m.setRotate(180); m.postScale(-1, 1); break;
                case android.media.ExifInterface.ORIENTATION_TRANSPOSE: m.setRotate(90); m.postScale(-1, 1); break;
                case android.media.ExifInterface.ORIENTATION_ROTATE_90: m.setRotate(90); break;
                case android.media.ExifInterface.ORIENTATION_TRANSVERSE: m.setRotate(-90); m.postScale(-1, 1); break;
                case android.media.ExifInterface.ORIENTATION_ROTATE_270: m.setRotate(-90); break;
                default: return null;
            }
            return m;
        } catch (Exception e) {
            return null;
        }
    }

    private String getDriverProfile() {
        return getSharedPreferences("aman_print_prefs", MODE_PRIVATE).getString("driver_formats", "");
    }

    private void saveDriverProfile(String formats) {
        getSharedPreferences("aman_print_prefs", MODE_PRIVATE).edit().putString("driver_formats", formats).apply();
    }

    private String detectHpDriverProfile(String ip) {
        try {
            ByteArrayOutputStream ipp = new ByteArrayOutputStream();
            ipp.write(new byte[]{0x01, 0x01, 0x00, 0x0B, 0x00, 0x00, 0x00, 0x01, 0x01}); // Get-Printer-Attributes
            ippAttr(ipp, 0x47, "attributes-charset", "utf-8".getBytes(StandardCharsets.UTF_8));
            ippAttr(ipp, 0x48, "attributes-natural-language", "en".getBytes(StandardCharsets.US_ASCII));
            ippAttr(ipp, 0x45, "printer-uri", ("ipp://" + ip + ":631/ipp/print").getBytes(StandardCharsets.UTF_8));
            ippAttr(ipp, 0x44, "requested-attributes", "document-format-supported".getBytes(StandardCharsets.US_ASCII));
            ipp.write(0x03);
            byte[] req = ipp.toByteArray();

            String[] urls = {"http://" + ip + ":631/ipp/print", "https://" + ip + ":631/ipp/print"};
            for (String u : urls) {
                try {
                    HttpURLConnection c = openPrinterHttp(u, "POST", 4500, 8000);
                    c.setDoOutput(true);
                    c.setRequestProperty("Content-Type", "application/ipp");
                    try (OutputStream os = c.getOutputStream()) { os.write(req); }
                    if (c.getResponseCode() == 200) {
                        ByteArrayOutputStream baos = new ByteArrayOutputStream();
                        try (InputStream is = c.getInputStream()) {
                            byte[] buf = new byte[4096]; int r;
                            while ((r = is.read(buf)) != -1) baos.write(buf, 0, r);
                        }
                        String ascii = new String(baos.toByteArray(), StandardCharsets.ISO_8859_1);
                        List<String> fmts = new ArrayList<>();
                        if (ascii.contains("application/pdf")) fmts.add("application/pdf");
                        if (ascii.contains("image/pwg-raster")) fmts.add("image/pwg-raster");
                        if (ascii.contains("image/jpeg")) fmts.add("image/jpeg");
                        if (ascii.contains("image/urf")) fmts.add("image/urf");
                        if (!fmts.isEmpty()) {
                            String joined = TextUtils.join(",", fmts);
                            saveDriverProfile(joined);
                            return joined;
                        }
                    }
                } catch (Exception ignored) {}
            }
        } catch (Exception ignored) {}
        return getDriverProfile();
    }

    private void enableDialogKeyboard(AlertDialog dlg) {
        if (dlg != null && dlg.getWindow() != null) {
            dlg.getWindow().clearFlags(WindowManager.LayoutParams.FLAG_NOT_FOCUSABLE | WindowManager.LayoutParams.FLAG_ALT_FOCUSABLE_IM);
            dlg.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_STATE_VISIBLE | WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        }
    }

    private void autoFillWebPin(WebView wv, String pin, boolean autoSubmit) {
        if (wv == null || pin == null || pin.trim().isEmpty()) return;
        String safePin = pin.trim().replace("\\", "").replace("'", "").replace("\"", "");
        String js = "(function(){"
                + "var p='" + safePin + "';"
                + "var inputs=document.querySelectorAll('input[type=password],input[type=text],input[type=tel],input[type=number],input:not([type])');"
                + "var filled=false;"
                + "for(var i=0;i<inputs.length;i++){"
                + "  var el=inputs[i];"
                + "  if(el.offsetParent!==null && !el.disabled && !el.readOnly){"
                + "    el.focus(); el.value=p;"
                + "    el.dispatchEvent(new Event('input',{bubbles:true}));"
                + "    el.dispatchEvent(new Event('change',{bubbles:true}));"
                + "    filled=true; break;"
                + "  }"
                + "}"
                + (autoSubmit ? "if(filled){setTimeout(function(){var btns=document.querySelectorAll('button,input[type=submit]');for(var j=0;j<btns.length;j++){var t=(btns[j].innerText||btns[j].value||'').toLowerCase();if(t.indexOf('submit')>=0||t.indexOf('sign')>=0||t.indexOf('ok')>=0||t.indexOf('login')>=0){btns[j].click();break;}}},300);}" : "")
                + "})();";
        wv.evaluateJavascript(js, null);
    }

    private int dp(float v) { return Math.round(v * getResources().getDisplayMetrics().density); }
    private GradientDrawable bg(int fill, int stroke, int sw, float r) {
        GradientDrawable g = new GradientDrawable(); g.setColor(fill);
        if (sw > 0) g.setStroke(sw, stroke); g.setCornerRadius(dp(r)); return g;
    }
    private GradientDrawable grad(int c1, int c2, float r) {
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{c1, c2});
        g.setCornerRadius(dp(r)); return g;
    }
    private Drawable makeRippleBg(int fill, int stroke, int sw, float r, int rippleColor) {
        GradientDrawable content = bg(fill, stroke, sw, r);
        return new RippleDrawable(ColorStateList.valueOf(rippleColor), content, content);
    }

    private void bounce(View v) {
        v.setOnTouchListener((view, e) -> {
            if (e.getAction() == MotionEvent.ACTION_DOWN) {
                view.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
                view.animate().scaleX(0.94f).scaleY(0.94f).setDuration(75).start();
            } else if (e.getAction() == MotionEvent.ACTION_UP || e.getAction() == MotionEvent.ACTION_CANCEL) {
                view.animate().scaleX(1f).scaleY(1f).setDuration(240)
                        .setInterpolator(new OvershootInterpolator(2.4f)).start();
            }
            return false;
        });
    }

    private final Runnable hideToastRunnable = () -> {
        if (toastPillBox != null) {
            toastPillBox.animate().alpha(0f).translationY(-dp(64)).setDuration(220)
                    .withEndAction(() -> toastPillBox.setVisibility(View.GONE)).start();
        }
    };

    private void showCoolToast(String msg) {
        uiHandler.post(() -> {
            if (toastPillBox == null || toastPillTxt == null) {
                Toast.makeText(this, msg, Toast.LENGTH_SHORT).show();
                return;
            }
            uiHandler.removeCallbacks(hideToastRunnable);
            toastPillTxt.setText(msg);
            toastPillBox.setVisibility(View.VISIBLE);
            toastPillBox.setAlpha(0f);
            toastPillBox.setTranslationY(-dp(48));
            toastPillBox.animate().alpha(1f).translationY(0f).setDuration(260)
                    .setInterpolator(new OvershootInterpolator(1.5f)).start();
            uiHandler.postDelayed(hideToastRunnable, 2500);
        });
    }

    private void animateCardsIn() {
        for (int i = 0; i < themedCards.size(); i++) {
            View card = themedCards.get(i);
            card.setAlpha(0f);
            card.setTranslationY(dp(22));
            card.animate().alpha(1f).translationY(0f)
                    .setStartDelay(i * 45L).setDuration(300)
                    .setInterpolator(new DecelerateInterpolator(1.8f)).start();
        }
    }

    private void startStatusDotPulse(View dot) {
        if (dot == null) return;
        ObjectAnimator pulse = ObjectAnimator.ofFloat(dot, View.ALPHA, 1f, 0.25f, 1f);
        pulse.setDuration(1400);
        pulse.setRepeatCount(ValueAnimator.INFINITE);
        pulse.start();
    }
    private void closePdf() {
        pageToken++; thumbToken++; previewToken++;
        synchronized (pdfLock) {
            try { if (pdfRen != null) { pdfRen.close(); pdfRen = null; } if (pdfFd != null) { pdfFd.close(); pdfFd = null; } } catch (Exception ignored) {}
        }
        pdfThumbs.clear(); pageOrder.clear(); pageRotations.clear(); selectedPages.clear();
        pageClipboard.clear(); autoRangeText = null;
        if (thumbStripBox != null) thumbStripBox.removeAllViews();
        if (allPagesBtn != null) allPagesBtn.setVisibility(View.GONE);
    }

    private void setWorkspaceActive(boolean hasDoc) {
        if (emptyDashBox != null) emptyDashBox.setVisibility(hasDoc ? View.GONE : View.VISIBLE);
        if (workspaceBox != null) {
            boolean wasHidden = (workspaceBox.getVisibility() != View.VISIBLE);
            workspaceBox.setVisibility(hasDoc ? View.VISIBLE : View.GONE);
            if (hasDoc && wasHidden) {
                workspaceBox.setAlpha(0f); workspaceBox.setTranslationY(dp(18));
                workspaceBox.animate().alpha(1f).translationY(0f).setDuration(280)
                        .setInterpolator(new DecelerateInterpolator(1.7f)).start();
            }
        }
        if (stickyBar != null) {
            boolean wasGone = (stickyBar.getVisibility() != View.VISIBLE);
            stickyBar.setVisibility(hasDoc ? View.VISIBLE : View.GONE);
            if (hasDoc && wasGone) {
                stickyBar.setAlpha(0f); stickyBar.setTranslationY(dp(36));
                stickyBar.animate().alpha(1f).translationY(0f).setDuration(260)
                        .setInterpolator(new DecelerateInterpolator(1.6f)).start();
            }
        }
        refreshQuickSummaryChips();
    }

    private void clearWorkspaceForNewPrint() {
        closePdf();
        previewToken++;
        rawBmp = null; idFront = null; idBack = null; lastIdSourceBmp = null; lastLoadedUriStr = "";
        totalPages = 0; curPage = 0; copyCount = 1; maskIdDigits = false; currentDocKind = 0;
        if (copyValTxt != null) copyValTxt.setText("1");
        if (pageRangeEdit != null) pageRangeEdit.setText("");
        if (idToolsRow1 != null) idToolsRow1.setVisibility(View.GONE);
        if (idToolsRow2 != null) idToolsRow2.setVisibility(View.GONE);
        if (clearDocBtn != null) clearDocBtn.setVisibility(View.GONE);
        if (zoomPreviewBtn != null) zoomPreviewBtn.setVisibility(View.GONE);
        if (smartAutoCard != null) smartAutoCard.setVisibility(View.GONE);
        resetEditsOnly();
        showEmptyHintPreview();
        setWorkspaceActive(false);
        if (pageTxt != null) pageTxt.setText(tr("Tap below to open a file or scan", "फ़ाइल चुनने या स्कैन करने के लिए टैप करें"));
        updateEstBadge();
        updateCtaPulse(false);
        clearSavedWorkspaceSession();
    }

    private void updateLoadedUiState(String label) {
        activeSessionLabel = (label != null) ? label : "";
        setWorkspaceActive(true);
        if (pageTxt != null) pageTxt.setText(label);
        if (clearDocBtn != null) clearDocBtn.setVisibility(View.VISIBLE);
        if (zoomPreviewBtn != null) zoomPreviewBtn.setVisibility(View.VISIBLE);
        updateEstBadge();
        updateCtaPulse(true);
        if (label != null) {
            String low = label.toLowerCase(Locale.US);
            if (low.contains("id card")) updateSmartAutoBar(4);
            else if (low.contains("scan")) updateSmartAutoBar(3);
            else if (pdfRen != null) updateSmartAutoBar(1);
            else updateSmartAutoBar(2);
        }
        if (currentTab != 0) switchTab(0);
        if (pdfRen == null && rawBmp != null) {
            activeSessionKind = 2;
            persistActiveBitmapAsync(rawBmp);
        }
        saveWorkspaceSession();
    }

    private Drawable makeVectorIcon(int type, int color) {
        int s = dp(18);
        Bitmap bmp = Bitmap.createBitmap(s, s, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(color); p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(dp(1.7f));
        float m = dp(2.5f);
        if (type == 1) {
            c.drawRoundRect(m, m * 0.6f, s - m, s - m * 0.6f, dp(2), dp(2), p);
            c.drawLine(m * 1.8f, s * 0.4f, s - m * 1.8f, s * 0.4f, p);
            c.drawLine(m * 1.8f, s * 0.65f, s * 0.65f, s * 0.65f, p);
        } else if (type == 2) {
            c.drawRoundRect(m, s * 0.45f, s - m, s - m, dp(2), dp(2), p);
            c.drawLine(m, s * 0.45f, s - m * 1.4f, m, p);
        } else if (type == 3) {
            c.drawRoundRect(m, s * 0.3f, s - m, s - m, dp(2.5f), dp(2.5f), p);
            c.drawCircle(s / 2f, s * 0.58f, dp(2.6f), p);
        } else if (type == 4) {
            c.drawRoundRect(m * 0.7f, s * 0.22f, s - m * 0.7f, s * 0.78f, dp(2), dp(2), p);
            c.drawCircle(s * 0.33f, s * 0.48f, dp(1.8f), p);
            c.drawLine(s * 0.55f, s * 0.42f, s * 0.8f, s * 0.42f, p);
            c.drawLine(s * 0.55f, s * 0.58f, s * 0.75f, s * 0.58f, p);
        } else if (type == 5) {
            c.drawRect(m, m, s / 2f - dp(1), s / 2f - dp(1), p);
            c.drawRect(s / 2f + dp(1), m, s - m, s / 2f - dp(1), p);
            c.drawRect(m, s / 2f + dp(1), s / 2f - dp(1), s - m, p);
            c.drawRect(s / 2f + dp(1), s / 2f + dp(1), s - m, s - m, p);
        } else if (type == 6) {
            Path path = new Path();
            path.moveTo(s / 2f, m); path.quadTo(s - m, s * 0.6f, s / 2f, s - m); path.quadTo(m, s * 0.6f, s / 2f, m);
            c.drawPath(path, p);
        } else if (type == 7) {
            c.drawRect(m * 1.4f, m, s - m * 1.4f, s * 0.38f, p);
            c.drawRoundRect(m * 0.7f, s * 0.38f, s - m * 0.7f, s * 0.72f, dp(2), dp(2), p);
            c.drawRect(m * 1.4f, s * 0.62f, s - m * 1.4f, s - m, p);
        } else if (type == 8) {
            c.drawLine(s / 2f, m, s / 2f, s * 0.68f, p);
            c.drawLine(s * 0.3f, s * 0.5f, s / 2f, s * 0.68f, p);
            c.drawLine(s * 0.7f, s * 0.5f, s / 2f, s * 0.68f, p);
            c.drawLine(m, s - m, s - m, s - m, p);
        } else {
            c.drawLine(m, s * 0.32f, s - m, s * 0.32f, p);
            c.drawLine(m, s * 0.68f, s - m, s * 0.68f, p);
            c.drawCircle(s * 0.38f, s * 0.32f, dp(2), p);
            c.drawCircle(s * 0.65f, s * 0.68f, dp(2), p);
        }
        return new BitmapDrawable(getResources(), bmp);
    }

    private Bitmap makeAmanLogoBitmap(int sizePx) {
        Bitmap b = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(b);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(Color.WHITE);
        c.drawRoundRect(0, 0, sizePx, sizePx, sizePx * 0.24f, sizePx * 0.24f, p);
        float u = sizePx / 100f;
        p.setStyle(Paint.Style.STROKE); p.setColor(Color.parseColor("#0F5A9C")); p.setStrokeWidth(3.2f * u);
        c.drawRect(32 * u, 16 * u, 68 * u, 36 * u, p);
        p.setStyle(Paint.Style.FILL);
        c.drawRoundRect(16 * u, 34 * u, 84 * u, 68 * u, 9 * u, 9 * u, p);
        p.setColor(Color.parseColor("#98E2C6"));
        c.drawCircle(73 * u, 44 * u, 3.2f * u, p);
        p.setColor(Color.WHITE);
        c.drawRect(28 * u, 58 * u, 72 * u, 84 * u, p);
        p.setStyle(Paint.Style.STROKE); p.setColor(Color.parseColor("#0F5A9C")); p.setStrokeWidth(3.2f * u);
        c.drawRect(28 * u, 58 * u, 72 * u, 84 * u, p);
        p.setColor(Color.parseColor("#74AEE5")); p.setStrokeCap(Paint.Cap.ROUND);
        c.drawLine(36 * u, 67 * u, 64 * u, 67 * u, p);
        c.drawLine(36 * u, 75 * u, 56 * u, 75 * u, p);
        return b;
    }

    // Pinch-to-Zoom + Pan ImageView for inspecting PDF pages and photos up close
    private class ZoomImageView extends ImageView {
        private final Matrix matrix = new Matrix();
        private float currentScale = 1f;
        private final ScaleGestureDetector scaleDetector;
        private float lastX, lastY;
        private boolean dragging = false;

        ZoomImageView(Context ctx) {
            super(ctx);
            setScaleType(ScaleType.MATRIX);
            scaleDetector = new ScaleGestureDetector(ctx, new ScaleGestureDetector.SimpleOnScaleGestureListener() {
                @Override public boolean onScale(ScaleGestureDetector d) {
                    zoomBy(d.getScaleFactor(), d.getFocusX(), d.getFocusY());
                    return true;
                }
            });
        }

        void resetZoom() {
            Drawable d = getDrawable();
            if (d == null || getWidth() == 0 || getHeight() == 0) return;
            float vw = getWidth(), vh = getHeight();
            float dw = d.getIntrinsicWidth(), dh = d.getIntrinsicHeight();
            if (dw <= 0 || dh <= 0) return;
            float fit = Math.min(vw / dw, vh / dh);
            matrix.reset();
            matrix.postScale(fit, fit);
            matrix.postTranslate((vw - dw * fit) / 2f, (vh - dh * fit) / 2f);
            currentScale = 1f;
            setImageMatrix(matrix);
        }

        void zoomBy(float factor, float fx, float fy) {
            float target = currentScale * factor;
            if (target < 1f) factor = 1f / currentScale;
            else if (target > 6f) factor = 6f / currentScale;
            currentScale *= factor;
            matrix.postScale(factor, factor, fx, fy);
            setImageMatrix(matrix);
        }

        @Override protected void onLayout(boolean changed, int l, int t, int r, int b) {
            super.onLayout(changed, l, t, r, b);
            if (changed) resetZoom();
        }

        @Override public void setImageBitmap(Bitmap bm) {
            super.setImageBitmap(bm);
            post(this::resetZoom);
        }

        @Override public boolean onTouchEvent(MotionEvent e) {
            scaleDetector.onTouchEvent(e);
            if (e.getPointerCount() == 1) {
                switch (e.getActionMasked()) {
                    case MotionEvent.ACTION_DOWN:
                        if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
                        lastX = e.getX(); lastY = e.getY(); dragging = true; break;
                    case MotionEvent.ACTION_MOVE:
                        if (dragging && !scaleDetector.isInProgress() && currentScale > 1.02f) {
                            matrix.postTranslate(e.getX() - lastX, e.getY() - lastY);
                            setImageMatrix(matrix);
                            lastX = e.getX(); lastY = e.getY();
                        }
                        break;
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL:
                        dragging = false; break;
                }
            }
            return true;
        }
    }

    // =========================================================================
    // V5.0 ACCENT PALETTE & UNIFIED MATERIAL 3 BOTTOM SHEET UI TOOLKIT
    // =========================================================================
    private int[] getAccentColors() {
        // {headerDark, primary, secondary, lightTint, darkTint, brightDarkText}
        if (accentTheme == 1) return new int[]{
                Color.parseColor("#042F2E"), Color.parseColor("#0F766E"), Color.parseColor("#0D9488"),
                Color.parseColor("#CCFBF1"), Color.parseColor("#134E4A"), Color.parseColor("#5EEAD4")
        };
        if (accentTheme == 2) return new int[]{
                Color.parseColor("#1E1B4B"), Color.parseColor("#4338CA"), Color.parseColor("#7C3AED"),
                Color.parseColor("#EDE9FE"), Color.parseColor("#312E81"), Color.parseColor("#C4B5FD")
        };
        if (accentTheme == 3) return new int[]{
                Color.parseColor("#450A0A"), Color.parseColor("#BE123C"), Color.parseColor("#EA580C"),
                Color.parseColor("#FFE4E6"), Color.parseColor("#7F1D1D"), Color.parseColor("#FDA4AF")
        };
        return new int[]{
                Color.parseColor("#0B1120"), Color.parseColor("#1D4ED8"), Color.parseColor("#0284C7"),
                Color.parseColor("#DBEAFE"), Color.parseColor("#1E3A5F"), Color.parseColor("#38BDF8")
        };
    }

    private void setAccentTheme(int idx) {
        accentTheme = Math.max(0, Math.min(3, idx));
        getSharedPreferences("aman_print_prefs", MODE_PRIVATE).edit().putInt("accent_theme", accentTheme).apply();
        applyAppThemeUi();
        String[] names = {"Ocean Blue", "Emerald Teal", "Royal Violet", "Sunset Coral"};
        showCoolToast(tr("Theme: " + names[accentTheme], "थीम: " + names[accentTheme]));
    }

    private void refreshAccentPickerUi() {
        int[] swatchCols = {
                Color.parseColor("#1D4ED8"), Color.parseColor("#0F766E"),
                Color.parseColor("#6D28D9"), Color.parseColor("#E11D48")
        };
        for (int i = 0; i < 4; i++) {
            if (accentBtns[i] == null) continue;
            boolean act = (i == accentTheme);
            accentBtns[i].setBackground(makeRippleBg(
                    act ? swatchCols[i] : (darkUi ? Color.parseColor("#1E293B") : Color.parseColor("#F1F5F9")),
                    swatchCols[i], dp(act ? 2 : 1.5f), 14, Color.parseColor("#22000000")));
            accentBtns[i].setTextColor(act ? Color.WHITE : (darkUi ? Color.parseColor("#E2E8F0") : Color.parseColor("#0F172A")));
        }
    }

    private static class SheetBundle {
        final BottomSheetDialog sheet;
        final LinearLayout body;
        final LinearLayout footer;
        SheetBundle(BottomSheetDialog s, LinearLayout b, LinearLayout f) { sheet = s; body = b; footer = f; }
    }

    private SheetBundle createModernSheet(String titleText, String subtitleText, boolean forceDark) {
        boolean dk = forceDark || darkUi;
        BottomSheetDialog sheet = new BottomSheetDialog(this, com.google.android.material.R.style.Theme_Design_Light_BottomSheetDialog);
        LinearLayout wrap = new LinearLayout(this);
        wrap.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable sheetBg = new GradientDrawable();
        sheetBg.setColor(dk ? Color.parseColor("#0F172A") : Color.WHITE);
        float rt = dp(26);
        sheetBg.setCornerRadii(new float[]{rt, rt, rt, rt, 0, 0, 0, 0});
        wrap.setBackground(sheetBg);

        View handle = new View(this);
        handle.setBackground(bg(dk ? Color.parseColor("#475569") : Color.parseColor("#CBD5E1"), 0, 0, 4));
        LinearLayout.LayoutParams hLp = new LinearLayout.LayoutParams(dp(42), dp(5));
        hLp.gravity = Gravity.CENTER_HORIZONTAL; hLp.setMargins(0, dp(10), 0, dp(6));
        handle.setLayoutParams(hLp);
        wrap.addView(handle);

        LinearLayout hdr = new LinearLayout(this);
        hdr.setOrientation(LinearLayout.HORIZONTAL);
        hdr.setGravity(Gravity.CENTER_VERTICAL);
        hdr.setPadding(dp(18), dp(2), dp(14), dp(8));

        LinearLayout tCol = new LinearLayout(this);
        tCol.setOrientation(LinearLayout.VERTICAL);
        tCol.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView tTv = new TextView(this);
        tTv.setText(titleText); tTv.setTextSize(17); tTv.setTypeface(null, Typeface.BOLD);
        tTv.setTextColor(dk ? Color.WHITE : Color.parseColor("#0F172A"));
        tCol.addView(tTv);
        if (subtitleText != null && !subtitleText.isEmpty()) {
            TextView sTv = new TextView(this);
            sTv.setText(subtitleText); sTv.setTextSize(12);
            sTv.setTextColor(dk ? Color.parseColor("#94A3B8") : Color.parseColor("#64748B"));
            sTv.setPadding(0, dp(2), 0, 0);
            tCol.addView(sTv);
        }
        hdr.addView(tCol);
        hdr.addView(makeSmallChip("✕", dk ? "#1E293B" : "#F1F5F9", dk ? "#E2E8F0" : "#334155", v -> sheet.dismiss()));
        wrap.addView(hdr);

        ScrollView sv = new ScrollView(this);
        sv.setVerticalScrollBarEnabled(false);
        LinearLayout body = new LinearLayout(this);
        body.setOrientation(LinearLayout.VERTICAL);
        body.setPadding(dp(18), dp(4), dp(18), dp(14));
        sv.addView(body);
        wrap.addView(sv, new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        LinearLayout footer = new LinearLayout(this);
        footer.setOrientation(LinearLayout.HORIZONTAL);
        footer.setPadding(dp(18), dp(6), dp(18), dp(16));
        footer.setVisibility(View.GONE);
        wrap.addView(footer);

        sheet.setContentView(wrap);
        sheet.setOnShowListener(d -> {
            View bs = sheet.findViewById(com.google.android.material.R.id.design_bottom_sheet);
            if (bs != null) {
                bs.setBackgroundColor(Color.TRANSPARENT);
                BottomSheetBehavior.from(bs).setState(BottomSheetBehavior.STATE_EXPANDED);
                BottomSheetBehavior.from(bs).setSkipCollapsed(true);
            }
        });
        if (sheet.getWindow() != null) {
            sheet.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        }
        return new SheetBundle(sheet, body, footer);
    }

    private EditText addModernInput(LinearLayout parent, String labelText, String hintText, String initialVal, int inputType) {
        TextView lb = new TextView(this);
        lb.setText(labelText); lb.setTextSize(12); lb.setTypeface(null, Typeface.BOLD);
        lb.setTextColor(darkUi ? Color.parseColor("#CBD5E1") : Color.parseColor("#475569"));
        lb.setPadding(dp(2), dp(8), 0, dp(5));
        parent.addView(lb);

        EditText ed = new EditText(this);
        ed.setHint(hintText);
        if (initialVal != null) ed.setText(initialVal);
        ed.setSingleLine(true); ed.setTextSize(14);
        if (inputType != 0) ed.setInputType(inputType);
        ed.setTextColor(darkUi ? Color.WHITE : Color.parseColor("#0F172A"));
        ed.setHintTextColor(darkUi ? Color.parseColor("#64748B") : Color.parseColor("#94A3B8"));
        ed.setBackground(bg(darkUi ? Color.parseColor("#1E293B") : Color.parseColor("#F8FAFC"),
                darkUi ? Color.parseColor("#334155") : Color.parseColor("#CBD5E1"), dp(1.2f), 14));
        ed.setPadding(dp(14), dp(11), dp(14), dp(11));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, 0, 0, dp(4));
        ed.setLayoutParams(lp);
        parent.addView(ed);
        return ed;
    }

    private LinearLayout makeModernOptionCard(String title, String sub, int iconId, String badgeBgHex, String fgHex, View.OnClickListener l) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setGravity(Gravity.CENTER_VERTICAL);
        row.setBackground(makeRippleBg(darkUi ? Color.parseColor("#1E293B") : Color.parseColor("#F8FAFC"),
                darkUi ? Color.parseColor("#334155") : Color.parseColor("#E2E8F0"), dp(1), 16, Color.parseColor("#1A2563EB")));
        row.setPadding(dp(12), dp(11), dp(14), dp(11));
        LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        rlp.setMargins(0, 0, 0, dp(8));
        row.setLayoutParams(rlp);

        LinearLayout badge = new LinearLayout(this);
        badge.setGravity(Gravity.CENTER);
        badge.setBackground(bg(Color.parseColor(badgeBgHex), 0, 0, 12));
        badge.setLayoutParams(new LinearLayout.LayoutParams(dp(40), dp(40)));
        ImageView iv = new ImageView(this);
        iv.setImageDrawable(makeVectorIcon(iconId, Color.parseColor(fgHex)));
        iv.setLayoutParams(new LinearLayout.LayoutParams(dp(20), dp(20)));
        badge.addView(iv);
        row.addView(badge);

        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setPadding(dp(12), 0, dp(8), 0);
        col.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        TextView t = new TextView(this); t.setText(title); t.setTextSize(14); t.setTypeface(null, Typeface.BOLD);
        t.setTextColor(darkUi ? Color.WHITE : Color.parseColor("#0F172A"));
        col.addView(t);
        TextView s = new TextView(this); s.setText(sub); s.setTextSize(12);
        s.setTextColor(darkUi ? Color.parseColor("#94A3B8") : Color.parseColor("#64748B"));
        col.addView(s);
        row.addView(col);

        TextView chev = new TextView(this); chev.setText("›"); chev.setTextSize(18); chev.setTypeface(null, Typeface.BOLD);
        chev.setTextColor(darkUi ? Color.parseColor("#64748B") : Color.parseColor("#94A3B8"));
        row.addView(chev);

        bounce(row); row.setOnClickListener(l);
        return row;
    }

    private Button makeAccentCta(String label, View.OnClickListener l) {
        int[] ac = getAccentColors();
        Button b = new Button(this);
        b.setText(label); b.setAllCaps(false); b.setTextSize(14); b.setTypeface(null, Typeface.BOLD);
        b.setTextColor(Color.WHITE);
        b.setBackground(grad(ac[1], ac[2], 14));
        b.setPadding(dp(16), 0, dp(16), 0);
        b.setLayoutParams(new LinearLayout.LayoutParams(0, dp(46), 1f));
        bounce(b); b.setOnClickListener(l);
        return b;
    }

    // =========================================================================
    // INTERACTIVE DRAG-AND-AUTO PHOTO PAPER CANVAS (Single Photo & Multi Passport!)
    // =========================================================================
    private static class CanvasPhotoItem {
        Bitmap bmp;
        float xNorm, yNorm, wNorm, hNorm; // Normalized 0..1 on paper sheet
        int rotDeg = 0;
        boolean centerCrop = false;
        CanvasPhotoItem(Bitmap b, float x, float y, float w, float h, boolean crop) {
            bmp = b; xNorm = x; yNorm = y; wNorm = w; hNorm = h; centerCrop = crop;
        }
    }

    private class InteractivePaperCanvasView extends View {
        final List<CanvasPhotoItem> items = new ArrayList<>();
        int selectedIdx = 0;
        float paperRatio = 210f / 297f; // width / height
        final RectF paperRect = new RectF();
        boolean snapV = false, snapH = false;
        boolean showGridLines = true;
        private float lastTx, lastTy;
        private boolean draggingItem = false;
        private final ScaleGestureDetector scaleDet;
        private Runnable onSelChanged;

        private final Paint deskP = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint shadowP = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint paperP = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint gridP = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint borderP = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint selP = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint handleP = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint snapP = new Paint(Paint.ANTI_ALIAS_FLAG);
        private final Paint bmpP = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);

        InteractivePaperCanvasView(Context ctx) {
            super(ctx);
            shadowP.setColor(Color.argb(65, 15, 23, 42));
            paperP.setColor(Color.WHITE);
            gridP.setColor(Color.parseColor("#E2E8F0")); gridP.setStrokeWidth(1.2f);
            borderP.setStyle(Paint.Style.STROKE); borderP.setColor(Color.parseColor("#CBD5E1")); borderP.setStrokeWidth(2f);
            selP.setStyle(Paint.Style.STROKE); selP.setColor(Color.parseColor("#2563EB")); selP.setStrokeWidth(dp(2.4f));
            handleP.setStyle(Paint.Style.FILL); handleP.setColor(Color.parseColor("#2563EB"));
            snapP.setColor(Color.parseColor("#0EA5E9")); snapP.setStrokeWidth(dp(1.3f));
            snapP.setPathEffect(new DashPathEffect(new float[]{12, 8}, 0));

            scaleDet = new ScaleGestureDetector(ctx, new ScaleGestureDetector.SimpleOnScaleGestureListener() {
                @Override public boolean onScale(ScaleGestureDetector d) {
                    if (selectedIdx >= 0 && selectedIdx < items.size()) {
                        CanvasPhotoItem it = items.get(selectedIdx);
                        float f = d.getScaleFactor();
                        float cx = it.xNorm + it.wNorm / 2f;
                        float cy = it.yNorm + it.hNorm / 2f;
                        float nw = Math.max(0.08f, Math.min(0.98f, it.wNorm * f));
                        float nh = nw * (it.hNorm / Math.max(0.01f, it.wNorm));
                        if (nh > 0.98f) { nh = 0.98f; nw = nh * (it.wNorm / Math.max(0.01f, it.hNorm)); }
                        it.wNorm = nw; it.hNorm = nh;
                        it.xNorm = Math.max(0f, Math.min(1f - it.wNorm, cx - it.wNorm / 2f));
                        it.yNorm = Math.max(0f, Math.min(1f - it.hNorm, cy - it.hNorm / 2f));
                        invalidate();
                        if (onSelChanged != null) onSelChanged.run();
                    }
                    return true;
                }
            });
        }

        void setOnSelChanged(Runnable r) { onSelChanged = r; }

        void setPaperRatio(float wOverH) {
            paperRatio = Math.max(0.35f, Math.min(2.5f, wOverH));
            computePaperRect();
            invalidate();
        }

        void autoArrangeAll() {
            if (items.isEmpty()) return;
            if (items.size() == 1) {
                CanvasPhotoItem it = items.get(0);
                float br = (float) it.bmp.getWidth() / Math.max(1, it.bmp.getHeight());
                if (it.rotDeg % 180 != 0) br = 1f / br;
                float maxW = 0.88f, maxH = 0.88f;
                float wN = maxW;
                float hN = (wN * paperRatio) / Math.max(0.1f, br);
                if (hN > maxH) { hN = maxH; wN = (hN * br) / paperRatio; }
                it.wNorm = wN; it.hNorm = hN;
                it.xNorm = (1f - wN) / 2f;
                it.yNorm = (1f - hN) / 2f;
            } else {
                float margin = 0.032f, gap = 0.016f;
                CanvasPhotoItem ref = items.get(0);
                float pw = ref.wNorm, ph = ref.hNorm;
                int cols = Math.max(1, (int) ((1f - margin * 2f + gap) / (pw + gap)));
                for (int i = 0; i < items.size(); i++) {
                    CanvasPhotoItem it = items.get(i);
                    int col = i % cols, row = i / cols;
                    it.xNorm = Math.min(1f - it.wNorm, margin + col * (pw + gap));
                    it.yNorm = Math.min(1f - it.hNorm, margin + row * (ph + gap));
                }
            }
            snapV = false; snapH = false;
            invalidate();
            if (onSelChanged != null) onSelChanged.run();
        }

        void centerSelected() {
            if (selectedIdx < 0 || selectedIdx >= items.size()) return;
            CanvasPhotoItem it = items.get(selectedIdx);
            it.xNorm = (1f - it.wNorm) / 2f;
            it.yNorm = (1f - it.hNorm) / 2f;
            invalidate();
        }

        void scaleSelectedToWidthPercent(int pct, boolean applyAll) {
            if (selectedIdx < 0 || selectedIdx >= items.size()) return;
            float targetW = Math.max(0.08f, Math.min(0.96f, pct / 100f));
            for (int i = 0; i < items.size(); i++) {
                if (!applyAll && i != selectedIdx) continue;
                CanvasPhotoItem it = items.get(i);
                float aspect = it.hNorm / Math.max(0.01f, it.wNorm);
                float cx = it.xNorm + it.wNorm / 2f;
                float cy = it.yNorm + it.hNorm / 2f;
                float nw = targetW, nh = targetW * aspect;
                if (nh > 0.96f) { nh = 0.96f; nw = nh / aspect; }
                it.wNorm = nw; it.hNorm = nh;
                it.xNorm = Math.max(0f, Math.min(1f - nw, cx - nw / 2f));
                it.yNorm = Math.max(0f, Math.min(1f - nh, cy - nh / 2f));
            }
            invalidate();
        }

        private void computePaperRect() {
            int vw = getWidth(), vh = getHeight();
            if (vw <= 0 || vh <= 0) return;
            float pad = dp(14);
            float availW = vw - pad * 2f, availH = vh - pad * 2f;
            float pw, ph;
            if (availW / availH > paperRatio) {
                ph = availH; pw = ph * paperRatio;
            } else {
                pw = availW; ph = pw / paperRatio;
            }
            float l = (vw - pw) / 2f, t = (vh - ph) / 2f;
            paperRect.set(l, t, l + pw, t + ph);
        }

        @Override protected void onSizeChanged(int w, int h, int oldw, int oldh) {
            super.onSizeChanged(w, h, oldw, oldh);
            computePaperRect();
        }

        @Override protected void onDraw(Canvas c) {
            super.onDraw(c);
            deskP.setColor(darkUi ? Color.parseColor("#0B1220") : Color.parseColor("#E2E8F0"));
            c.drawRoundRect(0, 0, getWidth(), getHeight(), dp(16), dp(16), deskP);
            if (paperRect.width() <= 0) computePaperRect();

            // Paper shadow & white sheet
            c.drawRoundRect(paperRect.left + dp(3), paperRect.top + dp(5), paperRect.right + dp(3), paperRect.bottom + dp(5), dp(4), dp(4), shadowP);
            c.drawRect(paperRect, paperP);

            if (showGridLines) {
                for (int i = 1; i < 4; i++) {
                    float gx = paperRect.left + paperRect.width() * (i / 4f);
                    float gy = paperRect.top + paperRect.height() * (i / 4f);
                    c.drawLine(gx, paperRect.top, gx, paperRect.bottom, gridP);
                    c.drawLine(paperRect.left, gy, paperRect.right, gy, gridP);
                }
            }

            c.save();
            c.clipRect(paperRect);
            for (int i = 0; i < items.size(); i++) {
                CanvasPhotoItem it = items.get(i);
                float l = paperRect.left + it.xNorm * paperRect.width();
                float t = paperRect.top + it.yNorm * paperRect.height();
                float r = l + it.wNorm * paperRect.width();
                float b = t + it.hNorm * paperRect.height();
                Rect dst = new Rect(Math.round(l), Math.round(t), Math.round(r), Math.round(b));
                if (it.centerCrop) drawCenterCrop(c, it.bmp, dst);
                else c.drawBitmap(it.bmp, null, dst, bmpP);
                c.drawRect(dst, borderP);
                if (i == selectedIdx) {
                    c.drawRect(l, t, r, b, selP);
                    float hr = dp(5);
                    c.drawCircle(l, t, hr, handleP);
                    c.drawCircle(r, t, hr, handleP);
                    c.drawCircle(l, b, hr, handleP);
                    c.drawCircle(r, b, hr, handleP);
                }
            }
            if (snapV) c.drawLine(paperRect.centerX(), paperRect.top, paperRect.centerX(), paperRect.bottom, snapP);
            if (snapH) c.drawLine(paperRect.left, paperRect.centerY(), paperRect.right, paperRect.centerY(), snapP);
            c.restore();
            c.drawRect(paperRect, borderP);
        }

        @Override public boolean onTouchEvent(MotionEvent e) {
            if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
            scaleDet.onTouchEvent(e);
            if (e.getPointerCount() > 1) { draggingItem = false; return true; }
            float x = e.getX(), y = e.getY();
            switch (e.getActionMasked()) {
                case MotionEvent.ACTION_DOWN:
                    // Hit-test from topmost item down
                    int hit = -1;
                    for (int i = items.size() - 1; i >= 0; i--) {
                        CanvasPhotoItem it = items.get(i);
                        float l = paperRect.left + it.xNorm * paperRect.width();
                        float t = paperRect.top + it.yNorm * paperRect.height();
                        float r = l + it.wNorm * paperRect.width();
                        float b = t + it.hNorm * paperRect.height();
                        if (x >= l - dp(10) && x <= r + dp(10) && y >= t - dp(10) && y <= b + dp(10)) {
                            hit = i; break;
                        }
                    }
                    if (hit >= 0) {
                        selectedIdx = hit;
                        draggingItem = true;
                        lastTx = x; lastTy = y;
                        performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
                        invalidate();
                        if (onSelChanged != null) onSelChanged.run();
                    } else {
                        draggingItem = false;
                    }
                    break;
                case MotionEvent.ACTION_MOVE:
                    if (draggingItem && !scaleDet.isInProgress() && selectedIdx >= 0 && selectedIdx < items.size() && paperRect.width() > 0) {
                        CanvasPhotoItem it = items.get(selectedIdx);
                        float dxN = (x - lastTx) / paperRect.width();
                        float dyN = (y - lastTy) / paperRect.height();
                        float nx = Math.max(0f, Math.min(1f - it.wNorm, it.xNorm + dxN));
                        float ny = Math.max(0f, Math.min(1f - it.hNorm, it.yNorm + dyN));
                        // Magnetic center snap
                        float cx = nx + it.wNorm / 2f;
                        float cy = ny + it.hNorm / 2f;
                        if (Math.abs(cx - 0.5f) < 0.018f) { nx = 0.5f - it.wNorm / 2f; snapV = true; } else snapV = false;
                        if (Math.abs(cy - 0.5f) < 0.018f) { ny = 0.5f - it.hNorm / 2f; snapH = true; } else snapH = false;
                        it.xNorm = nx; it.yNorm = ny;
                        lastTx = x; lastTy = y;
                        invalidate();
                    }
                    break;
                case MotionEvent.ACTION_UP:
                case MotionEvent.ACTION_CANCEL:
                    draggingItem = false; snapV = false; snapH = false; invalidate();
                    break;
            }
            return true;
        }

        Bitmap renderHighResSheet(int outW, int outH) {
            Bitmap sheet = Bitmap.createBitmap(outW, outH, Bitmap.Config.ARGB_8888);
            Canvas c = new Canvas(sheet);
            c.drawColor(Color.WHITE);
            Paint bp = new Paint(Paint.ANTI_ALIAS_FLAG);
            bp.setStyle(Paint.Style.STROKE); bp.setColor(Color.parseColor("#CBD5E1")); bp.setStrokeWidth(3f);
            for (CanvasPhotoItem it : items) {
                int l = Math.round(it.xNorm * outW);
                int t = Math.round(it.yNorm * outH);
                int r = Math.round((it.xNorm + it.wNorm) * outW);
                int b = Math.round((it.yNorm + it.hNorm) * outH);
                Rect dst = new Rect(l, t, Math.max(l + 10, r), Math.max(t + 10, b));
                if (it.centerCrop) drawCenterCrop(c, it.bmp, dst);
                else c.drawBitmap(it.bmp, null, dst, bmpP);
                if (items.size() > 1) c.drawRect(dst, bp);
            }
            return sheet;
        }
    }

    private void openDragPhotoCanvasSheet(Bitmap sourcePhoto, int paperIdx, int typeIdx, int initialCount) {
        Bitmap src = (sourcePhoto != null) ? sourcePhoto : rawBmp;
        if (src == null) { showCoolToast(tr("Open a photo first!", "पहले कोई फ़ोटो चुनें!")); return; }
        SheetBundle sb = createModernSheet(
                tr("Drag & Arrange on Paper", "कागज़ पर फ़ोटो ड्रैग करके सेट करें"),
                tr("Drag with 1 finger • Pinch or slide to resize • Tap Auto anytime", "1 उंगली से खिसकाएँ • पिंच/स्लाइडर से साइज़ बदलें • ऑटो भी उपलब्ध"),
                false);

        final int[] curPaper = {paperIdx}; // 0=A4, 1=4x6, 2=5x7, 3=25x21cm
        int[][] paperDims = {{2480, 3508}, {1200, 1800}, {1500, 2100}, {2953, 2480}};
        String[] paperNames = {"A4", "4×6", "5×7", "25×21cm"};

        InteractivePaperCanvasView canvas = new InteractivePaperCanvasView(this);
        canvas.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(320)));
        canvas.setPaperRatio((float) paperDims[curPaper[0]][0] / paperDims[curPaper[0]][1]);

        if (initialCount > 0 && typeIdx >= 0) {
            int sw = paperDims[curPaper[0]][0], sh = paperDims[curPaper[0]][1];
            float pw = (typeIdx == 1 ? 295f : (typeIdx == 2 ? 600f : 413f)) / sw;
            float ph = (typeIdx == 1 ? 354f : (typeIdx == 2 ? 600f : 531f)) / sh;
            int cnt = Math.min(24, Math.max(1, initialCount));
            for (int i = 0; i < cnt; i++) {
                canvas.items.add(new CanvasPhotoItem(src, 0.04f, 0.04f, pw, ph, true));
            }
            canvas.autoArrangeAll();
        } else {
            canvas.items.add(new CanvasPhotoItem(src, 0.08f, 0.08f, 0.84f, 0.84f, false));
            canvas.autoArrangeAll();
        }
        sb.body.addView(canvas);

        // Paper Selector Chips Row
        LinearLayout pRow = new LinearLayout(this); pRow.setPadding(0, dp(8), 0, dp(4));
        Button[] pChips = new Button[4];
        Runnable refreshPChips = () -> {
            int[] ac = getAccentColors();
            for (int i = 0; i < 4; i++) {
                boolean act = (i == curPaper[0]);
                pChips[i].setBackground(bg(act ? ac[1] : (darkUi ? Color.parseColor("#1E293B") : Color.parseColor("#F1F5F9")), 0, 0, 10));
                pChips[i].setTextColor(act ? Color.WHITE : (darkUi ? Color.parseColor("#E2E8F0") : Color.parseColor("#334155")));
            }
        };
        for (int i = 0; i < 4; i++) {
            final int pi = i;
            Button pb = cleanBtn(paperNames[i], "#F1F5F9", "#334155", v -> {
                curPaper[0] = pi;
                canvas.setPaperRatio((float) paperDims[pi][0] / paperDims[pi][1]);
                canvas.autoArrangeAll();
                refreshPChips.run();
            });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(34), 1f);
            if (i < 3) lp.setMargins(0, 0, dp(5), 0);
            pb.setLayoutParams(lp);
            pChips[i] = pb; pRow.addView(pb);
        }
        refreshPChips.run();
        sb.body.addView(pRow);

        // Size Slider + Sync All Checkbox
        LinearLayout szHdr = new LinearLayout(this); szHdr.setGravity(Gravity.CENTER_VERTICAL); szHdr.setPadding(0, dp(6), 0, 0);
        TextView szLbl = new TextView(this);
        szLbl.setText(tr("Photo Size:", "फ़ोटो साइज़:"));
        szLbl.setTextSize(12); szLbl.setTypeface(null, Typeface.BOLD);
        szLbl.setTextColor(darkUi ? Color.parseColor("#CBD5E1") : Color.parseColor("#475569"));
        szLbl.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        szHdr.addView(szLbl);

        CheckBox syncAllCb = new CheckBox(this);
        syncAllCb.setText(tr("Resize All", "सभी एक साथ"));
        syncAllCb.setChecked(canvas.items.size() > 1);
        syncAllCb.setTextSize(12);
        syncAllCb.setTextColor(darkUi ? Color.parseColor("#E2E8F0") : Color.parseColor("#334155"));
        syncAllCb.setButtonTintList(ColorStateList.valueOf(getAccentColors()[1]));
        if (canvas.items.size() <= 1) syncAllCb.setVisibility(View.GONE);
        szHdr.addView(syncAllCb);
        sb.body.addView(szHdr);

        SeekBar szSeek = new SeekBar(this);
        szSeek.setMax(88); // 8%..96%
        int initPct = canvas.items.isEmpty() ? 50 : Math.round(canvas.items.get(0).wNorm * 100f) - 8;
        szSeek.setProgress(Math.max(0, Math.min(88, initPct)));
        szSeek.setProgressTintList(ColorStateList.valueOf(getAccentColors()[1]));
        szSeek.setThumbTintList(ColorStateList.valueOf(getAccentColors()[1]));
        szSeek.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar s, int p, boolean fromUser) {
                if (fromUser) canvas.scaleSelectedToWidthPercent(p + 8, syncAllCb.isChecked());
            }
            @Override public void onStartTrackingTouch(SeekBar s) {}
            @Override public void onStopTrackingTouch(SeekBar s) {}
        });
        canvas.setOnSelChanged(() -> {
            if (canvas.selectedIdx >= 0 && canvas.selectedIdx < canvas.items.size()) {
                int p = Math.round(canvas.items.get(canvas.selectedIdx).wNorm * 100f) - 8;
                szSeek.setProgress(Math.max(0, Math.min(88, p)));
            }
        });
        sb.body.addView(szSeek);

        // Quick Action Controls: Auto Arrange | Center | + Copy | Rotate | Delete
        LinearLayout ctrlRow = new LinearLayout(this); ctrlRow.setPadding(0, dp(8), 0, dp(2));
        ctrlRow.addView(cleanBtn(tr("Auto Fit", "ऑटो सेट"), "#DCFCE7", "#15803D", v -> {
            canvas.autoArrangeAll();
            showCoolToast(tr("Auto-arranged on paper!", "कागज़ पर ऑटो सेट हो गया!"));
        }));
        gap(ctrlRow, 5);
        ctrlRow.addView(cleanBtn(tr("Center", "सेंटर"), "#DBEAFE", "#1D4ED8", v -> canvas.centerSelected()));
        gap(ctrlRow, 5);
        ctrlRow.addView(cleanBtn(tr("+ Copy", "+ कॉपी"), "#EDE9FE", "#6D28D9", v -> {
            if (canvas.items.size() >= 30 || canvas.items.isEmpty()) return;
            CanvasPhotoItem base = canvas.items.get(Math.max(0, Math.min(canvas.selectedIdx, canvas.items.size() - 1)));
            float nx = Math.min(1f - base.wNorm, base.xNorm + 0.05f);
            float ny = Math.min(1f - base.hNorm, base.yNorm + 0.05f);
            canvas.items.add(new CanvasPhotoItem(base.bmp, nx, ny, base.wNorm, base.hNorm, base.centerCrop));
            canvas.selectedIdx = canvas.items.size() - 1;
            syncAllCb.setVisibility(View.VISIBLE);
            canvas.invalidate();
        }));
        gap(ctrlRow, 5);
        ctrlRow.addView(cleanBtn("↻ 90°", "#FEF3C7", "#92400E", v -> {
            if (canvas.selectedIdx >= 0 && canvas.selectedIdx < canvas.items.size()) {
                CanvasPhotoItem it = canvas.items.get(canvas.selectedIdx);
                Matrix rm = new Matrix(); rm.postRotate(90);
                it.bmp = Bitmap.createBitmap(it.bmp, 0, 0, it.bmp.getWidth(), it.bmp.getHeight(), rm, true);
                float oldW = it.wNorm, oldH = it.hNorm;
                it.wNorm = Math.max(0.08f, Math.min(0.95f, oldH / canvas.paperRatio));
                it.hNorm = Math.max(0.08f, Math.min(0.95f, oldW * canvas.paperRatio));
                it.xNorm = Math.max(0f, Math.min(1f - it.wNorm, it.xNorm));
                it.yNorm = Math.max(0f, Math.min(1f - it.hNorm, it.yNorm));
                canvas.invalidate();
            }
        }));
        gap(ctrlRow, 5);
        ctrlRow.addView(cleanBtn(tr("Del", "हटाएँ"), "#FEE2E2", "#B91C1C", v -> {
            if (canvas.items.size() <= 1) { showCoolToast(tr("Keep at least 1 photo!", "कम से कम 1 फ़ोटो रहनी चाहिए!")); return; }
            if (canvas.selectedIdx >= 0 && canvas.selectedIdx < canvas.items.size()) {
                canvas.items.remove(canvas.selectedIdx);
                canvas.selectedIdx = Math.max(0, canvas.selectedIdx - 1);
                canvas.invalidate();
            }
        }));
        sb.body.addView(ctrlRow);

        sb.footer.setVisibility(View.VISIBLE);
        sb.footer.addView(makeAccentCta(tr("Apply to Print Sheet (300 DPI)", "प्रिंट शीट पर सेट करें (300 DPI)"), v -> {
            int outW = paperDims[curPaper[0]][0], outH = paperDims[curPaper[0]][1];
            Bitmap result = canvas.renderHighResSheet(outW, outH);
            int[] mapSizeSp = {0, 3, 4, 1};
            sizeSp.setSelection(mapSizeSp[curPaper[0]]);
            qualSp.setSelection(2);
            closePdf(); totalPages = 1; rawBmp = result; previewBaseOf = null; resetEditsOnly(); applyEditsToPreview();
            updateLoadedUiState(paperNames[curPaper[0]] + " Custom Sheet (" + canvas.items.size() + " photo" + (canvas.items.size() > 1 ? "s" : "") + ")");
            sb.sheet.dismiss();
            showCoolToast(tr("Custom dragged layout ready to print!", "ड्रैग किया गया लेआउट प्रिंट के लिए तैयार!"));
        }));
        sb.sheet.show();
    }

    // LIVE CONNECTION / DISCONNECTION UI UPDATER (Header Pill + Printer Tab Hero Card)
    private void updatePrinterConnUi(boolean connected, String statusDetail) {
        printerConnected = connected;
        uiHandler.post(() -> {
            if (statusDot != null) {
                statusDot.setBackground(bg(connected ? Color.parseColor("#4ADE80") : Color.parseColor("#FB7185"), 0, 0, 6));
            }
            if (headerConnPill != null) {
                headerConnPill.setText(connected ? tr("Connected", "जुड़ा है") : tr("Offline", "डिस्कनेक्ट"));
                headerConnPill.setBackground(bg(connected ? Color.parseColor("#16A34A") : Color.parseColor("#DC2626"), 0, 0, 12));
                headerConnPill.setTextColor(Color.WHITE);
            }
            boolean isUsb = "USB OTG".equals(connMode);
            String endpointLabel = isUsb ? tr("USB Cable", "USB केबल") : printerIp;
            if (statusTxt != null) {
                statusTxt.setText(printerName + " (" + endpointLabel + ")" + (statusDetail != null && !statusDetail.isEmpty() ? (" • " + statusDetail) : ""));
            }
            if (printerStatusCard != null) {
                printerStatusCard.setBackground(bg(
                        connected ? (darkUi ? Color.parseColor("#064E3B") : Color.parseColor("#ECFDF5"))
                                : (darkUi ? Color.parseColor("#450A0A") : Color.parseColor("#FEF2F2")),
                        connected ? Color.parseColor("#10B981") : Color.parseColor("#F87171"), dp(1.2f), 16));
            }
            if (printerLiveStatusTxt != null) {
                printerLiveStatusTxt.setText(connected ? tr("● Connected — Ready to Print", "● प्रिंटर जुड़ा हुआ है — तैयार")
                        : (isUsb ? tr("● Disconnected — USB Cable Not Found", "● प्रिंटर डिस्कनेक्ट है — USB केबल जोड़ें")
                        : tr("● Disconnected — Printer Offline", "● प्रिंटर बंद या ऑफलाइन है")));
                printerLiveStatusTxt.setTextColor(connected ? (darkUi ? Color.parseColor("#6EE7B7") : Color.parseColor("#047857"))
                        : (darkUi ? Color.parseColor("#FCA5A5") : Color.parseColor("#B91C1C")));
            }
            if (printerConnSubTxt != null) {
                printerConnSubTxt.setText(printerName + " • " + connMode + (isUsb ? "" : (" (" + printerIp + ")"))
                        + (statusDetail != null && !statusDetail.isEmpty() ? (" • " + statusDetail) : ""));
                printerConnSubTxt.setTextColor(darkUi ? Color.parseColor("#CBD5E1") : Color.parseColor("#475569"));
            }
            if (connectToggleBtn != null) {
                int[] ac = getAccentColors();
                if (connected) {
                    connectToggleBtn.setText(tr("Disconnect Printer", "प्रिंटर डिस्कनेक्ट करें"));
                    connectToggleBtn.setBackground(grad(Color.parseColor("#DC2626"), Color.parseColor("#EA580C"), 14));
                } else {
                    connectToggleBtn.setText(tr("Connect Printer", "प्रिंटर कनेक्ट करें"));
                    connectToggleBtn.setBackground(grad(ac[1], ac[2], 14));
                }
            }
        });
    }

    private void togglePrinterConnection() {
        if (printerConnected) {
            manuallyDisconnected = true;
            bindToWifiNetwork(false);
            stopAutoDiscovery();
            updatePrinterConnUi(false, tr("Manually disconnected", "डिस्कनेक्ट किया गया"));
            showCoolToast(tr("Printer disconnected", "प्रिंटर डिस्कनेक्ट कर दिया गया"));
        } else {
            manuallyDisconnected = false;
            startAutoDiscovery();
            showCoolToast(tr("Connecting to " + printerName + "...", printerName + " से जुड़ रहे हैं..."));
            autoSmartConnectPrinter();
            refreshPrinterTabLive();
        }
    }

    private void buildUi() {
        appWrapper = new FrameLayout(this);

        outerRoot = new LinearLayout(this);
        outerRoot.setOrientation(LinearLayout.VERTICAL);
        outerRoot.setBackgroundColor(Color.parseColor("#F4F7FC"));
        outerRoot.setLayoutParams(new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.MATCH_PARENT));

        // 1. SLIM EXPRESSIVE TOP HEADER (Accent-Aware Gradient)
        LinearLayout hdr = new LinearLayout(this);
        topHeaderBox = hdr;
        hdr.setOrientation(LinearLayout.VERTICAL);
        int[] initAc = getAccentColors();
        GradientDrawable hdrGrad = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                new int[]{initAc[0], initAc[1], initAc[2]});
        float rBot = dp(24);
        hdrGrad.setCornerRadii(new float[]{0, 0, 0, 0, rBot, rBot, rBot, rBot});
        hdr.setBackground(hdrGrad);
        hdr.setPadding(dp(16), dp(10), dp(16), dp(12));
        hdr.setElevation(dp(8));

        LinearLayout top = new LinearLayout(this);
        top.setGravity(Gravity.CENTER_VERTICAL);
        ImageView logoImg = new ImageView(this);
        logoImg.setImageBitmap(makeAmanLogoBitmap(dp(36)));
        logoImg.setContentDescription("Aman Print logo");
        LinearLayout.LayoutParams logoLp = new LinearLayout.LayoutParams(dp(36), dp(36));
        logoLp.setMargins(0, 0, dp(10), 0); logoImg.setLayoutParams(logoLp);
        top.addView(logoImg);

        TextView ttl = new TextView(this);
        ttl.setText("Aman Print");
        ttl.setSingleLine(true); ttl.setEllipsize(TextUtils.TruncateAt.END);
        ttl.setTextSize(19); ttl.setTypeface(null, Typeface.BOLD); ttl.setTextColor(Color.WHITE);
        ttl.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        top.addView(ttl);

        themeBtn = new Button(this);
        themeBtn.setText("Dark"); themeBtn.setAllCaps(false); themeBtn.setSingleLine(true); themeBtn.setTextSize(12); themeBtn.setTypeface(null, Typeface.BOLD);
        themeBtn.setContentDescription("Switch dark or light theme");
        themeBtn.setTextColor(Color.WHITE); themeBtn.setBackground(makeRippleBg(Color.parseColor("#26FFFFFF"), 0, 0, 16, Color.parseColor("#44FFFFFF")));
        themeBtn.setPadding(dp(12), dp(2), dp(12), dp(2)); themeBtn.setMinHeight(0); themeBtn.setMinimumHeight(0); themeBtn.setMinWidth(0); themeBtn.setMinimumWidth(0);
        LinearLayout.LayoutParams thLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(36));
        thLp.setMargins(0, 0, dp(6), 0); themeBtn.setLayoutParams(thLp);
        bounce(themeBtn); themeBtn.setOnClickListener(v -> toggleAppTheme());
        top.addView(themeBtn);

        langBtn = new Button(this);
        langBtn.setText(hindiUi ? "EN" : "हिंदी"); langBtn.setAllCaps(false); langBtn.setSingleLine(true); langBtn.setTextSize(12); langBtn.setTypeface(null, Typeface.BOLD);
        langBtn.setContentDescription("Switch English or Hindi language");
        langBtn.setTextColor(Color.WHITE); langBtn.setBackground(makeRippleBg(Color.parseColor("#26FFFFFF"), 0, 0, 16, Color.parseColor("#44FFFFFF")));
        langBtn.setPadding(dp(12), dp(2), dp(12), dp(2)); langBtn.setMinHeight(0); langBtn.setMinimumHeight(0); langBtn.setMinWidth(0); langBtn.setMinimumWidth(0);
        LinearLayout.LayoutParams lnLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(36));
        lnLp.setMargins(0, 0, dp(6), 0); langBtn.setLayoutParams(lnLp);
        bounce(langBtn); langBtn.setOnClickListener(v -> toggleLanguage());
        top.addView(langBtn);

        badgeTxt = new TextView(this);
        badgeTxt.setText("Wi-Fi"); badgeTxt.setSingleLine(true); badgeTxt.setTextSize(12); badgeTxt.setTypeface(null, Typeface.BOLD);
        badgeTxt.setContentDescription("Printer connection mode, tap to open Printer settings");
        badgeTxt.setTextColor(Color.parseColor("#0F172A")); badgeTxt.setBackground(bg(Color.parseColor("#E0F2FE"), 0, 0, 14));
        badgeTxt.setPadding(dp(10), dp(6), dp(10), dp(6));
        badgeTxt.setOnClickListener(v -> switchTab(2));
        top.addView(badgeTxt);
        hdr.addView(top);

        LinearLayout stRow = new LinearLayout(this);
        stRow.setOrientation(LinearLayout.HORIZONTAL);
        stRow.setGravity(Gravity.CENTER_VERTICAL);
        stRow.setContentDescription("Printer status bar, tap to manage printer connection");
        stRow.setBackground(makeRippleBg(Color.parseColor("#1FFFFFFF"), 0, 0, 14, Color.parseColor("#33FFFFFF")));
        stRow.setPadding(dp(12), dp(9), dp(12), dp(9));
        LinearLayout.LayoutParams stLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        stLp.setMargins(0, dp(8), 0, 0); stRow.setLayoutParams(stLp);
        bounce(stRow);
        stRow.setOnClickListener(v -> switchTab(2));

        statusDot = new View(this);
        statusDot.setBackground(bg(Color.parseColor("#4ADE80"), 0, 0, 6));
        LinearLayout.LayoutParams dotLp = new LinearLayout.LayoutParams(dp(10), dp(10));
        dotLp.setMargins(0, 0, dp(8), 0);
        statusDot.setLayoutParams(dotLp);
        stRow.addView(statusDot);
        startStatusDotPulse(statusDot);

        statusTxt = new TextView(this);
        statusTxt.setText(printerName + " (" + printerIp + ")");
        statusTxt.setSingleLine(true); statusTxt.setEllipsize(TextUtils.TruncateAt.END);
        statusTxt.setTextSize(13); statusTxt.setTextColor(Color.parseColor("#F1F5F9"));
        statusTxt.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        stRow.addView(statusTxt);

        headerConnPill = new TextView(this);
        headerConnPill.setText(tr("Checking", "जाँच..."));
        headerConnPill.setSingleLine(true); headerConnPill.setTextSize(12); headerConnPill.setTypeface(null, Typeface.BOLD);
        headerConnPill.setTextColor(Color.WHITE);
        headerConnPill.setBackground(bg(Color.parseColor("#475569"), 0, 0, 12));
        headerConnPill.setPadding(dp(9), dp(4), dp(9), dp(4));
        LinearLayout.LayoutParams hcpLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        hcpLp.setMargins(dp(6), 0, 0, 0); headerConnPill.setLayoutParams(hcpLp);
        stRow.addView(headerConnPill);
        hdr.addView(stRow);
        outerRoot.addView(hdr);

        // 2. 3-TAB CONTAINER (Home/Workspace | Tools | Printer)
        tabContainer = new FrameLayout(this);
        tabContainer.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, 0, 1f));

        // ===================== TAB 0: DYNAMIC HOME & FOCUSED PRINT WORKSPACE =====================
        ScrollView homeSv = new ScrollView(this);
        homeSv.setVerticalScrollBarEnabled(false);
        mainScroll = homeSv;
        rootBox = new LinearLayout(this);
        rootBox.setOrientation(LinearLayout.VERTICAL);
        rootBox.setPadding(dp(14), dp(10), dp(14), dp(18));
        homeSv.addView(rootBox);
        tabViews[0] = homeSv;
        tabContainer.addView(homeSv);

        // Silent Auto-Update Banner
        updateBannerBox = new LinearLayout(this);
        updateBannerBox.setOrientation(LinearLayout.HORIZONTAL);
        updateBannerBox.setGravity(Gravity.CENTER_VERTICAL);
        updateBannerBox.setBackground(grad(Color.parseColor("#0F766E"), Color.parseColor("#0284C7"), 14));
        updateBannerBox.setPadding(dp(12), dp(9), dp(10), dp(9));
        LinearLayout.LayoutParams ubLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        ubLp.setMargins(0, 0, 0, dp(8)); updateBannerBox.setLayoutParams(ubLp);
        updateBannerBox.setVisibility(View.GONE);
        updateBannerTxt = new TextView(this);
        updateBannerTxt.setText("New Aman Print update available • Tap to install");
        updateBannerTxt.setTextColor(Color.WHITE); updateBannerTxt.setTextSize(12); updateBannerTxt.setTypeface(null, Typeface.BOLD);
        updateBannerTxt.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        updateBannerBox.addView(updateBannerTxt);
        updateBannerBox.setOnClickListener(v -> {
            if (!pendingUpdateUrl.isEmpty()) {
                try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(pendingUpdateUrl))); } catch (Exception ignored) {}
            }
        });
        updateBannerBox.addView(makeSmallChip("✕", "#33FFFFFF", "#FFFFFF", v -> updateBannerBox.setVisibility(View.GONE)));
        rootBox.addView(updateBannerBox);

        // --- A. CLEAN EMPTY DASHBOARD ---
        emptyDashBox = new LinearLayout(this);
        emptyDashBox.setOrientation(LinearLayout.VERTICAL);

        LinearLayout heroCard = card();
        heroCard.setPadding(dp(16), dp(18), dp(16), dp(16));

        TextView heroTitle = bindTr(new TextView(this), "What do you want to print?", "आज क्या प्रिंट करना है?");
        heroTitle.setTextSize(17); heroTitle.setTypeface(null, Typeface.BOLD);
        heroTitle.setTextColor(Color.parseColor("#0F172A"));
        heroCard.addView(heroTitle);

        TextView heroSub = bindTr(new TextView(this), "Open any PDF or Photo — or scan cleanly with AI.", "कोई भी PDF/फ़ोटो चुनें या AI से साफ़ स्कैन करें।");
        heroSub.setTextSize(12); heroSub.setTextColor(Color.parseColor("#64748B"));
        heroSub.setPadding(0, dp(3), 0, dp(14));
        heroSub.setTag("sub_text");
        heroCard.addView(heroSub);

        Button openHeroBtn = bindTr(new Button(this), "Open PDF or Photo", "PDF या फ़ोटो खोलें");
        openHeroBtnRef = openHeroBtn;
        openHeroBtn.setAllCaps(false); openHeroBtn.setTextSize(15); openHeroBtn.setTypeface(null, Typeface.BOLD);
        openHeroBtn.setTextColor(Color.WHITE);
        openHeroBtn.setBackground(grad(Color.parseColor("#1D4ED8"), Color.parseColor("#0284C7"), 16));
        openHeroBtn.setCompoundDrawablesWithIntrinsicBounds(makeVectorIcon(1, Color.WHITE), null, null, null);
        openHeroBtn.setCompoundDrawablePadding(dp(10));
        openHeroBtn.setPadding(dp(18), 0, dp(18), 0);
        openHeroBtn.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(54)));
        bounce(openHeroBtn);
        openHeroBtn.setOnClickListener(v -> { pickTarget = 0; picker.launch(new String[]{"application/pdf", "image/*"}); });
        heroCard.addView(openHeroBtn);

        LinearLayout heroPair = new LinearLayout(this); heroPair.setPadding(0, dp(10), 0, 0);
        heroPair.addView(makeHeroActionTile("AI Smart Scan", "AI स्मार्ट स्कैन", "Auto-crop & clean", "ऑटो क्रॉप व साफ़", 3, "#DCFCE7", "#15803D", "#064E3B", "#6EE7B7", v -> launchAiSmartScan(false)));
        gap(heroPair, 10);
        heroPair.addView(makeHeroActionTile("1-Tap Xerox", "1-टैप ज़ेरॉक्स", "Instant photocopy", "तुरंत फ़ोटोकॉपी", 7, "#FEF3C7", "#B45309", "#451A03", "#FCD34D", v -> launchAiSmartScan(true)));
        heroCard.addView(heroPair);
        emptyDashBox.addView(heroCard);

        emptyDashBox.addView(bindTr(makeSectionHeading("Quick Shortcuts"), "Quick Shortcuts", "त्वरित शॉर्टकट"));
        HorizontalScrollView scScroll = new HorizontalScrollView(this);
        scScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout scStrip = new LinearLayout(this); scStrip.setOrientation(LinearLayout.HORIZONTAL); scStrip.setPadding(0, dp(2), 0, dp(6));
        scStrip.addView(makeThemedShortcutPill("Printer Scan", "प्रिंटर स्कैन", "#CFFAFE", "#0E7490", "#083344", "#67E8F9", v -> openPrinterScannerDialog()));
        scStrip.addView(makeThemedShortcutPill("ID Card Auto", "ID कार्ड ऑटो", "#FEF3C7", "#92400E", "#451A03", "#FCD34D", v -> idDialog()));
        scStrip.addView(makeThemedShortcutPill("Passport Sheet", "पासपोर्ट शीट", "#FCE7F3", "#BE185D", "#500724", "#F9A8D4", v -> startPassportSheet()));
        scStrip.addView(makeThemedShortcutPill("Unlock PDF", "PDF अनलॉक", "#FEE2E2", "#B91C1C", "#450A0A", "#FCA5A5", v -> { unlockedPdfPickMode = 1; picker.launch(new String[]{"application/pdf"}); }));
        scStrip.addView(makeThemedShortcutPill("Web Print", "वेब प्रिंट", "#E0F2FE", "#0369A1", "#0C4A6E", "#7DD3FC", v -> openInAppWebBrowserPrint("https://www.google.com")));
        scStrip.addView(makeThemedShortcutPill("Templates", "टेम्पलेट्स", "#EDE9FE", "#6D28D9", "#2E1065", "#C4B5FD", v -> openTemplatesDialog()));
        scScroll.addView(scStrip);
        emptyDashBox.addView(scScroll);

        LinearLayout recCard = card();
        recCard.addView(bindTr(secTitle("Jump Back In (Recent)"), "Jump Back In (Recent)", "हाल की फ़ाइलें"));
        recentRowBox = new LinearLayout(this);
        recentRowBox.setOrientation(LinearLayout.HORIZONTAL);
        recCard.addView(recentRowBox);
        emptyDashBox.addView(recCard);

        rootBox.addView(emptyDashBox);

        // --- B. FOCUSED PRINT WORKSPACE ---
        workspaceBox = new LinearLayout(this);
        workspaceBox.setOrientation(LinearLayout.VERTICAL);
        workspaceBox.setVisibility(View.GONE);

        LinearLayout pCard = card();
        LinearLayout pTop = new LinearLayout(this); pTop.setGravity(Gravity.CENTER_VERTICAL);
        pageTxt = new TextView(this);
        pageTxt.setText(tr("Document Preview", "डॉक्यूमेंट प्रीव्यू"));
        pageTxt.setSingleLine(true); pageTxt.setEllipsize(TextUtils.TruncateAt.END);
        pageTxt.setTextSize(13); pageTxt.setTypeface(null, Typeface.BOLD); pageTxt.setTextColor(Color.parseColor("#0F172A"));
        pageTxt.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        pTop.addView(pageTxt);

        Button dragQuickBtn = bindTr(makeSmallChip("Drag", "#DBEAFE", "#1D4ED8", v -> openDragPhotoCanvasSheet(rawBmp, 0, -1, 0)), "Drag", "ड्रैग");
        pTop.addView(dragQuickBtn);

        Button editQuickBtn = bindTr(makeSmallChip("Edit", "#EDE9FE", "#6D28D9", v -> openStudioBottomSheet()), "Edit", "एडिट");
        pTop.addView(editQuickBtn);

        allPagesBtn = makeSmallChip("Pages", "#EFF6FF", "#1D4ED8", v -> openAllPagesListDialog());
        allPagesBtn.setVisibility(View.GONE); pTop.addView(allPagesBtn);

        batchScanBtn = makeSmallChip("Scan (0)", "#CCFBF1", "#0F766E", v -> openScanBatchDialog());
        batchScanBtn.setVisibility(View.GONE); pTop.addView(batchScanBtn);

        zoomPreviewBtn = makeSmallChip("Zoom", "#E0F2FE", "#0F5A9C", v -> openZoomInspector(curPage));
        zoomPreviewBtn.setVisibility(View.GONE); pTop.addView(zoomPreviewBtn);

        clearDocBtn = makeSmallChip("✕", "#FEE2E2", "#991B1B", v -> clearWorkspaceForNewPrint());
        clearDocBtn.setVisibility(View.GONE); pTop.addView(clearDocBtn);
        pCard.addView(pTop);

        paperMetaTxt = new TextView(this);
        paperMetaTxt.setText("Live Paper Preview • A4 • Portrait • Full Color");
        paperMetaTxt.setTextSize(12); paperMetaTxt.setTextColor(Color.parseColor("#64748B"));
        paperMetaTxt.setPadding(0, dp(3), 0, dp(6));
        pCard.addView(paperMetaTxt);

        previewImg = new ImageView(this);
        previewImg.setContentDescription("Document print preview, tap to zoom");
        previewImg.setMinimumHeight(dp(230)); previewImg.setMaxHeight(dp(340)); previewImg.setAdjustViewBounds(true);
        previewImg.setBackground(bg(Color.parseColor("#E6ECF5"), Color.parseColor("#CBD5E1"), dp(1), 16));
        previewImg.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
        bounce(previewImg);
        previewImg.setOnClickListener(v -> openZoomInspector(curPage));
        pCard.addView(previewImg);

        HorizontalScrollView thumbScroll = new HorizontalScrollView(this);
        thumbScroll.setHorizontalScrollBarEnabled(false);
        thumbStripBox = new LinearLayout(this);
        thumbStripBox.setOrientation(LinearLayout.HORIZONTAL);
        thumbStripBox.setPadding(0, dp(8), 0, dp(2));
        thumbScroll.addView(thumbStripBox);
        pCard.addView(thumbScroll);

        idToolsRow1 = new LinearLayout(this); idToolsRow1.setOrientation(LinearLayout.HORIZONTAL); idToolsRow1.setPadding(0, dp(8), 0, 0); idToolsRow1.setVisibility(View.GONE);
        idToolsRow1.addView(cleanBtn("Side-by-Side (CKYC)", "#FEF3C7", "#92400E", v -> applyIdSplitPreset(0)));
        gap(idToolsRow1, 8);
        idToolsRow1.addView(cleanBtn("e-Aadhaar / e-PAN", "#E0F2FE", "#075985", v -> applyIdSplitPreset(1)));
        pCard.addView(idToolsRow1);

        idToolsRow2 = new LinearLayout(this); idToolsRow2.setOrientation(LinearLayout.HORIZONTAL); idToolsRow2.setPadding(0, dp(6), 0, 0); idToolsRow2.setVisibility(View.GONE);
        idToolsRow2.addView(cleanBtn("Swap F/B", "#F1F5F9", "#334155", v -> { Bitmap t = idFront; idFront = idBack; idBack = t; buildIdSheet(); }));
        gap(idToolsRow2, 6);
        idToolsRow2.addView(cleanBtn("Mask ID", "#FCE7F3", "#9D174D", v -> { maskIdDigits = !maskIdDigits; buildIdSheet(); showCoolToast(maskIdDigits ? "ID Digits Masked" : "Mask Removed"); }));
        gap(idToolsRow2, 6);
        idToolsRow2.addView(cleanBtn("Crop / +2nd", "#DCFCE7", "#166534", v -> openIdAdjustMenu()));
        pCard.addView(idToolsRow2);

        LinearLayout saveRow = new LinearLayout(this); saveRow.setPadding(0, dp(8), 0, 0);
        saveRow.addView(bindTr(iconTile("Save JPG", 8, "#DCFCE7", "#166534", v -> saveCurrentAsJpg()), "Save JPG", "JPG सेव"));
        gap(saveRow, 8);
        saveRow.addView(bindTr(iconTile("Save PDF", 8, "#DBEAFE", "#1E40AF", v -> saveCurrentAsPdf()), "Save PDF", "PDF सेव"));
        pCard.addView(saveRow);
        workspaceBox.addView(pCard);

        LinearLayout sumCard = card();
        sumCard.setPadding(dp(12), dp(10), dp(12), dp(10));
        HorizontalScrollView sumScroll = new HorizontalScrollView(this);
        sumScroll.setHorizontalScrollBarEnabled(false);
        quickSummaryStrip = new LinearLayout(this);
        quickSummaryStrip.setOrientation(LinearLayout.HORIZONTAL);
        sumScroll.addView(quickSummaryStrip);
        sumCard.addView(sumScroll);
        workspaceBox.addView(sumCard);

        smartAutoCard = card();
        smartAutoCard.setVisibility(View.GONE);
        smartAutoTitle = new TextView(this);
        smartAutoTitle.setText("Smart Auto Actions");
        smartAutoTitle.setTextSize(13); smartAutoTitle.setTypeface(null, Typeface.BOLD); smartAutoTitle.setTextColor(Color.parseColor("#2563EB"));
        smartAutoTitle.setPadding(0, 0, 0, dp(8));
        smartAutoCard.addView(smartAutoTitle);
        HorizontalScrollView smartScroll = new HorizontalScrollView(this);
        smartScroll.setHorizontalScrollBarEnabled(false);
        smartAutoStrip = new LinearLayout(this);
        smartAutoStrip.setOrientation(LinearLayout.HORIZONTAL);
        smartScroll.addView(smartAutoStrip);
        smartAutoCard.addView(smartScroll);
        workspaceBox.addView(smartAutoCard);

        rootBox.addView(workspaceBox);

        // ===================== TAB 1: FILTERABLE VISUAL TOOLS HUB =====================
        ScrollView toolsSv = new ScrollView(this);
        toolsSv.setVerticalScrollBarEnabled(false);
        toolsSv.setVisibility(View.GONE);
        LinearLayout toolsRoot = new LinearLayout(this);
        toolsRoot.setOrientation(LinearLayout.VERTICAL);
        toolsRoot.setPadding(dp(14), dp(10), dp(14), dp(20));
        toolsSv.addView(toolsRoot);
        tabViews[1] = toolsSv;
        tabContainer.addView(toolsSv);

        HorizontalScrollView fScroll = new HorizontalScrollView(this);
        fScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout fBar = new LinearLayout(this);
        fBar.setOrientation(LinearLayout.HORIZONTAL);
        fBar.setPadding(0, dp(2), 0, dp(10));
        String[] filterEn = {"All", "PDF", "Photo & AI", "ID & Exam", "Templates & QR"};
        String[] filterHi = {"सभी", "PDF", "फ़ोटो व AI", "ID व परीक्षा", "टेम्पलेट व QR"};
        toolFilterBtns.clear();
        for (int i = 0; i < filterEn.length; i++) {
            final int fi = i;
            Button fb = bindTr(new Button(this), filterEn[i], filterHi[i]);
            fb.setAllCaps(false); fb.setSingleLine(true); fb.setTextSize(12); fb.setTypeface(null, Typeface.BOLD);
            fb.setPadding(dp(14), 0, dp(14), 0); fb.setMinHeight(0); fb.setMinimumHeight(0); fb.setMinWidth(0); fb.setMinimumWidth(0); fb.setStateListAnimator(null);
            LinearLayout.LayoutParams flp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(34));
            flp.setMargins(0, 0, dp(7), 0); fb.setLayoutParams(flp);
            bounce(fb);
            fb.setOnClickListener(v -> applyToolFilter(fi));
            toolFilterBtns.add(fb);
            fBar.addView(fb);
        }
        fScroll.addView(fBar);
        toolsRoot.addView(fScroll);

        toolsGridBox = new LinearLayout(this);
        toolsGridBox.setOrientation(LinearLayout.VERTICAL);
        toolsRoot.addView(toolsGridBox);

        toolRows.clear();
        addCategorizedToolRow(toolsGridBox, 2,
                makeToolCard("Printer Glass Scan", "प्रिंटर ग्लास स्कैन", "HP 589 Pro Flatbed Studio", "HP 589 प्रो स्कैनर स्टूडियो", 2, "#CFFAFE", "#0E7490", v -> openPrinterScannerDialog()),
                makeToolCard("AI Smart Scan", "AI स्मार्ट स्कैन", "Auto-crop & finger erase", "ऑटो-क्रॉप व साफ़ स्कैन", 3, "#DCFCE7", "#15803D", v -> launchAiSmartScan(false)));
        addCategorizedToolRow(toolsGridBox, 2,
                makeToolCard("1-Tap Xerox", "1-टैप ज़ेरॉक्स", "Instant B&W photocopy", "तुरंत साफ़ फ़ोटोकॉपी", 7, "#FEF3C7", "#B45309", v -> launchAiSmartScan(true)),
                makeToolCard("Photo Studio", "फ़ोटो स्टूडियो", "Light, Tone, Crop, Sign", "लाइट, टोन, क्रॉप व साइन", 9, "#F3E8FF", "#7E22CE", v -> openStudioBottomSheet()));
        addCategorizedToolRow(toolsGridBox, 3,
                makeToolCard("ID Card Auto", "ID कार्ड ऑटो", "Front + Back on 1 sheet", "आगे + पीछे 1 पेज पर", 4, "#FEF3C7", "#B45309", v -> idDialog()),
                makeToolCard("Passport Sheet", "पासपोर्ट शीट", "1 to 30 photos on A4/4x6", "A4/4x6 पर 1 से 30 फ़ोटो", 5, "#FCE7F3", "#BE185D", v -> {
                    if (rawBmp != null && pdfRen == null) openPassportCustomDialog(rawBmp); else startPassportSheet();
                }));
        addCategorizedToolRow(toolsGridBox, 3,
                makeToolCard("Exam Photo+Sign", "परीक्षा फ़ोटो+साइन", "Govt form 50KB & 20KB", "फॉर्म के लिए 50KB व 20KB", 8, "#DCFCE7", "#15803D", v -> openExamFormWizard()),
                makeToolCard("Photo KB Shrink", "फ़ोटो KB कम करें", "Under 50 / 100 / 200 KB", "50 / 100 / 200 KB में सेव", 8, "#E0F2FE", "#0369A1", v -> openPhotoKbCompressDialog()));
        addCategorizedToolRow(toolsGridBox, 2,
                makeToolCard("AI BG Cutout", "AI बैकग्राउंड बदलें", "ML Kit person cutout", "स्टूडियो बैकग्राउंड कटआउट", 9, "#EDE9FE", "#6D28D9", v -> {
                    if (rawBmp == null) { showCoolToast(tr("Select a photo first!", "पहले कोई फ़ोटो चुनें!")); pickTarget = 0; picker.launch(new String[]{"image/*"}); }
                    else openAiBackgroundCutoutDialog();
                }),
                makeToolCard("AI OCR Scanner", "AI टेक्स्ट स्कैनर", "Read Hindi & English text", "हिंदी व इंग्लिश टेक्स्ट पढ़ें", 1, "#FFEDD5", "#C2410C", v -> openAiOcrDialog()));
        addCategorizedToolRow(toolsGridBox, 1,
                makeToolCard("Unlock PDF", "PDF अनलॉक करें", "Open & remove password", "पासवर्ड हटाकर खोलें", 1, "#FEE2E2", "#B91C1C", v -> { unlockedPdfPickMode = 1; picker.launch(new String[]{"application/pdf"}); }),
                makeToolCard("Photos to PDF", "फ़ोटो से PDF", "Combine images into PDF", "कई फ़ोटो से 1 PDF बनाएँ", 5, "#DBEAFE", "#1D4ED8", v -> { multiPickMode = 1; multiPicker.launch(new String[]{"image/*"}); }));
        addCategorizedToolRow(toolsGridBox, 1,
                makeToolCard("Merge PDFs", "PDF जोड़ें", "Join 2 or more PDFs", "2 या ज़्यादा PDF मिलाएँ", 1, "#E0E7FF", "#4338CA", v -> { multiPickMode = 2; multiPicker.launch(new String[]{"application/pdf"}); }),
                makeToolCard("Compress PDF", "PDF साइज़ कम करें", "Shrink for form upload", "ऑनलाइन अपलोड के लिए छोटा करें", 8, "#CCFBF1", "#0F766E", v -> openCompressPdfDialog()));
        addCategorizedToolRow(toolsGridBox, 1,
                makeToolCard("PDF to JPG", "PDF से JPG", "Export pages to Gallery", "सभी पेज गैलरी में सेव करें", 3, "#FEF9C3", "#A16207", v -> exportPdfPagesAsJpgs()),
                makeToolCard("Page Manager", "पेज मैनेजर", "Cut, Copy, Delete, Reorder", "कट, कॉपी, डिलीट व क्रम बदलें", 9, "#F3E8FF", "#7E22CE", v -> {
                    if (pdfRen == null) showCoolToast(tr("Open a PDF first to manage pages!", "पेज मैनेज करने के लिए पहले PDF खोलें!")); else openAllPagesListDialog();
                }));
        addCategorizedToolRow(toolsGridBox, 4,
                makeToolCard("Paper Templates", "पेपर टेम्पलेट्स", "Ruled, Graph, Border A4", "रूल्ड, ग्राफ़ व बॉर्डर पेज", 1, "#EDE9FE", "#5B21B6", v -> openTemplatesDialog()),
                makeToolCard("UPI QR Poster", "UPI QR पोस्टर", "300 DPI Scan & Pay sheet", "दुकान के लिए पेमेंट QR", 5, "#DCFCE7", "#166534", v -> openUpiQrDialog()));
        addCategorizedToolRow(toolsGridBox, 4,
                makeToolCard("Wi-Fi QR Card", "Wi-Fi QR कार्ड", "Guests scan to join Wi-Fi", "स्कैन करते ही Wi-Fi जुड़े", 5, "#DBEAFE", "#1E40AF", v -> openWifiQrDialog()),
                makeToolCard("Custom Link QR", "कस्टम लिंक QR", "Website or text QR poster", "वेबसाइट या टेक्स्ट QR बनाएँ", 5, "#F3E8FF", "#6D28D9", v -> openCustomQrDialog()));
        addCategorizedToolRow(toolsGridBox, 4,
                makeToolCard("Web & Admit Card", "वेब व एडमिट कार्ड", "Browse & capture to print", "ब्राउज़र से सीधा प्रिंट करें", 2, "#E0F2FE", "#0369A1", v -> openInAppWebBrowserPrint("https://www.google.com")),
                makeToolCard("Download URL", "लिंक से डाउनलोड", "Print direct PDF/JPG link", "डायरेक्ट लिंक प्रिंट करें", 8, "#ECFEFF", "#0E7490", v -> openDirectUrlDownloadDialog()));

        applyToolFilter(0);

        // ===================== TAB 2: PRINTER, VERTICAL INK TANKS & HISTORY =====================
        ScrollView printerSv = new ScrollView(this);
        printerSv.setVerticalScrollBarEnabled(false);
        printerSv.setVisibility(View.GONE);
        LinearLayout printerRoot = new LinearLayout(this);
        printerRoot.setOrientation(LinearLayout.VERTICAL);
        printerRoot.setPadding(dp(14), dp(10), dp(14), dp(20));
        printerSv.addView(printerRoot);
        tabViews[2] = printerSv;
        tabContainer.addView(printerSv);

        LinearLayout connCard = card();
        connCard.addView(bindTr(secTitle("Printer Connection"), "Printer Connection", "प्रिंटर कनेक्शन"));

        // Live Connected / Disconnected Status Hero Box
        printerStatusCard = new LinearLayout(this);
        printerStatusCard.setOrientation(LinearLayout.VERTICAL);
        printerStatusCard.setTag("keep_tint");
        printerStatusCard.setBackground(bg(Color.parseColor("#ECFDF5"), Color.parseColor("#10B981"), dp(1.2f), 16));
        printerStatusCard.setPadding(dp(14), dp(12), dp(14), dp(12));
        LinearLayout.LayoutParams pscLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        pscLp.setMargins(0, 0, 0, dp(10));
        printerStatusCard.setLayoutParams(pscLp);

        printerLiveStatusTxt = new TextView(this);
        printerLiveStatusTxt.setText(tr("● Checking connection...", "● कनेक्शन जाँचा जा रहा है..."));
        printerLiveStatusTxt.setTextSize(14); printerLiveStatusTxt.setTypeface(null, Typeface.BOLD);
        printerLiveStatusTxt.setTextColor(Color.parseColor("#047857"));
        printerStatusCard.addView(printerLiveStatusTxt);

        printerConnSubTxt = new TextView(this);
        printerConnSubTxt.setText(printerName + " • " + connMode + " (" + printerIp + ")");
        printerConnSubTxt.setTextSize(12); printerConnSubTxt.setTextColor(Color.parseColor("#475569"));
        printerConnSubTxt.setPadding(0, dp(3), 0, dp(10));
        printerStatusCard.addView(printerConnSubTxt);

        connectToggleBtn = new Button(this);
        connectToggleBtn.setText(tr("Connect Printer", "प्रिंटर कनेक्ट करें"));
        connectToggleBtn.setAllCaps(false); connectToggleBtn.setTextSize(13); connectToggleBtn.setTypeface(null, Typeface.BOLD);
        connectToggleBtn.setTextColor(Color.WHITE);
        connectToggleBtn.setBackground(grad(initAc[1], initAc[2], 14));
        connectToggleBtn.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(42)));
        bounce(connectToggleBtn);
        connectToggleBtn.setOnClickListener(v -> togglePrinterConnection());
        printerStatusCard.addView(connectToggleBtn);
        connCard.addView(printerStatusCard);

        LinearLayout mBar = new LinearLayout(this);
        mBar.setTag("keep_tint");
        mBar.setBackground(bg(Color.parseColor("#0F172A"), 0, 0, 14));
        mBar.setPadding(dp(3), dp(3), dp(3), dp(3));
        String[] modes = {"Wi-Fi", "Wi-Fi Direct", "USB OTG"};
        for (int i = 0; i < 3; i++) {
            final String m = modes[i];
            Button b = new Button(this);
            b.setText(m); b.setAllCaps(false); b.setSingleLine(true); b.setTextSize(12); b.setTypeface(null, Typeface.BOLD);
            b.setStateListAnimator(null); b.setPadding(dp(2), 0, dp(2), 0); b.setMinHeight(0); b.setMinimumHeight(0);
            b.setLayoutParams(new LinearLayout.LayoutParams(0, dp(38), 1f));
            bounce(b); b.setOnClickListener(v -> setMode(m));
            modeBtns[i] = b; mBar.addView(b);
        }
        connCard.addView(mBar);
        refreshModeUi();

        LinearLayout connBtns = new LinearLayout(this); connBtns.setPadding(0, dp(10), 0, 0);
        connBtns.addView(bindTr(cleanBtn("Wi-Fi Settings", "#E0F2FE", "#0369A1", v -> {
            try { startActivity(new Intent(Settings.ACTION_WIFI_SETTINGS)); }
            catch (Exception e) { showCoolToast("Open phone Wi-Fi settings"); }
        }), "Wi-Fi Settings", "Wi-Fi सेटिंग्स"));
        gap(connBtns, 8);
        connBtns.addView(bindTr(cleanBtn("Manage Printers", "#F1F5F9", "#0F172A", v -> openPrinterManagerDialog()), "Manage Printers", "प्रिंटर मैनेज"));
        connCard.addView(connBtns);
        printerRoot.addView(connCard);

        // App Color Theme Switcher Card (4 Expressive Color Palettes!)
        LinearLayout themeCard = card();
        themeCard.addView(bindTr(secTitle("App Color Theme"), "App Color Theme", "ऐप कलर थीम"));
        LinearLayout acRow = new LinearLayout(this);
        acRow.setTag("keep_tint");
        String[] acNames = {"Ocean", "Emerald", "Violet", "Coral"};
        for (int i = 0; i < 4; i++) {
            final int ai = i;
            Button ab = new Button(this);
            ab.setText(acNames[i]); ab.setAllCaps(false); ab.setSingleLine(true); ab.setTextSize(12); ab.setTypeface(null, Typeface.BOLD);
            ab.setPadding(dp(4), 0, dp(4), 0); ab.setMinHeight(0); ab.setMinimumHeight(0); ab.setStateListAnimator(null);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(36), 1f);
            if (i < 3) lp.setMargins(0, 0, dp(6), 0);
            ab.setLayoutParams(lp);
            bounce(ab); ab.setOnClickListener(v -> setAccentTheme(ai));
            accentBtns[i] = ab; acRow.addView(ab);
        }
        refreshAccentPickerUi();
        themeCard.addView(acRow);
        printerRoot.addView(themeCard);

        LinearLayout inkCard = card();
        LinearLayout inkHdr = new LinearLayout(this); inkHdr.setGravity(Gravity.CENTER_VERTICAL);
        TextView inkH = bindTr(secTitle("Live Ink Tanks (K • C • M • Y)"), "Live Ink Tanks (K • C • M • Y)", "लाइव इंक टैंक (K • C • M • Y)");
        inkH.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        inkHdr.addView(inkH);
        inkHdr.addView(bindTr(makeSmallChip("Refresh", "#E0F2FE", "#0369A1", v -> refreshPrinterTabLive()), "Refresh", "रिफ्रेश"));
        inkCard.addView(inkHdr);

        printerInkBox = new LinearLayout(this);
        printerInkBox.setOrientation(LinearLayout.HORIZONTAL);
        printerInkBox.setGravity(Gravity.CENTER);
        printerInkBox.setPadding(0, dp(8), 0, dp(10));
        inkCard.addView(printerInkBox);

        LinearLayout hwRow1 = new LinearLayout(this); hwRow1.setPadding(0, dp(4), 0, 0);
        hwRow1.addView(iconTile("Nozzle Check", 6, "#DCFCE7", "#166534", v -> printNozzleCheckPage()));
        gap(hwRow1, 8);
        hwRow1.addView(iconTile("HP EWS & PIN", 9, "#F3E8FF", "#6D28D9", v -> openInkAndDashboard()));
        inkCard.addView(hwRow1);

        LinearLayout hwRow2 = new LinearLayout(this); hwRow2.setPadding(0, dp(8), 0, 0);
        hwRow2.addView(iconTile("Cleaning Guide", 1, "#FEF3C7", "#92400E", v -> openHelpAndCleaningDialog()));
        gap(hwRow2, 8);
        hwRow2.addView(iconTile("Check Update", 8, "#FFEDD5", "#C2410C", v -> checkAppUpdateFromGitHub()));
        inkCard.addView(hwRow2);
        printerRoot.addView(inkCard);

        LinearLayout histCard = card();
        LinearLayout histHdr = new LinearLayout(this); histHdr.setGravity(Gravity.CENTER_VERTICAL);
        TextView histTitle = bindTr(secTitle("Presets & Reprint History"), "Presets & Reprint History", "प्रीसेट व प्रिंट हिस्ट्री");
        histTitle.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        histHdr.addView(histTitle);
        histHdr.addView(bindTr(makeSmallChip("+ Save Preset", "#DBEAFE", "#1D4ED8", v -> openPresetsAndHistoryDialog()), "+ Save Preset", "+ प्रीसेट सेव"));
        histCard.addView(histHdr);

        printerPresetBox = new LinearLayout(this); printerPresetBox.setOrientation(LinearLayout.VERTICAL);
        histCard.addView(printerPresetBox);

        printerHistoryBox = new LinearLayout(this); printerHistoryBox.setOrientation(LinearLayout.VERTICAL);
        histCard.addView(printerHistoryBox);
        printerRoot.addView(histCard);

        // V5.3 About, Version, Privacy & Help Card (In-App Transparency)
        LinearLayout aboutCard = card();
        aboutCard.addView(bindTr(secTitle("About & Privacy"), "About & Privacy", "ऐप जानकारी व प्राइवेसी"));

        TextView verTv = new TextView(this);
        verTv.setText("Aman Print v" + getInstalledVersionName() + " • " + tr("No ads, no account", "कोई विज्ञापन नहीं, कोई अकाउंट नहीं"));
        verTv.setTextSize(13); verTv.setTypeface(null, Typeface.BOLD);
        verTv.setTextColor(Color.parseColor("#0F172A"));
        aboutCard.addView(verTv);

        TextView privTv = bindTr(new TextView(this),
                "Your PDFs, photos and scans stay on your phone and are never uploaded to any Aman Print server. Optional AI tools (Smart Scan, Cutout, OCR) use on-device Google ML Kit.",
                "आपकी PDF, फ़ोटो और स्कैन आपके फोन में ही रहते हैं और किसी Aman Print सर्वर पर अपलोड नहीं होते। वैकल्पिक AI टूल्स फोन पर Google ML Kit से चलते हैं।");
        privTv.setTextSize(12); privTv.setTag("sub_text");
        privTv.setTextColor(Color.parseColor("#64748B"));
        privTv.setPadding(0, dp(4), 0, dp(10));
        aboutCard.addView(privTv);

        LinearLayout helpRow = new LinearLayout(this);
        helpRow.addView(bindTr(iconTile("3-Step Guide", 1, "#DBEAFE", "#1D4ED8", v -> openOnboardingGuideSheet()), "3-Step Guide", "3-स्टेप गाइड"));
        gap(helpRow, 8);
        helpRow.addView(bindTr(iconTile("Printer Help", 7, "#DCFCE7", "#15803D", v -> openHelpAndCleaningDialog()), "Printer Help", "प्रिंटर मदद"));
        aboutCard.addView(helpRow);
        printerRoot.addView(aboutCard);

        outerRoot.addView(tabContainer);

        // 3. FLOATING PRINT ACTION BAR (Visible ONLY when a document is loaded!)
        stickyBar = new LinearLayout(this);
        stickyBar.setOrientation(LinearLayout.HORIZONTAL);
        stickyBar.setGravity(Gravity.CENTER_VERTICAL);
        stickyBar.setBackgroundColor(Color.WHITE);
        stickyBar.setPadding(dp(12), dp(8), dp(12), dp(8));
        stickyBar.setElevation(dp(10));
        stickyBar.setVisibility(View.GONE);

        estBadgeTxt = new TextView(this);
        estBadgeTxt.setText("1 Copy • 1 Pg");
        estBadgeTxt.setVisibility(View.GONE);

        Button settingsSheetBtn = bindTr(new Button(this), "Settings", "सेटिंग्स");
        settingsSheetBtn.setAllCaps(false); settingsSheetBtn.setSingleLine(true); settingsSheetBtn.setTextSize(13); settingsSheetBtn.setTypeface(null, Typeface.BOLD);
        settingsSheetBtn.setTextColor(Color.parseColor("#1D4ED8"));
        settingsSheetBtn.setBackground(makeRippleBg(Color.parseColor("#DBEAFE"), 0, 0, 14, Color.parseColor("#221D4ED8")));
        settingsSheetBtn.setCompoundDrawablesWithIntrinsicBounds(makeVectorIcon(9, Color.parseColor("#1D4ED8")), null, null, null);
        settingsSheetBtn.setCompoundDrawablePadding(dp(6));
        settingsSheetBtn.setPadding(dp(14), 0, dp(14), 0); settingsSheetBtn.setMinHeight(0); settingsSheetBtn.setMinimumHeight(0); settingsSheetBtn.setStateListAnimator(null);
        LinearLayout.LayoutParams sLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(46));
        sLp.setMargins(0, 0, dp(10), 0); settingsSheetBtn.setLayoutParams(sLp);
        bounce(settingsSheetBtn); settingsSheetBtn.setOnClickListener(v -> openPrintSetupBottomSheet());
        stickyBar.addView(settingsSheetBtn);

        printCtaBtn = new Button(this);
        printCtaBtn.setText(tr("PRINT NOW", "प्रिंट करें"));
        printCtaBtn.setAllCaps(false); printCtaBtn.setTextSize(15); printCtaBtn.setTypeface(null, Typeface.BOLD);
        printCtaBtn.setTextColor(Color.WHITE);
        printCtaBtn.setBackground(grad(Color.parseColor("#1D4ED8"), Color.parseColor("#0284C7"), 16));
        printCtaBtn.setCompoundDrawablesWithIntrinsicBounds(makeVectorIcon(7, Color.WHITE), null, null, null);
        printCtaBtn.setCompoundDrawablePadding(dp(8));
        printCtaBtn.setPadding(dp(18), 0, dp(18), 0);
        printCtaBtn.setLayoutParams(new LinearLayout.LayoutParams(0, dp(46), 1f));
        bounce(printCtaBtn); printCtaBtn.setOnClickListener(v -> openInAppPrintSheet());
        stickyBar.addView(printCtaBtn);
        outerRoot.addView(stickyBar);

        // 4. CLEAN 3-TAB MATERIAL 3 BOTTOM NAVIGATION BAR (Home | Tools | Printer)
        bottomNavBar = new LinearLayout(this);
        bottomNavBar.setOrientation(LinearLayout.HORIZONTAL);
        bottomNavBar.setBackgroundColor(Color.WHITE);
        bottomNavBar.setPadding(dp(10), dp(6), dp(10), dp(8));
        bottomNavBar.setElevation(dp(14));

        String[] navTitles = {tr("Home", "होम"), tr("Tools", "टूल्स"), tr("Printer", "प्रिंटर")};
        int[] navIconIds = {7, 5, 6};
        for (int i = 0; i < 3; i++) {
            final int tabIdx = i;
            LinearLayout item = new LinearLayout(this);
            item.setOrientation(LinearLayout.VERTICAL);
            item.setGravity(Gravity.CENTER);
            item.setContentDescription(navTitles[i] + " tab");
            item.setMinimumHeight(dp(48));
            item.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

            LinearLayout pill = new LinearLayout(this);
            pill.setGravity(Gravity.CENTER);
            pill.setPadding(dp(22), dp(6), dp(22), dp(6));
            ImageView ic = new ImageView(this);
            ic.setImageDrawable(makeVectorIcon(navIconIds[i], Color.parseColor("#64748B")));
            ic.setLayoutParams(new LinearLayout.LayoutParams(dp(21), dp(21)));
            pill.addView(ic);
            item.addView(pill);

            TextView lblTv = new TextView(this);
            lblTv.setText(navTitles[i]);
            lblTv.setGravity(Gravity.CENTER);
            lblTv.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT));
            lblTv.setTextSize(12); lblTv.setTypeface(null, Typeface.BOLD);
            lblTv.setPadding(0, dp(2), 0, 0);
            item.addView(lblTv);

            item.setOnClickListener(v -> {
                v.performHapticFeedback(HapticFeedbackConstants.VIRTUAL_KEY);
                switchTab(tabIdx);
            });
            navItems[i] = item; navPills[i] = pill; navIcons[i] = ic; navLabels[i] = lblTv;
            bottomNavBar.addView(item);
        }
        outerRoot.addView(bottomNavBar);
        appWrapper.addView(outerRoot);

        // 5. ANIMATED FLOATING TOAST PILL OVERLAY
        toastPillBox = new LinearLayout(this);
        toastPillBox.setOrientation(LinearLayout.HORIZONTAL);
        toastPillBox.setGravity(Gravity.CENTER_VERTICAL);
        toastPillBox.setBackground(grad(Color.parseColor("#0F172A"), Color.parseColor("#1E3A8A"), 22));
        toastPillBox.setPadding(dp(16), dp(10), dp(16), dp(10));
        toastPillBox.setElevation(dp(16));
        toastPillBox.setVisibility(View.GONE);
        FrameLayout.LayoutParams tpLp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, ViewGroup.LayoutParams.WRAP_CONTENT, Gravity.TOP | Gravity.CENTER_HORIZONTAL);
        tpLp.setMargins(dp(18), dp(68), dp(18), 0);
        toastPillBox.setLayoutParams(tpLp);
        toastPillTxt = new TextView(this);
        toastPillTxt.setTextColor(Color.WHITE); toastPillTxt.setTextSize(12); toastPillTxt.setTypeface(null, Typeface.BOLD);
        toastPillBox.addView(toastPillTxt);
        appWrapper.addView(toastPillBox);

        // 6. PRE-BUILD PERSISTENT BOTTOM SHEET CONTROLS
        initPrintSettingsContainer();
        initStudioControlsContainer();

        for (TextView sh : sectionHeadings) sh.setTextColor(darkUi ? Color.parseColor("#38BDF8") : Color.parseColor("#1D4ED8"));
        refreshBottomNavUi(false);
        setContentView(appWrapper);
    }

    private void initPrintSettingsContainer() {
        printSettingsContainer = new LinearLayout(this);
        printSettingsContainer.setOrientation(LinearLayout.VERTICAL);
        printSettingsContainer.setPadding(dp(18), dp(6), dp(18), dp(16));

        LinearLayout preBar = new LinearLayout(this);
        preBar.setTag("keep_tint");
        preBar.setBackground(bg(Color.parseColor("#F1F5F9"), Color.parseColor("#CBD5E1"), dp(1), 14));
        preBar.setPadding(dp(3), dp(3), dp(3), dp(3));
        String[] preNames = {"Document", "Photo", "ID Card"};
        for (int i = 0; i < 3; i++) {
            final int idx = i;
            Button pb = new Button(this);
            pb.setText(preNames[i]); pb.setAllCaps(false); pb.setSingleLine(true); pb.setTextSize(12); pb.setTypeface(null, Typeface.BOLD);
            pb.setStateListAnimator(null); pb.setPadding(dp(4), 0, dp(4), 0); pb.setMinHeight(0); pb.setMinimumHeight(0);
            pb.setLayoutParams(new LinearLayout.LayoutParams(0, dp(36), 1f));
            bounce(pb); pb.setOnClickListener(v -> { applyPreset(idx); applyEditsToPreview(); });
            presetBtns[i] = pb; preBar.addView(pb);
        }
        printSettingsContainer.addView(preBar);
        refreshPresetUi();

        printSettingsContainer.addView(lbl(tr("Color Mode:", "रंग मोड:")));
        LinearLayout cBar = new LinearLayout(this);
        cBar.setTag("keep_tint");
        cBar.setBackground(bg(Color.parseColor("#F1F5F9"), Color.parseColor("#CBD5E1"), dp(1), 14));
        cBar.setPadding(dp(3), dp(3), dp(3), dp(3));
        String[] cNames = {"Full Color", "B&W", "Sharp B&W"};
        for (int i = 0; i < 3; i++) {
            final int idx = i;
            Button cb = new Button(this);
            cb.setText(cNames[i]); cb.setAllCaps(false); cb.setSingleLine(true); cb.setTextSize(12); cb.setTypeface(null, Typeface.BOLD);
            cb.setStateListAnimator(null); cb.setPadding(dp(2), 0, dp(2), 0); cb.setMinHeight(0); cb.setMinimumHeight(0);
            cb.setLayoutParams(new LinearLayout.LayoutParams(0, dp(36), 1f));
            bounce(cb); cb.setOnClickListener(v -> setColor(idx));
            colorBtns[i] = cb; cBar.addView(cb);
        }
        printSettingsContainer.addView(cBar);
        refreshColorUi();

        printSettingsContainer.addView(lbl(tr("Double-Sided / Duplex:", "दोनों तरफ (Duplex):")));
        duplexSp = spin(new String[]{
                "One side only (Single)",
                "Front Pages Only — All Odd (1, 3, 5...)",
                "Back Pages Only — All Even Reverse (...6, 4, 2)",
                "Back Pages Only — All Even Normal (2, 4, 6...)",
                "Auto Manual Duplex (Odd -> Flip -> Even)"
        });
        printSettingsContainer.addView(duplexSp);

        LinearLayout cpRow = new LinearLayout(this); cpRow.setPadding(0, dp(10), 0, 0); cpRow.setGravity(Gravity.CENTER_VERTICAL);
        TextView cpLbl = new TextView(this); cpLbl.setText(tr("Copies:", "कॉपी:")); cpLbl.setTextSize(13); cpLbl.setTypeface(null, Typeface.BOLD); cpLbl.setTextColor(Color.parseColor("#334155"));
        cpRow.addView(cpLbl); gap(cpRow, 8);

        Button minusBtn = new Button(this); minusBtn.setText("-"); minusBtn.setTextSize(16); minusBtn.setTypeface(null, Typeface.BOLD);
        minusBtn.setBackground(makeRippleBg(Color.parseColor("#E2E8F0"), 0, 0, 10, Color.parseColor("#22000000"))); minusBtn.setPadding(0, 0, 0, 0);
        minusBtn.setLayoutParams(new LinearLayout.LayoutParams(dp(38), dp(38)));
        bounce(minusBtn);
        minusBtn.setOnClickListener(v -> { if (copyCount > 1) { copyCount--; copyValTxt.setText(String.valueOf(copyCount)); updateEstBadge(); refreshQuickSummaryChips(); } });
        cpRow.addView(minusBtn);

        copyValTxt = new TextView(this); copyValTxt.setText("1"); copyValTxt.setGravity(Gravity.CENTER);
        copyValTxt.setTextSize(15); copyValTxt.setTypeface(null, Typeface.BOLD); copyValTxt.setTextColor(Color.parseColor("#0F172A"));
        copyValTxt.setLayoutParams(new LinearLayout.LayoutParams(dp(36), dp(38)));
        cpRow.addView(copyValTxt);

        Button plusBtn = new Button(this); plusBtn.setText("+"); plusBtn.setTextSize(16); plusBtn.setTypeface(null, Typeface.BOLD);
        plusBtn.setBackground(makeRippleBg(Color.parseColor("#E2E8F0"), 0, 0, 10, Color.parseColor("#22000000"))); plusBtn.setPadding(0, 0, 0, 0);
        plusBtn.setLayoutParams(new LinearLayout.LayoutParams(dp(38), dp(38)));
        bounce(plusBtn);
        plusBtn.setOnClickListener(v -> { if (copyCount < 50) { copyCount++; copyValTxt.setText(String.valueOf(copyCount)); updateEstBadge(); refreshQuickSummaryChips(); } });
        cpRow.addView(plusBtn);

        gap(cpRow, 10);
        pageRangeEdit = new EditText(this);
        pageRangeEdit.setHint("Pages: All or 1-5");
        pageRangeEdit.setSingleLine(true); pageRangeEdit.setTextSize(13); pageRangeEdit.setTextColor(Color.parseColor("#0F172A"));
        pageRangeEdit.setBackground(bg(Color.parseColor("#F8FAFC"), Color.parseColor("#CBD5E1"), dp(1), 10));
        pageRangeEdit.setPadding(dp(10), dp(8), dp(10), dp(8));
        pageRangeEdit.setLayoutParams(new LinearLayout.LayoutParams(0, dp(38), 1f));
        cpRow.addView(pageRangeEdit);
        printSettingsContainer.addView(cpRow);

        LinearLayout oriRow = new LinearLayout(this); oriRow.setPadding(0, dp(10), 0, 0); oriRow.setGravity(Gravity.CENTER_VERTICAL);
        String[] oriNames = {"Portrait", "Landscape"};
        for (int i = 0; i < 2; i++) {
            final int idx = i;
            Button ob = new Button(this);
            ob.setText(oriNames[i]); ob.setAllCaps(false); ob.setSingleLine(true); ob.setTextSize(12); ob.setTypeface(null, Typeface.BOLD);
            ob.setPadding(dp(8), 0, dp(8), 0); ob.setMinHeight(0); ob.setMinimumHeight(0);
            LinearLayout.LayoutParams olp = new LinearLayout.LayoutParams(0, dp(36), 1f);
            if (i == 0) olp.setMargins(0, 0, dp(6), 0);
            ob.setLayoutParams(olp);
            bounce(ob);
            ob.setOnClickListener(v -> { orientationMode = idx; refreshOrientUi(); applyEditsToPreview(); });
            orientBtns[i] = ob; oriRow.addView(ob);
        }
        refreshOrientUi();

        inkSaverCheck = new CheckBox(this);
        inkSaverCheck.setText("Ink Saver");
        inkSaverCheck.setTextSize(13); inkSaverCheck.setTypeface(null, Typeface.BOLD); inkSaverCheck.setTextColor(Color.parseColor("#15803D"));
        inkSaverCheck.setButtonTintList(ColorStateList.valueOf(Color.parseColor("#15803D")));
        inkSaverCheck.setPadding(dp(6), 0, 0, 0);
        inkSaverCheck.setOnCheckedChangeListener((b, chk) -> {
            if (isRestoringState) return;
            inkSaverOn = chk;
            if (chk) qualSp.setSelection(1);
            updateEstBadge();
            applyEditsToPreview();
        });
        oriRow.addView(inkSaverCheck);
        printSettingsContainer.addView(oriRow);

        AdapterView.OnItemSelectedListener livePrevListener = new AdapterView.OnItemSelectedListener() {
            @Override public void onItemSelected(AdapterView<?> parent, View view, int pos, long id) {
                if (isRestoringState) return;
                applyEditsToPreview(); refreshQuickSummaryChips();
            }
            @Override public void onNothingSelected(AdapterView<?> parent) {}
        };

        printSettingsContainer.addView(lbl("Paper Size:"));
        sizeSp = spin(new String[]{"A4 (210 x 297 mm)", "Custom Glossy (25 x 21 cm)", "Ruled/Punched Sheet (22 x 28 cm)", "4 x 6 inch Photo", "5 x 7 inch Photo", "A5 (148 x 210 mm)", "Legal (8.5 x 14 in)"});
        sizeSp.setOnItemSelectedListener(livePrevListener);
        printSettingsContainer.addView(sizeSp);

        printSettingsContainer.addView(lbl("Paper Type & Quality:"));
        qualSp = spin(new String[]{"Plain Paper - Normal", "Plain Paper - Draft (Ink Saver)", "Glossy Photo Paper (180-300 GSM - Best)", "Matte Brochure Paper", "Heavy Cardstock (200 GSM)"});
        printSettingsContainer.addView(qualSp);

        printSettingsContainer.addView(lbl("Page Scaling:"));
        scaleSp = spin(new String[]{"Scale to fit", "Fill page (Borderless)", "Actual size (100%)"});
        scaleSp.setOnItemSelectedListener(livePrevListener);
        printSettingsContainer.addView(scaleSp);

        printSettingsContainer.addView(lbl("Margins:"));
        marginSp = spin(new String[]{"By printable area (3mm)", "Borderless (0mm)", "Punched Left Margin (18mm)"});
        marginSp.setOnItemSelectedListener(livePrevListener);
        printSettingsContainer.addView(marginSp);

        printSettingsContainer.addView(lbl("Multi-Page Layout:"));
        multiSp = spin(new String[]{
                "Singly (1 page/sheet)",
                "Multiple: 2-in-1",
                "Multiple: 4-in-1",
                "Multiple: 6-in-1",
                "Multiple: 9-in-1",
                "Booklet (Folded 2-up Saddle-Stitch)",
                "Poster (2x2 A4 Split)"
        });
        multiSp.setOnItemSelectedListener(livePrevListener);
        printSettingsContainer.addView(multiSp);

        collateCheck = new CheckBox(this);
        collateCheck.setText("Collate copies (1-2-3, 1-2-3)");
        collateCheck.setChecked(collateCopies);
        collateCheck.setTextColor(Color.parseColor("#0F172A")); collateCheck.setTextSize(13);
        collateCheck.setPadding(dp(4), dp(8), dp(4), dp(2));
        collateCheck.setButtonTintList(ColorStateList.valueOf(Color.parseColor("#2563EB")));
        collateCheck.setOnCheckedChangeListener((b, chk) -> collateCopies = chk);
        printSettingsContainer.addView(collateCheck);

        revCheck = new CheckBox(this);
        revCheck.setText("Print in reverse order (Last page first)");
        revCheck.setTextColor(Color.parseColor("#0F172A")); revCheck.setTextSize(13);
        revCheck.setPadding(dp(4), dp(6), dp(4), dp(4));
        revCheck.setButtonTintList(ColorStateList.valueOf(Color.parseColor("#2563EB")));
        printSettingsContainer.addView(revCheck);
    }

    private void initStudioControlsContainer() {
        studioControlsContainer = new LinearLayout(this);
        studioControlsContainer.setOrientation(LinearLayout.VERTICAL);
        studioControlsContainer.setPadding(dp(16), dp(6), dp(16), dp(16));

        studioPreviewImg = new ImageView(this);
        studioPreviewImg.setMinimumHeight(dp(165)); studioPreviewImg.setMaxHeight(dp(220)); studioPreviewImg.setAdjustViewBounds(true);
        studioPreviewImg.setBackground(bg(Color.parseColor("#F8FAFF"), Color.parseColor("#CBD5E1"), dp(1), 16));
        LinearLayout.LayoutParams spvLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        spvLp.setMargins(0, dp(4), 0, dp(10)); studioPreviewImg.setLayoutParams(spvLp);
        studioPreviewImg.setPadding(dp(6), dp(6), dp(6), dp(6));
        studioControlsContainer.addView(studioPreviewImg);

        HorizontalScrollView magicScroll = new HorizontalScrollView(this);
        magicScroll.setHorizontalScrollBarEnabled(false);
        LinearLayout magicStrip = new LinearLayout(this); magicStrip.setOrientation(LinearLayout.HORIZONTAL);
        magicStrip.addView(makeMagicPill("AI BG Cutout", "#EDE9FE", "#5B21B6", v -> openAiBackgroundCutoutDialog()));
        magicStrip.addView(makeMagicPill("Auto Enhance", "#DCFCE7", "#166534", v -> {
            editBright = 12; editContrast = 125; editSat = 115; bgCleanMode = 1; shadowFixOn = true;
            sbBright.setProgress(112); sbContrast.setProgress(75); sbSat.setProgress(115); refreshBgBtnsUi(); applyEditsToPreview();
            showCoolToast("Auto Enhance applied!");
        }));
        magicStrip.addView(makeMagicPill("AI OCR Text", "#FEF3C7", "#92400E", v -> openAiOcrDialog()));
        magicStrip.addView(makeMagicPill("Shadow Fix", "#FFEDD5", "#9A3412", v -> {
            shadowFixOn = !shadowFixOn; applyEditsToPreview(); showCoolToast(shadowFixOn ? "Shadow Fix ON" : "Shadow Fix OFF");
        }));
        magicStrip.addView(makeMagicPill("Rotate 90°", "#DBEAFE", "#1D4ED8", v -> { rotationDeg = (rotationDeg + 90) % 360; applyEditsToPreview(); }));
        magicStrip.addView(makeMagicPill("Free Crop", "#E0F2FE", "#075985", v -> openFreeCropDialog()));
        magicStrip.addView(makeMagicPill("Sign / Text", "#ECFDF5", "#047857", v -> openSignAndTextDialog()));
        magicStrip.addView(makeMagicPill("Watermark", "#F3E8FF", "#6D28D9", v -> openWatermarkDialog()));
        magicStrip.addView(makeMagicPill("KB Shrink", "#FCE7F3", "#9D174D", v -> openPhotoKbCompressDialog()));
        magicStrip.addView(makeMagicPill("Reset", "#FEE2E2", "#991B1B", v -> { resetEditsOnly(); applyEditsToPreview(); showCoolToast("Edits reset"); }));
        magicScroll.addView(magicStrip);
        studioControlsContainer.addView(magicScroll);

        studioControlsContainer.addView(lbl("Background Change:"));
        String[] bgNames = {"Original", "White Paper", "Studio White", "Blue BG", "Red BG", "Gray BG"};
        LinearLayout bgBar = new LinearLayout(this);
        LinearLayout bgBar2 = new LinearLayout(this); bgBar2.setPadding(0, dp(6), 0, 0);
        for (int i = 0; i < 6; i++) {
            final int idx = i;
            Button bb = new Button(this);
            bb.setText(bgNames[i]); bb.setAllCaps(false); bb.setSingleLine(true); bb.setTextSize(12); bb.setTypeface(null, Typeface.BOLD);
            bb.setPadding(dp(4), 0, dp(4), 0); bb.setMinHeight(0); bb.setMinimumHeight(0);
            LinearLayout.LayoutParams blp = new LinearLayout.LayoutParams(0, dp(36), 1f);
            if (i % 3 != 2) blp.setMargins(0, 0, dp(5), 0);
            bb.setLayoutParams(blp);
            bounce(bb);
            bb.setOnClickListener(v -> { bgCleanMode = idx; refreshBgBtnsUi(); applyEditsToPreview(); });
            bgBtns[i] = bb;
            if (i < 3) bgBar.addView(bb); else bgBar2.addView(bb);
        }
        studioControlsContainer.addView(bgBar);
        studioControlsContainer.addView(bgBar2);
        refreshBgBtnsUi();

        sbBright = addEditorSlider(studioControlsContainer, "Brightness", 200, 100, val -> { editBright = val - 100; applyEditsToPreview(); });
        sbContrast = addEditorSlider(studioControlsContainer, "Contrast", 150, 50, val -> { editContrast = val + 50; applyEditsToPreview(); });
        sbSat = addEditorSlider(studioControlsContainer, "Color / Saturation", 200, 100, val -> { editSat = val; applyEditsToPreview(); });
        sbWarmth = addEditorSlider(studioControlsContainer, "Warmth (Cool <-> Warm)", 100, 50, val -> { editWarmth = val - 50; applyEditsToPreview(); });
        sbBgTol = addEditorSlider(studioControlsContainer, "BG Remove Strength", 180, 72, val -> { bgTol = val + 20; applyEditsToPreview(); });
    }

    // MATERIAL 3 SLIDE-UP BOTTOM SHEET: PRINT SETUP
    private void openPrintSetupBottomSheet() {
        BottomSheetDialog sheet = new BottomSheetDialog(this, com.google.android.material.R.style.Theme_Design_Light_BottomSheetDialog);
        LinearLayout wrap = new LinearLayout(this);
        wrap.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable sheetBg = new GradientDrawable();
        sheetBg.setColor(darkUi ? Color.parseColor("#131C2E") : Color.WHITE);
        float rt = dp(26);
        sheetBg.setCornerRadii(new float[]{rt, rt, rt, rt, 0, 0, 0, 0});
        wrap.setBackground(sheetBg);

        View handle = new View(this);
        handle.setBackground(bg(Color.parseColor("#CBD5E1"), 0, 0, 4));
        LinearLayout.LayoutParams hLp = new LinearLayout.LayoutParams(dp(42), dp(5));
        hLp.gravity = Gravity.CENTER_HORIZONTAL; hLp.setMargins(0, dp(10), 0, dp(6));
        handle.setLayoutParams(hLp);
        wrap.addView(handle);

        LinearLayout hdr = new LinearLayout(this); hdr.setGravity(Gravity.CENTER_VERTICAL); hdr.setPadding(dp(18), dp(4), dp(14), dp(8));
        TextView title = new TextView(this);
        title.setText(tr("Print Setup (Live Paper Preview)", "प्रिंट सेटअप"));
        title.setTextSize(16); title.setTypeface(null, Typeface.BOLD);
        title.setTextColor(darkUi ? Color.WHITE : Color.parseColor("#0F172A"));
        title.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        hdr.addView(title);
        hdr.addView(makeSmallChip("Done", "#DBEAFE", "#1D4ED8", v -> sheet.dismiss()));
        wrap.addView(hdr);

        if (printSettingsContainer.getParent() instanceof ViewGroup) {
            ((ViewGroup) printSettingsContainer.getParent()).removeView(printSettingsContainer);
        }
        tintCardTexts(printSettingsContainer, darkUi);
        ScrollView sv = new ScrollView(this);
        sv.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(440)));
        sv.addView(printSettingsContainer);
        wrap.addView(sv);

        LinearLayout foot = new LinearLayout(this); foot.setPadding(dp(16), dp(8), dp(16), dp(14));
        Button goPrint = new Button(this);
        goPrint.setText(tr("Print Now", "अभी प्रिंट करें")); goPrint.setAllCaps(false); goPrint.setTextSize(15); goPrint.setTypeface(null, Typeface.BOLD);
        goPrint.setTextColor(Color.WHITE); goPrint.setBackground(grad(Color.parseColor("#1D4ED8"), Color.parseColor("#0284C7"), 14));
        goPrint.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(46)));
        bounce(goPrint);
        goPrint.setOnClickListener(v -> { sheet.dismiss(); openInAppPrintSheet(); });
        foot.addView(goPrint);
        wrap.addView(foot);

        sheet.setContentView(wrap);
        sheet.setOnShowListener(d -> {
            View bs = sheet.findViewById(com.google.android.material.R.id.design_bottom_sheet);
            if (bs != null) {
                bs.setBackgroundColor(Color.TRANSPARENT);
                BottomSheetBehavior.from(bs).setState(BottomSheetBehavior.STATE_EXPANDED);
            }
        });
        if (sheet.getWindow() != null) sheet.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        sheet.show();
    }

    // MATERIAL 3 SLIDE-UP BOTTOM SHEET: LIVE PHOTO & AI STUDIO
    private void openStudioBottomSheet() {
        if (rawBmp == null) { showCoolToast(tr("Open a photo or PDF first to edit!", "एडिट करने के लिए पहले फ़ाइल खोलें!")); return; }
        BottomSheetDialog sheet = new BottomSheetDialog(this, com.google.android.material.R.style.Theme_Design_Light_BottomSheetDialog);
        LinearLayout wrap = new LinearLayout(this);
        wrap.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable sheetBg = new GradientDrawable();
        sheetBg.setColor(darkUi ? Color.parseColor("#131C2E") : Color.WHITE);
        float rt = dp(26);
        sheetBg.setCornerRadii(new float[]{rt, rt, rt, rt, 0, 0, 0, 0});
        wrap.setBackground(sheetBg);

        View handle = new View(this);
        handle.setBackground(bg(Color.parseColor("#CBD5E1"), 0, 0, 4));
        LinearLayout.LayoutParams hLp = new LinearLayout.LayoutParams(dp(42), dp(5));
        hLp.gravity = Gravity.CENTER_HORIZONTAL; hLp.setMargins(0, dp(10), 0, dp(6));
        handle.setLayoutParams(hLp);
        wrap.addView(handle);

        LinearLayout hdr = new LinearLayout(this); hdr.setGravity(Gravity.CENTER_VERTICAL); hdr.setPadding(dp(18), dp(4), dp(14), dp(8));
        TextView title = new TextView(this);
        title.setText(tr("Live AI & Photo Studio", "लाइव AI और फ़ोटो स्टूडियो"));
        title.setTextSize(16); title.setTypeface(null, Typeface.BOLD);
        title.setTextColor(darkUi ? Color.WHITE : Color.parseColor("#0F172A"));
        title.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        hdr.addView(title);
        hdr.addView(makeSmallChip("Done", "#DCFCE7", "#166534", v -> sheet.dismiss()));
        wrap.addView(hdr);

        if (studioControlsContainer.getParent() instanceof ViewGroup) {
            ((ViewGroup) studioControlsContainer.getParent()).removeView(studioControlsContainer);
        }
        tintCardTexts(studioControlsContainer, darkUi);
        applyEditsToPreview();
        ScrollView sv = new ScrollView(this);
        sv.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(480)));
        sv.addView(studioControlsContainer);
        wrap.addView(sv);

        sheet.setContentView(wrap);
        sheet.setOnShowListener(d -> {
            View bs = sheet.findViewById(com.google.android.material.R.id.design_bottom_sheet);
            if (bs != null) {
                bs.setBackgroundColor(Color.TRANSPARENT);
                BottomSheetBehavior.from(bs).setState(BottomSheetBehavior.STATE_EXPANDED);
            }
        });
        if (sheet.getWindow() != null) sheet.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        sheet.show();
    }

    private void refreshQuickSummaryChips() {
        if (quickSummaryStrip == null || sizeSp == null) return;
        quickSummaryStrip.removeAllViews();
        String[] szShort = {"A4", "25×21", "Ruled", "4×6", "5×7", "A5", "Legal"};
        String sz = szShort[Math.min(szShort.length - 1, Math.max(0, sizeSp.getSelectedItemPosition()))];
        String col = (colorMode == 0) ? "Color" : (colorMode == 1 ? "B&W" : "Sharp B&W");
        String dup = (duplexSp != null && duplexSp.getSelectedItemPosition() > 0) ? "Duplex" : "1-Sided";
        String[] mShort = {"1-up", "2-in-1", "4-in-1", "6-in-1", "9-in-1", "Booklet", "Poster"};
        String lay = (multiSp != null) ? mShort[Math.min(mShort.length - 1, Math.max(0, multiSp.getSelectedItemPosition()))] : "1-up";
        String ori = (orientationMode == 1) ? "Landscape" : "Portrait";

        if (paperMetaTxt != null) {
            paperMetaTxt.setText("Paper Mockup • " + sz + " • " + ori + " • " + col + " • " + lay);
        }

        quickSummaryStrip.addView(makeMagicPill(col, colorMode == 0 ? "#DBEAFE" : "#E2E8F0", colorMode == 0 ? "#1D4ED8" : "#0F172A", v -> {
            setColor((colorMode + 1) % 3);
            showCoolToast("Color: " + (colorMode == 0 ? "Full Color" : (colorMode == 1 ? "B&W" : "Sharp B&W")));
        }));
        quickSummaryStrip.addView(makeMagicPill(copyCount + " Copy", "#F1F5F9", "#0F172A", v -> openPrintSetupBottomSheet()));
        quickSummaryStrip.addView(makeMagicPill(dup, duplexSp != null && duplexSp.getSelectedItemPosition() > 0 ? "#DCFCE7" : "#F1F5F9",
                duplexSp != null && duplexSp.getSelectedItemPosition() > 0 ? "#166534" : "#334155", v -> openPrintSetupBottomSheet()));
        quickSummaryStrip.addView(makeMagicPill(sz + " • " + lay, "#EDE9FE", "#5B21B6", v -> openPrintSetupBottomSheet()));
        quickSummaryStrip.addView(makeMagicPill("All Settings ▾", "#FEF3C7", "#92400E", v -> openPrintSetupBottomSheet()));
    }

    private LinearLayout makeHeroActionTile(String titleEn, String titleHi, String subEn, String subHi, int iconId,
                                            String lightBgHex, String lightFgHex, String darkBgHex, String darkFgHex, View.OnClickListener l) {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setTag("keep_tint");
        c.setPadding(dp(13), dp(12), dp(13), dp(12));
        c.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        ImageView iv = new ImageView(this);
        iv.setLayoutParams(new LinearLayout.LayoutParams(dp(22), dp(22)));
        c.addView(iv);

        TextView t = bindTr(new TextView(this), titleEn, titleHi);
        t.setSingleLine(true); t.setTextSize(13); t.setTypeface(null, Typeface.BOLD);
        t.setPadding(0, dp(7), 0, dp(1));
        c.addView(t);

        TextView s = bindTr(new TextView(this), subEn, subHi);
        s.setSingleLine(true); s.setTextSize(12);
        c.addView(s);

        Runnable applyTileTheme = () -> {
            int bgCol = Color.parseColor(darkUi ? darkBgHex : lightBgHex);
            int fgCol = Color.parseColor(darkUi ? darkFgHex : lightFgHex);
            int strokeCol = darkUi ? Color.argb(90, Color.red(fgCol), Color.green(fgCol), Color.blue(fgCol)) : 0;
            c.setBackground(makeRippleBg(bgCol, strokeCol, darkUi ? dp(1) : 0, 16, Color.parseColor("#22000000")));
            iv.setImageDrawable(makeVectorIcon(iconId, fgCol));
            t.setTextColor(fgCol);
            s.setTextColor(darkUi ? Color.parseColor("#CBD5E1") : Color.parseColor("#475569"));
        };
        applyTileTheme.run();
        themeUpdaters.add(applyTileTheme);

        bounce(c); c.setOnClickListener(l);
        return c;
    }

    private Button makeThemedShortcutPill(String en, String hi, String lightBg, String lightFg, String darkBg, String darkFg, View.OnClickListener l) {
        Button b = bindTr(new Button(this), en, hi);
        b.setAllCaps(false); b.setSingleLine(true); b.setTextSize(13); b.setTypeface(null, Typeface.BOLD);
        b.setContentDescription(en);
        b.setPadding(dp(15), 0, dp(15), 0); b.setMinHeight(0); b.setMinimumHeight(0); b.setMinWidth(0); b.setMinimumWidth(0); b.setStateListAnimator(null);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(42));
        lp.setMargins(0, 0, dp(7), 0); b.setLayoutParams(lp);
        Runnable applyPillTheme = () -> {
            int bgCol = Color.parseColor(darkUi ? darkBg : lightBg);
            int fgCol = Color.parseColor(darkUi ? darkFg : lightFg);
            int stCol = darkUi ? Color.argb(80, Color.red(fgCol), Color.green(fgCol), Color.blue(fgCol)) : 0;
            b.setBackground(makeRippleBg(bgCol, stCol, darkUi ? dp(1) : 0, 18, Color.parseColor("#22000000")));
            b.setTextColor(fgCol);
        };
        applyPillTheme.run();
        themeUpdaters.add(applyPillTheme);
        bounce(b); b.setOnClickListener(l);
        return b;
    }

    private void addCategorizedToolRow(LinearLayout parent, int category, View left, View right) {
        LinearLayout row = makeToolPair(left, right);
        row.setTag(category);
        toolRows.add(row);
        parent.addView(row);
    }

    private void applyToolFilter(int filterIdx) {
        currentToolFilter = filterIdx;
        for (int i = 0; i < toolFilterBtns.size(); i++) {
            boolean act = (i == filterIdx);
            Button b = toolFilterBtns.get(i);
            int[] ac = getAccentColors();
            b.setBackground(makeRippleBg(act ? ac[1] : (darkUi ? Color.parseColor("#1E293B") : Color.WHITE),
                    act ? ac[1] : (darkUi ? Color.parseColor("#334155") : Color.parseColor("#CBD5E1")), dp(1), 18, Color.parseColor("#221D4ED8")));
            b.setTextColor(act ? Color.WHITE : (darkUi ? Color.parseColor("#E2E8F0") : Color.parseColor("#334155")));
        }
        int delay = 0;
        for (View row : toolRows) {
            int cat = (row.getTag() instanceof Integer) ? (Integer) row.getTag() : 0;
            boolean show = (filterIdx == 0) || (cat == filterIdx);
            row.setVisibility(show ? View.VISIBLE : View.GONE);
            if (show) {
                row.setAlpha(0f); row.setTranslationY(dp(12));
                row.animate().alpha(1f).translationY(0f).setStartDelay(delay).setDuration(200).start();
                delay += 28;
            }
        }
    }

    private void openTemplatesDialog() {
        SheetBundle sb = createModernSheet(
                tr("Printable A4 Templates", "प्रिंट करने योग्य A4 टेम्पलेट्स"),
                tr("Crisp 300 DPI ready-to-print sheets", "तुरंत प्रिंट करने के लिए 300 DPI शीट्स"), false);
        sb.body.addView(makeModernOptionCard(tr("Ruled Notebook Sheet", "रूल्ड नोटबुक पेज"), tr("Clean lines with red margin & date box", "साफ़ लाइनें, मार्जिन और डेट बॉक्स"), 1, "#DBEAFE", "#1D4ED8", v -> { sb.sheet.dismiss(); generatePrintableTemplate(0); }));
        sb.body.addView(makeModernOptionCard(tr("College Assignment Border", "कॉलेज असाइनमेंट बॉर्डर"), tr("Classic double-line A4 frame", "क्लासिक डबल-लाइन A4 बॉर्डर"), 4, "#EDE9FE", "#6D28D9", v -> { sb.sheet.dismiss(); generatePrintableTemplate(1); }));
        sb.body.addView(makeModernOptionCard(tr("1cm Graph Paper", "1cm ग्राफ़ पेपर"), tr("Engineering & Maths precision grid", "गणित और इंजीनियरिंग ग्राफ़ शीट"), 5, "#DCFCE7", "#15803D", v -> { sb.sheet.dismiss(); generatePrintableTemplate(2); }));
        sb.body.addView(makeModernOptionCard(tr("Dot Grid Study Sheet", "डॉट ग्रिड प्लानर पेज"), tr("Minimalist notes & bullet journal", "साफ़ नोट्स और प्लानिंग के लिए"), 9, "#FEF3C7", "#B45309", v -> { sb.sheet.dismiss(); generatePrintableTemplate(3); }));
        sb.sheet.show();
    }

    private void generatePrintableTemplate(int type) {
        Bitmap bmp = Bitmap.createBitmap(2480, 3508, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp); c.drawColor(Color.WHITE);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

        if (type == 0) {
            p.setColor(Color.parseColor("#CBD5E1")); p.setStrokeWidth(3f);
            for (int y = 380; y <= 3320; y += 92) c.drawLine(120, y, 2360, y, p);
            p.setColor(Color.parseColor("#F87171")); p.setStrokeWidth(4f);
            c.drawLine(340, 120, 340, 3380, p);
            c.drawLine(356, 120, 356, 3380, p);
            c.drawLine(120, 280, 2360, 280, p);
            c.drawLine(120, 294, 2360, 294, p);
            p.setColor(Color.parseColor("#64748B")); p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(3f);
            c.drawRoundRect(1920, 140, 2340, 250, 16, 16, p);
            p.setStyle(Paint.Style.FILL); p.setTextSize(34f);
            c.drawText("Date: ___/___/___", 1955, 190, p);
            c.drawText("Page: _____", 1955, 236, p);
        } else if (type == 1) {
            p.setStyle(Paint.Style.STROKE); p.setColor(Color.parseColor("#0F172A")); p.setStrokeWidth(10f);
            c.drawRect(130, 130, 2350, 3378, p);
            p.setStrokeWidth(3.5f);
            c.drawRect(156, 156, 2324, 3352, p);
            p.setStyle(Paint.Style.FILL); p.setColor(Color.parseColor("#1D4ED8"));
            int[] xs = {130, 2310}, ys = {130, 3338};
            for (int x : xs) for (int y : ys) c.drawRect(x, y, x + 40, y + 40, p);
        } else if (type == 2) {
            int step = 118, sub = 24;
            p.setColor(Color.parseColor("#E2E8F0")); p.setStrokeWidth(1.5f);
            for (int x = 140; x <= 2340; x += sub) c.drawLine(x, 160, x, 3340, p);
            for (int y = 160; y <= 3340; y += sub) c.drawLine(140, y, 2340, y, p);
            p.setColor(Color.parseColor("#60A5FA")); p.setStrokeWidth(3.2f);
            for (int x = 140; x <= 2340; x += step) c.drawLine(x, 160, x, 3340, p);
            for (int y = 160; y <= 3340; y += step) c.drawLine(140, y, 2340, y, p);
        } else {
            p.setColor(Color.parseColor("#94A3B8"));
            for (int y = 200; y <= 3320; y += 70) {
                for (int x = 180; x <= 2300; x += 70) c.drawCircle(x, y, 4.5f, p);
            }
        }
        String[] names = {"Ruled Notebook A4", "Assignment Border A4", "Graph Paper A4", "Dot Grid A4"};
        closePdf(); totalPages = 1; rawBmp = bmp; previewBaseOf = null; resetEditsOnly();
        sizeSp.setSelection(0); setColor(0); applyEditsToPreview();
        updateLoadedUiState(names[type] + " Ready");
        showCoolToast(names[type] + " generated!");
    }

    private void openExamFormWizard() {
        SheetBundle sb = createModernSheet(
                tr("Exam Form Photo & Sign Helper", "परीक्षा फॉर्म फ़ोटो व साइन हेल्पर"),
                tr("Exact KB sizing for SSC, Railway, Bank & College forms", "SSC, रेलवे, बैंक व कॉलेज फॉर्म के लिए सटीक साइज़"), false);
        View.OnClickListener needPhoto = v -> {
            sb.sheet.dismiss();
            showCoolToast(tr("Select your photo or signature first!", "पहले अपनी फ़ोटो या साइन चुनें!"));
            pickTarget = 0; picker.launch(new String[]{"image/*"});
        };
        sb.body.addView(makeModernOptionCard(tr("Passport Photo (< 50 KB)", "पासपोर्ट फ़ोटो (50 KB से कम)"), tr("SSC, Railway & Banking portals", "SSC, रेलवे और बैंकिंग फॉर्म"), 3, "#DCFCE7", "#15803D", v -> {
            if (rawBmp == null) { needPhoto.onClick(v); return; }
            sb.sheet.dismiss(); compressPhotoToTargetKb(50);
        }));
        sb.body.addView(makeModernOptionCard(tr("Passport Photo (< 100 KB)", "पासपोर्ट फ़ोटो (100 KB से कम)"), tr("University & Govt online forms", "कॉलेज व सरकारी ऑनलाइन फॉर्म"), 3, "#DBEAFE", "#1D4ED8", v -> {
            if (rawBmp == null) { needPhoto.onClick(v); return; }
            sb.sheet.dismiss(); compressPhotoToTargetKb(100);
        }));
        sb.body.addView(makeModernOptionCard(tr("Clean White Signature (< 20 KB)", "सफ़ेद बैकग्राउंड साइन (20 KB से कम)"), tr("Auto-whitens paper & shrinks under 20 KB", "कागज़ सफ़ेद करके 20 KB से कम बनाए"), 1, "#FEF3C7", "#B45309", v -> {
            if (rawBmp == null) { needPhoto.onClick(v); return; }
            sb.sheet.dismiss();
            bgCleanMode = 1; shadowFixOn = true; setColor(2); refreshBgBtnsUi(); applyEditsToPreview();
            compressPhotoToTargetKb(20);
        }));
        sb.sheet.show();
    }

    private Button makeMagicPill(String label, String bgHex, String fgHex, View.OnClickListener l) {
        Button b = new Button(this);
        b.setText(label); b.setAllCaps(false); b.setSingleLine(true); b.setTextSize(13); b.setTypeface(null, Typeface.BOLD);
        b.setContentDescription(label);
        b.setTextColor(Color.parseColor(fgHex));
        b.setBackground(makeRippleBg(Color.parseColor(bgHex), 0, 0, 20, Color.parseColor("#22000000")));
        b.setPadding(dp(15), 0, dp(15), 0); b.setMinHeight(0); b.setMinimumHeight(0); b.setMinWidth(0); b.setMinimumWidth(0); b.setStateListAnimator(null);
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(42));
        lp.setMargins(0, 0, dp(7), 0); b.setLayoutParams(lp);
        bounce(b); b.setOnClickListener(l);
        return b;
    }

    private TextView makeSectionHeading(String text) {
        TextView tv = new TextView(this);
        tv.setText(text);
        tv.setTextSize(14); tv.setTypeface(null, Typeface.BOLD);
        tv.setTextColor(darkUi ? Color.parseColor("#38BDF8") : Color.parseColor("#1D4ED8"));
        tv.setPadding(dp(4), dp(12), dp(4), dp(6));
        sectionHeadings.add(tv);
        return tv;
    }

    private LinearLayout makeToolPair(View left, View right) {
        LinearLayout row = new LinearLayout(this);
        row.setOrientation(LinearLayout.HORIZONTAL);
        row.setPadding(0, 0, 0, dp(9));
        row.addView(left);
        gap(row, 9);
        row.addView(right);
        return row;
    }

    private LinearLayout makeToolCard(String titleEn, String titleHi, String subEn, String subHi, int iconId, String badgeBgHex, String fgHex, View.OnClickListener l) {
        LinearLayout c = new LinearLayout(this);
        c.setOrientation(LinearLayout.VERTICAL);
        c.setBackground(makeRippleBg(darkUi ? Color.parseColor("#131C2E") : Color.WHITE,
                darkUi ? Color.parseColor("#1F2D47") : Color.parseColor("#E5EAF3"), dp(1), 18, Color.parseColor("#1A2563EB")));
        c.setPadding(dp(13), dp(13), dp(13), dp(13));
        c.setElevation(dp(2));
        c.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        themedCards.add(c);

        LinearLayout iconBadge = new LinearLayout(this);
        iconBadge.setGravity(Gravity.CENTER);
        iconBadge.setTag("keep_tint");
        iconBadge.setBackground(bg(Color.parseColor(badgeBgHex), 0, 0, 12));
        iconBadge.setLayoutParams(new LinearLayout.LayoutParams(dp(38), dp(38)));
        ImageView iv = new ImageView(this);
        iv.setImageDrawable(makeVectorIcon(iconId, Color.parseColor(fgHex)));
        iv.setLayoutParams(new LinearLayout.LayoutParams(dp(20), dp(20)));
        iconBadge.addView(iv);
        c.addView(iconBadge);

        TextView t = bindTr(new TextView(this), titleEn, titleHi);
        t.setSingleLine(true); t.setEllipsize(TextUtils.TruncateAt.END);
        t.setTextSize(13); t.setTypeface(null, Typeface.BOLD);
        t.setTextColor(darkUi ? Color.parseColor("#F8FAFC") : Color.parseColor("#0F172A"));
        t.setPadding(0, dp(9), 0, dp(2));
        c.addView(t);

        TextView sub = bindTr(new TextView(this), subEn, subHi);
        sub.setSingleLine(true); sub.setEllipsize(TextUtils.TruncateAt.END);
        sub.setTextSize(12);
        sub.setTag("sub_text");
        sub.setTextColor(darkUi ? Color.parseColor("#94A3B8") : Color.parseColor("#64748B"));
        c.addView(sub);
        c.setContentDescription(titleEn + " - " + subEn);

        bounce(c);
        c.setOnClickListener(l);
        return c;
    }

    private void switchTab(int idx) {
        if (idx < 0 || idx >= 3) return;
        int prev = currentTab;
        currentTab = idx;
        for (int i = 0; i < 3; i++) {
            if (tabViews[i] != null) tabViews[i].setVisibility(i == idx ? View.VISIBLE : View.GONE);
        }
        ScrollView activeSv = tabViews[idx];
        if (activeSv != null && prev != idx) {
            float dir = (idx > prev) ? dp(26) : -dp(26);
            activeSv.setAlpha(0f);
            activeSv.setTranslationX(dir);
            activeSv.animate().alpha(1f).translationX(0f).setDuration(230)
                    .setInterpolator(new DecelerateInterpolator(1.8f)).start();
        }
        refreshBottomNavUi(true);
        if (idx == 2) refreshPrinterTabLive();
    }

    private void refreshBottomNavUi(boolean animateActive) {
        int[] navIconIds = {7, 5, 6};
        int[] ac = getAccentColors();
        int activeFg = darkUi ? ac[5] : ac[1];
        int activeBg = darkUi ? ac[4] : ac[3];
        int inactiveFg = darkUi ? Color.parseColor("#94A3B8") : Color.parseColor("#64748B");
        for (int i = 0; i < 3; i++) {
            boolean act = (i == currentTab);
            if (navPills[i] != null) {
                navPills[i].setBackground(act ? bg(activeBg, 0, 0, 16) : null);
                if (act && animateActive) {
                    navPills[i].setScaleX(0.78f); navPills[i].setScaleY(0.78f);
                    navPills[i].animate().scaleX(1f).scaleY(1f).setDuration(240)
                            .setInterpolator(new OvershootInterpolator(2.3f)).start();
                }
            }
            if (navIcons[i] != null) navIcons[i].setImageDrawable(makeVectorIcon(navIconIds[i], act ? activeFg : inactiveFg));
            if (navLabels[i] != null) navLabels[i].setTextColor(act ? activeFg : inactiveFg);
        }
    }

    private void updateCtaPulse(boolean loaded) {
        if (printCtaBtn == null) return;
        if (ctaGlowAnim != null) { ctaGlowAnim.cancel(); ctaGlowAnim = null; }
        printCtaBtn.setScaleX(1f); printCtaBtn.setScaleY(1f);
        if (loaded) {
            ctaGlowAnim = ObjectAnimator.ofFloat(printCtaBtn, View.ALPHA, 1f, 0.88f, 1f);
            ctaGlowAnim.setDuration(1800);
            ctaGlowAnim.setRepeatCount(ValueAnimator.INFINITE);
            ctaGlowAnim.start();
        }
    }

    private void updateSmartAutoBar(int docKind) {
        currentDocKind = docKind;
        if (smartAutoCard == null || smartAutoStrip == null) return;
        smartAutoStrip.removeAllViews();
        if (docKind == 0) { smartAutoCard.setVisibility(View.GONE); return; }
        smartAutoCard.setVisibility(View.VISIBLE);
        smartAutoCard.setAlpha(0f); smartAutoCard.setTranslationY(dp(14));
        smartAutoCard.animate().alpha(1f).translationY(0f).setDuration(260)
                .setInterpolator(new DecelerateInterpolator(1.6f)).start();

        if (docKind == 1) {
            smartAutoTitle.setText(tr("Smart PDF Actions (" + totalPages + " pg)", "स्मार्ट PDF टूल्स (" + totalPages + " पेज)"));
            if (totalPages > 1) {
                smartAutoStrip.addView(makeMagicPill("Auto Duplex", "#DBEAFE", "#1D4ED8", v -> {
                    duplexSp.setSelection(4); refreshQuickSummaryChips();
                    showCoolToast("Auto Manual Duplex ON (Odd -> Flip -> Even)");
                    openInAppPrintSheet();
                }));
                smartAutoStrip.addView(makeMagicPill("2-in-1 Notes", "#DCFCE7", "#166534", v -> {
                    multiSp.setSelection(1); setColor(1); inkSaverCheck.setChecked(true);
                    showCoolToast("2-in-1 B&W Ink Saver set!");
                }));
                smartAutoStrip.addView(makeMagicPill("Page Manager", "#EDE9FE", "#5B21B6", v -> openAllPagesListDialog()));
            }
            smartAutoStrip.addView(makeMagicPill("Compress PDF", "#CCFBF1", "#0F766E", v -> openCompressPdfDialog()));
            smartAutoStrip.addView(makeMagicPill("AI OCR Text", "#FEF3C7", "#92400E", v -> openAiOcrDialog()));
            smartAutoStrip.addView(makeMagicPill("Sign / Stamp", "#FCE7F3", "#9D174D", v -> openSignAndTextDialog()));
        } else if (docKind == 2) {
            smartAutoTitle.setText(tr("Smart Photo & AI Actions", "स्मार्ट फ़ोटो और AI टूल्स"));
            smartAutoStrip.addView(makeMagicPill(tr("Drag on Paper", "कागज़ पर ड्रैग"), "#DBEAFE", "#1D4ED8", v -> openDragPhotoCanvasSheet(rawBmp, 0, -1, 0)));
            smartAutoStrip.addView(makeMagicPill("AI BG Cutout", "#EDE9FE", "#5B21B6", v -> openAiBackgroundCutoutDialog()));
            smartAutoStrip.addView(makeMagicPill("Passport Sheet", "#FCE7F3", "#BE185D", v -> {
                if (rawBmp != null) openPassportCustomDialog(rawBmp); else startPassportSheet();
            }));
            smartAutoStrip.addView(makeMagicPill("Auto Enhance", "#DCFCE7", "#166534", v -> {
                editBright = 12; editContrast = 125; editSat = 115; shadowFixOn = true;
                sbBright.setProgress(112); sbContrast.setProgress(75); sbSat.setProgress(115); applyEditsToPreview();
                showCoolToast("Photo auto-enhanced!");
            }));
            smartAutoStrip.addView(makeMagicPill("Under 50KB", "#DBEAFE", "#1D4ED8", v -> compressPhotoToTargetKb(50)));
            smartAutoStrip.addView(makeMagicPill("Photo Studio", "#FEF3C7", "#92400E", v -> openStudioBottomSheet()));
        } else if (docKind == 3) {
            smartAutoTitle.setText(tr("Smart Scan Actions", "स्मार्ट स्कैन टूल्स"));
            smartAutoStrip.addView(makeMagicPill("Magic White", "#DCFCE7", "#166534", v -> {
                bgCleanMode = 1; shadowFixOn = true; setColor(2); refreshBgBtnsUi(); applyEditsToPreview();
                showCoolToast("Document whitened & sharpened!");
            }));
            smartAutoStrip.addView(makeMagicPill("+ Scan Next", "#DBEAFE", "#1D4ED8", v -> launchAiSmartScan(false)));
            smartAutoStrip.addView(makeMagicPill("Save Scan PDF", "#CCFBF1", "#0F766E", v -> saveScanBatchAsPdf()));
            smartAutoStrip.addView(makeMagicPill("AI OCR Text", "#FEF3C7", "#92400E", v -> openAiOcrDialog()));
            smartAutoStrip.addView(makeMagicPill("Free Crop", "#EDE9FE", "#5B21B6", v -> openFreeCropDialog()));
        } else {
            smartAutoTitle.setText(tr("Smart ID Card Actions", "स्मार्ट ID कार्ड टूल्स"));
            smartAutoStrip.addView(makeMagicPill("Swap F/B", "#DBEAFE", "#1D4ED8", v -> { Bitmap t = idFront; idFront = idBack; idBack = t; buildIdSheet(); }));
            smartAutoStrip.addView(makeMagicPill("Mask ID", "#FCE7F3", "#9D174D", v -> { maskIdDigits = !maskIdDigits; buildIdSheet(); showCoolToast(maskIdDigits ? "ID Digits Masked" : "Mask Removed"); }));
            smartAutoStrip.addView(makeMagicPill("Crop / +2nd", "#DCFCE7", "#166534", v -> openIdAdjustMenu()));
            smartAutoStrip.addView(makeMagicPill("Save PDF", "#EDE9FE", "#5B21B6", v -> saveCurrentAsPdf()));
        }
    }

    private boolean isStatusOnline(String st) {
        if (st == null || st.trim().isEmpty()) return false;
        String low = st.toLowerCase(Locale.US);
        return !low.startsWith("offline") && !low.contains("disconnected") && !low.contains("not reachable") && !low.contains("wi-fi is off");
    }

    private void autoSmartConnectPrinter() {
        if (manuallyDisconnected) { updatePrinterConnUi(false, tr("Disconnected", "डिस्कनेक्ट")); return; }
        checkUsb();
        if (usbPrinter != null) {
            connMode = "USB OTG";
            releaseDualNetworkCellular();
            uiHandler.post(this::refreshModeUi);
            updatePrinterConnUi(true, "USB OTG (" + usbPrinter.getProductName() + ")");
            return;
        }
        if ("USB OTG".equals(connMode)) {
            updatePrinterConnUi(false, tr("USB Disconnected", "USB केबल नहीं जुड़ी"));
            return;
        }
        ioEx.execute(() -> {
            String st = queryNetworkPrinterStatus(printerIp);
            if (isStatusOnline(st)) {
                updatePrinterConnUi(true, st);
                return;
            }
            String wdSt = queryNetworkPrinterStatus("192.168.223.1");
            if (isStatusOnline(wdSt)) {
                printerIp = "192.168.223.1"; connMode = "Wi-Fi Direct";
                initDualNetworkCellular();
                getSharedPreferences("aman_print_prefs", MODE_PRIVATE).edit()
                        .putString("last_conn_mode", connMode).putString("last_printer_ip", printerIp).apply();
                uiHandler.post(this::refreshModeUi);
                updatePrinterConnUi(true, wdSt);
                return;
            }
            updatePrinterConnUi(false, st);
            autoReconnectSavedPrinter();
        });
    }

    private LinearLayout makeVerticalInkBottle(String label, int pct, int liquidColor) {
        LinearLayout col = new LinearLayout(this);
        col.setOrientation(LinearLayout.VERTICAL);
        col.setGravity(Gravity.CENTER);
        col.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));

        View cap = new View(this);
        cap.setBackground(bg(liquidColor, 0, 0, 4));
        cap.setLayoutParams(new LinearLayout.LayoutParams(dp(22), dp(7)));
        col.addView(cap);

        FrameLayout bottle = new FrameLayout(this);
        bottle.setBackground(bg(darkUi ? Color.parseColor("#1E293B") : Color.parseColor("#F1F5F9"),
                darkUi ? Color.parseColor("#334155") : Color.parseColor("#CBD5E1"), dp(1.5f), 12));
        int bottleH = dp(78);
        LinearLayout.LayoutParams bLp = new LinearLayout.LayoutParams(dp(44), bottleH);
        bLp.setMargins(0, dp(2), 0, dp(5));
        bottle.setLayoutParams(bLp);
        bottle.setPadding(dp(3), dp(3), dp(3), dp(3));

        final View liquid = new View(this);
        liquid.setBackground(bg(liquidColor, 0, 0, 9));
        int targetH = (pct >= 0) ? Math.max(dp(6), Math.round((bottleH - dp(6)) * (Math.min(100, pct) / 100f))) : dp(28);
        FrameLayout.LayoutParams liqLp = new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(4), Gravity.BOTTOM);
        liquid.setLayoutParams(liqLp);
        bottle.addView(liquid);

        ValueAnimator fillAnim = ValueAnimator.ofInt(dp(4), targetH);
        fillAnim.setDuration(750);
        fillAnim.setInterpolator(new DecelerateInterpolator(1.6f));
        fillAnim.addUpdateListener(a -> {
            ViewGroup.LayoutParams lp = liquid.getLayoutParams();
            lp.height = (Integer) a.getAnimatedValue();
            liquid.setLayoutParams(lp);
        });
        fillAnim.start();
        col.addView(bottle);

        TextView lblTv = new TextView(this);
        lblTv.setText(label); lblTv.setTextSize(12); lblTv.setTypeface(null, Typeface.BOLD);
        lblTv.setTextColor(darkUi ? Color.parseColor("#F1F5F9") : Color.parseColor("#0F172A"));
        col.addView(lblTv);

        TextView pctTv = new TextView(this);
        pctTv.setText(pct >= 0 ? (pct + "%") : "--");
        pctTv.setTextSize(12); pctTv.setTypeface(null, Typeface.BOLD);
        pctTv.setTextColor((pct >= 0 && pct <= 20) ? Color.parseColor("#DC2626") : Color.parseColor("#64748B"));
        col.addView(pctTv);
        return col;
    }

    private void refreshPrinterTabLive() {
        if (printerInkBox == null) return;
        if (printerLiveStatusTxt != null) printerLiveStatusTxt.setText(printerName + " (" + printerIp + ") • Checking live status...");

        ioEx.execute(() -> {
            String liveSt = manuallyDisconnected ? tr("Manually disconnected", "डिस्कनेक्ट") : queryLivePrinterStatus(printerIp);
            boolean isOnlineNow = !manuallyDisconnected && isStatusOnline(liveSt);
            int kPct = -1, cPct = -1, mPct = -1, yPct = -1;
            if (isOnlineNow && !"USB OTG".equals(connMode)) {
                String xml = fetchPrinterXml("https://" + printerIp + "/DevMgmt/ConsumableConfigDyn.xml");
                if (xml == null) xml = fetchPrinterXml("http://" + printerIp + "/DevMgmt/ConsumableConfigDyn.xml");
                if (xml != null) {
                    Matcher labelMatcher = Pattern.compile("<dd:ConsumableLabelCode>([^<]+)</dd:ConsumableLabelCode>").matcher(xml);
                    Matcher pctMatcher = Pattern.compile("<dd:ConsumablePercentageLevelRemaining>(\\d+)</dd:ConsumablePercentageLevelRemaining>").matcher(xml);
                    while (labelMatcher.find()) {
                        String code = labelMatcher.group(1);
                        int pct = pctMatcher.find() ? Integer.parseInt(pctMatcher.group(1)) : -1;
                        if (code.contains("C")) cPct = pct;
                        else if (code.contains("M")) mPct = pct;
                        else if (code.contains("Y")) yPct = pct;
                        else kPct = pct;
                    }
                }
            }
            final int fk = kPct, fc = cPct, fm = mPct, fy = yPct;
            uiHandler.post(() -> {
                updatePrinterConnUi(isOnlineNow, liveSt);
                printerInkBox.removeAllViews();
                printerInkBox.addView(makeVerticalInkBottle("Black", fk, Color.parseColor("#1E293B")));
                printerInkBox.addView(makeVerticalInkBottle("Cyan", fc, Color.parseColor("#06B6D4")));
                printerInkBox.addView(makeVerticalInkBottle("Magenta", fm, Color.parseColor("#EC4899")));
                printerInkBox.addView(makeVerticalInkBottle("Yellow", fy, Color.parseColor("#EAB308")));
            });
        });

        SharedPreferences sp = getSharedPreferences("aman_print_prefs", MODE_PRIVATE);
        if (printerPresetBox != null) {
            printerPresetBox.removeAllViews();
            String preRaw = sp.getString("saved_presets", "");
            if (!preRaw.isEmpty()) {
                for (String pStr : preRaw.split("\\|")) {
                    String[] f = pStr.split(";");
                    if (f.length < 9) continue;
                    Button pb = cleanBtn("Apply Preset: " + f[0], "#EFF6FF", "#1D4ED8", v -> {
                        try {
                            sizeSp.setSelection(Integer.parseInt(f[1]));
                            qualSp.setSelection(Integer.parseInt(f[2]));
                            setColor(Integer.parseInt(f[3]));
                            multiSp.setSelection(Integer.parseInt(f[4]));
                            duplexSp.setSelection(Integer.parseInt(f[5]));
                            orientationMode = Integer.parseInt(f[6]); refreshOrientUi();
                            inkSaverOn = "1".equals(f[7]); inkSaverCheck.setChecked(inkSaverOn);
                            copyCount = Math.max(1, Integer.parseInt(f[8])); copyValTxt.setText(String.valueOf(copyCount));
                            updateEstBadge(); applyEditsToPreview();
                            showCoolToast("Applied preset: " + f[0]);
                        } catch (Exception ignored) {}
                    });
                    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(38));
                    lp.setMargins(0, dp(4), 0, 0); pb.setLayoutParams(lp);
                    printerPresetBox.addView(pb);
                }
            }
        }

        if (printerHistoryBox != null) {
            printerHistoryBox.removeAllViews();
            String histRaw = sp.getString("print_history", "");
            if (histRaw.isEmpty()) {
                TextView empty = new TextView(this);
                empty.setText("No print jobs yet — your recent prints will appear here for 1-tap reprint.");
                empty.setTextSize(12); empty.setTextColor(darkUi ? Color.parseColor("#94A3B8") : Color.parseColor("#64748B"));
                printerHistoryBox.addView(empty);
            } else {
                int shown = 0;
                for (String h : histRaw.split("\\|")) {
                    if (shown >= 5) break;
                    String[] parts = h.split(";;");
                    if (parts.length < 2) continue;
                    final String uriStr = parts.length >= 3 ? parts[2] : "";
                    Button hb = cleanBtn(parts[0] + " • " + parts[1] + (uriStr.isEmpty() ? "" : "  [Reprint]"), "#F1F5F9", "#0F172A", v -> {
                        if (!uriStr.isEmpty()) {
                            try { loadUri(Uri.parse(uriStr)); switchTab(0); showCoolToast("Loaded for 1-tap Reprint!"); }
                            catch (Exception e) { showCoolToast("Original file moved/deleted"); }
                        }
                    });
                    LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(38));
                    lp.setMargins(0, dp(5), 0, 0); hb.setLayoutParams(lp);
                    printerHistoryBox.addView(hb);
                    shown++;
                }
            }
        }
    }

    private void checkAppUpdateSilently() {
        if (!hasActiveInternet()) return;
        ioEx.execute(() -> {
            try {
                HttpURLConnection c = openInternetHttp("https://api.github.com/repos/abhishe0k9-maker/Abhishek-print-/releases/latest", "GET", 5000, 8000);
                c.setRequestProperty("Accept", "application/vnd.github+json");
                if (c.getResponseCode() != 200) return;
                StringBuilder sb = new StringBuilder();
                try (BufferedReader br = new BufferedReader(new InputStreamReader(c.getInputStream()))) {
                    String line; while ((line = br.readLine()) != null) sb.append(line);
                }
                JSONObject json = new JSONObject(sb.toString());
                String published = json.optString("published_at", "");
                String pageUrl = json.optString("html_url", "https://github.com/abhishe0k9-maker/Abhishek-print-/releases");
                String apkUrl = pageUrl;
                JSONArray assets = json.optJSONArray("assets");
                if (assets != null) {
                    for (int i = 0; i < assets.length(); i++) {
                        JSONObject a = assets.getJSONObject(i);
                        if (a.optString("name", "").endsWith(".apk")) {
                            apkUrl = a.optString("browser_download_url", pageUrl);
                            break;
                        }
                    }
                }
                long relMs = parseIsoUtcMillis(published);
                long instMs = getInstalledUpdateTimeMs();
                SharedPreferences sp = getSharedPreferences("aman_print_prefs", MODE_PRIVATE);
                String seenPub = sp.getString("seen_release_pub", "");
                boolean newerThanInstall = (relMs > 0L && instMs > 0L) ? (relMs > instMs + 120000L) : (!seenPub.isEmpty() && !published.equals(seenPub));
                if (newerThanInstall && !published.isEmpty() && !published.equals(seenPub)) {
                    pendingUpdateUrl = apkUrl;
                    sp.edit().putString("seen_release_pub", published).apply();
                    uiHandler.post(() -> {
                        if (updateBannerBox != null) {
                            updateBannerBox.setVisibility(View.VISIBLE);
                            updateBannerBox.setAlpha(0f); updateBannerBox.setTranslationY(-dp(20));
                            updateBannerBox.animate().alpha(1f).translationY(0f).setDuration(300).start();
                        }
                    });
                } else if (seenPub.isEmpty() && !published.isEmpty()) {
                    sp.edit().putString("seen_release_pub", published).apply();
                }
            } catch (Exception ignored) {}
        });
    }

    private Button makeSmallChip(String text, String bgHex, String fgHex, View.OnClickListener l) {
        Button b = new Button(this);
        b.setText(text); b.setAllCaps(false); b.setSingleLine(true); b.setTextSize(12); b.setTypeface(null, Typeface.BOLD);
        b.setContentDescription(text);
        b.setTextColor(Color.parseColor(fgHex)); b.setBackground(bg(Color.parseColor(bgHex), 0, 0, 11));
        b.setPadding(dp(11), dp(4), dp(11), dp(4)); b.setMinHeight(0); b.setMinimumHeight(0); b.setMinWidth(dp(36)); b.setMinimumWidth(dp(36));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT, dp(36));
        lp.setMargins(dp(5), 0, 0, 0); b.setLayoutParams(lp);
        b.setOnClickListener(l);
        return b;
    }

    private interface SliderCb { void onVal(int v); }
    private SeekBar addEditorSlider(LinearLayout parent, String title, int max, int def, SliderCb cb) {
        parent.addView(lbl(title + ":"));
        SeekBar sb = new SeekBar(this);
        sb.setMax(max); sb.setProgress(def);
        sb.setProgressTintList(ColorStateList.valueOf(Color.parseColor("#0F5A9C")));
        sb.setThumbTintList(ColorStateList.valueOf(Color.parseColor("#0F5A9C")));
        sb.setOnSeekBarChangeListener(new SeekBar.OnSeekBarChangeListener() {
            @Override public void onProgressChanged(SeekBar s, int p, boolean fromUser) { if (fromUser) cb.onVal(p); }
            @Override public void onStartTrackingTouch(SeekBar s) {}
            @Override public void onStopTrackingTouch(SeekBar s) {}
        });
        parent.addView(sb);
        return sb;
    }

    private void resetEditsOnly() {
        editBright = 0; editContrast = 100; editSat = 100; editWarmth = 0; bgCleanMode = 0; rotationDeg = 0; shadowFixOn = false; bgTol = 92;
        if (sbBright != null) { sbBright.setProgress(100); sbContrast.setProgress(50); sbSat.setProgress(100); sbWarmth.setProgress(50); if (sbBgTol != null) sbBgTol.setProgress(72); refreshBgBtnsUi(); }
    }

    private void refreshBgBtnsUi() {
        for (int i = 0; i < bgBtns.length; i++) {
            boolean act = (i == bgCleanMode);
            bgBtns[i].setBackground(bg(act ? Color.parseColor("#0F5A9C") : Color.parseColor("#F1F5F9"), 0, 0, 8));
            bgBtns[i].setTextColor(act ? Color.WHITE : Color.parseColor("#334155"));
        }
    }

    // LIVE WYSIWYG PAPER PREVIEW: Renders edited page on a realistic physical paper sheet with margins, punch holes & N-up grid!
    private void applyEditsToPreview() {
        if (rawBmp == null) return;
        if (pdfRen == null && rawBmp != persistedBmpRef && !isRestoringState) {
            persistActiveBitmapAsync(rawBmp);
        }
        final Bitmap src = rawBmp;
        final int token = ++previewToken;
        final int multiIdx = (multiSp != null) ? multiSp.getSelectedItemPosition() : 0;
        final int marginIdx = (marginSp != null) ? marginSp.getSelectedItemPosition() : 0;
        final int scaleIdx = (scaleSp != null) ? scaleSp.getSelectedItemPosition() : 0;
        final int[] pts = (sizeSp != null) ? getSelectedPaperPoints() : new int[]{595, 842};
        final boolean isLand = (orientationMode == 1) || (multiIdx == 5);
        final boolean isDark = darkUi;

        previewEx.execute(() -> {
            if (token != previewToken) return;
            if (previewBaseOf != src) {
                previewBase = scaleDownForPreview(src, 1000);
                previewBaseOf = src;
            }
            if (token != previewToken) return;
            final Bitmap edited = applyAllEdits(previewBase);
            final Bitmap sheetMockup = renderWysiwygPaperPreview(edited, pts, isLand, marginIdx, scaleIdx, multiIdx, isDark);
            uiHandler.post(() -> {
                if (token == previewToken && edited != null) {
                    boolean firstReveal = (previewImg.getTag() == null || !previewImg.getTag().equals(src));
                    previewImg.setImageBitmap(sheetMockup != null ? sheetMockup : edited);
                    previewImg.setTag(src);
                    if (studioPreviewImg != null) studioPreviewImg.setImageBitmap(edited);
                    refreshQuickSummaryChips();
                    if (firstReveal) {
                        previewImg.setAlpha(0.55f);
                        previewImg.setScaleX(0.94f); previewImg.setScaleY(0.94f);
                        previewImg.animate().alpha(1f).scaleX(1f).scaleY(1f).setDuration(250)
                                .setInterpolator(new OvershootInterpolator(1.25f)).start();
                    }
                }
            });
        });
    }

    private Bitmap renderWysiwygPaperPreview(Bitmap content, int[] pts, boolean isLand, int mg, int sc, int multi, boolean isDark) {
        if (content == null) return null;
        float ptW = isLand ? pts[1] : pts[0];
        float ptH = isLand ? pts[0] : pts[1];
        float ratio = ptW / Math.max(1f, ptH);
        int maxSheet = 720;
        int pw = (ratio >= 1f) ? maxSheet : Math.round(maxSheet * ratio);
        int ph = (ratio >= 1f) ? Math.round(maxSheet / ratio) : maxSheet;
        int pad = 28;
        Bitmap desk = Bitmap.createBitmap(pw + pad * 2, ph + pad * 2, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(desk);
        c.drawColor(isDark ? Color.parseColor("#0B1220") : Color.parseColor("#E6ECF5"));

        Paint shP = new Paint(Paint.ANTI_ALIAS_FLAG);
        shP.setColor(isDark ? Color.argb(120, 0, 0, 0) : Color.argb(42, 15, 23, 42));
        c.drawRoundRect(pad + 5, pad + 9, pad + pw + 5, pad + ph + 9, 10, 10, shP);

        Paint paperP = new Paint(Paint.ANTI_ALIAS_FLAG);
        paperP.setColor(Color.WHITE);
        c.drawRoundRect(pad, pad, pad + pw, pad + ph, 6, 6, paperP);

        int lm = (mg == 2) ? Math.round(pw * 0.088f) : (mg == 1 ? 0 : Math.round(pw * 0.028f));
        int pm = (mg == 1) ? 0 : Math.round(pw * 0.028f);
        Rect inner = new Rect(pad + lm, pad + pm, pad + pw - pm, pad + ph - pm);

        if (multi == 1 || multi == 2 || multi == 3 || multi == 4 || multi == 5) {
            int cols = (multi == 1) ? 1 : (multi == 4 ? 3 : 2);
            int rows = (multi == 5) ? 1 : (multi == 3 || multi == 4 ? 3 : 2);
            int gap = 8;
            int cw = (inner.width() - gap * (cols - 1)) / cols;
            int ch = (inner.height() - gap * (rows - 1)) / rows;
            Paint slotP = new Paint(Paint.ANTI_ALIAS_FLAG);
            slotP.setColor(Color.parseColor("#F1F5F9"));
            Paint borderP = new Paint(Paint.ANTI_ALIAS_FLAG);
            borderP.setStyle(Paint.Style.STROKE); borderP.setColor(Color.parseColor("#CBD5E1")); borderP.setStrokeWidth(1.5f);
            for (int r = 0; r < rows; r++) {
                for (int col = 0; col < cols; col++) {
                    int l = inner.left + col * (cw + gap);
                    int t = inner.top + r * (ch + gap);
                    Rect cell = new Rect(l, t, l + cw, t + ch);
                    if (r == 0 && col == 0) {
                        drawFit(c, content, cell, sc);
                    } else {
                        c.drawRect(cell, slotP);
                        Paint txtP = new Paint(Paint.ANTI_ALIAS_FLAG);
                        txtP.setColor(Color.parseColor("#94A3B8")); txtP.setTextSize(18f); txtP.setTextAlign(Paint.Align.CENTER);
                        c.drawText("P" + (r * cols + col + 1), cell.centerX(), cell.centerY() + 6, txtP);
                    }
                    c.drawRect(cell, borderP);
                }
            }
            if (multi == 5) {
                Paint foldP = new Paint(Paint.ANTI_ALIAS_FLAG);
                foldP.setColor(Color.parseColor("#3B82F6")); foldP.setStrokeWidth(2.5f);
                foldP.setPathEffect(new DashPathEffect(new float[]{10, 8}, 0));
                c.drawLine(pad + pw / 2f, pad, pad + pw / 2f, pad + ph, foldP);
            }
        } else {
            drawFit(c, content, inner, sc);
            if (multi == 6) {
                Paint cutP = new Paint(Paint.ANTI_ALIAS_FLAG);
                cutP.setColor(Color.parseColor("#EF4444")); cutP.setStrokeWidth(2.5f);
                cutP.setPathEffect(new DashPathEffect(new float[]{12, 8}, 0));
                c.drawLine(pad + pw / 2f, pad, pad + pw / 2f, pad + ph, cutP);
                c.drawLine(pad, pad + ph / 2f, pad + pw, pad + ph / 2f, cutP);
            }
        }

        if (mg == 2) {
            Paint holeP = new Paint(Paint.ANTI_ALIAS_FLAG);
            holeP.setColor(isDark ? Color.parseColor("#1E293B") : Color.parseColor("#CBD5E1"));
            float hx = pad + lm * 0.45f;
            c.drawCircle(hx, pad + ph * 0.25f, 8f, holeP);
            c.drawCircle(hx, pad + ph * 0.50f, 8f, holeP);
            c.drawCircle(hx, pad + ph * 0.75f, 8f, holeP);
        }

        Paint edgeP = new Paint(Paint.ANTI_ALIAS_FLAG);
        edgeP.setStyle(Paint.Style.STROKE); edgeP.setColor(Color.parseColor("#CBD5E1")); edgeP.setStrokeWidth(1.5f);
        c.drawRoundRect(pad, pad, pad + pw, pad + ph, 6, 6, edgeP);
        return desk;
    }

    private Bitmap scaleDownForPreview(Bitmap b, int maxSide) {
        if (b == null) return null;
        int m = Math.max(b.getWidth(), b.getHeight());
        if (m <= maxSide) return b;
        float s = maxSide / (float) m;
        return Bitmap.createScaledBitmap(b, Math.max(1, Math.round(b.getWidth() * s)), Math.max(1, Math.round(b.getHeight() * s)), true);
    }

    private Bitmap applyAllEdits(Bitmap src) {
        if (src == null) return null;
        Bitmap working = src;
        int totalRot = rotationDeg;
        if (pdfRen != null && pageRotations.containsKey(curPage)) {
            totalRot = (totalRot + pageRotations.get(curPage)) % 360;
        }
        if (totalRot != 0) {
            Matrix m = new Matrix(); m.postRotate(totalRot);
            working = Bitmap.createBitmap(working, 0, 0, working.getWidth(), working.getHeight(), m, true);
        }
        int w = working.getWidth(), h = working.getHeight();
        Bitmap out = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(out);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        ColorMatrix cm = new ColorMatrix();
        cm.setSaturation((colorMode != 0) ? 0f : (editSat / 100f));
        float con = (editContrast / 100f) * (colorMode == 2 ? 1.55f : 1f);
        float br = editBright * 1.4f;
        if (shadowFixOn) { con *= 1.18f; br += 22f; }
        if (inkSaverOn) { con *= 0.85f; br += 36f; }
        float tr = (-0.5f * con + 0.5f) * 255f + br;
        float rWarm = 1f + (editWarmth > 0 ? editWarmth * 0.005f : 0f);
        float bCool = 1f + (editWarmth < 0 ? -editWarmth * 0.006f : 0f);
        cm.postConcat(new ColorMatrix(new float[]{con * rWarm,0,0,0,tr, 0,con,0,0,tr, 0,0,con * bCool,0,tr, 0,0,0,1,0}));
        p.setColorFilter(new ColorMatrixColorFilter(cm));
        c.drawBitmap(working, 0, 0, p);

        if (bgCleanMode > 0 || shadowFixOn) {
            int[] px = new int[w * h];
            out.getPixels(px, 0, w, 0, 0, w, h);
            int c1 = px[0], c2 = px[Math.max(0, w - 1)];
            int brg = (((c1 >> 16) & 0xFF) + ((c2 >> 16) & 0xFF)) / 2;
            int bgg = (((c1 >> 8) & 0xFF) + ((c2 >> 8) & 0xFF)) / 2;
            int bbg = ((c1 & 0xFF) + (c2 & 0xFF)) / 2;
            int targetBg = Color.WHITE;
            if (bgCleanMode == 3) targetBg = Color.parseColor("#D6EAFF");
            else if (bgCleanMode == 4) targetBg = Color.parseColor("#E04B4B");
            else if (bgCleanMode == 5) targetBg = Color.parseColor("#D9DDE3");
            for (int i = 0; i < px.length; i++) {
                int v = px[i], r = (v >> 16) & 0xFF, g = (v >> 8) & 0xFF, b = v & 0xFF;
                int lum = (r * 77 + g * 150 + b * 29) >> 8;
                int dif = Math.max(r, Math.max(g, b)) - Math.min(r, Math.min(g, b));
                if (shadowFixOn && lum > 155 && dif < 38) {
                    px[i] = Color.WHITE;
                } else if (bgCleanMode == 1) {
                    if (lum > 182 && dif < 45) px[i] = Color.WHITE;
                } else if (bgCleanMode >= 2 && Math.abs(r - brg) + Math.abs(g - bgg) + Math.abs(b - bbg) < bgTol) {
                    px[i] = targetBg;
                }
            }
            out.setPixels(px, 0, w, 0, 0, w, h);
        }

        drawDocumentOverlays(c, w, h, curPage + 1, Math.max(1, totalPages));
        return out;
    }

    private void drawDocumentOverlays(Canvas c, int w, int h, int pageNum, int pageTotal) {
        if (!watermarkText.isEmpty()) {
            Paint wp = new Paint(Paint.ANTI_ALIAS_FLAG);
            wp.setColor(Color.argb(46, 15, 90, 156));
            wp.setTextSize(Math.max(28f, w * 0.085f));
            wp.setTypeface(Typeface.DEFAULT_BOLD);
            wp.setTextAlign(Paint.Align.CENTER);
            c.save();
            c.rotate(-32f, w / 2f, h / 2f);
            c.drawText(watermarkText, w / 2f, h / 2f, wp);
            c.restore();
        }
        if (!headerFooterText.isEmpty()) {
            Paint hp = new Paint(Paint.ANTI_ALIAS_FLAG);
            hp.setColor(Color.DKGRAY);
            hp.setTextSize(Math.max(18f, w * 0.022f));
            hp.setTextAlign(Paint.Align.CENTER);
            c.drawText(headerFooterText, w / 2f, Math.max(28f, h * 0.028f), hp);
        }
        if (pageNumEnabled) {
            Paint np = new Paint(Paint.ANTI_ALIAS_FLAG);
            np.setColor(Color.DKGRAY);
            np.setTextSize(Math.max(18f, w * 0.022f));
            np.setTextAlign(Paint.Align.RIGHT);
            c.drawText("Page " + pageNum + " / " + pageTotal, w - Math.max(20f, w * 0.03f), h - Math.max(18f, h * 0.02f), np);
        }
    }

    private void toggleAppTheme() {
        darkUi = !darkUi;
        getSharedPreferences("aman_print_prefs", MODE_PRIVATE).edit().putBoolean("dark_ui", darkUi).apply();
        applyAppThemeUi();
    }

    private void applyAppThemeUi() {
        int[] ac = getAccentColors();
        try { getWindow().setStatusBarColor(darkUi ? Color.parseColor("#090E1A") : ac[0]); } catch (Exception ignored) {}
        if (topHeaderBox != null) {
            GradientDrawable hg = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{ac[0], ac[1], ac[2]});
            float rb = dp(24);
            hg.setCornerRadii(new float[]{0, 0, 0, 0, rb, rb, rb, rb});
            topHeaderBox.setBackground(hg);
        }
        if (openHeroBtnRef != null) openHeroBtnRef.setBackground(grad(ac[1], ac[2], 16));
        if (printCtaBtn != null) printCtaBtn.setBackground(grad(ac[1], ac[2], 16));
        if (themeBtn != null) themeBtn.setText(darkUi ? tr("Light", "लाइट") : tr("Dark", "डार्क"));
        if (outerRoot != null) outerRoot.setBackgroundColor(darkUi ? Color.parseColor("#090E1A") : Color.parseColor("#F4F6FB"));
        if (stickyBar != null) stickyBar.setBackgroundColor(darkUi ? Color.parseColor("#131C2E") : Color.WHITE);
        if (bottomNavBar != null) bottomNavBar.setBackgroundColor(darkUi ? Color.parseColor("#0F172A") : Color.WHITE);
        if (estBadgeTxt != null) estBadgeTxt.setTextColor(darkUi ? Color.parseColor("#CBD5E1") : Color.parseColor("#475569"));
        for (LinearLayout card : themedCards) {
            card.setBackground(makeRippleBg(darkUi ? Color.parseColor("#131C2E") : Color.WHITE,
                    darkUi ? Color.parseColor("#1F2D47") : Color.parseColor("#E5EAF3"), dp(1), 18, Color.parseColor("#142563EB")));
            tintCardTexts(card, darkUi);
        }
        for (Runnable r : themeUpdaters) r.run();
        for (TextView sh : sectionHeadings) sh.setTextColor(darkUi ? ac[5] : ac[1]);
        refreshAccentPickerUi();
        updatePrinterConnUi(printerConnected, null);
        applyToolFilter(currentToolFilter);
        refreshRecentBar();
        refreshBottomNavUi(false);
        if (currentTab == 2) refreshPrinterTabLive();
        if (rawBmp == null && pdfRen == null) showEmptyHintPreview(); else applyEditsToPreview();
    }

    private void tintCardTexts(ViewGroup vg, boolean isDark) {
        if ("keep_tint".equals(vg.getTag())) return;
        for (int i = 0; i < vg.getChildCount(); i++) {
            View ch = vg.getChildAt(i);
            if ("keep_tint".equals(ch.getTag())) continue;
            if (ch instanceof ViewGroup && !(ch instanceof Spinner)) {
                tintCardTexts((ViewGroup) ch, isDark);
            } else if (ch instanceof CheckBox) {
                ((CheckBox) ch).setTextColor(isDark ? Color.parseColor("#F1F5F9") : Color.parseColor("#0F172A"));
            } else if (ch instanceof TextView && !(ch instanceof Button) && !(ch instanceof EditText)) {
                TextView tv = (TextView) ch;
                if (tv == advToggleTxt || tv == editToggleTxt || tv == smartAutoTitle) {
                    tv.setTextColor(isDark ? Color.parseColor("#38BDF8") : Color.parseColor("#2563EB"));
                } else if ("sub_text".equals(tv.getTag())) {
                    tv.setTextColor(isDark ? Color.parseColor("#94A3B8") : Color.parseColor("#64748B"));
                } else {
                    tv.setTextColor(isDark ? Color.parseColor("#F1F5F9") : Color.parseColor("#0F172A"));
                }
            }
        }
    }

    private void toggleLanguage() {
        hindiUi = !hindiUi;
        getSharedPreferences("aman_print_prefs", MODE_PRIVATE).edit().putBoolean("hindi_ui", hindiUi).apply();
        applyLanguageUi();
        showCoolToast(hindiUi ? "हिंदी भाषा चालू हो गई" : "English UI Active");
    }

    private void applyLanguageUi() {
        if (langBtn != null) langBtn.setText(hindiUi ? "EN" : "हिंदी");
        if (printCtaBtn != null) printCtaBtn.setText(tr("PRINT NOW", "प्रिंट करें"));
        if (themeBtn != null) themeBtn.setText(darkUi ? tr("Light", "लाइट") : tr("Dark", "डार्क"));
        String[] navTitles = {tr("Home", "होम"), tr("Tools", "टूल्स"), tr("Printer", "प्रिंटर")};
        for (int i = 0; i < 3; i++) if (navLabels[i] != null) navLabels[i].setText(navTitles[i]);
        for (Runnable r : langUpdaters) r.run();
        refreshRecentBar();
        refreshQuickSummaryChips();
        if (currentDocKind > 0) updateSmartAutoBar(currentDocKind);
        if (rawBmp == null && pdfRen == null) {
            if (pageTxt != null) pageTxt.setText(tr("Tap below to open a file or scan", "फ़ाइल चुनने या स्कैन करने के लिए टैप करें"));
            showEmptyHintPreview();
        }
        updateEstBadge();
    }

    private void updateEstBadge() {
        int pages = 1;
        if (pdfRen != null) { pages = 0; for (int p : pageOrder) if (selectedPages.contains(p)) pages++; pages = Math.max(1, pages); }
        estBadgeTxt.setText(copyCount + (hindiUi ? " कॉपी • " : " Copy • ") + pages + (hindiUi ? " पेज\n" : " Pg\n")
                + (inkSaverOn ? "Ink Saver" : "Standard"));
    }

    private LinearLayout card() {
        LinearLayout c = new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL);
        c.setBackground(bg(darkUi ? Color.parseColor("#1E293B") : Color.WHITE,
                darkUi ? Color.parseColor("#334155") : Color.parseColor("#E2E8F0"), dp(1), 16));
        c.setPadding(dp(14), dp(14), dp(14), dp(14)); c.setElevation(dp(2));
        LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0, dp(10), 0, 0); c.setLayoutParams(lp);
        themedCards.add(c);
        return c;
    }

    private Button iconTile(String t, int iconId, String bgHex, String fgHex, View.OnClickListener l) {
        Button b = new Button(this);
        b.setText(t); b.setAllCaps(false); b.setSingleLine(true); b.setTextSize(13); b.setTypeface(null, Typeface.BOLD);
        b.setContentDescription(t);
        int fg = Color.parseColor(fgHex);
        b.setTextColor(fg); b.setBackground(makeRippleBg(Color.parseColor(bgHex), 0, 0, 14, Color.parseColor("#220F5A9C")));
        b.setCompoundDrawablesWithIntrinsicBounds(makeVectorIcon(iconId, fg), null, null, null);
        b.setCompoundDrawablePadding(dp(6));
        b.setPadding(dp(10), 0, dp(10), 0); b.setMinHeight(0); b.setMinimumHeight(0); b.setStateListAnimator(null);
        b.setLayoutParams(new LinearLayout.LayoutParams(0, dp(48), 1f));
        bounce(b); b.setOnClickListener(l); return b;
    }

    private Button cleanBtn(String t, String bgHex, String fgHex, View.OnClickListener l) {
        Button b = new Button(this);
        b.setText(t); b.setAllCaps(false); b.setSingleLine(true); b.setTextSize(13); b.setTypeface(null, Typeface.BOLD);
        b.setContentDescription(t);
        b.setTextColor(Color.parseColor(fgHex)); b.setBackground(makeRippleBg(Color.parseColor(bgHex), 0, 0, 12, Color.parseColor("#22000000")));
        b.setPadding(dp(8), 0, dp(8), 0); b.setMinHeight(0); b.setMinimumHeight(0); b.setStateListAnimator(null);
        b.setLayoutParams(new LinearLayout.LayoutParams(0, dp(44), 1f));
        bounce(b); b.setOnClickListener(l); return b;
    }

    private void gap(LinearLayout r, int w) { View v = new View(this); v.setLayoutParams(new LinearLayout.LayoutParams(dp(w), 1)); r.addView(v); }
    private TextView secTitle(String t) { TextView tv = new TextView(this); tv.setText(t); tv.setTextSize(14); tv.setTypeface(null, Typeface.BOLD); tv.setTextColor(Color.parseColor("#0F172A")); tv.setPadding(0, 0, 0, dp(8)); return tv; }
    private TextView lbl(String t) { TextView tv = new TextView(this); tv.setText(t); tv.setTextSize(12); tv.setTypeface(null, Typeface.BOLD); tv.setTextColor(Color.parseColor("#475569")); tv.setPadding(0, dp(8), 0, dp(4)); return tv; }

    private Spinner spin(String[] items) {
        Spinner s = new Spinner(this);
        s.setBackground(bg(Color.parseColor("#F8FAFC"), Color.parseColor("#CBD5E1"), dp(1), 10));
        s.setPadding(dp(8), dp(4), dp(8), dp(4));
        s.setAdapter(new ArrayAdapter<String>(this, android.R.layout.simple_spinner_item, items) {
            @Override public View getView(int p, View cv, ViewGroup pr) {
                TextView tv = (TextView) super.getView(p, cv, pr);
                tv.setTextColor(Color.parseColor("#0F172A")); tv.setTextSize(13); tv.setTypeface(null, Typeface.BOLD); return tv;
            }
            @Override public View getDropDownView(int p, View cv, ViewGroup pr) {
                TextView tv = (TextView) super.getDropDownView(p, cv, pr);
                tv.setTextColor(Color.parseColor("#0F172A")); tv.setBackgroundColor(Color.WHITE);
                tv.setPadding(dp(14), dp(12), dp(14), dp(12)); tv.setTextSize(13); return tv;
            }
        });
        return s;
    }

    private void showEmptyHintPreview() {
        Bitmap ph = Bitmap.createBitmap(760, 360, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(ph);
        c.drawColor(darkUi ? Color.parseColor("#0F172A") : Color.parseColor("#F8FAFF"));
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setStyle(Paint.Style.STROKE); p.setColor(darkUi ? Color.parseColor("#334155") : Color.parseColor("#93C5FD")); p.setStrokeWidth(4);
        p.setPathEffect(new DashPathEffect(new float[]{16, 12}, 0));
        c.drawRoundRect(26, 26, 734, 334, 34, 34, p);
        p.setPathEffect(null);

        // Glowing circular upload badge
        p.setStyle(Paint.Style.FILL);
        p.setColor(darkUi ? Color.parseColor("#1E3A5F") : Color.parseColor("#DBEAFE"));
        c.drawCircle(380, 122, 52, p);
        p.setColor(darkUi ? Color.parseColor("#38BDF8") : Color.parseColor("#2563EB"));
        p.setStyle(Paint.Style.STROKE); p.setStrokeWidth(7); p.setStrokeCap(Paint.Cap.ROUND);
        c.drawLine(380, 146, 380, 98, p);
        c.drawLine(360, 118, 380, 98, p);
        c.drawLine(400, 118, 380, 98, p);

        p.setStyle(Paint.Style.FILL);
        p.setColor(darkUi ? Color.parseColor("#F1F5F9") : Color.parseColor("#0F172A"));
        p.setTextAlign(Paint.Align.CENTER); p.setTextSize(32); p.setTypeface(Typeface.DEFAULT_BOLD);
        c.drawText(tr("Tap to Open PDF or Photo", "PDF या फ़ोटो खोलने के लिए टैप करें"), 380, 224, p);
        p.setTextSize(22); p.setTypeface(Typeface.DEFAULT);
        p.setColor(darkUi ? Color.parseColor("#94A3B8") : Color.parseColor("#64748B"));
        c.drawText(tr("Auto-detects PDF, ID Card, Passport & AI Tools", "फ़ाइल चुनते ही स्मार्ट AI टूल्स अपने आप दिखेंगे"), 380, 266, p);
        if (previewImg != null) { previewImg.setTag(null); previewImg.setImageBitmap(ph); }
        if (studioPreviewImg != null) studioPreviewImg.setImageBitmap(ph);
    }

    private void applyPreset(int idx) {
        presetMode = idx; refreshPresetUi();
        if (idx == 0) { sizeSp.setSelection(0); qualSp.setSelection(0); scaleSp.setSelection(0); setColor(0); idToolsRow1.setVisibility(View.GONE); idToolsRow2.setVisibility(View.GONE); }
        else if (idx == 1) { sizeSp.setSelection(3); qualSp.setSelection(2); scaleSp.setSelection(1); setColor(0); idToolsRow1.setVisibility(View.GONE); idToolsRow2.setVisibility(View.GONE); }
        else { sizeSp.setSelection(0); qualSp.setSelection(2); setColor(0); idDialog(); }
    }

    private void refreshPresetUi() {
        for (int i = 0; i < 3; i++) {
            boolean act = (i == presetMode);
            presetBtns[i].setBackground(bg(act ? Color.parseColor("#0F5A9C") : Color.TRANSPARENT, 0, 0, 9));
            presetBtns[i].setTextColor(act ? Color.WHITE : Color.parseColor("#334155"));
        }
    }

    private void refreshOrientUi() {
        for (int i = 0; i < 2; i++) {
            boolean act = (i == orientationMode);
            orientBtns[i].setBackground(bg(act ? Color.parseColor("#0F5A9C") : Color.parseColor("#F1F5F9"), 0, 0, 9));
            orientBtns[i].setTextColor(act ? Color.WHITE : Color.parseColor("#334155"));
        }
    }

    private void setMode(String m) {
        TransitionManager.beginDelayedTransition(rootBox, new AutoTransition().setDuration(160));
        connMode = m;
        manuallyDisconnected = false;
        refreshModeUi();
        bindToWifiNetwork(false);
        if (m.equals("Wi-Fi Direct")) {
            printerIp = "192.168.223.1";
            initDualNetworkCellular();
        } else {
            releaseDualNetworkCellular();
            if (m.equals("USB OTG")) checkUsb();
        }
        getSharedPreferences("aman_print_prefs", MODE_PRIVATE).edit()
                .putString("last_conn_mode", connMode).putString("last_printer_ip", printerIp).apply();
        refreshPrinterTabLive();
    }

    private void refreshModeUi() {
        String[] m = {"Wi-Fi", "Wi-Fi Direct", "USB OTG"};
        for (int i = 0; i < 3; i++) {
            boolean act = m[i].equals(connMode);
            if (modeBtns[i] != null) {
                modeBtns[i].setBackground(bg(act ? Color.WHITE : Color.TRANSPARENT, 0, 0, 9));
                modeBtns[i].setTextColor(act ? Color.parseColor("#0F5A9C") : Color.parseColor("#BAE6FD"));
            }
        }
        if (badgeTxt != null) {
            badgeTxt.setText("Wi-Fi Direct".equals(connMode) ? "Direct" : ("USB OTG".equals(connMode) ? "USB" : "Wi-Fi"));
        }
    }

    private void setColor(int idx) { colorMode = idx; refreshColorUi(); applyEditsToPreview(); }
    private void refreshColorUi() {
        for (int i = 0; i < 3; i++) {
            boolean act = (i == colorMode);
            colorBtns[i].setBackground(bg(act ? (i == 0 ? Color.parseColor("#0077C8") : Color.parseColor("#1E293B")) : Color.TRANSPARENT, 0, 0, 9));
            colorBtns[i].setTextColor(act ? Color.WHITE : Color.parseColor("#334155"));
        }
    }

    private void saveRecentUri(Uri uri) {
        SharedPreferences sp = getSharedPreferences("aman_print_prefs", MODE_PRIVATE);
        String old = sp.getString("recents", "");
        List<String> list = new ArrayList<>(); list.add(uri.toString());
        for (String s : old.split("\\|")) if (!s.isEmpty() && !s.equals(uri.toString()) && list.size() < 3) list.add(s);
        sp.edit().putString("recents", TextUtils.join("|", list)).apply();
        refreshRecentBar();
    }

    private void refreshRecentBar() {
        recentRowBox.removeAllViews();
        String saved = getSharedPreferences("aman_print_prefs", MODE_PRIVATE).getString("recents", "");
        if (saved.isEmpty()) {
            recentRowBox.setVisibility(View.GONE);
            if (recentRowBox.getParent() instanceof View) ((View) recentRowBox.getParent()).setVisibility(View.GONE);
            return;
        }
        recentRowBox.setVisibility(View.VISIBLE);
        if (recentRowBox.getParent() instanceof View) ((View) recentRowBox.getParent()).setVisibility(View.VISIBLE);
        int idx = 1;
        for (String uStr : saved.split("\\|")) {
            if (uStr.isEmpty()) continue;
            final Uri u = Uri.parse(uStr);
            Button rb = cleanBtn(tr("Recent #", "फ़ाइल #") + idx++,
                    darkUi ? "#1E293B" : "#F1F5F9", darkUi ? "#E2E8F0" : "#334155",
                    v -> { pickTarget = 0; loadUri(u); });
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(32), 1f);
            lp.setMargins(0, 0, dp(6), 0); rb.setLayoutParams(lp);
            recentRowBox.addView(rb);
        }
    }

    private void loadUri(Uri uri) {
        try {
            lastLoadedUriStr = uri.toString();
            idToolsRow1.setVisibility(View.GONE); idToolsRow2.setVisibility(View.GONE);
            String mime = getContentResolver().getType(uri);
            if ((mime != null && mime.contains("pdf")) || uri.toString().toLowerCase(Locale.US).endsWith(".pdf")) {
                closePdf();
                ParcelFileDescriptor fd;
                try {
                    fd = getContentResolver().openFileDescriptor(uri, "r");
                } catch (SecurityException permEx) {
                    showCoolToast(tr("File permission expired — please re-select file", "फ़ाइल की अनुमति खत्म हो गई — कृपया फिर से चुनें"));
                    return;
                }
                if (fd == null) return;
                try {
                    synchronized (pdfLock) {
                        pdfFd = fd;
                        pdfRen = new PdfRenderer(pdfFd);
                        totalPages = pdfRen.getPageCount();
                    }
                } catch (SecurityException pwEx) {
                    closePdf();
                    promptPdfPasswordAndUnlock(uri);
                    return;
                }
                pageOrder.clear();
                pageRotations.clear();
                selectedPages.clear();
                for (int i = 0; i < totalPages; i++) {
                    pageOrder.add(i);
                    selectedPages.add(i);
                }
                activeSessionKind = 1;
                activeSessionLabel = "PDF (" + totalPages + " pages)";
                allPagesBtn.setVisibility(View.VISIBLE);
                allPagesBtn.setText("Pages (" + totalPages + ")");
                clearDocBtn.setVisibility(View.VISIBLE);
                zoomPreviewBtn.setVisibility(View.VISIBLE);
                showPdfPage(0);
                buildPdfThumbnails();
                updateEstBadge();
                setWorkspaceActive(true);
                updateCtaPulse(true);
                updateSmartAutoBar(1);
                if (currentTab != 0) switchTab(0);
                persistActivePdfAsync(uri);
                saveWorkspaceSession();
                showCoolToast(tr("PDF ready (" + totalPages + " pages) • Smart tools unlocked", totalPages + " पेज की PDF तैयार • स्मार्ट टूल्स चालू"));
            } else {
                Bitmap b = decodeSampledBitmap(uri, 2400);
                if (b == null) return;
                if (pickTarget == 3) { pickTarget = 0; openPassportCustomDialog(b); return; }
                closePdf(); totalPages = 1; rawBmp = b; previewBaseOf = null; resetEditsOnly(); applyEditsToPreview();
                updateLoadedUiState(tr("Photo Loaded — Tap preview to Zoom", "फ़ोटो लोड हुई — ज़ूम के लिए टैप करें"));
            }
        } catch (OutOfMemoryError oom) {
            Toast.makeText(this, "Image too large! Try a smaller photo.", Toast.LENGTH_LONG).show();
        } catch (Exception e) {
            showFriendlyErrorSheet("Could Not Open File", "फ़ाइल नहीं खुल पाई", explainFriendlyError(e, "This file could not be opened. Check if it is damaged or select it again.", "यह फ़ाइल खुल नहीं सकी। कृपया जाँचें कि फ़ाइल सही है या दोबारा चुनें।"), e, null);
        }
    }

    // SPEED PATCH (Fix #2): Thumbnails run on dedicated thumbEx so page taps on pdfEx are INSTANT!
    private void buildPdfThumbnails() {
        pdfThumbs.clear();
        if (pdfRen == null) return;
        final int token = ++thumbToken;
        final int n = totalPages;
        thumbEx.execute(() -> {
            for (int i = 0; i < n; i++) {
                final Bitmap th = Bitmap.createBitmap(150, 210, Bitmap.Config.ARGB_8888);
                th.eraseColor(Color.WHITE);
                synchronized (pdfLock) {
                    if (pdfRen == null || token != thumbToken) return;
                    try {
                        PdfRenderer.Page p = pdfRen.openPage(i);
                        try { p.render(th, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY); }
                        finally { p.close(); }
                    } catch (Exception ignored) {}
                }
                final boolean refresh = (i == 0) || (i % 10 == 9) || (i == n - 1);
                uiHandler.post(() -> {
                    if (token != thumbToken) return;
                    pdfThumbs.add(th);
                    if (refresh) refreshThumbStrip();
                });
            }
        });
    }

    private void refreshThumbStrip() {
        thumbStripBox.removeAllViews();
        for (int pos = 0; pos < pageOrder.size(); pos++) {
            final int origIdx = pageOrder.get(pos);
            if (origIdx >= pdfThumbs.size()) continue;
            boolean sel = selectedPages.contains(origIdx);
            boolean active = (origIdx == curPage);
            LinearLayout item = new LinearLayout(this);
            item.setOrientation(LinearLayout.VERTICAL); item.setGravity(Gravity.CENTER);
            item.setPadding(dp(5), dp(5), dp(5), dp(5));
            item.setBackground(bg(active ? Color.parseColor("#E0F2FE") : Color.parseColor("#F8FAFC"),
                    active ? Color.parseColor("#0F5A9C") : Color.parseColor("#CBD5E1"), dp(active ? 2 : 1), 10));
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(dp(74), ViewGroup.LayoutParams.WRAP_CONTENT);
            lp.setMargins(0, 0, dp(6), 0); item.setLayoutParams(lp);

            ImageView iv = new ImageView(this);
            iv.setImageBitmap(pdfThumbs.get(origIdx));
            iv.setLayoutParams(new LinearLayout.LayoutParams(dp(60), dp(82)));
            iv.setScaleType(ImageView.ScaleType.FIT_CENTER);
            item.addView(iv);

            TextView lbl = new TextView(this);
            lbl.setText((sel ? "✓ P" : "P") + (origIdx + 1));
            lbl.setTextSize(12); lbl.setTypeface(null, Typeface.BOLD);
            lbl.setTextColor(sel ? Color.parseColor("#15803D") : Color.parseColor("#94A3B8"));
            item.addView(lbl);

            item.setOnClickListener(v -> showPdfPage(origIdx));
            item.setOnLongClickListener(v -> {
                if (selectedPages.contains(origIdx)) selectedPages.remove(origIdx); else selectedPages.add(origIdx);
                syncRangeTextFromSelection(); refreshThumbStrip(); updateEstBadge(); return true;
            });
            thumbStripBox.addView(item);
        }
    }

    private void syncRangeTextFromSelection() {
        boolean all = true;
        for (int p : pageOrder) if (!selectedPages.contains(p)) { all = false; break; }
        if (all) { autoRangeText = null; pageRangeEdit.setText(""); return; }
        List<String> nums = new ArrayList<>();
        for (int p : pageOrder) if (selectedPages.contains(p)) nums.add(String.valueOf(p + 1));
        autoRangeText = TextUtils.join(",", nums);
        pageRangeEdit.setText(autoRangeText);
    }

    private List<Integer> selectedInOrder() {
        List<Integer> l = new ArrayList<>();
        for (int p : pageOrder) if (selectedPages.contains(p)) l.add(p);
        return l;
    }

    private boolean isPageOrderEdited() {
        if (pageOrder.size() != totalPages) return true;
        for (int i = 0; i < pageOrder.size(); i++) if (pageOrder.get(i) != i) return true;
        return false;
    }

    private void copySelectedPages() {
        List<Integer> sel = selectedInOrder();
        if (sel.isEmpty()) { Toast.makeText(this, "Select pages first (tick the boxes)", Toast.LENGTH_SHORT).show(); return; }
        pageClipboard.clear(); pageClipboard.addAll(sel);
        Toast.makeText(this, sel.size() + " page(s) copied", Toast.LENGTH_SHORT).show();
    }

    private void removeSelectedPages(boolean cut) {
        List<Integer> sel = selectedInOrder();
        if (sel.isEmpty()) { Toast.makeText(this, "Select pages first (tick the boxes)", Toast.LENGTH_SHORT).show(); return; }
        List<Integer> remaining = new ArrayList<>();
        for (int p : pageOrder) if (!selectedPages.contains(p)) remaining.add(p);
        if (remaining.isEmpty()) { Toast.makeText(this, "At least one page must remain", Toast.LENGTH_SHORT).show(); return; }
        if (cut) { pageClipboard.clear(); pageClipboard.addAll(sel); }
        pageOrder.clear(); pageOrder.addAll(remaining);
        selectedPages.clear(); selectedPages.addAll(remaining);
        Toast.makeText(this, sel.size() + (cut ? " page(s) cut — use Paste" : " page(s) removed"), Toast.LENGTH_SHORT).show();
    }

    private void pasteClipboardPages() {
        if (pageClipboard.isEmpty()) { Toast.makeText(this, "Nothing copied yet", Toast.LENGTH_SHORT).show(); return; }
        int insertAt = pageOrder.size();
        int lastSel = -1;
        for (int i = 0; i < pageOrder.size(); i++) if (selectedPages.contains(pageOrder.get(i))) lastSel = i;
        if (lastSel >= 0) insertAt = lastSel + 1;
        pageOrder.addAll(insertAt, pageClipboard);
        selectedPages.addAll(pageClipboard);
        Toast.makeText(this, pageClipboard.size() + " page(s) pasted", Toast.LENGTH_SHORT).show();
    }

    // V5.0 SLEEK DARK HD ZOOM INSPECTOR (Material 3 Bottom Sheet — Zero White Footer!)
    private void openZoomInspector(int startIdx) {
        if (rawBmp == null && pdfRen == null) return;
        final int[] viewIdx = {Math.max(0, startIdx)};
        SheetBundle sb = createModernSheet(tr("HD Zoom Inspector", "HD ज़ूम प्रीव्यू"), tr("Pinch or use +/- buttons to inspect", "ज़ूम करने के लिए पिंच या +/- दबाएँ"), true);

        TextView head = new TextView(this);
        head.setTextColor(Color.parseColor("#94A3B8")); head.setTextSize(12); head.setTypeface(null, Typeface.BOLD);
        head.setPadding(0, 0, 0, dp(8));
        sb.body.addView(head);

        ZoomImageView zoomView = new ZoomImageView(this);
        zoomView.setBackground(bg(Color.parseColor("#1E293B"), Color.parseColor("#334155"), dp(1), 16));
        zoomView.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(420)));
        sb.body.addView(zoomView);

        CheckBox includeCb = new CheckBox(this);
        includeCb.setText(tr("Include this page in Print", "इस पेज को प्रिंट में शामिल करें"));
        includeCb.setTextColor(Color.WHITE);
        includeCb.setButtonTintList(ColorStateList.valueOf(Color.parseColor("#38BDF8")));
        if (pdfRen != null) sb.body.addView(includeCb);

        Runnable loadInspectPage = () -> {
            if (pdfRen != null) {
                final int targetIdx = viewIdx[0];
                curPage = targetIdx;
                head.setText("Page " + (targetIdx + 1) + " of " + totalPages + " — Loading HD...");
                includeCb.setOnCheckedChangeListener(null);
                includeCb.setChecked(selectedPages.contains(targetIdx));
                includeCb.setOnCheckedChangeListener((b, chk) -> {
                    if (chk) selectedPages.add(targetIdx); else selectedPages.remove(targetIdx);
                    syncRangeTextFromSelection(); refreshThumbStrip(); updateEstBadge();
                });
                final int tok = ++pageToken;
                pdfEx.execute(() -> {
                    Bitmap b = null;
                    synchronized (pdfLock) {
                        if (pdfRen == null || tok != pageToken) return;
                        try {
                            PdfRenderer.Page p = pdfRen.openPage(targetIdx);
                            try {
                                b = Bitmap.createBitmap((int) (p.getWidth() * 2f), (int) (p.getHeight() * 2f), Bitmap.Config.ARGB_8888);
                                b.eraseColor(Color.WHITE);
                                p.render(b, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY);
                            } finally { p.close(); }
                        } catch (Exception ignored) {}
                    }
                    if (b == null) return;
                    final Bitmap edited = applyAllEdits(b);
                    final Bitmap rawRef = b;
                    uiHandler.post(() -> {
                        if (tok != pageToken) return;
                        rawBmp = rawRef;
                        applyEditsToPreview();
                        head.setText("Page " + (targetIdx + 1) + " of " + totalPages);
                        zoomView.setImageBitmap(edited);
                        refreshThumbStrip();
                    });
                });
            } else {
                head.setText(tr("Full HD Preview", "फुल HD प्रीव्यू"));
                zoomView.setImageBitmap(applyAllEdits(rawBmp));
            }
        };
        loadInspectPage.run();

        LinearLayout zoomBtns = new LinearLayout(this); zoomBtns.setPadding(0, dp(10), 0, 0);
        zoomBtns.addView(cleanBtn("Zoom -", "#1E293B", "#E2E8F0", v -> zoomView.zoomBy(0.75f, zoomView.getWidth() / 2f, zoomView.getHeight() / 2f)));
        gap(zoomBtns, 6);
        zoomBtns.addView(cleanBtn("100%", "#1E293B", "#E2E8F0", v -> zoomView.resetZoom()));
        gap(zoomBtns, 6);
        zoomBtns.addView(cleanBtn("Zoom +", "#0284C7", "#FFFFFF", v -> zoomView.zoomBy(1.4f, zoomView.getWidth() / 2f, zoomView.getHeight() / 2f)));
        if (pdfRen == null) {
            gap(zoomBtns, 6);
            zoomBtns.addView(cleanBtn(tr("Drag Set", "ड्रैग सेट"), "#15803D", "#FFFFFF", v -> {
                sb.sheet.dismiss();
                openDragPhotoCanvasSheet(rawBmp, 0, -1, 0);
            }));
        }
        sb.body.addView(zoomBtns);

        if (pdfRen != null && totalPages > 1) {
            LinearLayout navBtns = new LinearLayout(this); navBtns.setPadding(0, dp(8), 0, 0);
            navBtns.addView(cleanBtn("◀ Prev Page", "#1E293B", "#E2E8F0", v -> { if (viewIdx[0] > 0) { viewIdx[0]--; loadInspectPage.run(); } }));
            gap(navBtns, 8);
            navBtns.addView(cleanBtn("Next Page ▶", "#1E293B", "#E2E8F0", v -> { if (viewIdx[0] < totalPages - 1) { viewIdx[0]++; loadInspectPage.run(); } }));
            sb.body.addView(navBtns);
        }
        sb.sheet.show();
    }

    // PDF Page Manager: Reorder (Up/Down), Rotate individual page, Delete/Select, Zoom, & Save Edited PDF
    private void openAllPagesListDialog() {
        if (pdfRen == null) return;
        ScrollView sv = new ScrollView(this);
        LinearLayout listBox = new LinearLayout(this); listBox.setOrientation(LinearLayout.VERTICAL); listBox.setPadding(dp(12), dp(12), dp(12), dp(12));
        sv.addView(listBox);

        final AlertDialog[] dlgRef = new AlertDialog[1];
        Runnable populateRows = new Runnable() {
            @Override public void run() {
                listBox.removeAllViews();
                for (int pos = 0; pos < pageOrder.size(); pos++) {
                    final int curPos = pos;
                    final int origIdx = pageOrder.get(pos);
                    int rot = pageRotations.containsKey(origIdx) ? pageRotations.get(origIdx) : 0;

                    LinearLayout row = new LinearLayout(MainActivity.this);
                    row.setOrientation(LinearLayout.HORIZONTAL); row.setGravity(Gravity.CENTER_VERTICAL);
                    row.setBackground(bg(Color.parseColor("#F8FAFC"), Color.parseColor("#CBD5E1"), dp(1), 10));
                    row.setPadding(dp(8), dp(6), dp(8), dp(6));
                    LinearLayout.LayoutParams rlp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
                    rlp.setMargins(0, 0, 0, dp(7)); row.setLayoutParams(rlp);

                    ImageView iv = new ImageView(MainActivity.this);
                    if (origIdx < pdfThumbs.size()) iv.setImageBitmap(pdfThumbs.get(origIdx));
                    iv.setRotation(rot);
                    iv.setLayoutParams(new LinearLayout.LayoutParams(dp(46), dp(62)));
                    iv.setOnClickListener(v -> { if (dlgRef[0] != null) dlgRef[0].dismiss(); openZoomInspector(origIdx); });
                    row.addView(iv); gap(row, 8);

                    CheckBox cb = new CheckBox(MainActivity.this);
                    cb.setText("P" + (origIdx + 1) + (rot != 0 ? (" (" + rot + "°)") : ""));
                    cb.setChecked(selectedPages.contains(origIdx));
                    cb.setTextColor(Color.parseColor("#0F172A")); cb.setTextSize(12); cb.setTypeface(null, Typeface.BOLD);
                    cb.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
                    cb.setOnCheckedChangeListener((b, chk) -> { if (chk) selectedPages.add(origIdx); else selectedPages.remove(origIdx); });
                    row.addView(cb);

                    Button upBtn = makeSmallChip("↑", "#E2E8F0", "#0F172A", v -> {
                        if (curPos > 0) { Collections.swap(pageOrder, curPos, curPos - 1); run(); }
                    });
                    Button dnBtn = makeSmallChip("↓", "#E2E8F0", "#0F172A", v -> {
                        if (curPos < pageOrder.size() - 1) { Collections.swap(pageOrder, curPos, curPos + 1); run(); }
                    });
                    Button rotBtn = makeSmallChip("↻", "#FEF3C7", "#92400E", v -> {
                        int nr = (rot + 90) % 360;
                        pageRotations.put(origIdx, nr);
                        if (origIdx == curPage) applyEditsToPreview();
                        run();
                    });
                    Button zBtn = makeSmallChip("Zoom", "#E0F2FE", "#0F5A9C", v -> {
                        if (dlgRef[0] != null) dlgRef[0].dismiss();
                        openZoomInspector(origIdx);
                    });
                    row.addView(upBtn); row.addView(dnBtn); row.addView(rotBtn); row.addView(zBtn);
                    listBox.addView(row);
                }
            }
        };
        populateRows.run();

        LinearLayout root = new LinearLayout(this);
        root.setOrientation(LinearLayout.VERTICAL);

        LinearLayout selRow = new LinearLayout(this); selRow.setPadding(dp(12), dp(10), dp(12), 0);
        selRow.addView(cleanBtn("All", "#EFF6FF", "#1D4ED8", v -> { selectedPages.clear(); selectedPages.addAll(pageOrder); populateRows.run(); }));
        gap(selRow, 4);
        selRow.addView(cleanBtn("None", "#F1F5F9", "#334155", v -> { selectedPages.clear(); populateRows.run(); }));
        gap(selRow, 4);
        selRow.addView(cleanBtn("Odd", "#FEF3C7", "#92400E", v -> {
            selectedPages.clear();
            for (int p : pageOrder) if ((p + 1) % 2 == 1) selectedPages.add(p);
            populateRows.run();
        }));
        gap(selRow, 4);
        selRow.addView(cleanBtn("Even", "#E0F2FE", "#075985", v -> {
            selectedPages.clear();
            for (int p : pageOrder) if ((p + 1) % 2 == 0) selectedPages.add(p);
            populateRows.run();
        }));
        gap(selRow, 4);
        selRow.addView(cleanBtn("Invert", "#F3E8FF", "#6D28D9", v -> {
            Set<Integer> flipped = new LinkedHashSet<>();
            for (int p : pageOrder) if (!selectedPages.contains(p)) flipped.add(p);
            selectedPages.clear(); selectedPages.addAll(flipped);
            populateRows.run();
        }));
        root.addView(selRow);

        LinearLayout actRow = new LinearLayout(this); actRow.setPadding(dp(12), dp(6), dp(12), dp(6));
        actRow.addView(cleanBtn("Copy", "#DCFCE7", "#166534", v -> copySelectedPages()));
        gap(actRow, 4);
        actRow.addView(cleanBtn("Cut", "#FEE2E2", "#991B1B", v -> { removeSelectedPages(true); populateRows.run(); }));
        gap(actRow, 4);
        actRow.addView(cleanBtn("Paste", "#DBEAFE", "#1E40AF", v -> { pasteClipboardPages(); populateRows.run(); }));
        gap(actRow, 4);
        actRow.addView(cleanBtn("Delete", "#FECACA", "#7F1D1D", v -> { removeSelectedPages(false); populateRows.run(); }));
        root.addView(actRow);

        sv.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(330)));
        root.addView(sv);

        dlgRef[0] = new AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Light_Dialog_Alert)
                .setTitle("Page Manager (" + totalPages + " Pages — Select / Copy / Cut / Reorder)")
                .setView(root)
                .setNeutralButton("Save Edited PDF", (d, w) -> { syncRangeTextFromSelection(); refreshThumbStrip(); updateEstBadge(); saveReorderedOrCompressedPdf(150); })
                .setPositiveButton("Done", (d, w) -> {
                    syncRangeTextFromSelection(); refreshThumbStrip(); updateEstBadge();
                    if (allPagesBtn != null) allPagesBtn.setText("Pages (" + pageOrder.size() + ")");
                })
                .create();
        dlgRef[0].show();
    }

    // SPEED PATCH: Async page renderer on pdfEx with pdfLock
    private void showPdfPage(int idx) {
        if (pdfRen == null || idx < 0 || idx >= totalPages) return;
        curPage = idx;
        pageTxt.setText("PDF Page " + (idx + 1) + "/" + totalPages + " — Loading...");
        final int token = ++pageToken;
        pdfEx.execute(() -> {
            Bitmap b;
            try {
                synchronized (pdfLock) {
                    if (pdfRen == null || token != pageToken) return;
                    PdfRenderer.Page p = pdfRen.openPage(idx);
                    try {
                        b = Bitmap.createBitmap((int) (p.getWidth() * 2f), (int) (p.getHeight() * 2f), Bitmap.Config.ARGB_8888);
                        b.eraseColor(Color.WHITE);
                        p.render(b, null, null, PdfRenderer.Page.RENDER_MODE_FOR_DISPLAY);
                    } finally { p.close(); }
                }
            } catch (Exception e) { return; }
            final Bitmap fb = b;
            uiHandler.post(() -> {
                if (token != pageToken) return;
                rawBmp = fb;
                applyEditsToPreview();
                pageTxt.setText("PDF Page " + (idx + 1) + "/" + totalPages + " — Tap preview to Zoom");
                refreshThumbStrip();
            });
        });
    }

    // Smart Auto-Extract ID Card
    private void idDialog() {
        idFront = null; idBack = null; pickTarget = 1;
        picker.launch(new String[]{"application/pdf", "image/*"});
    }

    private void autoExtractIdFromUri(Uri uri) {
        pickTarget = 0;
        try {
            String mime = getContentResolver().getType(uri);
            if (mime != null && mime.contains("pdf")) {
                ParcelFileDescriptor fd = getContentResolver().openFileDescriptor(uri, "r");
                if (fd == null) return;
                PdfRenderer ren = new PdfRenderer(fd);
                int count = ren.getPageCount();
                if (count >= 2) {
                    idFront = autoTrimWhitespace(renderSinglePdfPage(ren, 0));
                    idBack = autoTrimWhitespace(renderSinglePdfPage(ren, 1));
                    lastIdSourceBmp = idFront;
                    ren.close(); fd.close();
                    buildIdSheet();
                } else {
                    Bitmap p0 = renderSinglePdfPage(ren, 0);
                    ren.close(); fd.close();
                    smartSplitSingleSource(p0);
                }
            } else {
                Bitmap b = decodeSampledBitmap(uri, 2200);
                if (b != null) smartSplitSingleSource(b);
            }
        } catch (Exception e) { showFriendlyErrorSheet("ID Card Error", "ID कार्ड नहीं बन पाया", explainFriendlyError(e, "Could not read this ID file. Please pick a clear photo or PDF.", "यह ID फ़ाइल पढ़ी नहीं जा सकी। कृपया साफ़ फ़ोटो या PDF चुनें।"), e, null); }
    }

    private Bitmap renderSinglePdfPage(PdfRenderer ren, int idx) {
        PdfRenderer.Page p = ren.openPage(idx);
        Bitmap b = Bitmap.createBitmap((int)(p.getWidth() * 2.5f), (int)(p.getHeight() * 2.5f), Bitmap.Config.ARGB_8888);
        b.eraseColor(Color.WHITE); p.render(b, null, null, PdfRenderer.Page.RENDER_MODE_FOR_PRINT); p.close();
        return b;
    }

    private void smartSplitSingleSource(Bitmap src) {
        lastIdSourceBmp = src;
        Bitmap trimmed = autoTrimWhitespace(src);
        int w = trimmed.getWidth(), h = trimmed.getHeight();
        if (w > h * 1.2f) {
            idFront = autoTrimWhitespace(Bitmap.createBitmap(trimmed, 0, 0, w / 2, h));
            idBack = autoTrimWhitespace(Bitmap.createBitmap(trimmed, w / 2, 0, w - (w / 2), h));
        } else {
            int sw = src.getWidth(), sh = src.getHeight();
            int topY = (int)(sh * 0.67f), boxH = (int)(sh * 0.29f);
            idFront = autoTrimWhitespace(Bitmap.createBitmap(src, (int)(sw * 0.04f), topY, (int)(sw * 0.45f), boxH));
            idBack = autoTrimWhitespace(Bitmap.createBitmap(src, (int)(sw * 0.51f), topY, (int)(sw * 0.45f), boxH));
        }
        buildIdSheet();
    }

    private void applyIdSplitPreset(int mode) {
        if (lastIdSourceBmp == null) return;
        if (mode == 0) {
            Bitmap trimmed = autoTrimWhitespace(lastIdSourceBmp);
            int w = trimmed.getWidth(), h = trimmed.getHeight();
            idFront = autoTrimWhitespace(Bitmap.createBitmap(trimmed, 0, 0, w / 2, h));
            idBack = autoTrimWhitespace(Bitmap.createBitmap(trimmed, w / 2, 0, w - (w / 2), h));
        } else {
            int sw = lastIdSourceBmp.getWidth(), sh = lastIdSourceBmp.getHeight();
            int topY = (int)(sh * 0.67f), boxH = (int)(sh * 0.29f);
            idFront = autoTrimWhitespace(Bitmap.createBitmap(lastIdSourceBmp, (int)(sw * 0.04f), topY, (int)(sw * 0.45f), boxH));
            idBack = autoTrimWhitespace(Bitmap.createBitmap(lastIdSourceBmp, (int)(sw * 0.51f), topY, (int)(sw * 0.45f), boxH));
        }
        buildIdSheet();
    }

    private void openIdAdjustMenu() {
        String[] opts = {"Add 2nd PDF / Photo as Back ID", "Top / Bottom Half Split", "Manual Crop Front ID", "Manual Crop Back ID"};
        new AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Light_Dialog_Alert).setTitle("Adjust ID Card")
                .setItems(opts, (d, w) -> {
                    if (w == 0) { pickTarget = 2; picker.launch(new String[]{"application/pdf", "image/*"}); }
                    else if (w == 1 && lastIdSourceBmp != null) {
                        Bitmap tr = autoTrimWhitespace(lastIdSourceBmp);
                        idFront = autoTrimWhitespace(Bitmap.createBitmap(tr, 0, 0, tr.getWidth(), tr.getHeight() / 2));
                        idBack = autoTrimWhitespace(Bitmap.createBitmap(tr, 0, tr.getHeight() / 2, tr.getWidth(), tr.getHeight() - tr.getHeight() / 2));
                        buildIdSheet();
                    } else if (w == 2) openManualCropDialog(true);
                    else if (w == 3) openManualCropDialog(false);
                }).show();
    }

    private void openManualCropDialog(boolean isFront) {
        if (lastIdSourceBmp == null) return;
        LinearLayout box = new LinearLayout(this); box.setOrientation(LinearLayout.VERTICAL); box.setPadding(dp(16), dp(12), dp(16), dp(8));
        ImageView cropPreview = new ImageView(this);
        cropPreview.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(160)));
        cropPreview.setScaleType(ImageView.ScaleType.FIT_CENTER);
        box.addView(cropPreview);

        final int[] vals = {0, 0, 100, 100};
        Runnable updateCrop = () -> {
            int w = lastIdSourceBmp.getWidth(), h = lastIdSourceBmp.getHeight();
            int l = (w * vals[0]) / 100, t = (h * vals[1]) / 100;
            int r = Math.max(l + 20, (w * vals[2]) / 100), b = Math.max(t + 20, (h * vals[3]) / 100);
            cropPreview.setImageBitmap(Bitmap.createBitmap(lastIdSourceBmp, l, t, Math.min(w - l, r - l), Math.min(h - t, b - t)));
        };
        updateCrop.run();

        addEditorSlider(box, "Left Edge %", 90, 0, v -> { vals[0] = v; updateCrop.run(); });
        addEditorSlider(box, "Top Edge %", 90, 0, v -> { vals[1] = v; updateCrop.run(); });
        addEditorSlider(box, "Right Edge %", 100, 100, v -> { vals[2] = v; updateCrop.run(); });
        addEditorSlider(box, "Bottom Edge %", 100, 100, v -> { vals[3] = v; updateCrop.run(); });

        new AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Light_Dialog_Alert)
                .setTitle(isFront ? "Manual Crop — Front ID" : "Manual Crop — Back ID").setView(box)
                .setPositiveButton("Apply", (d, w) -> {
                    int sw = lastIdSourceBmp.getWidth(), sh = lastIdSourceBmp.getHeight();
                    int l = (sw * vals[0]) / 100, t = (sh * vals[1]) / 100;
                    int r = Math.max(l + 20, (sw * vals[2]) / 100), b = Math.max(t + 20, (sh * vals[3]) / 100);
                    Bitmap res = Bitmap.createBitmap(lastIdSourceBmp, l, t, Math.min(sw - l, r - l), Math.min(sh - t, b - t));
                    if (isFront) idFront = res; else idBack = res;
                    buildIdSheet();
                }).setNegativeButton("Cancel", null).show();
    }

    private void loadSecondIdBackUri(Uri uri) {
        pickTarget = 0;
        try {
            String mime = getContentResolver().getType(uri);
            Bitmap b;
            if (mime != null && mime.contains("pdf")) {
                ParcelFileDescriptor fd = getContentResolver().openFileDescriptor(uri, "r");
                if (fd == null) return;
                PdfRenderer ren = new PdfRenderer(fd);
                b = renderSinglePdfPage(ren, 0);
                ren.close(); fd.close();
            } else {
                b = decodeSampledBitmap(uri, 2200);
            }
            if (b != null) {
                if (idFront == null && lastIdSourceBmp != null) idFront = autoTrimWhitespace(lastIdSourceBmp);
                idBack = autoTrimWhitespace(b);
                buildIdSheet();
            }
        } catch (Exception e) { showFriendlyErrorSheet("Could Not Open File", "फ़ाइल नहीं खुल पाई", explainFriendlyError(e, "This file could not be opened. Check if it is damaged or select it again.", "यह फ़ाइल खुल नहीं सकी। कृपया जाँचें कि फ़ाइल सही है या दोबारा चुनें।"), e, null); }
    }

    private Bitmap autoTrimWhitespace(Bitmap src) {
        if (src == null) return null;
        int w = src.getWidth(), h = src.getHeight();
        int minX = w, minY = h, maxX = 0, maxY = 0;
        int[] row = new int[w];
        for (int y = 0; y < h; y += 3) {
            src.getPixels(row, 0, w, 0, y, w, 1);
            int darkCount = 0, rowMinX = w, rowMaxX = 0;
            for (int x = 0; x < w; x += 3) {
                int px = row[x];
                if (((px >> 16) & 0xFF) < 235 || ((px >> 8) & 0xFF) < 235 || (px & 0xFF) < 235) {
                    darkCount++;
                    if (x < rowMinX) rowMinX = x;
                    if (x > rowMaxX) rowMaxX = x;
                }
            }
            if (darkCount >= 6) {
                if (rowMinX < minX) minX = rowMinX;
                if (rowMaxX > maxX) maxX = rowMaxX;
                if (y < minY) minY = y;
                if (y > maxY) maxY = y;
            }
        }
        if (maxX <= minX || maxY <= minY) return src;
        minX = Math.max(0, minX - 12); minY = Math.max(0, minY - 12);
        maxX = Math.min(w - 1, maxX + 12); maxY = Math.min(h - 1, maxY + 12);
        return Bitmap.createBitmap(src, minX, minY, maxX - minX, maxY - minY);
    }

    private void drawIdPrivacyMask(Canvas c, Rect cardBox) {
        // Masks the lower-center ID number band (first 8 digits area) cleanly in white with XXXX XXXX
        Paint mp = new Paint(Paint.ANTI_ALIAS_FLAG);
        mp.setColor(Color.WHITE);
        int l = cardBox.left + (int) (cardBox.width() * 0.28f);
        int r = cardBox.left + (int) (cardBox.width() * 0.62f);
        int t = cardBox.top + (int) (cardBox.height() * 0.72f);
        int b = cardBox.top + (int) (cardBox.height() * 0.87f);
        c.drawRect(l, t, r, b, mp);
        mp.setColor(Color.DKGRAY);
        mp.setTextSize(30);
        mp.setTypeface(Typeface.DEFAULT_BOLD);
        mp.setTextAlign(Paint.Align.CENTER);
        c.drawText("XXXX XXXX", (l + r) / 2f, b - 10, mp);
    }

    private void buildIdSheet() {
        Bitmap sh = Bitmap.createBitmap(1240, 1754, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(sh); c.drawColor(Color.WHITE);
        Paint b = new Paint(Paint.ANTI_ALIAS_FLAG); b.setStyle(Paint.Style.STROKE); b.setColor(Color.parseColor("#94A3B8")); b.setStrokeWidth(3);
        Paint txtP = new Paint(Paint.ANTI_ALIAS_FLAG); txtP.setColor(Color.parseColor("#64748B")); txtP.setTextSize(32); txtP.setTextAlign(Paint.Align.CENTER);
        Rect r1 = new Rect(180, 160, 1060, 720), r2 = new Rect(180, 820, 1060, 1380);
        c.drawRect(r1, b); c.drawRect(r2, b);
        if (idFront != null) {
            drawFit(c, idFront, r1, 0);
            if (maskIdDigits) drawIdPrivacyMask(c, r1);
        } else c.drawText("Front ID", 620, 450, txtP);
        if (idBack != null) {
            drawFit(c, idBack, r2, 0);
            if (maskIdDigits) drawIdPrivacyMask(c, r2);
        } else c.drawText("Back ID", 620, 1110, txtP);
        closePdf(); totalPages = 1; rawBmp = sh; resetEditsOnly(); applyEditsToPreview();
        idToolsRow1.setVisibility(View.VISIBLE); idToolsRow2.setVisibility(View.VISIBLE);
        updateLoadedUiState("2-in-1 ID Card Ready — Tap preview to Zoom");
    }

    // Flexible Passport Photo Sheet: 1, 2, 3, 4 ... up to 30 photos on A4 or 4x6!
    private void startPassportSheet() { pickTarget = 3; picker.launch(new String[]{"image/*"}); }

    private void openPassportCustomDialog(Bitmap photo) {
        SheetBundle sb = createModernSheet(
                tr("Passport Photo Sheet", "पासपोर्ट फ़ोटो शीट"),
                tr("Auto-grid OR drag photos anywhere on glossy paper!", "ऑटो सेट करें या ग्लॉसी कागज़ पर खुद ड्रैग करके रखें!"), false);

        TextView l1 = lbl(tr("1. Paper Size:", "1. पेपर साइज़:")); l1.setTextColor(darkUi ? Color.parseColor("#CBD5E1") : Color.parseColor("#475569"));
        sb.body.addView(l1);
        Spinner ppPaperSp = spin(new String[]{"A4 Sheet (210 × 297 mm)", "4 × 6 inch Photo Paper", "5 × 7 inch Photo Paper"});
        sb.body.addView(ppPaperSp);

        TextView l2 = lbl(tr("2. Photo Size:", "2. फ़ोटो साइज़:")); l2.setTextColor(darkUi ? Color.parseColor("#CBD5E1") : Color.parseColor("#475569"));
        sb.body.addView(l2);
        Spinner ppTypeSp = spin(new String[]{"Indian Passport (3.5 × 4.5 cm)", "Stamp Size (2.5 × 3.0 cm)", "US / Visa (2 × 2 inch)"});
        sb.body.addView(ppTypeSp);

        TextView l3 = lbl(tr("3. Number of Photos (1 to 30):", "3. कितनी फ़ोटो प्रिंट करनी हैं? (1 से 30):"));
        l3.setTextColor(darkUi ? Color.parseColor("#CBD5E1") : Color.parseColor("#475569"));
        sb.body.addView(l3);

        final int[] count = {6};
        LinearLayout cntRow = new LinearLayout(this); cntRow.setGravity(Gravity.CENTER_VERTICAL); cntRow.setPadding(0, dp(4), 0, dp(10));
        TextView cntTxt = new TextView(this); cntTxt.setText("6 Photos"); cntTxt.setTextSize(17); cntTxt.setTypeface(null, Typeface.BOLD);
        cntTxt.setTextColor(darkUi ? Color.WHITE : Color.parseColor("#0F172A")); cntTxt.setGravity(Gravity.CENTER);
        cntTxt.setLayoutParams(new LinearLayout.LayoutParams(0, dp(42), 1f));

        Button mBtn = cleanBtn("- 1", darkUi ? "#1E293B" : "#E2E8F0", darkUi ? "#F8FAFC" : "#0F172A", v -> {
            if (count[0] > 1) { count[0]--; cntTxt.setText(count[0] + " Photo" + (count[0] > 1 ? "s" : "")); }
        });
        mBtn.setLayoutParams(new LinearLayout.LayoutParams(dp(58), dp(42)));
        Button pBtn = cleanBtn("+ 1", "#1D4ED8", "#FFFFFF", v -> {
            if (count[0] < 30) { count[0]++; cntTxt.setText(count[0] + " Photos"); }
        });
        pBtn.setLayoutParams(new LinearLayout.LayoutParams(dp(58), dp(42)));
        cntRow.addView(mBtn); cntRow.addView(cntTxt); cntRow.addView(pBtn);
        sb.body.addView(cntRow);

        int[][] quickSets = {{1, 2, 3, 4}, {6, 8, 12, 24}};
        for (int r = 0; r < 2; r++) {
            LinearLayout qRow = new LinearLayout(this); if (r == 1) qRow.setPadding(0, dp(6), 0, 0);
            for (int n : quickSets[r]) {
                Button qb = cleanBtn(String.valueOf(n), darkUi ? "#1E293B" : "#EFF6FF", darkUi ? "#7DD3FC" : "#1D4ED8", v -> {
                    count[0] = n; cntTxt.setText(n + " Photo" + (n > 1 ? "s" : ""));
                });
                LinearLayout.LayoutParams qlp = new LinearLayout.LayoutParams(0, dp(36), 1f); qlp.setMargins(dp(3), 0, dp(3), 0); qb.setLayoutParams(qlp);
                qRow.addView(qb);
            }
            sb.body.addView(qRow);
        }

        sb.footer.setVisibility(View.VISIBLE);
        Button dragBtn = cleanBtn(tr("Drag & Set", "ड्रैग करके सेट"), "#EDE9FE", "#6D28D9", v -> {
            sb.sheet.dismiss();
            openDragPhotoCanvasSheet(photo, ppPaperSp.getSelectedItemPosition(), ppTypeSp.getSelectedItemPosition(), count[0]);
        });
        dragBtn.setLayoutParams(new LinearLayout.LayoutParams(0, dp(46), 1f));
        sb.footer.addView(dragBtn);
        gap(sb.footer, 8);
        sb.footer.addView(makeAccentCta(tr("Auto Sheet", "ऑटो शीट बनाएँ"), v -> {
            sb.sheet.dismiss();
            buildCustomPassportSheet(photo, ppPaperSp.getSelectedItemPosition(), ppTypeSp.getSelectedItemPosition(), count[0]);
        }));
        sb.sheet.show();
    }

    private void buildCustomPassportSheet(Bitmap photo, int paperIdx, int typeIdx, int photoCount) {
        int sw = (paperIdx == 1) ? 1200 : (paperIdx == 2 ? 1500 : 2480);
        int sh = (paperIdx == 1) ? 1800 : (paperIdx == 2 ? 2100 : 3508);
        int pw = (typeIdx == 1) ? 295 : (typeIdx == 2 ? 600 : 413);
        int ph = (typeIdx == 1) ? 354 : (typeIdx == 2 ? 600 : 531);
        int margin = 80, gapPx = 38;

        int maxCols = Math.max(1, (sw - margin * 2 + gapPx) / (pw + gapPx));
        int maxRows = Math.max(1, (sh - margin * 2 + gapPx) / (ph + gapPx));
        int actualCount = Math.min(photoCount, maxCols * maxRows);

        Bitmap sheet = Bitmap.createBitmap(sw, sh, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(sheet); c.drawColor(Color.WHITE);
        Paint border = new Paint(Paint.ANTI_ALIAS_FLAG);
        border.setStyle(Paint.Style.STROKE); border.setColor(Color.parseColor("#CBD5E1")); border.setStrokeWidth(3);

        for (int i = 0; i < actualCount; i++) {
            int col = i % maxCols;
            int row = i / maxCols;
            int l = margin + col * (pw + gapPx);
            int t = margin + row * (ph + gapPx);
            Rect box = new Rect(l, t, l + pw, t + ph);
            drawCenterCrop(c, photo, box);
            c.drawRect(box, border);
        }

        sizeSp.setSelection(paperIdx == 1 ? 3 : (paperIdx == 2 ? 4 : 0));
        qualSp.setSelection(2);
        closePdf(); totalPages = 1; rawBmp = sheet; resetEditsOnly(); applyEditsToPreview();
        String pName = (paperIdx == 1) ? "4x6" : (paperIdx == 2 ? "5x7" : "A4");
        updateLoadedUiState(pName + " Sheet (" + actualCount + " Photo" + (actualCount > 1 ? "s" : "") + ")");
    }

    private void drawCenterCrop(Canvas c, Bitmap src, Rect dst) {
        float srcRatio = (float) src.getWidth() / src.getHeight();
        float dstRatio = (float) dst.width() / dst.height();
        Rect srcRect;
        if (srcRatio > dstRatio) {
            int cropW = Math.round(src.getHeight() * dstRatio);
            int xOff = (src.getWidth() - cropW) / 2;
            srcRect = new Rect(xOff, 0, xOff + cropW, src.getHeight());
        } else {
            int cropH = Math.round(src.getWidth() / dstRatio);
            int yOff = (src.getHeight() - cropH) / 2;
            srcRect = new Rect(0, yOff, src.getWidth(), yOff + cropH);
        }
        c.drawBitmap(src, srcRect, dst, new Paint(Paint.FILTER_BITMAP_FLAG));
    }

    private void saveCurrentAsJpg() {
        Bitmap bmp = applyAllEdits(rawBmp);
        if (bmp == null) { showCoolToast(tr("Open a file or scan first!", "पहले कोई फ़ाइल खोलें या स्कैन करें!")); return; }
        try {
            String name = "AmanPrint_" + System.currentTimeMillis() + ".jpg";
            ContentValues cv = new ContentValues();
            cv.put(MediaStore.Images.Media.DISPLAY_NAME, name); cv.put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg");
            if (Build.VERSION.SDK_INT >= 29) cv.put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/AmanPrint");
            Uri uri = getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, cv);
            if (uri == null) throw new Exception("Storage error");
            try (OutputStream os = getContentResolver().openOutputStream(uri)) { bmp.compress(Bitmap.CompressFormat.JPEG, 95, os); }
            Toast.makeText(this, "Saved in Gallery: Pictures/AmanPrint/" + name, Toast.LENGTH_LONG).show();
        } catch (Exception e) { showFriendlyErrorSheet("Could Not Save Photo", "फ़ोटो सेव नहीं हुई", explainFriendlyError(e, "Could not save photo to Gallery. Check phone storage space.", "गैलरी में फ़ोटो सेव नहीं हो सकी। फोन स्टोरेज जाँचें।"), e, this::saveCurrentAsJpg); }
    }

    private void saveCurrentAsPdf() {
        Bitmap bmp = applyAllEdits(rawBmp);
        if (bmp == null) { showCoolToast(tr("Open a file or scan first!", "पहले कोई फ़ाइल खोलें या स्कैन करें!")); return; }
        PdfDocument doc = new PdfDocument();
        try {
            PdfDocument.Page pg = doc.startPage(new PdfDocument.PageInfo.Builder(595, 842, 1).create());
            drawFit(pg.getCanvas(), bmp, new Rect(16, 16, 579, 826), 0);
            doc.finishPage(pg);
            String name = "AmanPrint_" + System.currentTimeMillis() + ".pdf";
            if (Build.VERSION.SDK_INT >= 29) {
                ContentValues cv = new ContentValues();
                cv.put(MediaStore.Downloads.DISPLAY_NAME, name); cv.put(MediaStore.Downloads.MIME_TYPE, "application/pdf");
                cv.put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);
                Uri uri = getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, cv);
                if (uri == null) throw new Exception("Downloads error");
                try (OutputStream os = getContentResolver().openOutputStream(uri)) { doc.writeTo(os); }
            } else {
                File f = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), name);
                try (FileOutputStream fos = new FileOutputStream(f)) { doc.writeTo(fos); }
            }
            Toast.makeText(this, "Saved PDF in Downloads: " + name, Toast.LENGTH_LONG).show();
        } catch (Exception e) { showFriendlyErrorSheet("Could Not Save PDF", "PDF सेव नहीं हुई", explainFriendlyError(e, "Could not save PDF in Downloads. Check phone storage space.", "Downloads में PDF सेव नहीं हो सकी। फोन स्टोरेज जाँचें।"), e, this::saveCurrentAsPdf); }
        finally { doc.close(); }
    }

    // =========================================================================
    // V4.1 PRO PRINTER SCANNER STUDIO (HP SMART TANK 589 FLATBED / eSCL / AirScan)
    // Research upgrades: Live Capabilities probe, Platen Scan Regions (A4/ID/4x6/Letter),
    // Fast 100-DPI Preview, Auto-Crop & Magic Clean, Multi-Page Flatbed Batch,
    // 2-Step Glass ID Card Wizard, Direct Photocopy, Host:localhost quirk & DELETE job cleanup!
    // =========================================================================
    private void openPrinterScannerDialog() {
        cancelScanRequested = false;
        BottomSheetDialog sheet = new BottomSheetDialog(this, com.google.android.material.R.style.Theme_Design_Light_BottomSheetDialog);
        LinearLayout wrap = new LinearLayout(this);
        wrap.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable sheetBg = new GradientDrawable();
        sheetBg.setColor(darkUi ? Color.parseColor("#131C2E") : Color.WHITE);
        float rt = dp(26);
        sheetBg.setCornerRadii(new float[]{rt, rt, rt, rt, 0, 0, 0, 0});
        wrap.setBackground(sheetBg);

        View handle = new View(this);
        handle.setBackground(bg(Color.parseColor("#CBD5E1"), 0, 0, 4));
        LinearLayout.LayoutParams hLp = new LinearLayout.LayoutParams(dp(42), dp(5));
        hLp.gravity = Gravity.CENTER_HORIZONTAL; hLp.setMargins(0, dp(10), 0, dp(4));
        handle.setLayoutParams(hLp);
        wrap.addView(handle);

        // Header
        LinearLayout hdr = new LinearLayout(this); hdr.setGravity(Gravity.CENTER_VERTICAL); hdr.setPadding(dp(18), dp(4), dp(14), dp(8));
        TextView title = new TextView(this);
        title.setText(tr("HP 589 Flatbed Scanner Studio", "HP 589 प्रिंटर स्कैनर स्टूडियो"));
        title.setTextSize(16); title.setTypeface(null, Typeface.BOLD);
        title.setTextColor(darkUi ? Color.WHITE : Color.parseColor("#0F172A"));
        title.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        hdr.addView(title);
        hdr.addView(makeSmallChip("WebScan", "#FEF3C7", "#92400E", v -> {
            sheet.dismiss();
            openWebDialog("https://" + printerIp + "/#hId-pgWebScan");
        }));
        hdr.addView(makeSmallChip("✕", "#FEE2E2", "#991B1B", v -> {
            cancelScanRequested = true;
            if (activeScanJobUrl != null) { final String u = activeScanJobUrl; ioEx.execute(() -> deleteEsclJob(u)); }
            sheet.dismiss();
        }));
        wrap.addView(hdr);

        ScrollView sv = new ScrollView(this);
        sv.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(520)));
        LinearLayout box = new LinearLayout(this);
        box.setOrientation(LinearLayout.VERTICAL);
        box.setPadding(dp(16), dp(4), dp(16), dp(16));
        sv.addView(box);
        wrap.addView(sv);

        // Live Scanner Status Banner + Auto Capabilities Probe
        TextView liveBanner = new TextView(this);
        liveBanner.setText(tr("Checking HP 589 glass scanner (" + printerIp + ")...", "प्रिंटर स्कैनर चेक हो रहा है (" + printerIp + ")..."));
        liveBanner.setTextSize(12); liveBanner.setTypeface(null, Typeface.BOLD);
        liveBanner.setTextColor(Color.parseColor("#0E7490"));
        liveBanner.setBackground(bg(darkUi ? Color.parseColor("#083344") : Color.parseColor("#ECFEFF"),
                darkUi ? Color.parseColor("#0E7490") : Color.parseColor("#A5F3FC"), dp(1), 12));
        liveBanner.setPadding(dp(12), dp(8), dp(12), dp(8));
        box.addView(liveBanner);

        // IP row (editable + Probe button)
        LinearLayout ipRow = new LinearLayout(this); ipRow.setGravity(Gravity.CENTER_VERTICAL); ipRow.setPadding(0, dp(8), 0, dp(4));
        EditText ipEd = new EditText(this);
        ipEd.setText(printerIp); ipEd.setSingleLine(true); ipEd.setTextSize(13);
        ipEd.setTextColor(darkUi ? Color.WHITE : Color.parseColor("#0F172A"));
        ipEd.setBackground(bg(darkUi ? Color.parseColor("#1E293B") : Color.parseColor("#F8FAFC"),
                darkUi ? Color.parseColor("#334155") : Color.parseColor("#CBD5E1"), dp(1), 10));
        ipEd.setPadding(dp(10), dp(7), dp(10), dp(7));
        ipEd.setLayoutParams(new LinearLayout.LayoutParams(0, dp(38), 1f));
        ipRow.addView(ipEd); gap(ipRow, 8);

        Runnable probeScanner = () -> {
            String tip = ipEd.getText().toString().trim();
            if (!tip.isEmpty()) printerIp = tip;
            liveBanner.setText(tr("Probing eSCL capabilities on " + printerIp + "...", printerIp + " पर स्कैनर जाँच हो रही है..."));
            ioEx.execute(() -> {
                String[] info = probeEsclCapabilities(printerIp);
                uiHandler.post(() -> {
                    liveBanner.setText(info[0]);
                    boolean ok = "1".equals(info[1]);
                    liveBanner.setTextColor(ok ? (darkUi ? Color.parseColor("#6EE7B7") : Color.parseColor("#15803D"))
                            : (darkUi ? Color.parseColor("#FCA5A5") : Color.parseColor("#B91C1C")));
                    liveBanner.setBackground(bg(ok ? (darkUi ? Color.parseColor("#064E3B") : Color.parseColor("#DCFCE7"))
                            : (darkUi ? Color.parseColor("#450A0A") : Color.parseColor("#FEE2E2")), 0, 0, 12));
                });
            });
        };
        Button checkBtn = cleanBtn(tr("Check", "जाँचें"), "#DBEAFE", "#1D4ED8", v -> probeScanner.run());
        checkBtn.setLayoutParams(new LinearLayout.LayoutParams(dp(76), dp(38)));
        ipRow.addView(checkBtn);
        box.addView(ipRow);
        probeScanner.run();

        // Inline Live Preview Box (shows glass scan preview right inside the Studio!)
        ImageView scanPreview = new ImageView(this);
        scanPreview.setVisibility(View.GONE);
        scanPreview.setMinimumHeight(dp(160)); scanPreview.setMaxHeight(dp(230)); scanPreview.setAdjustViewBounds(true);
        scanPreview.setBackground(bg(darkUi ? Color.parseColor("#0B1220") : Color.parseColor("#F1F5F9"),
                Color.parseColor("#CBD5E1"), dp(1), 14));
        LinearLayout.LayoutParams pvLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, ViewGroup.LayoutParams.WRAP_CONTENT);
        pvLp.setMargins(0, dp(8), 0, dp(6)); scanPreview.setLayoutParams(pvLp);
        scanPreview.setPadding(dp(6), dp(6), dp(6), dp(6));
        box.addView(scanPreview);

        // Scan Area Presets (Smart Platen Regions!)
        TextView areaLbl = lbl(tr("1. Scan Area (Glass Region):", "1. स्कैन एरिया (ग्लास का हिस्सा):"));
        areaLbl.setTextColor(darkUi ? Color.parseColor("#CBD5E1") : Color.parseColor("#475569"));
        box.addView(areaLbl);
        Spinner areaSp = spin(new String[]{
                tr("Full A4 Glass (210 × 297 mm)", "पूरा A4 ग्लास (210 × 297 mm)"),
                tr("ID Card / Top-Left Half (2× Faster!)", "ID कार्ड / ऊपर-बायाँ हिस्सा (2× तेज़!)"),
                tr("4 × 6 inch Photo (Top-Left Corner)", "4 × 6 इंच फ़ोटो (ऊपर-बायाँ कोना)"),
                tr("Letter Size (8.5 × 11 in)", "लेटर साइज़ (8.5 × 11 इंच)")
        });
        box.addView(areaSp);

        // Color Mode Selector Chips
        TextView colLbl = lbl(tr("2. Color Mode:", "2. रंग मोड:"));
        colLbl.setTextColor(darkUi ? Color.parseColor("#CBD5E1") : Color.parseColor("#475569"));
        box.addView(colLbl);
        final int[] scanColorMode = {0}; // 0=Color RGB24, 1=Grayscale8, 2=Sharp B&W Xerox
        LinearLayout scColRow = new LinearLayout(this);
        scColRow.setTag("keep_tint");
        Button[] scColBtns = new Button[3];
        String[] scColNames = {tr("Color", "रंगीन"), tr("Grayscale", "ग्रेस्केल"), tr("Sharp B&W", "शार्प B&W")};
        Runnable refreshScCols = () -> {
            for (int i = 0; i < 3; i++) {
                boolean act = (i == scanColorMode[0]);
                scColBtns[i].setBackground(bg(act ? Color.parseColor("#1D4ED8") : Color.parseColor("#F1F5F9"), 0, 0, 10));
                scColBtns[i].setTextColor(act ? Color.WHITE : Color.parseColor("#334155"));
            }
        };
        for (int i = 0; i < 3; i++) {
            final int idx = i;
            Button b = new Button(this);
            b.setText(scColNames[i]); b.setAllCaps(false); b.setSingleLine(true); b.setTextSize(12); b.setTypeface(null, Typeface.BOLD);
            b.setPadding(dp(4), 0, dp(4), 0); b.setMinHeight(0); b.setMinimumHeight(0); b.setStateListAnimator(null);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(36), 1f);
            if (i < 2) lp.setMargins(0, 0, dp(6), 0);
            b.setLayoutParams(lp);
            bounce(b); b.setOnClickListener(v -> { scanColorMode[0] = idx; refreshScCols.run(); });
            scColBtns[i] = b; scColRow.addView(b);
        }
        refreshScCols.run();
        box.addView(scColRow);

        // Resolution Selector Chips (150 / 200 / 300 / 600 DPI)
        TextView dpiLbl = lbl(tr("3. Resolution (DPI):", "3. क्वालिटी (DPI):"));
        dpiLbl.setTextColor(darkUi ? Color.parseColor("#CBD5E1") : Color.parseColor("#475569"));
        box.addView(dpiLbl);
        final int[] dpiVals = {150, 200, 300, 600};
        final int[] scanDpiIdx = {2}; // Default 300 DPI
        LinearLayout dpiRow = new LinearLayout(this);
        dpiRow.setTag("keep_tint");
        Button[] dpiBtns = new Button[4];
        String[] dpiLabels = {"150 Fast", "200 Std", "300 HD", "600 Photo"};
        Runnable refreshDpi = () -> {
            for (int i = 0; i < 4; i++) {
                boolean act = (i == scanDpiIdx[0]);
                dpiBtns[i].setBackground(bg(act ? Color.parseColor("#0F766E") : Color.parseColor("#F1F5F9"), 0, 0, 10));
                dpiBtns[i].setTextColor(act ? Color.WHITE : Color.parseColor("#334155"));
            }
        };
        for (int i = 0; i < 4; i++) {
            final int idx = i;
            Button b = new Button(this);
            b.setText(dpiLabels[i]); b.setAllCaps(false); b.setSingleLine(true); b.setTextSize(12); b.setTypeface(null, Typeface.BOLD);
            b.setPadding(dp(2), 0, dp(2), 0); b.setMinHeight(0); b.setMinimumHeight(0); b.setStateListAnimator(null);
            LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(0, dp(34), 1f);
            if (i < 3) lp.setMargins(0, 0, dp(5), 0);
            b.setLayoutParams(lp);
            bounce(b); b.setOnClickListener(v -> { scanDpiIdx[0] = idx; refreshDpi.run(); });
            dpiBtns[i] = b; dpiRow.addView(b);
        }
        refreshDpi.run();
        box.addView(dpiRow);

        // Smart Post-Scan Toggles: Auto-Crop Edges + Magic White Clean
        LinearLayout optRow = new LinearLayout(this); optRow.setPadding(0, dp(8), 0, dp(4));
        CheckBox autoCropCb = new CheckBox(this);
        autoCropCb.setText(tr("Auto-Crop Edges", "ऑटो-क्रॉप किनारे"));
        autoCropCb.setChecked(false);
        autoCropCb.setTextSize(12); autoCropCb.setTypeface(null, Typeface.BOLD);
        autoCropCb.setTextColor(darkUi ? Color.parseColor("#E2E8F0") : Color.parseColor("#0F172A"));
        autoCropCb.setButtonTintList(ColorStateList.valueOf(Color.parseColor("#0284C7")));
        autoCropCb.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        optRow.addView(autoCropCb);

        CheckBox autoCleanCb = new CheckBox(this);
        autoCleanCb.setText(tr("Clean Shadow/BG", "शैडो/बैकग्राउंड साफ़"));
        autoCleanCb.setChecked(false);
        autoCleanCb.setTextSize(12); autoCleanCb.setTypeface(null, Typeface.BOLD);
        autoCleanCb.setTextColor(darkUi ? Color.parseColor("#E2E8F0") : Color.parseColor("#0F172A"));
        autoCleanCb.setButtonTintList(ColorStateList.valueOf(Color.parseColor("#16A34A")));
        autoCleanCb.setLayoutParams(new LinearLayout.LayoutParams(0, ViewGroup.LayoutParams.WRAP_CONTENT, 1f));
        optRow.addView(autoCleanCb);
        box.addView(optRow);

        // Progress + Status
        TextView st = new TextView(this);
        st.setText(tr("Place document face-down on HP 589 glass, aligned to top-left corner.", "HP 589 के ग्लास पर कागज़ उल्टा (ऊपर-बाएँ कोने से मिलाकर) रखें।"));
        st.setTextSize(12); st.setTextColor(darkUi ? Color.parseColor("#38BDF8") : Color.parseColor("#0F5A9C"));
        st.setPadding(0, dp(4), 0, dp(4));
        box.addView(st);

        ProgressBar pb = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        pb.setMax(100);
        box.addView(pb);

        // Primary Scan Actions Row: Fast Preview (100 DPI) + Scan Page (HD)
        LinearLayout scanActRow = new LinearLayout(this); scanActRow.setPadding(0, dp(10), 0, 0);
        Button fastPrevBtn = cleanBtn(tr("Fast Preview", "तेज़ प्रीव्यू"), "#E0F2FE", "#0369A1", null);
        fastPrevBtn.setLayoutParams(new LinearLayout.LayoutParams(0, dp(44), 1f));
        Button scanNowBtn = new Button(this);
        scanNowBtn.setText(tr("SCAN PAGE", "पेज स्कैन करें"));
        scanNowBtn.setAllCaps(false); scanNowBtn.setTextSize(14); scanNowBtn.setTypeface(null, Typeface.BOLD);
        scanNowBtn.setTextColor(Color.WHITE);
        scanNowBtn.setBackground(grad(Color.parseColor("#0F766E"), Color.parseColor("#0284C7"), 12));
        scanNowBtn.setLayoutParams(new LinearLayout.LayoutParams(0, dp(44), 1.4f));
        bounce(scanNowBtn);
        scanActRow.addView(fastPrevBtn); gap(scanActRow, 8); scanActRow.addView(scanNowBtn);
        box.addView(scanActRow);

        // Special Flatbed Modes Row: Glass ID Card (Front+Back) + Direct Photocopy (Xerox) + Cancel
        LinearLayout specialRow = new LinearLayout(this); specialRow.setPadding(0, dp(8), 0, 0);
        Button idGlassBtn = cleanBtn(tr("ID Card (F+B)", "ID कार्ड (आगे+पीछे)"), "#FEF3C7", "#92400E", null);
        Button xeroxGlassBtn = cleanBtn(tr("Direct Xerox", "सीधा ज़ेरॉक्स"), "#DCFCE7", "#166534", null);
        Button cancelScanBtn = cleanBtn(tr("Cancel", "रुकें"), "#FEE2E2", "#991B1B", v -> {
            cancelScanRequested = true;
            st.setText(tr("Cancelling scan...", "स्कैन रद्द किया जा रहा है..."));
            if (activeScanJobUrl != null) { final String u = activeScanJobUrl; ioEx.execute(() -> deleteEsclJob(u)); }
        });
        cancelScanBtn.setVisibility(View.GONE);
        specialRow.addView(idGlassBtn); gap(specialRow, 6); specialRow.addView(xeroxGlassBtn); gap(specialRow, 6); specialRow.addView(cancelScanBtn);
        box.addView(specialRow);

        // Multi-Page Flatbed Batch Post-Scan Bar (appears right after scanning!)
        LinearLayout batchBar = new LinearLayout(this);
        batchBar.setOrientation(LinearLayout.VERTICAL);
        batchBar.setPadding(0, dp(10), 0, 0);
        batchBar.setVisibility(scanBatchPages.isEmpty() ? View.GONE : View.VISIBLE);

        TextView batchTitle = new TextView(this);
        batchTitle.setText(tr("Scanned Batch (" + scanBatchPages.size() + " page) — Change paper on glass & tap Scan Page for next!",
                "स्कैन बैच (" + scanBatchPages.size() + " पेज) — अगला पेज ग्लास पर रखकर फिर स्कैन दबाएँ!"));
        batchTitle.setTextSize(12); batchTitle.setTypeface(null, Typeface.BOLD);
        batchTitle.setTextColor(darkUi ? Color.parseColor("#6EE7B7") : Color.parseColor("#15803D"));
        batchTitle.setPadding(0, 0, 0, dp(6));
        batchBar.addView(batchTitle);

        LinearLayout batchBtns = new LinearLayout(this);
        batchBtns.addView(cleanBtn(tr("Open in App", "ऐप में खोलें"), "#DBEAFE", "#1D4ED8", v -> sheet.dismiss()));
        gap(batchBtns, 6);
        batchBtns.addView(cleanBtn(tr("Save All PDF", "सभी PDF सेव"), "#DCFCE7", "#166534", v -> { sheet.dismiss(); saveScanBatchAsPdf(); }));
        gap(batchBtns, 6);
        batchBtns.addView(cleanBtn(tr("Clear Batch", "साफ़ करें"), "#FEE2E2", "#991B1B", v -> {
            scanBatchPages.clear();
            if (batchScanBtn != null) batchScanBtn.setVisibility(View.GONE);
            batchBar.setVisibility(View.GONE);
            scanPreview.setVisibility(View.GONE);
            showCoolToast(tr("Scan batch cleared", "स्कैन बैच साफ़ किया गया"));
        }));
        batchBar.addView(batchBtns);
        box.addView(batchBar);

        // Guided 2-Step Glass ID Card state
        final int[] idGlassStep = {0}; // 0=normal, 1=scanning front, 2=scanning back
        final Bitmap[] glassFrontRef = {null};

        // Helper to trigger scan with specific mode
        Runnable[] startScanRef = new Runnable[1];
        final boolean[] previewModeFlag = {false};
        final boolean[] xeroxModeFlag = {false};

        startScanRef[0] = () -> {
            cancelScanRequested = false;
            printerIp = ipEd.getText().toString().trim();
            scanNowBtn.setEnabled(false); fastPrevBtn.setEnabled(false); idGlassBtn.setEnabled(false); xeroxGlassBtn.setEnabled(false);
            cancelScanBtn.setVisibility(View.VISIBLE);
            boolean isPreview = previewModeFlag[0];
            boolean isXerox = xeroxModeFlag[0];
            int colorChoice = isXerox ? 2 : scanColorMode[0];
            int dpi = isPreview ? 150 : dpiVals[scanDpiIdx[0]];
            int regionPreset = (idGlassStep[0] > 0) ? 1 : areaSp.getSelectedItemPosition();
            boolean doAutoCrop = autoCropCb.isChecked() || (idGlassStep[0] > 0);
            boolean doAutoClean = autoCleanCb.isChecked() || isXerox;

            runEsclScanPro(printerIp, colorChoice, dpi, regionPreset, isPreview, doAutoCrop, doAutoClean, st, pb, bmp -> {
                scanNowBtn.setEnabled(true); fastPrevBtn.setEnabled(true); idGlassBtn.setEnabled(true); xeroxGlassBtn.setEnabled(true);
                cancelScanBtn.setVisibility(View.GONE);
                if (bmp == null) {
                    idGlassStep[0] = 0;
                    return;
                }
                scanPreview.setImageBitmap(scaleDownForPreview(bmp, 900));
                scanPreview.setVisibility(View.VISIBLE);

                if (isPreview) {
                    st.setText(tr("Fast Preview ready! Adjust area/DPI and tap SCAN PAGE for HD.", "तेज़ प्रीव्यू तैयार! HD के लिए 'पेज स्कैन करें' दबाएँ।"));
                    return;
                }

                if (idGlassStep[0] == 1) {
                    glassFrontRef[0] = autoTrimWhitespace(bmp);
                    idGlassStep[0] = 2;
                    st.setText(tr("Front ID scanned! Now FLIP ID card on glass and tap 'ID Card (F+B)' again.", "फ्रंट ID स्कैन हो गया! अब ग्लास पर ID पलटकर रखें और फिर 'ID कार्ड (आगे+पीछे)' दबाएँ।"));
                    idGlassBtn.setText(tr("Scan Back ID", "बैक ID स्कैन करें"));
                    showCoolToast(tr("Flip ID card on glass for Back side!", "बैक साइड के लिए ID कार्ड पलटकर रखें!"));
                    return;
                } else if (idGlassStep[0] == 2) {
                    idFront = glassFrontRef[0];
                    idBack = autoTrimWhitespace(bmp);
                    lastIdSourceBmp = idFront;
                    idGlassStep[0] = 0;
                    idGlassBtn.setText(tr("ID Card (F+B)", "ID कार्ड (आगे+पीछे)"));
                    buildIdSheet();
                    sheet.dismiss();
                    showCoolToast(tr("2-in-1 Glass ID Card Sheet Ready!", "2-in-1 ग्लास ID कार्ड शीट तैयार!"));
                    return;
                }

                closePdf(); totalPages = 1; rawBmp = bmp; previewBaseOf = null; resetEditsOnly();
                if (colorChoice == 2) setColor(2);
                else if (colorChoice == 1) setColor(1);
                else setColor(0);
                if (doAutoClean) { bgCleanMode = 1; shadowFixOn = true; refreshBgBtnsUi(); }
                applyEditsToPreview();
                addPageToScanBatch(bmp);
                updateLoadedUiState("HP 589 Scan Ready (Batch: " + scanBatchPages.size() + " pg)");
                batchTitle.setText(tr("Scanned Batch (" + scanBatchPages.size() + " pg) — Swap paper on glass & tap SCAN PAGE for next!",
                        "स्कैन बैच (" + scanBatchPages.size() + " पेज) — अगला पेज रखकर फिर स्कैन दबाएँ!"));
                batchBar.setVisibility(View.VISIBLE);
                st.setText(tr("Page " + scanBatchPages.size() + " scanned cleanly at " + dpi + " DPI!", "पेज " + scanBatchPages.size() + " (" + dpi + " DPI) स्कैन हो गया!"));

                if (isXerox) {
                    sheet.dismiss();
                    uiHandler.postDelayed(this::openInAppPrintSheet, 300);
                }
            });
        };

        fastPrevBtn.setOnClickListener(v -> { previewModeFlag[0] = true; xeroxModeFlag[0] = false; idGlassStep[0] = 0; startScanRef[0].run(); });
        scanNowBtn.setOnClickListener(v -> { previewModeFlag[0] = false; xeroxModeFlag[0] = false; idGlassStep[0] = 0; startScanRef[0].run(); });
        xeroxGlassBtn.setOnClickListener(v -> { previewModeFlag[0] = false; xeroxModeFlag[0] = true; idGlassStep[0] = 0; startScanRef[0].run(); });
        idGlassBtn.setOnClickListener(v -> {
            previewModeFlag[0] = false; xeroxModeFlag[0] = false;
            if (idGlassStep[0] == 0) idGlassStep[0] = 1;
            startScanRef[0].run();
        });

        sheet.setContentView(wrap);
        sheet.setOnShowListener(d -> {
            View bs = sheet.findViewById(com.google.android.material.R.id.design_bottom_sheet);
            if (bs != null) {
                bs.setBackgroundColor(Color.TRANSPARENT);
                BottomSheetBehavior.from(bs).setState(BottomSheetBehavior.STATE_EXPANDED);
            }
        });
        if (sheet.getWindow() != null) sheet.getWindow().setSoftInputMode(WindowManager.LayoutParams.SOFT_INPUT_ADJUST_RESIZE);
        sheet.show();
    }

    private interface ScanBitmapCallback { void onResult(Bitmap bmp); }

    private String[] probeEsclCapabilities(String ip) {
        String[] bases = {"https://" + ip, "http://" + ip + ":8080", "http://" + ip};
        for (String b : bases) {
            String caps = fetchPrinterXml(b + "/eSCL/ScannerCapabilities");
            if (caps != null && caps.contains("Scan")) {
                String stXml = fetchPrinterXml(b + "/eSCL/ScannerStatus");
                String state = "Idle";
                if (stXml != null) {
                    Matcher ms = Pattern.compile("<[^>]*State>([^<]+)</[^>]*State>").matcher(stXml);
                    if (ms.find()) state = ms.group(1).trim();
                }
                String ver = "2.5";
                Matcher mv = Pattern.compile("<[^>]*Version>([^<]+)</[^>]*Version>").matcher(caps);
                if (mv.find()) ver = mv.group(1).trim();
                boolean has600 = caps.contains(">600<");
                String proto = b.startsWith("https") ? "HTTPS" : "HTTP";
                return new String[]{
                        tr("Scanner Ready (" + proto + " eSCL v" + ver + ") • State: " + state + (has600 ? " • Up to 600 DPI" : " • Up to 300 DPI"),
                                "स्कैनर तैयार (" + proto + " eSCL v" + ver + ") • स्थिति: " + state),
                        "1"
                };
            }
        }
        return new String[]{
                tr("Scanner not responding on " + ip + " — Connect HP 589 Wi-Fi / Wi-Fi Direct, or tap WebScan.",
                        ip + " पर स्कैनर नहीं मिला — HP 589 Wi-Fi Direct जोड़ें या WebScan खोलें।"),
                "0"
        };
    }

    private void deleteEsclJob(String jobUrl) {
        if (jobUrl == null || jobUrl.isEmpty()) return;
        try {
            HttpURLConnection del = openPrinterHttp(jobUrl, "DELETE", 3000, 4000);
            String pin = getSavedPin();
            if (!pin.isEmpty()) {
                String auth = Base64.encodeToString(("admin:" + pin).getBytes(StandardCharsets.UTF_8), Base64.NO_WRAP);
                del.setRequestProperty("Authorization", "Basic " + auth);
            }
            del.getResponseCode();
        } catch (Exception ignored) {}
    }

    private boolean clearStuckEsclJobs(String baseUrl) {
        boolean clearedAny = false;
        try {
            String statusXml = fetchPrinterXml(baseUrl + "/eSCL/ScannerStatus");
            if (statusXml == null) return false;
            Matcher m = Pattern.compile("<[^>]*JobUri>([^<]+)</[^>]*JobUri>").matcher(statusXml);
            while (m.find()) {
                String jobUri = m.group(1).trim();
                if (jobUri.isEmpty()) continue;
                String fullUrl = jobUri.startsWith("http") ? jobUri : (baseUrl + (jobUri.startsWith("/") ? jobUri : "/" + jobUri));
                deleteEsclJob(fullUrl);
                clearedAny = true;
            }
            if (clearedAny) Thread.sleep(500);
        } catch (Exception ignored) {}
        return clearedAny;
    }

    private int pickClosestSupportedDpi(String capsXml, int requestedDpi) {
        if (capsXml == null || capsXml.isEmpty()) return requestedDpi;
        List<Integer> supported = new ArrayList<>();
        Matcher m = Pattern.compile("<[^>]*XResolution>(\\d+)</[^>]*XResolution>").matcher(capsXml);
        while (m.find()) {
            try {
                int v = Integer.parseInt(m.group(1).trim());
                if (v >= 75 && v <= 1200 && !supported.contains(v)) supported.add(v);
            } catch (Exception ignored) {}
        }
        if (supported.isEmpty()) return requestedDpi;
        if (supported.contains(requestedDpi)) return requestedDpi;
        int best = supported.get(0);
        for (int v : supported) {
            if (Math.abs(v - requestedDpi) < Math.abs(best - requestedDpi)) best = v;
        }
        return best;
    }

    private void runEsclScanPro(String ip, int colorChoice, int dpi, int regionPreset, boolean isPreview,
                                boolean doAutoCrop, boolean doAutoClean, TextView st, ProgressBar pb, ScanBitmapCallback cb) {
        new Thread(() -> {
            String createdJobUrl = null;
            try {
                uiHandler.post(() -> { st.setText(tr("Connecting to HP 589 eSCL scanner...", "HP 589 स्कैनर से जुड़ रहे हैं...")); pb.setProgress(12); });
                String[] bases = {"https://" + ip, "http://" + ip + ":8080", "http://" + ip};
                String activeBase = null;
                String capsXml = null;
                for (String b : bases) {
                    String xml = fetchPrinterXml(b + "/eSCL/ScannerCapabilities");
                    if (xml != null && xml.contains("Scan")) {
                        activeBase = b;
                        capsXml = xml;
                        break;
                    }
                }
                if (activeBase == null) activeBase = "https://" + ip;
                clearStuckEsclJobs(activeBase);
                if (cancelScanRequested) throw new Exception(tr("Scan cancelled.", "स्कैन रद्द किया गया।"));

                String ver = "2.63";
                int maxW = 2480, maxH = 3500;
                boolean supportsFormatExt = true;
                boolean supportsPwgFormat = true;
                boolean supportsDocumentIntent = true;
                if (capsXml != null) {
                    Matcher mv = Pattern.compile("<[^>]*Version>([^<]+)</[^>]*Version>").matcher(capsXml);
                    if (mv.find()) ver = mv.group(1).trim();
                    Matcher mw = Pattern.compile("<[^>]*MaxWidth>(\\d+)</[^>]*MaxWidth>").matcher(capsXml);
                    if (mw.find()) maxW = Math.max(300, Math.min(2550, Integer.parseInt(mw.group(1))));
                    Matcher mh = Pattern.compile("<[^>]*MaxHeight>(\\d+)</[^>]*MaxHeight>").matcher(capsXml);
                    if (mh.find()) maxH = Math.max(300, Math.min(3508, Integer.parseInt(mh.group(1))));
                    supportsFormatExt = capsXml.contains("DocumentFormatExt");
                    supportsPwgFormat = capsXml.contains("DocumentFormat>");
                    supportsDocumentIntent = capsXml.contains(">Document<");
                }
                int useDpi = pickClosestSupportedDpi(capsXml, dpi);

                // Region Preset dimensions in eSCL ThreeHundredthsOfInches (300 units = 1 inch)
                int regW = maxW, regH = maxH;
                if (regionPreset == 1) { // ID Card / Top-Left Half-A4
                    regW = Math.min(maxW, 1450);
                    regH = Math.min(maxH, 1850);
                } else if (regionPreset == 2) { // 4x6 Photo
                    regW = Math.min(maxW, 1220);
                    regH = Math.min(maxH, 1820);
                } else if (regionPreset == 3) { // Letter
                    regW = Math.min(maxW, 2550);
                    regH = Math.min(maxH, 3300);
                }

                String colorStr = (colorChoice == 0) ? "RGB24" : "Grayscale8";
                String regionXml = "<pwg:ScanRegions><pwg:ScanRegion>"
                        + "<pwg:ContentRegionUnits>escl:ThreeHundredthsOfInches</pwg:ContentRegionUnits>"
                        + "<pwg:Height>" + regH + "</pwg:Height><pwg:Width>" + regW + "</pwg:Width>"
                        + "<pwg:XOffset>0</pwg:XOffset><pwg:YOffset>0</pwg:YOffset>"
                        + "</pwg:ScanRegion></pwg:ScanRegions>";

                // Payload 1: Strict eSCL 2.6+ (Mopria / Apple AirScan) — uses DocumentFormatExt + ScanRegions, NO conflicting Photo Intent!
                String xmlEscl26 = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
                        + "<scan:ScanSettings xmlns:scan=\"http://schemas.hp.com/imaging/escl/2011/05/03\" xmlns:pwg=\"http://www.pwg.org/schemas/2012/12/pwg\">"
                        + "<pwg:Version>" + ver + "</pwg:Version>"
                        + regionXml
                        + "<scan:InputSource>Platen</scan:InputSource>"
                        + "<scan:ColorMode>" + colorStr + "</scan:ColorMode>"
                        + "<scan:XResolution>" + useDpi + "</scan:XResolution>"
                        + "<scan:YResolution>" + useDpi + "</scan:YResolution>"
                        + (supportsFormatExt ? "<scan:DocumentFormatExt>image/jpeg</scan:DocumentFormatExt>" : "<pwg:DocumentFormat>image/jpeg</pwg:DocumentFormat>")
                        + "</scan:ScanSettings>";

                // Payload 2: eSCL 2.6+ with Document/Preview Intent + both Format tags
                String safeIntent = isPreview ? "<scan:Intent>Preview</scan:Intent>"
                        : (supportsDocumentIntent ? "<scan:Intent>Document</scan:Intent>" : "");
                String xmlEsclIntent = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
                        + "<scan:ScanSettings xmlns:scan=\"http://schemas.hp.com/imaging/escl/2011/05/03\" xmlns:pwg=\"http://www.pwg.org/schemas/2012/12/pwg\">"
                        + "<pwg:Version>" + ver + "</pwg:Version>"
                        + safeIntent + regionXml
                        + "<scan:InputSource>Platen</scan:InputSource>"
                        + "<scan:ColorMode>" + colorStr + "</scan:ColorMode>"
                        + "<scan:XResolution>" + useDpi + "</scan:XResolution>"
                        + "<scan:YResolution>" + useDpi + "</scan:YResolution>"
                        + (supportsPwgFormat ? "<pwg:DocumentFormat>image/jpeg</pwg:DocumentFormat>" : "")
                        + (supportsFormatExt ? "<scan:DocumentFormatExt>image/jpeg</scan:DocumentFormatExt>" : "")
                        + "</scan:ScanSettings>";

                // Payload 3: Universal 200 DPI Platen without ScanRegions (works on all HP Smart Tank models)
                int safe200 = pickClosestSupportedDpi(capsXml, 200);
                String xmlSafe200 = "<?xml version=\"1.0\" encoding=\"UTF-8\"?>"
                        + "<scan:ScanSettings xmlns:scan=\"http://schemas.hp.com/imaging/escl/2011/05/03\" xmlns:pwg=\"http://www.pwg.org/schemas/2012/12/pwg\">"
                        + "<pwg:Version>" + ver + "</pwg:Version>"
                        + "<scan:InputSource>Platen</scan:InputSource>"
                        + "<scan:ColorMode>" + colorStr + "</scan:ColorMode>"
                        + "<scan:XResolution>" + safe200 + "</scan:XResolution>"
                        + "<scan:YResolution>" + safe200 + "</scan:YResolution>"
                        + "<scan:DocumentFormatExt>image/jpeg</scan:DocumentFormatExt>"
                        + "</scan:ScanSettings>";

                uiHandler.post(() -> { st.setText(tr("Sending scan command to HP 589...", "HP 589 को स्कैन कमांड भेज रहे हैं...")); pb.setProgress(28); });

                String[] payloads = new String[]{xmlEscl26, xmlEsclIntent, xmlSafe200};
                String loc = null;
                String usedBase = activeBase;
                StringBuilder errs = new StringBuilder();
                boolean got403 = false;

                // Try activeBase first, then other protocols
                List<String> orderedBases = new ArrayList<>();
                orderedBases.add(activeBase);
                for (String b : bases) if (!orderedBases.contains(b)) orderedBases.add(b);

                outerLoop:
                for (String payload : payloads) {
                    for (String b : orderedBases) {
                        if (cancelScanRequested) throw new Exception(tr("Scan cancelled.", "स्कैन रद्द किया गया।"));
                        for (boolean useLocalhostQuirk : new boolean[]{false, true}) {
                            String[] res = postEsclWithReason(b + "/eSCL/ScanJobs", payload, useLocalhostQuirk);
                            if (res[0] != null) {
                                loc = res[0];
                                usedBase = b;
                                break outerLoop;
                            } else {
                                if ("HTTP 403".equals(res[1]) || "HTTP 401".equals(res[1])) got403 = true;
                                errs.append(res[1]);
                                if (res.length > 2 && !res[2].isEmpty()) errs.append("(").append(res[2]).append(")");
                                errs.append(" ");
                                if ("HTTP 409".equals(res[1]) || "HTTP 503".equals(res[1])) {
                                    clearStuckEsclJobs(b);
                                }
                                if (!"HTTP 400".equals(res[1]) && !"HTTP 403".equals(res[1]) && !"HTTP 404".equals(res[1])) break;
                            }
                        }
                    }
                }

                if (loc == null) {
                    if (got403) {
                        throw new Exception(tr("HP 589 WebScan/eSCL is disabled (HTTP 403). Tap 'WebScan' above -> Security/Admin -> Enable WebScan!",
                                "HP 589 में WebScan बंद है (HTTP 403)। ऊपर 'WebScan' टैप करके EWS -> Security में WebScan चालू करें!"));
                    }
                    throw new Exception(tr("Scanner busy/rejected (" + errs.toString().trim() + "). Tap 'WebScan' above as backup!",
                            "स्कैनर व्यस्त/अस्वीकृत (" + errs.toString().trim() + ")। ऊपर 'WebScan' आज़माएँ।"));
                }
                if (loc.startsWith("/")) loc = usedBase + loc;
                createdJobUrl = loc;
                activeScanJobUrl = loc;
                String docUrl = loc.endsWith("/") ? (loc + "NextDocument") : (loc + "/NextDocument");

                uiHandler.post(() -> { st.setText(tr("HP 589 scanning glass... Please wait", "HP 589 ग्लास स्कैन कर रहा है... कृपया रुकें")); pb.setProgress(55); });
                byte[] bytes = null;
                for (int i = 0; i < 32; i++) {
                    if (cancelScanRequested) throw new Exception(tr("Scan cancelled.", "स्कैन रद्द किया गया।"));
                    Thread.sleep(1000);
                    final int prog = Math.min(88, 55 + i);
                    uiHandler.post(() -> pb.setProgress(prog));
                    HttpURLConnection c = openPrinterHttp(docUrl, "GET", 6000, 30000);
                    String pin = getSavedPin();
                    if (!pin.isEmpty()) {
                        String auth = Base64.encodeToString(("admin:" + pin).getBytes(StandardCharsets.UTF_8), Base64.NO_WRAP);
                        c.setRequestProperty("Authorization", "Basic " + auth);
                    }
                    int code = c.getResponseCode();
                    if (code == 301 || code == 302) {
                        String redir = c.getHeaderField("Location");
                        if (redir != null) { docUrl = redir; continue; }
                    }
                    if (code == 200) {
                        ByteArrayOutputStream baos = new ByteArrayOutputStream();
                        try (InputStream is = c.getInputStream()) {
                            byte[] buf = new byte[16384]; int r;
                            while ((r = is.read(buf)) != -1) {
                                if (cancelScanRequested) throw new Exception(tr("Scan cancelled.", "स्कैन रद्द किया गया।"));
                                baos.write(buf, 0, r);
                            }
                        }
                        bytes = baos.toByteArray();
                        break;
                    }
                }
                if (bytes == null || bytes.length == 0) throw new Exception(tr("Scan timed out! Check HP 589 screen.", "स्कैन टाइमआउट! HP 589 प्रिंटर चेक करें।"));
                Bitmap bmp = BitmapFactory.decodeByteArray(bytes, 0, bytes.length);
                if (bmp == null) throw new Exception("Invalid scan image returned.");
                if (doAutoCrop && !isPreview) bmp = autoTrimWhitespace(bmp);

                final Bitmap finalBmp = bmp;
                uiHandler.post(() -> {
                    pb.setProgress(100);
                    cb.onResult(finalBmp);
                });
            } catch (Exception e) {
                final boolean userCancelled = cancelScanRequested || (e.getMessage() != null && e.getMessage().toLowerCase(Locale.US).contains("cancel"));
                final String friendlyScan = userCancelled
                        ? tr("Scan cancelled.", "स्कैन रद्द किया गया।")
                        : explainFriendlyError(e, "Printer scanner did not respond. Check printer Wi-Fi or tap WebScan above.", "प्रिंटर स्कैनर से जवाब नहीं मिला। प्रिंटर का Wi-Fi जाँचें या ऊपर WebScan दबाएँ।");
                uiHandler.post(() -> {
                    pb.setProgress(0);
                    st.setText(friendlyScan);
                    cb.onResult(null);
                    if (!userCancelled) showFriendlyErrorSheet("Scanner Connection Issue", "स्कैनर में समस्या", friendlyScan, e, null);
                });
            } finally {
                // CRITICAL FIX (sane-airscan research): Always release eSCL job so next page never hits HTTP 409!
                if (createdJobUrl != null) deleteEsclJob(createdJobUrl);
                activeScanJobUrl = null;
            }
        }).start();
    }

    private String[] postEsclWithReason(String url, String xml, boolean useLocalhostHost) {
        try {
            HttpURLConnection c = openPrinterHttp(url, "POST", 4500, 12000);
            c.setDoOutput(true);
            c.setRequestProperty("Content-Type", "text/xml; charset=utf-8");
            if (useLocalhostHost) c.setRequestProperty("Host", "localhost");
            String pin = getSavedPin();
            if (!pin.isEmpty()) {
                String auth = Base64.encodeToString(("admin:" + pin).getBytes(StandardCharsets.UTF_8), Base64.NO_WRAP);
                c.setRequestProperty("Authorization", "Basic " + auth);
            }
            try (OutputStream os = c.getOutputStream()) { os.write(xml.getBytes(StandardCharsets.UTF_8)); }
            int code = c.getResponseCode();
            if (code == 201) return new String[]{c.getHeaderField("Location"), "OK", ""};
            String errBody = "";
            try (InputStream es = c.getErrorStream()) {
                if (es != null) {
                    byte[] buf = new byte[512];
                    int r = es.read(buf);
                    if (r > 0) {
                        errBody = new String(buf, 0, r, StandardCharsets.UTF_8)
                                .replaceAll("<[^>]+>", " ").replaceAll("\\s+", " ").trim();
                        if (errBody.length() > 90) errBody = errBody.substring(0, 90);
                    }
                }
            } catch (Exception ignored) {}
            return new String[]{null, "HTTP " + code, errBody};
        } catch (Exception e) {
            return new String[]{null, e.getClass().getSimpleName(), ""};
        }
    }

    private List<Integer> parsePageIndices(int total) {
        String txt = pageRangeEdit.getText().toString().trim().toLowerCase();
        boolean autoText = autoRangeText != null && txt.equals(autoRangeText);
        if (txt.isEmpty() || txt.equals("all") || autoText) {
            if (pdfRen != null && !pageOrder.isEmpty()) {
                List<Integer> ordered = new ArrayList<>();
                for (int idx : pageOrder) if (selectedPages.contains(idx)) ordered.add(idx);
                return ordered;
            }
            List<Integer> all = new ArrayList<>();
            for (int i = 0; i < total; i++) all.add(i);
            return all;
        }
        Set<Integer> set = new LinkedHashSet<>();
        for (String part : txt.split(",")) {
            part = part.trim();
            try {
                if (part.contains("-")) {
                    String[] ab = part.split("-");
                    if (ab.length == 2) {
                        int s = Math.max(1, Integer.parseInt(ab[0].trim()));
                        int e = Math.min(total, Integer.parseInt(ab[1].trim()));
                        for (int p = s; p <= e; p++) set.add(p - 1);
                    }
                } else if (!part.isEmpty()) {
                    int p = Integer.parseInt(part);
                    if (p >= 1 && p <= total) set.add(p - 1);
                }
            } catch (NumberFormatException ignored) {}
        }
        return new ArrayList<>(set);
    }

    private void openInAppPrintSheet() {
        if (rawBmp == null && pdfRen == null) { showCoolToast(tr("Open a file or scan first!", "पहले कोई फ़ाइल खोलें या स्कैन करें!")); return; }
        int dupMode = duplexSp.getSelectedItemPosition();
        // 0=Single, 1=Front All Odd, 2=Back All Even Reverse, 3=Back All Even Normal, 4=Auto Manual Duplex
        launchDirectPrintDialog(dupMode, false);
    }

    private void launchDirectPrintDialog(int dupMode, boolean isAutoStep2) {
        cancelPrintRequested = false;
        String title = isAutoStep2 ? tr("Back Pages (Even Reverse)", "बैक पेज (Even Reverse)")
                : dupMode == 1 ? tr("Front Pages (All Odd)", "फ्रंट पेज (All Odd)")
                : dupMode == 2 ? tr("Back Pages (Even Reverse)", "बैक पेज (Even Reverse)")
                : dupMode == 3 ? tr("Back Pages (Even Normal)", "बैक पेज (Even Normal)")
                : dupMode == 4 ? tr("Auto Duplex — Step 1 (Odd)", "ऑटो डुप्लेक्स — स्टेप 1 (Odd)")
                : tr("Ready to Print", "प्रिंट के लिए तैयार");
        String sub = printerName + " (" + connMode + ") • " + copyCount + " " + tr("Copy", "कॉपी") + (collateCopies ? " • Collate" : "");
        SheetBundle sb = createModernSheet(title, sub, false);

        EditText ipBox = null;
        if (!connMode.equals("USB OTG")) {
            ipBox = addModernInput(sb.body, tr("Printer IP Address", "प्रिंटर IP एड्रेस"), "192.168.223.1", printerIp, 0);
        }
        final EditText finalIpBox = ipBox;

        TextView progTxt = new TextView(this);
        progTxt.setText(tr("Ready to send crisp 300 DPI print job.", "300 DPI प्रिंट जॉब भेजने के लिए तैयार।"));
        progTxt.setTextSize(13); progTxt.setTypeface(null, Typeface.BOLD);
        progTxt.setTextColor(darkUi ? Color.parseColor("#38BDF8") : getAccentColors()[1]);
        progTxt.setPadding(0, dp(8), 0, dp(6));
        sb.body.addView(progTxt);

        ProgressBar bar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        bar.setMax(100);
        bar.setProgressTintList(ColorStateList.valueOf(getAccentColors()[1]));
        sb.body.addView(bar);

        sb.footer.setVisibility(View.VISIBLE);
        Button cancelBtn = cleanBtn(tr("Cancel Job", "रद्द करें"), "#FEE2E2", "#B91C1C", null);
        cancelBtn.setLayoutParams(new LinearLayout.LayoutParams(0, dp(46), 0.7f));
        cancelBtn.setEnabled(false); cancelBtn.setAlpha(0.45f);

        Button startBtn = makeAccentCta(tr("Start Print", "प्रिंट शुरू करें"), null);
        sb.footer.addView(cancelBtn); gap(sb.footer, 8); sb.footer.addView(startBtn);

        cancelBtn.setOnClickListener(v -> {
            cancelPrintRequested = true;
            progTxt.setText(tr("Cancelling job...", "जॉब रद्द की जा रही है..."));
            try { if (activePrintConn != null) activePrintConn.disconnect(); } catch (Exception ignored) {}
            cancelBtn.setEnabled(false); cancelBtn.setAlpha(0.45f);
            startBtn.setEnabled(true); startBtn.setAlpha(1f);
        });
        startBtn.setOnClickListener(v -> {
            cancelPrintRequested = false;
            if (!connMode.equals("USB OTG") && finalIpBox != null) printerIp = finalIpBox.getText().toString().trim();
            startBtn.setEnabled(false); startBtn.setAlpha(0.55f);
            cancelBtn.setEnabled(true); cancelBtn.setAlpha(1f);
            runDirectPrintJob(dupMode, isAutoStep2, progTxt, bar, sb.sheet, startBtn, cancelBtn);
        });
        sb.sheet.show();
    }

    private int[] getSelectedPaperPoints() {
        int sz = sizeSp.getSelectedItemPosition();
        if (sz == 1) return new int[]{709, 595};
        if (sz == 2) return new int[]{624, 794};
        if (sz == 3) return new int[]{288, 432};
        if (sz == 4) return new int[]{360, 504};
        if (sz == 5) return new int[]{420, 595};
        if (sz == 6) return new int[]{612, 1008};
        return new int[]{595, 842};
    }

    private void drawGridSheet(Canvas c, List<Integer> list, int startIdx, int cols, int rows, int sw, int sh, int lm, int pd, int sc) {
        int usableW = sw - lm - pd;
        int usableH = sh - pd * 2;
        int gap = 18;
        int cw = (usableW - gap * (cols - 1)) / cols;
        int ch = (usableH - gap * (rows - 1)) / rows;
        int perSheet = cols * rows;
        for (int k = 0; k < perSheet && (startIdx + k) < list.size(); k++) {
            int col = k % cols;
            int row = k / cols;
            int l = lm + col * (cw + gap);
            int t = pd + row * (ch + gap);
            drawFit(c, pageBmp(list.get(startIdx + k)), new Rect(l, t, l + cw, t + ch), sc);
        }
    }

    private void runDirectPrintJob(int dupMode, boolean isAutoStep2, TextView progTxt, ProgressBar bar, BottomSheetDialog dlg, Button startBtn, Button cancelBtn) {
        final int multi = multiSp.getSelectedItemPosition(), sc = scaleSp.getSelectedItemPosition(), mg = marginSp.getSelectedItemPosition();
        final int q = qualSp.getSelectedItemPosition();
        final boolean isDuplexJob = (dupMode > 0);
        final int copies = isDuplexJob ? 1 : copyCount;
        final boolean collate = collateCopies;
        final boolean rev = revCheck.isChecked(), isColor = (colorMode == 0), isLand = (orientationMode == 1) || (multi == 5);
        final int[] pts = getSelectedPaperPoints();
        final int ptW = isLand ? pts[1] : pts[0];
        final int ptH = isLand ? pts[0] : pts[1];

        new Thread(() -> {
            try {
                int cnt = (pdfRen != null) ? totalPages : 1;
                List<Integer> rawList = parsePageIndices(cnt);
                List<Integer> list = new ArrayList<>();
                boolean wantOdd = (dupMode == 1) || (dupMode == 4 && !isAutoStep2);
                boolean wantEven = (dupMode == 2) || (dupMode == 3) || (dupMode == 4 && isAutoStep2);
                boolean reverseEven = (dupMode == 2) || (dupMode == 4 && isAutoStep2);

                final boolean useWorkingPos = (pdfRen != null) && isPageOrderEdited();
                for (int k = 0; k < rawList.size(); k++) {
                    int idx = rawList.get(k);
                    int pn = useWorkingPos ? (k + 1) : (idx + 1);
                    if (wantOdd) { if (pn % 2 == 1) list.add(idx); }
                    else if (wantEven) { if (pn % 2 == 0) list.add(idx); }
                    else list.add(idx);
                }
                if (rev || reverseEven) Collections.reverse(list);
                if (list.isEmpty()) throw new Exception(tr("No pages found in the selected page range.", "चुनी गई पेज रेंज में कोई पेज नहीं है।"));
                if (cancelPrintRequested) throw new Exception("Job cancelled by user.");

                uiHandler.post(() -> { progTxt.setText("Rendering 300 DPI pages..."); bar.setProgress(28); });
                PrintSheets oneSet = new PrintSheets();
                int dpi = 300;
                int sw = Math.round(ptW * dpi / 72f);
                int sh = Math.round(ptH * dpi / 72f);
                int lm = (mg == 2) ? 190 : (mg == 1 ? 0 : 48), pd = (mg == 1) ? 0 : 48;

                if (multi == 6) { // Poster 2x2
                    Bitmap src = pageBmp(list.get(0));
                    int hw = src.getWidth() / 2, hh = src.getHeight() / 2;
                    Rect[] t = {new Rect(0,0,hw,hh), new Rect(hw,0,src.getWidth(),hh), new Rect(0,hh,hw,src.getHeight()), new Rect(hw,hh,src.getWidth(),src.getHeight())};
                    for (int i = 0; i < 4; i++) {
                        if (cancelPrintRequested) throw new Exception("Job cancelled.");
                        Bitmap sb = Bitmap.createBitmap(sw, sh, Bitmap.Config.ARGB_8888); Canvas c = new Canvas(sb); c.drawColor(Color.WHITE);
                        c.drawBitmap(src, t[i], new Rect(lm, pd, sw - pd, sh - pd), null); oneSet.add(sb);
                    }
                } else if (multi == 5) { // Booklet (Saddle-Stitch 2-up landscape pairs: [N,1], [2,N-1], ...)
                    int padded = ((list.size() + 3) / 4) * 4;
                    int half = padded / 2;
                    for (int s = 0; s < half; s++) {
                        if (cancelPrintRequested) throw new Exception("Job cancelled.");
                        int leftPos = (s % 2 == 0) ? (padded - 1 - s) : s;
                        int rightPos = (s % 2 == 0) ? s : (padded - 1 - s);
                        Bitmap sb = Bitmap.createBitmap(sw, sh, Bitmap.Config.ARGB_8888); Canvas c = new Canvas(sb); c.drawColor(Color.WHITE);
                        int midX = (lm + sw - pd) / 2;
                        if (leftPos < list.size()) drawFit(c, pageBmp(list.get(leftPos)), new Rect(lm, pd, midX - 16, sh - pd), sc);
                        if (rightPos < list.size()) drawFit(c, pageBmp(list.get(rightPos)), new Rect(midX + 16, pd, sw - pd, sh - pd), sc);
                        oneSet.add(sb);
                    }
                } else if (multi == 1) { // 2-in-1
                    for (int i = 0; i < list.size(); i += 2) {
                        if (cancelPrintRequested) throw new Exception("Job cancelled.");
                        Bitmap sb = Bitmap.createBitmap(sw, sh, Bitmap.Config.ARGB_8888); Canvas c = new Canvas(sb); c.drawColor(Color.WHITE);
                        drawGridSheet(c, list, i, 1, 2, sw, sh, lm, pd, sc);
                        oneSet.add(sb);
                    }
                } else if (multi == 2) { // 4-in-1
                    for (int i = 0; i < list.size(); i += 4) {
                        if (cancelPrintRequested) throw new Exception("Job cancelled.");
                        Bitmap sb = Bitmap.createBitmap(sw, sh, Bitmap.Config.ARGB_8888); Canvas c = new Canvas(sb); c.drawColor(Color.WHITE);
                        drawGridSheet(c, list, i, 2, 2, sw, sh, lm, pd, sc);
                        oneSet.add(sb);
                    }
                } else if (multi == 3) { // 6-in-1
                    for (int i = 0; i < list.size(); i += 6) {
                        if (cancelPrintRequested) throw new Exception("Job cancelled.");
                        Bitmap sb = Bitmap.createBitmap(sw, sh, Bitmap.Config.ARGB_8888); Canvas c = new Canvas(sb); c.drawColor(Color.WHITE);
                        drawGridSheet(c, list, i, 2, 3, sw, sh, lm, pd, sc);
                        oneSet.add(sb);
                    }
                } else if (multi == 4) { // 9-in-1
                    for (int i = 0; i < list.size(); i += 9) {
                        if (cancelPrintRequested) throw new Exception("Job cancelled.");
                        Bitmap sb = Bitmap.createBitmap(sw, sh, Bitmap.Config.ARGB_8888); Canvas c = new Canvas(sb); c.drawColor(Color.WHITE);
                        drawGridSheet(c, list, i, 3, 3, sw, sh, lm, pd, sc);
                        oneSet.add(sb);
                    }
                } else { // Singly
                    for (int idx : list) {
                        if (cancelPrintRequested) throw new Exception("Job cancelled.");
                        Bitmap sb = Bitmap.createBitmap(sw, sh, Bitmap.Config.ARGB_8888); Canvas c = new Canvas(sb); c.drawColor(Color.WHITE);
                        drawFit(c, pageBmp(idx), new Rect(lm, pd, sw - pd, sh - pd), sc); oneSet.add(sb);
                    }
                }

                PrintSheets finalSheets = new PrintSheets();
                if (collate) {
                    for (int c = 0; c < copies; c++) for (int si = 0; si < oneSet.size(); si++) finalSheets.addFrom(oneSet, si);
                } else {
                    for (int si = 0; si < oneSet.size(); si++) for (int c = 0; c < copies; c++) finalSheets.addFrom(oneSet, si);
                }
                if (cancelPrintRequested) throw new Exception("Job cancelled.");

                int qualVal = (q == 2 ? 5 : (q == 1 || inkSaverOn ? 3 : 4));
                String driverFmts = getDriverProfile();
                if (driverFmts.isEmpty() && !connMode.equals("USB OTG")) {
                    uiHandler.post(() -> { progTxt.setText("Auto-detecting HP 589 driver profile..."); bar.setProgress(48); });
                    driverFmts = detectHpDriverProfile(printerIp);
                }

                if (connMode.equals("USB OTG")) {
                    uiHandler.post(() -> { progTxt.setText("Encoding 300 DPI PWG-Raster for USB..."); bar.setProgress(65); });
                    byte[] pwgData = buildPwgRaster(finalSheets, isColor, dpi, ptW, ptH, qualVal);
                    if (cancelPrintRequested) throw new Exception("Job cancelled.");
                    byte[] ippPacket = buildIppPacket(printerIp, pwgData, "image/pwg-raster", isColor, qualVal);
                    uiHandler.post(() -> { progTxt.setText("Sending via USB OTG..."); bar.setProgress(85); });
                    sendUsb(ippPacket);
                } else {
                    boolean printed = false;
                    String lastErr = "";

                    // Only send Native PDF when printer explicitly advertises application/pdf support
                    // (HP Smart Tank 589 uses PWG-Raster / URF / JPEG and resets TCP sockets on PDF!)
                    if (driverFmts.contains("application/pdf")) {
                        try {
                            if (cancelPrintRequested) throw new Exception("Job cancelled.");
                            uiHandler.post(() -> { progTxt.setText("Sending Native PDF to HP 589..."); bar.setProgress(65); });
                            byte[] pdfBytes = buildSheetsPdfBytes(finalSheets, ptW, ptH);
                            byte[] pkt = buildIppPacket(printerIp, pdfBytes, "application/pdf", isColor, qualVal);
                            sendIpp(printerIp, pkt, null, 65, 95);
                            printed = true;
                        } catch (Exception ex) {
                            lastErr = "PDF: " + ex.getMessage();
                            try { Thread.sleep(450); } catch (Exception ignored) {}
                        }
                    }

                    // Primary path for HP Smart Tank 589: PWG-Raster with fixed-length paced 16 KB TCP streaming
                    if (!printed && !cancelPrintRequested) {
                        for (int attempt = 1; attempt <= 2 && !printed && !cancelPrintRequested; attempt++) {
                            final int att = attempt;
                            try {
                                uiHandler.post(() -> {
                                    progTxt.setText(att == 1
                                            ? tr("Encoding " + finalSheets.size() + " sheet(s) at 300 DPI...", finalSheets.size() + " शीट तैयार हो रही हैं...")
                                            : tr("Retrying connection to HP 589...", "प्रिंटर से दोबारा जुड़ रहे हैं..."));
                                    bar.setProgress(58);
                                });
                                byte[] pwgData = buildPwgRaster(finalSheets, isColor, dpi, ptW, ptH, qualVal);
                                if (cancelPrintRequested) throw new Exception("Job cancelled.");
                                byte[] pkt = buildIppPacket(printerIp, pwgData, "image/pwg-raster", isColor, qualVal);
                                pwgData = null; // Free intermediate buffer before network transfer
                                sendIpp(printerIp, pkt, progTxt, 62, 95);
                                printed = true;
                            } catch (Exception ex) {
                                lastErr = "PWG: " + ex.getMessage();
                                if (attempt == 1 && !cancelPrintRequested) {
                                    try { Thread.sleep(700); } catch (Exception ignored) {}
                                }
                            }
                        }
                    }

                    if (!printed && !cancelPrintRequested && finalSheets.size() == 1) {
                        try {
                            uiHandler.post(() -> { progTxt.setText("Sending Direct JPEG to HP 589..."); bar.setProgress(88); });
                            byte[] pkt = buildIppPacket(printerIp, finalSheets.firstJpeg(), "image/jpeg", isColor, qualVal);
                            sendIpp(printerIp, pkt, progTxt, 88, 96);
                            printed = true;
                        } catch (Exception ex) { lastErr = "JPEG: " + ex.getMessage(); }
                    }

                    if (cancelPrintRequested) throw new Exception("Job cancelled by user.");
                    if (!printed) throw new Exception("Print rejected (" + lastErr + ")");
                }

                savePrintHistory(finalSheets.size(), isColor ? "Color" : "B&W");

                uiHandler.post(() -> {
                    bar.setProgress(100);
                    dlg.dismiss();
                    if (dupMode == 4 && !isAutoStep2) {
                        new AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Light_Dialog_Alert)
                                .setTitle(tr("Flip Paper & Re-Insert", "कागज़ पलटकर ट्रे में डालें"))
                                .setMessage(tr("Front (Odd: 1, 3, 5...) pages are printed. Flip the printed stack and place it back in the tray, then tap Continue.",
                                        "फ्रंट (Odd: 1, 3, 5...) पेज प्रिंट हो गए हैं। अब प्रिंटेड कागज़ पलटकर ट्रे में डालें, फिर Continue दबाएँ।"))
                                .setPositiveButton(tr("Continue (Back Even)", "आगे बढ़ाएँ (बैक पेज)"), (d2, w2) -> launchDirectPrintDialog(4, true))
                                .setNegativeButton(tr("Done", "हो गया"), null).show();
                    } else if (dupMode == 1) {
                        new AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Light_Dialog_Alert)
                                .setTitle(tr("Front Pages Printed!", "फ्रंट पेज प्रिंट हो गए!"))
                                .setMessage(tr("All front (odd) pages have been sent. Flip the pages and print the back (even reverse) pages now?",
                                        "सभी फ्रंट (Odd) पेज प्रिंट हो गए हैं। क्या अब कागज़ पलटकर बैक (Even Reverse) पेज प्रिंट करने हैं?"))
                                .setPositiveButton(tr("Print Back Pages", "बैक पेज प्रिंट करें"), (d2, w2) -> { duplexSp.setSelection(2); launchDirectPrintDialog(2, false); })
                                .setNegativeButton(tr("Done & Clear", "पूरा हुआ (साफ़ करें)"), (d2, w2) -> clearWorkspaceForNewPrint()).show();
                    } else {
                        new AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Light_Dialog_Alert)
                                .setTitle(tr("Print Sent!", "प्रिंट भेज दिया गया!"))
                                .setMessage(tr(finalSheets.size() + " sheet(s) sent to " + printerName + ".\n\nTap 'New Print' to clear the screen for your next document.",
                                        printerName + " पर " + finalSheets.size() + " शीट भेज दी गई हैं।\n\nनया प्रिंट करने के लिए 'नया प्रिंट (साफ़ करें)' दबाएँ।"))
                                .setPositiveButton(tr("New Print (Clear)", "नया प्रिंट (साफ़ करें)"), (d2, w2) -> {
                                    clearWorkspaceForNewPrint();
                                    showCoolToast(tr("Ready for your next print!", "अगले प्रिंट के लिए स्क्रीन तैयार है!"));
                                })
                                .setNegativeButton(tr("Keep File", "फ़ाइल रहने दें"), null).show();
                    }
                });
            } catch (OutOfMemoryError oom) {
                System.gc();
                uiHandler.post(() -> {
                    progTxt.setText(tr("Low memory! Print fewer pages at once (e.g. 1-10 in Page Range).",
                            "फोन मेमोरी कम पड़ गई! एक बार में कम पेज प्रिंट करें (जैसे 1-10)।"));
                    if (startBtn != null) { startBtn.setEnabled(true); startBtn.setAlpha(1f); }
                    if (cancelBtn != null) { cancelBtn.setEnabled(false); cancelBtn.setAlpha(0.45f); }
                });
            } catch (Throwable e) {
                final boolean wasCancelled = cancelPrintRequested || (e.getMessage() != null && e.getMessage().toLowerCase(Locale.US).contains("cancel"));
                final String friendlyMsg = wasCancelled
                        ? tr("Print job cancelled.", "प्रिंट रद्द कर दिया गया।")
                        : explainFriendlyError(e, "Could not send print job. Check that your printer is ON and connected to the same Wi-Fi.", "प्रिंट नहीं भेजा जा सका। जाँचें कि प्रिंटर ON है और उसी Wi-Fi से जुड़ा है।");
                uiHandler.post(() -> {
                    progTxt.setText(friendlyMsg);
                    if (startBtn != null) { startBtn.setEnabled(true); startBtn.setAlpha(1f); }
                    if (cancelBtn != null) { cancelBtn.setEnabled(false); cancelBtn.setAlpha(0.45f); }
                    if (!wasCancelled) {
                        showFriendlyErrorSheet("Print Could Not Complete", "प्रिंट पूरा नहीं हो पाया", friendlyMsg, e,
                                startBtn != null ? () -> startBtn.performClick() : null);
                    }
                });
            } finally {
                activePrintConn = null;
            }
        }).start();
    }

    // SPEED PATCH Step 7: Print thread shares pdfLock with pdfEx & thumbEx + applies per-page rotation!
    private Bitmap pageBmp(int idx) {
        Bitmap base = rawBmp;
        synchronized (pdfLock) {
            if (pdfRen != null) {
                PdfRenderer.Page p = pdfRen.openPage(idx);
                try {
                    int pw = Math.max(1, p.getWidth());
                    int ph = Math.max(1, p.getHeight());
                    float scale = 3f;
                    int maxSide = Math.max(pw, ph);
                    if (maxSide * scale > 3508f) scale = 3508f / maxSide;
                    base = Bitmap.createBitmap(Math.max(1, Math.round(pw * scale)), Math.max(1, Math.round(ph * scale)), Bitmap.Config.ARGB_8888);
                    base.eraseColor(Color.WHITE);
                    p.render(base, null, null, PdfRenderer.Page.RENDER_MODE_FOR_PRINT);
                } finally { p.close(); }
            }
        }
        int savedCur = curPage;
        curPage = idx;
        Bitmap edited = applyAllEdits(base);
        curPage = savedCur;
        return edited;
    }

    private void drawFit(Canvas c, Bitmap b, Rect box, int sc) {
        if (b == null) return;
        if (sc == 1) { c.drawBitmap(b, null, box, null); return; }
        float s = (sc == 2) ? 1f : Math.min((float) box.width() / b.getWidth(), (float) box.height() / b.getHeight());
        int dw = Math.min(box.width(), (int)(b.getWidth() * s)), dh = Math.min(box.height(), (int)(b.getHeight() * s));
        int l = box.left + (box.width() - dw) / 2, t = box.top + (box.height() - dh) / 2;
        c.drawBitmap(b, null, new Rect(l, t, l + dw, t + dh), null);
    }

    private void writePwgPixel(OutputStream out, int px, boolean isColor) throws IOException {
        if (isColor) {
            out.write((px >> 16) & 0xFF);
            out.write((px >> 8) & 0xFF);
            out.write(px & 0xFF);
        } else {
            out.write((((px >> 16) & 0xFF) * 77 + ((px >> 8) & 0xFF) * 150 + (px & 0xFF) * 29) >> 8);
        }
    }

    private byte[] buildPwgRaster(PrintSheets pages, boolean isColor, int dpi, int ptW, int ptH, int qual) throws IOException {
        ByteArrayOutputStream out = new ByteArrayOutputStream();
        out.write(new byte[]{'R', 'a', 'S', '2'});
        for (int pageIdx = 0; pageIdx < pages.size(); pageIdx++) {
            Bitmap bmp = pages.get(pageIdx);
            if (bmp == null) throw new IOException("Could not read page " + (pageIdx + 1));
            int w = bmp.getWidth(), h = bmp.getHeight();
            ByteBuffer hdr = ByteBuffer.allocate(1796).order(ByteOrder.BIG_ENDIAN);
            hdr.put("PwgRaster".getBytes(StandardCharsets.US_ASCII));
            hdr.putInt(276, dpi); hdr.putInt(280, dpi);
            hdr.putInt(292, ptW); hdr.putInt(296, ptH);
            hdr.putInt(340, 1);
            hdr.putInt(352, ptW); hdr.putInt(356, ptH);
            hdr.putInt(372, w); hdr.putInt(376, h);
            hdr.putInt(384, 8);
            hdr.putInt(388, isColor ? 24 : 8);
            hdr.putInt(392, isColor ? (w * 3) : w);
            hdr.putInt(396, 0);
            hdr.putInt(400, isColor ? 19 : 18);
            hdr.putInt(420, isColor ? 3 : 1);
            hdr.putInt(452, pages.size());
            hdr.putInt(456, 1); hdr.putInt(460, 1);
            hdr.putInt(472, w); hdr.putInt(476, h);
            hdr.putInt(480, 0x00FFFFFF); hdr.putInt(484, qual);
            out.write(hdr.array());

            int[] row = new int[w];
            int[] nextRow = new int[w];
            int y = 0;
            while (y < h) {
                bmp.getPixels(row, 0, w, 0, y, w, 1);
                int repLines = 1;
                while (y + repLines < h && repLines < 256) {
                    bmp.getPixels(nextRow, 0, w, 0, y + repLines, w, 1);
                    if (!Arrays.equals(row, nextRow)) break;
                    repLines++;
                }
                out.write((byte) (repLines - 1));
                int x = 0;
                while (x < w) {
                    int p0 = row[x];
                    int run = 1;
                    while (x + run < w && run < 128 && row[x + run] == p0) run++;
                    if (run >= 2) {
                        out.write((byte) (run - 1));
                        writePwgPixel(out, p0, isColor);
                        x += run;
                    } else {
                        int litStart = x, litLen = 1;
                        x++;
                        while (x < w && litLen < 128) {
                            if (x + 1 < w && row[x] == row[x + 1]) break;
                            litLen++; x++;
                        }
                        if (litLen == 1) {
                            out.write(0x00);
                            writePwgPixel(out, row[litStart], isColor);
                        } else {
                            out.write((byte) (257 - litLen));
                            for (int k = 0; k < litLen; k++) writePwgPixel(out, row[litStart + k], isColor);
                        }
                    }
                }
                y += repLines;
            }
            bmp.recycle();
        }
        return out.toByteArray();
    }

    private byte[] buildSheetsPdfBytes(PrintSheets sheets, int ptW, int ptH) throws IOException {
        return sheets.toPdf(ptW, ptH);
    }

    private byte[] buildIppPacket(String ip, byte[] docBytes, String docFormat, boolean isColor, int qual) throws IOException {
        ByteArrayOutputStream ipp = new ByteArrayOutputStream();
        ipp.write(new byte[]{0x01, 0x01, 0x00, 0x02, 0x00, 0x00, 0x00, 0x01, 0x01});
        ippAttr(ipp, 0x47, "attributes-charset", "utf-8".getBytes(StandardCharsets.UTF_8));
        ippAttr(ipp, 0x48, "attributes-natural-language", "en".getBytes(StandardCharsets.US_ASCII));
        ippAttr(ipp, 0x45, "printer-uri", ("ipp://" + ip + ":631/ipp/print").getBytes(StandardCharsets.UTF_8));
        ippAttr(ipp, 0x42, "requesting-user-name", "AmanPrint".getBytes(StandardCharsets.UTF_8));
        ippAttr(ipp, 0x49, "document-format", docFormat.getBytes(StandardCharsets.US_ASCII));
        ipp.write(0x02);
        ippAttr(ipp, 0x44, "print-color-mode", (isColor ? "color" : "monochrome").getBytes(StandardCharsets.US_ASCII));
        ippAttr(ipp, 0x23, "print-quality", ByteBuffer.allocate(4).putInt(qual).array());
        ippAttr(ipp, 0x44, "sides", "one-sided".getBytes(StandardCharsets.US_ASCII));
        ipp.write(0x03);
        ipp.write(docBytes);
        return ipp.toByteArray();
    }

    private void sendIpp(String ip, byte[] ippPacket, TextView progTxt, int startPct, int endPct) throws Exception {
        HttpURLConnection c = openPrinterHttp("http://" + ip + ":631/ipp/print", "POST", 8000, 45000);
        activePrintConn = c;
        c.setDoOutput(true);
        c.setUseCaches(false);
        c.setFixedLengthStreamingMode(ippPacket.length);
        c.setRequestProperty("Content-Type", "application/ipp");
        c.setRequestProperty("Connection", "close");
        try (OutputStream os = c.getOutputStream()) {
            int total = ippPacket.length;
            int off = 0;
            int lastPct = startPct;
            while (off < total) {
                if (cancelPrintRequested) throw new Exception("Job cancelled by user.");
                int chunk = Math.min(16384, total - off);
                os.write(ippPacket, off, chunk);
                off += chunk;
                if ((off & 65535) == 0 || off >= total) {
                    os.flush();
                    int pct = startPct + Math.round(((float) off / Math.max(1, total)) * (endPct - startPct));
                    if (pct > lastPct && progTxt != null) {
                        lastPct = pct;
                        final int fp = pct;
                        final int sentMb = Math.max(1, off / (1024 * 1024));
                        final int totMb = Math.max(1, total / (1024 * 1024));
                        uiHandler.post(() -> progTxt.setText(tr(
                                "Sending to printer... " + fp + "% (" + sentMb + "/" + totMb + " MB)",
                                "प्रिंटर को भेज रहे हैं... " + fp + "% (" + sentMb + "/" + totMb + " MB)")));
                    }
                }
            }
        }
        int code = c.getResponseCode();
        if (code < 200 || code >= 300) throw new Exception("Printer HTTP " + code);
        ByteArrayOutputStream baos = new ByteArrayOutputStream();
        try (InputStream is = c.getInputStream()) {
            byte[] buf = new byte[1024]; int r;
            while ((r = is.read(buf)) != -1) baos.write(buf, 0, r);
        } catch (Exception ignored) {}
        byte[] resp = baos.toByteArray();
        if (resp.length >= 4) {
            int ippStatus = ((resp[2] & 0xFF) << 8) | (resp[3] & 0xFF);
            if (ippStatus >= 0x0400) {
                throw new Exception("IPP Error 0x" + Integer.toHexString(ippStatus));
            }
        }
    }

    private void ippAttr(OutputStream os, int tag, String name, byte[] val) throws IOException {
        os.write(tag); byte[] nb = name.getBytes(StandardCharsets.US_ASCII);
        os.write((nb.length >> 8) & 0xFF); os.write(nb.length & 0xFF); os.write(nb);
        os.write((val.length >> 8) & 0xFF); os.write(val.length & 0xFF); os.write(val);
    }

    private void sendUsb(byte[] data) throws Exception {
        UsbManager um = (UsbManager) getSystemService(Context.USB_SERVICE);
        if (um == null || usbPrinter == null) throw new Exception("HP Smart Tank 589 USB not connected!");
        if (!um.hasPermission(usbPrinter)) {
            PendingIntent pi = PendingIntent.getBroadcast(this, 0, new Intent("com.abhishek.USB_PERM"), PendingIntent.FLAG_IMMUTABLE);
            um.requestPermission(usbPrinter, pi); throw new Exception("Allow USB popup & tap Start Print again!");
        }
        UsbInterface intf = null;
        UsbEndpoint epOut = null;
        for (int idx = 0; idx < usbPrinter.getInterfaceCount(); idx++) {
            UsbInterface candidate = usbPrinter.getInterface(idx);
            if (candidate.getInterfaceClass() == 7) {
                for (int i = 0; i < candidate.getEndpointCount(); i++) {
                    UsbEndpoint ep = candidate.getEndpoint(i);
                    if (ep.getDirection() == UsbConstants.USB_DIR_OUT && ep.getType() == UsbConstants.USB_ENDPOINT_XFER_BULK) {
                        intf = candidate; epOut = ep; break;
                    }
                }
            }
            if (epOut != null) break;
        }
        if (intf == null || epOut == null) throw new Exception("USB Printer interface not found!");
        UsbDeviceConnection conn = um.openDevice(usbPrinter);
        if (conn == null || !conn.claimInterface(intf, true)) throw new Exception("Cannot open USB printer!");
        int off = 0;
        while (off < data.length) {
            int len = Math.min(16384, data.length - off);
            int sent = conn.bulkTransfer(epOut, Arrays.copyOfRange(data, off, off + len), len, 15000);
            if (sent < 0) { conn.close(); throw new Exception("USB transfer failed!"); }
            off += sent;
        }
        conn.releaseInterface(intf); conn.close();
    }

    private void promptPrinterIp() {
        EditText ed = new EditText(this); ed.setText(printerIp); ed.setTextColor(Color.parseColor("#0F172A"));
        new AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Light_Dialog_Alert).setTitle("HP Smart Tank 589 IP").setView(ed)
                .setPositiveButton("Save", (d, w) -> { printerIp = ed.getText().toString().trim(); statusTxt.setText("Target IP: " + printerIp); })
                .setNegativeButton("Cancel", null).show();
    }

    // Generate & Print Built-in CMYK Nozzle Check + Head Cleaning Test Pattern
    private void printNozzleCheckPage() {
        Bitmap test = Bitmap.createBitmap(2480, 3508, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(test); c.drawColor(Color.WHITE);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

        p.setColor(Color.BLACK); p.setTextSize(72); p.setTypeface(Typeface.DEFAULT_BOLD);
        c.drawText("AMAN PRINT — HP SMART TANK 589 NOZZLE CHECK", 150, 220, p);
        p.setTextSize(42); p.setTypeface(Typeface.DEFAULT);
        c.drawText("Check all 4 color bars & fine grids below for missing lines (clogged nozzles):", 150, 300, p);

        String[] names = {"BLACK (K) — Pigment Black", "CYAN (C) — Blue Tank", "MAGENTA (M) — Pink Tank", "YELLOW (Y) — Yellow Tank"};
        int[] cols = {Color.BLACK, Color.CYAN, Color.MAGENTA, Color.YELLOW};
        for (int i = 0; i < 4; i++) {
            int topY = 440 + i * 540;
            p.setColor(Color.BLACK); p.setStyle(Paint.Style.FILL); p.setTextSize(44);
            c.drawText(names[i], 150, topY, p);

            p.setColor(cols[i]);
            c.drawRect(150, topY + 30, 1250, topY + 250, p);

            // Fine nozzle step grid
            p.setStrokeWidth(5);
            for (int l = 0; l < 18; l++) {
                int ly = topY + 40 + l * 12;
                c.drawLine(1320 + (l % 3) * 30, ly, 2320, ly, p);
            }
            p.setStyle(Paint.Style.STROKE); p.setColor(Color.DKGRAY); p.setStrokeWidth(3);
            c.drawRect(150, topY + 30, 1250, topY + 250, p);
            p.setStyle(Paint.Style.FILL);
        }

        // Alignment fine text & border
        p.setColor(Color.BLACK); p.setTextSize(38);
        c.drawText("Fine Text Sharpness: ABCDEFGHIJKLMNOPQRSTUVWXYZ 0123456789 @#$%", 150, 2720, p);
        c.drawText("If lines are broken, run Printhead Cleaning from HP EWS below.", 150, 2810, p);

        closePdf(); totalPages = 1; rawBmp = test; resetEditsOnly(); setColor(0); sizeSp.setSelection(0);
        applyEditsToPreview();
        updateLoadedUiState("Nozzle Check Test Page Ready — Tap PRINT NOW");
        Toast.makeText(this, "Nozzle Check page loaded! Tap PRINT NOW to print.", Toast.LENGTH_LONG).show();
    }

    private void configurePrinterWebView(WebView wv) {
        wv.setFocusable(true);
        wv.setFocusableInTouchMode(true);
        wv.requestFocus(View.FOCUS_DOWN);
        try {
            CookieManager cm = CookieManager.getInstance();
            cm.setAcceptCookie(true);
            cm.setAcceptThirdPartyCookies(wv, true);
        } catch (Exception ignored) {}

        WebSettings ws = wv.getSettings();
        ws.setJavaScriptEnabled(true);
        ws.setDomStorageEnabled(true);
        ws.setLoadWithOverviewMode(true);
        ws.setUseWideViewPort(true);
        ws.setBuiltInZoomControls(true);
        ws.setDisplayZoomControls(false);
        ws.setMixedContentMode(WebSettings.MIXED_CONTENT_ALWAYS_ALLOW);
        wv.setWebViewClient(new WebViewClient() {
            private boolean triedHttpFallback = false;
            @Override public void onReceivedSslError(WebView view, SslErrorHandler handler, SslError error) {
                String u = (error != null) ? error.getUrl() : null;
                String host = (u != null) ? Uri.parse(u).getHost() : null;
                if (isLocalPrinterHost(host)) handler.proceed();
                else handler.cancel();
            }
            @Override public void onReceivedError(WebView view, int errorCode, String description, String failingUrl) {
                if (!triedHttpFallback && failingUrl != null && failingUrl.startsWith("https://")) {
                    triedHttpFallback = true;
                    view.loadUrl(failingUrl.replaceFirst("https://", "http://"));
                }
            }
            @Override public void onPageFinished(WebView view, String url) {
                String saved = getSavedPin();
                if (!saved.isEmpty()) {
                    uiHandler.postDelayed(() -> autoFillWebPin(view, saved, true), 900);
                    uiHandler.postDelayed(() -> autoFillWebPin(view, saved, true), 2200);
                }
            }
        });
    }

    private void openInkAndDashboard() {
        bindToWifiNetwork(true);
        LinearLayout box = new LinearLayout(this); box.setOrientation(LinearLayout.VERTICAL); box.setPadding(dp(14), dp(12), dp(14), dp(12));

        String drv = getDriverProfile();
        TextView drvTxt = new TextView(this);
        drvTxt.setText(drv.isEmpty() ? "Driver Profile: Tap 'Auto-Setup Driver' below" : ("Driver Ready: " + drv));
        drvTxt.setTextSize(12); drvTxt.setTypeface(null, Typeface.BOLD); drvTxt.setTextColor(Color.parseColor("#0F5A9C"));
        box.addView(drvTxt);

        TextView inkTitle = new TextView(this); inkTitle.setText("Checking HP 589 Status...");
        inkTitle.setTypeface(null, Typeface.BOLD); inkTitle.setTextColor(Color.parseColor("#0F172A"));
        inkTitle.setPadding(0, dp(6), 0, dp(4));
        box.addView(inkTitle);

        LinearLayout barsBox = new LinearLayout(this); barsBox.setOrientation(LinearLayout.VERTICAL); barsBox.setPadding(0, dp(2), 0, dp(6));
        box.addView(barsBox);

        TextView liveStatusBanner = new TextView(this);
        liveStatusBanner.setText("Printer Status: Checking...");
        liveStatusBanner.setTextSize(12); liveStatusBanner.setTypeface(null, Typeface.BOLD);
        liveStatusBanner.setTextColor(Color.parseColor("#0F766E"));
        liveStatusBanner.setBackground(bg(Color.parseColor("#F0FDFA"), Color.parseColor("#99F6E4"), dp(1), 8));
        liveStatusBanner.setPadding(dp(10), dp(6), dp(10), dp(6));
        box.addView(liveStatusBanner);

        new Thread(() -> {
            String st = queryLivePrinterStatus(printerIp);
            boolean warn = st.toLowerCase(Locale.US).contains("jam") || st.toLowerCase(Locale.US).contains("empty")
                    || st.toLowerCase(Locale.US).contains("low") || st.toLowerCase(Locale.US).contains("door");
            uiHandler.post(() -> {
                liveStatusBanner.setText("Status: " + st);
                if (warn) {
                    liveStatusBanner.setTextColor(Color.parseColor("#991B1B"));
                    liveStatusBanner.setBackground(bg(Color.parseColor("#FEE2E2"), Color.parseColor("#FCA5A5"), dp(1), 8));
                }
            });
        }).start();

        final AlertDialog[] inkDlgRef = new AlertDialog[1];
        LinearLayout btnRow = new LinearLayout(this); btnRow.setPadding(0, dp(6), 0, dp(6));
        btnRow.addView(cleanBtn("Nozzle Check", "#DCFCE7", "#166534", v -> {
            if (inkDlgRef[0] != null) inkDlgRef[0].dismiss();
            printNozzleCheckPage();
        }));
        gap(btnRow, 6);
        btnRow.addView(cleanBtn("Clean & Wi-Fi Help", "#FEF3C7", "#92400E", v -> openHelpAndCleaningDialog()));
        gap(btnRow, 6);
        btnRow.addView(cleanBtn("Auto-Driver", "#E0F2FE", "#0F5A9C", v -> {
            drvTxt.setText("Detecting HP 589 formats...");
            new Thread(() -> {
                String res = detectHpDriverProfile(printerIp);
                uiHandler.post(() -> {
                    drvTxt.setText(res.isEmpty() ? "Could not reach printer IP — Check Wi-Fi" : ("Driver Ready: " + res));
                    Toast.makeText(this, res.isEmpty() ? "Check printer Wi-Fi!" : ("Driver Profile Saved: " + res), Toast.LENGTH_LONG).show();
                });
            }).start();
        }));
        box.addView(btnRow);

        WebView wv = new WebView(this);
        configurePrinterWebView(wv);

        // One-Time PIN Auto-Fill bar (also guarantees keyboard works inside EWS!)
        LinearLayout pinBar = new LinearLayout(this); pinBar.setGravity(Gravity.CENTER_VERTICAL); pinBar.setPadding(0, 0, 0, dp(6));
        EditText pinEd = new EditText(this);
        pinEd.setHint("Printer PIN (Save once)");
        pinEd.setText(getSavedPin());
        pinEd.setSingleLine(true); pinEd.setTextSize(13); pinEd.setTextColor(Color.parseColor("#0F172A"));
        pinEd.setBackground(bg(Color.parseColor("#F8FAFC"), Color.parseColor("#CBD5E1"), dp(1), 8));
        pinEd.setPadding(dp(10), dp(6), dp(10), dp(6));
        pinEd.setLayoutParams(new LinearLayout.LayoutParams(0, dp(38), 1f));
        pinBar.addView(pinEd); gap(pinBar, 6);

        Button fillPinBtn = cleanBtn("Save & Fill PIN", "#FEF3C7", "#92400E", v -> {
            String p = pinEd.getText().toString().trim();
            savePrinterPin(p);
            autoFillWebPin(wv, p, true);
            Toast.makeText(this, "PIN saved! Auto-filling...", Toast.LENGTH_SHORT).show();
        });
        fillPinBtn.setLayoutParams(new LinearLayout.LayoutParams(dp(116), dp(38)));
        pinBar.addView(fillPinBtn);
        box.addView(pinBar);

        new Thread(() -> {
            try {
                String xml = fetchPrinterXml("https://" + printerIp + "/DevMgmt/ConsumableConfigDyn.xml");
                if (xml == null) xml = fetchPrinterXml("http://" + printerIp + "/DevMgmt/ConsumableConfigDyn.xml");
                if (xml == null) throw new Exception("No XML");

                Matcher mLabel = Pattern.compile("<dd:ConsumableLabelCode>([^<]+)</dd:ConsumableLabelCode>").matcher(xml);
                Matcher mPct = Pattern.compile("<dd:ConsumablePercentageLevelRemaining>(\\d+)</dd:ConsumablePercentageLevelRemaining>").matcher(xml);
                Matcher mState = Pattern.compile("<dd:ConsumableState>([^<]+)</dd:ConsumableState>").matcher(xml);
                List<String> labels = new ArrayList<>(); List<String> infos = new ArrayList<>(); List<Integer> pcts = new ArrayList<>();
                while (mLabel.find()) {
                    labels.add(mLabel.group(1));
                    int pct = mPct.find() ? Integer.parseInt(mPct.group(1)) : -1;
                    String st = mState.find() ? mState.group(1) : "OK";
                    pcts.add(pct);
                    infos.add(pct >= 0 ? (pct + "% (" + st + ")") : st);
                }
                uiHandler.post(() -> {
                    inkTitle.setText(labels.isEmpty() ? "HP 589 EWS Dashboard:" : "HP Smart Tank 589 Ink Status:");
                    for (int i = 0; i < labels.size(); i++) {
                        String code = labels.get(i); int pct = pcts.get(i);
                        int col = code.contains("C") ? Color.parseColor("#06B6D4") : code.contains("M") ? Color.parseColor("#EC4899") : code.contains("Y") ? Color.parseColor("#EAB308") : Color.parseColor("#1E293B");
                        boolean low = (pct >= 0 && pct <= 20) || infos.get(i).toLowerCase(Locale.US).contains("low") || infos.get(i).toLowerCase(Locale.US).contains("empty");
                        TextView t = new TextView(this); t.setText(code + " Tank: " + infos.get(i) + (low ? "  ⚠ LOW INK!" : ""));
                        t.setTextSize(12); t.setTypeface(null, low ? Typeface.BOLD : Typeface.NORMAL);
                        t.setTextColor(low ? Color.parseColor("#DC2626") : col);
                        barsBox.addView(t);
                        if (pct >= 0) {
                            ProgressBar pb = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
                            pb.setMax(100); pb.setProgress(pct); pb.setProgressTintList(ColorStateList.valueOf(col));
                            barsBox.addView(pb);
                        }
                    }
                });
            } catch (Exception e) {
                uiHandler.post(() -> inkTitle.setText("HP EWS Dashboard (" + printerIp + "):"));
            }
        }).start();

        wv.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(290)));
        wv.loadUrl("https://" + printerIp);
        box.addView(wv);

        inkDlgRef[0] = new AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Light_Dialog_Alert)
                .setTitle("Ink, Driver & Nozzle Check").setView(box)
                .setNeutralButton("Open Chrome", (d, w) -> {
                    try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse("https://" + printerIp))); } catch (Exception ignored) {}
                })
                .setPositiveButton("Close", null).create();
        inkDlgRef[0].setOnDismissListener(d -> {
            destroyWebViewSafely(wv);
            bindToWifiNetwork(false);
        });
        inkDlgRef[0].show();
        enableDialogKeyboard(inkDlgRef[0]);
    }

    private String fetchPrinterXml(String urlStr) {
        try {
            HttpURLConnection c = openPrinterHttp(urlStr, "GET", 4000, 6000);
            if (c.getResponseCode() != 200) return null;
            BufferedReader br = new BufferedReader(new InputStreamReader(c.getInputStream()));
            StringBuilder sb = new StringBuilder(); String line;
            while ((line = br.readLine()) != null) sb.append(line);
            return sb.toString();
        } catch (Exception e) { return null; }
    }

    private void openWebDialog(String url) {
        bindToWifiNetwork(true);
        LinearLayout box = new LinearLayout(this); box.setOrientation(LinearLayout.VERTICAL); box.setPadding(dp(10), dp(10), dp(10), dp(10));

        WebView wv = new WebView(this);
        configurePrinterWebView(wv);

        // Save PIN once + Auto-Fill button (and keyboard works directly inside WebView now!)
        LinearLayout pinBar = new LinearLayout(this); pinBar.setGravity(Gravity.CENTER_VERTICAL); pinBar.setPadding(0, 0, 0, dp(8));
        EditText pinEd = new EditText(this);
        pinEd.setHint("Printer PIN (Save once)");
        pinEd.setText(getSavedPin());
        pinEd.setSingleLine(true); pinEd.setTextSize(13); pinEd.setTextColor(Color.parseColor("#0F172A"));
        pinEd.setBackground(bg(Color.parseColor("#F8FAFC"), Color.parseColor("#CBD5E1"), dp(1), 8));
        pinEd.setPadding(dp(10), dp(6), dp(10), dp(6));
        pinEd.setLayoutParams(new LinearLayout.LayoutParams(0, dp(38), 1f));
        pinBar.addView(pinEd); gap(pinBar, 6);

        Button fillBtn = cleanBtn("Save & Fill PIN", "#FEF3C7", "#92400E", v -> {
            String p = pinEd.getText().toString().trim();
            savePrinterPin(p);
            autoFillWebPin(wv, p, true);
            Toast.makeText(this, "PIN saved! Auto-filling...", Toast.LENGTH_SHORT).show();
        });
        fillBtn.setLayoutParams(new LinearLayout.LayoutParams(dp(116), dp(38)));
        pinBar.addView(fillBtn);
        box.addView(pinBar);

        wv.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(380)));
        wv.loadUrl(url);
        box.addView(wv);

        AlertDialog dlg = new AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Light_Dialog_Alert)
                .setTitle("HP WebScan").setView(box)
                .setNeutralButton("Open Chrome", (d, w) -> {
                    try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(url))); } catch (Exception ignored) {}
                })
                .setPositiveButton("Close", null).create();
        dlg.setOnDismissListener(d -> {
            destroyWebViewSafely(wv);
            bindToWifiNetwork(false);
        });
        dlg.show();
        enableDialogKeyboard(dlg);
    }

    private void startAutoDiscovery() {
        try {
            nsdMgr = (NsdManager) getSystemService(Context.NSD_SERVICE);
            if (nsdMgr == null) return;
            ippListener = makeDisc(); scanListener = makeDisc();
            nsdMgr.discoverServices("_ipp._tcp.", NsdManager.PROTOCOL_DNS_SD, ippListener);
            nsdMgr.discoverServices("_uscan._tcp.", NsdManager.PROTOCOL_DNS_SD, scanListener);
        } catch (Exception ignored) {}
    }

    private NsdManager.DiscoveryListener makeDisc() {
        return new NsdManager.DiscoveryListener() {
            @Override public void onDiscoveryStarted(String r) {}
            @Override public void onServiceFound(NsdServiceInfo s) {
                if (s.getServiceName().toLowerCase().contains("hp") || s.getServiceName().toLowerCase().contains("smart tank")) {
                    nsdMgr.resolveService(s, new NsdManager.ResolveListener() {
                        @Override public void onResolveFailed(NsdServiceInfo si, int e) {}
                        @Override public void onServiceResolved(NsdServiceInfo si) {
                            if (si.getHost() != null && si.getHost().getHostAddress() != null) {
                                printerIp = si.getHost().getHostAddress(); printerName = si.getServiceName();
                                uiHandler.post(() -> statusTxt.setText("Connected: " + printerName + " (" + printerIp + ")"));
                                if (getDriverProfile().isEmpty()) new Thread(() -> detectHpDriverProfile(printerIp)).start();
                            }
                        }
                    });
                }
            }
            @Override public void onServiceLost(NsdServiceInfo s) {}
            @Override public void onDiscoveryStopped(String s) {}
            @Override public void onStartDiscoveryFailed(String s, int e) {}
            @Override public void onStopDiscoveryFailed(String s, int e) {}
        };
    }

    private void stopAutoDiscovery() {
        try { if (nsdMgr != null) { if (ippListener != null) nsdMgr.stopServiceDiscovery(ippListener); if (scanListener != null) nsdMgr.stopServiceDiscovery(scanListener); } } catch (Exception ignored) {}
    }

    private void checkUsb() {
        usbPrinter = null;
        try {
            UsbManager um = (UsbManager) getSystemService(Context.USB_SERVICE);
            if (um != null) {
                for (UsbDevice d : um.getDeviceList().values()) {
                    if (d.getVendorId() == 1008 || d.getDeviceClass() == 7) {
                        usbPrinter = d;
                        return;
                    }
                }
            }
        } catch (Exception ignored) {}
    }

    // =========================================================================
    // PRIORITY 4: MULTI-PRINTER SAVE, AUTO-RECONNECT, LIVE STATUS & HELP GUIDE
    // =========================================================================

    private void autoReconnectSavedPrinter() {
        if ("USB OTG".equals(connMode) || manuallyDisconnected) return;
        ioEx.execute(() -> {
            String st = queryNetworkPrinterStatus(printerIp);
            if (isStatusOnline(st)) {
                updatePrinterConnUi(true, st);
                return;
            }
            // Try saved printers list automatically
            String raw = getSharedPreferences("aman_print_prefs", MODE_PRIVATE).getString("saved_printers", "");
            for (String entry : raw.split("\\|")) {
                String[] parts = entry.split("=");
                if (parts.length == 2) {
                    String check = queryNetworkPrinterStatus(parts[1].trim());
                    if (isStatusOnline(check)) {
                        printerName = parts[0].trim();
                        printerIp = parts[1].trim();
                        getSharedPreferences("aman_print_prefs", MODE_PRIVATE).edit()
                                .putString("last_printer_name", printerName).putString("last_printer_ip", printerIp).apply();
                        updatePrinterConnUi(true, check);
                        return;
                    }
                }
            }
            updatePrinterConnUi(false, st);
        });
    }

    private String queryLivePrinterStatus(String ip) {
        if ("USB OTG".equals(connMode)) {
            checkUsb();
            return usbPrinter != null ? "USB Ready (" + usbPrinter.getProductName() + ")" : "Offline — USB Disconnected";
        }
        return queryNetworkPrinterStatus(ip);
    }

    private String queryNetworkPrinterStatus(String ip) {
        if (findWifiNetwork() == null) return "Offline — Wi-Fi is OFF";
        String xml = fetchPrinterXml("https://" + ip + "/DevMgmt/ProductStatusDyn.xml");
        if (xml == null) xml = fetchPrinterXml("http://" + ip + "/DevMgmt/ProductStatusDyn.xml");
        if (xml != null) {
            String low = xml.toLowerCase(Locale.US);
            if (low.contains("jam")) return "Paper Jam! Clear paper path";
            if (low.contains("outofpaper") || low.contains("mediaempty") || low.contains("trayempty")) return "Tray Empty — Load Paper!";
            if (low.contains("dooropen") || low.contains("coveropen")) return "Printer Door Open!";
            if (low.contains("lowink") || low.contains("verylow") || low.contains("outofink")) return "Low Ink Alert!";
            if (low.contains("printing") || low.contains("busy")) return "Printing / Busy";
            if (low.contains("ready") || low.contains("idle") || low.contains("powersave")) return "Ready (Online)";
        }
        // Fallback: quick IPP Get-Printer-Attributes probe
        try {
            ByteArrayOutputStream ipp = new ByteArrayOutputStream();
            ipp.write(new byte[]{0x01, 0x01, 0x00, 0x0B, 0x00, 0x00, 0x00, 0x01, 0x01});
            ippAttr(ipp, 0x47, "attributes-charset", "utf-8".getBytes(StandardCharsets.UTF_8));
            ippAttr(ipp, 0x48, "attributes-natural-language", "en".getBytes(StandardCharsets.US_ASCII));
            ippAttr(ipp, 0x45, "printer-uri", ("ipp://" + ip + ":631/ipp/print").getBytes(StandardCharsets.UTF_8));
            ippAttr(ipp, 0x44, "requested-attributes", "printer-state-reasons".getBytes(StandardCharsets.US_ASCII));
            ipp.write(0x03);
            HttpURLConnection c = openPrinterHttp("http://" + ip + ":631/ipp/print", "POST", 3000, 4000);
            c.setDoOutput(true);
            c.setRequestProperty("Content-Type", "application/ipp");
            try (OutputStream os = c.getOutputStream()) { os.write(ipp.toByteArray()); }
            if (c.getResponseCode() == 200) {
                ByteArrayOutputStream baos = new ByteArrayOutputStream();
                try (InputStream is = c.getInputStream()) {
                    byte[] buf = new byte[2048]; int r;
                    while ((r = is.read(buf)) != -1) baos.write(buf, 0, r);
                }
                String s = new String(baos.toByteArray(), StandardCharsets.ISO_8859_1).toLowerCase(Locale.US);
                if (s.contains("media-jam")) return "Paper Jam!";
                if (s.contains("media-empty") || s.contains("media-needed")) return "Tray Empty — Load Paper!";
                if (s.contains("door-open") || s.contains("cover-open")) return "Door Open!";
                if (s.contains("marker-supply-low") || s.contains("marker-supply-empty")) return "Low Ink Alert!";
                return "Ready (IPP Online)";
            }
        } catch (Exception ignored) {}
        return "Offline / Not Reachable";
    }

    private void openPrinterManagerDialog() {
        SharedPreferences sp = getSharedPreferences("aman_print_prefs", MODE_PRIVATE);
        SheetBundle sb = createModernSheet(
                tr("Manage Printers", "प्रिंटर मैनेज करें"),
                tr("Add, switch or test your Wi-Fi / Wi-Fi Direct printers", "अपना प्रिंटर जोड़ें, बदलें या स्टेटस चेक करें"), false);

        TextView stView = new TextView(this);
        stView.setText(tr("Checking live status of " + printerIp + "...", printerIp + " का स्टेटस चेक हो रहा है..."));
        stView.setTextColor(darkUi ? Color.parseColor("#6EE7B7") : Color.parseColor("#0F766E"));
        stView.setTypeface(null, Typeface.BOLD); stView.setTextSize(12);
        stView.setBackground(bg(darkUi ? Color.parseColor("#064E3B") : Color.parseColor("#F0FDFA"), 0, 0, 12));
        stView.setPadding(dp(12), dp(8), dp(12), dp(8));
        sb.body.addView(stView);
        ioEx.execute(() -> {
            String res = queryLivePrinterStatus(printerIp);
            boolean ok = isStatusOnline(res);
            uiHandler.post(() -> {
                stView.setText("Live Status: " + res);
                updatePrinterConnUi(ok, res);
            });
        });

        EditText nameEd = addModernInput(sb.body, tr("Printer Name", "प्रिंटर का नाम"), "HP Smart Tank 589", printerName, 0);
        EditText ipEd = addModernInput(sb.body, tr("Printer IP Address", "प्रिंटर IP एड्रेस"), "192.168.223.1", printerIp, 0);

        LinearLayout actionRow = new LinearLayout(this); actionRow.setPadding(0, dp(10), 0, dp(8));
        actionRow.addView(makeAccentCta(tr("Save & Connect", "सेव व कनेक्ट"), v -> {
            String nm = nameEd.getText().toString().trim();
            String ip = ipEd.getText().toString().trim();
            if (nm.isEmpty()) nm = "HP Printer";
            if (ip.isEmpty()) return;
            manuallyDisconnected = false;
            printerName = nm; printerIp = ip;
            String old = sp.getString("saved_printers", "");
            List<String> list = new ArrayList<>();
            list.add(nm + "=" + ip);
            for (String s : old.split("\\|")) if (!s.isEmpty() && !s.endsWith("=" + ip) && list.size() < 6) list.add(s);
            sp.edit().putString("saved_printers", TextUtils.join("|", list))
                    .putString("last_printer_name", printerName).putString("last_printer_ip", printerIp).apply();
            autoSmartConnectPrinter();
            refreshPrinterTabLive();
            showCoolToast(tr("Printer saved & connecting!", "प्रिंटर सेव हो गया!"));
            sb.sheet.dismiss();
        }));
        gap(actionRow, 8);
        Button helpBtn = cleanBtn(tr("Setup Help", "सेटअप गाइड"), "#FEF3C7", "#92400E", v -> openHelpAndCleaningDialog());
        helpBtn.setLayoutParams(new LinearLayout.LayoutParams(dp(106), dp(46)));
        actionRow.addView(helpBtn);
        sb.body.addView(actionRow);

        String savedRaw = sp.getString("saved_printers", "");
        if (!savedRaw.isEmpty()) {
            TextView sl = lbl(tr("Saved Printers (Tap to Switch):", "सेव किए गए प्रिंटर (चुनने के लिए टैप करें):"));
            sl.setTextColor(darkUi ? Color.parseColor("#CBD5E1") : Color.parseColor("#475569"));
            sb.body.addView(sl);
            for (String entry : savedRaw.split("\\|")) {
                String[] parts = entry.split("=");
                if (parts.length != 2) continue;
                final String pNm = parts[0], pIp = parts[1];
                sb.body.addView(makeModernOptionCard(pNm, pIp, 7, "#DBEAFE", "#1D4ED8", v -> {
                    manuallyDisconnected = false;
                    printerName = pNm; printerIp = pIp;
                    sp.edit().putString("last_printer_name", pNm).putString("last_printer_ip", pIp).apply();
                    autoSmartConnectPrinter(); refreshPrinterTabLive();
                    showCoolToast("Switched to " + pNm);
                    sb.sheet.dismiss();
                }));
            }
        }
        sb.sheet.show();
    }

    private void openHelpAndCleaningDialog() {
        SheetBundle sb = createModernSheet(
                tr("Printer Setup & Cleaning Help", "प्रिंटर सेटअप व सफ़ाई गाइड"),
                tr("HP Smart Tank 589 & Wi-Fi/USB Printers", "HP Smart Tank 589 व Wi-Fi/USB प्रिंटर"), false);
        String guide = tr(
                "1. Wi-Fi Direct Setup (No Router Needed):\n"
                        + "• Turn printer ON and hold Wi-Fi + Information (i) buttons for 3 seconds to print the Info Page with Wi-Fi Direct password (usually 12345678) and PIN.\n"
                        + "• Connect your phone's Wi-Fi to 'DIRECT-xx-HP Smart Tank 580'.\n"
                        + "• In Aman Print → Printer tab, pick 'Wi-Fi Direct' (IP: 192.168.223.1).\n\n"
                        + "2. Printhead Cleaning (Missing Lines or Faded Colors):\n"
                        + "• Tap 'Nozzle Check' in the Printer tab to check which color is missing.\n"
                        + "• Open 'HP EWS & PIN' → Tools → Print Quality Toolbox → Clean Printheads.\n"
                        + "• Or on the printer: hold Power, press Cancel (X) twice and Resume once.\n\n"
                        + "3. Paper Jam / Tray Empty:\n"
                        + "• Open the rear/front door, gently pull jammed paper straight out with both hands, reload neat paper, and press Resume.",
                "1. Wi-Fi Direct सेटअप (बिना राउटर):\n"
                        + "• प्रिंटर चालू करें और Wi-Fi + Information (i) बटन 3 सेकंड दबाएँ — एक पेज प्रिंट होगा जिस पर Wi-Fi Direct पासवर्ड (आमतौर पर 12345678) और PIN लिखा होगा।\n"
                        + "• फोन के Wi-Fi में 'DIRECT-xx-HP Smart Tank 580' से जुड़ें।\n"
                        + "• Aman Print के Printer टैब में 'Wi-Fi Direct' चुनें (IP: 192.168.223.1)।\n\n"
                        + "2. प्रिंटहेड सफ़ाई (लाइन कट रही हो या रंग फीका हो):\n"
                        + "• पहले Printer टैब से 'Nozzle Check' प्रिंट करके देखें कौन सा रंग कम आ रहा है।\n"
                        + "• फिर 'HP EWS & PIN' खोलें → Tools → Print Quality Toolbox → Clean Printheads चलाएँ।\n"
                        + "• प्रिंटर बटन से: Power दबाए रखें, Cancel (X) 2 बार और Resume 1 बार दबाएँ।\n\n"
                        + "3. पेपर जाम / ट्रे खाली:\n"
                        + "• पीछे/आगे का ढक्कन खोलकर फँसा कागज़ दोनों हाथों से सीधा बाहर निकालें, ट्रे में सीधा कागज़ रखें और Resume बटन दबाएँ।");
        TextView tv = new TextView(this);
        tv.setText(guide); tv.setTextSize(13); tv.setLineSpacing(dp(3), 1f);
        tv.setTextColor(darkUi ? Color.parseColor("#E2E8F0") : Color.parseColor("#1E293B"));
        sb.body.addView(tv);
        sb.footer.setVisibility(View.VISIBLE);
        sb.footer.addView(makeAccentCta(tr("Got It", "समझ गया"), v -> sb.sheet.dismiss()));
        sb.sheet.show();
    }

    // =========================================================================
    // PRIORITY 1: SAVED PRINT PRESETS & PRINT HISTORY (1-TAP REPRINT)
    // =========================================================================

    private void savePrintHistory(int sheets, String colorTag) {
        SharedPreferences sp = getSharedPreferences("aman_print_prefs", MODE_PRIVATE);
        String ts = new SimpleDateFormat("dd MMM HH:mm", Locale.getDefault()).format(new Date());
        String entry = ts + ";;" + sheets + " sh (" + colorTag + ");;" + lastLoadedUriStr;
        String old = sp.getString("print_history", "");
        List<String> list = new ArrayList<>();
        list.add(entry);
        for (String s : old.split("\\|")) if (!s.isEmpty() && list.size() < 10) list.add(s);
        sp.edit().putString("print_history", TextUtils.join("|", list)).apply();
    }

    private void openPresetsAndHistoryDialog() {
        SharedPreferences sp = getSharedPreferences("aman_print_prefs", MODE_PRIVATE);
        ScrollView sv = new ScrollView(this);
        LinearLayout box = new LinearLayout(this); box.setOrientation(LinearLayout.VERTICAL); box.setPadding(dp(16), dp(12), dp(16), dp(12));
        sv.addView(box);

        box.addView(secTitle("Saved Print Presets"));
        LinearLayout savePreRow = new LinearLayout(this); savePreRow.setGravity(Gravity.CENTER_VERTICAL);
        EditText preNameEd = new EditText(this);
        preNameEd.setHint("Preset name (e.g. Notes 2-in-1 B&W)");
        preNameEd.setSingleLine(true); preNameEd.setTextSize(13); preNameEd.setTextColor(Color.parseColor("#0F172A"));
        preNameEd.setLayoutParams(new LinearLayout.LayoutParams(0, dp(40), 1f));
        savePreRow.addView(preNameEd); gap(savePreRow, 6);

        final AlertDialog[] dlgRef = new AlertDialog[1];
        Button saveBtn = cleanBtn("Save", "#0F5A9C", "#FFFFFF", v -> {
            String nm = preNameEd.getText().toString().trim().replace("|", "").replace(";", "");
            if (nm.isEmpty()) nm = "Preset " + (System.currentTimeMillis() % 100);
            String data = nm + ";" + sizeSp.getSelectedItemPosition() + ";" + qualSp.getSelectedItemPosition() + ";"
                    + colorMode + ";" + multiSp.getSelectedItemPosition() + ";" + duplexSp.getSelectedItemPosition() + ";"
                    + orientationMode + ";" + (inkSaverOn ? 1 : 0) + ";" + copyCount;
            String old = sp.getString("saved_presets", "");
            List<String> list = new ArrayList<>();
            list.add(data);
            for (String s : old.split("\\|")) if (!s.isEmpty() && !s.startsWith(nm + ";") && list.size() < 8) list.add(s);
            sp.edit().putString("saved_presets", TextUtils.join("|", list)).apply();
            Toast.makeText(this, "Preset saved: " + nm, Toast.LENGTH_SHORT).show();
            if (dlgRef[0] != null) dlgRef[0].dismiss();
            openPresetsAndHistoryDialog();
        });
        saveBtn.setLayoutParams(new LinearLayout.LayoutParams(dp(72), dp(38)));
        savePreRow.addView(saveBtn);
        box.addView(savePreRow);

        String preRaw = sp.getString("saved_presets", "");
        if (preRaw.isEmpty()) {
            TextView t = new TextView(this); t.setText("No saved presets yet."); t.setTextColor(Color.GRAY); t.setPadding(0, dp(6), 0, dp(8));
            box.addView(t);
        } else {
            for (String pStr : preRaw.split("\\|")) {
                String[] f = pStr.split(";");
                if (f.length < 9) continue;
                Button pb = cleanBtn("Apply: " + f[0], "#EFF6FF", "#1D4ED8", v -> {
                    try {
                        sizeSp.setSelection(Integer.parseInt(f[1]));
                        qualSp.setSelection(Integer.parseInt(f[2]));
                        setColor(Integer.parseInt(f[3]));
                        multiSp.setSelection(Integer.parseInt(f[4]));
                        duplexSp.setSelection(Integer.parseInt(f[5]));
                        orientationMode = Integer.parseInt(f[6]); refreshOrientUi();
                        inkSaverOn = "1".equals(f[7]); inkSaverCheck.setChecked(inkSaverOn);
                        copyCount = Math.max(1, Integer.parseInt(f[8])); copyValTxt.setText(String.valueOf(copyCount));
                        updateEstBadge();
                        Toast.makeText(this, "Applied preset: " + f[0], Toast.LENGTH_SHORT).show();
                        if (dlgRef[0] != null) dlgRef[0].dismiss();
                    } catch (Exception ignored) {}
                });
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(36));
                lp.setMargins(0, dp(5), 0, 0); pb.setLayoutParams(lp);
                box.addView(pb);
            }
        }

        box.addView(lbl("Print History (Tap to Reprint):"));
        String histRaw = sp.getString("print_history", "");
        if (histRaw.isEmpty()) {
            TextView t = new TextView(this); t.setText("No print jobs recorded yet."); t.setTextColor(Color.GRAY);
            box.addView(t);
        } else {
            for (String h : histRaw.split("\\|")) {
                String[] parts = h.split(";;");
                if (parts.length < 2) continue;
                String label = parts[0] + " — " + parts[1];
                final String uriStr = parts.length >= 3 ? parts[2] : "";
                Button hb = cleanBtn(label + (uriStr.isEmpty() ? "" : "  [Reprint]"), "#F8FAFC", "#0F172A", v -> {
                    if (!uriStr.isEmpty()) {
                        try {
                            if (dlgRef[0] != null) dlgRef[0].dismiss();
                            loadUri(Uri.parse(uriStr));
                            Toast.makeText(this, "Loaded for Reprint!", Toast.LENGTH_SHORT).show();
                        } catch (Exception e) { Toast.makeText(this, "Original file no longer accessible", Toast.LENGTH_SHORT).show(); }
                    }
                });
                LinearLayout.LayoutParams lp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(36));
                lp.setMargins(0, dp(5), 0, 0); hb.setLayoutParams(lp);
                box.addView(hb);
            }
        }

        dlgRef[0] = new AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Light_Dialog_Alert)
                .setTitle("Presets & Print History").setView(sv).setPositiveButton("Close", null).create();
        dlgRef[0].show();
    }

    // =========================================================================
    // PRIORITY 2 & 3: OFFLINE PDF TOOLS, PHOTO KB COMPRESSOR, SIGN/TEXT, SCAN BATCH
    // =========================================================================

    private void openPdfToolsDialog() {
        String[] tools = {
                "1. Unlock Password PDF (Open & Remove Password)",
                "2. AI Background Cutout (ML Kit Studio BG)",
                "3. AI OCR Text Scanner (Hindi + English)",
                "4. Photos to PDF (Multiple Photos -> 1 PDF)",
                "5. Merge Multiple PDFs (Combine 2+ PDFs)",
                "6. Export PDF Pages to JPG Photos",
                "7. Compress PDF (Shrink Size for Upload)",
                "8. Watermark, Header/Footer & Page Numbers",
                "9. Sign / Draw / Add Text on Page (Form Fill)",
                "10. Compress Photo to Exact KB (50 / 100 / 200 KB)",
                "11. Multi-Page Scan Batch (" + scanBatchPages.size() + " pages -> PDF)"
        };
        new AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Light_Dialog_Alert)
                .setTitle("PDF & AI Studio Tools")
                .setItems(tools, (d, w) -> {
                    if (w == 0) { unlockedPdfPickMode = 1; picker.launch(new String[]{"application/pdf"}); }
                    else if (w == 1) openAiBackgroundCutoutDialog();
                    else if (w == 2) openAiOcrDialog();
                    else if (w == 3) { multiPickMode = 1; multiPicker.launch(new String[]{"image/*"}); }
                    else if (w == 4) { multiPickMode = 2; multiPicker.launch(new String[]{"application/pdf"}); }
                    else if (w == 5) exportPdfPagesAsJpgs();
                    else if (w == 6) openCompressPdfDialog();
                    else if (w == 7) openWatermarkDialog();
                    else if (w == 8) openSignAndTextDialog();
                    else if (w == 9) openPhotoKbCompressDialog();
                    else if (w == 10) openScanBatchDialog();
                }).show();
    }

    private void buildPdfFromMultiplePhotos(List<Uri> uris) {
        Toast.makeText(this, "Creating PDF from " + uris.size() + " photo(s)...", Toast.LENGTH_SHORT).show();
        ioEx.execute(() -> {
            PdfDocument doc = new PdfDocument();
            try {
                int pgNum = 1;
                for (Uri u : uris) {
                    Bitmap b = decodeSampledBitmap(u, 1800);
                    if (b == null) continue;
                    PdfDocument.Page pg = doc.startPage(new PdfDocument.PageInfo.Builder(595, 842, pgNum++).create());
                    drawFit(pg.getCanvas(), b, new Rect(18, 18, 577, 824), 0);
                    doc.finishPage(pg);
                }
                if (pgNum == 1) throw new Exception("No valid photos selected");
                Uri savedUri = writePdfDocumentToDownloads(doc, "AmanPrint_Photos_" + System.currentTimeMillis() + ".pdf");
                uiHandler.post(() -> {
                    Toast.makeText(this, "PDF created & saved in Downloads!", Toast.LENGTH_LONG).show();
                    if (savedUri != null) loadUri(savedUri);
                });
            } catch (Exception e) {
                showFriendlyErrorSheet("Photos to PDF Failed", "फ़ोटो से PDF नहीं बनी", explainFriendlyError(e, "Could not create PDF from these photos. Check storage space and try again.", "इन फ़ोटो से PDF नहीं बन पाई। स्टोरेज जाँचकर फिर कोशिश करें।"), e, null);
            } finally { doc.close(); }
        });
    }

    private void mergeMultiplePdfs(List<Uri> uris) {
        if (uris.size() < 2) { Toast.makeText(this, "Select at least 2 PDF files to merge!", Toast.LENGTH_SHORT).show(); return; }
        Toast.makeText(this, "Merging " + uris.size() + " PDFs...", Toast.LENGTH_SHORT).show();
        ioEx.execute(() -> {
            PdfDocument outDoc = new PdfDocument();
            try {
                int outPg = 1;
                for (Uri u : uris) {
                    ParcelFileDescriptor fd = getContentResolver().openFileDescriptor(u, "r");
                    if (fd == null) continue;
                    PdfRenderer ren = new PdfRenderer(fd);
                    try {
                        for (int i = 0; i < ren.getPageCount(); i++) {
                            PdfRenderer.Page p = ren.openPage(i);
                            Bitmap bmp = Bitmap.createBitmap((int) (p.getWidth() * 2f), (int) (p.getHeight() * 2f), Bitmap.Config.ARGB_8888);
                            bmp.eraseColor(Color.WHITE);
                            p.render(bmp, null, null, PdfRenderer.Page.RENDER_MODE_FOR_PRINT);
                            int pw = p.getWidth(), ph = p.getHeight();
                            p.close();
                            PdfDocument.Page op = outDoc.startPage(new PdfDocument.PageInfo.Builder(pw, ph, outPg++).create());
                            op.getCanvas().drawBitmap(bmp, null, new Rect(0, 0, pw, ph), new Paint(Paint.FILTER_BITMAP_FLAG));
                            outDoc.finishPage(op);
                        }
                    } finally { ren.close(); fd.close(); }
                }
                Uri savedUri = writePdfDocumentToDownloads(outDoc, "AmanPrint_Merged_" + System.currentTimeMillis() + ".pdf");
                final int mergedCount = outPg - 1;
                uiHandler.post(() -> {
                    Toast.makeText(this, "Merged PDF (" + mergedCount + " pages) saved in Downloads!", Toast.LENGTH_LONG).show();
                    if (savedUri != null) loadUri(savedUri);
                });
            } catch (Exception e) {
                showFriendlyErrorSheet("PDF Merge Failed", "PDF जुड़ नहीं पाई", explainFriendlyError(e, "Could not merge these PDFs. Make sure none of them are password-locked.", "ये PDF जुड़ नहीं पाईं। जाँचें कि कोई फ़ाइल पासवर्ड से लॉक न हो।"), e, null);
            } finally { outDoc.close(); }
        });
    }

    private void exportPdfPagesAsJpgs() {
        if (pdfRen == null) { Toast.makeText(this, "Open a PDF first!", Toast.LENGTH_SHORT).show(); return; }
        List<Integer> pages = parsePageIndices(totalPages);
        Toast.makeText(this, "Exporting " + pages.size() + " page(s) to Gallery...", Toast.LENGTH_SHORT).show();
        ioEx.execute(() -> {
            int saved = 0;
            for (int idx : pages) {
                try {
                    Bitmap bmp = pageBmp(idx);
                    if (bmp == null) continue;
                    String name = "AmanPrint_P" + (idx + 1) + "_" + System.currentTimeMillis() + ".jpg";
                    ContentValues cv = new ContentValues();
                    cv.put(MediaStore.Images.Media.DISPLAY_NAME, name);
                    cv.put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg");
                    if (Build.VERSION.SDK_INT >= 29) cv.put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/AmanPrint");
                    Uri uri = getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, cv);
                    if (uri != null) {
                        try (OutputStream os = getContentResolver().openOutputStream(uri)) { bmp.compress(Bitmap.CompressFormat.JPEG, 92, os); }
                        saved++;
                    }
                } catch (Exception ignored) {}
            }
            final int totalSaved = saved;
            uiHandler.post(() -> Toast.makeText(this, "Saved " + totalSaved + " JPG(s) in Pictures/AmanPrint!", Toast.LENGTH_LONG).show());
        });
    }

    private void openCompressPdfDialog() {
        if (pdfRen == null && rawBmp == null) { showCoolToast(tr("Open a PDF or Photo first!", "पहले कोई PDF या फ़ोटो खोलें!")); return; }
        SheetBundle sb = createModernSheet(tr("Compress & Save PDF", "PDF साइज़ कम करें"), tr("Choose target resolution for Downloads", "अपलोड के लिए क्वालिटी चुनें"), false);
        sb.body.addView(makeModernOptionCard(tr("Small Size (100 DPI)", "छोटा साइज़ (100 DPI)"), tr("Best for Govt/College portal uploads", "सरकारी व कॉलेज पोर्टल अपलोड के लिए"), 8, "#DCFCE7", "#15803D", v -> { sb.sheet.dismiss(); saveReorderedOrCompressedPdf(100); }));
        sb.body.addView(makeModernOptionCard(tr("Balanced (150 DPI)", "मीडियम साइज़ (150 DPI)"), tr("Good clarity with reduced file size", "अच्छी क्वालिटी और कम साइज़"), 8, "#DBEAFE", "#1D4ED8", v -> { sb.sheet.dismiss(); saveReorderedOrCompressedPdf(150); }));
        sb.body.addView(makeModernOptionCard(tr("High Quality (220 DPI)", "हाई क्वालिटी (220 DPI)"), tr("Crisp text & sharp photos", "बिल्कुल साफ़ टेक्स्ट व फ़ोटो"), 8, "#EDE9FE", "#6D28D9", v -> { sb.sheet.dismiss(); saveReorderedOrCompressedPdf(220); }));
        sb.sheet.show();
    }

    private void saveReorderedOrCompressedPdf(int targetDpi) {
        if (pdfRen == null && rawBmp == null) return;
        Toast.makeText(this, "Building PDF (" + targetDpi + " DPI)...", Toast.LENGTH_SHORT).show();
        ioEx.execute(() -> {
            PdfDocument doc = new PdfDocument();
            try {
                float scale = targetDpi / 72f;
                List<Integer> pages = (pdfRen != null) ? parsePageIndices(totalPages) : Collections.singletonList(0);
                int outPg = 1;
                for (int idx : pages) {
                    Bitmap b;
                    if (pdfRen != null) {
                        synchronized (pdfLock) {
                            if (pdfRen == null) break;
                            PdfRenderer.Page p = pdfRen.openPage(idx);
                            try {
                                b = Bitmap.createBitmap(Math.max(1, Math.round(p.getWidth() * scale)), Math.max(1, Math.round(p.getHeight() * scale)), Bitmap.Config.ARGB_8888);
                                b.eraseColor(Color.WHITE);
                                p.render(b, null, null, PdfRenderer.Page.RENDER_MODE_FOR_PRINT);
                            } finally { p.close(); }
                        }
                    } else {
                        b = scaleDownForPreview(rawBmp, targetDpi * 10);
                    }
                    int oldCur = curPage; curPage = idx;
                    Bitmap edited = applyAllEdits(b);
                    curPage = oldCur;
                    // Re-encode via JPEG for real PDF file-size reduction!
                    ByteArrayOutputStream jOut = new ByteArrayOutputStream();
                    edited.compress(Bitmap.CompressFormat.JPEG, targetDpi <= 100 ? 60 : (targetDpi <= 150 ? 75 : 88), jOut);
                    Bitmap small = BitmapFactory.decodeByteArray(jOut.toByteArray(), 0, jOut.size());
                    PdfDocument.Page pg = doc.startPage(new PdfDocument.PageInfo.Builder(595, 842, outPg++).create());
                    drawFit(pg.getCanvas(), small != null ? small : edited, new Rect(12, 12, 583, 830), 0);
                    doc.finishPage(pg);
                }
                String fn = "AmanPrint_" + targetDpi + "dpi_" + System.currentTimeMillis() + ".pdf";
                writePdfDocumentToDownloads(doc, fn);
                uiHandler.post(() -> Toast.makeText(this, "Saved in Downloads: " + fn, Toast.LENGTH_LONG).show());
            } catch (Exception e) {
                showFriendlyErrorSheet("PDF Save Failed", "PDF सेव नहीं हुई", explainFriendlyError(e, "Could not save the PDF. Check free storage and try again.", "PDF सेव नहीं हो पाई। फोन स्टोरेज जाँचकर फिर कोशिश करें।"), e, null);
            } finally { doc.close(); }
        });
    }

    private Uri writePdfDocumentToDownloads(PdfDocument doc, String name) throws Exception {
        if (Build.VERSION.SDK_INT >= 29) {
            ContentValues cv = new ContentValues();
            cv.put(MediaStore.Downloads.DISPLAY_NAME, name);
            cv.put(MediaStore.Downloads.MIME_TYPE, "application/pdf");
            cv.put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);
            Uri uri = getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, cv);
            if (uri == null) throw new Exception("Downloads write failed");
            try (OutputStream os = getContentResolver().openOutputStream(uri)) { doc.writeTo(os); }
            return uri;
        } else {
            File f = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), name);
            try (FileOutputStream fos = new FileOutputStream(f)) { doc.writeTo(fos); }
            return Uri.fromFile(f);
        }
    }

    private void openWatermarkDialog() {
        SheetBundle sb = createModernSheet(tr("Watermark & Page Numbers", "वॉटरमार्क और पेज नंबर"), tr("Stamp diagonal watermark, header & numbering", "पेज पर वॉटरमार्क, हेडर और पेज नंबर जोड़ें"), false);
        EditText wmEd = addModernInput(sb.body, tr("Diagonal Watermark", "वॉटरमार्क टेक्स्ट"), "e.g. COPY / CONFIDENTIAL", watermarkText, 0);
        EditText hfEd = addModernInput(sb.body, tr("Top Header Text (optional)", "ऊपर हेडर टेक्स्ट (वैकल्पिक)"), "e.g. BCA Practical Notes", headerFooterText, 0);

        CheckBox pnCb = new CheckBox(this);
        pnCb.setText(tr("Add Page Numbers (Page 1 / N)", "पेज नंबर जोड़ें (Page 1 / N)"));
        pnCb.setChecked(pageNumEnabled);
        pnCb.setTextColor(darkUi ? Color.WHITE : Color.parseColor("#0F172A"));
        pnCb.setButtonTintList(ColorStateList.valueOf(getAccentColors()[1]));
        pnCb.setPadding(dp(4), dp(8), 0, dp(4));
        sb.body.addView(pnCb);

        sb.footer.setVisibility(View.VISIBLE);
        Button clrBtn = cleanBtn(tr("Clear All", "हटाएँ"), "#FEE2E2", "#B91C1C", v -> {
            watermarkText = ""; headerFooterText = ""; pageNumEnabled = false; applyEditsToPreview(); sb.sheet.dismiss();
            showCoolToast(tr("Overlays cleared", "वॉटरमार्क हटा दिया गया"));
        });
        clrBtn.setLayoutParams(new LinearLayout.LayoutParams(0, dp(46), 0.7f));
        sb.footer.addView(clrBtn); gap(sb.footer, 8);
        sb.footer.addView(makeAccentCta(tr("Apply Overlays", "लागू करें"), v -> {
            watermarkText = wmEd.getText().toString().trim();
            headerFooterText = hfEd.getText().toString().trim();
            pageNumEnabled = pnCb.isChecked();
            applyEditsToPreview(); sb.sheet.dismiss();
            showCoolToast(tr("Document overlays updated!", "वॉटरमार्क अपडेट हो गया!"));
        }));
        sb.sheet.show();
    }

    private class SignaturePadView extends View {
        private final Path path = new Path();
        private final Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
        private boolean hasStroke = false;

        SignaturePadView(Context ctx) {
            super(ctx);
            paint.setColor(Color.parseColor("#0F172A"));
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(dp(2.6f));
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
            setBackground(bg(Color.WHITE, Color.parseColor("#94A3B8"), dp(1), 10));
        }

        void clearPad() { path.reset(); hasStroke = false; invalidate(); }
        boolean isDrawn() { return hasStroke; }

        Bitmap exportTransparentBitmap() {
            Bitmap b = Bitmap.createBitmap(Math.max(1, getWidth()), Math.max(1, getHeight()), Bitmap.Config.ARGB_8888);
            Canvas c = new Canvas(b);
            c.drawPath(path, paint);
            return b;
        }

        @Override protected void onDraw(Canvas canvas) {
            super.onDraw(canvas);
            canvas.drawPath(path, paint);
        }

        @Override public boolean onTouchEvent(MotionEvent e) {
            if (getParent() != null) getParent().requestDisallowInterceptTouchEvent(true);
            float x = e.getX(), y = e.getY();
            if (e.getAction() == MotionEvent.ACTION_DOWN) { path.moveTo(x, y); hasStroke = true; }
            else if (e.getAction() == MotionEvent.ACTION_MOVE) { path.lineTo(x, y); }
            invalidate();
            return true;
        }
    }

    private void openSignAndTextDialog() {
        if (rawBmp == null) { Toast.makeText(this, "Load a page or photo first!", Toast.LENGTH_SHORT).show(); return; }
        LinearLayout box = new LinearLayout(this); box.setOrientation(LinearLayout.VERTICAL); box.setPadding(dp(16), dp(12), dp(16), dp(8));

        box.addView(lbl("Draw Signature with Finger:"));
        SignaturePadView pad = new SignaturePadView(this);
        pad.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(140)));
        box.addView(pad);

        Button clrPad = cleanBtn("Clear Signature", "#FEE2E2", "#991B1B", v -> pad.clearPad());
        LinearLayout.LayoutParams cpLp = new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(34));
        cpLp.setMargins(0, dp(6), 0, dp(6)); clrPad.setLayoutParams(cpLp);
        box.addView(clrPad);

        box.addView(lbl("Add Text / Form Fill Note (optional):"));
        EditText txtEd = new EditText(this); txtEd.setHint("Type name, date, or form text...");
        txtEd.setTextColor(Color.parseColor("#0F172A")); box.addView(txtEd);

        box.addView(lbl("Stamp Position:"));
        Spinner posSp = spin(new String[]{"Bottom Right", "Bottom Left", "Bottom Center", "Center", "Top Center"});
        box.addView(posSp);

        new AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Light_Dialog_Alert)
                .setTitle("Sign / Add Text on Current Page").setView(box)
                .setPositiveButton("Apply to Page", (d, w) -> {
                    Bitmap copy = rawBmp.copy(Bitmap.Config.ARGB_8888, true);
                    Canvas c = new Canvas(copy);
                    int bw = copy.getWidth(), bh = copy.getHeight();
                    int pos = posSp.getSelectedItemPosition();
                    float cx = pos == 1 ? bw * 0.24f : (pos == 0 ? bw * 0.74f : bw * 0.50f);
                    float cy = pos == 4 ? bh * 0.14f : (pos == 3 ? bh * 0.50f : bh * 0.85f);

                    if (pad.isDrawn()) {
                        Bitmap sig = pad.exportTransparentBitmap();
                        int sw = (int) (bw * 0.34f);
                        int sh = Math.max(20, (int) (sw * ((float) sig.getHeight() / Math.max(1, sig.getWidth()))));
                        Rect dst = new Rect((int) (cx - sw / 2f), (int) (cy - sh / 2f), (int) (cx + sw / 2f), (int) (cy + sh / 2f));
                        c.drawBitmap(sig, null, dst, new Paint(Paint.FILTER_BITMAP_FLAG));
                    }
                    String tStr = txtEd.getText().toString().trim();
                    if (!tStr.isEmpty()) {
                        Paint tp = new Paint(Paint.ANTI_ALIAS_FLAG);
                        tp.setColor(Color.parseColor("#0F172A"));
                        tp.setTextSize(Math.max(24f, bw * 0.032f));
                        tp.setTypeface(Typeface.DEFAULT_BOLD);
                        tp.setTextAlign(Paint.Align.CENTER);
                        c.drawText(tStr, cx, cy + (pad.isDrawn() ? bh * 0.06f : 0f), tp);
                    }
                    rawBmp = copy;
                    previewBaseOf = null;
                    applyEditsToPreview();
                    Toast.makeText(this, "Stamped on page! Save or Print now.", Toast.LENGTH_SHORT).show();
                }).setNegativeButton("Cancel", null).show();
    }

    private void openFreeCropDialog() {
        if (rawBmp == null) { Toast.makeText(this, "Open a photo or page first!", Toast.LENGTH_SHORT).show(); return; }
        final Bitmap src = rawBmp;
        LinearLayout box = new LinearLayout(this); box.setOrientation(LinearLayout.VERTICAL); box.setPadding(dp(16), dp(12), dp(16), dp(8));
        ImageView cp = new ImageView(this);
        cp.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(160)));
        cp.setScaleType(ImageView.ScaleType.FIT_CENTER);
        box.addView(cp);

        final int[] vals = {0, 0, 100, 100};
        final Bitmap small = scaleDownForPreview(src, 700);
        Runnable upd = () -> {
            int w = small.getWidth(), h = small.getHeight();
            int l = (w * vals[0]) / 100, t = (h * vals[1]) / 100;
            int r = Math.max(l + 15, (w * vals[2]) / 100), b = Math.max(t + 15, (h * vals[3]) / 100);
            cp.setImageBitmap(Bitmap.createBitmap(small, l, t, Math.min(w - l, r - l), Math.min(h - t, b - t)));
        };
        upd.run();

        addEditorSlider(box, "Left %", 85, 0, v -> { vals[0] = v; upd.run(); });
        addEditorSlider(box, "Top %", 85, 0, v -> { vals[1] = v; upd.run(); });
        addEditorSlider(box, "Right %", 100, 100, v -> { vals[2] = v; upd.run(); });
        addEditorSlider(box, "Bottom %", 100, 100, v -> { vals[3] = v; upd.run(); });

        new AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Light_Dialog_Alert)
                .setTitle("Free Crop Image / Page").setView(box)
                .setPositiveButton("Crop", (d, w) -> {
                    int sw = src.getWidth(), sh = src.getHeight();
                    int l = (sw * vals[0]) / 100, t = (sh * vals[1]) / 100;
                    int r = Math.max(l + 20, (sw * vals[2]) / 100), b = Math.max(t + 20, (sh * vals[3]) / 100);
                    rawBmp = Bitmap.createBitmap(src, l, t, Math.min(sw - l, r - l), Math.min(sh - t, b - t));
                    previewBaseOf = null;
                    applyEditsToPreview();
                }).setNegativeButton("Cancel", null).show();
    }

    private void openPhotoKbCompressDialog() {
        if (rawBmp == null) { showCoolToast(tr("Open a photo first!", "पहले कोई फ़ोटो खोलें!")); return; }
        SheetBundle sb = createModernSheet(tr("Photo KB Shrink", "फ़ोटो KB कम करें"), tr("Save exact-size JPG directly in Gallery", "सटीक KB में JPG गैलरी में सेव करें"), false);
        sb.body.addView(makeModernOptionCard(tr("Under 20 KB", "20 KB से कम"), tr("Exam signature upload size", "परीक्षा साइन अपलोड के लिए"), 8, "#FEF3C7", "#B45309", v -> { sb.sheet.dismiss(); compressPhotoToTargetKb(20); }));
        sb.body.addView(makeModernOptionCard(tr("Under 50 KB", "50 KB से कम"), tr("SSC / Railway / Bank photo", "SSC / रेलवे / बैंक फ़ोटो"), 8, "#DCFCE7", "#15803D", v -> { sb.sheet.dismiss(); compressPhotoToTargetKb(50); }));
        sb.body.addView(makeModernOptionCard(tr("Under 100 KB", "100 KB से कम"), tr("ID card & college exam form", "ID कार्ड व कॉलेज फॉर्म"), 8, "#DBEAFE", "#1D4ED8", v -> { sb.sheet.dismiss(); compressPhotoToTargetKb(100); }));
        sb.body.addView(makeModernOptionCard(tr("Under 200 KB", "200 KB से कम"), tr("Crisp document photo JPG", "साफ़ डॉक्यूमेंट JPG"), 8, "#EDE9FE", "#6D28D9", v -> { sb.sheet.dismiss(); compressPhotoToTargetKb(200); }));
        sb.sheet.show();
    }

    private void compressPhotoToTargetKb(int targetKb) {
        Toast.makeText(this, "Compressing under " + targetKb + " KB...", Toast.LENGTH_SHORT).show();
        ioEx.execute(() -> {
            try {
                Bitmap cur = applyAllEdits(rawBmp);
                int maxBytes = targetKb * 1024;
                byte[] bestBytes = null;

                for (int scaleStep = 0; scaleStep < 5; scaleStep++) {
                    int lo = 15, hi = 95;
                    byte[] passBest = null;
                    while (lo <= hi) {
                        int mid = (lo + hi) / 2;
                        ByteArrayOutputStream baos = new ByteArrayOutputStream();
                        cur.compress(Bitmap.CompressFormat.JPEG, mid, baos);
                        byte[] arr = baos.toByteArray();
                        if (arr.length <= maxBytes) {
                            passBest = arr;
                            lo = mid + 1;
                        } else {
                            hi = mid - 1;
                        }
                    }
                    if (passBest != null) { bestBytes = passBest; break; }
                    cur = Bitmap.createScaledBitmap(cur, Math.max(120, (int) (cur.getWidth() * 0.72f)),
                            Math.max(120, (int) (cur.getHeight() * 0.72f)), true);
                }
                if (bestBytes == null) {
                    ByteArrayOutputStream baos = new ByteArrayOutputStream();
                    cur.compress(Bitmap.CompressFormat.JPEG, 25, baos);
                    bestBytes = baos.toByteArray();
                }

                String name = "AmanPrint_" + targetKb + "KB_" + System.currentTimeMillis() + ".jpg";
                ContentValues cv = new ContentValues();
                cv.put(MediaStore.Images.Media.DISPLAY_NAME, name);
                cv.put(MediaStore.Images.Media.MIME_TYPE, "image/jpeg");
                if (Build.VERSION.SDK_INT >= 29) cv.put(MediaStore.Images.Media.RELATIVE_PATH, "Pictures/AmanPrint");
                Uri uri = getContentResolver().insert(MediaStore.Images.Media.EXTERNAL_CONTENT_URI, cv);
                if (uri == null) throw new Exception("Gallery write error");
                try (OutputStream os = getContentResolver().openOutputStream(uri)) { os.write(bestBytes); }
                final int finalKb = Math.max(1, bestBytes.length / 1024);
                uiHandler.post(() -> Toast.makeText(this, "Saved (" + finalKb + " KB) in Pictures/AmanPrint/" + name, Toast.LENGTH_LONG).show());
            } catch (Exception e) {
                showFriendlyErrorSheet("Photo Compress Failed", "फ़ोटो छोटी नहीं हो पाई", explainFriendlyError(e, "Could not shrink this photo. Please try again.", "यह फ़ोटो कंप्रेस नहीं हो सकी। कृपया फिर कोशिश करें।"), e, null);
            }
        });
    }

    private void addPageToScanBatch(Bitmap bmp) {
        if (bmp == null) return;
        scanBatchPages.add(bmp);
        if (batchScanBtn != null) {
            batchScanBtn.setText("Scan (" + scanBatchPages.size() + ")");
            batchScanBtn.setVisibility(View.VISIBLE);
        }
    }

    private void openScanBatchDialog() {
        String[] opts = {
                "1. Scan Another Page (Printer Scanner)",
                "2. Scan Another Page (Phone Camera)",
                "3. Save All " + scanBatchPages.size() + " Scanned Pages as 1 PDF",
                "4. Clear Scan Batch"
        };
        new AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Light_Dialog_Alert)
                .setTitle("Multi-Page Document Scan (" + scanBatchPages.size() + " pages)")
                .setItems(opts, (d, w) -> {
                    if (w == 0) openPrinterScannerDialog();
                    else if (w == 1) launchCamera();
                    else if (w == 2) saveScanBatchAsPdf();
                    else {
                        scanBatchPages.clear();
                        if (batchScanBtn != null) batchScanBtn.setVisibility(View.GONE);
                        Toast.makeText(this, "Scan batch cleared", Toast.LENGTH_SHORT).show();
                    }
                }).show();
    }

    private void saveScanBatchAsPdf() {
        if (scanBatchPages.isEmpty()) { Toast.makeText(this, "No scanned pages in batch yet!", Toast.LENGTH_SHORT).show(); return; }
        final List<Bitmap> copyList = new ArrayList<>(scanBatchPages);
        ioEx.execute(() -> {
            PdfDocument doc = new PdfDocument();
            try {
                for (int i = 0; i < copyList.size(); i++) {
                    PdfDocument.Page pg = doc.startPage(new PdfDocument.PageInfo.Builder(595, 842, i + 1).create());
                    drawFit(pg.getCanvas(), applyAllEdits(copyList.get(i)), new Rect(14, 14, 581, 828), 0);
                    doc.finishPage(pg);
                }
                String name = "AmanPrint_Scan_" + System.currentTimeMillis() + ".pdf";
                Uri savedUri = writePdfDocumentToDownloads(doc, name);
                uiHandler.post(() -> {
                    Toast.makeText(this, "Multi-page Scan PDF saved: " + name, Toast.LENGTH_LONG).show();
                    if (savedUri != null) loadUri(savedUri);
                });
            } catch (Exception e) {
                showFriendlyErrorSheet("Scan PDF Failed", "स्कैन PDF सेव नहीं हुई", explainFriendlyError(e, "Could not save the scanned PDF. Check phone storage space.", "स्कैन PDF सेव नहीं हो सकी। फोन स्टोरेज जाँचें।"), e, this::saveScanBatchAsPdf);
            } finally { doc.close(); }
        });
    }


    // =========================================================================
    // V2.0 PRO MODULES: PASSWORD PDF, AI BG CUTOUT, AI OCR, WEB PRINT, QR, UPDATER
    // =========================================================================

    private void promptPdfPasswordAndUnlock(Uri lockedUri) {
        LinearLayout box = new LinearLayout(this); box.setOrientation(LinearLayout.VERTICAL); box.setPadding(dp(18), dp(14), dp(18), dp(8));
        TextView hint = new TextView(this);
        hint.setText(tr("This PDF is password-protected. Enter password to open & unlock:", "यह PDF पासवर्ड से सुरक्षित है। खोलने और अनलॉक करने के लिए पासवर्ड लिखें:"));
        hint.setTextColor(Color.parseColor("#0F172A")); hint.setTextSize(13);
        box.addView(hint);

        EditText pwEd = new EditText(this);
        pwEd.setHint("PDF Password");
        pwEd.setSingleLine(true); pwEd.setTextColor(Color.parseColor("#0F172A"));
        pwEd.setInputType(android.text.InputType.TYPE_CLASS_TEXT | android.text.InputType.TYPE_TEXT_VARIATION_PASSWORD);
        box.addView(pwEd);

        CheckBox saveUnlockedCb = new CheckBox(this);
        saveUnlockedCb.setText("Also save unlocked PDF in Downloads");
        saveUnlockedCb.setChecked(true);
        saveUnlockedCb.setTextColor(Color.parseColor("#0F172A"));
        box.addView(saveUnlockedCb);

        AlertDialog dlg = new AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Light_Dialog_Alert)
                .setTitle("Unlock Password PDF").setView(box)
                .setPositiveButton("Unlock & Open", (d, w) -> {
                    String pass = pwEd.getText().toString();
                    boolean saveDl = saveUnlockedCb.isChecked();
                    unlockPasswordPdf(lockedUri, pass, saveDl);
                })
                .setNegativeButton("Cancel", null).create();
        dlg.show();
        enableDialogKeyboard(dlg);
    }

    private void unlockPasswordPdf(Uri lockedUri, String password, boolean saveCopyInDownloads) {
        Toast.makeText(this, "Unlocking PDF...", Toast.LENGTH_SHORT).show();
        ioEx.execute(() -> {
            PDDocument pdDoc = null;
            try {
                try (InputStream is = getContentResolver().openInputStream(lockedUri)) {
                    if (is == null) throw new Exception("Cannot open PDF file");
                    pdDoc = PDDocument.load(is, password);
                }
                pdDoc.setAllSecurityToBeRemoved(true);
                File dir = new File(getCacheDir(), "camera");
                dir.mkdirs();
                File outFile = new File(dir, "unlocked_" + System.currentTimeMillis() + ".pdf");
                pdDoc.save(outFile);
                pdDoc.close(); pdDoc = null;

                if (unlockedPdfFile != null && unlockedPdfFile.exists()) unlockedPdfFile.delete();
                unlockedPdfFile = outFile;

                String savedName = null;
                if (saveCopyInDownloads) {
                    savedName = "AmanPrint_Unlocked_" + System.currentTimeMillis() + ".pdf";
                    saveFileBytesToDownloads(outFile, savedName, "application/pdf");
                }
                final Uri localUri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", outFile);
                final String msg = savedName != null ? ("PDF unlocked & saved: " + savedName) : "PDF unlocked & opened!";
                uiHandler.post(() -> {
                    Toast.makeText(this, msg, Toast.LENGTH_LONG).show();
                    loadUri(localUri);
                });
            } catch (InvalidPasswordException ipe) {
                uiHandler.post(() -> {
                    Toast.makeText(this, "Wrong password! Try again.", Toast.LENGTH_LONG).show();
                    promptPdfPasswordAndUnlock(lockedUri);
                });
            } catch (Exception e) {
                showFriendlyErrorSheet("PDF Unlock Failed", "PDF अनलॉक नहीं हुई", explainFriendlyError(e, "Could not unlock this PDF. Please check the password and try again.", "यह PDF अनलॉक नहीं हो सकी। कृपया पासवर्ड जाँचकर दोबारा कोशिश करें।"), e, null);
            } finally {
                try { if (pdDoc != null) pdDoc.close(); } catch (Exception ignored) {}
            }
        });
    }

    private void saveFileBytesToDownloads(File srcFile, String name, String mime) throws Exception {
        if (Build.VERSION.SDK_INT >= 29) {
            ContentValues cv = new ContentValues();
            cv.put(MediaStore.Downloads.DISPLAY_NAME, name);
            cv.put(MediaStore.Downloads.MIME_TYPE, mime);
            cv.put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);
            Uri uri = getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, cv);
            if (uri == null) throw new Exception("Downloads write failed");
            try (InputStream is = new FileInputStream(srcFile); OutputStream os = getContentResolver().openOutputStream(uri)) {
                byte[] buf = new byte[8192]; int r;
                while ((r = is.read(buf)) != -1) os.write(buf, 0, r);
            }
        } else {
            File dst = new File(Environment.getExternalStoragePublicDirectory(Environment.DIRECTORY_DOWNLOADS), name);
            try (InputStream is = new FileInputStream(srcFile); OutputStream os = new FileOutputStream(dst)) {
                byte[] buf = new byte[8192]; int r;
                while ((r = is.read(buf)) != -1) os.write(buf, 0, r);
            }
        }
    }

    // AI Background Cutout using ML Kit Selfie Segmentation (Modern Material 3 Bottom Sheet!)
    private void openAiBackgroundCutoutDialog() {
        if (rawBmp == null) { showCoolToast(tr("Open a portrait or passport photo first!", "पहले कोई पोर्ट्रेट या पासपोर्ट फ़ोटो खोलें!")); return; }
        SheetBundle sb = createModernSheet(tr("AI Background Cutout", "AI बैकग्राउंड बदलें"), tr("Offline ML Kit studio cutout with smooth edges", "ऑफ़लाइन ML Kit स्टूडियो कटआउट"), false);
        sb.body.addView(makeModernOptionCard(tr("Studio White", "स्टूडियो सफ़ेद"), tr("Clean pure white passport backdrop", "बिल्कुल साफ़ सफ़ेद बैकग्राउंड"), 3, "#F1F5F9", "#334155", v -> { sb.sheet.dismiss(); runMlKitBackgroundCutout(Color.WHITE); }));
        sb.body.addView(makeModernOptionCard(tr("Passport Sky Blue", "हल्का नीला (पासपोर्ट)"), tr("Standard Indian passport light blue", "पासपोर्ट के लिए हल्का नीला"), 3, "#D6EAFF", "#0369A1", v -> { sb.sheet.dismiss(); runMlKitBackgroundCutout(Color.parseColor("#D6EAFF")); }));
        sb.body.addView(makeModernOptionCard(tr("Official Deep Blue", "गहरा नीला"), tr("ID card & visa studio blue", "ID कार्ड व वीज़ा के लिए"), 3, "#DBEAFE", "#1D4ED8", v -> { sb.sheet.dismiss(); runMlKitBackgroundCutout(Color.parseColor("#2563EB")); }));
        sb.body.addView(makeModernOptionCard(tr("Passport Red", "लाल बैकग्राउंड"), tr("Vibrant studio crimson backdrop", "स्टूडियो लाल बैकग्राउंड"), 3, "#FEE2E2", "#DC2626", v -> { sb.sheet.dismiss(); runMlKitBackgroundCutout(Color.parseColor("#DC2626")); }));
        sb.body.addView(makeModernOptionCard(tr("Soft Studio Gray", "हल्का ग्रे"), tr("Subtle professional headshot gray", "प्रोफ़ेशनल ग्रे बैकग्राउंड"), 3, "#E2E8F0", "#475569", v -> { sb.sheet.dismiss(); runMlKitBackgroundCutout(Color.parseColor("#E2E8F0")); }));
        sb.sheet.show();
    }

    private void runMlKitBackgroundCutout(int targetBgColor) {
        final Bitmap src = rawBmp;
        if (src == null) return;
        showCoolToast(tr("AI smoothing person cutout...", "AI से स्मूथ बैकग्राउंड कटआउट हो रहा है..."));

        SelfieSegmenterOptions opts = new SelfieSegmenterOptions.Builder()
                .setDetectorMode(SelfieSegmenterOptions.SINGLE_IMAGE_MODE)
                .enableRawSizeMask()
                .build();
        final Segmenter segmenter = Segmentation.getClient(opts);
        InputImage image = InputImage.fromBitmap(src, 0);

        segmenter.process(image)
                .addOnSuccessListener(mask -> ioEx.execute(() -> {
                    try {
                        int w = src.getWidth(), h = src.getHeight();
                        int mw = mask.getWidth(), mh = mask.getHeight();
                        if (mw <= 0 || mh <= 0) throw new Exception("Empty segmentation mask");
                        ByteBuffer buf = mask.getBuffer();
                        buf.rewind();
                        float[] rawMask = new float[mw * mh];
                        int nFloats = Math.min(rawMask.length, buf.remaining() / 4);
                        for (int i = 0; i < nFloats; i++) rawMask[i] = buf.getFloat();

                        // 3x3 Gaussian blur on compact raw mask (256x256) to eliminate staircase/jagged edges
                        float[] smoothMask = new float[mw * mh];
                        for (int my = 0; my < mh; my++) {
                            int y0 = Math.max(0, my - 1), y2 = Math.min(mh - 1, my + 1);
                            int r0 = y0 * mw, r1 = my * mw, r2 = y2 * mw;
                            for (int mx = 0; mx < mw; mx++) {
                                int x0 = Math.max(0, mx - 1), x2 = Math.min(mw - 1, mx + 1);
                                float sum = rawMask[r0 + x0] + 2f * rawMask[r0 + mx] + rawMask[r0 + x2]
                                        + 2f * rawMask[r1 + x0] + 4f * rawMask[r1 + mx] + 2f * rawMask[r1 + x2]
                                        + rawMask[r2 + x0] + 2f * rawMask[r2 + mx] + rawMask[r2 + x2];
                                smoothMask[r1 + mx] = sum * 0.0625f;
                            }
                        }

                        int[] pixels = new int[w * h];
                        src.getPixels(pixels, 0, w, 0, 0, w, h);
                        int bgR = (targetBgColor >> 16) & 0xFF;
                        int bgG = (targetBgColor >> 8) & 0xFF;
                        int bgB = targetBgColor & 0xFF;

                        // Bilinear upsampling + smoothstep feathering for silky hair & shoulder edges
                        float scaleX = (float) mw / Math.max(1, w);
                        float scaleY = (float) mh / Math.max(1, h);
                        for (int y = 0; y < h; y++) {
                            float fy = Math.max(0f, Math.min(mh - 1.001f, (y + 0.5f) * scaleY - 0.5f));
                            int iy0 = (int) fy;
                            int iy1 = Math.min(mh - 1, iy0 + 1);
                            float dy = fy - iy0;
                            float invDy = 1f - dy;
                            int rowOff = y * w;
                            int mRow0 = iy0 * mw;
                            int mRow1 = iy1 * mw;

                            for (int x = 0; x < w; x++) {
                                float fx = Math.max(0f, Math.min(mw - 1.001f, (x + 0.5f) * scaleX - 0.5f));
                                int ix0 = (int) fx;
                                int ix1 = Math.min(mw - 1, ix0 + 1);
                                float dx = fx - ix0;
                                float c00 = smoothMask[mRow0 + ix0];
                                float c10 = smoothMask[mRow0 + ix1];
                                float c01 = smoothMask[mRow1 + ix0];
                                float c11 = smoothMask[mRow1 + ix1];
                                float top = c00 + (c10 - c00) * dx;
                                float bot = c01 + (c11 - c01) * dx;
                                float c = top * invDy + bot * dy;

                                float t = Math.max(0f, Math.min(1f, (c - 0.28f) / 0.48f));
                                float alpha = t * t * (3f - 2f * t); // Cubic smoothstep
                                if (alpha < 0.996f) {
                                    int px = pixels[rowOff + x];
                                    int r = (px >> 16) & 0xFF, g = (px >> 8) & 0xFF, b = px & 0xFF;
                                    int nr = Math.round(r * alpha + bgR * (1f - alpha));
                                    int ng = Math.round(g * alpha + bgG * (1f - alpha));
                                    int nb = Math.round(b * alpha + bgB * (1f - alpha));
                                    pixels[rowOff + x] = Color.rgb(nr, ng, nb);
                                }
                            }
                        }
                        Bitmap result = Bitmap.createBitmap(w, h, Bitmap.Config.ARGB_8888);
                        result.setPixels(pixels, 0, w, 0, 0, w, h);
                        uiHandler.post(() -> {
                            rawBmp = result;
                            previewBaseOf = null;
                            bgCleanMode = 0;
                            refreshBgBtnsUi();
                            applyEditsToPreview();
                            showCoolToast(tr("Smooth AI Background applied!", "स्मूथ AI बैकग्राउंड लग गया!"));
                        });
                    } catch (Throwable e) {
                        if (e instanceof OutOfMemoryError) System.gc();
                        showFriendlyErrorSheet("AI Cutout Issue", "AI बैकग्राउंड कटआउट नहीं हुआ", explainFriendlyError(e, "Could not cut out the background on this photo. Try a clearer portrait photo.", "इस फ़ोटो का बैकग्राउंड कट नहीं हो सका। कृपया साफ़ पोर्ट्रेट फ़ोटो चुनें।"), e, () -> runMlKitBackgroundCutout(targetBgColor));
                    } finally {
                        try { segmenter.close(); } catch (Exception ignored) {}
                    }
                }))
                .addOnFailureListener(e -> {
                    try { segmenter.close(); } catch (Exception ignored) {}
                    showFriendlyErrorSheet("AI Cutout Unavailable", "AI कटआउट नहीं चल पाया", explainFriendlyError(e, "AI model could not process this photo right now. Please try again.", "AI मॉडल अभी यह फ़ोटो प्रोसेस नहीं कर पाया। कृपया फिर कोशिश करें।"), e, () -> runMlKitBackgroundCutout(targetBgColor));
                });
    }

    // AI OCR Text Scanner (Hindi Devanagari + English — Modern Bottom Sheet)
    private void openAiOcrDialog() {
        if (rawBmp == null) { showCoolToast(tr("Open or scan a document/photo first!", "पहले कोई डॉक्यूमेंट या फ़ोटो खोलें!")); return; }
        SheetBundle sb = createModernSheet(tr("AI OCR Text Scanner", "AI टेक्स्ट स्कैनर"), tr("Extract copyable text from this page offline", "पेज से टेक्स्ट निकालें और कॉपी करें"), false);
        sb.body.addView(makeModernOptionCard(tr("English & Numbers", "इंग्लिश और नंबर"), tr("Fast Latin script recognition", "तेज़ इंग्लिश टेक्स्ट पहचान"), 1, "#DBEAFE", "#1D4ED8", v -> { sb.sheet.dismiss(); runMlKitOcr(false); }));
        sb.body.addView(makeModernOptionCard(tr("Hindi + English (Devanagari)", "हिंदी + इंग्लिश (देवनागरी)"), tr("Reads Hindi books, notes & notices", "हिंदी किताबें, नोट्स व नोटिस पढ़ें"), 1, "#FFEDD5", "#C2410C", v -> { sb.sheet.dismiss(); runMlKitOcr(true); }));
        sb.sheet.show();
    }

    private void runMlKitOcr(boolean hindiMode) {
        final Bitmap src = applyAllEdits(rawBmp);
        if (src == null) return;
        Toast.makeText(this, "Reading text with AI...", Toast.LENGTH_SHORT).show();
        final TextRecognizer rec = hindiMode
                ? TextRecognition.getClient(new DevanagariTextRecognizerOptions.Builder().build())
                : TextRecognition.getClient(TextRecognizerOptions.DEFAULT_OPTIONS);
        rec.process(InputImage.fromBitmap(src, 0))
                .addOnSuccessListener(visionText -> {
                    try { rec.close(); } catch (Exception ignored) {}
                    String text = visionText.getText() == null ? "" : visionText.getText().trim();
                    if (text.isEmpty()) {
                        Toast.makeText(this, "No readable text found on this page.", Toast.LENGTH_LONG).show();
                        return;
                    }
                    showOcrResultDialog(text);
                })
                .addOnFailureListener(e -> {
                    try { rec.close(); } catch (Exception ignored) {}
                    showFriendlyErrorSheet("Text Scan Failed", "टेक्स्ट स्कैन नहीं हुआ", explainFriendlyError(e, "Could not read text from this page. Make sure the photo is sharp and well-lit.", "इस पेज का टेक्स्ट पढ़ा नहीं जा सका। साफ़ और रोशनी वाली फ़ोटो से फिर कोशिश करें।"), e, () -> runMlKitOcr(hindiMode));
                });
    }

    private void showOcrResultDialog(String extractedText) {
        LinearLayout box = new LinearLayout(this); box.setOrientation(LinearLayout.VERTICAL); box.setPadding(dp(14), dp(10), dp(14), dp(8));
        EditText ed = new EditText(this);
        ed.setText(extractedText);
        ed.setTextSize(13); ed.setTextColor(Color.parseColor("#0F172A"));
        ed.setGravity(Gravity.TOP | Gravity.START);
        ed.setBackground(bg(Color.parseColor("#F8FAFC"), Color.parseColor("#CBD5E1"), dp(1), 10));
        ed.setPadding(dp(10), dp(10), dp(10), dp(10));
        ed.setMinLines(8); ed.setMaxLines(14);
        box.addView(ed);

        AlertDialog dlg = new AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Light_Dialog_Alert)
                .setTitle("Extracted Text (Editable)")
                .setView(box)
                .setPositiveButton("Copy Text", (d, w) -> {
                    ClipboardManager cm = (ClipboardManager) getSystemService(Context.CLIPBOARD_SERVICE);
                    if (cm != null) cm.setPrimaryClip(ClipData.newPlainText("AmanPrint OCR", ed.getText().toString()));
                    Toast.makeText(this, "Copied to clipboard!", Toast.LENGTH_SHORT).show();
                })
                .setNeutralButton("Make A4 Print Page", (d, w) -> {
                    Bitmap page = renderTextToA4Bitmap(ed.getText().toString());
                    closePdf(); totalPages = 1; rawBmp = page; previewBaseOf = null; resetEditsOnly(); applyEditsToPreview();
                    updateLoadedUiState("Clean Typed Text Page Ready — Tap PRINT NOW");
                })
                .setNegativeButton("Share", (d, w) -> {
                    Intent sh = new Intent(Intent.ACTION_SEND);
                    sh.setType("text/plain");
                    sh.putExtra(Intent.EXTRA_TEXT, ed.getText().toString());
                    startActivity(Intent.createChooser(sh, "Share OCR Text"));
                }).create();
        dlg.show();
        enableDialogKeyboard(dlg);
    }

    private Bitmap renderTextToA4Bitmap(String text) {
        Bitmap bmp = Bitmap.createBitmap(2480, 3508, Bitmap.Config.ARGB_8888);
        Canvas c = new Canvas(bmp); c.drawColor(Color.WHITE);
        Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);
        p.setColor(Color.parseColor("#0F172A"));
        p.setTextSize(50f);
        float margin = 170f, maxW = 2480f - margin * 2f, y = 210f, lineH = 72f;
        for (String para : text.split("\\n")) {
            if (para.trim().isEmpty()) { y += lineH * 0.6f; continue; }
            StringBuilder line = new StringBuilder();
            for (String word : para.split("\\s+")) {
                String test = line.length() == 0 ? word : (line + " " + word);
                if (p.measureText(test) > maxW && line.length() > 0) {
                    c.drawText(line.toString(), margin, y, p);
                    y += lineH;
                    line = new StringBuilder(word);
                    if (y > 3340f) break;
                } else {
                    line = new StringBuilder(test);
                }
            }
            if (line.length() > 0 && y <= 3340f) {
                c.drawText(line.toString(), margin, y, p);
                y += lineH;
            }
            if (y > 3340f) break;
        }
        return bmp;
    }

    // Web Page Print & Direct URL PDF/Image Downloader (Uses 5G/Internet while Wi-Fi Direct stays connected!)
    private void openWebAndUrlPrintDialog() {
        String[] opts = {
                "1. Open Web Browser & Print Any Webpage / Admit Card",
                "2. Download & Print Direct PDF / Photo URL"
        };
        new AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Light_Dialog_Alert)
                .setTitle("Web & Internet Print")
                .setItems(opts, (d, w) -> {
                    if (w == 0) openInAppWebBrowserPrint("https://www.google.com");
                    else openDirectUrlDownloadDialog();
                }).show();
    }

    private void openInAppWebBrowserPrint(String startUrl) {
        if (!hasActiveInternet()) { showOfflineInternetNotice("Web & Admit Card Browser"); return; }
        bindToInternetNetwork();
        LinearLayout box = new LinearLayout(this); box.setOrientation(LinearLayout.VERTICAL); box.setPadding(dp(10), dp(10), dp(10), dp(8));

        LinearLayout navBar = new LinearLayout(this); navBar.setGravity(Gravity.CENTER_VERTICAL); navBar.setPadding(0, 0, 0, dp(6));
        EditText urlEd = new EditText(this);
        urlEd.setText(startUrl); urlEd.setHint("Enter URL or search...");
        urlEd.setSingleLine(true); urlEd.setTextSize(13); urlEd.setTextColor(Color.parseColor("#0F172A"));
        urlEd.setBackground(bg(Color.parseColor("#F8FAFC"), Color.parseColor("#CBD5E1"), dp(1), 8));
        urlEd.setPadding(dp(10), dp(6), dp(10), dp(6));
        urlEd.setLayoutParams(new LinearLayout.LayoutParams(0, dp(38), 1f));
        navBar.addView(urlEd); gap(navBar, 6);

        WebView wv = new WebView(this);
        wv.setFocusable(true); wv.setFocusableInTouchMode(true);
        WebSettings ws = wv.getSettings();
        ws.setJavaScriptEnabled(true); ws.setDomStorageEnabled(true);
        ws.setLoadWithOverviewMode(true); ws.setUseWideViewPort(true);
        ws.setBuiltInZoomControls(true); ws.setDisplayZoomControls(false);
        wv.setWebViewClient(new WebViewClient() {
            @Override public void onPageFinished(WebView view, String url) {
                if (url != null) urlEd.setText(url);
            }
        });

        Button goBtn = cleanBtn("Go", "#0F5A9C", "#FFFFFF", v -> {
            String q = urlEd.getText().toString().trim();
            if (q.isEmpty()) return;
            if (!q.startsWith("http://") && !q.startsWith("https://")) {
                q = q.contains(".") && !q.contains(" ") ? ("https://" + q) : ("https://www.google.com/search?q=" + Uri.encode(q));
            }
            wv.loadUrl(q);
        });
        goBtn.setLayoutParams(new LinearLayout.LayoutParams(dp(56), dp(38)));
        navBar.addView(goBtn);
        box.addView(navBar);

        LinearLayout ctrlRow = new LinearLayout(this); ctrlRow.setPadding(0, 0, 0, dp(6));
        ctrlRow.addView(cleanBtn("◀ Back", "#F1F5F9", "#0F172A", v -> { if (wv.canGoBack()) wv.goBack(); }));
        gap(ctrlRow, 6);
        ctrlRow.addView(cleanBtn("Reload", "#F1F5F9", "#0F172A", v -> wv.reload()));
        gap(ctrlRow, 6);
        final AlertDialog[] dlgRef = new AlertDialog[1];
        ctrlRow.addView(cleanBtn("Capture & Print", "#DCFCE7", "#166534", v -> {
            try {
                int w = Math.max(1, wv.getWidth());
                int origH = Math.max(1, wv.getHeight());
                int origScrollX = wv.getScrollX(), origScrollY = wv.getScrollY();
                int contentH = Math.round(wv.getContentHeight() * wv.getScale());
                int fullH = Math.max(origH, Math.min(8000, contentH > 0 ? contentH : origH));
                wv.scrollTo(0, 0);
                wv.measure(View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY),
                        View.MeasureSpec.makeMeasureSpec(fullH, View.MeasureSpec.EXACTLY));
                wv.layout(0, 0, w, fullH);
                Bitmap shot = Bitmap.createBitmap(w, fullH, Bitmap.Config.ARGB_8888);
                Canvas canvas = new Canvas(shot);
                canvas.drawColor(Color.WHITE);
                wv.draw(canvas);
                wv.measure(View.MeasureSpec.makeMeasureSpec(w, View.MeasureSpec.EXACTLY),
                        View.MeasureSpec.makeMeasureSpec(origH, View.MeasureSpec.EXACTLY));
                wv.layout(0, 0, w, origH);
                wv.scrollTo(origScrollX, origScrollY);
                closePdf(); totalPages = 1; rawBmp = shot; previewBaseOf = null; resetEditsOnly(); applyEditsToPreview();
                updateLoadedUiState("Webpage Captured — Tap PRINT NOW or Save PDF");
                if (dlgRef[0] != null) dlgRef[0].dismiss();
            } catch (Throwable e) {
                if (e instanceof OutOfMemoryError) System.gc();
                showFriendlyErrorSheet("Web Capture Failed", "वेब पेज कैप्चर नहीं हुआ", explainFriendlyError(e, "Could not capture this webpage. Wait for it to finish loading and try again.", "यह वेब पेज कैप्चर नहीं हो सका। पेज पूरा लोड होने के बाद फिर कोशिश करें।"), e, null);
            }
        }));
        box.addView(ctrlRow);

        wv.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT, dp(400)));
        wv.loadUrl(startUrl);
        box.addView(wv);

        dlgRef[0] = new AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Light_Dialog_Alert)
                .setTitle("Web Print Browser").setView(box).setPositiveButton("Close", null).create();
        dlgRef[0].setOnDismissListener(d -> {
            destroyWebViewSafely(wv);
            bindToWifiNetwork(false);
        });
        dlgRef[0].show();
        enableDialogKeyboard(dlgRef[0]);
    }

    private void openDirectUrlDownloadDialog() {
        if (!hasActiveInternet()) { showOfflineInternetNotice("URL Download"); return; }
        SheetBundle sb = createModernSheet(tr("Download & Print URL", "लिंक से डाउनलोड व प्रिंट"), tr("Paste any direct PDF or photo link", "सीधा PDF या फ़ोटो लिंक पेस्ट करें"), false);
        EditText ed = addModernInput(sb.body, tr("Document URL", "डॉक्यूमेंट लिंक"), "https://example.com/file.pdf", "", android.text.InputType.TYPE_TEXT_VARIATION_URI);
        sb.footer.setVisibility(View.VISIBLE);
        sb.footer.addView(makeAccentCta(tr("Download & Load", "डाउनलोड करें"), v -> {
            String u = ed.getText().toString().trim();
            if (u.isEmpty()) { showCoolToast(tr("Paste a valid URL", "सही लिंक लिखें")); return; }
            if (!u.startsWith("http://") && !u.startsWith("https://")) u = "https://" + u;
            sb.sheet.dismiss();
            downloadAndLoadRemoteUrl(u);
        }));
        sb.sheet.show();
    }

    private void downloadAndLoadRemoteUrl(String urlStr) {
        Toast.makeText(this, "Downloading file...", Toast.LENGTH_SHORT).show();
        ioEx.execute(() -> {
            try {
                HttpURLConnection c = openInternetHttp(urlStr, "GET", 8000, 25000);
                int code = c.getResponseCode();
                if (code < 200 || code >= 300) throw new Exception("HTTP " + code);
                String ct = c.getContentType();
                boolean isPdf = (ct != null && ct.toLowerCase(Locale.US).contains("pdf")) || urlStr.toLowerCase(Locale.US).contains(".pdf");
                File dir = new File(getCacheDir(), "camera"); dir.mkdirs();
                File out = new File(dir, "web_" + System.currentTimeMillis() + (isPdf ? ".pdf" : ".jpg"));
                try (InputStream is = c.getInputStream(); FileOutputStream fos = new FileOutputStream(out)) {
                    byte[] buf = new byte[8192]; int r;
                    while ((r = is.read(buf)) != -1) fos.write(buf, 0, r);
                }
                Uri localUri = FileProvider.getUriForFile(this, getPackageName() + ".fileprovider", out);
                uiHandler.post(() -> {
                    loadUri(localUri);
                    Toast.makeText(this, "Downloaded & ready to print!", Toast.LENGTH_SHORT).show();
                });
            } catch (Exception e) {
                showFriendlyErrorSheet("Download Failed", "डाउनलोड नहीं हुआ", explainFriendlyError(e, "Could not download this link. Check your internet connection and verify the URL.", "यह लिंक डाउनलोड नहीं हो सका। इंटरनेट कनेक्शन और लिंक जाँचें।"), e, null);
            }
        });
    }

    // Printable QR Studio (UPI Payment Poster, Wi-Fi Share Card, Website/Text QR) + Presets Hub
    private void openQrAndPresetsHub() {
        String[] opts = {
                "1. Saved Print Presets & History (Reprint)",
                "2. Printable UPI Payment QR Poster",
                "3. Printable Wi-Fi Share QR Card",
                "4. Custom Website / Text QR Poster"
        };
        new AlertDialog.Builder(this, android.R.style.Theme_DeviceDefault_Light_Dialog_Alert)
                .setTitle("QR Studio & Presets")
                .setItems(opts, (d, w) -> {
                    if (w == 0) openPresetsAndHistoryDialog();
                    else if (w == 1) openUpiQrDialog();
                    else if (w == 2) openWifiQrDialog();
                    else openCustomQrDialog();
                }).show();
    }

    private Bitmap generateQrBitmap(String content, int sizePx) throws Exception {
        Map<EncodeHintType, Object> hints = new EnumMap<>(EncodeHintType.class);
        hints.put(EncodeHintType.MARGIN, 1);
        hints.put(EncodeHintType.CHARACTER_SET, "UTF-8");
        BitMatrix matrix = new MultiFormatWriter().encode(content, BarcodeFormat.QR_CODE, sizePx, sizePx, hints);
        int[] pixels = new int[sizePx * sizePx];
        for (int y = 0; y < sizePx; y++) {
            int off = y * sizePx;
            for (int x = 0; x < sizePx; x++) {
                pixels[off + x] = matrix.get(x, y) ? Color.BLACK : Color.WHITE;
            }
        }
        Bitmap bmp = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888);
        bmp.setPixels(pixels, 0, sizePx, 0, 0, sizePx, sizePx);
        return bmp;
    }

    private void buildPrintableQrPoster(String qrPayload, String headerTitle, String mainLabel, String subLabel, int accentColor) {
        try {
            Bitmap poster = Bitmap.createBitmap(2480, 3508, Bitmap.Config.ARGB_8888);
            Canvas c = new Canvas(poster); c.drawColor(Color.WHITE);
            Paint p = new Paint(Paint.ANTI_ALIAS_FLAG);

            // Header banner
            p.setColor(accentColor);
            c.drawRoundRect(160, 180, 2320, 560, 60, 60, p);
            p.setColor(Color.WHITE); p.setTextSize(105f); p.setTypeface(Typeface.DEFAULT_BOLD); p.setTextAlign(Paint.Align.CENTER);
            c.drawText(headerTitle, 1240, 410, p);

            // QR Card Frame
            p.setStyle(Paint.Style.STROKE); p.setColor(Color.parseColor("#CBD5E1")); p.setStrokeWidth(10f);
            c.drawRoundRect(280, 680, 2200, 2600, 60, 60, p);
            Bitmap qr = generateQrBitmap(qrPayload, 1680);
            c.drawBitmap(qr, 400, 800, null);

            // Footer labels
            p.setStyle(Paint.Style.FILL); p.setColor(Color.parseColor("#0F172A")); p.setTextSize(86f);
            c.drawText(mainLabel, 1240, 2820, p);
            p.setColor(Color.parseColor("#475569")); p.setTextSize(56f); p.setTypeface(Typeface.DEFAULT);
            c.drawText(subLabel, 1240, 2940, p);
            p.setColor(Color.parseColor("#94A3B8")); p.setTextSize(42f);
            c.drawText("Created with Aman Print", 1240, 3260, p);

            closePdf(); totalPages = 1; rawBmp = poster; previewBaseOf = null; resetEditsOnly(); setColor(0); sizeSp.setSelection(0);
            applyEditsToPreview();
            updateLoadedUiState(headerTitle + " QR Poster Ready — Tap PRINT NOW");
        } catch (Exception e) {
            showFriendlyErrorSheet("QR Poster Error", "QR पोस्टर नहीं बना", explainFriendlyError(e, "Could not generate the QR poster. Check the entered text and try again.", "QR पोस्टर नहीं बन सका। लिखा गया टेक्स्ट जाँचकर फिर कोशिश करें।"), e, null);
        }
    }

    private void openUpiQrDialog() {
        SheetBundle sb = createModernSheet(tr("UPI Payment QR Poster", "UPI पेमेंट QR पोस्टर"), tr("Generates a crisp 300 DPI A4 Scan & Pay poster", "दुकान या घर के लिए 300 DPI पेमेंट QR पोस्टर"), false);
        EditText nameEd = addModernInput(sb.body, tr("Shop / Your Name", "दुकान / आपका नाम"), "e.g. Abhishek Store", "", 0);
        EditText upiEd = addModernInput(sb.body, tr("UPI ID", "UPI आईडी"), "e.g. name@okaxis", "", 0);
        EditText amtEd = addModernInput(sb.body, tr("Fixed Amount in ₹ (Optional)", "फिक्स राशि ₹ में (वैकल्पिक)"), "e.g. 100", "",
                android.text.InputType.TYPE_CLASS_NUMBER | android.text.InputType.TYPE_NUMBER_FLAG_DECIMAL);

        sb.footer.setVisibility(View.VISIBLE);
        sb.footer.addView(makeAccentCta(tr("Create UPI Poster", "UPI पोस्टर बनाएँ"), v -> {
            String nm = nameEd.getText().toString().trim();
            String pa = upiEd.getText().toString().trim();
            String am = amtEd.getText().toString().trim();
            if (pa.isEmpty()) { showCoolToast(tr("Enter a valid UPI ID", "सही UPI आईडी लिखें")); return; }
            if (nm.isEmpty()) nm = pa;
            String uri = "upi://pay?pa=" + Uri.encode(pa) + "&pn=" + Uri.encode(nm) + "&cu=INR" + (am.isEmpty() ? "" : ("&am=" + Uri.encode(am)));
            sb.sheet.dismiss();
            buildPrintableQrPoster(uri, "SCAN & PAY (UPI)", nm, pa + (am.isEmpty() ? "" : ("  •  ₹" + am)), getAccentColors()[1]);
        }));
        sb.sheet.show();
    }

    private void openWifiQrDialog() {
        SheetBundle sb = createModernSheet(tr("Wi-Fi Share QR Card", "Wi-Fi शेयर QR कार्ड"), tr("Guests scan this QR to join your Wi-Fi instantly", "स्कैन करते ही मेहमान आपके Wi-Fi से जुड़ जाएँगे"), false);
        EditText ssidEd = addModernInput(sb.body, tr("Wi-Fi Network Name (SSID)", "Wi-Fi का नाम (SSID)"), "e.g. Home_5G", "", 0);
        EditText passEd = addModernInput(sb.body, tr("Wi-Fi Password (Blank if Open)", "Wi-Fi पासवर्ड (ओपन हो तो खाली छोड़ें)"), "Password", "", 0);

        sb.footer.setVisibility(View.VISIBLE);
        sb.footer.addView(makeAccentCta(tr("Create Wi-Fi Card", "Wi-Fi कार्ड बनाएँ"), v -> {
            String s = ssidEd.getText().toString().trim();
            String p = passEd.getText().toString().trim();
            if (s.isEmpty()) { showCoolToast(tr("Enter Wi-Fi name", "Wi-Fi नाम लिखें")); return; }
            String sec = p.isEmpty() ? "nopass" : "WPA";
            String payload = "WIFI:T:" + sec + ";S:" + s + ";P:" + p + ";;";
            sb.sheet.dismiss();
            buildPrintableQrPoster(payload, "SCAN TO JOIN WI-FI", "Network: " + s, "Point phone camera at QR to connect", Color.parseColor("#0F766E"));
        }));
        sb.sheet.show();
    }

    private void openCustomQrDialog() {
        SheetBundle sb = createModernSheet(tr("Custom QR Poster", "कस्टम लिंक QR पोस्टर"), tr("Encode any website, Instagram, WhatsApp or text", "कोई भी वेबसाइट, लिंक या टेक्स्ट का QR बनाएँ"), false);
        EditText titleEd = addModernInput(sb.body, tr("Poster Heading", "पोस्टर का शीर्षक"), "e.g. Visit Website / Notes", "", 0);
        EditText linkEd = addModernInput(sb.body, tr("URL or Text to Encode", "लिंक या टेक्स्ट"), "https://...", "", 0);

        sb.footer.setVisibility(View.VISIBLE);
        sb.footer.addView(makeAccentCta(tr("Create QR Poster", "QR पोस्टर बनाएँ"), v -> {
            String t = titleEd.getText().toString().trim();
            String l = linkEd.getText().toString().trim();
            if (l.isEmpty()) { showCoolToast(tr("Enter URL or text", "लिंक या टेक्स्ट लिखें")); return; }
            if (t.isEmpty()) t = "SCAN QR CODE";
            sb.sheet.dismiss();
            buildPrintableQrPoster(l, t.toUpperCase(Locale.US), t, l.length() > 42 ? l.substring(0, 42) + "..." : l, getAccentColors()[1]);
        }));
        sb.sheet.show();
    }

    // In-App GitHub Releases Update Checker
    private void checkAppUpdateFromGitHub() {
        if (!hasActiveInternet()) { showOfflineInternetNotice("Update Check"); return; }
        showCoolToast("Checking GitHub Releases for latest Aman Print...");
        ioEx.execute(() -> {
            try {
                HttpURLConnection c = openInternetHttp("https://api.github.com/repos/abhishe0k9-maker/Abhishek-print-/releases/latest", "GET", 6000, 10000);
                c.setRequestProperty("Accept", "application/vnd.github+json");
                int code = c.getResponseCode();
                if (code != 200) throw new Exception("GitHub HTTP " + code);
                StringBuilder sb = new StringBuilder();
                try (BufferedReader br = new BufferedReader(new InputStreamReader(c.getInputStream()))) {
                    String line; while ((line = br.readLine()) != null) sb.append(line);
                }
                JSONObject json = new JSONObject(sb.toString());
                String relTitle = json.optString("name", "Aman Print Latest");
                String rawPub = json.optString("published_at", "");
                String publishedDisplay = rawPub.replace("T", " ").replace("Z", " UTC");
                String pageUrl = json.optString("html_url", "https://github.com/abhishe0k9-maker/Abhishek-print-/releases");
                String apkUrl = pageUrl;
                JSONArray assets = json.optJSONArray("assets");
                if (assets != null) {
                    for (int i = 0; i < assets.length(); i++) {
                        JSONObject a = assets.getJSONObject(i);
                        if (a.optString("name", "").endsWith(".apk")) {
                            apkUrl = a.optString("browser_download_url", pageUrl);
                            break;
                        }
                    }
                }
                final String dlUrl = apkUrl;
                final String installedVer = getInstalledVersionName();
                long relMs = parseIsoUtcMillis(rawPub);
                long instMs = getInstalledUpdateTimeMs();
                final boolean isNewer = (relMs > 0L && instMs > 0L) && (relMs > instMs + 120000L);
                final String statusLine = isNewer
                        ? tr("New build available! Tap Download APK to update.", "नया अपडेट उपलब्ध है! अपडेट करने के लिए Download APK दबाएँ।")
                        : tr("You already have the latest build installed.", "आपके फोन में पहले से ही लेटेस्ट वर्ज़न इंस्टॉल है।");
                final String btnLabel = isNewer ? tr("Download Update APK", "अपडेट APK डाउनलोड करें") : tr("Re-download APK", "फिर से डाउनलोड करें");

                uiHandler.post(() -> {
                    SheetBundle sbUpd = createModernSheet(
                            tr("Aman Print Update Check", "ऐप अपडेट जाँच"),
                            tr("Installed Version: v" + installedVer, "इंस्टॉल वर्ज़न: v" + installedVer), false);
                    TextView badgeSt = new TextView(this);
                    badgeSt.setText(statusLine);
                    badgeSt.setTextSize(13); badgeSt.setTypeface(null, Typeface.BOLD);
                    badgeSt.setTextColor(isNewer ? Color.parseColor("#15803D") : Color.parseColor("#1D4ED8"));
                    badgeSt.setBackground(bg(isNewer ? Color.parseColor("#DCFCE7") : Color.parseColor("#DBEAFE"), 0, 0, 12));
                    badgeSt.setPadding(dp(12), dp(10), dp(12), dp(10));
                    sbUpd.body.addView(badgeSt);

                    TextView det = new TextView(this);
                    det.setText(tr("Latest Release: ", "लेटेस्ट रिलीज़: ") + relTitle + "\n"
                            + tr("Published: ", "तारीख: ") + publishedDisplay + "\n\n"
                            + tr("Direct APK install keeps all your printers, PIN & presets safe.", "सीधा इंस्टॉल करने से आपके प्रिंटर, PIN और प्रीसेट सुरक्षित रहेंगे।"));
                    det.setTextSize(12);
                    det.setTextColor(darkUi ? Color.parseColor("#CBD5E1") : Color.parseColor("#475569"));
                    det.setPadding(dp(4), dp(12), dp(4), dp(4));
                    sbUpd.body.addView(det);

                    sbUpd.footer.setVisibility(View.VISIBLE);
                    sbUpd.footer.addView(makeAccentCta(btnLabel, v -> {
                        sbUpd.sheet.dismiss();
                        try { startActivity(new Intent(Intent.ACTION_VIEW, Uri.parse(dlUrl))); } catch (Exception ignored) {}
                    }));
                    sbUpd.sheet.show();
                });
            } catch (Exception e) {
                showFriendlyErrorSheet("Update Check Failed", "अपडेट जाँच नहीं हो सकी", explainFriendlyError(e, "Could not reach GitHub right now. Turn ON mobile data or Wi-Fi and try again.", "अभी GitHub से कनेक्शन नहीं हो पाया। इंटरनेट चालू करके फिर कोशिश करें।"), e, this::checkAppUpdateFromGitHub);
            }
        });
    }

}
