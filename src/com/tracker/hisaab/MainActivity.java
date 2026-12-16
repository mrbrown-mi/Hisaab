package com.tracker.hisaab;
import android.text.InputType;
import android.view.Gravity;
import android.content.res.Configuration;

import android.animation.ValueAnimator;
import android.app.Activity;
import android.app.AlertDialog;
import android.app.DatePickerDialog;
import android.app.Dialog;
import android.app.TimePickerDialog;
import android.content.ContentValues;
import android.content.Context;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.res.ColorStateList;
import android.content.res.Resources;
import android.database.Cursor;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.ColorFilter;
import android.graphics.Insets;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.PorterDuff;
import android.graphics.Rect;
import android.graphics.RectF;
import android.graphics.Typeface;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.Drawable;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.InsetDrawable;
import android.graphics.drawable.RippleDrawable;
import android.graphics.drawable.StateListDrawable;
import android.media.ExifInterface;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.os.Handler;
import android.os.Looper;
import android.provider.MediaStore;
import android.text.Editable;
import android.text.SpannableString;
import android.text.TextUtils;
import android.text.TextWatcher;
import android.text.style.ImageSpan;
import android.util.Base64;
import android.view.ContextThemeWrapper;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;
import android.view.View;
import android.view.ViewGroup;
import android.view.Window;
import android.view.WindowInsets;
import android.view.animation.DecelerateInterpolator;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.CompoundButton;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.HorizontalScrollView;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.SpinnerAdapter;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;
import android.window.BackEvent;
import android.window.OnBackInvokedCallback;
import com.tracker.hisaab.CsvImporter;
import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.IOException;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.io.Serializable;
import java.text.SimpleDateFormat;
import java.util.AbstractMap;
import java.util.ArrayList;
import java.util.Arrays;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.Iterator;
import java.util.LinkedHashMap;
import java.util.LinkedHashSet;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.Random;
import java.util.TreeSet;
import java.util.regex.Matcher;
import java.util.regex.Pattern;
import org.json.JSONArray;
import org.json.JSONObject;

/* loaded from: classes.dex */
public class MainActivity extends Activity {
    static final String[] EMOJI_CHOICES = {"🏦", "💰", "🍿", "💳", "🥗", "🥪", "💵", "💸", "🐷", "👛", "📱", "🏠", "🏡", "🚗", "🛒", "🛍️", "💊", "🌐", "🎟️", "👪", "🧾", "💼", "📚", "🎁", "☕", "🍔", "🍕", "🍎", "🥚", "🍰", "⛽", "🚌", "✈️", "🏖️", "👕", "👞", "💻", "🎮", "🎵", "⚽", "👶", "🐶", "🌿", "💡", "🔧", "🧼", "💄", "🎓", "🏥", "🚑", "📈", "🎯", "⭐", "❤️", "📦", "🏷️", "👤", "🤝", "🔑", "🚀"};
    static final int REQ_IMPORT = 1003;
    static final int REQ_PHOTO = 1001;
    static final int REQ_RECEIPT = 1004;
    static final int REQ_REPORT_PDF = 1005;
    static final int REQ_RESTORE = 1002;
    static final String SAR_PATH_1 = "M699.62,1113.02h0c-20.06,44.48-33.32,92.75-38.4,143.37l424.51-90.24c20.06-44.47,33.31-92.75,38.4-143.37l-424.51,90.24Z";
    static final String SAR_PATH_2 = "M1085.73,895.8c20.06-44.47,33.32-92.75,38.4-143.37l-330.68,70.33v-135.2l292.27-62.11c20.06-44.47,33.32-92.75,38.4-143.37l-330.68,70.27V66.13c-50.67,28.45-95.67,66.32-132.25,110.99v403.35l-132.25,28.11V0c-50.67,28.44-95.67,66.32-132.25,110.99v525.69l-295.91,62.88c-20.06,44.47-33.33,92.75-38.42,143.37l334.33-71.05v170.26l-358.3,76.14c-20.06,44.47-33.32,92.75-38.4,143.37l375.04-79.7c30.53-6.35,56.77-24.4,73.83-49.24l68.78-101.97v-.02c7.14-10.55,11.3-23.27,11.3-36.97v-149.98l132.25-28.11v270.4l424.53-90.28Z";
    static final String FALLBACK_VERSION_NAME = "3.8";
    static final int FALLBACK_VERSION_CODE = 22;
    static final String BUILD_DATE = "16 December 2026";
    int cAccent;
    int cBg;
    int cBorder;
    int cBrown;
    int cCard;
    int cExpense;
    int cIncome;
    int cInput;
    int cMuted;
    int cOnAccent;
    int cPeach;
    int cSaving;
    int cText;
    LinearLayout content;
    boolean dark;
    Button fabBtn;
    FrameLayout rootFrame;
    View txFormOverlay;
    Runnable txFormBack;
    LinearLayout navBar;
    ScrollView scrollView;
    LinearLayout stickyHeader;
    LinearLayout stickyFooter;
    TextView titleView;
    final ArrayList<Account> accounts = new ArrayList<>();
    final ArrayList<Category> categories = new ArrayList<>();
    final ArrayList<Tx> txs = new ArrayList<>();
    final ArrayList<Budget> budgets = new ArrayList<>();
    final ArrayList<Goal> goals = new ArrayList<>();
    final ArrayList<Template> templates = new ArrayList<>();
    final ArrayList<Loan> loans = new ArrayList<>();
    String accentPref = "peach";
    long lastBackupAt = 0;
    boolean welcomeDone = true;
    int lastQuoteIdx = -1;
    int quoteIdx = -1;
    long dataVersion = 0;
    final HashMap<String, Double> totalCache = new HashMap<>();
    final HashMap<String, Double> balanceCache = new HashMap<>();
    ArrayList<Tx> sortedCache = null;
    HashMap<Long,Account> accountIdCache = null;
    HashMap<Long,Category> categoryIdCache = null;
    double rate = 0.0d;
    final HashMap<String, Double> userRates = new HashMap<>();
    long nextId = 1;
    String profileName = "My Hisaab";
    Bitmap profileBitmap = null;
    ReceiptPick pendingReceiptPick = null;
    String screen = "Home";
    String settingsSection = null;
    final ArrayList<String> navStack = new ArrayList<>();
    long detailAccountId = 0;
    long detailCategoryId = 0;
    int detailAccountTxLimit = 60;
    int detailCategoryTxLimit = 60;
    boolean accountCatDonut = false;
    int navDirection = 0;
    View openSwipeFg = null;
    final HashMap<String, Integer> scrollPositions = new HashMap<>();
    String currentScrollKey = null;
    boolean prefQuote = true;
    boolean prefDecimals = true;
    String prefDateFormat = "dmy";
    boolean prefSuggestions = true;
    boolean prefAutofillCatAcc = true;
    String prefDefaultEntryType = "expense";
    boolean prefKeypadDefault = true;
    String prefNavOrder = "Accounts,Reports,Search";
    boolean prefNavLabels = true;
    final HashMap<String, Boolean> prefHomeCards = new HashMap<>();
    boolean prefScHide = true;
    boolean prefScBackup = true;
    boolean prefScExport = true;
    boolean prefScCustomize = true;
    boolean prefScSettings = true;
    String prefIconShape = "rounded";
    String prefAccountsView = "stacked";
    String prefIconSize = "medium";
    boolean prefRowTime = true;
    boolean prefRowAccount = true;
    boolean prefRowCategory = true;
    boolean prefRowPersonPlace = true;
    boolean prefRowDescription = true;
    boolean prefRowCompact = false;
    boolean splashShown = false;
    Handler splashHandler = null;
    Runnable splashRunnable = null;
    View splashOverlay = null;
    String reportPeriod = "Month";
    String exportPeriodKind = "shown";
    String exportCustomMonth = null;
    final int greetingSeed = new Random().nextInt(100000);
    int txRenderGeneration = 0;
    String profileReturnScreen = null;
    int selectedAccountIdx = 0;
    LinearLayout accountsTxBox = null;
    String themePref = "system";
    boolean hideAmounts = false;
    String primaryCurrency = "SAR";
    String secondaryCurrency = "BDT";
    String currencyMode = "dual";
    String homeMonth = null;
    String reportMonth = null;
    String reportYear = null;
    String searchText = "";
    int searchLimit = 100;
    String filterType = "All";
    String filterMonth = "All months";
    String txGranularity = "Daily";
    boolean txSearchExpanded = false;
    final int[] palette = {-12887077, -14770601, -1012736, -15948168, -9418520, -1685120, -15689555, -10049521, -2734779, -15109694, -6527420, -16027003};
    boolean onboardingPhotoPending = false;
    double presetAmountForForm = 0.0d;

    interface BoolSetter {
        void set(boolean z);
    }

    interface CurrencyPick {
        void picked(String str);
    }

    interface EmojiPick {
        void picked(String str);
    }

    interface FracSetter {
        void set(float f);
    }

    interface ReceiptPick {
        void picked(String str);
    }

    interface StrSetter {
        void set(String str);
    }

    static class Account {
        String currency;
        String emoji = "";
        long id;
        String name;
        double opening;

        Account() {
        }
    }

    static class Category {
        String emoji = "";
        long id;
        String name;
        String type;

        Category() {
        }
    }

    static class Tx {
        long accountId;
        double amount;
        long categoryId;
        String date;
        long fromAccountId;
        long goalId;
        long id;
        String note;
        long toAccountId;
        String type;
        String person = "";
        String place = "";
        String description = "";
        String time = "";
        String receipt = "";

        Tx() {
        }
    }

    static class Budget {
        double amount;
        long categoryId;
        String currency;
        long id;
        String period;

        Budget() {
        }
    }

    static class Goal {
        String currency;
        String deadline;
        long id;
        String name;
        double target;

        Goal() {
        }
    }

    static class Template {
        long accountId;
        long categoryId;
        long goalId;
        long id;
        String name = "";
        String type = "expense";
        double amount = 0.0d;
        String note = "";
        String person = "";
        String place = "";
        String description = "";

        Template() {
        }
    }

    static class Loan {
        long accountId;
        long id;
        String person = "";
        String direction = "lent";
        double amount = 0.0d;
        double repaid = 0.0d;
        String currency = "SAR";
        String date = "";
        String note = "";
        String linkedTxIds = "";

        Loan() {
        }
    }

    void invalidateCaches() {
        this.dataVersion++;
        this.totalCache.clear();
        this.balanceCache.clear();
        this.sortedCache = null;
        this.accountIdCache = null;
        this.categoryIdCache = null;
    }

    void closeOpenSwipe(View view) {
        if (this.openSwipeFg != null && this.openSwipeFg != view) {
            this.openSwipeFg.animate().translationX(0.0f).setDuration(260L).setInterpolator(new DecelerateInterpolator()).start();
        }
        if (view == null) {
            this.openSwipeFg = null;
        }
    }

    String encodeFrame() {
        return this.screen + "|" + (this.settingsSection == null ? "" : this.settingsSection) + "|" + this.detailAccountId + "|" + this.detailCategoryId;
    }

    void pushFrame() {
        this.navStack.add(encodeFrame());
    }

    boolean isDetailScreen() {
        return "AccountDetail".equals(this.screen) || "CategoryDetail".equals(this.screen);
    }

    Account accountByIdExact(long j) {
        if (accountIdCache == null || accountIdCache.size() != accounts.size()) {
            accountIdCache = new HashMap<>();
            for (Account a : accounts) accountIdCache.put(a.id, a);
        }
        return accountIdCache.get(j);
    }

    String scrollKeyFor(String str) {
        if ("Settings".equals(str)) {
            return "Settings:" + (this.settingsSection == null ? "hub" : this.settingsSection);
        }
        return "AccountDetail".equals(str) ? "AccountDetail:" + this.detailAccountId : "CategoryDetail".equals(str) ? "CategoryDetail:" + this.detailCategoryId : str;
    }

    void captureScroll() {
        if (this.scrollView != null && this.currentScrollKey != null) {
            this.scrollPositions.put(this.currentScrollKey, Integer.valueOf(this.scrollView.getScrollY()));
        }
    }

    void rememberHScroll(final HorizontalScrollView horizontalScrollView, final String str) {
        Integer num = this.scrollPositions.get("h:" + str);
        final int iIntValue = num == null ? 0 : num.intValue();
        if (iIntValue > 0) {
            horizontalScrollView.post(new Runnable() { // from class: com.tracker.hisaab.MainActivity.1
                @Override // java.lang.Runnable
                public void run() {
                    horizontalScrollView.scrollTo(iIntValue, 0);
                }
            });
        }
        horizontalScrollView.setOnScrollChangeListener(new View.OnScrollChangeListener() { // from class: com.tracker.hisaab.MainActivity.2
            @Override // android.view.View.OnScrollChangeListener
            public void onScrollChange(View view, int i, int i2, int i3, int i4) {
                MainActivity.this.scrollPositions.put("h:" + str, Integer.valueOf(i));
            }
        });
    }

    void restoreScroll(final int i) {
        if (this.scrollView == null) {
            return;
        }
        if (i <= 0) {
            this.scrollView.scrollTo(0, 0);
            return;
        }
        Runnable runnable = new Runnable() { // from class: com.tracker.hisaab.MainActivity.3
            @Override // java.lang.Runnable
            public void run() {
                if (MainActivity.this.scrollView == null || MainActivity.this.content == null) {
                    return;
                }
                MainActivity.this.scrollView.scrollTo(0, Math.min(i, Math.max(0, MainActivity.this.content.getHeight() - MainActivity.this.scrollView.getHeight())));
            }
        };
        this.scrollView.post(runnable);
        this.scrollView.postDelayed(runnable, 60L);
    }

    boolean homeCard(String str) {
        Boolean bool = this.prefHomeCards.get(str);
        return bool == null || bool.booleanValue();
    }

    @Override // android.app.Activity
    protected void onSaveInstanceState(Bundle bundle) {
        super.onSaveInstanceState(bundle);
        captureScroll();
        bundle.putString("screen", this.screen);
        bundle.putString("settingsSection", this.settingsSection);
        bundle.putString("homeMonth", this.homeMonth);
        bundle.putString("reportMonth", this.reportMonth);
        bundle.putString("reportYear", this.reportYear);
        bundle.putString("searchText", this.searchText);
        bundle.putString("filterType", this.filterType);
        bundle.putString("filterMonth", this.filterMonth);
        bundle.putString("txGranularity", this.txGranularity);
        bundle.putBoolean("txSearchExpanded", this.txSearchExpanded);
        bundle.putInt("searchLimit", this.searchLimit);
        bundle.putString("reportPeriod", this.reportPeriod);
        bundle.putSerializable("scrollPositions", new HashMap(this.scrollPositions));
        bundle.putLong("detailAccountId", this.detailAccountId);
        bundle.putLong("detailCategoryId", this.detailCategoryId);
        bundle.putStringArrayList("navStack", new ArrayList<>(this.navStack));
    }

    @Override // android.app.Activity
    protected void onPause() {
        captureScroll();
        super.onPause();
    }

    @Override // android.app.Activity
    protected void onCreate(Bundle bundle) {
        super.onCreate(bundle);
        if (bundle != null) {
            String string = bundle.getString("screen");
            if (string != null) {
                this.screen = string;
            }
            this.settingsSection = bundle.getString("settingsSection");
            this.homeMonth = bundle.getString("homeMonth");
            this.reportMonth = bundle.getString("reportMonth");
            this.reportYear = bundle.getString("reportYear");
            String string2 = bundle.getString("searchText");
            if (string2 != null) {
                this.searchText = string2;
            }
            String string3 = bundle.getString("filterType");
            if (string3 != null) {
                this.filterType = string3;
            }
            String string4 = bundle.getString("filterMonth");
            if (string4 != null) {
                this.filterMonth = string4;
            }
            this.txGranularity = Logic.normalizeTxGranularity(bundle.getString("txGranularity"));
            this.txSearchExpanded = bundle.getBoolean("txSearchExpanded", false);
            this.filterType = Logic.normalizeTxFilter(this.filterType);
            this.searchLimit = bundle.getInt("searchLimit", 100);
            String string5 = bundle.getString("reportPeriod");
            if (string5 != null) {
                this.reportPeriod = string5;
            }
            this.detailAccountId = bundle.getLong("detailAccountId", 0L);
            this.detailCategoryId = bundle.getLong("detailCategoryId", 0L);
            ArrayList<String> stringArrayList = bundle.getStringArrayList("navStack");
            if (stringArrayList != null) {
                this.navStack.clear();
                this.navStack.addAll(stringArrayList);
            }
            try {
                Serializable serializable = bundle.getSerializable("scrollPositions");
                if (serializable instanceof HashMap) {
                    for (Map.Entry entry : (java.util.Set<Map.Entry>) ((HashMap) serializable).entrySet()) {
                        if ((entry.getKey() instanceof String) && (entry.getValue() instanceof Integer)) {
                            this.scrollPositions.put((String) entry.getKey(), (Integer) entry.getValue());
                        }
                    }
                }
            } catch (Exception e) {
            }
        }
        load();
        applyTheme();
        buildShell();
        registerPredictiveBack();
        show(this.screen);
        if (bundle != null || this.splashShown) {
            if (!this.welcomeDone) {
                maybeShowWelcome();
                return;
            }
            return;
        }
        showSplash();
    }

    boolean handleBack() {
        if (this.splashOverlay != null && this.splashOverlay.getParent() != null) {
            if (this.splashHandler != null && this.splashRunnable != null) {
                this.splashHandler.removeCallbacks(this.splashRunnable);
            }
            if (this.splashRunnable != null) {
                this.splashRunnable.run();
            }
            return true;
        }
        if (this.txFormOverlay != null && this.txFormOverlay.getParent() != null) {
            if (this.txFormBack != null) {
                this.txFormBack.run();
            } else {
                closeTxForm();
            }
            return true;
        }
        String str = null;
        if (isDetailScreen() && !this.navStack.isEmpty()) {
            String[] strArrSplit = this.navStack.remove(this.navStack.size() - 1).split("\\|", -1);
            if (strArrSplit.length > 1 && strArrSplit[1].length() > 0) {
                str = strArrSplit[1];
            }
            this.settingsSection = str;
            try {
                this.detailAccountId = strArrSplit.length > 2 ? Long.parseLong(strArrSplit[2]) : 0L;
                this.detailCategoryId = strArrSplit.length > 3 ? Long.parseLong(strArrSplit[3]) : 0L;
            } catch (Exception e) {
            }
            this.navDirection = -1;
            show(strArrSplit[0]);
            return true;
        }
        if ("Settings".equals(this.screen) && this.settingsSection != null) {
            String ret = this.profileReturnScreen;
            this.profileReturnScreen = null;
            this.settingsSection = null;
            this.navDirection = -1;
            show("profile".equals(ret) || ret == null ? "Settings" : ret);
            return true;
        }
        if ("Home".equals(this.screen)) {
            return false;
        }
        this.settingsSection = null;
        this.navStack.clear();
        this.navDirection = -1;
        show("Home");
        return true;
    }

    @Override // android.app.Activity
    public void onBackPressed() {
        if (!handleBack()) {
            super.onBackPressed();
        }
    }

    void registerPredictiveBack() {
        if (Build.VERSION.SDK_INT < 33) {
            return;
        }
        try {
            getOnBackInvokedDispatcher().registerOnBackInvokedCallback(0, new OnBackInvokedCallback() { // from class: com.tracker.hisaab.MainActivity.4
                public void onBackStarted(BackEvent backEvent) {
                    View target = MainActivity.this.txFormOverlay != null ? MainActivity.this.txFormOverlay : MainActivity.this.content;
                    if (target != null) {
                        if (MainActivity.this.txFormOverlay != null || MainActivity.this.isDetailScreen() || (("Settings".equals(MainActivity.this.screen) && MainActivity.this.settingsSection != null) || !"Home".equals(MainActivity.this.screen))) {
                            target.animate().cancel();
                        }
                    }
                }

                public void onBackProgressed(BackEvent backEvent) {
                    View target = MainActivity.this.txFormOverlay != null ? MainActivity.this.txFormOverlay : MainActivity.this.content;
                    if (target == null) {
                        return;
                    }
                    float progress = backEvent.getProgress();
                    target.setTranslationX((backEvent.getSwipeEdge() == 0 ? 1.0f : -1.0f) * MainActivity.this.dp(56) * progress);
                    target.setAlpha(1.0f - (0.25f * progress));
                    float f = 1.0f - (progress * 0.04f);
                    target.setScaleX(f);
                    target.setScaleY(f);
                }

                public void onBackCancelled() {
                    View target = MainActivity.this.txFormOverlay != null ? MainActivity.this.txFormOverlay : MainActivity.this.content;
                    if (target == null) {
                        return;
                    }
                    target.animate().translationX(0.0f).alpha(1.0f).scaleX(1.0f).scaleY(1.0f).setDuration(260L).setInterpolator(new DecelerateInterpolator()).start();
                }

                @Override // android.window.OnBackInvokedCallback
                public void onBackInvoked() {
                    View target = MainActivity.this.txFormOverlay != null ? MainActivity.this.txFormOverlay : MainActivity.this.content;
                    if (target != null) {
                        target.setTranslationX(0.0f);
                        target.setAlpha(1.0f);
                        target.setScaleX(1.0f);
                        target.setScaleY(1.0f);
                    }
                    if (!MainActivity.this.handleBack()) {
                        MainActivity.this.finish();
                    }
                }
            });
        } catch (Exception e) {
        }
    }

    @Override // android.app.Activity
    protected void onDestroy() {
        if (this.splashHandler != null && this.splashRunnable != null) {
            this.splashHandler.removeCallbacks(this.splashRunnable);
        }
        super.onDestroy();
    }

    void applyTheme() {
        boolean systemDark = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        dark = "dark".equals(themePref) || ("system".equals(themePref) && systemDark);
        accentPref = Logic.normalizeTheme(accentPref);
        // Full palette per theme: bg, card, text, muted, accent, onAccent,
        // brown(headings on tint), peach(tint), border, input
        int[] L, D;
        if("teal".equals(accentPref)){
            L=new int[]{0xFFF0FAF8,0xFFFFFFFF,0xFF0B2E2A,0xFF5F7D78,0xFF0B7285,0xFFFFFFFF,0xFF084C3E,0xFFD3F2EC,0xFFD8ECE8,0xFFE2F4F0};
            D=new int[]{0xFF0C1F1D,0xFF14302C,0xFFE2F4F0,0xFF9FC4BC,0xFF63E6BE,0xFF06302B,0xFFB2F2E4,0xFF173A36,0xFF21443E,0xFF1B3833};
        } else if("midnight".equals(accentPref)){
            L=new int[]{0xFFF2F4FA,0xFFFFFFFF,0xFF141B33,0xFF66708F,0xFF2B3A67,0xFFFFFFFF,0xFF1E2A4D,0xFFDCE4F7,0xFFDDE3F2,0xFFE8ECF8};
            D=new int[]{0xFF0A0F22,0xFF141C38,0xFFE6EBFA,0xFF9AA7C9,0xFF91A7FF,0xFF101B4D,0xFFD0D8FF,0xFF232B4D,0xFF26315A,0xFF1C2647};
        } else if("rose".equals(accentPref)){
            L=new int[]{0xFFFFF4F6,0xFFFFFFFF,0xFF3D1520,0xFF96707B,0xFFC2255C,0xFFFFFFFF,0xFF6E1F2A,0xFFFBDCE0,0xFFF6DDE3,0xFFFFEAF0};
            D=new int[]{0xFF221016,0xFF331A22,0xFFFBE7EC,0xFFC9A0AB,0xFFF783AC,0xFF4D0F26,0xFFFFD3E0,0xFF47222E,0xFF4D2A36,0xFF3E2029};
        } else if("forest".equals(accentPref)){
            L=new int[]{0xFFF3F8F0,0xFFFFFFFF,0xFF17301B,0xFF67806A,0xFF2B7A3D,0xFFFFFFFF,0xFF14532D,0xFFD3F2D8,0xFFDDEEDD,0xFFEAF5EA};
            D=new int[]{0xFF0E1F12,0xFF18301E,0xFFE4F2E2,0xFF9DBFA2,0xFF69DB7C,0xFF0B3517,0xFFC3F0C9,0xFF1E3D26,0xFF274A30,0xFF1F3A27};
        } else if("royal".equals(accentPref)){
            L=new int[]{0xFFF2F5FF,0xFFFFFFFF,0xFF16235C,0xFF68739C,0xFF3B5BDB,0xFFFFFFFF,0xFF1C2E6B,0xFFDCE4FF,0xFFDCE3FA,0xFFE9EEFF};
            D=new int[]{0xFF0D1330,0xFF18204A,0xFFE6EBFF,0xFF9DABDB,0xFF91A7FF,0xFF101B4D,0xFFD0D8FF,0xFF232B4D,0xFF28335F,0xFF1E2852};
        } else if("sand".equals(accentPref)){
            L=new int[]{0xFFFAF6EC,0xFFFFFFFF,0xFF3A2E18,0xFF8F8062,0xFF9A7B1E,0xFFFFFFFF,0xFF5C4A12,0xFFF3E8C8,0xFFEEE3C8,0xFFF8F1DC};
            D=new int[]{0xFF211B0E,0xFF312812,0xFFF7EFDA,0xFFC4B48E,0xFFE8C86A,0xFF3D2F08,0xFFF0E2B8,0xFF453A1C,0xFF4A3F22,0xFF3A3119};
        } else if("lavender".equals(accentPref)){
            L=new int[]{0xFFF7F3FF,0xFFFFFFFF,0xFF2B1A5E,0xFF7D72A6,0xFF7048E8,0xFFFFFFFF,0xFF3B2A6B,0xFFE9E2FF,0xFFE4DBFA,0xFFF1EBFF};
            D=new int[]{0xFF191231,0xFF251A47,0xFFEEE8FF,0xFFB3A8DB,0xFFB197FC,0xFF2B1A5E,0xFFE5DBFF,0xFF322650,0xFF3A2E5E,0xFF2E2250};
        } else { // peach (original)
            L=new int[]{0xFFFFF6EE,0xFFFFFFFF,0xFF3B2318,0xFF8A6D5F,0xFF8A4B2A,0xFFFFFFFF,0xFF5C2E1F,0xFFFAD9C8,0xFFF3DFD2,0xFFFFEFE3};
            D=new int[]{0xFF1D1410,0xFF2B1E17,0xFFF7E8DC,0xFFC4A995,0xFFE8A87C,0xFF3B2318,0xFFF0C9AE,0xFF4A2E20,0xFF453127,0xFF38271E};
        }
        int[] pal = dark ? D : L;
        cBg=pal[0]; cCard=pal[1]; cText=pal[2]; cMuted=pal[3]; cAccent=pal[4];
        cOnAccent=pal[5]; cBrown=pal[6]; cPeach=pal[7]; cBorder=pal[8]; cInput=pal[9];
        cIncome=dark?0xFF51CF66:0xFF1E9E57;
        cExpense=dark?0xFFFF8787:0xFFD64545;
        cSaving=dark?0xFFB197FC:0xFF6A4BC4;
        try {
            Window w=getWindow();
            w.setStatusBarColor(cBg); w.setNavigationBarColor(cBg);
            int flags=w.getDecorView().getSystemUiVisibility();
            if (!dark) flags|=View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR; else flags&=~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            w.getDecorView().setSystemUiVisibility(flags);
        } catch (Exception ignored) {}
    }

    int dp(int i) {
        return (int) ((i * getResources().getDisplayMetrics().density) + 0.5f);
    }

    String today() {
        return fmtDate(new Date());
    }

    String fmtDate(Date date) {
        return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(date);
    }

    String prettyDate(String str) {
        String datePref = Logic.formatDatePref(str, this.prefDateFormat, true);
        return str.equals(today()) ? "Today · " + datePref : datePref;
    }

    String shortDate(String str) {
        try {
            return new SimpleDateFormat(Logic.shortDatePattern(this.prefDateFormat), Locale.US).format(new SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(str));
        } catch (Exception e) {
            return str;
        }
    }

    String money(String str, double d) {
        if (this.hideAmounts) {
            return "••••";
        }
        return (d < 0.0d ? "-" : "") + symbol(str) + " " + Logic.formatAmount(Math.abs(d), this.prefDecimals);
    }

    String moneyWhole(String str, double d) {
        if (this.hideAmounts) {
            return "••••";
        }
        return (d < 0.0d ? "-" : "") + symbol(str) + " " + String.format(Locale.US, "%,.0f", Double.valueOf(Math.abs(d)));
    }

    String symbol(String str) {
        return Currencies.symbol(str);
    }

    double rateFor(String str) {
        return rateFor(str, this.primaryCurrency);
    }

    double rateFor(String str, String str2) {
        String strNormalize = Currencies.normalize(str, this.primaryCurrency);
        String strNormalize2 = Currencies.normalize(str2, this.primaryCurrency);
        if (strNormalize.equals(strNormalize2)) {
            return 1.0d;
        }
        Double d = this.userRates.get(strNormalize + ">" + strNormalize2);
        if (d != null && d.doubleValue() > 0.0d) {
            return d.doubleValue();
        }
        Double d2 = this.userRates.get(strNormalize2 + ">" + strNormalize);
        if (d2 != null && d2.doubleValue() > 0.0d) {
            return 1.0d / d2.doubleValue();
        }
        if (this.rate > 0.0d) {
            if ("SAR".equals(strNormalize) && "BDT".equals(strNormalize2)) {
                return this.rate;
            }
            if ("BDT".equals(strNormalize) && "SAR".equals(strNormalize2)) {
                return 1.0d / this.rate;
            }
        }
        return Currencies.defaultRate(strNormalize, strNormalize2);
    }

    boolean rateIsDefault(String str) {
        String strNormalize = Currencies.normalize(str, this.primaryCurrency);
        if (strNormalize.equals(this.primaryCurrency) || this.userRates.containsKey(strNormalize + ">" + this.primaryCurrency) || this.userRates.containsKey(this.primaryCurrency + ">" + strNormalize)) {
            return false;
        }
        if (this.rate > 0.0d) {
            return (("SAR".equals(strNormalize) && "BDT".equals(this.primaryCurrency)) || ("BDT".equals(strNormalize) && "SAR".equals(this.primaryCurrency))) ? false : true;
        }
        return true;
    }

    void setUserRate(String str, double d) {
        String strNormalize = Currencies.normalize(str, this.primaryCurrency);
        if (d > 0.0d) {
            this.userRates.put(strNormalize + ">" + this.primaryCurrency, Double.valueOf(d));
        } else {
            this.userRates.remove(strNormalize + ">" + this.primaryCurrency);
        }
        if ("SAR".equals(strNormalize) && "BDT".equals(this.primaryCurrency)) {
            this.rate = d;
        }
        if ("BDT".equals(strNormalize) && "SAR".equals(this.primaryCurrency)) {
            this.rate = d > 0.0d ? 1.0d / d : 0.0d;
        }
    }

    double convert(double d, String str, String str2) {
        return d * rateFor(str, str2);
    }

    ArrayList<String> currenciesInUse() {
        LinkedHashSet linkedHashSet = new LinkedHashSet();
        linkedHashSet.add(this.primaryCurrency);
        Iterator<Account> it = this.accounts.iterator();
        while (it.hasNext()) {
            linkedHashSet.add(Currencies.normalize(it.next().currency, this.primaryCurrency));
        }
        Iterator<Budget> it2 = this.budgets.iterator();
        while (it2.hasNext()) {
            linkedHashSet.add(Currencies.normalize(it2.next().currency, this.primaryCurrency));
        }
        Iterator<Goal> it3 = this.goals.iterator();
        while (it3.hasNext()) {
            linkedHashSet.add(Currencies.normalize(it3.next().currency, this.primaryCurrency));
        }
        Iterator<Loan> it4 = this.loans.iterator();
        while (it4.hasNext()) {
            linkedHashSet.add(Currencies.normalize(it4.next().currency, this.primaryCurrency));
        }
        return new ArrayList<>(linkedHashSet);
    }

    ArrayList<String> otherCurrenciesInUse() {
        ArrayList<String> arrayListCurrenciesInUse = currenciesInUse();
        arrayListCurrenciesInUse.remove(this.primaryCurrency);
        return arrayListCurrenciesInUse;
    }

    double combinedBalanceAsOf(String str) {
        double dBalanceAsOf = balanceAsOf(this.primaryCurrency, str);
        Iterator<String> it = otherCurrenciesInUse().iterator();
        while (it.hasNext()) {
            String next = it.next();
            dBalanceAsOf += balanceAsOf(next, str) * rateFor(next);
        }
        return dBalanceAsOf;
    }

    void toast(String str) {
        Toast.makeText(this, styled(str, -1, 14), 1).show();
    }

    Context themedCtx() {
        String t = Logic.normalizeTheme(this.accentPref);
        int style;
        if ("teal".equals(t)) style = this.dark ? R.style.PickerTealDark : R.style.PickerTealLight;
        else if ("midnight".equals(t)) style = this.dark ? R.style.PickerMidnightDark : R.style.PickerMidnightLight;
        else if ("rose".equals(t)) style = this.dark ? R.style.PickerRoseDark : R.style.PickerRoseLight;
        else if ("forest".equals(t)) style = this.dark ? R.style.PickerForestDark : R.style.PickerForestLight;
        else if ("royal".equals(t)) style = this.dark ? R.style.PickerRoyalDark : R.style.PickerRoyalLight;
        else if ("sand".equals(t)) style = this.dark ? R.style.PickerSandDark : R.style.PickerSandLight;
        else if ("lavender".equals(t)) style = this.dark ? R.style.PickerLavenderDark : R.style.PickerLavenderLight;
        else style = this.dark ? R.style.PickerPeachDark : R.style.PickerPeachLight;
        return new ContextThemeWrapper(this, style);
    }

    class StyledBuilder extends AlertDialog.Builder {
        StyledBuilder(Context context) {
            super(context);
        }

        @Override // android.app.AlertDialog.Builder
        public AlertDialog.Builder setMessage(CharSequence charSequence) {
            return super.setMessage(charSequence == null ? null : MainActivity.this.styled(charSequence.toString(), MainActivity.this.cText, 16));
        }

        @Override // android.app.AlertDialog.Builder
        public AlertDialog.Builder setTitle(CharSequence charSequence) {
            return super.setTitle(charSequence == null ? null : MainActivity.this.styled(charSequence.toString(), MainActivity.this.cText, 20));
        }
    }

    AlertDialog.Builder builder() {
        return new StyledBuilder(themedCtx());
    }

    File dataFile() {
        return new File(getFilesDir(), "data.json");
    }

    void load() {
        try {
            File fileDataFile = dataFile();
            if (!fileDataFile.exists()) {
                this.welcomeDone = false;
                seed();
                save();
                return;
            }
            BufferedReader bufferedReader = new BufferedReader(new InputStreamReader(new FileInputStream(fileDataFile), "UTF-8"));
            StringBuilder sb = new StringBuilder();
            while (true) {
                String line = bufferedReader.readLine();
                if (line == null) {
                    break;
                } else {
                    sb.append(line);
                }
            }
            bufferedReader.close();
            applySnapshot(parseSnapshot(new JSONObject(sb.toString())));
            if (this.accounts.isEmpty() || this.categories.isEmpty()) {
                seedMissing();
            }
            loadProfilePhoto();
        } catch (Exception e) {
            if (this.accounts.isEmpty()) {
                seed();
            }
        }
    }

    static class Snapshot {
        final ArrayList<Account> accounts = new ArrayList<>();
        final ArrayList<Category> categories = new ArrayList<>();
        final ArrayList<Tx> txs = new ArrayList<>();
        final ArrayList<Budget> budgets = new ArrayList<>();
        final ArrayList<Goal> goals = new ArrayList<>();
        final ArrayList<Template> templates = new ArrayList<>();
        final ArrayList<Loan> loans = new ArrayList<>();
        double rate = 0.0d;
        long nextId = 1;
        String profileName = "My Hisaab";
        String themePref = "system";
        boolean hideAmounts = false;
        String primaryCurrency = "SAR";
        String secondaryCurrency = null;
        String currencyMode = null;
        String accentPref = "peach";
        long lastBackupAt = 0;
        boolean welcomeDone = true;
        int lastQuoteIdx = -1;
        final HashMap<String, Double> rates = new HashMap<>();
        JSONObject settings = null;
        final HashMap<String, byte[]> receipts = new HashMap<>();

        Snapshot() {
        }
    }

    Snapshot parseSnapshot(JSONObject jSONObject) throws Exception {
        long j;
        Snapshot snapshot;
        String str;
        long j2;
        Snapshot snapshot2 = new Snapshot();
        snapshot2.rate = jSONObject.optDouble("rate", 0.0d);
        long j3 = 1;
        snapshot2.nextId = jSONObject.optLong("nextId", 1L);
        snapshot2.profileName = jSONObject.optString("profileName", "My Hisaab");
        snapshot2.themePref = jSONObject.optString("themePref", "system");
        snapshot2.hideAmounts = jSONObject.optBoolean("hideAmounts", false);
        String str2 = "SAR";
        snapshot2.primaryCurrency = jSONObject.optString("primaryCurrency", "SAR");
        snapshot2.secondaryCurrency = jSONObject.has("secondaryCurrency") ? jSONObject.optString("secondaryCurrency", null) : null;
        snapshot2.currencyMode = jSONObject.has("currencyMode") ? jSONObject.optString("currencyMode", null) : null;
        snapshot2.accentPref = jSONObject.optString("accentPref", "peach");
        snapshot2.lastBackupAt = jSONObject.optLong("lastBackupAt", 0L);
        snapshot2.welcomeDone = jSONObject.optBoolean("welcomeDone", true);
        snapshot2.lastQuoteIdx = jSONObject.optInt("lastQuoteIdx", -1);
        snapshot2.settings = jSONObject.optJSONObject("settings");
        JSONObject jSONObjectOptJSONObject = jSONObject.optJSONObject("rates");
        if (jSONObjectOptJSONObject == null) {
            j = 1;
        } else {
            Iterator<String> itKeys = jSONObjectOptJSONObject.keys();
            while (itKeys.hasNext()) {
                String next = itKeys.next();
                double dOptDouble = jSONObjectOptJSONObject.optDouble(next, 0.0d);
                if (dOptDouble > 0.0d) {
                    j2 = j3;
                    snapshot2.rates.put(next, Double.valueOf(dOptDouble));
                } else {
                    j2 = j3;
                }
                j3 = j2;
            }
            j = j3;
        }
        if (snapshot2.profileName.trim().length() == 0) {
            snapshot2.profileName = "My Hisaab";
        }
        JSONArray jSONArrayOptJSONArray = jSONObject.optJSONArray("accounts");
        String str3 = "currency";
        String str4 = "name";
        if (jSONArrayOptJSONArray != null) {
            for (int i = 0; i < jSONArrayOptJSONArray.length(); i++) {
                JSONObject jSONObject2 = jSONArrayOptJSONArray.getJSONObject(i);
                Account account = new Account();
                account.id = jSONObject2.getLong("id");
                account.name = jSONObject2.getString("name");
                account.currency = Currencies.normalize(jSONObject2.optString("currency", "SAR"), "SAR");
                account.opening = jSONObject2.optDouble("opening", 0.0d);
                account.emoji = jSONObject2.optString("emoji", ""); // preserved exactly
                snapshot2.accounts.add(account);
            }
        }
        JSONArray jSONArrayOptJSONArray2 = jSONObject.optJSONArray("categories");
        String str5 = "type";
        if (jSONArrayOptJSONArray2 != null) {
            for (int i2 = 0; i2 < jSONArrayOptJSONArray2.length(); i2++) {
                JSONObject jSONObject3 = jSONArrayOptJSONArray2.getJSONObject(i2);
                Category category = new Category();
                category.id = jSONObject3.getLong("id");
                category.name = jSONObject3.getString("name");
                category.type = jSONObject3.getString("type");
                category.emoji = jSONObject3.optString("emoji", ""); // preserved exactly
                snapshot2.categories.add(category);
            }
        }
        JSONArray jSONArrayOptJSONArray3 = jSONObject.optJSONArray("transactions");
        String str6 = "date";
        String str7 = "person";
        String str8 = "note";
        String str9 = "accountId";
        String str10 = "categoryId";
        if (jSONArrayOptJSONArray3 != null) {
            int i3 = 0;
            while (true) {
                str = str4;
                if (i3 >= jSONArrayOptJSONArray3.length()) {
                    break;
                }
                JSONObject jSONObject4 = jSONArrayOptJSONArray3.getJSONObject(i3);
                JSONArray jSONArray = jSONArrayOptJSONArray3;
                Tx tx = new Tx();
                Snapshot snapshot3 = snapshot2;
                tx.id = jSONObject4.getLong("id");
                tx.type = jSONObject4.getString(str5);
                tx.amount = jSONObject4.getDouble("amount");
                tx.categoryId = jSONObject4.optLong("categoryId", 0L);
                tx.accountId = jSONObject4.optLong("accountId", 0L);
                tx.date = jSONObject4.getString("date");
                tx.note = jSONObject4.optString("note", "");
                tx.goalId = jSONObject4.optLong("goalId", 0L);
                tx.fromAccountId = jSONObject4.optLong("fromAccountId", 0L);
                tx.toAccountId = jSONObject4.optLong("toAccountId", 0L);
                tx.person = jSONObject4.optString("person", "");
                tx.place = jSONObject4.optString("place", "");
                tx.description = jSONObject4.optString("description", "");
                tx.time = jSONObject4.optString("time", "");
                tx.receipt = jSONObject4.optString("receipt", "");
                snapshot3.txs.add(tx);
                i3++;
                snapshot2 = snapshot3;
                str4 = str;
                jSONArrayOptJSONArray3 = jSONArray;
                str2 = str2;
                str5 = str5;
            }
            snapshot = snapshot2;
        } else {
            snapshot = snapshot2;
            str = "name";
        }
        String str11 = str5;
        String str12 = str2;
        JSONArray jSONArrayOptJSONArray4 = jSONObject.optJSONArray("budgets");
        if (jSONArrayOptJSONArray4 != null) {
            int i4 = 0;
            while (i4 < jSONArrayOptJSONArray4.length()) {
                JSONObject jSONObject5 = jSONArrayOptJSONArray4.getJSONObject(i4);
                Budget budget = new Budget();
                budget.id = jSONObject5.getLong("id");
                budget.categoryId = jSONObject5.getLong("categoryId");
                budget.amount = jSONObject5.getDouble("amount");
                budget.currency = Currencies.normalize(jSONObject5.optString("currency", str12), str12);
                budget.period = jSONObject5.getString("period");
                snapshot.budgets.add(budget);
                i4++;
                str6 = str6;
                str7 = str7;
            }
        }
        String str13 = str6;
        String str14 = str7;
        JSONArray jSONArrayOptJSONArray5 = jSONObject.optJSONArray("goals");
        if (jSONArrayOptJSONArray5 != null) {
            int i5 = 0;
            while (i5 < jSONArrayOptJSONArray5.length()) {
                JSONObject jSONObject6 = jSONArrayOptJSONArray5.getJSONObject(i5);
                Goal goal = new Goal();
                int i6 = i5;
                goal.id = jSONObject6.getLong("id");
                String str15 = str;
                goal.name = jSONObject6.getString(str15);
                goal.target = jSONObject6.getDouble("target");
                goal.currency = Currencies.normalize(jSONObject6.optString("currency", str12), str12);
                goal.deadline = jSONObject6.optString("deadline", "");
                snapshot.goals.add(goal);
                str9 = str9;
                str = str15;
                i5 = i6 + 1;
                str8 = str8;
            }
        }
        String str16 = str8;
        String str17 = str;
        String str18 = str9;
        JSONArray jSONArrayOptJSONArray6 = jSONObject.optJSONArray("templates");
        if (jSONArrayOptJSONArray6 != null) {
            int i7 = 0;
            while (i7 < jSONArrayOptJSONArray6.length()) {
                JSONObject jSONObject7 = jSONArrayOptJSONArray6.getJSONObject(i7);
                Template template = new Template();
                template.id = jSONObject7.getLong("id");
                template.name = jSONObject7.optString(str17, "");
                template.type = jSONObject7.optString(str11, "expense");
                template.amount = jSONObject7.optDouble("amount", 0.0d);
                template.categoryId = jSONObject7.optLong(str10, 0L);
                String str19 = str18;
                String str20 = str10;
                template.accountId = jSONObject7.optLong(str19, 0L);
                template.note = jSONObject7.optString(str16, "");
                String str21 = str14;
                template.person = jSONObject7.optString(str21, "");
                template.place = jSONObject7.optString("place", "");
                template.goalId = jSONObject7.optLong("goalId", 0L);
                template.description = jSONObject7.optString("description", "");
                snapshot.templates.add(template);
                i7++;
                str14 = str21;
                str10 = str20;
                str18 = str19;
                str17 = str17;
            }
        }
        String str22 = str14;
        String str23 = str18;
        JSONArray jSONArrayOptJSONArray7 = jSONObject.optJSONArray("loans");
        if (jSONArrayOptJSONArray7 != null) {
            for (int i8 = 0; i8 < jSONArrayOptJSONArray7.length(); i8++) {
                JSONObject jSONObject8 = jSONArrayOptJSONArray7.getJSONObject(i8);
                Loan loan = new Loan();
                loan.id = jSONObject8.getLong("id");
                loan.person = jSONObject8.optString(str22, "");
                loan.direction = jSONObject8.optString("direction", "lent");
                loan.amount = jSONObject8.optDouble("amount", 0.0d);
                loan.repaid = jSONObject8.optDouble("repaid", 0.0d);
                loan.currency = Currencies.normalize(jSONObject8.optString(str3, str12), str12);
                loan.accountId = jSONObject8.optLong(str23, 0L);
                loan.date = jSONObject8.optString(str13, "");
                loan.note = jSONObject8.optString(str16, "");
                loan.linkedTxIds = jSONObject8.optString("linkedTxIds", "");
                snapshot.loans.add(loan);
                str3 = str3;
            }
        }
        Iterator<Account> it = snapshot.accounts.iterator();
        long jMax = 0;
        while (it.hasNext()) {
            jMax = Math.max(jMax, it.next().id);
        }
        Iterator<Category> it2 = snapshot.categories.iterator();
        while (it2.hasNext()) {
            jMax = Math.max(jMax, it2.next().id);
        }
        Iterator<Tx> it3 = snapshot.txs.iterator();
        while (it3.hasNext()) {
            jMax = Math.max(jMax, it3.next().id);
        }
        Iterator<Budget> it4 = snapshot.budgets.iterator();
        while (it4.hasNext()) {
            jMax = Math.max(jMax, it4.next().id);
        }
        Iterator<Goal> it5 = snapshot.goals.iterator();
        while (it5.hasNext()) {
            jMax = Math.max(jMax, it5.next().id);
        }
        Iterator<Template> it6 = snapshot.templates.iterator();
        while (it6.hasNext()) {
            jMax = Math.max(jMax, it6.next().id);
        }
        Iterator<Loan> it7 = snapshot.loans.iterator();
        while (it7.hasNext()) {
            jMax = Math.max(jMax, it7.next().id);
        }
        if (snapshot.nextId <= jMax) {
            snapshot.nextId = jMax + j;
        }
        return snapshot;
    }

    void applySnapshot(Snapshot snapshot) {
        this.accounts.clear();
        this.accounts.addAll(snapshot.accounts);
        this.categories.clear();
        this.categories.addAll(snapshot.categories);
        this.txs.clear();
        this.txs.addAll(snapshot.txs);
        this.budgets.clear();
        this.budgets.addAll(snapshot.budgets);
        this.goals.clear();
        this.goals.addAll(snapshot.goals);
        this.templates.clear();
        this.templates.addAll(snapshot.templates);
        this.loans.clear();
        this.loans.addAll(snapshot.loans);
        this.accentPref = snapshot.accentPref;
        this.lastBackupAt = snapshot.lastBackupAt;
        this.welcomeDone = snapshot.welcomeDone;
        this.lastQuoteIdx = snapshot.lastQuoteIdx;
        invalidateCaches();
        this.rate = snapshot.rate;
        this.nextId = snapshot.nextId;
        this.profileName = snapshot.profileName;
        this.userRates.clear();
        this.userRates.putAll(snapshot.rates);
        this.themePref = snapshot.themePref;
        this.hideAmounts = snapshot.hideAmounts;
        String strNormalize = "SAR";
        this.primaryCurrency = Currencies.normalize(snapshot.primaryCurrency, "SAR");
        if (snapshot.secondaryCurrency != null) {
            strNormalize = Currencies.normalize(snapshot.secondaryCurrency, "BDT");
        } else if ("SAR".equals(this.primaryCurrency)) {
            strNormalize = "BDT";
        }
        this.secondaryCurrency = strNormalize;
        this.currencyMode = "single".equals(snapshot.currencyMode) ? "single" : "dual";
        migrateCategories();
        applySettingsJson(snapshot.settings);
    }

    void applySettingsJson(JSONObject jSONObject) {
        this.prefQuote = true;
        this.prefDecimals = true;
        this.prefDateFormat = "dmy";
        this.prefSuggestions = true;
        this.prefAutofillCatAcc = true;
        this.prefDefaultEntryType = "expense";
        this.prefKeypadDefault = true;
        this.prefNavOrder = "Accounts,Reports,Search";
        this.prefNavLabels = true;
        this.prefHomeCards.clear();
        this.prefScSettings = true;
        this.prefScCustomize = true;
        this.prefScExport = true;
        this.prefScBackup = true;
        this.prefScHide = true;
        this.prefIconShape = "rounded";
        this.prefIconSize = "medium";
        this.prefRowCategory = true;
        this.prefRowAccount = true;
        this.prefRowTime = true;
        this.prefRowDescription = true;
        this.prefRowPersonPlace = true;
        this.prefRowCompact = false;
        this.prefAccountsView = "stacked";
        this.txGranularity = "Daily";
        if (jSONObject == null) {
            return;
        }
        this.prefQuote = jSONObject.optBoolean("quote", true);
        this.prefDecimals = jSONObject.optBoolean("decimals", true);
        this.prefDateFormat = Logic.choiceOr(jSONObject.optString("dateFormat", "dmy"), "dmy", "dmy", "mdy", "slash");
        this.prefSuggestions = jSONObject.optBoolean("suggestions", true);
        this.prefAutofillCatAcc = jSONObject.optBoolean("autofillCatAcc", true);
        this.prefDefaultEntryType = Logic.choiceOr(jSONObject.optString("defaultEntryType", "expense"), "expense", "expense", "income");
        this.prefKeypadDefault = jSONObject.optBoolean("keypadDefault", true);
        this.prefNavOrder = Logic.navOrderCsv(Logic.normalizeNavOrder(jSONObject.optString("navOrder", "Accounts,Reports,Search")));
        this.prefNavLabels = jSONObject.optBoolean("navLabels", true);
        JSONObject jSONObjectOptJSONObject = jSONObject.optJSONObject("homeCards");
        if (jSONObjectOptJSONObject != null) {
            for (String str : Logic.HOME_CARDS) {
                if (jSONObjectOptJSONObject.has(str)) {
                    this.prefHomeCards.put(str, Boolean.valueOf(jSONObjectOptJSONObject.optBoolean(str, true)));
                }
            }
        }
        JSONObject jSONObjectOptJSONObject2 = jSONObject.optJSONObject("shortcuts");
        if (jSONObjectOptJSONObject2 != null) {
            this.prefScHide = jSONObjectOptJSONObject2.optBoolean("hide", true);
            this.prefScBackup = jSONObjectOptJSONObject2.optBoolean("backup", true);
            this.prefScExport = jSONObjectOptJSONObject2.optBoolean("export", true);
            this.prefScCustomize = jSONObjectOptJSONObject2.optBoolean("customize", true);
            this.prefScSettings = jSONObjectOptJSONObject2.optBoolean("settings", true);
        }
        this.prefIconShape = Logic.choiceOr(jSONObject.optString("iconShape", "rounded"), "rounded", "rounded", "square", "circle");
        this.prefAccountsView = Logic.normalizeAccountView(jSONObject.optString("accountsView", "stacked"));
        this.txGranularity = Logic.normalizeTxGranularity(jSONObject.optString("txGranularity", "Daily"));
        this.prefIconSize = Logic.choiceOr(jSONObject.optString("iconSize", "medium"), "medium", "small", "medium", "large");
        JSONObject jSONObjectOptJSONObject3 = jSONObject.optJSONObject("rowLayout");
        if (jSONObjectOptJSONObject3 != null) {
            this.prefRowTime = jSONObjectOptJSONObject3.optBoolean("time", true);
            this.prefRowAccount = jSONObjectOptJSONObject3.optBoolean("account", true);
            this.prefRowCategory = jSONObjectOptJSONObject3.optBoolean("category", true);
            this.prefRowPersonPlace = jSONObjectOptJSONObject3.optBoolean("personPlace", true);
            this.prefRowDescription = jSONObjectOptJSONObject3.optBoolean("description", true);
            this.prefRowCompact = jSONObjectOptJSONObject3.optBoolean("compact", false);
        }
    }

    JSONObject buildSettingsJson() throws Exception {
        JSONObject jSONObject = new JSONObject();
        jSONObject.put("quote", this.prefQuote);
        jSONObject.put("decimals", this.prefDecimals);
        jSONObject.put("dateFormat", this.prefDateFormat);
        jSONObject.put("suggestions", this.prefSuggestions);
        jSONObject.put("autofillCatAcc", this.prefAutofillCatAcc);
        jSONObject.put("defaultEntryType", this.prefDefaultEntryType);
        jSONObject.put("keypadDefault", this.prefKeypadDefault);
        jSONObject.put("navOrder", this.prefNavOrder);
        jSONObject.put("navLabels", this.prefNavLabels);
        JSONObject jSONObject2 = new JSONObject();
        for (String str : Logic.HOME_CARDS) {
            jSONObject2.put(str, homeCard(str));
        }
        jSONObject.put("homeCards", jSONObject2);
        JSONObject jSONObject3 = new JSONObject();
        jSONObject3.put("hide", this.prefScHide);
        jSONObject3.put("backup", this.prefScBackup);
        jSONObject3.put("export", this.prefScExport);
        jSONObject3.put("customize", this.prefScCustomize);
        jSONObject3.put("settings", this.prefScSettings);
        jSONObject.put("shortcuts", jSONObject3);
        jSONObject.put("accountsView", this.prefAccountsView);
        jSONObject.put("txGranularity", this.txGranularity);
        jSONObject.put("iconShape", this.prefIconShape);
        jSONObject.put("iconSize", this.prefIconSize);
        JSONObject jSONObject4 = new JSONObject();
        jSONObject4.put("time", this.prefRowTime);
        jSONObject4.put("account", this.prefRowAccount);
        jSONObject4.put("category", this.prefRowCategory);
        jSONObject4.put("personPlace", this.prefRowPersonPlace);
        jSONObject4.put("description", this.prefRowDescription);
        jSONObject4.put("compact", this.prefRowCompact);
        jSONObject.put("rowLayout", jSONObject4);
        return jSONObject;
    }

    void seedMissing() {
        if (this.accounts.isEmpty()) {
            addAccount("Cash", this.primaryCurrency, 0.0d);
            addAccount("Bank", this.primaryCurrency, 0.0d);
        }
        if (this.categories.isEmpty()) {
            seedCategories();
        }
    }

    void seed() {
        seedMissing();
    }

    void seedCategories() {
        for (String str : Logic.DEFAULT_CATEGORIES) {
            addCategory(str, Logic.defaultCategoryType(str));
        }
        addCategory("Transfer", "transfer");
        addCategory("Balance adjustment", "transfer");
    }

    // v3.3 CRITICAL: existing/restored categories preserved EXACTLY.
    void migrateCategories() {
        /* no mapping/merging/renaming/default injection */
    }

    void ensureTransferCategories() {
        Iterator<Category> it = this.categories.iterator();
        boolean z = false;
        boolean z2 = false;
        while (it.hasNext()) {
            Category next = it.next();
            if ("transfer".equals(next.type)) {
                if ("Transfer".equalsIgnoreCase(next.name)) {
                    z = true;
                }
                if ("Balance adjustment".equalsIgnoreCase(next.name)) {
                    z2 = true;
                }
            }
        }
        if (!z) {
            addCategory("Transfer", "transfer");
        }
        if (!z2) {
            addCategory("Balance adjustment", "transfer");
        }
    }

    Account addAccount(String str, String str2, double d) {
        Account account = new Account();
        long j = this.nextId;
        this.nextId = 1 + j;
        account.id = j;
        account.name = str;
        account.currency = str2;
        account.opening = d;
        account.emoji = Logic.defaultAccountEmoji(str, str2);
        this.accounts.add(account);
        return account;
    }

    Category addCategory(String str, String str2) {
        Category category = new Category();
        long j = this.nextId;
        this.nextId = 1 + j;
        category.id = j;
        category.name = str;
        category.type = str2;
        category.emoji = Logic.isLibraryIcon(Logic.categorySlug(str)) ? "icon:" + Logic.categorySlug(str) : Logic.defaultCategoryEmoji(str, str2);
        this.categories.add(category);
        return category;
    }

    JSONObject buildDataJson() throws Exception {
        String str;
        String str2;
        String str3;
        String str4;
        String str5;
        String str6;
        String str7;
        String str8;
        String str9;
        String str10;
        String str11;
        JSONObject jSONObject = new JSONObject();
        jSONObject.put("rate", this.rate);
        jSONObject.put("nextId", this.nextId);
        jSONObject.put("profileName", this.profileName);
        jSONObject.put("themePref", this.themePref);
        jSONObject.put("hideAmounts", this.hideAmounts);
        jSONObject.put("primaryCurrency", this.primaryCurrency);
        jSONObject.put("secondaryCurrency", this.secondaryCurrency);
        jSONObject.put("currencyMode", this.currencyMode);
        jSONObject.put("accentPref", this.accentPref);
        jSONObject.put("lastBackupAt", this.lastBackupAt);
        jSONObject.put("welcomeDone", this.welcomeDone);
        jSONObject.put("lastQuoteIdx", this.lastQuoteIdx);
        jSONObject.put("settings", buildSettingsJson());
        JSONObject jSONObject2 = new JSONObject();
        for (Map.Entry<String, Double> entry : this.userRates.entrySet()) {
            jSONObject2.put(entry.getKey(), entry.getValue().doubleValue());
        }
        jSONObject.put("rates", jSONObject2);
        JSONArray jSONArray = new JSONArray();
        Iterator<Account> it = this.accounts.iterator();
        while (true) {
            str = "currency";
            str2 = "name";
            str3 = "";
            if (!it.hasNext()) {
                break;
            }
            Account next = it.next();
            JSONObject jSONObject3 = new JSONObject();
            jSONObject3.put("id", next.id);
            jSONObject3.put("name", next.name);
            jSONObject3.put("currency", next.currency);
            jSONObject3.put("opening", next.opening);
            if (next.emoji != null) {
                str3 = next.emoji;
            }
            jSONObject3.put("emoji", str3);
            jSONArray.put(jSONObject3);
        }
        jSONObject.put("accounts", jSONArray);
        JSONArray jSONArray2 = new JSONArray();
        Iterator<Category> it2 = this.categories.iterator();
        while (true) {
            str4 = "type";
            if (!it2.hasNext()) {
                break;
            }
            Category next2 = it2.next();
            JSONObject jSONObject4 = new JSONObject();
            jSONObject4.put("id", next2.id);
            jSONObject4.put("name", next2.name);
            jSONObject4.put("type", next2.type);
            jSONObject4.put("emoji", next2.emoji == null ? "" : next2.emoji);
            jSONArray2.put(jSONObject4);
        }
        jSONObject.put("categories", jSONArray2);
        JSONArray jSONArray3 = new JSONArray();
        Iterator<Tx> it3 = this.txs.iterator();
        while (true) {
            str5 = "description";
            str6 = "goalId";
            str7 = "date";
            str8 = "person";
            str9 = "note";
            Iterator<Tx> it4 = it3;
            str10 = "categoryId";
            str11 = str3;
            if (!it3.hasNext()) {
                break;
            }
            String str12 = str2;
            Tx next3 = it4.next();
            String str13 = str;
            JSONObject jSONObject5 = new JSONObject();
            JSONObject jSONObject6 = jSONObject;
            jSONObject5.put("id", next3.id);
            jSONObject5.put("type", next3.type);
            jSONObject5.put("amount", next3.amount);
            jSONObject5.put("categoryId", next3.categoryId);
            jSONObject5.put("accountId", next3.accountId);
            jSONObject5.put("date", next3.date);
            jSONObject5.put("note", next3.note);
            jSONObject5.put("goalId", next3.goalId);
            jSONObject5.put("fromAccountId", next3.fromAccountId);
            jSONObject5.put("toAccountId", next3.toAccountId);
            jSONObject5.put("person", next3.person == null ? str11 : next3.person);
            jSONObject5.put("place", next3.place == null ? str11 : next3.place);
            jSONObject5.put("description", next3.description == null ? str11 : next3.description);
            jSONObject5.put("time", next3.time == null ? str11 : next3.time);
            jSONObject5.put("receipt", next3.receipt == null ? str11 : next3.receipt);
            jSONArray3.put(jSONObject5);
            it3 = it4;
            str = str13;
            str3 = str11;
            str2 = str12;
            jSONObject = jSONObject6;
        }
        String str14 = str;
        String str15 = str2;
        jSONObject.put("transactions", jSONArray3);
        JSONArray jSONArray4 = new JSONArray();
        Iterator<Budget> it5 = this.budgets.iterator();
        while (it5.hasNext()) {
            Budget next4 = it5.next();
            Iterator<Budget> it6 = it5;
            JSONObject jSONObject7 = new JSONObject();
            jSONObject7.put("id", next4.id);
            jSONObject7.put("categoryId", next4.categoryId);
            jSONObject7.put("amount", next4.amount);
            jSONObject7.put(str14, next4.currency);
            jSONObject7.put("period", next4.period);
            jSONArray4.put(jSONObject7);
            it5 = it6;
            str7 = str7;
            str6 = str6;
        }
        String str16 = str6;
        String str17 = str7;
        jSONObject.put("budgets", jSONArray4);
        JSONArray jSONArray5 = new JSONArray();
        Iterator<Goal> it7 = this.goals.iterator();
        while (it7.hasNext()) {
            Goal next5 = it7.next();
            JSONObject jSONObject8 = new JSONObject();
            Iterator<Goal> it8 = it7;
            jSONObject8.put("id", next5.id);
            String str18 = str15;
            jSONObject8.put(str18, next5.name);
            jSONObject8.put("target", next5.target);
            jSONObject8.put(str14, next5.currency);
            jSONObject8.put("deadline", next5.deadline);
            jSONArray5.put(jSONObject8);
            str5 = str5;
            str9 = str9;
            str8 = str8;
            str15 = str18;
            it7 = it8;
        }
        String str19 = str5;
        String str20 = str8;
        String str21 = str15;
        String str22 = str9;
        jSONObject.put("goals", jSONArray5);
        JSONArray jSONArray6 = new JSONArray();
        Iterator<Template> it9 = this.templates.iterator();
        while (it9.hasNext()) {
            Template next6 = it9.next();
            JSONObject jSONObject9 = new JSONObject();
            jSONObject9.put("id", next6.id);
            jSONObject9.put(str21, next6.name);
            jSONObject9.put(str4, next6.type);
            jSONObject9.put("amount", next6.amount);
            jSONObject9.put(str10, next6.categoryId);
            jSONObject9.put("accountId", next6.accountId);
            String str23 = str22;
            jSONObject9.put(str23, next6.note);
            String str24 = str10;
            String str25 = str20;
            jSONObject9.put(str25, next6.person);
            jSONObject9.put("place", next6.place);
            Iterator<Template> it10 = it9;
            String str26 = str21;
            String str27 = str4;
            String str28 = str16;
            jSONObject9.put(str28, next6.goalId);
            jSONObject9.put(str19, next6.description == null ? str11 : next6.description);
            jSONArray6.put(jSONObject9);
            str16 = str28;
            it9 = it10;
            str21 = str26;
            str4 = str27;
            str20 = str25;
            str22 = str23;
            str10 = str24;
        }
        String str29 = str22;
        String str30 = str20;
        jSONObject.put("templates", jSONArray6);
        JSONArray jSONArray7 = new JSONArray();
        Iterator<Loan> it11 = this.loans.iterator();
        while (it11.hasNext()) {
            Loan next7 = it11.next();
            JSONObject jSONObject10 = new JSONObject();
            jSONObject10.put("id", next7.id);
            jSONObject10.put(str30, next7.person);
            jSONObject10.put("direction", next7.direction);
            jSONObject10.put("amount", next7.amount);
            jSONObject10.put("repaid", next7.repaid);
            jSONObject10.put(str14, next7.currency);
            jSONObject10.put("accountId", next7.accountId);
            jSONObject10.put(str17, next7.date);
            jSONObject10.put(str29, next7.note);
            jSONObject10.put("linkedTxIds", next7.linkedTxIds);
            jSONArray7.put(jSONObject10);
        }
        jSONObject.put("loans", jSONArray7);
        return jSONObject;
    }

    void save() {
        invalidateCaches();
        try {
            FileOutputStream fileOutputStream = new FileOutputStream(dataFile());
            fileOutputStream.write(buildDataJson().toString().getBytes("UTF-8"));
            fileOutputStream.close();
        } catch (Exception e) {
            toast("Could not save data");
        }
    }

    Account accountById(long j) {
        Account found = accountByIdExact(j);
        if (found != null) return found;
        if (this.accounts.isEmpty()) {
            return null;
        }
        return this.accounts.get(0);
    }

    Category categoryById(long j) {
        if (categoryIdCache == null || categoryIdCache.size() != categories.size()) {
            categoryIdCache = new HashMap<>();
            for (Category c : categories) categoryIdCache.put(c.id, c);
        }
        return categoryIdCache.get(j);
    }

    Goal goalById(long j) {
        Iterator<Goal> it = this.goals.iterator();
        while (it.hasNext()) {
            Goal next = it.next();
            if (next.id == j) {
                return next;
            }
        }
        return null;
    }

    String txCurrency(Tx tx) {
        long j = tx.accountId;
        if ("transfer".equals(tx.type)) {
            j = tx.fromAccountId != 0 ? tx.fromAccountId : tx.toAccountId;
        }
        Account accountAccountById = accountById(j);
        return accountAccountById == null ? this.primaryCurrency : accountAccountById.currency;
    }

    double txEffectOnAccount(Tx tx, long j) {
        if ("transfer".equals(tx.type)) {
            double d = tx.fromAccountId == j ? 0.0d - tx.amount : 0.0d;
            return tx.toAccountId == j ? d + tx.amount : d;
        }
        if (tx.accountId != j) {
            return 0.0d;
        }
        return "income".equals(tx.type) ? tx.amount : -tx.amount;
    }

    double accountBalance(Account account) {
        String str = "acc|" + account.id;
        Double d = this.balanceCache.get(str);
        if (d != null) {
            return d.doubleValue();
        }
        double dTxEffectOnAccount = account.opening;
        Iterator<Tx> it = this.txs.iterator();
        while (it.hasNext()) {
            dTxEffectOnAccount += txEffectOnAccount(it.next(), account.id);
        }
        this.balanceCache.put(str, Double.valueOf(dTxEffectOnAccount));
        return dTxEffectOnAccount;
    }

    double balanceFor(String str) {
        Iterator<Account> it = this.accounts.iterator();
        double dAccountBalance = 0.0d;
        while (it.hasNext()) {
            Account next = it.next();
            if (str.equals(next.currency)) {
                dAccountBalance += accountBalance(next);
            }
        }
        return dAccountBalance;
    }

    double total(String str, String str2, String str3, String str4) {
        String str5 = str + "|" + str2 + "|" + str3 + "|" + str4;
        Double d = this.totalCache.get(str5);
        if (d != null) {
            return d.doubleValue();
        }
        Iterator<Tx> it = this.txs.iterator();
        double d2 = 0.0d;
        while (it.hasNext()) {
            Tx next = it.next();
            if (str.equals(next.type) && str2.equals(txCurrency(next)) && next.date.compareTo(str3) >= 0 && next.date.compareTo(str4) <= 0) {
                d2 += next.amount;
            }
        }
        this.totalCache.put(str5, Double.valueOf(d2));
        return d2;
    }

    String monthStart(String str) {
        return str.substring(0, 8) + "01";
    }

    String monthEnd(String str) {
        try {
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(new SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(str));
            calendar.set(5, calendar.getActualMaximum(5));
            return fmtDate(calendar.getTime());
        } catch (Exception e) {
            return str;
        }
    }

    String[] weekRange() {
        Calendar calendar = Calendar.getInstance();
        int i = calendar.get(7);
        calendar.add(5, i == 1 ? -6 : 2 - i);
        String strFmtDate = fmtDate(calendar.getTime());
        calendar.add(5, 6);
        return new String[]{strFmtDate, fmtDate(calendar.getTime())};
    }

    int catColor(Category category) {
        if (category == null) {
            return this.cAccent;
        }
        return this.palette[Math.abs(category.name.hashCode()) % this.palette.length];
    }

    String initials(String str) {
        String[] strArrSplit = str.trim().split("\\s+");
        return (strArrSplit.length == 0 || strArrSplit[0].length() == 0) ? "?" : strArrSplit.length == 1 ? strArrSplit[0].substring(0, 1).toUpperCase(Locale.US) : (strArrSplit[0].substring(0, 1) + strArrSplit[1].substring(0, 1)).toUpperCase(Locale.US);
    }

    File photoFile() {
        return new File(getFilesDir(), "profile.jpg");
    }

    void loadProfilePhoto() {
        this.profileBitmap = null;
        try {
            File filePhotoFile = photoFile();
            if (!filePhotoFile.exists() || filePhotoFile.length() <= 0) {
                return;
            }
            this.profileBitmap = BitmapFactory.decodeFile(filePhotoFile.getAbsolutePath());
        } catch (Exception e) {
            this.profileBitmap = null;
        }
    }

    Bitmap circularBitmap(Bitmap bitmap, int i) {
        Bitmap bitmapCreateBitmap = Bitmap.createBitmap(i, i, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(bitmapCreateBitmap);
        Path path = new Path();
        float f = i;
        float f2 = f / 2.0f;
        path.addCircle(f2, f2, f2, Path.Direction.CW);
        canvas.clipPath(path);
        float fMax = Math.max(f / bitmap.getWidth(), f / bitmap.getHeight());
        float width = bitmap.getWidth() * fMax;
        float height = bitmap.getHeight() * fMax;
        canvas.drawBitmap(bitmap, (Rect) null, new RectF((f - width) / 2.0f, (f - height) / 2.0f, (width + f) / 2.0f, (f + height) / 2.0f), new Paint(3));
        return bitmapCreateBitmap;
    }

    View profileAvatarView(int i) {
        if (this.profileBitmap != null) {
            ImageView imageView = new ImageView(this);
            imageView.setImageBitmap(circularBitmap(this.profileBitmap, dp(i)));
            imageView.setLayoutParams(lpM(dp(i), dp(i), 0, 0, 12, 0));
            imageView.setContentDescription("Profile photo");
            return imageView;
        }
        TextView textViewTv = tv(initials(this.profileName), Math.max(14, i / 3), true, -1);
        textViewTv.setGravity(17);
        GradientDrawable gradientDrawable = new GradientDrawable(GradientDrawable.Orientation.TL_BR, new int[]{-4954822, -10736097});
        gradientDrawable.setShape(1);
        textViewTv.setBackground(gradientDrawable);
        textViewTv.setLayoutParams(lpM(dp(i), dp(i), 0, 0, 12, 0));
        return textViewTv;
    }

    String greeting() {
        int hour = Calendar.getInstance().get(11);
        // Seed fixed per app open; daypart term lets it change morning->evening.
        return Logic.greetingFor(hour, greetingSeed + hour / 6);
    }

    void maybeShowWelcome() {
        if (!this.welcomeDone && !isFinishing()) {
            LinearLayout linearLayout = new LinearLayout(this);
            linearLayout.setOrientation(1);
            linearLayout.setPadding(dp(20), dp(8), dp(20), dp(4));
            ImageView imageViewLogoView = logoView(84);
            imageViewLogoView.setLayoutParams(lpM(dp(84), dp(84), 0, 0, 0, 10));
            linearLayout.addView(imageViewLogoView);
            linearLayout.addView(tv("Welcome to Hisaab", 22, true, this.cText));
            linearLayout.addView(tv("Your daily income, expenses and savings — fully offline, your data stays on your phone.", 14, false, this.cMuted));
            addSpacer(linearLayout, 14);
            linearLayout.addView(tv("Your name (optional)", 13, true, this.cMuted));
            final EditText editTextInput = input("e.g. Al Zaheer", "", 1);
            linearLayout.addView(editTextInput);
            Button buttonBtn = btn("📷  Add profile picture", this.cInput, this.cText);
            buttonBtn.setOnClickListener(new View.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.5
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    String strTrim = editTextInput.getText().toString().trim();
                    if (strTrim.length() > 0) {
                        MainActivity.this.profileName = strTrim;
                    }
                    MainActivity.this.onboardingPhotoPending = true;
                    MainActivity.this.save();
                    MainActivity.this.startPhotoPicker();
                }
            });
            linearLayout.addView(buttonBtn);
            addSpacer(linearLayout, 8);
            linearLayout.addView(tv("Moving from the old app? Restore your backup instead — everything comes back: entries, accounts, categories, photo and receipts.", 12, false, this.cMuted));
            final AlertDialog[] alertDialogArr = new AlertDialog[1];
            Button buttonBtn2 = btn("Restore backup", this.cInput, this.cText);
            buttonBtn2.setOnClickListener(new View.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.6
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    if (alertDialogArr[0] != null) {
                        alertDialogArr[0].dismiss();
                    }
                    MainActivity.this.startRestorePicker();
                }
            });
            linearLayout.addView(buttonBtn2);
            alertDialogArr[0] = builder().setView(linearLayout).setCancelable(false).setNegativeButton("Skip", new DialogInterface.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.8
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialogInterface, int i) {
                    MainActivity.this.onboardingMode();
                }
            }).setPositiveButton("Continue", new DialogInterface.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.7
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialogInterface, int i) {
                    String strTrim = editTextInput.getText().toString().trim();
                    if (strTrim.length() > 0) {
                        MainActivity.this.profileName = strTrim;
                    }
                    MainActivity.this.save();
                    MainActivity.this.onboardingMode();
                }
            }).show();
        }
    }

    void onboardingMode() {
        builder().setTitle("How many currencies?").setMessage("Single currency: one currency everywhere.\n\nDual currency: a main currency plus a second one — for example earning in one country and sending home to another.\n\nYou can change this later in Settings → Currency & Formats.").setCancelable(false).setNegativeButton("Single currency", new DialogInterface.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.10
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i) {
                MainActivity.this.onboardingPickMain(false);
            }
        }).setPositiveButton("Dual currency", new DialogInterface.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.9
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i) {
                MainActivity.this.onboardingPickMain(true);
            }
        }).show();
    }

    void onboardingPickMain(final boolean z) {
        showCurrencyPicker(z ? "Your main currency" : "Your currency", null, new CurrencyPick() { // from class: com.tracker.hisaab.MainActivity.11
            @Override // com.tracker.hisaab.MainActivity.CurrencyPick
            public void picked(final String str) {
                if (z) {
                    MainActivity.this.showCurrencyPicker("Your second currency", null, new CurrencyPick() { // from class: com.tracker.hisaab.MainActivity.11.1
                        @Override // com.tracker.hisaab.MainActivity.CurrencyPick
                        public void picked(String str2) {
                            if (str2.equals(str)) {
                                MainActivity.this.toast("Choose a different second currency");
                                MainActivity.this.onboardingPickMain(true);
                            } else {
                                MainActivity.this.finishOnboarding("dual", str, str2);
                            }
                        }
                    });
                } else {
                    MainActivity.this.finishOnboarding("single", str, null);
                }
            }
        });
    }

    void finishOnboarding(String str, String str2, String str3) {
        this.currencyMode = str;
        this.primaryCurrency = str2;
        this.secondaryCurrency = str3 != null ? str3 : str2;
        this.accounts.clear();
        addAccount("Cash", str2, 0.0d);
        addAccount("Bank", str2, 0.0d);
        if ("dual".equals(str)) {
            addAccount("Cash (" + str3 + ")", str3, 0.0d);
        }
        if (this.categories.isEmpty()) {
            seedCategories();
        }
        this.prefAccountsView = "carousel";
        this.welcomeDone = true;
        save();
        this.screen = "Home";
        show(this.screen);
        toast("Welcome to Hisaab");
    }

    String money0(String str, double d) {
        return moneyWhole(str, d);
    }

    LinearLayout.LayoutParams lp(int i, int i2) {
        return new LinearLayout.LayoutParams(i, i2);
    }

    LinearLayout.LayoutParams lpM(int i, int i2, int i3, int i4, int i5, int i6) {
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(i, i2);
        layoutParams.setMargins(dp(i3), dp(i4), dp(i5), dp(i6));
        return layoutParams;
    }

    TextView tv(String str, int i, boolean z, int i2) {
        TextView textView = new TextView(this);
        textView.setText(styled(str, i2, i));
        textView.setTextSize(i);
        textView.setTextColor(i2);
        if (z) {
            textView.setTypeface(Typeface.DEFAULT_BOLD);
        }
        return textView;
    }

    static Path svgPath(String str, float f, float f2) {
        Path path = new Path();
        Matcher matcher = Pattern.compile("([MmLlHhVvCcZz])|(-?\\d*\\.?\\d+(?:e[-+]?\\d+)?)").matcher(str);
        ArrayList arrayList = new ArrayList();
        while (matcher.find()) {
            arrayList.add(matcher.group(1) != null ? matcher.group(1) : Float.valueOf(matcher.group(2)));
        }
        int i = 0;
        char cCharAt = 0;
        float f3 = 0.0f;
        float f4 = 0.0f;
        float f5 = 0.0f;
        float f6 = 0.0f;
        while (i < arrayList.size()) {
            if (arrayList.get(i) instanceof String) {
                cCharAt = ((String) arrayList.get(i)).charAt(0);
                i++;
            }
            char c = cCharAt;
            if (c == 'Z' || c == 'z') {
                path.close();
                f3 = f5;
                f4 = f6;
                cCharAt = c;
            } else {
                boolean zIsLowerCase = Character.isLowerCase(c);
                char upperCase = Character.toUpperCase(c);
                if (upperCase == 'M' || upperCase == 'L') {
                    float fFloatValue = ((Float) arrayList.get(i)).floatValue();
                    float fFloatValue2 = ((Float) arrayList.get(i + 1)).floatValue();
                    i += 2;
                    if (zIsLowerCase) {
                        fFloatValue += f3;
                        fFloatValue2 += f4;
                    }
                    if (upperCase == 'M') {
                        path.moveTo(fFloatValue * f, fFloatValue2 * f2);
                        c = zIsLowerCase ? 'l' : 'L';
                        f6 = fFloatValue2;
                        f5 = fFloatValue;
                    } else {
                        path.lineTo(fFloatValue * f, fFloatValue2 * f2);
                    }
                    f4 = fFloatValue2;
                    cCharAt = c;
                    f3 = fFloatValue;
                } else if (upperCase == 'H') {
                    float fFloatValue3 = ((Float) arrayList.get(i)).floatValue();
                    i++;
                    if (zIsLowerCase) {
                        fFloatValue3 += f3;
                    }
                    path.lineTo(fFloatValue3 * f, f4 * f2);
                    f3 = fFloatValue3;
                    cCharAt = c;
                } else if (upperCase == 'V') {
                    float fFloatValue4 = ((Float) arrayList.get(i)).floatValue();
                    i++;
                    if (zIsLowerCase) {
                        fFloatValue4 += f4;
                    }
                    path.lineTo(f3 * f, fFloatValue4 * f2);
                    f4 = fFloatValue4;
                    cCharAt = c;
                } else {
                    if (upperCase != 'C') {
                        break;
                    }
                    float[] fArr = new float[6];
                    int i2 = 0;
                    for (int i3 = 6; i2 < i3; i3 = 6) {
                        fArr[i2] = ((Float) arrayList.get(i + i2)).floatValue();
                        i2++;
                    }
                    int i4 = i + 6;
                    float f7 = fArr[0] + (zIsLowerCase ? f3 : 0.0f);
                    float f8 = fArr[1] + (zIsLowerCase ? f4 : 0.0f);
                    float f9 = fArr[2] + (zIsLowerCase ? f3 : 0.0f);
                    float f10 = fArr[3] + (zIsLowerCase ? f4 : 0.0f);
                    float f11 = fArr[4];
                    if (!zIsLowerCase) {
                        f3 = 0.0f;
                    }
                    float f12 = f11 + f3;
                    float f13 = fArr[5];
                    if (!zIsLowerCase) {
                        f4 = 0.0f;
                    }
                    float f14 = f13 + f4;
                    path.cubicTo(f7 * f, f8 * f2, f9 * f, f10 * f2, f12 * f, f14 * f2);
                    cCharAt = c;
                    i = i4;
                    f3 = f12;
                    f4 = f14;
                }
            }
        }
        return path;
    }

    class CurrencySignDrawable extends Drawable {
        final int color;
        final int h;
        final boolean sar;
        final int w;

        CurrencySignDrawable(boolean z, int i, int i2) {
            this.sar = z;
            this.color = i;
            this.h = Math.max(8, i2);
            float f = this.h;
            this.w = Math.round(z ? (f * 1124.14f) / 1256.39f : f * 1.08f);
            setBounds(0, 0, this.w, this.h);
        }

        @Override // android.graphics.drawable.Drawable
        public void draw(Canvas canvas) {
            Paint paint = new Paint(1);
            paint.setColor(this.color);
            if (this.sar) {
                paint.setStyle(Paint.Style.FILL);
                float f = this.w / 1124.14f;
                float f2 = this.h / 1256.39f;
                canvas.drawPath(MainActivity.svgPath(MainActivity.SAR_PATH_1, f, f2), paint);
                canvas.drawPath(MainActivity.svgPath(MainActivity.SAR_PATH_2, f, f2), paint);
                return;
            }
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(Math.max(1.4f, this.h * 0.11f));
            paint.setStrokeCap(Paint.Cap.ROUND);
            float f3 = this.w * 0.24f;
            float f4 = this.w * 0.78f;
            float f5 = this.h * 0.06f;
            float f6 = this.h * 0.94f;
            Path path = new Path();
            path.moveTo(f3, f5);
            path.lineTo(this.w * 0.52f, f5);
            path.cubicTo(f4, f5 + (this.h * 0.08f), f4, f6 - (this.h * 0.08f), this.w * 0.52f, f6);
            path.lineTo(f3, f6);
            path.close();
            canvas.drawPath(path, paint);
            canvas.drawLine(this.w * 0.04f, this.h * 0.38f, this.w * 0.96f, this.h * 0.38f, paint);
            canvas.drawLine(this.w * 0.04f, this.h * 0.62f, this.w * 0.96f, this.h * 0.62f, paint);
        }

        @Override // android.graphics.drawable.Drawable
        public void setAlpha(int i) {
        }

        @Override // android.graphics.drawable.Drawable
        public void setColorFilter(ColorFilter colorFilter) {
        }

        @Override // android.graphics.drawable.Drawable
        public int getOpacity() {
            return -3;
        }

        @Override // android.graphics.drawable.Drawable
        public int getIntrinsicWidth() {
            return this.w;
        }

        @Override // android.graphics.drawable.Drawable
        public int getIntrinsicHeight() {
            return this.h;
        }
    }

    CharSequence styled(String str, int i, int i2) {
        if (str == null) {
            return "";
        }
        if (str.indexOf(8385) < 0 && str.indexOf(8387) < 0) {
            return str;
        }
        SpannableString spannableString = new SpannableString(str);
        int iRound = Math.round(i2 * getResources().getDisplayMetrics().scaledDensity * 0.92f);
        for (int i3 = 0; i3 < str.length(); i3++) {
            char cCharAt = str.charAt(i3);
            if (cCharAt == 8385 || cCharAt == 8387) {
                spannableString.setSpan(new ImageSpan(new CurrencySignDrawable(cCharAt == 8385, i, iRound), 1), i3, i3 + 1, 33);
            }
        }
        return spannableString;
    }

    GradientDrawable roundBg(int i, int i2) {
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setColor(i);
        gradientDrawable.setCornerRadius(dp(i2));
        return gradientDrawable;
    }

    LinearLayout card() {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        GradientDrawable gradientDrawableRoundBg = roundBg(this.cCard, 24);
        gradientDrawableRoundBg.setStroke(dp(1), this.cBorder);
        linearLayout.setBackground(gradientDrawableRoundBg);
        linearLayout.setElevation(dp(2));
        linearLayout.setPadding(dp(16), dp(14), dp(16), dp(14));
        linearLayout.setLayoutParams(lpM(-1, -2, 0, 0, 0, 12));
        return linearLayout;
    }

    LinearLayout hRow() {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(0);
        linearLayout.setGravity(16);
        return linearLayout;
    }

    Button btn(String str, int i, int i2) {
        Button button = new Button(this);
        button.setText(styled(str, i2, 15));
        button.setTextColor(i2);
        button.setBackground(roundBg(i, 14));
        button.setAllCaps(false);
        button.setPadding(dp(12), dp(8), dp(12), dp(8));
        button.setMinWidth(0);
        button.setMinimumWidth(0);
        button.setMinHeight(0);
        button.setMinimumHeight(0);
        button.setGravity(17);
        return button;
    }

    StateListDrawable pressedBg(int i, int i2, int i3) {
        StateListDrawable stateListDrawable = new StateListDrawable();
        stateListDrawable.addState(new int[]{android.R.attr.state_pressed}, roundBg(i2, i3));
        stateListDrawable.addState(new int[0], roundBg(i, i3));
        return stateListDrawable;
    }

    int mixColor(int i, int i2, float f) {
        float f2 = 1.0f - f;
        return Color.rgb((int) ((Color.red(i) * f2) + (Color.red(i2) * f)), (int) ((Color.green(i) * f2) + (Color.green(i2) * f)), (int) ((Color.blue(i) * f2) + (Color.blue(i2) * f)));
    }

    int iconTileDp() {
        if ("small".equals(this.prefIconSize)) {
            return 38;
        }
        return "large".equals(this.prefIconSize) ? 54 : 46;
    }

    int iconTileRadius(int i) {
        if ("square".equals(this.prefIconShape)) {
            return 4;
        }
        return "circle".equals(this.prefIconShape) ? i / 2 : Math.max(8, (i * 14) / 46);
    }

    TextView avatar(String str, int i) {
        int iIconTileDp = iconTileDp();
        TextView textViewTv = tv(initials(str), "small".equals(this.prefIconSize) ? 12 : "large".equals(this.prefIconSize) ? 16 : 14, true, this.dark ? mixColor(i, -1, 0.35f) : mixColor(i, -16777216, 0.25f));
        textViewTv.setGravity(17);
        textViewTv.setBackground(roundBg(this.dark ? mixColor(i, -14871536, 0.72f) : mixColor(i, -1, 0.82f), iconTileRadius(iIconTileDp)));
        textViewTv.setLayoutParams(lpM(dp(iIconTileDp), dp(iIconTileDp), 0, 0, 12, 0));
        return textViewTv;
    }

    TextView emojiTile(String str, String str2, int i) {
        int i2;
        boolean z = str != null && str.trim().length() > 0;
        int iIconTileDp = iconTileDp();
        if (z) {
            if ("small".equals(this.prefIconSize)) {
                i2 = 18;
            } else {
                i2 = "large".equals(this.prefIconSize) ? 26 : 22;
            }
        } else if ("small".equals(this.prefIconSize)) {
            i2 = 12;
        } else {
            i2 = "large".equals(this.prefIconSize) ? 16 : 14;
        }
        TextView textViewTv = tv(z ? str.trim() : initials(str2), i2, !z, this.dark ? mixColor(i, -1, 0.35f) : mixColor(i, -16777216, 0.25f));
        textViewTv.setGravity(17);
        textViewTv.setBackground(roundBg(this.dark ? mixColor(i, -14871536, 0.72f) : mixColor(i, -1, 0.82f), iconTileRadius(iIconTileDp)));
        textViewTv.setLayoutParams(lpM(dp(iIconTileDp), dp(iIconTileDp), 0, 0, 12, 0));
        return textViewTv;
    }

    View iconTileView(String slug,int sizeDp){
        TextView t=tv(Logic.iconGlyph(slug),Math.max(14,sizeDp*22/46),false,Logic.iconInk(slug));
        t.setGravity(Gravity.CENTER);
        int bg=Logic.iconBg(slug);
        if(dark) bg=mixColor(bg,0xFF1D1410,0.55f);
        t.setBackground(roundBg(bg,iconTileRadius(sizeDp)));
        t.setLayoutParams(lpM(dp(sizeDp),dp(sizeDp),0,0,12,0));
        return t;
    }
    android.graphics.drawable.Drawable iconChipDrawable(String slug,int sizeDp){
        int px=dp(sizeDp);
        Bitmap bm=Bitmap.createBitmap(px,px,Bitmap.Config.ARGB_8888);
        Canvas cv=new Canvas(bm);
        Paint bgPaint=new Paint(Paint.ANTI_ALIAS_FLAG);
        int bg=Logic.iconBg(slug); if(dark) bg=mixColor(bg,0xFF1D1410,0.55f);
        bgPaint.setColor(bg);
        cv.drawRoundRect(new RectF(0,0,px,px),px*0.3f,px*0.3f,bgPaint);
        Paint tp=new Paint(Paint.ANTI_ALIAS_FLAG);
        tp.setColor(Logic.iconInk(slug)); tp.setTextAlign(Paint.Align.CENTER);
        tp.setTextSize(px*0.52f);
        Paint.FontMetrics fm=tp.getFontMetrics();
        cv.drawText(Logic.iconGlyph(slug),px/2f,px/2f-(fm.ascent+fm.descent)/2f,tp);
        android.graphics.drawable.BitmapDrawable dr=
            new android.graphics.drawable.BitmapDrawable(getResources(),bm);
        dr.setBounds(0,0,px,px);
        return dr;
    }
    View categoryAvatar(Category c){
        if(c==null) return emojiTile("\uD83C\uDFF7\uFE0F","Other",cAccent);
        String e=c.emoji!=null?c.emoji.trim():"";
        if(e.startsWith("icon:")){
            String slug=e.substring(5);
            if(Logic.isLibraryIcon(slug)){
                View v=iconTileView(slug,iconTileDp());
                v.setContentDescription(c.name+" icon");
                return v;
            }
            int resId=getResources().getIdentifier("cat_"+slug,"drawable",getPackageName());
            if(resId!=0){
                int sz=iconTileDp();
                ImageView iv=new ImageView(this);
                iv.setImageResource(resId);
                iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
                iv.setContentDescription(c.name+" icon");
                iv.setLayoutParams(lpM(dp(sz),dp(sz),0,0,12,0));
                return iv;
            }
        }
        if(e.length()==0) e=Logic.defaultCategoryEmoji(c.name,c.type);
        return emojiTile(e,c.name,catColor(c));
    }

    TextView accountAvatar(Account account) {
        if (account == null) {
            return emojiTile("👛", "Account", this.cAccent);
        }
        return emojiTile(accEmoji(account), account.name, this.cAccent);
    }

    String catEmoji(Category category) {
        if (category == null) {
            return "🏷️";
        }
        String strTrim = category.emoji != null ? category.emoji.trim() : "";
        return strTrim.startsWith("icon:") ? "" : strTrim.length() > 0 ? strTrim : Logic.defaultCategoryEmoji(category.name, category.type);
    }

    String accEmoji(Account account) {
        if (account == null) return "👛";
        String e = account.emoji == null ? "" : account.emoji.trim();
        if (e.startsWith("icon:")) return Logic.iconGlyph(e.substring(5));
        return e.length() <= 0 ? Logic.defaultAccountEmoji(account.name, account.currency) : e;
    }

    Category categoryByName(String str) {
        if (str == null) {
            return null;
        }
        Iterator<Category> it = this.categories.iterator();
        while (it.hasNext()) {
            Category next = it.next();
            if (next.name.equalsIgnoreCase(str)) {
                return next;
            }
        }
        return null;
    }

    Bitmap logoBitmap(int i) {
        try {
            Bitmap bitmapDecodeResource = BitmapFactory.decodeResource(getResources(), R.drawable.logo);
            if (bitmapDecodeResource == null) {
                return null;
            }
            // v3.5: logo.png has a transparent background; no clip/background
            // is added here so the active theme shows through everywhere.
            return Bitmap.createScaledBitmap(bitmapDecodeResource, i, i, true);
        } catch (Exception e) {
            return null;
        }
    }

    ImageView logoView(int i) {
        ImageView imageView = new ImageView(this);
        Bitmap bitmapLogoBitmap = logoBitmap(dp(i));
        if (bitmapLogoBitmap != null) {
            imageView.setImageBitmap(bitmapLogoBitmap);
        }
        imageView.setScaleType(ImageView.ScaleType.FIT_CENTER);
        imageView.setContentDescription("Hisaab logo");
        imageView.setLayoutParams(lpM(dp(i), dp(i), 0, 0, 10, 0));
        return imageView;
    }

    void showSplash() {
        this.splashShown = true;
        final FrameLayout frameLayout = new FrameLayout(this);
        frameLayout.setBackgroundColor(this.cBg);
        frameLayout.setClickable(true);
        frameLayout.setFocusable(true);
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setGravity(17);
        final ImageView imageViewLogoView = logoView(150);
        imageViewLogoView.setLayoutParams(lpM(dp(150), dp(150), 0, 0, 0, 18));
        linearLayout.addView(imageViewLogoView);
        TextView textViewTv = tv("Hisaab", 34, true, this.cText);
        textViewTv.setGravity(17);
        linearLayout.addView(textViewTv);
        TextView textViewTv2 = tv("Your daily hisaab · every currency", 15, false, this.cMuted);
        textViewTv2.setGravity(17);
        textViewTv2.setPadding(0, dp(6), 0, 0);
        linearLayout.addView(textViewTv2);
        FrameLayout.LayoutParams layoutParams = new FrameLayout.LayoutParams(-2, -2);
        layoutParams.gravity = 17;
        frameLayout.addView(linearLayout, layoutParams);
        final ViewGroup viewGroup = (ViewGroup) findViewById(android.R.id.content);
        this.splashOverlay = frameLayout;
        viewGroup.addView(frameLayout, new ViewGroup.LayoutParams(-1, -1));
        imageViewLogoView.setAlpha(0.0f);
        imageViewLogoView.setScaleX(0.72f);
        imageViewLogoView.setScaleY(0.72f);
        imageViewLogoView.setTranslationY(dp(24));
        textViewTv.setAlpha(0.0f);
        textViewTv.setTranslationY(dp(14));
        textViewTv2.setAlpha(0.0f);
        imageViewLogoView.animate().alpha(1.0f).scaleX(1.04f).scaleY(1.04f).translationY(0.0f).setDuration(650L).setInterpolator(new DecelerateInterpolator()).withEndAction(new Runnable() { // from class: com.tracker.hisaab.MainActivity.12
            @Override // java.lang.Runnable
            public void run() {
                imageViewLogoView.animate().scaleX(1.0f).scaleY(1.0f).setDuration(350L).setInterpolator(new DecelerateInterpolator()).start();
            }
        }).start();
        textViewTv.animate().alpha(1.0f).translationY(0.0f).setDuration(550L).setStartDelay(280L).setInterpolator(new DecelerateInterpolator()).start();
        textViewTv2.animate().alpha(1.0f).setDuration(550L).setStartDelay(500L).start();
        final boolean[] zArr = {false};
        final Runnable runnable = new Runnable() { // from class: com.tracker.hisaab.MainActivity.13
            @Override // java.lang.Runnable
            public void run() {
                if (zArr[0]) {
                    return;
                }
                zArr[0] = true;
                frameLayout.animate().alpha(0.0f).setDuration(320L).setInterpolator(new DecelerateInterpolator()).withEndAction(new Runnable() { // from class: com.tracker.hisaab.MainActivity.13.1
                    @Override // java.lang.Runnable
                    public void run() {
                        try {
                            viewGroup.removeView(frameLayout);
                        } catch (Exception e) {
                        }
                        if (MainActivity.this.splashOverlay == frameLayout) {
                            MainActivity.this.splashOverlay = null;
                        }
                        MainActivity.this.maybeShowWelcome();
                    }
                }).start();
            }
        };
        this.splashRunnable = runnable;
        this.splashHandler = new Handler(Looper.getMainLooper());
        this.splashHandler.postDelayed(runnable, 2000L);
        frameLayout.setOnClickListener(new View.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.14
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                if (MainActivity.this.splashHandler != null && MainActivity.this.splashRunnable != null) {
                    MainActivity.this.splashHandler.removeCallbacks(MainActivity.this.splashRunnable);
                }
                runnable.run();
            }
        });
    }

    void showEmojiPicker(String str, final EmojiPick emojiPick) {
        int i;
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        int i2 = 8;
        linearLayout.setPadding(dp(16), dp(8), dp(16), 0);
        linearLayout.addView(tv("Pick an icon, or type/paste any emoji below.", 13, false, this.cMuted));
        addSpacer(linearLayout, 8);
        final EditText editTextInput = input("Type any emoji", str == null ? "" : str, 1);
        ScrollView scrollView = new ScrollView(this);
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(1);
        final AlertDialog[] alertDialogArr = new AlertDialog[1];
        for (int i3 = 0; i3 < EMOJI_CHOICES.length; i3 += 6) {
            LinearLayout linearLayoutHRow = hRow();
            for (int i4 = i3; i4 < Math.min(i3 + 6, EMOJI_CHOICES.length); i4++) {
                final String str2 = EMOJI_CHOICES[i4];
                Button buttonBtn = btn(str2, str2.equals(str) ? this.cPeach : this.cInput, this.cText);
                buttonBtn.setTextSize(22.0f);
                buttonBtn.setPadding(0, dp(8), 0, dp(8));
                buttonBtn.setBackground(rippleBg(str2.equals(str) ? this.cPeach : this.cInput, 14));
                buttonBtn.setOnClickListener(new View.OnClickListener() {
                    @Override
                    public void onClick(View view) {
                        if (alertDialogArr[0] != null) {
                            alertDialogArr[0].dismiss();
                        }
                        emojiPick.picked(str2);
                    }
                });
                LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, -2, 1.0f);
                layoutParams.setMargins(dp(3), 0, dp(3), dp(6));
                linearLayoutHRow.addView(buttonBtn, layoutParams);
            }
            linearLayout2.addView(linearLayoutHRow);
        }
        scrollView.addView(linearLayout2);
        scrollView.setLayoutParams(new LinearLayout.LayoutParams(-1, dp(300)));
        linearLayout.addView(scrollView);
        linearLayout.addView(editTextInput);
        alertDialogArr[0] = builder().setTitle("Choose icon").setView(linearLayout).setNegativeButton("Cancel", (DialogInterface.OnClickListener) null).setNeutralButton("No icon", new DialogInterface.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.17
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i6) {
                emojiPick.picked("");
            }
        }).setPositiveButton("Use typed", new DialogInterface.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.16
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i6) {
                emojiPick.picked(editTextInput.getText().toString().trim());
            }
        }).show();
    }

    /** Icon library picker: pastel tile icons (60+) plus emoji choices. */
    void showIconLibraryPicker(final String current,final EmojiPick cb){
        LinearLayout form=new LinearLayout(this); form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(dp(16),dp(8),dp(16),0);
        ScrollView sv=new ScrollView(this);
        LinearLayout box=new LinearLayout(this); box.setOrientation(LinearLayout.VERTICAL);
        box.addView(tv("Category icons",14,true,cText)); addSpacer(box,6);
        final AlertDialog[] holder=new AlertDialog[1];
        for(int r0=0;r0<Logic.ICON_LIBRARY.length;r0+=5){
            LinearLayout row=hRow();
            for(int i=r0;i<Math.min(r0+5,Logic.ICON_LIBRARY.length);i++){
                final String slug=Logic.ICON_LIBRARY[i][0];
                String label=Logic.ICON_LIBRARY[i][1];
                boolean sel=("icon:"+slug).equals(current);
                LinearLayout tile=new LinearLayout(this); tile.setOrientation(LinearLayout.VERTICAL);
                tile.setGravity(Gravity.CENTER);
                View iv=iconTileView(slug,46);
                iv.setLayoutParams(lpM(dp(46),dp(46),0,0,0,2));
                if(sel){
                    GradientDrawable ring=roundBg(Color.TRANSPARENT,16);
                    ring.setStroke(dp(3),cAccent);
                    tile.setBackground(ring);
                }
                tile.addView(iv);
                TextView lab=tv(label,9,sel,cMuted); lab.setGravity(Gravity.CENTER);
                lab.setMaxLines(1); lab.setEllipsize(android.text.TextUtils.TruncateAt.END);
                tile.addView(lab);
                tile.setContentDescription(label+" icon"+(sel?", selected":""));
                tile.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){
                    if(holder[0]!=null) holder[0].dismiss();
                    cb.picked("icon:"+slug);
                }});
                LinearLayout.LayoutParams tlp=new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT,1f);
                tlp.setMargins(dp(2),0,dp(2),6);
                tile.setLayoutParams(tlp);
                row.addView(tile);
            }
            box.addView(row);
        }
        addSpacer(box,8);
        box.addView(tv("Or pick an emoji",14,true,cText)); addSpacer(box,6);
        for(int r0=0;r0<EMOJI_CHOICES.length;r0+=6){
            LinearLayout row=hRow();
            for(int i=r0;i<Math.min(r0+6,EMOJI_CHOICES.length);i++){
                final String em=EMOJI_CHOICES[i];
                Button b=btn(em,em.equals(current)?cPeach:cInput,cText);
                b.setTextSize(22); b.setPadding(0,dp(8),0,dp(8));
                b.setBackground(rippleBg(em.equals(current)?cPeach:cInput,14));
                b.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){
                    if(holder[0]!=null) holder[0].dismiss();
                    cb.picked(em);
                }});
                LinearLayout.LayoutParams blp=new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT,1f);
                blp.setMargins(dp(3),0,dp(3),dp(6));
                row.addView(b,blp);
            }
            box.addView(row);
        }
        final EditText custom=input("Type any emoji",
            current!=null&&!current.startsWith("icon:")?current:"",
            InputType.TYPE_CLASS_TEXT);
        box.addView(custom);
        sv.addView(box);
        sv.setLayoutParams(new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,dp(420)));
        form.addView(sv);
        holder[0]=builder().setTitle("Choose icon").setView(form)
            .setNegativeButton("Cancel",null)
            .setNeutralButton("No icon",new DialogInterface.OnClickListener(){
                public void onClick(DialogInterface d,int w){ cb.picked(""); }})
            .setPositiveButton("Use typed",new DialogInterface.OnClickListener(){
                public void onClick(DialogInterface d,int w){
                    cb.picked(custom.getText().toString().trim()); }})
            .show();
    }
    String iconChoiceLabel(String v){
        if(v==null||v.trim().length()==0) return "Pick icon";
        if(v.startsWith("icon:")) return Logic.iconGlyph(v.substring(5));
        return v;
    }
    /** Icon selector row for edit dialogs; holder[0] is emoji or icon:<slug>. */
    String[] emojiSelectorRow(LinearLayout form,String label,String initial){
        final String[] cur={initial==null?"":initial};
        form.addView(tv(label,13,true,cMuted));
        LinearLayout row=hRow();
        final Button pick=btn(iconChoiceLabel(cur[0]),cInput,cText);
        pick.setTextSize(cur[0].length()>0?24:14);
        pick.setBackground(rippleBg(cInput,14));
        pick.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){
            showIconLibraryPicker(cur[0],new EmojiPick(){ public void picked(String em){
                cur[0]=em;
                pick.setText(iconChoiceLabel(em));
                pick.setTextSize(em.length()>0?24:14);
            }});
        }});
        row.addView(pick,new LinearLayout.LayoutParams(dp(96),ViewGroup.LayoutParams.WRAP_CONTENT));
        TextView hint=tv("  Tap to change icon",12,false,cMuted);
        row.addView(hint);
        form.addView(row); addSpacer(form,8);
        return cur;
    }

    RippleDrawable rippleBg(int i, int i2) {
        return new RippleDrawable(ColorStateList.valueOf(this.dark ? 872415231 : 570425344), roundBg(i, i2), roundBg(-1, i2));
    }

    void makeTappable(View view, int i, int i2) {
        view.setBackground(rippleBg(i, i2));
        view.setClickable(true);
        view.setFocusable(true);
    }

    void animateIn(View view) {
        animateIn(view, 0L);
    }

    void animateIn(View view, long j) {
        view.setAlpha(0.0f);
        view.setTranslationY(dp(16));
        view.animate().alpha(1.0f).translationY(0.0f).setDuration(360L).setStartDelay(j).setInterpolator(new DecelerateInterpolator()).start();
    }

    void staggerIn(LinearLayout linearLayout) {
        int iMin = Math.min(linearLayout.getChildCount(), 14);
        for (int i = 0; i < iMin; i++) {
            animateIn(linearLayout.getChildAt(i), i * 40);
        }
    }

    void countUp(final TextView textView, final String str, final double d) {
        if (this.hideAmounts) {
            textView.setText(styled(money(str, d), textView.getCurrentTextColor(), 42));
            return;
        }
        ValueAnimator valueAnimatorOfFloat = ValueAnimator.ofFloat(0.0f, 1.0f);
        valueAnimatorOfFloat.setDuration(450L);
        valueAnimatorOfFloat.setInterpolator(new DecelerateInterpolator());
        valueAnimatorOfFloat.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.tracker.hisaab.MainActivity.19
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public void onAnimationUpdate(ValueAnimator valueAnimator) {
                textView.setText(MainActivity.this.styled(MainActivity.this.money(str, d * ((Float) valueAnimator.getAnimatedValue()).floatValue()), textView.getCurrentTextColor(), 42));
            }
        });
        valueAnimatorOfFloat.start();
    }

    String curMonthKey() {
        return today().substring(0, 7);
    }

    String monthKeyAdd(String str, int i) {
        try {
            Calendar calendar = Calendar.getInstance();
            calendar.setTime(new SimpleDateFormat("yyyy-MM", Locale.US).parse(str));
            calendar.add(2, i);
            return new SimpleDateFormat("yyyy-MM", Locale.US).format(calendar.getTime());
        } catch (Exception e) {
            return str;
        }
    }

    String[] monthRangeOf(String str) {
        String str2 = str + "-01";
        return new String[]{monthStart(str2), monthEnd(str2)};
    }

    String monthLabel(String str, boolean z) {
        try {
            return new SimpleDateFormat(z ? "MMM yy" : "MMMM", Locale.US).format(new SimpleDateFormat("yyyy-MM", Locale.US).parse(str));
        } catch (Exception e) {
            return str;
        }
    }

    Double pctChange(double d, double d2) {
        if (d2 == 0.0d) {
            return null;
        }
        return Double.valueOf(((d - d2) / Math.abs(d2)) * 100.0d);
    }

    String pctText(Double d) {
        if (d == null) {
            return "—";
        }
        double dDoubleValue = d.doubleValue();
        return (dDoubleValue >= 0.0d ? "↗ " : "↘ ") + String.format(Locale.US, "%.0f%%", Double.valueOf(Math.abs(dDoubleValue)));
    }

    double balanceAsOf(String str, String str2) {
        String str3 = "asof|" + str + "|" + str2;
        Double d = this.balanceCache.get(str3);
        if (d != null) {
            return d.doubleValue();
        }
        Iterator<Account> it = this.accounts.iterator();
        double d2 = 0.0d;
        while (it.hasNext()) {
            Account next = it.next();
            if (str.equals(next.currency)) {
                double dTxEffectOnAccount = next.opening;
                Iterator<Tx> it2 = this.txs.iterator();
                while (it2.hasNext()) {
                    Tx next2 = it2.next();
                    if (next2.date.compareTo(str2) <= 0) {
                        dTxEffectOnAccount += txEffectOnAccount(next2, next.id);
                    }
                }
                d2 += dTxEffectOnAccount;
            }
        }
        this.balanceCache.put(str3, Double.valueOf(d2));
        return d2;
    }

    String otherCurrency() {
        if ("single".equals(this.currencyMode)) {
            return null;
        }
        if (this.secondaryCurrency != null && !this.secondaryCurrency.equals(this.primaryCurrency)) {
            return this.secondaryCurrency;
        }
        ArrayList<String> arrayListOtherCurrenciesInUse = otherCurrenciesInUse();
        if (arrayListOtherCurrenciesInUse.isEmpty()) {
            return null;
        }
        return arrayListOtherCurrenciesInUse.get(0);
    }

    TextView sectionTitle(String str) {
        TextView textViewTv = tv(str, 18, true, this.cText);
        textViewTv.setPadding(dp(2), dp(6), 0, dp(8));
        return textViewTv;
    }

    // v3.7: profile picture only on Home (empty title). Every other
    // screen header is title + logo (logo tap = shortcuts/Settings menu);
    // Accounts/Reports/Transactions use sticky headers instead (below).
    LinearLayout screenHeader(String title){
        LinearLayout h=hRow(); h.setPadding(0,dp(4),0,dp(10));
        if(title==null||title.length()==0){
            View av=profileAvatarView(46);
            av.setLayoutParams(lpM(dp(46),dp(46),0,0,12,0));
            av.setContentDescription("Profile. Tap to change name or photo.");
            av.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){
                openProfileFromHeader(); }});
            h.addView(av);
            h.addView(new View(this),new LinearLayout.LayoutParams(0,1,1f));
        }else{
            TextView t=tv(title,24,true,cText);
            t.setMaxLines(1); t.setEllipsize(TextUtils.TruncateAt.END);
            h.addView(t,new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f));
        }
        h.addView(logoMenuView(44));
        return h;
    }

    ImageView logoMenuView(int size){
        ImageView mark=logoView(size);
        mark.setLayoutParams(lpM(dp(size),dp(size),0,0,0,0));
        mark.setContentDescription("Hisaab menu. Shortcuts and Settings.");
        mark.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){
            showProfileSheet(); }});
        return mark;
    }

    // v3.7: fixed header above the scrolling content (theme background;
    // the shell already applies window insets, so it is inset-safe).
    void setStickyHeader(View row){
        if(stickyHeader==null) return;
        stickyHeader.removeAllViews();
        stickyHeader.setBackgroundColor(cBg);
        stickyHeader.setPadding(dp(16),dp(8),dp(16),dp(6));
        stickyHeader.addView(row);
        stickyHeader.setVisibility(0);
    }
    void addStickyHeaderRow(View row){
        if(stickyHeader==null) return;
        stickyHeader.addView(row);
        stickyHeader.setVisibility(0);
    }

    // Small line icons drawn in the theme colour (search/export/download/
    // close/calendar/document), matching the reference screenshots.
    class LineIconView extends View {
        final String kind; final int color; final boolean filled;
        LineIconView(String kind,int color){ this(kind,color,false); }
        LineIconView(String kind,int color,boolean filled){
            super(MainActivity.this); this.kind=kind; this.color=color;
            this.filled=filled;
        }
        @Override protected void onDraw(Canvas canvas){
            Paint paint=new Paint(1);
            paint.setColor(color);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(Math.max(2f,dp(2)));
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
            float w=getWidth(), h=getHeight(), cx=w/2f, cy=h/2f;
            float u=Math.min(w,h);
            if("search".equals(kind)){
                canvas.drawCircle(cx-u*0.08f,cy-u*0.08f,u*0.30f,paint);
                canvas.drawLine(cx+u*0.14f,cy+u*0.14f,cx+u*0.38f,cy+u*0.38f,paint);
            }else if("export".equals(kind)){
                // tray with an up arrow (share/export)
                Path box=new Path();
                box.moveTo(cx-u*0.34f,cy-u*0.02f);
                box.lineTo(cx-u*0.34f,cy+u*0.36f);
                box.lineTo(cx+u*0.34f,cy+u*0.36f);
                box.lineTo(cx+u*0.34f,cy-u*0.02f);
                canvas.drawPath(box,paint);
                canvas.drawLine(cx,cy+u*0.18f,cx,cy-u*0.38f,paint);
                canvas.drawLine(cx-u*0.18f,cy-u*0.20f,cx,cy-u*0.40f,paint);
                canvas.drawLine(cx+u*0.18f,cy-u*0.20f,cx,cy-u*0.40f,paint);
            }else if("download".equals(kind)){
                canvas.drawLine(cx,cy-u*0.38f,cx,cy+u*0.16f,paint);
                canvas.drawLine(cx-u*0.18f,cy-u*0.02f,cx,cy+u*0.18f,paint);
                canvas.drawLine(cx+u*0.18f,cy-u*0.02f,cx,cy+u*0.18f,paint);
                Path tray=new Path();
                tray.moveTo(cx-u*0.36f,cy+u*0.24f);
                tray.lineTo(cx-u*0.36f,cy+u*0.40f);
                tray.lineTo(cx+u*0.36f,cy+u*0.40f);
                tray.lineTo(cx+u*0.36f,cy+u*0.24f);
                canvas.drawPath(tray,paint);
            }else if("close".equals(kind)){
                canvas.drawLine(cx-u*0.26f,cy-u*0.26f,cx+u*0.26f,cy+u*0.26f,paint);
                canvas.drawLine(cx+u*0.26f,cy-u*0.26f,cx-u*0.26f,cy+u*0.26f,paint);
            }else if("calendar".equals(kind)){
                canvas.drawRoundRect(new RectF(cx-u*0.36f,cy-u*0.32f,
                    cx+u*0.36f,cy+u*0.38f),u*0.08f,u*0.08f,paint);
                canvas.drawLine(cx-u*0.36f,cy-u*0.10f,cx+u*0.36f,cy-u*0.10f,paint);
                canvas.drawLine(cx-u*0.18f,cy-u*0.44f,cx-u*0.18f,cy-u*0.24f,paint);
                canvas.drawLine(cx+u*0.18f,cy-u*0.44f,cx+u*0.18f,cy-u*0.24f,paint);
                Paint dot=new Paint(1); dot.setColor(color);
                dot.setStyle(Paint.Style.FILL);
                canvas.drawCircle(cx-u*0.16f,cy+u*0.10f,u*0.045f,dot);
                canvas.drawCircle(cx+u*0.02f,cy+u*0.10f,u*0.045f,dot);
                canvas.drawCircle(cx-u*0.16f,cy+u*0.26f,u*0.045f,dot);
            }else if("doc".equals(kind)){
                Path page=new Path();
                page.moveTo(cx-u*0.28f,cy-u*0.40f);
                page.lineTo(cx+u*0.10f,cy-u*0.40f);
                page.lineTo(cx+u*0.30f,cy-u*0.20f);
                page.lineTo(cx+u*0.30f,cy+u*0.40f);
                page.lineTo(cx-u*0.28f,cy+u*0.40f);
                page.close();
                canvas.drawPath(page,paint);
                Path fold=new Path();
                fold.moveTo(cx+u*0.10f,cy-u*0.40f);
                fold.lineTo(cx+u*0.10f,cy-u*0.20f);
                fold.lineTo(cx+u*0.30f,cy-u*0.20f);
                canvas.drawPath(fold,paint);
                Paint tp=new Paint(1); tp.setColor(color);
                tp.setTextAlign(Paint.Align.CENTER);
                tp.setTypeface(Typeface.DEFAULT_BOLD);
                tp.setTextSize(u*0.30f);
                canvas.drawText("PDF",cx+u*0.01f,cy+u*0.24f,tp);
            }else if("radio".equals(kind)){
                canvas.drawCircle(cx,cy,u*0.34f,paint);
                if(filled){
                    Paint dot=new Paint(1); dot.setColor(color);
                    dot.setStyle(Paint.Style.FILL);
                    canvas.drawCircle(cx,cy,u*0.17f,dot);
                }
            }
        }
    }

    View iconBtn(String kind,String desc,int color,View.OnClickListener listener){
        FrameLayout f=new FrameLayout(this);
        f.setLayoutParams(lpM(dp(44),dp(44),0,0,0,0));
        f.setBackground(rippleBg(0,22));
        f.setClickable(true); f.setFocusable(true);
        f.setContentDescription(desc);
        LineIconView icon=new LineIconView(kind,color);
        FrameLayout.LayoutParams ilp=new FrameLayout.LayoutParams(dp(26),dp(26));
        ilp.gravity=Gravity.CENTER;
        f.addView(icon,ilp);
        if(listener!=null) f.setOnClickListener(listener);
        return f;
    }

    // Amount text that ignores hide-amounts (statement/PDF always show
    // the real figures, like the PDF did before v3.7).
    String plainMoney(String cur,double amt){
        return (amt<0?"-":"")+symbol(cur)+" "
            +Logic.formatAmount(Math.abs(amt),prefDecimals);
    }
    // Statement style: "+ <symbol> 800.00" / "<symbol> 300.00-" (trailing
    // minus, as in the reference statement).
    String statementAmountText(String cur,double signed){
        if(signed>0) return "+ "+plainMoney(cur,signed);
        if(signed<0) return plainMoney(cur,-signed)+"\u2212";
        return plainMoney(cur,0);
    }

    void animateFrac(final View view, final FracSetter fracSetter) {
        final ValueAnimator valueAnimatorOfFloat = ValueAnimator.ofFloat(0.0f, 1.0f);
        valueAnimatorOfFloat.setDuration(540L);
        valueAnimatorOfFloat.setInterpolator(new DecelerateInterpolator());
        valueAnimatorOfFloat.addUpdateListener(new ValueAnimator.AnimatorUpdateListener() { // from class: com.tracker.hisaab.MainActivity.22
            @Override // android.animation.ValueAnimator.AnimatorUpdateListener
            public void onAnimationUpdate(ValueAnimator valueAnimator) {
                fracSetter.set(((Float) valueAnimator.getAnimatedValue()).floatValue());
                view.invalidate();
            }
        });
        view.post(new Runnable() { // from class: com.tracker.hisaab.MainActivity.23
            @Override // java.lang.Runnable
            public void run() {
                valueAnimatorOfFloat.start();
            }
        });
    }

    class SegmentedBarView extends View {
        final ArrayList<Integer> cols;
        float frac;
        final Paint paint;
        final ArrayList<Double> vals;

        SegmentedBarView(ArrayList<Double> arrayList, ArrayList<Integer> arrayList2) {
            super(MainActivity.this);
            this.paint = new Paint(1);
            this.frac = 0.0f;
            this.vals = arrayList;
            this.cols = arrayList2;
            MainActivity.this.animateFrac(this, new FracSetter() { // from class: com.tracker.hisaab.MainActivity.SegmentedBarView.1
                @Override // com.tracker.hisaab.MainActivity.FracSetter
                public void set(float f) {
                    SegmentedBarView.this.frac = f;
                }
            });
        }

        @Override // android.view.View
        protected void onMeasure(int i, int i2) {
            setMeasuredDimension(View.MeasureSpec.getSize(i), MainActivity.this.dp(64));
        }

        @Override // android.view.View
        protected void onDraw(Canvas canvas) {
            Iterator<Double> it = this.vals.iterator();
            double dDoubleValue = 0.0d;
            while (it.hasNext()) {
                dDoubleValue += it.next().doubleValue();
            }
            if (dDoubleValue <= 0.0d) {
                this.paint.setColor(MainActivity.this.cInput);
                canvas.drawRoundRect(new RectF(0.0f, 0.0f, getWidth(), getHeight()), MainActivity.this.dp(14), MainActivity.this.dp(14), this.paint);
                return;
            }
            float fDp = MainActivity.this.dp(4);
            float f = 0.0f;
            for (int i = 0; i < this.vals.size(); i++) {
                float width = (float) (((getWidth() * this.frac) * this.vals.get(i).doubleValue()) / dDoubleValue);
                if (i < this.vals.size() - 1) {
                    width -= fDp;
                }
                if (width < MainActivity.this.dp(6)) {
                    width = MainActivity.this.dp(6);
                }
                this.paint.setColor(this.cols.get(i).intValue());
                canvas.drawRoundRect(new RectF(f, 0.0f, Math.min(getWidth(), f + width), getHeight()), MainActivity.this.dp(12), MainActivity.this.dp(12), this.paint);
                f += width + fDp;
                if (f >= getWidth()) {
                    return;
                }
            }
        }
    }

    class WeekBarsView extends View {
        float frac;
        final Paint paint;
        final int todayIdx;
        final double[] vals;

        WeekBarsView(double[] dArr, int i) {
            super(MainActivity.this);
            this.paint = new Paint(1);
            this.frac = 0.0f;
            this.vals = dArr;
            this.todayIdx = i;
            MainActivity.this.animateFrac(this, new FracSetter() { // from class: com.tracker.hisaab.MainActivity.WeekBarsView.1
                @Override // com.tracker.hisaab.MainActivity.FracSetter
                public void set(float f) {
                    WeekBarsView.this.frac = f;
                }
            });
        }

        @Override // android.view.View
        protected void onMeasure(int i, int i2) {
            setMeasuredDimension(View.MeasureSpec.getSize(i), MainActivity.this.dp(74));
        }

        @Override // android.view.View
        protected void onDraw(Canvas canvas) {
            double d = 0.0d;
            int i = 0;
            double dMax = 0.0d;
            for (double d2 : this.vals) {
                dMax = Math.max(dMax, d2);
            }
            float width = getWidth() / 7.0f;
            float f = 0.52f * width;
            float height = getHeight() - MainActivity.this.dp(18);
            this.paint.setTextAlign(Paint.Align.CENTER);
            this.paint.setTextSize(MainActivity.this.dp(10));
            final String[] strArr = {"M", "T", "W", "T", "F", "S", "S"};
            while (i < 7) {
                float f2 = (i * width) + (width / 2.0f);
                float fDp = dMax > d ? ((float) (this.vals[i] / dMax)) * (height - MainActivity.this.dp(6)) * this.frac : 0.0f;
                if (fDp < MainActivity.this.dp(4)) {
                    fDp = MainActivity.this.dp(4);
                }
                this.paint.setColor(i == this.todayIdx ? MainActivity.this.cAccent : MainActivity.this.dark ? -10862030 : -1518140);
                float f3 = f / 2.0f;
                canvas.drawRoundRect(new RectF(f2 - f3, height - fDp, f3 + f2, height), MainActivity.this.dp(6), MainActivity.this.dp(6), this.paint);
                this.paint.setColor(i == this.todayIdx ? MainActivity.this.cAccent : MainActivity.this.cMuted);
                canvas.drawText(strArr[i], f2, getHeight() - MainActivity.this.dp(4), this.paint);
                i++;
                d = 0.0d;
            }
        }
    }

    class SparkView extends View {
        final int color;
        float frac;
        final Paint paint;
        final double[] vals;

        SparkView(double[] dArr, int i) {
            super(MainActivity.this);
            this.paint = new Paint(1);
            this.frac = 0.0f;
            this.vals = dArr;
            this.color = i;
            MainActivity.this.animateFrac(this, new FracSetter() { // from class: com.tracker.hisaab.MainActivity.SparkView.1
                @Override // com.tracker.hisaab.MainActivity.FracSetter
                public void set(float f) {
                    SparkView.this.frac = f;
                }
            });
        }

        @Override // android.view.View
        protected void onMeasure(int i, int i2) {
            setMeasuredDimension(View.MeasureSpec.getSize(i), MainActivity.this.dp(74));
        }

        @Override // android.view.View
        protected void onDraw(Canvas canvas) {
            int i;
            float f;
            int i2;
            float f2;
            if (this.vals.length < 2) {
                return;
            }
            double d = 0.0d;
            double dMax = 0.0d;
            for (double d2 : this.vals) {
                dMax = Math.max(dMax, d2);
                d += d2;
            }
            double length = d / this.vals.length;
            float fDp = MainActivity.this.dp(8);
            float height = getHeight() - MainActivity.this.dp(10);
            this.paint.setColor(MainActivity.this.cMuted);
            int i3 = 1;
            this.paint.setStrokeWidth(MainActivity.this.dp(1));
            int i4 = (dMax > 0.0d ? 1 : (dMax == 0.0d ? 0 : -1));
            if (i4 > 0) {
                i = i4;
                f = (float) (height - ((length / dMax) * (height - fDp)));
            } else {
                i = i4;
                f = height;
            }
            float fDp2 = 0.0f;
            while (fDp2 < getWidth()) {
                canvas.drawLine(fDp2, f, Math.min(getWidth(), fDp2 + MainActivity.this.dp(4)), f, this.paint);
                fDp2 += MainActivity.this.dp(8);
            }
            Path path = new Path();
            int iMax = Math.max(1, (int) Math.ceil(this.frac * (this.vals.length - 1)));
            int i5 = 0;
            while (i5 <= iMax && i5 < this.vals.length) {
                float length2 = (i5 / (this.vals.length - i3)) * getWidth();
                if (i > 0) {
                    i2 = i5;
                    f2 = (float) (height - ((this.vals[i5] / dMax) * (height - fDp)));
                } else {
                    i2 = i5;
                    f2 = height;
                }
                if (i2 == 0) {
                    path.moveTo(length2, f2);
                } else {
                    path.lineTo(length2, f2);
                }
                i5 = i2 + 1;
                i3 = 1;
            }
            this.paint.setStyle(Paint.Style.STROKE);
            this.paint.setStrokeWidth(MainActivity.this.dp(2));
            this.paint.setColor(this.color);
            this.paint.setStrokeJoin(Paint.Join.ROUND);
            this.paint.setStrokeCap(Paint.Cap.ROUND);
            canvas.drawPath(path, this.paint);
            this.paint.setStyle(Paint.Style.FILL);
        }
    }

    class RingView extends View {
        final int color;
        float frac;
        final Paint paint;
        final float target;

        RingView(float f, int i) {
            super(MainActivity.this);
            this.paint = new Paint(1);
            this.frac = 0.0f;
            this.target = Math.max(0.0f, Math.min(1.0f, f));
            this.color = i;
            MainActivity.this.animateFrac(this, new FracSetter() { // from class: com.tracker.hisaab.MainActivity.RingView.1
                @Override // com.tracker.hisaab.MainActivity.FracSetter
                public void set(float f2) {
                    RingView.this.frac = RingView.this.target * f2;
                }
            });
        }

        @Override // android.view.View
        protected void onMeasure(int i, int i2) {
            setMeasuredDimension(MainActivity.this.dp(84), MainActivity.this.dp(84));
        }

        @Override // android.view.View
        protected void onDraw(Canvas canvas) {
            float fDp = MainActivity.this.dp(11);
            float f = fDp / 2.0f;
            RectF rectF = new RectF(f, f, getWidth() - f, getHeight() - f);
            this.paint.setStyle(Paint.Style.STROKE);
            this.paint.setStrokeWidth(fDp);
            this.paint.setStrokeCap(Paint.Cap.ROUND);
            this.paint.setColor(MainActivity.this.dark ? -12242649 : -990506);
            canvas.drawArc(rectF, 0.0f, 360.0f, false, this.paint);
            this.paint.setColor(this.color);
            canvas.drawArc(rectF, -90.0f, this.frac * 360.0f, false, this.paint);
            this.paint.setStyle(Paint.Style.FILL);
        }
    }

    class DonutView extends View {
        final ArrayList<Integer> cols;
        float frac;
        final Paint paint;
        final ArrayList<Double> vals;

        DonutView(ArrayList<Double> arrayList, ArrayList<Integer> arrayList2) {
            super(MainActivity.this);
            this.paint = new Paint(1);
            this.frac = 0.0f;
            this.vals = arrayList;
            this.cols = arrayList2;
            MainActivity.this.animateFrac(this, new FracSetter() { // from class: com.tracker.hisaab.MainActivity.DonutView.1
                @Override // com.tracker.hisaab.MainActivity.FracSetter
                public void set(float f) {
                    DonutView.this.frac = f;
                }
            });
        }

        @Override // android.view.View
        protected void onMeasure(int i, int i2) {
            setMeasuredDimension(MainActivity.this.dp(132), MainActivity.this.dp(132));
        }

        @Override // android.view.View
        protected void onDraw(Canvas canvas) {
            Iterator<Double> it = this.vals.iterator();
            double dDoubleValue = 0.0d;
            while (it.hasNext()) {
                dDoubleValue += it.next().doubleValue();
            }
            float fDp = MainActivity.this.dp(26);
            float f = fDp / 2.0f;
            RectF rectF = new RectF(f, f, getWidth() - f, getHeight() - f);
            this.paint.setStyle(Paint.Style.STROKE);
            this.paint.setStrokeWidth(fDp);
            this.paint.setColor(MainActivity.this.dark ? -12242649 : -990506);
            canvas.drawArc(rectF, 0.0f, 360.0f, false, this.paint);
            if (dDoubleValue > 0.0d) {
                float fDoubleValue = -90.0f;
                for (int i = 0; i < this.vals.size(); i++) {
                    float fDoubleValue2 = ((float) ((this.vals.get(i).doubleValue() * 360.0d) / dDoubleValue)) * this.frac;
                    if (fDoubleValue2 > 0.5f) {
                        this.paint.setColor(this.cols.get(i).intValue());
                        canvas.drawArc(rectF, fDoubleValue, Math.max(0.0f, fDoubleValue2 - 1.5f), false, this.paint);
                    }
                    fDoubleValue += ((float) ((this.vals.get(i).doubleValue() * 360.0d) / dDoubleValue)) * this.frac;
                }
            }
            this.paint.setStyle(Paint.Style.FILL);
        }
    }

    class TrendView extends View {
        final int color;
        final double[] daily;
        final int daysInMonth;
        final Paint paint;
        final int todayDay;

        TrendView(double[] dArr, int i, int i2, int i3) {
            super(MainActivity.this);
            this.paint = new Paint(1);
            this.daily = dArr;
            this.daysInMonth = i;
            this.todayDay = i2;
            this.color = i3;
        }

        @Override // android.view.View
        protected void onMeasure(int i, int i2) {
            setMeasuredDimension(View.MeasureSpec.getSize(i), MainActivity.this.dp(96));
        }

        @Override // android.view.View
        protected void onDraw(Canvas canvas) {
            double dMax = 0.0d;
            double dMin = 0.0d;
            for (double d : this.daily) {
                dMax = Math.max(dMax, d);
                dMin = Math.min(dMin, d);
            }
            if (dMax == dMin) {
                dMax = dMin + 1.0d;
            }
            double d2 = dMax;
            float fDp = MainActivity.this.dp(4);
            float width = getWidth() - MainActivity.this.dp(4);
            float fDp2 = MainActivity.this.dp(10);
            float height = getHeight() - MainActivity.this.dp(20);
            this.paint.setColor(1426063360);
            int i = 1;
            this.paint.setStrokeWidth(MainActivity.this.dp(1));
            int i2 = 0;
            while (i2 < 3) {
                float f = (((height - fDp2) * i2) / 2.0f) + fDp2;
                canvas.drawLine(fDp, f, width, f, this.paint);
                i2++;
                i = i;
            }
            int i3 = i;
            Path path = new Path();
            float f2 = fDp;
            float f3 = height;
            int i4 = 0;
            while (i4 < this.daily.length) {
                f2 = ((width - fDp) * (this.daysInMonth <= i3 ? 0.0f : i4 / (this.daysInMonth - i3))) + fDp;
                int i5 = i4;
                f3 = (float) (height - (((this.daily[i4] - dMin) / (d2 - dMin)) * (height - fDp2)));
                if (i5 == 0) {
                    path.moveTo(f2, f3);
                } else {
                    path.lineTo(f2, f3);
                }
                i4 = i5 + 1;
                i3 = 1;
            }
            this.paint.setStyle(Paint.Style.STROKE);
            this.paint.setStrokeWidth(MainActivity.this.dp(2));
            this.paint.setColor(this.color);
            this.paint.setStrokeJoin(Paint.Join.ROUND);
            this.paint.setStrokeCap(Paint.Cap.ROUND);
            canvas.drawPath(path, this.paint);
            this.paint.setStrokeWidth(MainActivity.this.dp(2));
            float fDp3 = MainActivity.this.dp(4) + f2;
            while (fDp3 < width) {
                canvas.drawPoint(fDp3, f3, this.paint);
                fDp3 += MainActivity.this.dp(7);
            }
            this.paint.setStyle(Paint.Style.FILL);
            canvas.drawCircle(f2, f3, MainActivity.this.dp(4), this.paint);
            this.paint.setTextSize(MainActivity.this.dp(10));
            this.paint.setTextAlign(Paint.Align.LEFT);
            canvas.drawText("1", fDp, getHeight() - MainActivity.this.dp(5), this.paint);
            this.paint.setTextAlign(Paint.Align.RIGHT);
            canvas.drawText(String.valueOf(this.daysInMonth), width, getHeight() - MainActivity.this.dp(5), this.paint);
        }
    }

    void addSpacer(LinearLayout linearLayout, int i) {
        View view = new View(this);
        view.setLayoutParams(lp(1, dp(i)));
        linearLayout.addView(view);
    }

    EditText input(String str, String str2, int i) {
        EditText editText = new EditText(this);
        editText.setHint(str);
        editText.setText(str2);
        editText.setInputType(i);
        editText.setTextColor(this.cText);
        editText.setHintTextColor(this.cMuted);
        editText.setBackground(roundBg(this.cInput, 14));
        editText.setPadding(dp(12), dp(10), dp(12), dp(10));
        editText.setLayoutParams(lpM(-1, -2, 0, 4, 0, 10));
        return editText;
    }

    Spinner spinner(List<String> list, int i) {
        Spinner spinner = new Spinner(themedCtx());
        ArrayAdapter<String> arrayAdapter = new ArrayAdapter<String>(themedCtx(), android.R.layout.simple_spinner_item, list) { // from class: com.tracker.hisaab.MainActivity.24
            @Override // android.widget.ArrayAdapter, android.widget.Adapter
            public View getView(int i2, View view, ViewGroup viewGroup) {
                View view2 = super.getView(i2, view, viewGroup);
                if (view2 instanceof TextView) {
                    ((TextView) view2).setTextColor(MainActivity.this.cText);
                }
                return view2;
            }
        };
        arrayAdapter.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item);
        spinner.setAdapter((SpinnerAdapter) arrayAdapter);
        spinner.setBackground(roundBg(this.cInput, 12));
        spinner.setPadding(dp(10), dp(6), dp(10), dp(6));
        if (i >= 0 && i < list.size()) {
            spinner.setSelection(i);
        }
        spinner.setLayoutParams(lpM(-1, -2, 0, 4, 0, 10));
        return spinner;
    }

    ProgressBar progress(double d, int i) {
        ProgressBar progressBar = new ProgressBar(this, null, android.R.attr.progressBarStyleHorizontal);
        progressBar.setMax(1000);
        progressBar.setProgress((int) (Math.max(0.0d, Math.min(1.0d, d)) * 1000.0d), true);
        progressBar.getProgressDrawable().setColorFilter(i, PorterDuff.Mode.SRC_IN);
        progressBar.setLayoutParams(lpM(-1, dp(10), 0, 6, 0, 6));
        return progressBar;
    }

    class NavIconView extends View {
        final int color;
        final String kind;

        NavIconView(String str, int i) {
            super(MainActivity.this);
            this.kind = str;
            this.color = i;
        }

        @Override // android.view.View
        protected void onDraw(Canvas canvas) {
            Paint paint = new Paint(1);
            paint.setColor(this.color);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(MainActivity.this.dp(2));
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
            float width = getWidth();
            float height = getHeight();
            if (!"Home".equals(this.kind)) {
                if (!"Accounts".equals(this.kind)) {
                    if ("Reports".equals(this.kind)) {
                        float f = width * 0.22f;
                        float f2 = 0.78f * width;
                        float f3 = height * 0.06f;
                        float f4 = 0.94f * height;
                        float f5 = 0.18f * width;
                        Path path = new Path();
                        path.moveTo(f, f3);
                        float f6 = f2 - f5;
                        path.lineTo(f6, f3);
                        float f7 = f5 + f3;
                        path.lineTo(f2, f7);
                        path.lineTo(f2, f4);
                        path.lineTo(f, f4);
                        path.close();
                        path.moveTo(f6, f3);
                        path.lineTo(f6, f7);
                        path.lineTo(f2, f7);
                        canvas.drawPath(path, paint);
                        float f8 = f4 - (0.14f * height);
                        float[] fArr = {0.22f, 0.4f, 0.3f, 0.52f};
                        for (int i = 0; i < 4; i++) {
                            float f9 = (0.1f * width) + f + (i * width * 0.11f);
                            canvas.drawLine(f9, f8, f9, f8 - (fArr[i] * height), paint);
                        }
                        Path path2 = new Path();
                        path2.moveTo((0.06f * width) + f, f8 - (height * 0.3f));
                        path2.lineTo((0.2f * width) + f, f8 - (0.44f * height));
                        path2.lineTo(f + (0.3f * width), f8 - (0.36f * height));
                        float f10 = f + (0.46f * width);
                        float f11 = f8 - (0.58f * height);
                        path2.lineTo(f10, f11);
                        canvas.drawPath(path2, paint);
                        canvas.drawLine(f + (width * 0.38f), f11, f10, f11, paint);
                        canvas.drawLine(f10, f11, f10, f8 - (height * 0.48f), paint);
                        return;
                    }
                    float f12 = 0.26f * height;
                    canvas.drawRoundRect(new RectF(0.04f * width, 0.24f * height, 0.96f * width, 0.76f * height), f12, f12, paint);
                    canvas.drawCircle(width * 0.3f, 0.48f * height, 0.13f * height, paint);
                    canvas.drawLine(0.39f * width, height * 0.58f, 0.47f * width, height * 0.66f, paint);
                    return;
                }
                float f13 = 0.42f * width;
                canvas.drawCircle(f13, height * 0.3f, 0.2f * height, paint);
                Path path3 = new Path();
                float f14 = 0.08f * width;
                path3.moveTo(f14, 0.92f * height);
                float f15 = height * 0.56f;
                path3.cubicTo(f14, height * 0.62f, width * 0.24f, f15, f13, f15);
                path3.cubicTo(width * 0.56f, f15, width * 0.66f, height * 0.6f, width * 0.72f, height * 0.68f);
                canvas.drawPath(path3, paint);
                canvas.drawCircle(width * 0.78f, 0.78f * height, height * 0.16f, paint);
                return;
            }
            Path path4 = new Path();
            float f16 = 0.48f * height;
            path4.moveTo(width * 0.08f, f16);
            path4.lineTo(0.5f * width, 0.08f * height);
            path4.lineTo(0.92f * width, f16);
            float f17 = 0.2f * width;
            float f18 = 0.4f * height;
            path4.moveTo(f17, f18);
            float f19 = 0.9f * height;
            path4.lineTo(f17, f19);
            float f20 = 0.8f * width;
            path4.lineTo(f20, f19);
            path4.lineTo(f20, f18);
            float f21 = 0.42f * width;
            path4.moveTo(f21, f19);
            float f22 = height * 0.62f;
            path4.lineTo(f21, f22);
            float f23 = width * 0.58f;
            path4.lineTo(f23, f22);
            path4.lineTo(f23, f19);
            canvas.drawPath(path4, paint);
        }
    }

    void closeTxForm() {
        if (this.txFormOverlay != null) {
            ViewGroup parent = (ViewGroup) this.txFormOverlay.getParent();
            if (parent != null) {
                parent.removeView(this.txFormOverlay);
            }
            this.txFormOverlay = null;
            this.txFormBack = null;
        }
    }

    // v3.5: Accounts FAB icon — card/wallet outline with a + at bottom-right,
    // drawn in the theme tint so it reads differently from the entry + FAB.
    class CardPlusDrawable extends Drawable {
        final int color;

        CardPlusDrawable(int i) {
            this.color = i;
        }

        @Override // android.graphics.drawable.Drawable
        public void draw(Canvas canvas) {
            Rect b = getBounds();
            float w = b.width();
            float h = b.height();
            float cx = b.left + (w / 2.0f);
            float cy = b.top + (h / 2.0f);
            float s = Math.min(w, h);
            Paint paint = new Paint(1);
            paint.setColor(this.color);
            paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(Math.max(2.0f, s * 0.045f));
            paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
            float left = cx - (s * 0.30f);
            float right = cx + (s * 0.20f);
            float top = cy - (s * 0.20f);
            float bottom = cy + (s * 0.18f);
            float r = s * 0.07f;
            canvas.drawRoundRect(new RectF(left, top, right, bottom), r, r, paint);
            canvas.drawLine(left, top + (s * 0.13f), right, top + (s * 0.13f), paint);
            float px = cx + (s * 0.26f);
            float py = cy + (s * 0.24f);
            float arm = s * 0.11f;
            canvas.drawLine(px - arm, py, px + arm, py, paint);
            canvas.drawLine(px, py - arm, px, py + arm, paint);
        }

        @Override // android.graphics.drawable.Drawable
        public void setAlpha(int i) {
        }

        @Override // android.graphics.drawable.Drawable
        public void setColorFilter(ColorFilter colorFilter) {
        }

        @Override // android.graphics.drawable.Drawable
        public int getOpacity() {
            return -3;
        }
    }

    void refreshFabIcon(String str) {
        if (this.fabBtn == null) {
            return;
        }
        if ("Accounts".equals(str)) {
            this.fabBtn.setText("");
            this.fabBtn.setForeground(new CardPlusDrawable(this.cBrown));
        } else {
            this.fabBtn.setForeground(null);
            this.fabBtn.setText("+");
        }
    }

    void buildShell() {
        FrameLayout frameLayout = new FrameLayout(this);
        this.rootFrame = frameLayout;
        frameLayout.setBackgroundColor(this.cBg);
        final LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        this.scrollView = new ScrollView(this);
        this.scrollView.setFillViewport(true);
        this.scrollView.setVerticalScrollBarEnabled(false);
        this.content = new LinearLayout(this);
        this.content.setOrientation(1);
        this.content.setPadding(dp(16), dp(14), dp(16), dp(104));
        this.scrollView.addView(this.content);
        this.stickyHeader = new LinearLayout(this);
        this.stickyHeader.setOrientation(1);
        this.stickyHeader.setBackgroundColor(this.cBg);
        this.stickyHeader.setPadding(dp(16), dp(10), dp(16), dp(2));
        this.stickyHeader.setVisibility(8);
        linearLayout.addView(this.stickyHeader);
        linearLayout.addView(this.scrollView, new LinearLayout.LayoutParams(-1, 0, 1.0f));
        // v3.7: sticky footer (Transactions Daily/Weekly/Monthly/Yearly
        // selector) fixed above the bottom nav; hidden on other screens.
        this.stickyFooter = new LinearLayout(this);
        this.stickyFooter.setOrientation(1);
        this.stickyFooter.setBackgroundColor(this.cBg);
        this.stickyFooter.setPadding(dp(16), dp(6), dp(16), dp(8));
        this.stickyFooter.setVisibility(8);
        linearLayout.addView(this.stickyFooter);
        this.navBar = new LinearLayout(this);
        this.navBar.setOrientation(0);
        this.navBar.setBackgroundColor(this.cBg);
        this.navBar.setPadding(dp(8), dp(8), dp(8), dp(10));
        this.navBar.setElevation(dp(10));
        linearLayout.addView(this.navBar);
        frameLayout.addView(linearLayout, new FrameLayout.LayoutParams(-1, -1));
        this.fabBtn = btn("+", this.cPeach, this.cBrown);
        this.fabBtn.setTextSize(28.0f);
        this.fabBtn.setTypeface(Typeface.DEFAULT_BOLD);
        this.fabBtn.setBackground(rippleBg(this.cPeach, 20));
        final FrameLayout.LayoutParams layoutParams = new FrameLayout.LayoutParams(dp(62), dp(62));
        layoutParams.gravity = 8388693;
        layoutParams.setMargins(0, 0, dp(18), dp(88));
        this.fabBtn.setLayoutParams(layoutParams);
        this.fabBtn.setElevation(dp(7));
        this.fabBtn.setOnClickListener(new View.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.25
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                view.animate().scaleX(0.92f).scaleY(0.92f).setDuration(90L).withEndAction(new Runnable() { // from class: com.tracker.hisaab.MainActivity.25.1
                    @Override // java.lang.Runnable
                    public void run() {
                        MainActivity.this.fabBtn.animate().scaleX(1.0f).scaleY(1.0f).setDuration(140L).setInterpolator(new DecelerateInterpolator()).start();
                    }
                }).start();
                if ("Accounts".equals(MainActivity.this.screen)) {
                    MainActivity.this.showAccountDialog(null);
                    return;
                }
                if ("Templates".equals(MainActivity.this.screen)) {
                    MainActivity.this.showTemplateDialog(null);
                    return;
                }
                if ("Loans".equals(MainActivity.this.screen)) {
                    MainActivity.this.showLoanDialog(null);
                    return;
                }
                if ("AccountDetail".equals(MainActivity.this.screen)) {
                    MainActivity.this.showCalculatorFirst(MainActivity.this.prefDefaultEntryType, 0L, MainActivity.this.detailAccountId, 0L);
                } else if ("CategoryDetail".equals(MainActivity.this.screen)) {
                    Category categoryCategoryById = MainActivity.this.categoryById(MainActivity.this.detailCategoryId);
                    MainActivity.this.showCalculatorFirst((categoryCategoryById == null || "transfer".equals(categoryCategoryById.type)) ? MainActivity.this.prefDefaultEntryType : categoryCategoryById.type, 0L, 0L, MainActivity.this.detailCategoryId);
                } else {
                    MainActivity.this.showCalculatorFirst(MainActivity.this.prefDefaultEntryType, 0L, 0L, 0L);
                }
            }
        });
        frameLayout.addView(this.fabBtn);
        frameLayout.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() { // from class: com.tracker.hisaab.MainActivity.26
            @Override // android.view.View.OnApplyWindowInsetsListener
            public WindowInsets onApplyWindowInsets(View view, WindowInsets windowInsets) {
                int systemWindowInsetTop;
                int systemWindowInsetBottom;
                int systemWindowInsetLeft;
                int systemWindowInsetRight;
                if (Build.VERSION.SDK_INT >= 30) {
                    Insets insets = windowInsets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
                    systemWindowInsetTop = insets.top;
                    systemWindowInsetBottom = insets.bottom;
                    systemWindowInsetLeft = insets.left;
                    systemWindowInsetRight = insets.right;
                } else {
                    systemWindowInsetTop = windowInsets.getSystemWindowInsetTop();
                    systemWindowInsetBottom = windowInsets.getSystemWindowInsetBottom();
                    systemWindowInsetLeft = windowInsets.getSystemWindowInsetLeft();
                    systemWindowInsetRight = windowInsets.getSystemWindowInsetRight();
                }
                linearLayout.setPadding(systemWindowInsetLeft, systemWindowInsetTop, systemWindowInsetRight, systemWindowInsetBottom);
                int fabBase = MainActivity.this.isDetailScreen() ? 24
                    : ("Search".equals(MainActivity.this.screen)
                        || "Activity".equals(MainActivity.this.screen)) ? 156 : 88;
                layoutParams.setMargins(0, 0, MainActivity.this.dp(18) + systemWindowInsetRight, MainActivity.this.dp(fabBase) + systemWindowInsetBottom);
                MainActivity.this.fabBtn.setLayoutParams(layoutParams);
                return windowInsets;
            }
        });
        setContentView(frameLayout);
        frameLayout.requestApplyInsets();
    }

    void buildNav() {
        this.navBar.removeAllViews();
        for (final String str : (String[]) Logic.normalizeNavOrder(this.prefNavOrder).toArray(new String[0])) {
            boolean zEquals = str.equals(this.screen);
            LinearLayout linearLayout = new LinearLayout(this);
            linearLayout.setOrientation(1);
            linearLayout.setGravity(17);
            linearLayout.setPadding(dp(2), dp(4), dp(2), dp(2));
            LinearLayout linearLayout2 = new LinearLayout(this);
            linearLayout2.setGravity(17);
            linearLayout2.setPadding(dp(14), dp(4), dp(14), dp(4));
            if (zEquals) {
                linearLayout2.setBackground(roundBg(this.cPeach, 16));
            }
            linearLayout2.addView(new NavIconView(str, zEquals ? this.cBrown : this.cMuted), new LinearLayout.LayoutParams(dp(30), dp(26)));
            linearLayout.addView(linearLayout2);
            if (this.prefNavLabels) {
                // v3.7: the Search tab is labelled Transactions.
                String navLabel="Search".equals(str)?"Transactions":str;
                TextView textViewTv = tv(navLabel, navLabel.length()>9?11:12, zEquals, zEquals ? this.cText : this.cMuted);
                textViewTv.setGravity(17);
                textViewTv.setMaxLines(1);
                textViewTv.setEllipsize(TextUtils.TruncateAt.END);
                linearLayout.addView(textViewTv);
            }
            linearLayout.setContentDescription("Search".equals(str)?"Transactions":str);
            linearLayout.setBackground(rippleBg(0, 18));
            linearLayout.setClickable(true);
            linearLayout.setFocusable(true);
            linearLayout.setOnClickListener(new View.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.27
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    if (!str.equals(MainActivity.this.screen)) {
                        MainActivity.this.settingsSection = null;
                        MainActivity.this.navStack.clear();
                        MainActivity.this.navDirection = 0;
                        MainActivity.this.screen = str;
                        MainActivity.this.show(MainActivity.this.screen);
                    }
                }
            });
            this.navBar.addView(linearLayout, new LinearLayout.LayoutParams(0, -2, 1.0f));
            if (zEquals) {
                linearLayout2.setScaleX(0.85f);
                linearLayout2.setScaleY(0.85f);
                linearLayout2.animate().scaleX(1.0f).scaleY(1.0f).setDuration(220L).setInterpolator(new DecelerateInterpolator()).start();
            }
        }
    }

    void show(String str) {
        captureScroll();
        String str2 = str;
        if ("AccountDetail".equals(str2) && accountByIdExact(this.detailAccountId) == null) {
            if (!this.navStack.isEmpty()) {
                handleBack();
                return;
            }
            str2 = "Accounts";
        }
        if ("CategoryDetail".equals(str2) && categoryById(this.detailCategoryId) == null) {
            if (!this.navStack.isEmpty()) {
                handleBack();
                return;
            }
            str2 = "Reports";
        }
        this.screen = str2;
        closeOpenSwipe(null);
        this.openSwipeFg = null;
        String strScrollKeyFor = scrollKeyFor(str2);
        boolean zEquals = strScrollKeyFor.equals(this.currentScrollKey);
        Integer num = this.scrollPositions.get(strScrollKeyFor);
        int iIntValue = num == null ? 0 : num.intValue();
        this.currentScrollKey = strScrollKeyFor;
        buildNav();
        int i = 8;
        if (this.navBar != null) {
            this.navBar.setVisibility((isDetailScreen() || "Settings".equals(str2)) ? 8 : 0);
        }
        if (this.stickyHeader != null && !"Settings".equals(str2)) {
            this.stickyHeader.removeAllViews();
            this.stickyHeader.setVisibility(8);
        }
        if (this.stickyFooter != null) {
            this.stickyFooter.removeAllViews();
            this.stickyFooter.setVisibility(8);
        }
        this.content.animate().cancel();
        this.content.setAlpha(1.0f);
        this.content.setTranslationX(0.0f);
        this.content.setTranslationY(0.0f);
        this.content.setScaleX(1.0f);
        this.content.setScaleY(1.0f);
        this.content.removeAllViews();
        if (this.scrollView != null) {
            this.scrollView.scrollTo(0, 0);
        }
        if (this.fabBtn != null) {
            Button button = this.fabBtn;
            if (!"Reports".equals(str2) && !"Settings".equals(str2)) {
                i = 0;
            }
            button.setVisibility(i);
            FrameLayout.LayoutParams layoutParams = (FrameLayout.LayoutParams) this.fabBtn.getLayoutParams();
            layoutParams.setMargins(0, 0, dp(18), dp(isDetailScreen() ? 24 : ("Search".equals(str2) || "Activity".equals(str2)) ? 156 : 88));
            this.fabBtn.setLayoutParams(layoutParams);
            refreshFabIcon(str2);
            this.fabBtn.setTextSize(28.0f);
            this.fabBtn.setContentDescription("Accounts".equals(str2) ? "Add account" : "Templates".equals(str2) ? "Add template" : "Loans".equals(str2) ? "Add loan" : "Add entry");
        }
        if ("Home".equals(str2)) {
            showHome();
        } else if ("Accounts".equals(str2)) {
            showAccounts();
        } else if ("Search".equals(str2) || "Activity".equals(str2)) {
            showSearch();
        } else if ("Budgets".equals(str2)) {
            showBudgets();
        } else if ("Goals".equals(str2)) {
            showGoals();
        } else if ("Reports".equals(str2)) {
            showReports();
        } else if ("Settings".equals(str2)) {
            showSettings();
        } else if ("Templates".equals(str2)) {
            showTemplates();
        } else if ("Loans".equals(str2)) {
            showLoans();
        } else if ("AccountDetail".equals(str2)) {
            showAccountDetail();
        } else if ("CategoryDetail".equals(str2)) {
            showCategoryDetail();
        }
        int i2 = this.navDirection;
        this.navDirection = 0;
        if (!zEquals && i2 != 0) {
            this.content.setAlpha(0.0f);
            this.content.setTranslationX(dp(i2 > 0 ? 44 : -44));
            this.content.animate().alpha(1.0f).translationX(0.0f).setDuration(360L).setInterpolator(new DecelerateInterpolator()).start();
        } else if (iIntValue <= 0 && !zEquals) {
            if ("Home".equals(str2)) {
                staggerIn(this.content);
            } else {
                animateIn(this.content);
            }
        }
        restoreScroll(iIntValue);
    }

    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r6v2 */
    /* JADX WARN: Type inference failed for: r6v3, types: [boolean, int] */
    /* JADX WARN: Type inference failed for: r6v7 */
    LinearLayout totalsCard(String str, String str2, String str3) {
        LinearLayout linearLayoutCard = card();
        linearLayoutCard.addView(tv(str, 16, true, this.cText));
        addSpacer(linearLayoutCard, 6);
        final String[] strArr = {"income", "expense", "saving"};
        String[] strArr2 = {"In", "Out", "Saved"};
        int[] iArr = {this.cIncome, this.cExpense, this.cSaving};
        boolean r6 = false;
        int i = 0;
        while (i < 3) {
            LinearLayout linearLayoutHRow = hRow();
            linearLayoutHRow.addView(tv("●", 12, r6, iArr[i]));
            linearLayoutHRow.addView(tv("  " + strArr2[i], 14, r6, this.cMuted), new LinearLayout.LayoutParams(0, -2, 1.0f));
            StringBuilder sb = new StringBuilder();
            Iterator<String> it = currenciesInUse().iterator();
            while (it.hasNext()) {
                String next = it.next();
                int i2 = i;
                double d = total(strArr[i], next, str2, str3);
                if (d != 0.0d || next.equals(this.primaryCurrency)) {
                    if (sb.length() > 0) {
                        sb.append("   ");
                    }
                    sb.append(money(next, d));
                    i = i2;
                } else {
                    i = i2;
                }
            }
            TextView textViewTv = tv(sb.toString(), 13, true, this.cText);
            textViewTv.setMaxLines(2);
            textViewTv.setGravity(8388613);
            linearLayoutHRow.addView(textViewTv);
            linearLayoutCard.addView(linearLayoutHRow);
            addSpacer(linearLayoutCard, 4);
            i++;
            r6 = false;
        }
        return linearLayoutCard;
    }

    ArrayList<Map.Entry<String, Double>> catSpending(String str, String str2, String str3) {
        HashMap map = new HashMap();
        Iterator<Tx> it = this.txs.iterator();
        while (it.hasNext()) {
            Tx next = it.next();
            if ("expense".equals(next.type) && str.equals(txCurrency(next)) && next.date.compareTo(str2) >= 0 && next.date.compareTo(str3) <= 0) {
                Category categoryCategoryById = categoryById(next.categoryId);
                String str4 = categoryCategoryById == null ? "Other" : categoryCategoryById.name;
                map.put(str4, Double.valueOf((map.containsKey(str4) ? ((Double) map.get(str4)).doubleValue() : 0.0d) + next.amount));
            }
        }
        ArrayList<Map.Entry<String, Double>> arrayList = new ArrayList<>(map.entrySet());
        Collections.sort(arrayList, new Comparator<Map.Entry<String, Double>>() { // from class: com.tracker.hisaab.MainActivity.28
            @Override // java.util.Comparator
            public int compare(Map.Entry<String, Double> entry, Map.Entry<String, Double> entry2) {
                return Double.compare(entry2.getValue().doubleValue(), entry.getValue().doubleValue());
            }
        });
        return arrayList;
    }

    int colorForCatName(String str) {
        Iterator<Category> it = this.categories.iterator();
        while (it.hasNext()) {
            Category next = it.next();
            if (next.name.equals(str)) {
                return catColor(next);
            }
        }
        return this.cAccent;
    }

    LinearLayout inOutTile(String str, String str2, int i, int i2, double d, Double d2, boolean z, final String str3) {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setPadding(dp(12), dp(12), dp(12), dp(12));
        linearLayout.setElevation(dp(2));
        makeTappable(linearLayout, this.cCard, 20);
        LinearLayout linearLayoutHRow = hRow();
        TextView textViewTv = tv(str2, 14, true, this.cBrown);
        textViewTv.setGravity(17);
        textViewTv.setBackground(roundBg(this.cPeach, 10));
        textViewTv.setLayoutParams(lpM(dp(30), dp(30), 0, 0, 7, 0));
        linearLayoutHRow.addView(textViewTv);
        linearLayoutHRow.addView(tv(str, 14, true, this.cText));
        linearLayout.addView(linearLayoutHRow);
        addSpacer(linearLayout, 8);
        TextView textViewTv2 = tv(moneyWhole(this.primaryCurrency, d), 16, true, this.cText);
        textViewTv2.setMaxLines(1);
        textViewTv2.setEllipsize(TextUtils.TruncateAt.END);
        linearLayout.addView(textViewTv2);
        int i3 = this.cMuted;
        if (d2 != null) {
            i3 = ((d2.doubleValue() > 0.0d ? 1 : (d2.doubleValue() == 0.0d ? 0 : -1)) >= 0) == z ? this.cIncome : this.cExpense;
        }
        linearLayout.addView(tv(pctText(d2), 13, true, i3));
        linearLayout.setContentDescription(str + " this month. Tap for summary.");
        linearLayout.setOnClickListener(new View.OnClickListener() {
            @Override
            public void onClick(View view) {
                MainActivity.this.showMonthSummary(str3, homeMonth == null ? curMonthKey() : homeMonth);
            }
        });
        return linearLayout;
    }
    // Animated Total-balance card background (v3.8): gradient colours
    // drift continuously in theme colours; ticks only while attached
    // and visible so it costs nothing off Home.
    class AnimatedBalanceBg extends View {
        float phase = 0f;
        final Paint paint = new Paint(1);
        final Runnable tick = new Runnable() {
            public void run() {
                if (!isAttachedToWindow()) return;
                phase += 0.012f;
                if (phase > 6.2832f) phase -= 6.2832f;
                invalidate();
                postDelayed(this, 50);
            }
        };
        AnimatedBalanceBg() { super(MainActivity.this); }
        @Override protected void onAttachedToWindow() {
            super.onAttachedToWindow();
            removeCallbacks(tick); postDelayed(tick, 50);
        }
        @Override protected void onDetachedFromWindow() {
            removeCallbacks(tick);
            super.onDetachedFromWindow();
        }
        @Override protected void onVisibilityChanged(View v, int vis) {
            super.onVisibilityChanged(v, vis);
            removeCallbacks(tick);
            if (vis == VISIBLE && isAttachedToWindow()) postDelayed(tick, 50);
        }
        @Override protected void onDraw(Canvas canvas) {
            float t = (float) ((Math.sin(phase) + 1) / 2);        // 0..1
            float t2 = (float) ((Math.sin(phase + 2.1) + 1) / 2);
            int c1 = mixColor(mixColor(cPeach, cCard, 0.25f),
                mixColor(cPeach, cAccent, 0.30f), t);
            int c2 = mixColor(mixColor(cPeach, cAccent, 0.28f),
                mixColor(cAccent, cCard, 0.35f), t2);
            GradientDrawable g = new GradientDrawable(
                GradientDrawable.Orientation.TL_BR, new int[]{c1, c2});
            g.setCornerRadius(dp(28));
            g.setBounds(0, 0, getWidth(), getHeight());
            g.draw(canvas);
            paint.setColor(dark ? 587202559 : 872415231);
            float drift = (float) Math.sin(phase) * dp(18);
            canvas.drawCircle(getWidth() * 0.92f + drift,
                getHeight() * 0.08f, dp(90), paint);
            canvas.drawCircle(getWidth() * 0.72f - drift,
                getHeight() * 1.05f, dp(70), paint);
        }
    }

    // In / Out / Kept month summary (v3.3: tiles never open the calculator)
    void showMonthSummary(String kind,String mk){
        String[] mr=monthRangeOf(mk);
        LinearLayout form=new LinearLayout(this); form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(dp(18),dp(8),dp(18),dp(10));
        String title="income".equals(kind)?"Income":("expense".equals(kind)?"Expenses":"Kept");
        form.addView(tv(monthLabel(mk,true)+" \u00b7 "+title,20,true,cText));
        addSpacer(form,8);
        if("kept".equals(kind)){
            for(String cur:currenciesInUse()){
                double inM=total("income",cur,mr[0],mr[1]);
                double outM=total("expense",cur,mr[0],mr[1]);
                double savM=total("saving",cur,mr[0],mr[1]);
                if(inM==0&&outM==0&&savM==0&&!cur.equals(primaryCurrency)) continue;
                LinearLayout c=card();
                c.addView(tv(cur,13,true,cAccent));
                c.addView(tv("In  "+money(cur,inM),15,false,cText));
                c.addView(tv("Out  "+money(cur,outM),15,false,cText));
                c.addView(tv("Kept  "+money(cur,inM-outM),17,true,cIncome));
                if(savM>0) c.addView(tv("Saved aside  "+money(cur,savM),13,false,cMuted));
                form.addView(c);
            }
            form.addView(tv("Kept = income \u2212 expenses for the month.",12,false,cMuted));
        } else {
            for(String cur:currenciesInUse()){
                double v=total(kind,cur,mr[0],mr[1]);
                if(v==0&&!cur.equals(primaryCurrency)) continue;
                form.addView(tv(cur+" total  "+money(cur,v),16,true,
                    "income".equals(kind)?cIncome:cExpense));
            }
            addSpacer(form,8);
            int shown=0;
            LinearLayout listCard=card();
            for(Tx t:sortedTxs()){
                if(!kind.equals(t.type)) continue;
                if(t.date.compareTo(mr[0])<0||t.date.compareTo(mr[1])>0) continue;
                if(shown>0) listCard.addView(txDivider());
                listCard.addView(txRow(t));
                shown++;
                if(shown>=60) break;
            }
            if(shown==0) listCard.addView(tv("No entries this month yet.",14,false,cMuted));
            form.addView(listCard);
            if(shown>=60) form.addView(tv("Showing the latest 60 entries.",12,false,cMuted));
        }
        ScrollView sv=new ScrollView(this); sv.addView(form);
        builder().setView(sv).setNegativeButton("Close",null).show();
    }


    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r13v26 */
    /* JADX WARN: Type inference failed for: r13v27, types: [boolean, int] */
    /* JADX WARN: Type inference failed for: r13v32 */
    void showHome() {
        String str;
        String str2;
        int iRound;
        char c;
        char c2;
        float f;
        int i;
        double d;
        String[] strArr;
        String str3;
        Iterator<Tx> it;
        String str4;
        double d2;
        Account accountAccountById;
        int i2;
        int i3;
        String str5;
        double d3;
        double size;
        int r13 = 0;
        double d4;
        String str6 = today();
        if (this.homeMonth == null) {
            this.homeMonth = curMonthKey();
        }
        final String str7 = this.homeMonth;
        String[] strArrMonthRangeOf = monthRangeOf(str7);
        String str8 = strArrMonthRangeOf[0];
        String str9 = strArrMonthRangeOf[1];
        String[] strArrMonthRangeOf2 = monthRangeOf(monthKeyAdd(str7, -1));
        String str10 = this.primaryCurrency;
        otherCurrency();
        this.content.addView(screenHeader(""));
        this.content.addView(tv(greeting() + ", " + this.profileName + ".", 24, true, this.cText));
        if (this.prefQuote && this.quoteIdx < 0) {
            this.quoteIdx = Logic.nextQuoteIndex(this.lastQuoteIdx, new Random());
            this.lastQuoteIdx = this.quoteIdx;
            save();
        }
        final TextView textViewTv = tv("💡 " + Logic.QUOTES[Math.max(0, this.quoteIdx)], 13, false, this.cMuted);
        textViewTv.setTypeface(null, 2);
        textViewTv.setMaxLines(2);
        textViewTv.setPadding(0, dp(3), 0, 0);
        textViewTv.setContentDescription("Money quote. Tap for another.");
        textViewTv.setOnClickListener(new View.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.30
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.quoteIdx = Logic.nextQuoteIndex(MainActivity.this.quoteIdx, new Random());
                MainActivity.this.lastQuoteIdx = MainActivity.this.quoteIdx;
                MainActivity.this.save();
                textViewTv.animate().alpha(0.0f).setDuration(150L).withEndAction(new Runnable() { // from class: com.tracker.hisaab.MainActivity.30.1
                    @Override // java.lang.Runnable
                    public void run() {
                        textViewTv.setText("💡 " + Logic.QUOTES[MainActivity.this.quoteIdx]);
                        textViewTv.animate().alpha(1.0f).setDuration(220L).start();
                    }
                }).start();
            }
        });
        if (this.prefQuote) {
            this.content.addView(textViewTv);
        }
        double d5 = total("expense", str10, str6, str6);
        if (this.hideAmounts) {
            str = "Amounts are hidden. Tap the eye on your balance card to show them.";
        } else if (d5 > 0.0d) {
            str = "You've spent " + moneyWhole(str10, d5) + " today. Keep it steady.";
        } else {
            str = "Nothing spent yet today. A calm start.";
        }
        TextView textViewTv2 = tv(str, 15, false, this.cMuted);
        textViewTv2.setPadding(0, dp(4), 0, dp(14));
        this.content.addView(textViewTv2);
        FrameLayout frameLayout = new FrameLayout(this);
        frameLayout.setLayoutParams(lpM(-1, -2, 0, 0, 0, 12));
        frameLayout.setElevation(dp(3));
        frameLayout.addView(new AnimatedBalanceBg(), new FrameLayout.LayoutParams(-1, -1));
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setPadding(dp(20), dp(16), dp(20), dp(18));
        LinearLayout linearLayoutHRow = hRow();
        linearLayoutHRow.addView(tv("Total balance", 15, true, this.cBrown), new LinearLayout.LayoutParams(0, -2, 1.0f));
        Button buttonBtn = btn(Logic.monthYearShortLabel(str7) + "  ▾", mixColor(cPeach,cCard,0.35f), this.cBrown);
        buttonBtn.setTextSize(13.0f);
        buttonBtn.setPadding(dp(12), dp(6), dp(12), dp(6));
        buttonBtn.setOnClickListener(new View.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.32
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.pickMonth(str7, true);
            }
        });
        linearLayoutHRow.addView(buttonBtn);
        Button buttonBtn2 = btn(this.hideAmounts ? "◎" : "◉", 0, this.cBrown);
        buttonBtn2.setTextSize(19.0f);
        buttonBtn2.setPadding(dp(10), dp(4), dp(2), dp(4));
        buttonBtn2.setContentDescription(this.hideAmounts ? "Show amounts" : "Hide amounts");
        buttonBtn2.setOnClickListener(new View.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.33
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.hideAmounts = !MainActivity.this.hideAmounts;
                MainActivity.this.save();
                MainActivity.this.show(MainActivity.this.screen);
            }
        });
        linearLayoutHRow.addView(buttonBtn2);
        linearLayout.addView(linearLayoutHRow);
        addSpacer(linearLayout, 6);
        TextView textViewTv3 = tv(money(str10, 0.0d), 42, true, this.cBrown);
        textViewTv3.setMaxLines(1);
        textViewTv3.setAutoSizeTextTypeUniformWithConfiguration(26, 42, 2, 2);
        linearLayout.addView(textViewTv3);
        countUp(textViewTv3, str10, balanceAsOf(str10, str9));
        double d6 = total("income", str10, str8, str9);
        double d7 = total("expense", str10, str8, str9);
        double d8 = d6 - d7;
        LinearLayout linearLayoutHRow2 = hRow();
        addSpacer(linearLayout, 4);
        if (d6 > 0.0d) {
            str2 = str9;
            iRound = (int) Math.round((100.0d * d8) / d6);
        } else {
            str2 = str9;
            iRound = 0;
        }
        TextView textViewTv4 = tv("▣ Kept " + iRound + "%", 14, true, this.cIncome);
        textViewTv4.setBackground(roundBg(mixColor(cPeach,cCard,0.45f), 16));
        String str11 = str6;
        textViewTv4.setPadding(dp(12), dp(7), dp(12), dp(7));
        linearLayoutHRow2.addView(textViewTv4);
        linearLayoutHRow2.addView(tv("  " + moneyWhole(str10, d8) + " of " + moneyWhole(str10, d6), 14, false, this.cBrown));
        linearLayout.addView(linearLayoutHRow2);
        addSpacer(linearLayout, 10);
        StringBuilder sb = new StringBuilder();
        Iterator<String> it2 = ("single".equals(this.currencyMode) ? new ArrayList<String>() : otherCurrenciesInUse()).iterator();
        while (it2.hasNext()) {
            String next = it2.next();
            if (sb.length() > 0) {
                sb.append("\n");
            }
            String str12 = str2;
            sb.append(next).append(" balance ").append(money(next, balanceAsOf(next, str12)));
            it2 = it2;
            str2 = str12;
        }
        String str13 = str2;
        if (sb.length() > 0) {
            sb.append("   ·   Combined ").append(money(str10, combinedBalanceAsOf(str13)));
            c2 = '\r';
            TextView textViewTv5 = tv(sb.toString(), 13, false, this.cBrown);
            c = 2;
            f = 1.0f;
            textViewTv5.setLineSpacing(dp(2), 1.0f);
            linearLayout.addView(textViewTv5);
        } else {
            c = 2;
            c2 = '\r';
            f = 1.0f;
        }
        frameLayout.addView(linearLayout);
        this.content.addView(frameLayout);
        double d9 = total("income", str10, strArrMonthRangeOf2[0], strArrMonthRangeOf2[1]);
        double d10 = total("expense", str10, strArrMonthRangeOf2[0], strArrMonthRangeOf2[1]);
        LinearLayout linearLayoutHRow3 = hRow();
        float f2 = f;
        LinearLayout linearLayoutInOutTile = inOutTile("In", "↙", this.dark ? -14796246 : -2493726, this.cIncome, d6, pctChange(d6, d9), true, "income");
        LinearLayout linearLayoutInOutTile2 = inOutTile("Out", "↗", this.dark ? -12704732 : -270112, this.cExpense, d7, pctChange(d7, d10), false, "expense");
        LinearLayout linearLayoutInOutTile3 = inOutTile("Kept", "▣", this.dark ? -12963040 : -529464, -6653154, d8, pctChange(d8, d9 - d10), true, "kept");
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, -2, f2);
        layoutParams.setMargins(0, 0, dp(4), 0);
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(0, -2, f2);
        layoutParams2.setMargins(dp(4), 0, dp(4), 0);
        LinearLayout.LayoutParams layoutParams3 = new LinearLayout.LayoutParams(0, -2, f2);
        layoutParams3.setMargins(dp(4), 0, 0, 0);
        linearLayoutHRow3.addView(linearLayoutInOutTile, layoutParams);
        linearLayoutHRow3.addView(linearLayoutInOutTile2, layoutParams2);
        linearLayoutHRow3.addView(linearLayoutInOutTile3, layoutParams3);
        this.content.addView(linearLayoutHRow3);
        addSpacer(this.content, 12);
        this.content.addView(sectionTitle("Overview"));
        LinearLayout linearLayoutCard = card();
        linearLayoutCard.setElevation(dp(2));
        makeTappable(linearLayoutCard, this.cCard, 24);
        LinearLayout linearLayoutHRow4 = hRow();
        linearLayoutHRow4.addView(tv("▦  Accounts", 16, true, this.cText), new LinearLayout.LayoutParams(0, -2, f2));
        linearLayoutHRow4.addView(tv(this.accounts.size() + " accounts", 13, false, this.cMuted));
        linearLayoutCard.addView(linearLayoutHRow4);
        addSpacer(linearLayoutCard, 4);
        String str14 = str10;
        linearLayoutCard.addView(tv(moneyWhole(str14, balanceFor(str14)), 28, true, this.cText));
        addSpacer(linearLayoutCard, 8);
        int[] iArr = {-15948168, -11768075, -1012736, -9418520, -1685120, -15689555};
        Iterator<Account> it3 = this.accounts.iterator();
        int i4 = 0;
        while (true) {
            if (!it3.hasNext()) {
                i = 14;
                break;
            }
            final Account next2 = it3.next();
            if (i4 >= 3) {
                i = 14;
                break;
            }
            LinearLayout linearLayout2 = new LinearLayout(this);
            linearLayout2.setOrientation(1);
            makeTappable(linearLayout2, iArr[i4 % 6], 16);
            linearLayout2.setOnClickListener(new View.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.34
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    MainActivity.this.openAccountDetail(next2);
                }
            });
            linearLayout2.setPadding(dp(14), dp(10), dp(14), dp(10));
            linearLayout2.addView(tv(accEmoji(next2) + "  " + next2.name, 14, true, -1));
            linearLayout2.addView(tv(money(next2.currency, accountBalance(next2)), 13, false, -419430401));
            linearLayout2.setLayoutParams(lpM(-1, -2, 0, 0, 0, i4 == Math.min(3, this.accounts.size()) + (-1) ? 0 : 8));
            linearLayoutCard.addView(linearLayout2);
            i4++;
            iArr = iArr;
        }
        linearLayoutCard.setOnClickListener(new View.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.35
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.screen = "Accounts";
                MainActivity.this.show(MainActivity.this.screen);
            }
        });
        if (homeCard("accounts")) {
            this.content.addView(linearLayoutCard);
        }
        LinearLayout linearLayoutCard2 = card();
        LinearLayout linearLayoutHRow5 = hRow();
        linearLayoutHRow5.addView(tv("▦  Categories", 16, true, this.cText), new LinearLayout.LayoutParams(0, -2, 1.0f));
        linearLayoutHRow5.addView(tv(monthLabel(str7, false), 13, false, this.cMuted));
        linearLayoutCard2.addView(linearLayoutHRow5);
        addSpacer(linearLayoutCard2, 4);
        linearLayoutCard2.addView(tv(moneyWhole(str14, d7), 28, true, this.cText));
        addSpacer(linearLayoutCard2, 8);
        ArrayList<Map.Entry<String, Double>> arrayListCatSpending = catSpending(str14, str8, str13);
        if (arrayListCatSpending.isEmpty()) {
            linearLayoutCard2.addView(tv("No spending this month yet.", i, false, this.cMuted));
            d = 0.0d;
        } else {
            ArrayList arrayList = new ArrayList();
            ArrayList arrayList2 = new ArrayList();
            double dDoubleValue = 0.0d;
            for (int i5 = 0; i5 < arrayListCatSpending.size(); i5++) {
                if (i5 < 5) {
                    arrayList.add(arrayListCatSpending.get(i5).getValue());
                    arrayList2.add(Integer.valueOf(colorForCatName(arrayListCatSpending.get(i5).getKey())));
                } else {
                    dDoubleValue += arrayListCatSpending.get(i5).getValue().doubleValue();
                }
            }
            double d11 = dDoubleValue;
            if (d11 > 0.0d) {
                arrayList.add(Double.valueOf(d11));
                arrayList2.add(-5392963);
            }
            linearLayoutCard2.addView(new SegmentedBarView(arrayList, arrayList2), new LinearLayout.LayoutParams(-1, dp(64)));
            addSpacer(linearLayoutCard2, 8);
            Map.Entry<String, Double> entry = arrayListCatSpending.get(0);
            LinearLayout linearLayoutHRow6 = hRow();
            d = 0.0d;
            linearLayoutHRow6.addView(tv("●", 12, false, colorForCatName(entry.getKey())));
            linearLayoutHRow6.addView(tv("  " + catEmoji(categoryByName(entry.getKey())) + " " + entry.getKey(), 14, true, this.cText), new LinearLayout.LayoutParams(0, -2, 1.0f));
            linearLayoutHRow6.addView(tv(moneyWhole(str14, entry.getValue().doubleValue()), 14, true, this.cText));
            linearLayoutHRow6.setPadding(dp(6), dp(8), dp(6), dp(8));
            makeTappable(linearLayoutHRow6, 0, 12);
            final Category categoryCategoryByName = categoryByName(entry.getKey());
            linearLayoutHRow6.setOnClickListener(new View.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.36
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    MainActivity.this.openCategoryDetail(categoryCategoryByName);
                }
            });
            linearLayoutCard2.addView(linearLayoutHRow6);
        }
        if (homeCard("categories")) {
            this.content.addView(linearLayoutCard2);
        }
        LinearLayout linearLayoutHRow7 = hRow();
        LinearLayout linearLayoutCard3 = card();
        linearLayoutCard3.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1.0f));
        String[] strArrWeekRange = weekRange();
        double d12 = total("expense", str14, strArrWeekRange[0], strArrWeekRange[1]);
        Calendar calendar = Calendar.getInstance();
        try {
            strArr = strArrWeekRange;
            try {
                calendar.setTime(new SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(strArr[0]));
            } catch (Exception e) {
            }
        } catch (Exception e2) {
            strArr = strArrWeekRange;
        }
        calendar.add(5, -7);
        String strFmtDate = fmtDate(calendar.getTime());
        calendar.add(5, 6);
        double d13 = total("expense", str14, strFmtDate, fmtDate(calendar.getTime()));
        LinearLayout linearLayoutHRow8 = hRow();
        String str15 = str13;
        linearLayoutHRow8.addView(tv("This week", 14, true, this.cText), new LinearLayout.LayoutParams(0, -2, 1.0f));
        Double dPctChange = pctChange(d12, d13);
        linearLayoutHRow8.addView(tv(dPctChange == null ? "vs last" : pctText(dPctChange), 12, true, (dPctChange == null || dPctChange.doubleValue() <= d) ? this.cIncome : this.cExpense));
        linearLayoutCard3.addView(linearLayoutHRow8);
        linearLayoutCard3.addView(tv(moneyWhole(str14, d12), 22, true, this.cText));
        double[] dArr = new double[7];
        Calendar calendar2 = Calendar.getInstance();
        try {
            calendar2.setTime(new SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(strArr[0]));
        } catch (Exception e3) {
        }
        int i6 = -1;
        int i7 = 0;
        while (i7 < 7) {
            String strFmtDate2 = fmtDate(calendar2.getTime());
            dArr[i7] = total("expense", str14, strFmtDate2, strFmtDate2);
            String str16 = str11;
            if (strFmtDate2.equals(str16)) {
                i6 = i7;
            }
            calendar2.add(5, 1);
            i7++;
            str11 = str16;
        }
        linearLayoutCard3.addView(new WeekBarsView(dArr, i6), new LinearLayout.LayoutParams(-1, dp(74)));
        LinearLayout.LayoutParams layoutParams4 = new LinearLayout.LayoutParams(0, -2, 1.0f);
        layoutParams4.setMargins(0, 0, dp(5), 12);
        linearLayoutCard3.setLayoutParams(layoutParams4);
        if (homeCard("week")) {
            linearLayoutHRow7.addView(linearLayoutCard3);
        }
        LinearLayout linearLayoutCard4 = card();
        double[] dArr2 = new double[30];
        double d14 = d;
        for (int i8 = 29; i8 >= 0; i8--) {
            Calendar calendar3 = Calendar.getInstance();
            calendar3.add(5, -i8);
            String strFmtDate3 = fmtDate(calendar3.getTime());
            int i9 = 29 - i8;
            dArr2[i9] = total("expense", str14, strFmtDate3, strFmtDate3);
            d14 += dArr2[i9];
        }
        double d15 = d;
        for (int i10 = 59; i10 >= 30; i10--) {
            Calendar calendar4 = Calendar.getInstance();
            calendar4.add(5, -i10);
            d15 += total("expense", str14, fmtDate(calendar4.getTime()), fmtDate(calendar4.getTime()));
        }
        LinearLayout linearLayoutHRow9 = hRow();
        String str17 = str8;
        String str18 = "expense";
        linearLayoutHRow9.addView(tv("Last 30 days", 14, true, this.cText), new LinearLayout.LayoutParams(0, -2, 1.0f));
        Double dPctChange2 = pctChange(d14, d15);
        linearLayoutHRow9.addView(tv(pctText(dPctChange2), 12, true, (dPctChange2 == null || dPctChange2.doubleValue() <= d) ? this.cIncome : this.cExpense));
        linearLayoutCard4.addView(linearLayoutHRow9);
        linearLayoutCard4.addView(tv(moneyWhole(str14, d14), 22, true, this.cText));
        linearLayoutCard4.addView(new SparkView(dArr2, this.cAccent), new LinearLayout.LayoutParams(-1, dp(74)));
        LinearLayout.LayoutParams layoutParams5 = new LinearLayout.LayoutParams(0, -2, 1.0f);
        layoutParams5.setMargins(dp(5), 0, 0, 12);
        linearLayoutCard4.setLayoutParams(layoutParams5);
        if (homeCard("last30")) {
            linearLayoutHRow7.addView(linearLayoutCard4);
        }
        if (homeCard("week") && !homeCard("last30")) {
            layoutParams4.setMargins(0, 0, 0, 12);
        }
        if (homeCard("last30") && !homeCard("week")) {
            layoutParams5.setMargins(0, 0, 0, 12);
        }
        if (homeCard("week") || homeCard("last30")) {
            this.content.addView(linearLayoutHRow7);
        }
        LinearLayout linearLayoutHRow10 = hRow();
        LinearLayout linearLayoutCard5 = card();
        makeTappable(linearLayoutCard5, this.cCard, 24);
        linearLayoutCard5.addView(tv("▦  Budgets", 15, true, this.cText));
        addSpacer(linearLayoutCard5, 4);
        if (this.budgets.isEmpty()) {
            linearLayoutCard5.addView(tv("No budgets yet.\nTap to add one.", 13, false, this.cMuted));
            str3 = str18;
        } else {
            Iterator<Budget> it4 = this.budgets.iterator();
            int i11 = 0;
            while (it4.hasNext()) {
                Budget next3 = it4.next();
                String str19 = "weekly".equals(next3.period) ? strArr[0] : str17;
                String str20 = "weekly".equals(next3.period) ? strArr[1] : str15;
                Iterator<Tx> it5 = this.txs.iterator();
                double d16 = d;
                while (it5.hasNext()) {
                    Tx next4 = it5.next();
                    String str21 = str18;
                    if (str21.equals(next4.type)) {
                        it = it5;
                        if (next4.categoryId == next3.categoryId && next3.currency.equals(txCurrency(next4)) && next4.date.compareTo(str19) >= 0 && next4.date.compareTo(str20) <= 0) {
                            d16 += next4.amount;
                        }
                    } else {
                        it = it5;
                    }
                    it5 = it;
                    str18 = str21;
                }
                String str22 = str18;
                if (d16 > next3.amount) {
                    i11++;
                }
                str18 = str22;
            }
            str3 = str18;
            linearLayoutCard5.addView(tv(this.budgets.size() + " active", 20, true, this.cText));
            linearLayoutCard5.addView(tv(i11 > 0 ? i11 + " over limit" : "All within limits", 13, true, i11 > 0 ? this.cExpense : this.cIncome));
        }
        linearLayoutCard5.setOnClickListener(new View.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.37
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.screen = "Budgets";
                MainActivity.this.show(MainActivity.this.screen);
            }
        });
        LinearLayout.LayoutParams layoutParams6 = new LinearLayout.LayoutParams(0, -2, 1.0f);
        layoutParams6.setMargins(0, 0, dp(5), 12);
        linearLayoutCard5.setLayoutParams(layoutParams6);
        if (homeCard("budgets")) {
            linearLayoutHRow10.addView(linearLayoutCard5);
        }
        LinearLayout linearLayoutCard6 = card();
        makeTappable(linearLayoutCard6, this.cCard, 24);
        linearLayoutCard6.addView(tv("▣  Goals", 15, true, this.cText));
        addSpacer(linearLayoutCard6, 4);
        if (this.goals.isEmpty()) {
            linearLayoutCard6.addView(tv("No goals yet.\nTap to add one.", 13, false, this.cMuted));
        } else {
            Goal goal = this.goals.get(0);
            double dGoalContributed = goalContributed(goal);
            int iRound2 = goal.target > d ? (int) Math.round(Math.min(1.0d, dGoalContributed / goal.target) * 100.0d) : 0;
            linearLayoutCard6.addView(tv(goal.name, 15, true, this.cText));
            linearLayoutCard6.addView(tv(moneyWhole(goal.currency, dGoalContributed) + " of " + moneyWhole(goal.currency, goal.target) + " · " + iRound2 + "%", 13, false, this.cMuted));
            linearLayoutCard6.addView(progress(goal.target > d ? dGoalContributed / goal.target : d, this.cSaving));
        }
        linearLayoutCard6.setOnClickListener(new View.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.38
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.screen = "Goals";
                MainActivity.this.show(MainActivity.this.screen);
            }
        });
        LinearLayout.LayoutParams layoutParams7 = new LinearLayout.LayoutParams(0, -2, 1.0f);
        layoutParams7.setMargins(dp(5), 0, 0, 12);
        linearLayoutCard6.setLayoutParams(layoutParams7);
        if (homeCard("goals")) {
            linearLayoutHRow10.addView(linearLayoutCard6);
        }
        if (homeCard("budgets") && !homeCard("goals")) {
            layoutParams6.setMargins(0, 0, 0, 12);
        }
        if (homeCard("goals") && !homeCard("budgets")) {
            layoutParams7.setMargins(0, 0, 0, 12);
        }
        if (homeCard("budgets") || homeCard("goals")) {
            this.content.addView(linearLayoutHRow10);
        }
        LinearLayout linearLayoutCard7 = card();
        LinearLayout linearLayoutHRow11 = hRow();
        linearLayoutHRow11.addView(tv("▦  Templates", 16, true, this.cText), new LinearLayout.LayoutParams(0, -2, 1.0f));
        Button buttonBtn3 = btn(this.templates.isEmpty() ? "Add" : "Manage", this.cPeach, this.cBrown);
        buttonBtn3.setTextSize(13.0f);
        buttonBtn3.setOnClickListener(new View.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.39
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.screen = "Templates";
                MainActivity.this.show(MainActivity.this.screen);
            }
        });
        linearLayoutHRow11.addView(buttonBtn3);
        linearLayoutCard7.addView(linearLayoutHRow11);
        addSpacer(linearLayoutCard7, 8);
        if (this.templates.isEmpty()) {
            linearLayoutCard7.addView(tv("No templates yet. Save frequent entries for one-tap adding.", 13, false, this.cMuted));
            str4 = str14;
            d2 = d;
        } else {
            HorizontalScrollView horizontalScrollView = new HorizontalScrollView(this);
            horizontalScrollView.setHorizontalScrollBarEnabled(false);
            rememberHScroll(horizontalScrollView, "Home:templates");
            horizontalScrollView.setHorizontalScrollBarEnabled(false);
            LinearLayout linearLayoutHRow12 = hRow();
            Iterator<Template> it6 = this.templates.iterator();
            while (it6.hasNext()) {
                final Template next5 = it6.next();
                Category categoryCategoryById = categoryById(next5.categoryId);
                LinearLayout linearLayout3 = new LinearLayout(this);
                linearLayout3.setOrientation(1);
                linearLayout3.setGravity(17);
                linearLayout3.setPadding(dp(14), dp(10), dp(14), dp(10));
                makeTappable(linearLayout3, this.cInput, 18);
                View viewCategoryAvatar = categoryAvatar(categoryCategoryById);
                int iMin = Math.min(iconTileDp(), 46);
                String str23 = str14;
                double d17 = d;
                viewCategoryAvatar.setLayoutParams(lpM(dp(iMin), dp(iMin), 0, 0, 0, 4));
                linearLayout3.addView(viewCategoryAvatar);
                TextView textViewTv6 = tv(next5.name, 12, true, this.cText);
                textViewTv6.setGravity(17);
                textViewTv6.setMaxLines(1);
                textViewTv6.setEllipsize(TextUtils.TruncateAt.END);
                linearLayout3.addView(textViewTv6);
                if (next5.amount > d17 && (accountAccountById = accountById(next5.accountId)) != null) {
                    linearLayout3.addView(tv(moneyWhole(accountAccountById.currency, next5.amount), 11, false, this.cMuted));
                }
                linearLayout3.setOnClickListener(new View.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.40
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view) {
                        MainActivity.this.showTxDialog(null, next5.type, next5.goalId, next5);
                    }
                });
                linearLayout3.setOnLongClickListener(new View.OnLongClickListener() { // from class: com.tracker.hisaab.MainActivity.41
                    @Override // android.view.View.OnLongClickListener
                    public boolean onLongClick(View view) {
                        MainActivity.this.showTemplateDialog(next5);
                        return true;
                    }
                });
                LinearLayout.LayoutParams layoutParams8 = new LinearLayout.LayoutParams(dp(104), -2);
                layoutParams8.setMargins(0, 0, dp(8), 0);
                linearLayout3.setLayoutParams(layoutParams8);
                linearLayoutHRow12.addView(linearLayout3);
                d = d17;
                str14 = str23;
            }
            str4 = str14;
            d2 = d;
            horizontalScrollView.addView(linearLayoutHRow12);
            linearLayoutCard7.addView(horizontalScrollView);
        }
        if (homeCard("templates")) {
            this.content.addView(linearLayoutCard7);
        }
        LinearLayout linearLayoutHRow13 = hRow();
        LinearLayout linearLayoutCard8 = card();
        makeTappable(linearLayoutCard8, this.cCard, 24);
        linearLayoutCard8.addView(tv("☺  People", 15, true, this.cText));
        addSpacer(linearLayoutCard8, 4);
        HashMap map = new HashMap();
        HashMap map2 = new HashMap();
        Iterator<Tx> it7 = this.txs.iterator();
        while (it7.hasNext()) {
            Tx next6 = it7.next();
            String str24 = str17;
            if (next6.date.compareTo(str24) >= 0) {
                String str25 = str15;
                if (next6.date.compareTo(str25) > 0) {
                    str17 = str24;
                    str15 = str25;
                } else {
                    String str26 = str4;
                    if (str26.equals(txCurrency(next6))) {
                        if (next6.person == null || next6.person.length() <= 0) {
                            d4 = d2;
                        } else if (str3.equals(next6.type) || "income".equals(next6.type)) {
                            boolean zEquals = "income".equals(next6.type);
                            double d18 = next6.amount;
                            if (!zEquals) {
                                d18 = -d18;
                            }
                            d4 = d2;
                            map.put(next6.person, Double.valueOf((map.containsKey(next6.person) ? ((Double) map.get(next6.person)).doubleValue() : d4) + d18));
                        } else {
                            d4 = d2;
                        }
                        if (next6.place != null && next6.place.length() > 0 && str3.equals(next6.type)) {
                            map2.put(next6.place, Double.valueOf((map2.containsKey(next6.place) ? ((Double) map2.get(next6.place)).doubleValue() : d4) + next6.amount));
                        }
                        str4 = str26;
                        str17 = str24;
                        str15 = str25;
                        d2 = d4;
                    } else {
                        str4 = str26;
                        str17 = str24;
                        str15 = str25;
                    }
                }
            } else {
                str17 = str24;
            }
        }
        double d19 = d2;
        String str27 = str17;
        String str28 = str15;
        String str29 = str4;
        if (map.isEmpty()) {
            linearLayoutCard8.addView(tv("No people this month.\nTag entries with a person.", 13, false, this.cMuted));
            i2 = 0;
        } else {
            ArrayList arrayList3 = new ArrayList(map.entrySet());
            Collections.sort(arrayList3, new Comparator<Map.Entry<String, Double>>() { // from class: com.tracker.hisaab.MainActivity.42
                @Override // java.util.Comparator
                public int compare(Map.Entry<String, Double> entry2, Map.Entry<String, Double> entry3) {
                    return Double.compare(Math.abs(entry3.getValue().doubleValue()), Math.abs(entry2.getValue().doubleValue()));
                }
            });
            for (int i12 = 0; i12 < Math.min(3, arrayList3.size()); i12++) {
                LinearLayout linearLayoutHRow14 = hRow();
                linearLayoutHRow14.addView(tv((String) ((Map.Entry) arrayList3.get(i12)).getKey(), 13, false, this.cText), new LinearLayout.LayoutParams(0, -2, 1.0f));
                double dDoubleValue2 = ((Double) ((Map.Entry) arrayList3.get(i12)).getValue()).doubleValue();
                linearLayoutHRow14.addView(tv((dDoubleValue2 >= d19 ? "+" : "−") + moneyWhole(str29, Math.abs(dDoubleValue2)), 13, true, dDoubleValue2 >= d19 ? this.cIncome : this.cExpense));
                linearLayoutCard8.addView(linearLayoutHRow14);
            }
            i2 = 0;
            linearLayoutCard8.addView(tv("Net in/out per person", 11, false, this.cMuted));
        }
        linearLayoutCard8.setOnClickListener(new View.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.43
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.screen = "Search";
                MainActivity.this.show(MainActivity.this.screen);
            }
        });
        LinearLayout.LayoutParams layoutParams9 = new LinearLayout.LayoutParams(i2, -2, 1.0f);
        layoutParams9.setMargins(i2, i2, dp(5), 12);
        linearLayoutCard8.setLayoutParams(layoutParams9);
        if (homeCard("people")) {
            linearLayoutHRow13.addView(linearLayoutCard8);
        }
        LinearLayout linearLayoutCard9 = card();
        makeTappable(linearLayoutCard9, this.cCard, 24);
        linearLayoutCard9.addView(tv("⌖  Places", 15, true, this.cText));
        addSpacer(linearLayoutCard9, 4);
        if (map2.isEmpty()) {
            linearLayoutCard9.addView(tv("No places this month.\nTag entries with a place.", 13, false, this.cMuted));
            i3 = 0;
        } else {
            ArrayList arrayList4 = new ArrayList(map2.entrySet());
            Collections.sort(arrayList4, new Comparator<Map.Entry<String, Double>>() { // from class: com.tracker.hisaab.MainActivity.44
                @Override // java.util.Comparator
                public int compare(Map.Entry<String, Double> entry2, Map.Entry<String, Double> entry3) {
                    return Double.compare(entry3.getValue().doubleValue(), entry2.getValue().doubleValue());
                }
            });
            for (int i13 = 0; i13 < Math.min(3, arrayList4.size()); i13++) {
                LinearLayout linearLayoutHRow15 = hRow();
                linearLayoutHRow15.addView(tv((String) ((Map.Entry) arrayList4.get(i13)).getKey(), 13, false, this.cText), new LinearLayout.LayoutParams(0, -2, 1.0f));
                linearLayoutHRow15.addView(tv(moneyWhole(str29, ((Double) ((Map.Entry) arrayList4.get(i13)).getValue()).doubleValue()), 13, true, this.cText));
                linearLayoutCard9.addView(linearLayoutHRow15);
            }
            i3 = 0;
            linearLayoutCard9.addView(tv("Spending by place", 11, false, this.cMuted));
        }
        linearLayoutCard9.setOnClickListener(new View.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.45
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.screen = "Search";
                MainActivity.this.show(MainActivity.this.screen);
            }
        });
        LinearLayout.LayoutParams layoutParams10 = new LinearLayout.LayoutParams(i3, -2, 1.0f);
        layoutParams10.setMargins(dp(5), i3, i3, 12);
        linearLayoutCard9.setLayoutParams(layoutParams10);
        if (homeCard("places")) {
            linearLayoutHRow13.addView(linearLayoutCard9);
        }
        if (homeCard("people") && !homeCard("places")) {
            layoutParams9.setMargins(0, 0, 0, 12);
        }
        if (homeCard("places") && !homeCard("people")) {
            layoutParams10.setMargins(0, 0, 0, 12);
        }
        if (homeCard("people") || homeCard("places")) {
            this.content.addView(linearLayoutHRow13);
        }
        LinearLayout linearLayoutCard10 = card();
        makeTappable(linearLayoutCard10, this.cCard, 24);
        LinearLayout linearLayoutHRow16 = hRow();
        linearLayoutHRow16.addView(tv("⇄  Loans", 16, true, this.cText), new LinearLayout.LayoutParams(0, -2, 1.0f));
        Button buttonBtn4 = btn(this.loans.isEmpty() ? "Add loan" : "Manage", this.cPeach, this.cBrown);
        buttonBtn4.setTextSize(13.0f);
        buttonBtn4.setOnClickListener(new View.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.46
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.screen = "Loans";
                MainActivity.this.show(MainActivity.this.screen);
            }
        });
        linearLayoutHRow16.addView(buttonBtn4);
        linearLayoutCard10.addView(linearLayoutHRow16);
        addSpacer(linearLayoutCard10, 6);
        if (this.loans.isEmpty()) {
            linearLayoutCard10.addView(tv("No loans yet. Track money lent or borrowed with repayments.", 13, false, this.cMuted));
            str5 = str28;
        } else {
            Iterator<Loan> it8 = this.loans.iterator();
            double d20 = d19;
            double d21 = d20;
            int i14 = 0;
            while (it8.hasNext()) {
                Loan next7 = it8.next();
                String str30 = str28;
                double dLoanOutstanding = Logic.loanOutstanding(next7.amount, next7.repaid);
                if (dLoanOutstanding > d19) {
                    i14++;
                    if (str29.equals(next7.currency)) {
                        if ("lent".equals(next7.direction)) {
                            d20 += dLoanOutstanding;
                        } else {
                            d21 += dLoanOutstanding;
                        }
                    }
                }
                str28 = str30;
            }
            str5 = str28;
            linearLayoutCard10.addView(tv(i14 == 0 ? "All settled. Well done!" : i14 + " open · owed to you " + moneyWhole(str29, d20) + " · you owe " + moneyWhole(str29, d21), 14, false, this.cMuted));
        }
        linearLayoutCard10.setOnClickListener(new View.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.47
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.screen = "Loans";
                MainActivity.this.show(MainActivity.this.screen);
            }
        });
        if (homeCard("loans")) {
            this.content.addView(linearLayoutCard10);
        }
        LinearLayout linearLayoutCard11 = card();
        linearLayoutCard11.addView(tv("▦  Spending habits", 16, true, this.cText));
        addSpacer(linearLayoutCard11, 8);
        LinearLayout linearLayoutHRow17 = hRow();
        double dMax = d6 > 0.0d ? Math.max(d19, Math.min(1.0d, d8 / d6)) : 0.0d;
        if (this.budgets.isEmpty()) {
            d3 = dMax;
            size = 1.0d;
        } else {
            Iterator<Budget> it9 = this.budgets.iterator();
            int i15 = 0;
            while (it9.hasNext()) {
                Budget next8 = it9.next();
                String str31 = "weekly".equals(next8.period) ? strArr[0] : str27;
                String str32 = "weekly".equals(next8.period) ? strArr[1] : str5;
                Iterator<Tx> it10 = this.txs.iterator();
                double d22 = 0.0d;
                while (it10.hasNext()) {
                    Iterator<Budget> it11 = it9;
                    Tx next9 = it10.next();
                    double d23 = dMax;
                    if (str3.equals(next9.type) && next9.categoryId == next8.categoryId && next8.currency.equals(txCurrency(next9)) && next9.date.compareTo(str31) >= 0 && next9.date.compareTo(str32) <= 0) {
                        d22 += next9.amount;
                    }
                    it9 = it11;
                    dMax = d23;
                }
                Iterator<Budget> it12 = it9;
                double d24 = dMax;
                if (d22 <= next8.amount) {
                    i15++;
                }
                it9 = it12;
                dMax = d24;
            }
            d3 = dMax;
            size = i15 / this.budgets.size();
        }
        int iRound3 = d6 > 0.0d ? (int) Math.round(((Math.min(1.0d, d3 / 0.6d) * 0.7d) + (size * 0.3d)) * 100.0d) : (int) Math.round(size * 100.0d * 0.5d);
        linearLayoutHRow17.addView(new RingView(iRound3 / 100.0f, -2525434));
        LinearLayout linearLayout4 = new LinearLayout(this);
        linearLayout4.setOrientation(1);
        linearLayout4.setPadding(dp(14), 0, 0, 0);
        LinearLayout linearLayoutHRow18 = hRow();
        linearLayoutHRow18.addView(tv(String.valueOf(iRound3), 30, true, this.cText));
        linearLayoutHRow18.addView(tv("  of 100", 15, false, this.cMuted));
        linearLayout4.addView(linearLayoutHRow18);
        int i16 = Calendar.getInstance().get(5);
        double d25 = i16 > 0 ? d7 / i16 : 0.0d;
        if (!str7.equals(curMonthKey())) {
            r13 = 0;
        } else {
            int i17 = 0;
            int i18 = 1;
            while (i18 <= i16) {
                int i19 = i16;
                String str33 = str7 + "-" + String.format(Locale.US, "%02d", Integer.valueOf(i18));
                if (total(str3, str29, str33, str33) < d25) {
                    i17++;
                }
                i18++;
                i16 = i19;
            }
            r13 = 0;
            linearLayout4.addView(tv(i17 + " days under average", 13, false, this.cMuted));
        }
        linearLayout4.addView(tv("Based on how much you keep and budget limits.", 12, false, this.cMuted));
        linearLayoutHRow17.addView(linearLayout4, new LinearLayout.LayoutParams(r13, -2, 1.0f));
        linearLayoutCard11.addView(linearLayoutHRow17);
        ArrayList<Map.Entry<String, Double>> arrayListCatSpending2 = catSpending(str29, str27, str5);
        ArrayList<Map.Entry<String, Double>> arrayListCatSpending3 = catSpending(str29, strArrMonthRangeOf2[r13], strArrMonthRangeOf2[1]);
        HashMap map3 = new HashMap();
        Iterator<Map.Entry<String, Double>> it13 = arrayListCatSpending3.iterator();
        while (it13.hasNext()) {
            Map.Entry<String, Double> next10 = it13.next();
            map3.put(next10.getKey(), next10.getValue());
        }
        ArrayList arrayList5 = new ArrayList();
        Iterator<Map.Entry<String, Double>> it14 = arrayListCatSpending2.iterator();
        while (it14.hasNext()) {
            Map.Entry<String, Double> next11 = it14.next();
            arrayList5.add(new AbstractMap.SimpleEntry(next11.getKey(), Double.valueOf(next11.getValue().doubleValue() - (map3.containsKey(next11.getKey()) ? ((Double) map3.get(next11.getKey())).doubleValue() : 0.0d))));
        }
        Collections.sort(arrayList5, new Comparator<Map.Entry<String, Double>>() { // from class: com.tracker.hisaab.MainActivity.48
            @Override // java.util.Comparator
            public int compare(Map.Entry<String, Double> entry2, Map.Entry<String, Double> entry3) {
                return Double.compare(Math.abs(entry3.getValue().doubleValue()), Math.abs(entry2.getValue().doubleValue()));
            }
        });
        Iterator it15 = arrayList5.iterator();
        int i20 = 0;
        while (it15.hasNext()) {
            Map.Entry entry2 = (Map.Entry) it15.next();
            if (Math.abs(((Double) entry2.getValue()).doubleValue()) >= 1.0d && i20 < 3) {
                addSpacer(linearLayoutCard11, 6);
                LinearLayout linearLayoutHRow19 = hRow();
                linearLayoutHRow19.addView(tv(catEmoji(categoryByName((String) entry2.getKey())) + " " + ((String) entry2.getKey()), 13, false, this.cText), new LinearLayout.LayoutParams(0, -2, 1.0f));
                double dDoubleValue3 = ((Double) entry2.getValue()).doubleValue();
                linearLayoutHRow19.addView(tv((dDoubleValue3 > 0.0d ? "↗ " : "↘ ") + moneyWhole(str29, Math.abs(dDoubleValue3)) + " vs last month", 13, true, dDoubleValue3 > 0.0d ? this.cExpense : this.cIncome));
                linearLayoutHRow19.setPadding(dp(6), dp(6), dp(6), dp(6));
                makeTappable(linearLayoutHRow19, 0, 12);
                final Category categoryCategoryByName2 = categoryByName((String) entry2.getKey());
                linearLayoutHRow19.setOnClickListener(new View.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.49
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view) {
                        MainActivity.this.openCategoryDetail(categoryCategoryByName2);
                    }
                });
                linearLayoutCard11.addView(linearLayoutHRow19);
                i20++;
            }
        }
        if (homeCard("habits")) {
            this.content.addView(linearLayoutCard11);
        }
        LinearLayout linearLayoutHRow20 = hRow();
        linearLayoutHRow20.setPadding(dp(2), dp(6), 0, dp(8));
        linearLayoutHRow20.addView(tv("Recent transactions", 18, true, this.cBrown), new LinearLayout.LayoutParams(0, -2, 1.0f));
        Button buttonBtn5 = btn("See all", this.cPeach, this.cBrown);
        buttonBtn5.setTextSize(13.0f);
        buttonBtn5.setPadding(dp(14), dp(6), dp(14), dp(6));
        buttonBtn5.setOnClickListener(new View.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.50
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.screen = "Search";
                MainActivity.this.show(MainActivity.this.screen);
            }
        });
        linearLayoutHRow20.addView(buttonBtn5);
        this.content.addView(linearLayoutHRow20);
        ArrayList<Tx> arrayListSortedTxs = sortedTxs();
        if (arrayListSortedTxs.isEmpty()) {
            LinearLayout linearLayoutCard12 = card();
            linearLayoutCard12.addView(tv("No entries yet. Tap + to add today's first income, expense or saving.", 14, false, this.cMuted));
            this.content.addView(linearLayoutCard12);
        }
        if (!arrayListSortedTxs.isEmpty()) {
            LinearLayout linearLayoutCard13 = card();
            linearLayoutCard13.setPadding(dp(14), dp(6), dp(14), dp(6));
            int iMin2 = Math.min(6, arrayListSortedTxs.size());
            for (int i21 = 0; i21 < iMin2; i21++) {
                if (i21 > 0) {
                    linearLayoutCard13.addView(txDivider());
                }
                linearLayoutCard13.addView(txRow(arrayListSortedTxs.get(i21)));
            }
            this.content.addView(linearLayoutCard13);
        }
        this.content.addView(tv("Balance = opening + income − expenses − savings set aside ± transfers. Transfers don’t count as income or spending.", 12, false, this.cMuted));
    }

    void pickMonth(String str, final boolean z) {
        final ArrayList arrayList = new ArrayList();
        ArrayList arrayList2 = new ArrayList();
        for (int i = 0; i < 12; i++) {
            String strMonthKeyAdd = monthKeyAdd(curMonthKey(), -i);
            arrayList.add(strMonthKeyAdd);
            arrayList2.add(monthLabel(strMonthKeyAdd, true));
        }
        builder().setTitle("Choose month").setItems((CharSequence[]) arrayList2.toArray(new String[0]), new DialogInterface.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.51
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i2) {
                if (z) {
                    MainActivity.this.homeMonth = (String) arrayList.get(i2);
                } else {
                    MainActivity.this.reportMonth = (String) arrayList.get(i2);
                }
                MainActivity.this.show(MainActivity.this.screen);
            }
        }).show();
    }

    ArrayList<Tx> sortedTxs() {
        if (this.sortedCache != null) {
            return this.sortedCache;
        }
        ArrayList<Tx> arrayList = new ArrayList<>(this.txs);
        Collections.sort(arrayList, new Comparator<Tx>() { // from class: com.tracker.hisaab.MainActivity.52
            @Override // java.util.Comparator
            public int compare(Tx tx, Tx tx2) {
                int iCompareTo = tx2.date.compareTo(tx.date);
                if (iCompareTo != 0) {
                    return iCompareTo;
                }
                int iCompareTo2 = Logic.timeSortKey(tx2.time).compareTo(Logic.timeSortKey(tx.time));
                return iCompareTo2 != 0 ? iCompareTo2 : tx.id < tx2.id ? 1 : -1;
            }
        });
        this.sortedCache = arrayList;
        return arrayList;
    }

    View txDivider() {
        View view = new View(this);
        view.setBackgroundColor(this.cBorder);
        view.setLayoutParams(lpM(-1, 1, dp(58), 0, 0, 0));
        return view;
    }

    View txRow(final Tx tx) {
        int i;
        int i2;
        int i3;
        Category categoryCategoryById = categoryById(tx.categoryId);
        Account accountAccountById = accountById(tx.accountId);
        boolean zEquals = "transfer".equals(tx.type);
        LinearLayout linearLayoutHRow = hRow();
        linearLayoutHRow.setPadding(0, dp(this.prefRowCompact ? 3 : 7), 0, dp(this.prefRowCompact ? 3 : 7));
        if (!zEquals) {
            linearLayoutHRow.addView(categoryCategoryById != null ? categoryAvatar(categoryCategoryById) : emojiTile(Logic.defaultCategoryEmoji(tx.type, tx.type), tx.type, catColor(categoryCategoryById)));
        } else {
            int iIconTileDp = iconTileDp();
            if ("small".equals(this.prefIconSize)) {
                i3 = 15;
            } else {
                i3 = "large".equals(this.prefIconSize) ? 21 : 18;
            }
            TextView textViewTv = tv("⇄", i3, true, this.dark ? -8400448 : -16027003);
            textViewTv.setGravity(17);
            textViewTv.setBackground(roundBg(this.dark ? -15254986 : -2886932, iconTileRadius(iIconTileDp)));
            textViewTv.setLayoutParams(lpM(dp(iIconTileDp), dp(iIconTileDp), 0, 0, 12, 0));
            linearLayoutHRow.addView(textViewTv);
        }
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        TextView textViewTv2 = tv((tx.note == null || tx.note.length() <= 0) ? categoryCategoryById == null ? tx.type : categoryCategoryById.name : tx.note, this.prefRowCompact ? 14 : 16, true, this.cText);
        textViewTv2.setMaxLines(1);
        textViewTv2.setEllipsize(TextUtils.TruncateAt.END);
        linearLayout.addView(textViewTv2);
        String strShortDate = shortDate(tx.date);
        String time12 = Logic.formatTime12(tx.time);
        ArrayList arrayList = new ArrayList();
        if (this.prefRowTime && time12.length() > 0) {
            arrayList.add(time12);
        }
        arrayList.add(strShortDate);
        String str = "";
        if (zEquals) {
            Account accountAccountById2 = accountById(tx.fromAccountId);
            Account accountAccountById3 = accountById(tx.toAccountId);
            if (!this.prefRowAccount) {
                arrayList.add("Transfer");
            } else if (tx.fromAccountId != 0 && tx.toAccountId != 0) {
                arrayList.add("Transfer · " + (accountAccountById2 == null ? "?" : accountAccountById2.name) + " → " + (accountAccountById3 != null ? accountAccountById3.name : "?"));
            } else if (tx.toAccountId != 0) {
                arrayList.add("Transfer in · " + (accountAccountById3 == null ? "" : accountAccountById3.name));
            } else {
                arrayList.add("Transfer out · " + (accountAccountById2 == null ? "" : accountAccountById2.name));
            }
            if (this.prefRowCategory && categoryCategoryById != null && tx.note != null && tx.note.length() > 0) {
                arrayList.add(categoryCategoryById.name);
            }
        } else {
            if (this.prefRowAccount && accountAccountById != null) {
                arrayList.add(accountAccountById.name);
            }
            if (this.prefRowCategory && tx.note != null && tx.note.length() > 0 && categoryCategoryById != null) {
                arrayList.add(categoryCategoryById.name);
            }
        }
        if (this.prefRowDescription && tx.description != null && tx.description.length() > 0) {
            arrayList.add(tx.description);
        }
        if (this.prefRowPersonPlace) {
            if (tx.person != null && tx.person.length() > 0) {
                arrayList.add(tx.person);
            }
            if (tx.place != null && tx.place.length() > 0) {
                arrayList.add(tx.place);
            }
        }
        StringBuilder sb = new StringBuilder();
        Iterator it = arrayList.iterator();
        while (it.hasNext()) {
            String str2 = (String) it.next();
            if (sb.length() > 0) {
                sb.append(" · ");
            }
            sb.append(str2);
        }
        TextView textViewTv3 = tv(sb.toString(), this.prefRowCompact ? 12 : 13, false, this.cMuted);
        textViewTv3.setMaxLines(1);
        textViewTv3.setEllipsize(TextUtils.TruncateAt.END);
        linearLayout.addView(textViewTv3);
        linearLayoutHRow.addView(linearLayout, new LinearLayout.LayoutParams(0, -2, 1.0f));
        if (tx.receipt != null && tx.receipt.length() > 0) {
            TextView textViewTv4 = tv("📎", 16, false, this.cMuted);
            textViewTv4.setGravity(17);
            i = 16;
            textViewTv4.setLayoutParams(lpM(dp(36), dp(40), 0, 0, 2, 0));
            textViewTv4.setContentDescription("View receipt");
            textViewTv4.setOnClickListener(new View.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.53
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    MainActivity.this.showReceiptViewer(tx);
                }
            });
            linearLayoutHRow.addView(textViewTv4);
        } else {
            i = 16;
        }
        if (zEquals) {
            i2 = -16027003;
        } else {
            i2 = "income".equals(tx.type) ? this.cIncome : "saving".equals(tx.type) ? this.cSaving : this.cExpense;
        }
        String str3 = "+ ";
        if (!"income".equals(tx.type) && (!zEquals || tx.fromAccountId != 0 || tx.toAccountId == 0)) {
            if (zEquals && tx.toAccountId == 0 && tx.fromAccountId != 0) {
                str = "− ";
            }
            str3 = str;
        }
        linearLayoutHRow.addView(tv(str3 + money(txCurrency(tx), tx.amount), this.prefRowCompact ? 14 : i, true, i2));
        linearLayoutHRow.setPadding(dp(2), dp(this.prefRowCompact ? 6 : 10), dp(2), dp(this.prefRowCompact ? 6 : 10));
        makeTappable(linearLayoutHRow, 0, 14);
        linearLayoutHRow.setContentDescription("Transaction. Tap for details.");
        linearLayoutHRow.setOnClickListener(new View.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.54
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.showTxActionSheet(tx);
            }
        });
        linearLayoutHRow.setOnLongClickListener(new View.OnLongClickListener() { // from class: com.tracker.hisaab.MainActivity.55
            @Override // android.view.View.OnLongClickListener
            public boolean onLongClick(View view) {
                MainActivity.this.showTxActionSheet(tx);
                return true;
            }
        });
        return linearLayoutHRow;
    }

    void duplicateTx(Tx tx) {
        Tx tx2 = new Tx();
        long j = this.nextId;
        this.nextId = 1 + j;
        tx2.id = j;
        tx2.type = tx.type;
        tx2.amount = tx.amount;
        tx2.categoryId = tx.categoryId;
        tx2.accountId = tx.accountId;
        tx2.fromAccountId = tx.fromAccountId;
        tx2.toAccountId = tx.toAccountId;
        tx2.date = today();
        tx2.time = nowTime();
        tx2.note = tx.note;
        tx2.description = tx.description;
        tx2.person = tx.person;
        tx2.place = tx.place;
        tx2.goalId = tx.goalId;
        tx2.receipt = "";
        this.txs.add(tx2);
        save();
        show(this.screen);
        toast("Duplicated for today");
    }

    void showTxActionSheet(final Tx tx) {
        int i;
        int i2;
        float f;
        View viewCategoryAvatar;
        String str;
        String str2;
        int i3;
        LinearLayout linearLayout;
        Category categoryCategoryById = categoryById(tx.categoryId);
        Account accountAccountById = accountById(tx.accountId);
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(1);
        ScrollView scrollView = new ScrollView(this);
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(1);
        linearLayout2.setPadding(dp(18), dp(12), dp(18), dp(24));
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setColor(this.cBg);
        gradientDrawable.setCornerRadii(new float[]{dp(28), dp(28), dp(28), dp(28), 0.0f, 0.0f, 0.0f, 0.0f});
        linearLayout2.setBackground(gradientDrawable);
        View view = new View(this);
        view.setBackground(roundBg(this.cBorder, 3));
        LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(dp(44), dp(5));
        layoutParams.gravity = 1;
        layoutParams.setMargins(0, 0, 0, dp(14));
        view.setLayoutParams(layoutParams);
        linearLayout2.addView(view);
        if ("transfer".equals(tx.type)) {
            i = -16027003;
        } else {
            i = "income".equals(tx.type) ? this.cIncome : "saving".equals(tx.type) ? this.cSaving : this.cExpense;
        }
        LinearLayout linearLayout3 = new LinearLayout(this);
        linearLayout3.setOrientation(1);
        linearLayout3.setPadding(dp(18), dp(16), dp(18), dp(16));
        if (this.dark) {
            i2 = -14871536;
            f = 0.78f;
        } else {
            i2 = -1;
            f = 0.86f;
        }
        linearLayout3.setBackground(roundBg(mixColor(i, i2, f), 24));
        int i4 = i;
        linearLayout3.setLayoutParams(lpM(-1, -2, 0, 0, 0, 12));
        LinearLayout linearLayoutHRow = hRow();
        if ("transfer".equals(tx.type)) {
            viewCategoryAvatar = emojiTile("⇄", "Transfer", -16027003);
        } else {
            viewCategoryAvatar = categoryCategoryById != null ? categoryAvatar(categoryCategoryById) : emojiTile(Logic.defaultCategoryEmoji(tx.type, tx.type), tx.type, catColor(categoryCategoryById));
        }
        linearLayoutHRow.addView(viewCategoryAvatar);
        LinearLayout linearLayout4 = new LinearLayout(this);
        linearLayout4.setOrientation(1);
        TextView textViewTv = tv((tx.note == null || tx.note.length() <= 0) ? categoryCategoryById == null ? tx.type : categoryCategoryById.name : tx.note, 19, true, this.cText);
        textViewTv.setMaxLines(2);
        linearLayout4.addView(textViewTv);
        StringBuilder sb = new StringBuilder(prettyDate(tx.date));
        String time12 = Logic.formatTime12(tx.time);
        if (time12.length() > 0) {
            sb.append(" at ").append(time12);
        }
        linearLayout4.addView(tv(sb.toString(), 13, false, this.cMuted));
        linearLayoutHRow.addView(linearLayout4, new LinearLayout.LayoutParams(0, -2, 1.0f));
        linearLayout3.addView(linearLayoutHRow);
        addSpacer(linearLayout3, 10);
        TextView textViewTv2 = tv(money(txCurrency(tx), tx.amount), 34, true, i4);
        textViewTv2.setMaxLines(1);
        textViewTv2.setAutoSizeTextTypeUniformWithConfiguration(20, 34, 2, 2);
        linearLayout3.addView(textViewTv2);
        if ("income".equals(tx.type)) {
            str = "Income";
        } else if ("expense".equals(tx.type)) {
            str = "Expense";
        } else {
            str = "saving".equals(tx.type) ? "Saving" : "Transfer";
        }
        if ("transfer".equals(tx.type)) {
            Account accountAccountById2 = accountById(tx.fromAccountId);
            Account accountAccountById3 = accountById(tx.toAccountId);
            str2 = (accountAccountById2 == null ? "Outside" : accountAccountById2.name) + " → " + (accountAccountById3 == null ? "Outside" : accountAccountById3.name);
        } else {
            str2 = accountAccountById == null ? "" : accountAccountById.name;
        }
        int i5 = 14;
        linearLayout3.addView(tv(str + (str2.length() > 0 ? " · " + str2 : ""), 14, false, this.cMuted));
        linearLayout2.addView(linearLayout3);
        if (categoryCategoryById != null) {
            LinearLayout linearLayout5 = new LinearLayout(this);
            linearLayout5.setOrientation(1);
            linearLayout5.setPadding(dp(16), dp(12), dp(16), dp(12));
            linearLayout5.setBackground(roundBg(this.cCard, 20));
            i3 = 13;
            linearLayout5.setLayoutParams(lpM(-1, -2, 0, 0, 0, 12));
            LinearLayout linearLayoutHRow2 = hRow();
            linearLayoutHRow2.addView(categoryAvatar(categoryCategoryById));
            LinearLayout linearLayout6 = new LinearLayout(this);
            linearLayout6.setOrientation(1);
            linearLayout6.addView(tv("Category", 12, false, this.cMuted));
            linearLayout6.addView(tv(categoryCategoryById.name, 16, true, this.cText));
            linearLayoutHRow2.addView(linearLayout6);
            linearLayout5.addView(linearLayoutHRow2);
            linearLayout2.addView(linearLayout5);
        } else {
            i3 = 13;
        }
        if (tx.description != null && tx.description.length() > 0) {
            linearLayout2.addView(tv(tx.description, 14, false, this.cText));
        }
        if (tx.person != null && tx.person.length() > 0) {
            linearLayout2.addView(tv("Person: " + tx.person, i3, false, this.cMuted));
        }
        if (tx.place != null && tx.place.length() > 0) {
            linearLayout2.addView(tv("Place: " + tx.place, i3, false, this.cMuted));
        }
        TextView textViewTv3 = tv("Created on " + prettyDate(tx.date), i3, false, this.cMuted);
        textViewTv3.setGravity(17);
        textViewTv3.setPadding(0, dp(8), 0, dp(14));
        linearLayout2.addView(textViewTv3);
        final Runnable runnable = new Runnable() { // from class: com.tracker.hisaab.MainActivity.56
            @Override // java.lang.Runnable
            public void run() {
                dialog.dismiss();
            }
        };
        if (tx.receipt != null && tx.receipt.length() > 0) {
            addSheetAction(linearLayout2, "📎  View receipt", this.cInput, this.cText, new Runnable() { // from class: com.tracker.hisaab.MainActivity.57
                @Override // java.lang.Runnable
                public void run() {
                    runnable.run();
                    MainActivity.this.showReceiptViewer(tx);
                }
            });
            linearLayout = linearLayout2;
        } else {
            linearLayout = linearLayout2;
        }
        LinearLayout linearLayoutHRow3 = hRow();
        Button buttonBtn = btn("⧉ Copy", this.cInput, this.cText);
        Button buttonBtn2 = btn("⑂ Split", this.cInput, this.cText);
        Button buttonBtn3 = btn("🗑 Delete", this.dark ? -12967390 : -269344, this.cExpense);
        final Button[] buttonArr = {buttonBtn, buttonBtn2, buttonBtn3};
        int i6 = 0;
        while (i6 < 3) {
            buttonArr[i6].setTextSize(15.0f);
            buttonArr[i6].setTypeface(Typeface.DEFAULT_BOLD);
            Button[] buttonArr2 = buttonArr;
            buttonArr[i6].setPadding(dp(6), dp(i5), dp(6), dp(i5));
            LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(0, -2, 1.0f);
            layoutParams2.setMargins(i6 == 0 ? 0 : dp(4), 0, i6 == 2 ? 0 : dp(4), dp(10));
            linearLayoutHRow3.addView(buttonArr2[i6], layoutParams2);
            i6++;
            i5 = 14;
        }
        buttonBtn.setBackground(rippleBg(this.cInput, 18));
        buttonBtn2.setBackground(rippleBg(this.cInput, 18));
        buttonBtn3.setBackground(rippleBg(this.dark ? -12967390 : -269344, 18));
        buttonBtn.setOnClickListener(new View.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.58
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                runnable.run();
                MainActivity.this.duplicateTx(tx);
            }
        });
        buttonBtn2.setOnClickListener(new View.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.59
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                runnable.run();
                MainActivity.this.showSplitDialog(tx);
            }
        });
        buttonBtn3.setOnClickListener(new View.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.60
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                runnable.run();
                MainActivity.this.confirmDeleteTx(tx);
            }
        });
        linearLayout.addView(linearLayoutHRow3);
        Button buttonBtn4 = btn("✎  Edit", this.cAccent, this.cOnAccent);
        buttonBtn4.setTextSize(17.0f);
        buttonBtn4.setTypeface(Typeface.DEFAULT_BOLD);
        buttonBtn4.setPadding(dp(16), dp(16), dp(16), dp(16));
        buttonBtn4.setBackground(rippleBg(this.cAccent, 20));
        buttonBtn4.setLayoutParams(lpM(-1, -2, 0, 0, 0, 4));
        buttonBtn4.setOnClickListener(new View.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.61
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                runnable.run();
                MainActivity.this.showTxDialog(tx, tx.type, tx.goalId);
            }
        });
        linearLayout.addView(buttonBtn4);
        scrollView.addView(linearLayout);
        dialog.setContentView(scrollView);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(0));
            window.setLayout(-1, -2);
            window.setGravity(80);
            window.setDimAmount(0.45f);
            window.setWindowAnimations(R.style.SheetAnimation);
        }
        dialog.show();
    }

    void showSplitDialog(final Tx tx) {
        if ("transfer".equals(tx.type)) {
            toast("Transfers cannot be split");
            return;
        }
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setPadding(dp(18), dp(8), dp(18), dp(6));
        linearLayout.addView(tv("Split " + money(txCurrency(tx), tx.amount) + " into parts. Parts must add up to the original amount.", 13, false, this.cMuted));
        addSpacer(linearLayout, 8);
        final LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(1);
        linearLayout.addView(linearLayout2);
        final ArrayList arrayList = new ArrayList();
        final ArrayList arrayList2 = new ArrayList();
        final ArrayList arrayList3 = new ArrayList();
        Iterator<Category> it = this.categories.iterator();
        while (it.hasNext()) {
            Category next = it.next();
            if (next.type.equals(tx.type) || "expense".equals(next.type)) {
                arrayList3.add(next);
            }
        }
        final ArrayList arrayList4 = new ArrayList();
        Iterator it2 = arrayList3.iterator();
        while (it2.hasNext()) {
            arrayList4.add(((Category) it2.next()).name);
        }
        final Runnable[] runnableArr = {new Runnable() { // from class: com.tracker.hisaab.MainActivity.62
            @Override // java.lang.Runnable
            public void run() {
                LinearLayout linearLayoutHRow = MainActivity.this.hRow();
                EditText editTextInput = MainActivity.this.input("Amount", "", 8194);
                editTextInput.setLayoutParams(new LinearLayout.LayoutParams(0, -2, 1.0f));
                linearLayoutHRow.addView(editTextInput);
                int i = 0;
                for (int i2 = 0; i2 < arrayList3.size(); i2++) {
                    if (((Category) arrayList3.get(i2)).id == tx.categoryId) {
                        i = i2;
                    }
                }
                Spinner spinner = MainActivity.this.spinner(arrayList4, i);
                LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, -2, 1.2f);
                layoutParams.setMargins(MainActivity.this.dp(8), 4, 0, 10);
                spinner.setLayoutParams(layoutParams);
                linearLayoutHRow.addView(spinner);
                linearLayout2.addView(linearLayoutHRow);
                arrayList.add(editTextInput);
                arrayList2.add(spinner);
            }
        }};
        runnableArr[0].run();
        runnableArr[0].run();
        Button buttonBtn = btn("+ Add part", this.cInput, this.cAccent);
        buttonBtn.setOnClickListener(new View.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.63
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                if (arrayList.size() >= 8) {
                    MainActivity.this.toast("Maximum 8 parts");
                } else {
                    runnableArr[0].run();
                }
            }
        });
        linearLayout.addView(buttonBtn);
        ScrollView scrollView = new ScrollView(this);
        scrollView.addView(linearLayout);
        builder().setTitle("Split transaction").setView(scrollView).setNegativeButton("Cancel", (DialogInterface.OnClickListener) null).setPositiveButton("Split", new DialogInterface.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.64
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i) {
                int size = arrayList.size();
                double[] dArr = new double[size];
                int i2 = 0;
                for (int i3 = 0; i3 < arrayList.size(); i3++) {
                    dArr[i3] = MainActivity.this.evalExpr(((EditText) arrayList.get(i3)).getText().toString());
                }
                if (!Logic.splitValid(tx.amount, dArr)) {
                    MainActivity.this.toast("Parts must add up to " + MainActivity.this.money(MainActivity.this.txCurrency(tx), tx.amount));
                    return;
                }
                int iIndexOf = MainActivity.this.txs.indexOf(tx);
                MainActivity.this.txs.remove(tx);
                while (i2 < size) {
                    Tx tx2 = new Tx();
                    MainActivity mainActivity = MainActivity.this;
                    long j = mainActivity.nextId;
                    mainActivity.nextId = 1 + j;
                    tx2.id = j;
                    tx2.type = tx.type;
                    tx2.amount = Logic.round2(dArr[i2]);
                    int selectedItemPosition = ((Spinner) arrayList2.get(i2)).getSelectedItemPosition();
                    tx2.categoryId = (selectedItemPosition < 0 || selectedItemPosition >= arrayList3.size()) ? tx.categoryId : ((Category) arrayList3.get(selectedItemPosition)).id;
                    tx2.accountId = tx.accountId;
                    tx2.date = tx.date;
                    tx2.time = tx.time;
                    tx2.note = tx.note;
                    tx2.description = tx.description;
                    tx2.person = tx.person;
                    tx2.place = tx.place;
                    tx2.goalId = tx.goalId;
                    tx2.receipt = i2 == 0 ? tx.receipt : "";
                    MainActivity.this.txs.add(Math.min(iIndexOf + i2, MainActivity.this.txs.size()), tx2);
                    i2++;
                }
                MainActivity.this.save();
                MainActivity.this.show(MainActivity.this.screen);
                MainActivity.this.toast("Split into " + size + " parts");
            }
        }).show();
    }

    void addSheetAction(LinearLayout linearLayout, String str, int i, int i2, final Runnable runnable) {
        Button buttonBtn = btn(str, i, i2);
        buttonBtn.setTextSize(16.0f);
        buttonBtn.setTypeface(Typeface.DEFAULT_BOLD);
        buttonBtn.setPadding(dp(16), dp(15), dp(16), dp(15));
        buttonBtn.setBackground(rippleBg(i, 18));
        buttonBtn.setLayoutParams(lpM(-1, -2, 0, 0, 0, 10));
        buttonBtn.setOnClickListener(new View.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.65
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                runnable.run();
            }
        });
        linearLayout.addView(buttonBtn);
    }

    void confirmDeleteTx(final Tx tx) {
        builder().setTitle("Delete entry?").setMessage("‘" + ((tx.note == null || tx.note.length() <= 0) ? tx.type : tx.note) + "’ · " + money(txCurrency(tx), tx.amount) + "\n\nThis entry will be removed permanently.").setNegativeButton("Cancel", (DialogInterface.OnClickListener) null).setPositiveButton("Delete", new DialogInterface.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.66
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i) {
                MainActivity.this.deleteReceiptFile(tx.receipt);
                MainActivity.this.txs.remove(tx);
                MainActivity.this.save();
                MainActivity.this.closeTxForm();
                MainActivity.this.show(MainActivity.this.screen);
                MainActivity.this.toast("Deleted");
            }
        }).show();
    }

    void openAccountDetail(Account account) {
        if (account == null) {
            return;
        }
        pushFrame();
        this.detailAccountId = account.id;
        this.detailAccountTxLimit = 60;
        this.accountCatDonut = false;
        this.navDirection = 1;
        show("AccountDetail");
    }

    void openCategoryDetail(Category category) {
        if (category == null) {
            return;
        }
        pushFrame();
        this.detailCategoryId = category.id;
        this.detailCategoryTxLimit = 60;
        this.navDirection = 1;
        show("CategoryDetail");
    }

    LinearLayout detailHeader(String str) {
        LinearLayout linearLayoutHRow = hRow();
        linearLayoutHRow.setPadding(0, dp(4), 0, dp(14));
        Button buttonBtn = btn("←", 0, this.cText);
        buttonBtn.setTextSize(24.0f);
        buttonBtn.setPadding(dp(4), dp(2), dp(14), dp(2));
        buttonBtn.setContentDescription("Back");
        buttonBtn.setOnClickListener(new View.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.67
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.handleBack();
            }
        });
        linearLayoutHRow.addView(buttonBtn);
        TextView textViewTv = tv(str, 26, true, this.cText);
        textViewTv.setMaxLines(1);
        textViewTv.setEllipsize(TextUtils.TruncateAt.END);
        linearLayoutHRow.addView(textViewTv, new LinearLayout.LayoutParams(0, -2, 1.0f));
        return linearLayoutHRow;
    }

    void addGroupedTxList(LinearLayout linearLayout, ArrayList<Tx> arrayList, int i, final Runnable runnable) {
        int i2 = 0;
        if (arrayList.isEmpty()) {
            LinearLayout linearLayoutCard = card();
            linearLayoutCard.addView(tv("No transactions yet.", 14, false, this.cMuted));
            linearLayout.addView(linearLayoutCard);
            return;
        }
        Iterator<Tx> it = arrayList.iterator();
        String str = null;
        LinearLayout linearLayoutCard2 = null;
        while (it.hasNext()) {
            Tx next = it.next();
            if (i2 >= i) {
                break;
            }
            if (!next.date.equals(str)) {
                str = next.date;
                linearLayoutCard2 = card();
                linearLayoutCard2.addView(tv(prettyDate(next.date), 14, true, this.cAccent));
                linearLayout.addView(linearLayoutCard2);
            }
            if (i2 > 0 && linearLayoutCard2.getChildCount() > 1) {
                linearLayoutCard2.addView(txDivider());
            }
            linearLayoutCard2.addView(txRow(next));
            i2++;
        }
        if (arrayList.size() > i2) {
            Button buttonBtn = btn("Show more (" + (arrayList.size() - i2) + " remaining)", this.cPeach, this.cBrown);
            buttonBtn.setOnClickListener(new View.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.68
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    runnable.run();
                }
            });
            linearLayout.addView(buttonBtn);
            addSpacer(linearLayout, 8);
        }
    }

    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Removed duplicated region for block: B:50:0x0259  */
    /* JADX WARN: Removed duplicated region for block: B:81:0x03d5  */
    /* JADX WARN: Type inference failed for: r11v0, types: [android.widget.LinearLayout] */
    /* JADX WARN: Type inference failed for: r11v18, types: [android.view.View, android.widget.LinearLayout] */
    /* JADX WARN: Type inference failed for: r16v1, types: [android.view.View, android.widget.LinearLayout] */
    /* JADX WARN: Type inference failed for: r1v29, types: [android.widget.LinearLayout] */
    /* JADX WARN: Type inference failed for: r1v33, types: [android.view.View, android.widget.LinearLayout] */
    /* JADX WARN: Type inference failed for: r1v65, types: [android.widget.LinearLayout] */
    /* JADX WARN: Type inference failed for: r2v34, types: [android.widget.LinearLayout] */
    /* JADX WARN: Type inference failed for: r31v0, types: [android.content.Context, com.tracker.hisaab.MainActivity] */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    void showAccountDetail() {
        final Account acc = accountByIdExact(detailAccountId);
        if (acc == null) { show("Accounts"); return; }
        content.addView(detailHeader(acc.name));
        int idx = Math.max(0, accounts.indexOf(acc));
        LinearLayout card = accountCardView(acc, idx, true);
        card.setOnClickListener(null); card.setClickable(false);
        card.setLayoutParams(lpM(ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,0,0,0,12));
        content.addView(card);
        LinearLayout actions = hRow();
        String[] labels = {"Edit","Adjust balance","Delete"};
        for (int i=0;i<labels.length;i++) {
            final int which=i;
            Button b=btn(labels[i], i==2?cExpense:cInput, i==2?0xFFFFFFFF:cText);
            b.setPadding(dp(10),dp(10),dp(10),dp(10));
            b.setBackground(rippleBg(i==2?cExpense:cInput,16));
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT,1f);
            lp.setMargins(i==0?0:dp(4),0,i==2?0:dp(4),0);
            b.setLayoutParams(lp);
            b.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){
                if (which==0) showAccountDialog(acc);
                else if (which==1) showAdjustBalanceDialog(acc);
                else showDeleteAccountDialog(acc);
            }});
            actions.addView(b);
        }
        content.addView(actions); addSpacer(content,12);
        double inAll=0,outAll=0;
        java.util.LinkedHashMap<String,Double> byCat=new java.util.LinkedHashMap<String,Double>();
        ArrayList<Tx> mine=new ArrayList<Tx>();
        for (Tx t: sortedTxs()) {
            if (t.accountId!=acc.id && t.fromAccountId!=acc.id && t.toAccountId!=acc.id) continue;
            mine.add(t);
            if (t.accountId==acc.id) {
                if ("income".equals(t.type)) inAll+=t.amount;
                else if ("expense".equals(t.type)||"saving".equals(t.type)) {
                    outAll+=t.amount;
                    Category c=categoryById(t.categoryId);
                    String n=c==null?"Other":c.name;
                    byCat.put(n,(byCat.containsKey(n)?byCat.get(n):0)+t.amount);
                }
            }
        }
        LinearLayout io=hRow();
        LinearLayout inC=card(); inC.setLayoutParams(new LinearLayout.LayoutParams(0,
            ViewGroup.LayoutParams.WRAP_CONTENT,1f));
        inC.addView(tv("Income (all time)",12,true,cMuted));
        inC.addView(tv(money(acc.currency,inAll),18,true,cIncome));
        LinearLayout outC=card();
        LinearLayout.LayoutParams olp=new LinearLayout.LayoutParams(0,
            ViewGroup.LayoutParams.WRAP_CONTENT,1f); olp.setMargins(dp(10),0,0,0);
        outC.setLayoutParams(olp);
        outC.addView(tv("Expense (all time)",12,true,cMuted));
        outC.addView(tv(money(acc.currency,outAll),18,true,cExpense));
        io.addView(inC); io.addView(outC); content.addView(io);
        if (!byCat.isEmpty()) {
            content.addView(sectionTitle("Categories spent"));
            ArrayList<Map.Entry<String,Double>> list=
                new ArrayList<Map.Entry<String,Double>>(byCat.entrySet());
            Collections.sort(list,new Comparator<Map.Entry<String,Double>>(){
                public int compare(Map.Entry<String,Double> a,Map.Entry<String,Double> b){
                    return Double.compare(b.getValue(),a.getValue()); }});
            LinearLayout cc=card();
            boolean first=true;
            for (Map.Entry<String,Double> e: list) {
                if (!first) cc.addView(txDivider());
                first=false;
                final Category cat=categoryByName(e.getKey());
                LinearLayout r=hRow(); r.setPadding(0,dp(8),0,dp(8));
                if (cat!=null) r.addView(categoryAvatar(cat));
                TextView n=tv(e.getKey(),15,false,cText); n.setMaxLines(1);
                n.setEllipsize(TextUtils.TruncateAt.END);
                r.addView(n,new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT,1f));
                double pct=outAll>0?e.getValue()/outAll*100:0;
                r.addView(tv(money(acc.currency,e.getValue())+"  "+
                    String.format(Locale.US,"%.0f%%",pct),14,true,cText));
                if (cat!=null) {
                    r.setClickable(true);
                    r.setOnClickListener(new View.OnClickListener(){
                        public void onClick(View v){ openCategoryDetail(cat); }});
                }
                cc.addView(r);
            }
            content.addView(cc);
        }
        content.addView(sectionTitle("Transactions"));
        if (mine.isEmpty()) {
            LinearLayout c=card();
            c.addView(tv("No transactions yet.",14,false,cMuted));
            content.addView(c);
        } else {
            addGroupedTxList(content, mine, detailAccountTxLimit, new Runnable(){
                public void run(){ detailAccountTxLimit+=60; show(screen); }});
        }
    }


    void showCategoryDetail() {
        String str;
        int i;
        char c;
        final Category categoryCategoryById = categoryById(this.detailCategoryId);
        if (categoryCategoryById == null) {
            show("Reports");
            return;
        }
        this.content.addView(detailHeader(categoryCategoryById.name));
        String strCurMonthKey = curMonthKey();
        String strMonthKeyAdd = monthKeyAdd(strCurMonthKey, -1);
        LinkedHashMap linkedHashMap = new LinkedHashMap();
        ArrayList<Tx> arrayList = new ArrayList<>();
        Iterator<Tx> it = sortedTxs().iterator();
        String str2 = null;
        char c2 = 0;
        String str3 = null;
        int i2 = 0;
        while (it.hasNext()) {
            Tx next = it.next();
            if (next.categoryId == categoryCategoryById.id) {
                arrayList.add(next);
                i2++;
                if (str2 == null || next.date.compareTo(str2) < 0) {
                    str2 = next.date;
                }
                if (str3 == null || next.date.compareTo(str3) > 0) {
                    str3 = next.date;
                }
                String strTxCurrency = txCurrency(next);
                double[] dArr = (double[]) linkedHashMap.get(strTxCurrency);
                if (dArr == null) {
                    dArr = new double[3];
                    linkedHashMap.put(strTxCurrency, dArr);
                }
                c = c2;
                String str4 = str3;
                dArr[c] = dArr[c2] + next.amount;
                if (next.date.startsWith(strCurMonthKey)) {
                    dArr[1] = dArr[1] + next.amount;
                }
                if (next.date.startsWith(strMonthKeyAdd)) {
                    dArr[2] = dArr[2] + next.amount;
                }
                str3 = str4;
            } else {
                c = c2;
            }
            c2 = c;
        }
        if ("income".equals(categoryCategoryById.type)) {
            str = "earned";
        } else if ("saving".equals(categoryCategoryById.type)) {
            str = "saved";
        } else {
            str = "transfer".equals(categoryCategoryById.type) ? "moved" : "spent";
        }
        LinearLayout linearLayoutCard = card();
        LinearLayout linearLayoutHRow = hRow();
        linearLayoutHRow.addView(categoryAvatar(categoryCategoryById));
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.addView(tv(catEmoji(categoryCategoryById) + " " + categoryCategoryById.name, 20, true, this.cText));
        int i3 = 13;
        linearLayout.addView(tv(categoryCategoryById.type.substring(0, 1).toUpperCase(Locale.US) + categoryCategoryById.type.substring(1) + " category · " + i2 + " entries", 13, false, this.cMuted));
        if (str2 != null) {
            i = 0;
            linearLayout.addView(tv(shortDate(str2) + " – " + shortDate(str3), 12, false, this.cMuted));
        } else {
            i = 0;
        }
        linearLayoutHRow.addView(linearLayout, new LinearLayout.LayoutParams(i, -2, 1.0f));
        linearLayoutCard.addView(linearLayoutHRow);
        addSpacer(linearLayoutCard, 12);
        int i4 = 14;
        if (linkedHashMap.isEmpty()) {
            linearLayoutCard.addView(tv("No entries in this category yet.", 14, false, this.cMuted));
        }
        ArrayList arrayList2 = new ArrayList(linkedHashMap.keySet());
        Collections.sort(arrayList2, new Comparator<String>() { // from class: com.tracker.hisaab.MainActivity.76
            @Override // java.util.Comparator
            public int compare(String str5, String str6) {
                if (str5.equals(MainActivity.this.primaryCurrency)) {
                    return -1;
                }
                if (str6.equals(MainActivity.this.primaryCurrency)) {
                    return 1;
                }
                return str5.compareTo(str6);
            }
        });
        Iterator it2 = arrayList2.iterator();
        while (it2.hasNext()) {
            String str5 = (String) it2.next();
            double[] dArr2 = (double[]) linkedHashMap.get(str5);
            linearLayoutCard.addView(tv("Total " + str + " until now", i3, true, this.cMuted));
            linearLayoutCard.addView(tv(money(str5, dArr2[0]), 30, true, this.cText));
            addSpacer(linearLayoutCard, 8);
            LinearLayout linearLayoutHRow2 = hRow();
            LinearLayout linearLayout2 = new LinearLayout(this);
            linearLayout2.setOrientation(1);
            String str6 = str;
            linearLayout2.setPadding(dp(i4), dp(12), dp(i4), dp(12));
            linearLayout2.setBackground(roundBg(this.cInput, 18));
            linearLayout2.addView(tv("This month", 13, true, this.cMuted));
            linearLayout2.addView(tv(money(str5, dArr2[1]), 19, true, this.cText));
            int i5 = i2;
            LinkedHashMap linkedHashMap2 = linkedHashMap;
            ArrayList<Tx> arrayList3 = arrayList;
            Double dPercentChange = Logic.percentChange(dArr2[1], dArr2[2]);
            linearLayout2.addView(tv(dPercentChange == null ? "vs last month —" : pctText(dPercentChange) + " vs last month", 12, true, (dPercentChange == null || dPercentChange.doubleValue() <= 0.0d || !"expense".equals(categoryCategoryById.type)) ? this.cIncome : this.cExpense));
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, -2, 1.0f);
            layoutParams.setMargins(0, 0, dp(5), 0);
            linearLayout2.setLayoutParams(layoutParams);
            linearLayoutHRow2.addView(linearLayout2);
            LinearLayout linearLayout3 = new LinearLayout(this);
            linearLayout3.setOrientation(1);
            linearLayout3.setPadding(dp(14), dp(12), dp(14), dp(12));
            linearLayout3.setBackground(roundBg(this.cInput, 18));
            linearLayout3.addView(tv("Last month", 13, true, this.cMuted));
            linearLayout3.addView(tv(money(str5, dArr2[2]), 19, true, this.cText));
            linearLayout3.addView(tv(monthLabel(strMonthKeyAdd, true), 12, false, this.cMuted));
            LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(0, -2, 1.0f);
            layoutParams2.setMargins(dp(5), 0, 0, 0);
            linearLayout3.setLayoutParams(layoutParams2);
            linearLayoutHRow2.addView(linearLayout3);
            linearLayoutCard.addView(linearLayoutHRow2);
            addSpacer(linearLayoutCard, 8);
            linearLayoutCard.addView(tv("Average per entry: " + money(str5, Logic.averagePerEntry(dArr2[0], i5)), 13, false, this.cMuted));
            addSpacer(linearLayoutCard, 10);
            i2 = i5;
            linkedHashMap = linkedHashMap2;
            i3 = 13;
            str = str6;
            arrayList = arrayList3;
            i4 = 14;
        }
        ArrayList<Tx> arrayList4 = arrayList;
        LinearLayout linearLayoutHRow3 = hRow();
        Button buttonBtn = btn("✎ Edit category", this.cInput, this.cText);
        buttonBtn.setOnClickListener(new View.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.77
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.showCategoryDialog(categoryCategoryById);
            }
        });
        Button buttonBtn2 = btn("🗑 Delete", this.dark ? -12967390 : -269344, this.cExpense);
        buttonBtn2.setOnClickListener(new View.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.78
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.showDeleteCategoryDialog(categoryCategoryById);
            }
        });
        buttonBtn.setTextSize(13.0f);
        buttonBtn2.setTextSize(13.0f);
        buttonBtn.setPadding(dp(6), dp(11), dp(6), dp(11));
        buttonBtn2.setPadding(dp(6), dp(11), dp(6), dp(11));
        LinearLayout.LayoutParams layoutParams3 = new LinearLayout.LayoutParams(0, -2, 1.0f);
        layoutParams3.setMargins(0, 0, dp(4), 0);
        linearLayoutHRow3.addView(buttonBtn, layoutParams3);
        LinearLayout.LayoutParams layoutParams4 = new LinearLayout.LayoutParams(0, -2, 1.0f);
        layoutParams4.setMargins(dp(4), 0, 0, 0);
        linearLayoutHRow3.addView(buttonBtn2, layoutParams4);
        linearLayoutCard.addView(linearLayoutHRow3);
        this.content.addView(linearLayoutCard);
        this.content.addView(sectionTitle("All transactions"));
        addGroupedTxList(this.content, arrayList4, this.detailCategoryTxLimit, new Runnable() { // from class: com.tracker.hisaab.MainActivity.79
            @Override // java.lang.Runnable
            public void run() {
                MainActivity.this.detailCategoryTxLimit += 100;
                MainActivity.this.show(MainActivity.this.screen);
            }
        });
    }

    LinearLayout accountCardView(final Account acc,int idx,boolean withTrend){
        int[] cardCols={0xFF63E6BE,0xFFD0BFFF,0xFFFFD8A8,0xFFA5D8FF,0xFFFFC9C9,0xFFB2F2BB};
        int[] inkCols={0xFF06402E,0xFF2B1A5E,0xFF5C3310,0xFF0B3556,0xFF5E1A1A,0xFF14532D};
        String mk=curMonthKey(); String[] mr=monthRangeOf(mk);
        Calendar now=Calendar.getInstance();
        int todayDay=now.get(Calendar.DAY_OF_MONTH);
        int daysInMonth=now.getActualMaximum(Calendar.DAY_OF_MONTH);
        int bg=dark?mixColor(cardCols[idx%cardCols.length],cBg,0.55f):cardCols[idx%cardCols.length];
        int ink=dark?cText:inkCols[idx%inkCols.length];
        LinearLayout c=new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL);
        c.setPadding(dp(20),dp(18),dp(20),dp(16)); c.setElevation(dp(3));
        makeTappable(c,bg,28);
        TextView nameV=tv(accEmoji(acc)+"  "+acc.name,
            "small".equals(prefIconSize)?19:("large".equals(prefIconSize)?25:22),true,ink);
        nameV.setMaxLines(1); nameV.setEllipsize(TextUtils.TruncateAt.END);
        c.addView(nameV);
        TextView ownerV=tv(profileName+" \u00b7 "+acc.currency,14,false,ink);
        ownerV.setMaxLines(1); ownerV.setEllipsize(TextUtils.TruncateAt.END);
        c.addView(ownerV);
        addSpacer(c,6);
        TextView accBal=tv(money(acc.currency,accountBalance(acc)),24,true,ink);
        accBal.setMaxLines(1);
        accBal.setAutoSizeTextTypeUniformWithConfiguration(14,24,2,android.util.TypedValue.COMPLEX_UNIT_SP);
        c.addView(accBal);
        if(withTrend){
            addSpacer(c,10);
            double bal=acc.opening;
            for(Tx x:txs) if(x.date.compareTo(mr[0])<0) bal+=txEffectOnAccount(x,acc.id);
            double[] daily=new double[todayDay];
            for(int d=1;d<=todayDay;d++){
                String ds=mk+"-"+String.format(Locale.US,"%02d",d);
                for(Tx x:txs) if(x.date.equals(ds)) bal+=txEffectOnAccount(x,acc.id);
                daily[d-1]=bal;
            }
            c.addView(new TrendView(daily,daysInMonth,todayDay,ink),
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,dp(96)));
            double inM=0,outM=0;
            for(Tx x:txs) if(x.accountId==acc.id&&x.date.compareTo(mr[0])>=0&&x.date.compareTo(mr[1])<=0){
                if("income".equals(x.type)) inM+=x.amount;
                else if("expense".equals(x.type)||"saving".equals(x.type)) outM+=x.amount;
            }
            LinearLayout io=hRow();
            io.addView(tv("\u2197 "+money(acc.currency,inM),15,true,ink),
                new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f));
            TextView outV=tv("\u2198 "+money(acc.currency,outM),15,true,ink);
            outV.setGravity(Gravity.END); io.addView(outV);
            c.addView(io);
        }
        c.setContentDescription(acc.name+" account, "+acc.currency);
        c.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){
            openAccountDetail(acc); }});
        return c;
    }
    View accountCompactRow(final Account acc){
        LinearLayout r=hRow(); r.setPadding(dp(12),dp(10),dp(12),dp(10));
        makeTappable(r,cCard,18);
        r.setElevation(dp(1));
        r.addView(accountAvatar(acc));
        LinearLayout mid=new LinearLayout(this); mid.setOrientation(LinearLayout.VERTICAL);
        TextView cn=tv(acc.name,16,true,cText); cn.setMaxLines(1);
        cn.setEllipsize(TextUtils.TruncateAt.END); mid.addView(cn);
        TextView cc=tv(acc.currency+" \u00b7 "+Currencies.name(acc.currency),12,false,cMuted);
        cc.setMaxLines(1); cc.setEllipsize(TextUtils.TruncateAt.END); mid.addView(cc);
        r.addView(mid,new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f));
        TextView bal=tv(money(acc.currency,accountBalance(acc)),16,true,cText);
        bal.setMaxLines(1); r.addView(bal);
        r.addView(tv("  \u203a",18,true,cMuted));
        r.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){
            openAccountDetail(acc); }});
        return r;
    }
    void showAccountsViewSheet(){
        final Dialog dialog=new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout sheet=new LinearLayout(this); sheet.setOrientation(LinearLayout.VERTICAL);
        sheet.setPadding(dp(20),dp(16),dp(20),dp(24));
        GradientDrawable bg=new GradientDrawable(); bg.setColor(cBg);
        bg.setCornerRadii(new float[]{dp(28),dp(28),dp(28),dp(28),0,0,0,0});
        sheet.setBackground(bg);
        sheet.addView(tv("View accounts as",22,true,cText));
        addSpacer(sheet,12);
        String[][] styles={{"carousel","Carousel","\u25ad"},{"grid","Grid","\u25a6"},
            {"compact","Compact","\u2630"},{"grouped","Grouped","\u29c9"},{"stacked","Stacked","\u25e7"}};
        for(final String[] st:styles){
            boolean sel=st[0].equals(prefAccountsView);
            LinearLayout row=hRow(); row.setPadding(dp(16),dp(14),dp(16),dp(14));
            makeTappable(row,sel?cPeach:cCard,18);
            row.setElevation(dp(1));
            row.addView(tv(st[2]+"   ",18,true,sel?cBrown:cText));
            row.addView(tv(st[1],16,sel,sel?cBrown:cText),
                new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f));
            if(sel) row.addView(tv("\u2713",16,true,cBrown));
            row.setLayoutParams(lpM(ViewGroup.LayoutParams.MATCH_PARENT,
                ViewGroup.LayoutParams.WRAP_CONTENT,0,0,0,8));
            row.setContentDescription(st[1]+(sel?", selected":""));
            row.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){
                prefAccountsView=st[0]; save(); dialog.dismiss(); show(screen);
            }});
            sheet.addView(row);
        }
        dialog.setContentView(sheet);
        Window w=dialog.getWindow();
        if(w!=null){
            w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            w.setLayout(ViewGroup.LayoutParams.MATCH_PARENT,ViewGroup.LayoutParams.WRAP_CONTENT);
            w.setGravity(Gravity.BOTTOM); w.setDimAmount(0.45f);
            w.setWindowAnimations(R.style.SheetAnimation);
        }
        dialog.show();
    }
    void updateAccountsTx() {
        if (accountsTxBox == null) return;
        accountsTxBox.removeAllViews();
        if (accounts.isEmpty()) {
            accountsTxBox.addView(tv("No accounts yet. Tap + to add one.",14,false,cMuted));
            return;
        }
        int idx = Math.max(0, Math.min(selectedAccountIdx, accounts.size()-1));
        Account acc = accounts.get(idx);
        accountsTxBox.addView(sectionTitle("Transactions"));
        ArrayList<Tx> mine = new ArrayList<Tx>();
        for (Tx t : sortedTxs()) {
            if (t.accountId==acc.id || t.fromAccountId==acc.id || t.toAccountId==acc.id) mine.add(t);
        }
        if (mine.isEmpty()) {
            LinearLayout c=card();
            c.addView(tv("No transactions for "+acc.name+" yet.",14,false,cMuted));
            accountsTxBox.addView(c);
        } else {
            addGroupedTxList(accountsTxBox, mine, 30, new Runnable(){
                public void run(){ openAccountDetail(accounts.get(
                    Math.max(0,Math.min(selectedAccountIdx,accounts.size()-1)))); }});
        }
    }

    void showAccounts(){
        // v3.7: sticky header (title + logo, no profile); content scrolls below.
        LinearLayout ah=hRow(); ah.setPadding(0,dp(2),0,dp(4));
        ah.addView(tv("Accounts",24,true,cText),
            new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f));
        ah.addView(logoMenuView(44));
        setStickyHeader(ah);
        LinearLayout head=hRow();
        head.addView(tv(accounts.size()+" accounts",17,true,cAccent),
            new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f));
        Button viewBtn=btn("Style",cInput,cText);
        viewBtn.setTextSize(14); viewBtn.setPadding(dp(16),dp(8),dp(16),dp(8));
        viewBtn.setBackground(rippleBg(cInput,16));
        viewBtn.setContentDescription("View accounts as: "+prefAccountsView);
        viewBtn.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){
            showAccountsViewSheet(); }});
        head.addView(viewBtn);
        content.addView(head);
        addSpacer(content,10);
        if (selectedAccountIdx >= accounts.size()) selectedAccountIdx = 0;
        String view=Logic.normalizeAccountView(prefAccountsView);
        if("carousel".equals(view)){
            final HorizontalScrollView hsv=new HorizontalScrollView(this);
            hsv.setHorizontalScrollBarEnabled(false);
            LinearLayout row=new LinearLayout(this); row.setOrientation(LinearLayout.HORIZONTAL);
            row.setPadding(dp(2),dp(2),dp(2),dp(10));
            final int cardW=(int)Math.max(260,Math.min(340,
                getResources().getDisplayMetrics().widthPixels/
                Math.max(1f,getResources().getDisplayMetrics().density)-72));
            for(int idx=0;idx<accounts.size();idx++){
                LinearLayout c=accountCardView(accounts.get(idx),idx,true);
                LinearLayout.LayoutParams clp=new LinearLayout.LayoutParams(dp(cardW),
                    ViewGroup.LayoutParams.WRAP_CONTENT);
                clp.setMargins(0,0,dp(12),0);
                c.setLayoutParams(clp);
                row.addView(c);
            }
            hsv.addView(row);
            content.addView(hsv);
            final TextView dots=tv("",14,true,cAccent); dots.setGravity(Gravity.CENTER);
            final Runnable paintDots=new Runnable(){ public void run(){
                StringBuilder db=new StringBuilder();
                for(int i=0;i<accounts.size();i++)
                    db.append(i==selectedAccountIdx?"\u25cf ":"\u25cb ");
                dots.setText(db.toString());
            }};
            paintDots.run();
            content.addView(dots); addSpacer(content,6);
            hsv.setOnScrollChangeListener(new View.OnScrollChangeListener(){
                public void onScrollChange(View v,int x,int y,int ox,int oy){
                    int step=dp(cardW+12);
                    int idx=step>0?Math.round((float)x/step):0;
                    idx=Math.max(0,Math.min(idx,accounts.size()-1));
                    if(idx!=selectedAccountIdx){
                        selectedAccountIdx=idx; paintDots.run(); updateAccountsTx();
                    }
                }});
            if(selectedAccountIdx>0){
                final int target=selectedAccountIdx;
                hsv.post(new Runnable(){ public void run(){
                    hsv.scrollTo(target*dp(cardW+12),0); }});
            }
        } else if("grid".equals(view)){
            for(int idx=0;idx<accounts.size();idx+=2){
                LinearLayout row=hRow(); row.setGravity(Gravity.TOP);
                for(int col=0;col<2;col++){
                    int i=idx+col;
                    if(i>=accounts.size()){
                        row.addView(new View(this),
                            new LinearLayout.LayoutParams(0,dp(132),1f));
                        continue;
                    }
                    LinearLayout c=accountCardView(accounts.get(i),i,false);
                    c.setPadding(dp(14),dp(14),dp(14),dp(14));
                    c.setMinimumHeight(dp(132));
                    LinearLayout.LayoutParams clp=new LinearLayout.LayoutParams(0,dp(132),1f);
                    clp.setMargins(col==0?0:dp(5),0,col==0?dp(5):0,dp(10));
                    c.setLayoutParams(clp);
                    row.addView(c);
                }
                content.addView(row);
            }
        } else if("compact".equals(view)){
            for(Account acc:accounts){
                View r=accountCompactRow(acc);
                r.setLayoutParams(lpM(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT,0,0,0,8));
                content.addView(r);
            }
        } else if("grouped".equals(view)){
            java.util.LinkedHashMap<String,ArrayList<Account>> byCur=
                new java.util.LinkedHashMap<String,ArrayList<Account>>();
            for(Account acc:accounts){
                if(!byCur.containsKey(acc.currency))
                    byCur.put(acc.currency,new ArrayList<Account>());
                byCur.get(acc.currency).add(acc);
            }
            for(Map.Entry<String,ArrayList<Account>> e:byCur.entrySet()){
                LinearLayout gh=hRow();
                TextView gt=tv(e.getKey()+" \u00b7 "+Currencies.name(e.getKey()),15,true,cText);
                gt.setMaxLines(1); gt.setEllipsize(TextUtils.TruncateAt.END);
                gh.addView(gt,new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f));
                TextView gv=tv(money(e.getKey(),balanceFor(e.getKey())),15,true,cAccent);
                gv.setMaxLines(1); gh.addView(gv);
                content.addView(gh); addSpacer(content,6);
                for(Account acc:e.getValue()){
                    View r=accountCompactRow(acc);
                    r.setLayoutParams(lpM(ViewGroup.LayoutParams.MATCH_PARENT,
                        ViewGroup.LayoutParams.WRAP_CONTENT,0,0,0,8));
                    content.addView(r);
                }
                addSpacer(content,6);
            }
        } else {
            for(int idx=0;idx<accounts.size();idx++){
                LinearLayout c=accountCardView(accounts.get(idx),idx,true);
                c.setLayoutParams(lpM(ViewGroup.LayoutParams.MATCH_PARENT,
                    ViewGroup.LayoutParams.WRAP_CONTENT,0,0,0,14));
                content.addView(c);
            }
        }
        accountsTxBox=new LinearLayout(this);
        accountsTxBox.setOrientation(LinearLayout.VERTICAL);
        content.addView(accountsTxBox);
        updateAccountsTx();
        Button add=btn("+ Add account",cAccent,cOnAccent);
        add.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){ showAccountDialog(null); }});
        content.addView(add);
    }

    // v3.7 Transactions (formerly Search): no profile, no logo. Sticky
    // title + search icon (expands search field + month filter), type
    // chips All|Expense|Income|Transfer, grouped rounded cards, and a
    // sticky Daily|Weekly|Monthly|Yearly selector above the bottom nav.
    // Legacy Saving entries show under All (there is no Saving chip).
    void showSearch() {
        filterType=Logic.normalizeTxFilter(filterType);
        txGranularity=Logic.normalizeTxGranularity(txGranularity);
        if(searchText.length()>0||!"All months".equals(filterMonth))
            txSearchExpanded=true;
        final LinearLayout list=new LinearLayout(this);
        list.setOrientation(1);
        final Runnable[] renderRef=new Runnable[1];

        // ---- sticky header: title + search icon ----
        LinearLayout head=hRow(); head.setPadding(0,dp(2),0,dp(6));
        head.addView(tv("Transactions",24,true,cText),
            new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f));
        final View[] dotRef=new View[1];
        final LinearLayout panel=new LinearLayout(this);
        panel.setOrientation(1);
        panel.setVisibility(txSearchExpanded?0:8);
        View searchBtn=iconBtn("search","Search transactions",cText,
            new View.OnClickListener(){ public void onClick(View v){
                txSearchExpanded=!txSearchExpanded;
                panel.setVisibility(txSearchExpanded?0:8);
                if(dotRef[0]!=null) dotRef[0].setVisibility(
                    !txSearchExpanded&&(searchText.length()>0
                        ||!"All months".equals(filterMonth))?0:8);
                if(txSearchExpanded){
                    View f=panel.findViewWithTag("txSearchField");
                    if(f!=null){
                        f.requestFocus();
                        try{
                            android.view.inputmethod.InputMethodManager imm=
                                (android.view.inputmethod.InputMethodManager)
                                getSystemService(Context.INPUT_METHOD_SERVICE);
                            if(imm!=null) imm.showSoftInput(f,0);
                        }catch(Exception ignored){}
                    }
                }else{
                    try{
                        android.view.inputmethod.InputMethodManager imm=
                            (android.view.inputmethod.InputMethodManager)
                            getSystemService(Context.INPUT_METHOD_SERVICE);
                        if(imm!=null&&getCurrentFocus()!=null)
                            imm.hideSoftInputFromWindow(
                                getCurrentFocus().getWindowToken(),0);
                    }catch(Exception ignored){}
                }
            }});
        if(searchBtn instanceof FrameLayout){
            View dot=new View(this);
            dot.setBackground(roundBg(cExpense,5));
            FrameLayout.LayoutParams dlp=new FrameLayout.LayoutParams(dp(9),dp(9));
            dlp.gravity=Gravity.TOP|Gravity.END;
            dlp.setMargins(0,dp(6),dp(6),0);
            dot.setLayoutParams(dlp);
            dot.setVisibility(!txSearchExpanded&&(searchText.length()>0
                ||!"All months".equals(filterMonth))?0:8);
            ((FrameLayout)searchBtn).addView(dot);
            dotRef[0]=dot;
        }
        head.addView(searchBtn);
        setStickyHeader(head);

        // ---- expandable search field + month filter ----
        LinearLayout searchRow=hRow();
        final EditText searchField=input(
            "Search category, note, account, person or place",searchText,1);
        searchField.setTag("txSearchField");
        searchField.setSingleLine(true);
        searchField.setLayoutParams(new LinearLayout.LayoutParams(
            0,ViewGroup.LayoutParams.WRAP_CONTENT,1f));
        try{ searchField.setSelection(searchText.length()); }catch(Exception e){}
        searchRow.addView(searchField);
        final Spinner[] monthSpinnerRef=new Spinner[1];
        View clearBtn=iconBtn("close","Clear search and month filter",cMuted,
            new View.OnClickListener(){ public void onClick(View v){
                searchText=""; filterMonth="All months"; searchLimit=100;
                searchField.setText("");
                if(monthSpinnerRef[0]!=null) monthSpinnerRef[0].setSelection(0);
                txSearchExpanded=false; panel.setVisibility(8);
                if(dotRef[0]!=null) dotRef[0].setVisibility(8);
                if(renderRef[0]!=null) renderRef[0].run();
            }});
        searchRow.addView(clearBtn);
        panel.addView(searchRow);
        TreeSet<String> monthSet=new TreeSet<>();
        for(Tx t:txs) if(t.date!=null&&t.date.length()>=7)
            monthSet.add(t.date.substring(0,7));
        final ArrayList<String> monthList=new ArrayList<>();
        monthList.add("All months");
        monthList.addAll(monthSet.descendingSet());
        LinearLayout monthRow=hRow(); monthRow.setPadding(0,dp(2),0,dp(4));
        TextView monthLabel=tv("Month",13,true,cMuted);
        monthLabel.setPadding(dp(2),0,dp(10),0);
        monthRow.addView(monthLabel);
        int monthIdx=monthList.indexOf(filterMonth);
        final Spinner monthSpinner=spinner(monthList,monthIdx<0?0:monthIdx);
        monthSpinnerRef[0]=monthSpinner;
        monthSpinner.setLayoutParams(new LinearLayout.LayoutParams(
            0,ViewGroup.LayoutParams.WRAP_CONTENT,1f));
        monthSpinner.setContentDescription("Filter by month");
        monthRow.addView(monthSpinner);
        panel.addView(monthRow);
        addStickyHeaderRow(panel);

        // ---- type chips (sticky, under the title) ----
        final String[] chipLabels={"All","Expense","Income","Transfer"};
        final Button[] chipBtns=new Button[chipLabels.length];
        LinearLayout chips=hRow(); chips.setPadding(0,dp(4),0,dp(4));
        for(int i=0;i<chipLabels.length;i++){
            final String label=chipLabels[i];
            boolean sel=label.equals(filterType);
            chipBtns[i]=btn(label,sel?cAccent:cInput,sel?cOnAccent:cMuted);
            chipBtns[i].setTextSize(14);
            chipBtns[i].setTypeface(sel?Typeface.DEFAULT_BOLD:Typeface.DEFAULT);
            chipBtns[i].setPadding(dp(4),0,dp(4),0);
            chipBtns[i].setIncludeFontPadding(false);
            chipBtns[i].setBackground(rippleBg(sel?cAccent:cInput,22));
            LinearLayout.LayoutParams clp=new LinearLayout.LayoutParams(
                0,dp(44),1f);
            clp.setMargins(i==0?0:dp(3),0,i==chipLabels.length-1?0:dp(3),0);
            chipBtns[i].setLayoutParams(clp);
            chipBtns[i].setOnClickListener(new View.OnClickListener(){
                public void onClick(View v){
                    filterType=label; searchLimit=100;
                    for(int j=0;j<chipLabels.length;j++){
                        boolean s2=chipLabels[j].equals(filterType);
                        chipBtns[j].setBackground(rippleBg(s2?cAccent:cInput,22));
                        chipBtns[j].setTextColor(s2?cOnAccent:cMuted);
                        chipBtns[j].setTypeface(s2?Typeface.DEFAULT_BOLD
                            :Typeface.DEFAULT);
                    }
                    if(renderRef[0]!=null) renderRef[0].run();
                }});
            chips.addView(chipBtns[i]);
        }
        addStickyHeaderRow(chips);

        content.addView(list);

        // ---- sticky granularity selector above the bottom nav ----
        if(stickyFooter!=null){
            stickyFooter.removeAllViews();
            stickyFooter.setBackgroundColor(cBg);
            LinearLayout seg=hRow();
            seg.setPadding(dp(4),dp(4),dp(4),dp(4));
            GradientDrawable segBg=roundBg(cCard,28);
            segBg.setStroke(dp(1),cBorder);
            seg.setBackground(segBg);
            seg.setElevation(dp(3));
            final String[] granLabels={"Daily","Weekly","Monthly","Yearly"};
            final Button[] granBtns=new Button[granLabels.length];
            for(int i=0;i<granLabels.length;i++){
                final String label=granLabels[i];
                boolean sel=label.equals(txGranularity);
                granBtns[i]=btn(label,sel?cAccent:0,sel?cOnAccent:cMuted);
                granBtns[i].setTextSize(14);
                granBtns[i].setTypeface(sel?Typeface.DEFAULT_BOLD:Typeface.DEFAULT);
                granBtns[i].setPadding(dp(2),0,dp(2),0);
                granBtns[i].setIncludeFontPadding(false);
                granBtns[i].setBackground(rippleBg(sel?cAccent:0,24));
                granBtns[i].setContentDescription("Group by "+label.toLowerCase(Locale.US));
                LinearLayout.LayoutParams glp=new LinearLayout.LayoutParams(
                    0,dp(48),1f);
                glp.setMargins(i==0?0:dp(2),0,i==granLabels.length-1?0:dp(2),0);
                granBtns[i].setLayoutParams(glp);
                granBtns[i].setOnClickListener(new View.OnClickListener(){
                    public void onClick(View v){
                        if(label.equals(txGranularity)) return;
                        txGranularity=label; searchLimit=100; save();
                        for(int j=0;j<granLabels.length;j++){
                            boolean s2=granLabels[j].equals(txGranularity);
                            granBtns[j].setBackground(rippleBg(s2?cAccent:0,24));
                            granBtns[j].setTextColor(s2?cOnAccent:cMuted);
                            granBtns[j].setTypeface(s2?Typeface.DEFAULT_BOLD
                                :Typeface.DEFAULT);
                        }
                        int y=scrollView==null?0:scrollView.getScrollY();
                        if(renderRef[0]!=null) renderRef[0].run();
                        restoreScroll(y);
                    }});
                seg.addView(granBtns[i]);
            }
            stickyFooter.addView(seg);
            stickyFooter.setVisibility(0);
        }

        // ---- list rendering (grouped cards) ----
        // v3.8 speed: first chunk renders immediately so the nav tap
        // feels instant; remaining cards append in small posted chunks.
        // A generation token cancels stale chunks after filter changes.
        final ArrayList<Tx>[] filteredRef=new ArrayList[1];
        final LinkedHashMap<String,LinkedHashMap<String,Double>>[] totalsRef=
            new LinkedHashMap[1];
        final int[] shownRef={0};
        final String[] groupRef={null};
        final View[] tailRef=new View[2]; // show-more button, hint
        final Runnable[] appendRef=new Runnable[1];
        appendRef[0]=new Runnable(){ public void run(){
            final int gen=txRenderGeneration;
            ArrayList<Tx> filtered=filteredRef[0];
            if(filtered==null) return;
            int target=Math.min(searchLimit,filtered.size());
            int chunkEnd=Math.min(shownRef[0]+30,target);
            while(shownRef[0]<chunkEnd){
                Tx t=filtered.get(shownRef[0]);
                String gk=Logic.txGroupKey(t.date,txGranularity);
                if(!gk.equals(groupRef[0])){
                    groupRef[0]=gk;
                    list.addView(txGroupHeader(gk,totalsRef[0].get(gk)));
                }
                list.addView(txCardView(t));
                shownRef[0]++;
            }
            if(shownRef[0]<target){
                list.postDelayed(new Runnable(){ public void run(){
                    if(gen==txRenderGeneration) appendRef[0].run();
                }},16);
                return;
            }
            if(shownRef[0]<filtered.size()&&tailRef[0]==null){
                Button more=btn("Show more entries",cPeach,cBrown);
                more.setPadding(dp(14),dp(12),dp(14),dp(12));
                more.setBackground(rippleBg(cPeach,16));
                more.setLayoutParams(lpM(-1,-2,0,4,0,8));
                more.setOnClickListener(new View.OnClickListener(){
                    public void onClick(View v){
                        searchLimit+=200;
                        if(tailRef[0]!=null) list.removeView(tailRef[0]);
                        if(tailRef[1]!=null) list.removeView(tailRef[1]);
                        tailRef[0]=null; tailRef[1]=null;
                        appendRef[0].run();
                    }});
                tailRef[0]=more;
                list.addView(more);
            }
            if(tailRef[1]==null){
                if(filtered.isEmpty()){
                    LinearLayout c=card();
                    c.addView(tv("No entries match. Tap + to add one.",14,false,cMuted));
                    list.addView(c);
                }
                TextView hint=tv("Tap an entry to view, copy, split, edit or delete it",
                    12,false,cMuted);
                hint.setPadding(dp(2),dp(4),0,0);
                tailRef[1]=hint;
                list.addView(hint);
            }
        }};
        renderRef[0]=new Runnable(){ public void run(){
            txRenderGeneration++;
            list.removeAllViews();
            shownRef[0]=0; groupRef[0]=null;
            tailRef[0]=null; tailRef[1]=null;
            String q=searchText.toLowerCase(Locale.US);
            ArrayList<Tx> filtered=new ArrayList<>();
            for(Tx t:sortedTxs()){
                if(!Logic.txTypeMatchesFilter(filterType,t.type)) continue;
                if(!"All months".equals(filterMonth)
                        &&(t.date==null||!t.date.startsWith(filterMonth))) continue;
                if(q.length()>0){
                    Category cat=categoryById(t.categoryId);
                    Account a1=accountById(t.accountId);
                    Account a2=accountById(t.fromAccountId);
                    Account a3=accountById(t.toAccountId);
                    String hay=((cat==null?"":cat.name)+" "+t.note+" "
                        +(t.description==null?"":t.description)+" "
                        +(a1==null?"":a1.name)+" "+t.type+" "
                        +(a2==null?"":a2.name)+" "+(a3==null?"":a3.name)+" "
                        +(t.person==null?"":t.person)+" "
                        +(t.place==null?"":t.place)).toLowerCase(Locale.US);
                    if(!hay.contains(q)) continue;
                }
                filtered.add(t);
            }
            LinkedHashMap<String,LinkedHashMap<String,Double>> totals=
                new LinkedHashMap<>();
            for(Tx t:filtered){
                String gk=Logic.txGroupKey(t.date,txGranularity);
                LinkedHashMap<String,Double> byCur=totals.get(gk);
                if(byCur==null){ byCur=new LinkedHashMap<>(); totals.put(gk,byCur); }
                addTxGroupEffect(byCur,t);
            }
            filteredRef[0]=filtered;
            totalsRef[0]=totals;
            appendRef[0].run();
        }};

        searchField.addTextChangedListener(new TextWatcher(){
            public void beforeTextChanged(CharSequence cs,int a,int b,int c){}
            public void onTextChanged(CharSequence cs,int a,int b,int c){
                // ignore the programmatic clear (already handled there)
                if(cs.toString().equals(searchText)) return;
                searchText=cs.toString(); searchLimit=100;
                if(renderRef[0]!=null) renderRef[0].run();
            }
            public void afterTextChanged(Editable e){}
        });
        final boolean[] monthInit={true};
        monthSpinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){
            public void onItemSelected(AdapterView<?> parent,View view,int pos,long id){
                String picked=monthList.get(pos);
                if(monthInit[0]){ monthInit[0]=false; return; }
                if(picked.equals(filterMonth)) return;
                filterMonth=picked; searchLimit=100;
                if(renderRef[0]!=null) renderRef[0].run();
            }
            public void onNothingSelected(AdapterView<?> parent){}
        });
        renderRef[0].run();
    }

    void addGroupAmount(LinkedHashMap<String,Double> byCur,String cur,double amt){
        if(cur==null) cur=primaryCurrency;
        Double d=byCur.get(cur);
        byCur.put(cur,(d==null?0:d)+amt);
    }
    void addTxGroupEffect(LinkedHashMap<String,Double> byCur,Tx t){
        if("transfer".equals(t.type)){
            Account from=accountByIdExact(t.fromAccountId);
            Account to=accountByIdExact(t.toAccountId);
            if(from!=null) addGroupAmount(byCur,from.currency,-t.amount);
            if(to!=null) addGroupAmount(byCur,to.currency,t.amount);
            if(from==null&&to==null) addGroupAmount(byCur,txCurrency(t),0);
        }else{
            Account a=accountByIdExact(t.accountId);
            String cur=a==null?txCurrency(t):a.currency;
            addGroupAmount(byCur,cur,
                Logic.signedTxAmount(t.type,t.amount,t.fromAccountId,t.toAccountId));
        }
    }

    View txGroupHeader(String groupKey,LinkedHashMap<String,Double> byCur){
        LinearLayout row=hRow();
        row.setGravity(Gravity.TOP);
        row.setPadding(dp(2),dp(14),dp(2),dp(8));
        TextView label=tv(Logic.txGroupLabel(groupKey,txGranularity,today()),
            15,true,cAccent);
        label.setMaxLines(1); label.setEllipsize(TextUtils.TruncateAt.END);
        row.addView(label,new LinearLayout.LayoutParams(
            0,ViewGroup.LayoutParams.WRAP_CONTENT,1f));
        if(byCur!=null&&!byCur.isEmpty()){
            LinearLayout totalsCol=new LinearLayout(this);
            totalsCol.setOrientation(1);
            for(Map.Entry<String,Double> e:byCur.entrySet()){
                double v=e.getValue();
                TextView tvv=tv((v>0?"+ ":"")+money(e.getKey(),v),15,true,cAccent);
                tvv.setGravity(Gravity.END); tvv.setMaxLines(1);
                totalsCol.addView(tvv);
            }
            row.addView(totalsCol);
        }
        return row;
    }

    // Separate rounded transaction card (Transactions tab, v3.7):
    // icon tile, name, time \u00b7 Today/Yesterday/date \u00b7 account,
    // category tag chip, coloured amount.
    View txCardView(final Tx tx){
        Category cat=categoryById(tx.categoryId);
        boolean transfer="transfer".equals(tx.type);
        LinearLayout cardRow=hRow();
        cardRow.setGravity(Gravity.CENTER_VERTICAL);
        GradientDrawable bg=roundBg(cCard,24);
        bg.setStroke(dp(1),cBorder);
        cardRow.setBackground(bg);
        cardRow.setElevation(dp(1));
        cardRow.setPadding(dp(14),dp(12),dp(14),dp(12));
        cardRow.setLayoutParams(lpM(-1,-2,0,0,0,8));
        if(transfer){
            int sz=iconTileDp();
            TextView tile=tv("\u21c4",18,true,dark?-8400448:-16027003);
            tile.setGravity(17);
            tile.setBackground(roundBg(dark?-15254986:-2886932,iconTileRadius(sz)));
            tile.setLayoutParams(lpM(dp(sz),dp(sz),0,0,12,0));
            cardRow.addView(tile);
        }else{
            cardRow.addView(cat!=null?categoryAvatar(cat)
                :emojiTile(Logic.defaultCategoryEmoji(tx.type,tx.type),
                    tx.type,catColor(cat)));
        }
        LinearLayout mid=new LinearLayout(this);
        mid.setOrientation(1);
        String name=txDisplayName(tx);
        TextView nameTv=tv(name,16,true,cText);
        nameTv.setMaxLines(1); nameTv.setEllipsize(TextUtils.TruncateAt.END);
        mid.addView(nameTv);
        ArrayList<String> parts=new ArrayList<>();
        String time12=Logic.formatTime12(tx.time);
        if(prefRowTime&&time12.length()>0) parts.add(time12);
        parts.add(Logic.relativeDayLabel(tx.date,today()));
        if(prefRowAccount){
            if(transfer){
                Account from=accountByIdExact(tx.fromAccountId);
                Account to=accountByIdExact(tx.toAccountId);
                if(from!=null&&to!=null) parts.add(from.name+" \u2192 "+to.name);
                else if(to!=null) parts.add("Transfer in \u00b7 "+to.name);
                else if(from!=null) parts.add("Transfer out \u00b7 "+from.name);
                else parts.add("Transfer");
            }else{
                Account a=accountByIdExact(tx.accountId);
                if(a!=null) parts.add(a.name);
            }
        }
        if(prefRowDescription&&tx.description!=null
                &&tx.description.trim().length()>0
                &&!tx.description.trim().equals(name))
            parts.add(tx.description.trim());
        if(prefRowPersonPlace){
            if(tx.person!=null&&tx.person.length()>0) parts.add(tx.person);
            if(tx.place!=null&&tx.place.length()>0) parts.add(tx.place);
        }
        StringBuilder sb=new StringBuilder();
        for(String part:parts){
            if(sb.length()>0) sb.append(" \u00b7 ");
            sb.append(part);
        }
        TextView sub=tv(sb.toString(),13,false,cMuted);
        sub.setMaxLines(1); sub.setEllipsize(TextUtils.TruncateAt.END);
        sub.setPadding(0,dp(2),0,0);
        mid.addView(sub);
        // category tag chip (+ Saving chip for legacy Saving entries)
        LinearLayout tagRow=hRow();
        boolean hasTag=false;
        if(prefRowCategory&&cat!=null&&!cat.name.equals(name)){
            tagRow.addView(txTagChip(cat.name,catColor(cat)));
            hasTag=true;
        }
        if("saving".equals(tx.type)){
            tagRow.addView(txTagChip("Saving",cSaving));
            hasTag=true;
        }
        if(hasTag){
            tagRow.setPadding(0,dp(6),0,0);
            mid.addView(tagRow);
        }
        cardRow.addView(mid,new LinearLayout.LayoutParams(
            0,ViewGroup.LayoutParams.WRAP_CONTENT,1f));
        if(tx.receipt!=null&&tx.receipt.length()>0){
            TextView clip=tv("\uD83D\uDCCE",16,false,cMuted);
            clip.setGravity(17);
            clip.setLayoutParams(lpM(dp(32),dp(40),0,0,2,0));
            clip.setContentDescription("View receipt");
            clip.setOnClickListener(new View.OnClickListener(){
                public void onClick(View v){ showReceiptViewer(tx); }});
            cardRow.addView(clip);
        }
        int amtColor=transfer?-16027003
            :"income".equals(tx.type)?cIncome
            :"saving".equals(tx.type)?cSaving:cExpense;
        String sign="";
        if("income".equals(tx.type)) sign="+ ";
        else if("saving".equals(tx.type)) sign="\u2212 ";
        else if(transfer&&tx.fromAccountId==0&&tx.toAccountId!=0) sign="+ ";
        else if(transfer&&tx.toAccountId==0&&tx.fromAccountId!=0) sign="\u2212 ";
        TextView amt=tv(sign+money(txCurrency(tx),tx.amount),16,true,amtColor);
        amt.setMaxLines(1);
        amt.setPadding(dp(8),0,0,0);
        cardRow.addView(amt);
        cardRow.setClickable(true);
        cardRow.setFocusable(true);
        cardRow.setContentDescription("Transaction "+name+". Tap for details.");
        cardRow.setOnClickListener(new View.OnClickListener(){
            public void onClick(View v){ showTxActionSheet(tx); }});
        cardRow.setOnLongClickListener(new View.OnLongClickListener(){
            public boolean onLongClick(View v){ showTxActionSheet(tx); return true; }});
        return cardRow;
    }

    TextView txTagChip(String text,int color){
        TextView chip=tv("\u25a0 "+text,11,true,
            dark?mixColor(color,-1,0.35f):mixColor(color,-16777216,0.25f));
        chip.setMaxLines(1); chip.setEllipsize(TextUtils.TruncateAt.END);
        chip.setIncludeFontPadding(false);
        chip.setPadding(dp(8),dp(4),dp(8),dp(4));
        chip.setBackground(roundBg(
            dark?mixColor(color,-14871536,0.72f):mixColor(color,-1,0.82f),8));
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,ViewGroup.LayoutParams.WRAP_CONTENT);
        lp.setMargins(0,0,dp(6),0);
        chip.setLayoutParams(lp);
        return chip;
    }

    double evalExpr(String str) {
        try {
            String strTrim = str.replace(",", "").replace("−", "-").trim();
            if (strTrim.length() == 0) {
                return 0.0d;
            }
            ArrayList arrayList = new ArrayList();
            ArrayList arrayList2 = new ArrayList();
            StringBuilder sb = new StringBuilder();
            for (int i = 0; i < strTrim.length(); i++) {
                char cCharAt = strTrim.charAt(i);
                if ((cCharAt == '+' || cCharAt == '-' || cCharAt == '*' || cCharAt == '/') && sb.length() > 0) {
                    arrayList.add(Double.valueOf(Double.parseDouble(sb.toString())));
                    arrayList2.add(Character.valueOf(cCharAt));
                    sb = new StringBuilder();
                } else {
                    if (!Character.isDigit(cCharAt) && cCharAt != '.' && (cCharAt != '-' || sb.length() != 0)) {
                        return Double.NaN;
                    }
                    sb.append(cCharAt);
                }
            }
            if (sb.length() == 0) {
                return Double.NaN;
            }
            arrayList.add(Double.valueOf(Double.parseDouble(sb.toString())));
            int i2 = 0;
            while (i2 < arrayList2.size()) {
                char cCharValue = ((Character) arrayList2.get(i2)).charValue();
                if (cCharValue == '*' || cCharValue == '/') {
                    arrayList.set(i2, Double.valueOf(cCharValue == '*' ? ((Double) arrayList.get(i2)).doubleValue() * ((Double) arrayList.get(i2 + 1)).doubleValue() : ((Double) arrayList.get(i2)).doubleValue() / ((Double) arrayList.get(i2 + 1)).doubleValue()));
                    arrayList.remove(i2 + 1);
                    arrayList2.remove(i2);
                } else {
                    i2++;
                }
            }
            double dDoubleValue = ((Double) arrayList.get(0)).doubleValue();
            for (int i3 = 0; i3 < arrayList2.size(); i3++) {
                dDoubleValue = ((Character) arrayList2.get(i3)).charValue() == '+' ? dDoubleValue + ((Double) arrayList.get(i3 + 1)).doubleValue() : dDoubleValue - ((Double) arrayList.get(i3 + 1)).doubleValue();
            }
            return dDoubleValue;
        } catch (Exception e) {
            return Double.NaN;
        }
    }

    String nowTime() {
        return new SimpleDateFormat("HH:mm", Locale.US).format(new Date());
    }

    // v3.5: every account/category chip is the same 40dp pill — same height,
    // corner radius (half the height), padding, text and icon size. Only the
    // width varies, with the name. Emoji glyphs no longer stretch some
    // chips taller than others (fixed height + no font padding).
    static final int CHIP_HEIGHT_DP = 40;

    Button chipBtn(String str, boolean z) {
        Button buttonBtn = btn(str, z ? this.cAccent : this.cInput, z ? this.cOnAccent : this.cText);
        buttonBtn.setTextSize(14.0f);
        if (z) {
            buttonBtn.setTypeface(Typeface.DEFAULT_BOLD);
        }
        buttonBtn.setSingleLine(true);
        buttonBtn.setIncludeFontPadding(false);
        buttonBtn.setGravity(17);
        buttonBtn.setPadding(dp(14), 0, dp(14), 0);
        buttonBtn.setMinHeight(dp(CHIP_HEIGHT_DP));
        buttonBtn.setBackground(rippleBg(z ? this.cAccent : this.cInput, CHIP_HEIGHT_DP / 2));
        return buttonBtn;
    }

    LinearLayout chipFlow(ArrayList<Button> arrayList) {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        float density = getResources().getDisplayMetrics().density;
        int availDp = (int) (getResources().getDisplayMetrics().widthPixels / density) - 72;
        if (availDp < 240) availDp = 240;
        LinearLayout linearLayoutHRow = hRow();
        int i = 0;
        for (Button next : arrayList) {
            android.graphics.Paint paint = new android.graphics.Paint();
            paint.setTextSize(next.getTextSize());
            paint.setTypeface(next.getTypeface());
            int w = (int) Math.ceil(paint.measureText(next.getText().toString()) / density) + 28;
            Drawable[] compound = next.getCompoundDrawables();
            if (compound[0] != null) {
                w += (int) Math.ceil((compound[0].getBounds().width() + next.getCompoundDrawablePadding()) / density);
            }
            if (w > availDp) w = availDp;
            next.setMaxWidth(dp(availDp));
            if (i > 0 && i + w > availDp) {
                linearLayout.addView(linearLayoutHRow);
                linearLayoutHRow = hRow();
                i = 0;
            }
            next.setMaxLines(1);
            next.setEllipsize(TextUtils.TruncateAt.END);
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-2, dp(CHIP_HEIGHT_DP));
            layoutParams.setMargins(0, 0, dp(7), dp(8));
            next.setLayoutParams(layoutParams);
            linearLayoutHRow.addView(next);
            i += w + 7;
        }
        if (linearLayoutHRow.getChildCount() > 0) {
            linearLayout.addView(linearLayoutHRow);
        }
        return linearLayout;
    }

    File receiptsDir() {
        File file = new File(getFilesDir(), "receipts");
        if (!file.exists()) {
            file.mkdirs();
        }
        return file;
    }

    File receiptFile(String str) {
        if (str == null || str.length() == 0) {
            return null;
        }
        return new File(receiptsDir(), new File(str).getName());
    }

    void deleteReceiptFile(String str) {
        try {
            File fileReceiptFile = receiptFile(str);
            if (fileReceiptFile == null || !fileReceiptFile.exists()) {
                return;
            }
            fileReceiptFile.delete();
        } catch (Exception e) {
        }
    }

    Bitmap receiptBitmap(String str, int i) {
        try {
            File fileReceiptFile = receiptFile(str);
            if (fileReceiptFile != null && fileReceiptFile.exists()) {
                BitmapFactory.Options options = new BitmapFactory.Options();
                int i2 = 1;
                options.inJustDecodeBounds = true;
                BitmapFactory.decodeFile(fileReceiptFile.getAbsolutePath(), options);
                if (options.outWidth <= 0) {
                    return null;
                }
                while (true) {
                    int i3 = i2 * 2;
                    if (options.outWidth / i3 < i && options.outHeight / i3 < i) {
                        BitmapFactory.Options options2 = new BitmapFactory.Options();
                        options2.inSampleSize = i2;
                        return BitmapFactory.decodeFile(fileReceiptFile.getAbsolutePath(), options2);
                    }
                    i2 = i3;
                }
            }
            return null;
        } catch (Exception e) {
            return null;
        }
    }

    void startReceiptPicker(ReceiptPick receiptPick) {
        this.pendingReceiptPick = receiptPick;
        try {
            Intent intent = new Intent("android.intent.action.OPEN_DOCUMENT");
            intent.addCategory("android.intent.category.OPENABLE");
            intent.setType("image/*");
            startActivityForResult(intent, REQ_RECEIPT);
        } catch (Exception e) {
            this.pendingReceiptPick = null;
            toast("No photo picker available on this phone");
        }
    }

    void handleReceiptPicked(Uri uri) {
        ReceiptPick receiptPick = this.pendingReceiptPick;
        this.pendingReceiptPick = null;
        try {
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inJustDecodeBounds = true;
            InputStream inputStreamOpenInputStream = getContentResolver().openInputStream(uri);
            BitmapFactory.decodeStream(inputStreamOpenInputStream, null, options);
            if (inputStreamOpenInputStream != null) {
                inputStreamOpenInputStream.close();
            }
            if (options.outWidth > 0 && options.outHeight > 0) {
                int i = 1;
                while (true) {
                    int i2 = i * 2;
                    if (options.outWidth / i2 < 1600 || options.outHeight / i2 < 1600) {
                        break;
                    } else {
                        i = i2;
                    }
                }
                BitmapFactory.Options options2 = new BitmapFactory.Options();
                options2.inSampleSize = i;
                InputStream inputStreamOpenInputStream2 = getContentResolver().openInputStream(uri);
                Bitmap bitmapDecodeStream = BitmapFactory.decodeStream(inputStreamOpenInputStream2, null, options2);
                if (inputStreamOpenInputStream2 != null) {
                    inputStreamOpenInputStream2.close();
                }
                if (bitmapDecodeStream == null) {
                    toast("Could not read that image");
                    return;
                }
                try {
                    InputStream inputStreamOpenInputStream3 = getContentResolver().openInputStream(uri);
                    if (inputStreamOpenInputStream3 != null) {
                        int attributeInt = new ExifInterface(inputStreamOpenInputStream3).getAttributeInt("Orientation", 1);
                        Matrix matrix = new Matrix();
                        if (attributeInt == 6) {
                            matrix.postRotate(90.0f);
                        } else if (attributeInt == 3) {
                            matrix.postRotate(180.0f);
                        } else if (attributeInt == 8) {
                            matrix.postRotate(270.0f);
                        } else if (attributeInt == 2) {
                            matrix.postScale(-1.0f, 1.0f);
                        } else if (attributeInt == 4) {
                            matrix.postScale(1.0f, -1.0f);
                        }
                        if (!matrix.isIdentity()) {
                            bitmapDecodeStream = Bitmap.createBitmap(bitmapDecodeStream, 0, 0, bitmapDecodeStream.getWidth(), bitmapDecodeStream.getHeight(), matrix, true);
                        }
                        inputStreamOpenInputStream3.close();
                    }
                } catch (Exception e) {
                }
                int iMax = Math.max(bitmapDecodeStream.getWidth(), bitmapDecodeStream.getHeight());
                if (iMax > 1600) {
                    float f = 1600.0f / iMax;
                    bitmapDecodeStream = Bitmap.createScaledBitmap(bitmapDecodeStream, Math.max(1, Math.round(bitmapDecodeStream.getWidth() * f)), Math.max(1, Math.round(bitmapDecodeStream.getHeight() * f)), true);
                }
                String str = "receipt_" + System.currentTimeMillis() + ".jpg";
                FileOutputStream fileOutputStream = new FileOutputStream(new File(receiptsDir(), str));
                bitmapDecodeStream.compress(Bitmap.CompressFormat.JPEG, 80, fileOutputStream);
                fileOutputStream.close();
                if (receiptPick != null) {
                    receiptPick.picked(str);
                }
                return;
            }
            toast("That file is not a readable image");
        } catch (Exception e2) {
            toast("Could not attach receipt: " + e2.getMessage());
        }
    }

    void showReceiptViewer(Tx tx) {
        showReceiptViewerFile(tx.receipt, ((tx.note == null || tx.note.length() <= 0) ? "Receipt" : tx.note) + "  ·  " + prettyDate(tx.date));
    }

    void showReceiptViewerFile(String str, String str2) {
        final Bitmap bitmapReceiptBitmap = receiptBitmap(str, 2048);
        if (bitmapReceiptBitmap == null) {
            toast("Receipt image not found");
            return;
        }
        final Dialog dialog = new Dialog(this, android.R.style.Theme_Black_NoTitleBar_Fullscreen);
        FrameLayout frameLayout = new FrameLayout(this);
        frameLayout.setBackgroundColor(-16777216);
        final ImageView imageView = new ImageView(this);
        imageView.setScaleType(ImageView.ScaleType.MATRIX);
        imageView.setImageBitmap(bitmapReceiptBitmap);
        frameLayout.addView(imageView, new FrameLayout.LayoutParams(-1, -1));
        TextView textViewTv = tv(str2, 14, true, -1);
        textViewTv.setPadding(dp(16), dp(14), dp(16), dp(14));
        textViewTv.setBackgroundColor(1711276032);
        FrameLayout.LayoutParams layoutParams = new FrameLayout.LayoutParams(-1, -2);
        layoutParams.gravity = 80;
        textViewTv.setLayoutParams(layoutParams);
        frameLayout.addView(textViewTv);
        Button buttonBtn = btn("✕  Close", 1711276032, -1);
        FrameLayout.LayoutParams layoutParams2 = new FrameLayout.LayoutParams(-2, -2);
        layoutParams2.gravity = 8388661;
        layoutParams2.setMargins(0, dp(12), dp(12), 0);
        buttonBtn.setLayoutParams(layoutParams2);
        buttonBtn.setOnClickListener(new View.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.86
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                dialog.dismiss();
            }
        });
        frameLayout.addView(buttonBtn);
        final Matrix matrix = new Matrix();
        final float[] fArr = {1.0f};
        final float[] fArr2 = {1.0f};
        imageView.post(new Runnable() { // from class: com.tracker.hisaab.MainActivity.87
            @Override // java.lang.Runnable
            public void run() {
                int width = imageView.getWidth();
                int height = imageView.getHeight();
                if (width <= 0 || height <= 0) {
                    return;
                }
                float f = width;
                float f2 = height;
                float fMin = Math.min(f / bitmapReceiptBitmap.getWidth(), f2 / bitmapReceiptBitmap.getHeight());
                fArr[0] = fMin;
                fArr2[0] = fMin;
                matrix.setScale(fMin, fMin);
                matrix.postTranslate((f - (bitmapReceiptBitmap.getWidth() * fMin)) / 2.0f, (f2 - (bitmapReceiptBitmap.getHeight() * fMin)) / 2.0f);
                imageView.setImageMatrix(matrix);
            }
        });
        final ScaleGestureDetector scaleGestureDetector = new ScaleGestureDetector(this, new ScaleGestureDetector.SimpleOnScaleGestureListener() { // from class: com.tracker.hisaab.MainActivity.88
            @Override // android.view.ScaleGestureDetector.SimpleOnScaleGestureListener, android.view.ScaleGestureDetector.OnScaleGestureListener
            public boolean onScale(ScaleGestureDetector scaleGestureDetector2) {
                float scaleFactor = scaleGestureDetector2.getScaleFactor();
                float f = fArr2[0] * scaleFactor;
                float f2 = fArr[0] * 0.8f;
                float f3 = fArr[0] * 6.0f;
                if (f < f2) {
                    scaleFactor = f2 / fArr2[0];
                }
                if (f > f3) {
                    scaleFactor = f3 / fArr2[0];
                }
                float[] fArr3 = fArr2;
                fArr3[0] = fArr3[0] * scaleFactor;
                matrix.postScale(scaleFactor, scaleFactor, scaleGestureDetector2.getFocusX(), scaleGestureDetector2.getFocusY());
                imageView.setImageMatrix(matrix);
                return true;
            }
        });
        final float[] fArr3 = {0.0f, 0.0f};
        imageView.setOnTouchListener(new View.OnTouchListener() { // from class: com.tracker.hisaab.MainActivity.89
            @Override // android.view.View.OnTouchListener
            public boolean onTouch(View view, MotionEvent motionEvent) {
                scaleGestureDetector.onTouchEvent(motionEvent);
                if (motionEvent.getPointerCount() == 1) {
                    if (motionEvent.getAction() == 0) {
                        fArr3[0] = motionEvent.getX();
                        fArr3[1] = motionEvent.getY();
                    } else if (motionEvent.getAction() == 2 && !scaleGestureDetector.isInProgress()) {
                        matrix.postTranslate(motionEvent.getX() - fArr3[0], motionEvent.getY() - fArr3[1]);
                        fArr3[0] = motionEvent.getX();
                        fArr3[1] = motionEvent.getY();
                        imageView.setImageMatrix(matrix);
                    }
                }
                return true;
            }
        });
        dialog.setContentView(frameLayout);
        dialog.show();
    }

    int accountEntryCount(long j) {
        Iterator<Tx> it = this.txs.iterator();
        int i = 0;
        while (it.hasNext()) {
            Tx next = it.next();
            if (next.accountId == j || next.fromAccountId == j || next.toAccountId == j) {
                i++;
            }
        }
        return i;
    }

    void showDeleteAccountDialog(final Account account) {
        if (this.accounts.size() <= 1) {
            builder().setTitle("Keep at least one account").setMessage("You need at least one account for your entries, so the last account can't be deleted. Add another account first if you want to remove this one.").setPositiveButton("OK", (DialogInterface.OnClickListener) null).show();
            return;
        }
        final int iAccountEntryCount = accountEntryCount(account.id);
        String str = accEmoji(account) + " " + account.name + " (" + account.currency + ")\nBalance: " + money(account.currency, accountBalance(account)) + "\nEntries: " + iAccountEntryCount;
        if (iAccountEntryCount == 0) {
            builder().setTitle("Delete account?").setMessage(str + "\n\nThis account has no entries. Delete it?").setNegativeButton("Cancel", (DialogInterface.OnClickListener) null).setPositiveButton("Delete", new DialogInterface.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.90
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialogInterface, int i) {
                    MainActivity.this.doDeleteAccount(account, MainActivity.this.firstOtherAccount(account));
                }
            }).show();
        } else {
            builder().setTitle("Delete account?").setMessage(str + "\n\nWhat should happen to its " + iAccountEntryCount + " entries?").setItems(new String[]{"Move entries to another account…", "Delete account and its entries", "Cancel"}, new DialogInterface.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.91
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialogInterface, int i) {
                    if (i != 0) {
                        if (i == 1) {
                            MainActivity.this.confirmDeleteAccountWithEntries(account, iAccountEntryCount);
                            return;
                        }
                        return;
                    }
                    MainActivity.this.pickMoveTargetAccount(account, iAccountEntryCount);
                }
            }).show();
        }
    }

    Account firstOtherAccount(Account account) {
        Iterator<Account> it = this.accounts.iterator();
        while (it.hasNext()) {
            Account next = it.next();
            if (next.id != account.id) {
                return next;
            }
        }
        return null;
    }

    void pickMoveTargetAccount(final Account account, int i) {
        final ArrayList arrayList = new ArrayList();
        ArrayList arrayList2 = new ArrayList();
        Iterator<Account> it = this.accounts.iterator();
        while (it.hasNext()) {
            Account next = it.next();
            if (next.id != account.id) {
                arrayList.add(next);
                arrayList2.add(accEmoji(next) + " " + next.name + " (" + next.currency + ")  ·  " + money(next.currency, accountBalance(next)));
            }
        }
        builder().setTitle("Move " + i + " entries to…").setItems((CharSequence[]) arrayList2.toArray(new String[0]), new DialogInterface.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.92
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i2) {
                final Account account2 = (Account) arrayList.get(i2);
                if (!account2.currency.equals(account.currency)) {
                    MainActivity.this.builder().setTitle("Different currency").setMessage(account.name + " is " + account.currency + " but " + account2.name + " is " + account2.currency + ".\n\nEntries will keep the same amounts, but they will now count as " + account2.currency + " in your totals. Continue?").setNegativeButton("Cancel", (DialogInterface.OnClickListener) null).setPositiveButton("Move anyway", new DialogInterface.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.92.1
                        @Override // android.content.DialogInterface.OnClickListener
                        public void onClick(DialogInterface dialogInterface2, int i3) {
                            MainActivity.this.doDeleteAccount(account, account2);
                        }
                    }).show();
                } else {
                    MainActivity.this.doDeleteAccount(account, account2);
                }
            }
        }).show();
    }

    void confirmDeleteAccountWithEntries(final Account account, int i) {
        builder().setTitle("Delete " + i + " entries too?").setMessage("This permanently deletes " + account.name + " and all " + i + " entries on it (including transfers and receipts). Your balances and totals will change.\n\nTemplates and loans using this account will move to another account.\n\nThis cannot be undone. Back up first if unsure.").setNegativeButton("Cancel", (DialogInterface.OnClickListener) null).setPositiveButton("Delete everything", new DialogInterface.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.93
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i2) {
                MainActivity.this.doDeleteAccount(account, null);
            }
        }).show();
    }

    void doDeleteAccount(Account account, Account account2) {
        String str;
        Account accountFirstOtherAccount = account2 != null ? account2 : firstOtherAccount(account);
        ArrayList arrayList = new ArrayList();
        Iterator<Tx> it = this.txs.iterator();
        int i = 0;
        int i2 = 0;
        while (it.hasNext()) {
            Tx next = it.next();
            if (!(next.accountId == account.id || next.fromAccountId == account.id || next.toAccountId == account.id)) {
                arrayList.add(next);
            } else if (account2 == null) {
                deleteReceiptFile(next.receipt);
                i++;
            } else {
                if (next.accountId == account.id) {
                    next.accountId = account2.id;
                }
                if (next.fromAccountId == account.id) {
                    next.fromAccountId = account2.id;
                }
                if (next.toAccountId == account.id) {
                    next.toAccountId = account2.id;
                }
                if ("transfer".equals(next.type) && next.fromAccountId != 0 && next.fromAccountId == next.toAccountId) {
                    deleteReceiptFile(next.receipt);
                    i++;
                } else {
                    arrayList.add(next);
                    i2++;
                }
            }
        }
        this.txs.clear();
        this.txs.addAll(arrayList);
        if (accountFirstOtherAccount != null) {
            Iterator<Template> it2 = this.templates.iterator();
            while (it2.hasNext()) {
                Template next2 = it2.next();
                if (next2.accountId == account.id) {
                    next2.accountId = accountFirstOtherAccount.id;
                }
            }
            Iterator<Loan> it3 = this.loans.iterator();
            while (it3.hasNext()) {
                Loan next3 = it3.next();
                if (next3.accountId == account.id) {
                    next3.accountId = accountFirstOtherAccount.id;
                }
            }
        }
        this.accounts.remove(account);
        save();
        show(this.screen);
        if (account2 != null) {
            str = "Account deleted · " + i2 + " entries moved to " + account2.name;
        } else {
            str = "Account and " + i + " entries deleted";
        }
        toast(str);
    }

    int categoryEntryCount(long j) {
        Iterator<Tx> it = this.txs.iterator();
        int i = 0;
        while (it.hasNext()) {
            if (it.next().categoryId == j) {
                i++;
            }
        }
        return i;
    }

    String categoryTotalsText(Category category) {
        LinkedHashMap linkedHashMap = new LinkedHashMap();
        Iterator<Tx> it = this.txs.iterator();
        while (true) {
            if (!it.hasNext()) {
                break;
            }
            Tx next = it.next();
            if (next.categoryId == category.id) {
                String strTxCurrency = txCurrency(next);
                linkedHashMap.put(strTxCurrency, Double.valueOf((linkedHashMap.containsKey(strTxCurrency) ? ((Double) linkedHashMap.get(strTxCurrency)).doubleValue() : 0.0d) + next.amount));
            }
        }
        if (linkedHashMap.isEmpty()) {
            return "Total: " + money(this.primaryCurrency, 0.0d);
        }
        StringBuilder sb = new StringBuilder("Total: ");
        boolean z = true;
        for (Map.Entry entry : (java.util.Set<Map.Entry>) linkedHashMap.entrySet()) {
            if (!z) {
                sb.append(" + ");
            }
            sb.append(money((String) entry.getKey(), ((Double) entry.getValue()).doubleValue()));
            z = false;
        }
        return sb.toString();
    }

    boolean soleCategoryOfType(Category category) {
        Iterator<Category> it = this.categories.iterator();
        while (it.hasNext()) {
            Category next = it.next();
            if (next.id != category.id && next.type.equals(category.type)) {
                return false;
            }
        }
        return true;
    }

    String otherCategoryName(String str) {
        return "income".equals(str) ? "Other Income" : "saving".equals(str) ? "General Savings" : "transfer".equals(str) ? "Transfer" : "Other Expense";
    }

    void ensureCategoryTypes() {
        boolean z;
        final String[] strArr = {"expense", "income", "saving", "transfer"};
        for (int i = 0; i < 4; i++) {
            String str = strArr[i];
            Iterator<Category> it = this.categories.iterator();
            while (true) {
                if (it.hasNext()) {
                    if (str.equals(it.next().type)) {
                        z = true;
                        break;
                    }
                } else {
                    z = false;
                    break;
                }
            }
            if (!z) {
                addCategory(otherCategoryName(str), str);
            }
        }
        ensureTransferCategories();
    }

    void showDeleteCategoryDialog(Category category) {
        showDeleteCategoryDialog(category, null);
    }

    void showDeleteCategoryDialog(final Category category, final Runnable runnable) {
        if (this.categories.size() <= 1) {
            builder().setTitle("Keep at least one category").setMessage("You need at least one category for your entries, so the last category can't be deleted. Add another category first if you want to remove this one.").setPositiveButton("OK", (DialogInterface.OnClickListener) null).show();
            return;
        }
        final int iCategoryEntryCount = categoryEntryCount(category.id);
        String str = catEmoji(category) + " " + category.name + " (" + category.type + ")\nEntries: " + iCategoryEntryCount + "\n" + categoryTotalsText(category);
        if (soleCategoryOfType(category)) {
            str = str + "\n\nThis is your only " + category.type + " category, so a new ‘" + otherCategoryName(category.type) + "’ category will be created to take its place.";
        }
        if (iCategoryEntryCount == 0) {
            builder().setTitle("Delete category?").setMessage(str + "\n\nThis category has no entries. Delete it?").setNegativeButton("Cancel", (DialogInterface.OnClickListener) null).setPositiveButton("Delete", new DialogInterface.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.94
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialogInterface, int i) {
                    MainActivity.this.doDeleteCategory(category, MainActivity.this.firstOtherCategory(category), runnable);
                }
            }).show();
        } else {
            builder().setTitle("Delete category?").setMessage(str + "\n\nWhat should happen to its " + iCategoryEntryCount + " entries?").setItems(new String[]{"Move entries to another category…", "Delete category and its entries", "Cancel"}, new DialogInterface.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.95
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialogInterface, int i) {
                    if (i != 0) {
                        if (i == 1) {
                            MainActivity.this.confirmDeleteCategoryWithEntries(category, iCategoryEntryCount, runnable);
                            return;
                        }
                        return;
                    }
                    MainActivity.this.pickMoveTargetCategory(category, iCategoryEntryCount, runnable);
                }
            }).show();
        }
    }

    Category firstOtherCategory(Category category) {
        Iterator<Category> it = this.categories.iterator();
        while (it.hasNext()) {
            Category next = it.next();
            if (next.id != category.id && next.type.equals(category.type)) {
                return next;
            }
        }
        Iterator<Category> it2 = this.categories.iterator();
        while (it2.hasNext()) {
            Category next2 = it2.next();
            if (next2.id != category.id) {
                return next2;
            }
        }
        return null;
    }

    void pickMoveTargetCategory(final Category category, int i, final Runnable runnable) {
        final ArrayList arrayList = new ArrayList();
        ArrayList arrayList2 = new ArrayList();
        Iterator<Category> it = this.categories.iterator();
        boolean z = false;
        while (it.hasNext()) {
            Category next = it.next();
            if (next.id != category.id && next.type.equals(category.type)) {
                z = true;
            }
        }
        if (!z) {
            arrayList.add(null);
            arrayList2.add("📦 New ‘" + otherCategoryName(category.type) + "’ category (" + category.type + ")");
        }
        Iterator<Category> it2 = this.categories.iterator();
        while (it2.hasNext()) {
            Category next2 = it2.next();
            if (next2.id != category.id && next2.type.equals(category.type)) {
                arrayList.add(next2);
                arrayList2.add(catEmoji(next2) + " " + next2.name + " (" + next2.type + ")  ·  " + categoryEntryCount(next2.id) + " entries");
            }
        }
        Iterator<Category> it3 = this.categories.iterator();
        while (it3.hasNext()) {
            Category next3 = it3.next();
            if (next3.id != category.id && !next3.type.equals(category.type)) {
                arrayList.add(next3);
                arrayList2.add(catEmoji(next3) + " " + next3.name + " (" + next3.type + ")  ·  " + categoryEntryCount(next3.id) + " entries");
            }
        }
        builder().setTitle("Move " + i + " entries to…").setItems((CharSequence[]) arrayList2.toArray(new String[0]), new DialogInterface.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.96
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i2) {
                Category category2 = (Category) arrayList.get(i2);
                final Category categoryAddCategory = category2 != null ? category2 : MainActivity.this.addCategory(MainActivity.this.otherCategoryName(category.type), category.type);
                if (category2 != null && !categoryAddCategory.type.equals(category.type)) {
                    MainActivity.this.builder().setTitle("Different type").setMessage(category.name + " is an " + category.type + " category but " + categoryAddCategory.name + " is " + categoryAddCategory.type + ".\n\nEntries keep their own type (" + category.type + ") and amounts, but they will sit under a " + categoryAddCategory.type + " category. Continue?").setNegativeButton("Cancel", (DialogInterface.OnClickListener) null).setPositiveButton("Move anyway", new DialogInterface.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.96.1
                        @Override // android.content.DialogInterface.OnClickListener
                        public void onClick(DialogInterface dialogInterface2, int i3) {
                            MainActivity.this.doDeleteCategory(category, categoryAddCategory, runnable);
                        }
                    }).show();
                } else {
                    MainActivity.this.doDeleteCategory(category, categoryAddCategory, runnable);
                }
            }
        }).show();
    }

    void confirmDeleteCategoryWithEntries(final Category category, int i, final Runnable runnable) {
        builder().setTitle("Delete " + i + " entries too?").setMessage("This permanently deletes " + category.name + " and all " + i + " entries in it (including any receipt photos). Your balances and totals will change.\n\nBudgets for this category will be removed; templates using it will move to another category.\n\nThis cannot be undone. Back up first if unsure.").setNegativeButton("Cancel", (DialogInterface.OnClickListener) null).setPositiveButton("Delete everything", new DialogInterface.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.97
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i2) {
                MainActivity.this.doDeleteCategory(category, null, runnable);
            }
        }).show();
    }

    void doDeleteCategory(Category category, Category category2, Runnable runnable) {
        String str;
        ArrayList arrayList = new ArrayList();
        Iterator<Tx> it = this.txs.iterator();
        int i = 0;
        int i2 = 0;
        while (it.hasNext()) {
            Tx next = it.next();
            if (next.categoryId != category.id) {
                arrayList.add(next);
            } else if (category2 == null) {
                deleteReceiptFile(next.receipt);
                i2++;
            } else {
                next.categoryId = category2.id;
                arrayList.add(next);
                i++;
            }
        }
        this.txs.clear();
        this.txs.addAll(arrayList);
        ArrayList arrayList2 = new ArrayList();
        Iterator<Budget> it2 = this.budgets.iterator();
        while (it2.hasNext()) {
            Budget next2 = it2.next();
            if (next2.categoryId != category.id) {
                arrayList2.add(next2);
            } else if (category2 != null) {
                Iterator it3 = arrayList2.iterator();
                Budget budget = null;
                while (it3.hasNext()) {
                    Budget budget2 = (Budget) it3.next();
                    if (budget2.categoryId == category2.id && budget2.currency.equals(next2.currency) && budget2.period.equals(next2.period)) {
                        budget = budget2;
                    }
                }
                if (budget != null) {
                    budget.amount = Logic.round2(budget.amount + next2.amount);
                } else {
                    next2.categoryId = category2.id;
                    arrayList2.add(next2);
                }
            }
        }
        this.budgets.clear();
        this.budgets.addAll(arrayList2);
        this.categories.remove(category);
        ensureCategoryTypes();
        Category categoryFirstOtherCategory = category2 != null ? category2 : firstOtherCategory(category);
        if (categoryFirstOtherCategory != null) {
            Iterator<Template> it4 = this.templates.iterator();
            while (it4.hasNext()) {
                Template next3 = it4.next();
                if (next3.categoryId == category.id) {
                    next3.categoryId = categoryFirstOtherCategory.id;
                }
            }
        }
        save();
        show(this.screen);
        if (runnable != null) {
            runnable.run();
        }
        if (category2 != null) {
            str = "Category deleted" + (i > 0 ? " · " + i + " entries moved to " + category2.name : "");
        } else {
            str = "Category and " + i2 + " entries deleted";
        }
        toast(str);
    }

    void showTxDialog(Tx tx, String str, long j) {
        showTxDialog(tx, str, j, null);
    }

    void showCalculatorFirst(final String str, final long j, final long j2, final long j3) {
        int i;
        MainActivity mainActivity = this;
        final Dialog dialog = new Dialog(mainActivity);
        dialog.requestWindowFeature(1);
        LinearLayout linearLayout = new LinearLayout(mainActivity);
        linearLayout.setOrientation(1);
        linearLayout.setPadding(mainActivity.dp(18), mainActivity.dp(14), mainActivity.dp(18), mainActivity.dp(24));
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setColor(mainActivity.cBg);
        int i2 = 5;
        gradientDrawable.setCornerRadii(new float[]{mainActivity.dp(28), mainActivity.dp(28), mainActivity.dp(28), mainActivity.dp(28), 0.0f, 0.0f, 0.0f, 0.0f});
        linearLayout.setBackground(gradientDrawable);
        linearLayout.addView(mainActivity.tv("Calculator", 22, true, mainActivity.cText));
        final TextView textViewTv = mainActivity.tv("0", 34, true, mainActivity.cText);
        textViewTv.setGravity(8388613);
        textViewTv.setPadding(mainActivity.dp(8), mainActivity.dp(14), mainActivity.dp(8), mainActivity.dp(14));
        textViewTv.setMaxLines(1);
        textViewTv.setAutoSizeTextTypeUniformWithConfiguration(20, 34, 2, 2);
        linearLayout.addView(textViewTv);
        final String[] strArr = {"0"};
        final Runnable runnable = new Runnable() { // from class: com.tracker.hisaab.MainActivity.98
            @Override // java.lang.Runnable
            public void run() {
                textViewTv.setText(strArr[0].replace("*", "×").replace("/", "÷").replace("-", "−"));
            }
        };
        String str2 = "AC";
        String str3 = "⌫";
        String str4 = "=";
        String[][] strArr2 = {new String[]{"AC", "⌫", "÷"}, new String[]{"7", "8", "9", "×"}, new String[]{"4", "5", "6", "−"}, new String[]{"1", "2", "3", "+"}, new String[]{".", "0", "="}};
        int i3 = 0;
        while (i3 < i2) {
            String[] strArr3 = strArr2[i3];
            LinearLayout linearLayout2 = new LinearLayout(mainActivity);
            linearLayout2.setOrientation(0);
            int length = strArr3.length;
            int i4 = 0;
            while (i4 < length) {
                final String str5 = strArr3[i4];
                boolean zContains = "÷×−+".contains(str5);
                final boolean zEquals = str4.equals(str5);
                if (zEquals) {
                    i = mainActivity.cAccent;
                } else if (str2.equals(str5) || str3.equals(str5)) {
                    i = mixColor(mainActivity.cExpense, mainActivity.cCard, 0.82f);
                } else {
                    i = zContains ? mainActivity.cPeach : mainActivity.cInput;
                }
                Button buttonBtn = mainActivity.btn(str5, i, zEquals ? mainActivity.cOnAccent : str2.equals(str5) ? mainActivity.cExpense : mainActivity.cText);
                final String[] strArr4 = strArr;
                buttonBtn.setTextSize(20.0f);
                buttonBtn.setTypeface(Typeface.DEFAULT_BOLD);
                buttonBtn.setPadding(0, 0, 0, 0);
                buttonBtn.setBackground(mainActivity.rippleBg(i, 28));
                int i5 = i3;
                Dialog dialog2 = dialog;
                LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, mainActivity.dp(62), (str2.equals(str5) || zEquals) ? 2.0f : 1.0f);
                String[] strArr5 = strArr3;
                LinearLayout linearLayout3 = linearLayout2;
                layoutParams.setMargins(mainActivity.dp(4), mainActivity.dp(4), mainActivity.dp(4), mainActivity.dp(4));
                buttonBtn.setLayoutParams(layoutParams);
                buttonBtn.setContentDescription(str2.equals(str5) ? "All clear" : str3.equals(str5) ? "Delete last" : str5);
                buttonBtn.setOnClickListener(new View.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.99
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view) {
                        StringBuilder sb;
                        StringBuilder sbAppend;
                        String str6 = strArr4[0];
                        if ("AC".equals(str5)) {
                            strArr4[0] = "0";
                        } else if ("⌫".equals(str5)) {
                            strArr4[0] = str6.length() > 1 ? str6.substring(0, str6.length() - 1) : "0";
                        } else {
                            if (zEquals) {
                                double dEvalExpr = MainActivity.this.evalExpr(str6);
                                if (Double.isNaN(dEvalExpr) || dEvalExpr <= 0.0d) {
                                    MainActivity.this.toast("Enter an amount greater than 0");
                                    return;
                                }
                                MainActivity.this.presetAmountForForm = Logic.round2(dEvalExpr);
                                dialog.dismiss();
                                MainActivity.this.showTxDialog(null, str, j, null, j2, j3);
                                return;
                            }
                            String str7 = str5.equals("÷") ? "/" : str5.equals("×") ? "*" : str5.equals("−") ? "-" : str5;
                            char cCharAt = str6.length() > 0 ? str6.charAt(str6.length() - 1) : ' ';
                            boolean z = cCharAt == '+' || cCharAt == '-' || cCharAt == '*' || cCharAt == '/';
                            if (str7.length() == 1 && "+-*/".contains(str7)) {
                                if (z) {
                                    strArr4[0] = str6.substring(0, str6.length() - 1) + str7;
                                } else {
                                    strArr4[0] = str6 + str7;
                                }
                            } else if (".".equals(str7)) {
                                if (!str6.substring(Math.max(Math.max(str6.lastIndexOf(43), str6.lastIndexOf(45)), Math.max(str6.lastIndexOf(42), str6.lastIndexOf(47))) + 1).contains(".")) {
                                    String[] strArr6 = strArr4;
                                    if (z) {
                                        sb = new StringBuilder();
                                        sbAppend = sb.append(str6).append("0.");
                                    } else {
                                        sb = new StringBuilder();
                                        sbAppend = sb.append(str6).append(".");
                                    }
                                    strArr6[0] = sbAppend.toString();
                                }
                            } else if ("0".equals(str6)) {
                                strArr4[0] = str7;
                            } else {
                                strArr4[0] = str6 + str7;
                            }
                        }
                        runnable.run();
                    }
                });
                linearLayout3.addView(buttonBtn);
                i4++;
                mainActivity = this;
                linearLayout2 = linearLayout3;
                strArr3 = strArr5;
                str4 = str4;
                length = length;
                linearLayout = linearLayout;
                i3 = i5;
                i2 = 5;
                str2 = str2;
                str3 = str3;
            }
            LinearLayout linearLayout4 = linearLayout;
            linearLayout4.addView(linearLayout2);
            linearLayout = linearLayout4;
            str4 = str4;
            i3++;
            mainActivity = this;
        }
        dialog.setContentView(linearLayout);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(0));
            window.setLayout(-1, -2);
            window.setGravity(80);
            window.setDimAmount(0.45f);
            window.setWindowAnimations(R.style.SheetAnimation);
        }
        dialog.show();
    }

    void showTxDialog(Tx tx, String str, long j, Template template) {
        showTxDialog(tx, str, j, template, 0L, 0L);
    }

    void showTxDialog(final Tx tx, String str, long j, Template template, long j2, long j3) {
        // v3.5: full-screen Transaction screen (overlay over the shell, so
        // the screen underneath keeps its scroll position and state).
        captureScroll();
        closeTxForm();
        String strNowTime;
        long j4;
        long j5;
        long j6;
        String str2;
        String[] strArr;
        Runnable[] runnableArr;
        final long[] jArr;
        String[] strArr2;
        final AlertDialog[] alertDialogArr;
        EditText editText;
        double d;
        double d2;
        String str3;
        String str4;
        String str5;
        String str6;
        int i;
        // v3.7: Saving is not selectable in this form. Editing a legacy
        // Saving entry keeps its type until another type is tapped; a
        // goal contribution / Saving template also keeps Saving.
        String[] strArr3 = {Logic.formInitialType(tx != null ? tx.type : null,
            template != null ? template.type : null, str,
            tx == null && j != 0 && "saving".equals(str))};
        String[] strArr4 = {tx != null ? tx.date : today()};
        if (tx == null) {
            strNowTime = nowTime();
        } else {
            strNowTime = tx.time == null ? "" : tx.time;
        }
        String[] strArr5 = {strNowTime};
        if (tx != null) {
            j4 = tx.accountId;
        } else if (template != null) {
            j4 = template.accountId;
        } else if (j2 != 0) {
            j4 = j2;
        } else if (!this.accounts.isEmpty()) {
            j4 = this.accounts.get(0).id;
        } else {
            j4 = 0;
        }
        long[] jArr2 = {j4};
        if (tx != null) {
            j5 = tx.categoryId;
        } else {
            j5 = template != null ? template.categoryId : j3;
        }
        long[] jArr3 = {j5};
        if (tx != null) {
            j6 = tx.fromAccountId;
        } else {
            j6 = template != null ? template.accountId : j2;
        }
        long[] jArr4 = {j6};
        long[] jArr5 = {tx != null ? tx.toAccountId : 0L};
        long[] jArr6 = {tx != null ? tx.goalId : template != null ? template.goalId : j};
        final String str7 = (tx == null || tx.receipt == null) ? "" : tx.receipt;
        final String[] strArr6 = {str7};
        int i2 = 0;
        AlertDialog[] alertDialogArr2 = new AlertDialog[1];
        String[] strArr7 = strArr4;
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        long[] jArr7 = jArr4;
        String[] strArr8 = strArr3;
        linearLayout.setPadding(dp(16), dp(6), dp(16), dp(20));
        // ---- type segmented: Expense / Income / Transfer only (v3.7) ----
        LinearLayout linearLayoutHRow = hRow();
        final Button[] buttonArr = new Button[3];
        boolean[] zArr = {false};
        String[] strArr9 = {"expense", "income", "transfer"};
        String[] strArr10 = {"Expense", "Income", "Transfer"};
        boolean[] zArr2 = {false};
        int[] iArr = {this.cAccent, this.cAccent, this.cAccent};
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(1);
        final Runnable[] runnableArr2 = new Runnable[1];
        final String[] strArr16 = strArr8;
        final String[] strArr17 = strArr9;
        final int[] iArr3 = iArr;
        final TextView[] savingNoteRef = new TextView[1];
        final Runnable refreshSeg = new Runnable() { public void run() {
            for (int j = 0; j < 3; j++) {
                if (buttonArr[j] == null) continue;
                boolean sel = strArr17[j].equals(strArr16[0]);
                buttonArr[j].setBackground(rippleBg(sel ? iArr3[j] : cInput, 16));
                buttonArr[j].setTextColor(sel ? cOnAccent : cMuted);
                buttonArr[j].setTypeface(sel ? Typeface.DEFAULT_BOLD : Typeface.DEFAULT);
            }
            if (savingNoteRef[0] != null)
                savingNoteRef[0].setVisibility("saving".equals(strArr16[0]) ? 0 : 8);
        }};
        for (int i3 = 0; i3 < 3; i3++) {
            final int idx = i3;
            buttonArr[i3] = btn(strArr10[i3], this.cInput, this.cMuted);
            buttonArr[i3].setTextSize(15.0f);
            buttonArr[i3].setPadding(dp(2), 0, dp(2), 0);
            buttonArr[i3].setIncludeFontPadding(false);
            buttonArr[i3].setOnClickListener(new View.OnClickListener() {
                public void onClick(View view) {
                    strArr16[0] = strArr17[idx];
                    refreshSeg.run();
                    if (runnableArr2[0] != null) runnableArr2[0].run();
                }
            });
            LinearLayout.LayoutParams slp = new LinearLayout.LayoutParams(0, dp(52), 1.0f);
            slp.setMargins(i3 == 0 ? 0 : dp(3), 0, i3 == 2 ? 0 : dp(3), 0);
            linearLayoutHRow.addView(buttonArr[i3], slp);
        }
        linearLayout.addView(linearLayoutHRow);
        if ("saving".equals(strArr16[0])) {
            TextView savingNote = tv(tx != null
                ? "Legacy Saving entry \u2014 saving keeps it as Saving. Tap Expense, Income or Transfer to change its type."
                : "Saving toward your goal \u2014 tap Expense, Income or Transfer to record it as another type instead.",
                12, false, this.cSaving);
            savingNote.setPadding(dp(2), dp(8), dp(2), 0);
            savingNoteRef[0] = savingNote;
            linearLayout.addView(savingNote);
        }
        refreshSeg.run();
        LinearLayout linearLayout4 = linearLayout2;
        final long[] jArr13 = jArr6;
        final String[] strArr15 = strArr7;
        final boolean[] zArr5 = zArr2;
        final long[] jArr14 = jArr7;
        final boolean[] zArr6 = zArr;
        final long[] jArr15 = jArr5;
        AlertDialog[] alertDialogArr4 = alertDialogArr2;
        final long[] jArr16 = jArr2;
        final Runnable[] runnableArr4 = runnableArr2;
        addSpacer(linearLayout, 12);
        linearLayout.addView(tv("Name", 13, true, this.cMuted));
        if (tx != null) {
            str2 = tx.note;
        } else {
            str2 = template != null ? template.note : "";
        }
        final EditText editTextInput = input("e.g. Breakfast, Salary, Remittance", str2, 1);
        editTextInput.setTextSize(17.0f);
        linearLayout.addView(editTextInput);
        final LinearLayout linearLayout5 = new LinearLayout(this);
        linearLayout5.setOrientation(1);
        linearLayout.addView(linearLayout5);
        if (this.prefSuggestions && tx == null) {
            jArr = jArr3;
            strArr2 = strArr5;
            alertDialogArr = alertDialogArr4;
            TextWatcher textWatcher = new TextWatcher() { // from class: com.tracker.hisaab.MainActivity.101
                @Override // android.text.TextWatcher
                public void beforeTextChanged(CharSequence charSequence, int i5, int i6, int i7) {
                }

                @Override // android.text.TextWatcher
                public void afterTextChanged(Editable editable) {
                }

                @Override // android.text.TextWatcher
                public void onTextChanged(CharSequence charSequence, int i5, int i6, int i7) {
                    linearLayout5.removeAllViews();
                    String lowerCase = charSequence.toString().trim().toLowerCase(Locale.US);
                    if (lowerCase.length() == 0) {
                        return;
                    }
                    ArrayList arrayList = new ArrayList();
                    HashSet hashSet = new HashSet();
                    Iterator<Tx> it = MainActivity.this.sortedTxs().iterator();
                    while (it.hasNext()) {
                        Tx next = it.next();
                        String strTrim = next.note == null ? "" : next.note.trim();
                        if (strTrim.length() != 0) {
                            String lowerCase2 = strTrim.toLowerCase(Locale.US);
                            if (hashSet.contains(lowerCase2)) {
                                continue;
                            } else {
                                hashSet.add(lowerCase2);
                                if (lowerCase2.contains(lowerCase) && !lowerCase2.equals(lowerCase)) {
                                    arrayList.add(strTrim);
                                }
                                if (arrayList.size() >= 6) {
                                    break;
                                }
                            }
                        }
                    }
                    if (arrayList.isEmpty()) {
                        return;
                    }
                    linearLayout5.addView(MainActivity.this.tv("Suggestions", 11, true, MainActivity.this.cMuted));
                    ArrayList<Button> arrayList2 = new ArrayList<>();
                    Iterator it2 = arrayList.iterator();
                    while (it2.hasNext()) {
                        final String str8 = (String) it2.next();
                        Button buttonChipBtn = MainActivity.this.chipBtn(str8, false);
                        buttonChipBtn.setOnClickListener(new View.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.101.1
                            @Override // android.view.View.OnClickListener
                            public void onClick(View view) {
                                editTextInput.setText(str8);
                                editTextInput.setSelection(str8.length());
                                linearLayout5.removeAllViews();
                                if (MainActivity.this.prefAutofillCatAcc) {
                                    Iterator<Tx> it3 = MainActivity.this.sortedTxs().iterator();
                                    while (it3.hasNext()) {
                                        Tx next2 = it3.next();
                                        if (next2.note != null && next2.note.trim().equalsIgnoreCase(str8)) {
                                            if (!"transfer".equals(next2.type)) {
                                                strArr16[0] = next2.type;
                                                refreshSeg.run();
                                                if (next2.accountId != 0) {
                                                    jArr16[0] = next2.accountId;
                                                }
                                                if (next2.categoryId != 0) {
                                                    jArr[0] = next2.categoryId;
                                                }
                                                if (runnableArr4[0] != null) {
                                                    runnableArr4[0].run();
                                                    return;
                                                }
                                                return;
                                            }
                                            return;
                                        }
                                    }
                                }
                            }
                        });
                        arrayList2.add(buttonChipBtn);
                    }
                    linearLayout5.addView(MainActivity.this.chipFlow(arrayList2));
                }
            };
            strArr = strArr16;
            runnableArr = runnableArr4;
            editText = editTextInput;
            editText.addTextChangedListener(textWatcher);
        } else {
            strArr = strArr16;
            runnableArr = runnableArr4;
            jArr = jArr3;
            strArr2 = strArr5;
            alertDialogArr = alertDialogArr4;
            editText = editTextInput;
        }
        LinearLayout linearLayoutHRow2 = hRow();
        final Button buttonBtn = btn("", this.cInput, this.cText);
        buttonBtn.setTextDirection(View.TEXT_DIRECTION_LTR);
        buttonBtn.setGravity(8388627);
        buttonBtn.setPadding(dp(14), dp(10), dp(10), dp(10));
        buttonBtn.setBackground(rippleBg(this.cInput, 16));
        final Button buttonBtn2 = btn("", this.cInput, this.cText);
        buttonBtn2.setGravity(8388627);
        buttonBtn2.setPadding(dp(14), dp(10), dp(10), dp(10));
        buttonBtn2.setBackground(rippleBg(this.cInput, 16));
        LinearLayout linearLayout6 = linearLayoutHRow2;
        final String[] strArr18 = strArr;
        final String[] strArr19 = strArr2;
        final Runnable runnable = new Runnable() { // from class: com.tracker.hisaab.MainActivity.102
            @Override // java.lang.Runnable
            public void run() {
                buttonBtn.setText("📅  Date\n" + Logic.formatDatePref(strArr15[0], MainActivity.this.prefDateFormat, false));
                String time12 = Logic.formatTime12(strArr19[0]);
                Button button = buttonBtn2;
                StringBuilder sbAppend = new StringBuilder().append("🕐  Time\n");
                if (time12.length() <= 0) {
                    time12 = "No time";
                }
                button.setText(sbAppend.append(time12).toString());
            }
        };
        runnable.run();
        buttonBtn.setOnClickListener(new View.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.103
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                String[] strArrSplit = strArr15[0].split("-");
                new DatePickerDialog(MainActivity.this.themedCtx(), new DatePickerDialog.OnDateSetListener() { // from class: com.tracker.hisaab.MainActivity.103.1
                    @Override // android.app.DatePickerDialog.OnDateSetListener
                    public void onDateSet(DatePicker datePicker, int i5, int i6, int i7) {
                        strArr15[0] = String.format(Locale.US, "%04d-%02d-%02d", Integer.valueOf(i5), Integer.valueOf(i6 + 1), Integer.valueOf(i7));
                        runnable.run();
                    }
                }, Integer.parseInt(strArrSplit[0]), Integer.parseInt(strArrSplit[1]) - 1, Integer.parseInt(strArrSplit[2])).show();
            }
        });
        buttonBtn2.setOnClickListener(new View.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.104
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                int i5;
                int i6;
                int i7 = Calendar.getInstance().get(11);
                int i8 = Calendar.getInstance().get(12);
                if (strArr19[0] != null && strArr19[0].length() == 5) {
                    try {
                        i7 = Integer.parseInt(strArr19[0].substring(0, 2));
                        i8 = Integer.parseInt(strArr19[0].substring(3, 5));
                    } catch (Exception e) {
                    }
                    i5 = i7;
                    i6 = i8;
                } else {
                    i5 = i7;
                    i6 = i8;
                }
                TimePickerDialog timePickerDialog = new TimePickerDialog(MainActivity.this.themedCtx(), new TimePickerDialog.OnTimeSetListener() { // from class: com.tracker.hisaab.MainActivity.104.1
                    @Override // android.app.TimePickerDialog.OnTimeSetListener
                    public void onTimeSet(TimePicker timePicker, int i9, int i10) {
                        strArr19[0] = String.format(Locale.US, "%02d:%02d", Integer.valueOf(i9), Integer.valueOf(i10));
                        runnable.run();
                    }
                }, i5, i6, false);
                timePickerDialog.setButton(-3, "No time", new DialogInterface.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.104.2
                    @Override // android.content.DialogInterface.OnClickListener
                    public void onClick(DialogInterface dialogInterface, int i9) {
                        strArr19[0] = "";
                        runnable.run();
                    }
                });
                timePickerDialog.show();
            }
        });
        LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(0, -2, 1.0f);
        Runnable[] runnableArr5 = runnableArr;
        layoutParams2.setMargins(0, 4, dp(4), 10);
        buttonBtn.setLayoutParams(layoutParams2);
        LinearLayout.LayoutParams layoutParams3 = new LinearLayout.LayoutParams(0, -2, 1.0f);
        layoutParams3.setMargins(dp(4), 4, 0, 10);
        buttonBtn2.setLayoutParams(layoutParams3);
        linearLayout6.addView(buttonBtn);
        linearLayout6.addView(buttonBtn2);
        LinearLayout linearLayoutHRow3 = hRow();
        linearLayoutHRow3.addView(tv("Amount", 13, true, this.cMuted), new LinearLayout.LayoutParams(0, -2, 1.0f));
        final LinearLayout linearLayout7 = new LinearLayout(this);
        linearLayout7.setOrientation(1);
        Button buttonBtn3 = btn("⌨  Calculator", this.cPeach, this.cBrown);
        buttonBtn3.setTextSize(12.0f);
        final long[] jArr17 = jArr;
        buttonBtn3.setPadding(dp(10), dp(5), dp(10), dp(5));
        buttonBtn3.setOnClickListener(new View.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.105
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                linearLayout7.setVisibility(linearLayout7.getVisibility() == 0 ? 8 : 0);
            }
        });
        linearLayoutHRow3.addView(buttonBtn3);
        linearLayout.addView(linearLayoutHRow3);
        addSpacer(linearLayout, 4);
        double d3 = this.presetAmountForForm;
        this.presetAmountForForm = 0.0d;
        if (tx != null) {
            d = 0.0d;
            str3 = String.format(Locale.US, "%.2f", Double.valueOf(tx.amount));
            d2 = d3;
        } else {
            d = 0.0d;
            if (d3 > 0.0d) {
                str3 = String.format(Locale.US, "%.2f", Double.valueOf(d3));
                d2 = d3;
            } else if (template == null || template.amount <= 0.0d) {
                d2 = d3;
                str3 = "0";
            } else {
                d2 = d3;
                str3 = String.format(Locale.US, "%.2f", Double.valueOf(template.amount));
            }
        }
        final TextView textViewTv = tv(str3, 30, true, this.cText);
        textViewTv.setGravity(8388613);
        textViewTv.setPadding(dp(12), dp(10), dp(12), dp(10));
        textViewTv.setBackground(roundBg(this.cInput, 14));
        textViewTv.setOnClickListener(new View.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.106
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                linearLayout7.setVisibility(0);
            }
        });
        linearLayout.addView(textViewTv);
        final TextView textViewTv2 = tv("", 13, true, this.cMuted);
        textViewTv2.setGravity(8388613);
        textViewTv2.setPadding(dp(4), dp(4), dp(4), 0);
        linearLayout.addView(textViewTv2);
        final Runnable runnable2 = new Runnable() { // from class: com.tracker.hisaab.MainActivity.107
            @Override // java.lang.Runnable
            public void run() {
                String string = textViewTv.getText().toString();
                double dEvalExpr = MainActivity.this.evalExpr(string);
                boolean z = string.contains("+") || string.contains("*") || string.contains("/") || string.lastIndexOf(45) > 0;
                Account accountAccountById = MainActivity.this.accountById(jArr16[0]);
                textViewTv2.setText((!z || Double.isNaN(dEvalExpr)) ? "" : MainActivity.this.styled("= " + MainActivity.this.money(accountAccountById != null ? accountAccountById.currency : MainActivity.this.primaryCurrency, dEvalExpr), MainActivity.this.cMuted, 13));
            }
        };
        String[][] strArr20 = {new String[]{"7", "8", "9", "÷"}, new String[]{"4", "5", "6", "×"}, new String[]{"1", "2", "3", "−"}, new String[]{"C", "0", ".", "+"}};
        int i5 = 0;
        while (i5 < 4) {
            String[] strArr21 = strArr20[i5];
            LinearLayout linearLayout8 = new LinearLayout(this);
            linearLayout8.setOrientation(0);
            linearLayout8.setLayoutParams(new LinearLayout.LayoutParams(-1, -2));
            int length = strArr21.length;
            int i6 = 0;
            while (i6 < length) {
                final String str8 = strArr21[i6];
                String[][] strArr22 = strArr20;
                boolean zContains = "÷×−+".contains(str8);
                if ("C".equals(str8)) {
                    i = this.cExpense;
                } else {
                    i = zContains ? this.cAccent : this.cText;
                }
                int i7 = length;
                Button buttonBtn4 = btn(str8, this.cInput, i);
                buttonBtn4.setTextSize(19.0f);
                buttonBtn4.setTypeface(Typeface.DEFAULT_BOLD);
                buttonBtn4.setPadding(0, 0, 0, 0);
                buttonBtn4.setBackground(pressedBg(this.cInput, this.cPeach, 14));
                LinearLayout.LayoutParams layoutParams4 = new LinearLayout.LayoutParams(0, dp(54), 1.0f);
                layoutParams4.setMargins(dp(3), dp(3), dp(3), dp(3));
                buttonBtn4.setLayoutParams(layoutParams4);
                buttonBtn4.setOnClickListener(new View.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.108
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view) {
                        StringBuilder sb;
                        StringBuilder sbAppend;
                        String string = textViewTv.getText().toString();
                        if ("C".equals(str8)) {
                            textViewTv.setText("0");
                        } else {
                            String str9 = str8.equals("÷") ? "/" : str8.equals("×") ? "*" : str8.equals("−") ? "-" : str8;
                            char cCharAt = string.length() > 0 ? string.charAt(string.length() - 1) : ' ';
                            boolean z = cCharAt == '+' || cCharAt == '-' || cCharAt == '*' || cCharAt == '/';
                            if (str9.length() == 1 && "+-*/".contains(str9)) {
                                if (z) {
                                    textViewTv.setText(string.substring(0, string.length() - 1) + str9);
                                } else if (!"0".equals(string) || "-".equals(str9)) {
                                    textViewTv.setText(string + str9);
                                }
                            } else if (".".equals(str9)) {
                                if (!string.substring(Math.max(Math.max(string.lastIndexOf(43), string.lastIndexOf(45)), Math.max(string.lastIndexOf(42), string.lastIndexOf(47))) + 1).contains(".")) {
                                    TextView textView = textViewTv;
                                    if (z) {
                                        sb = new StringBuilder();
                                        sbAppend = sb.append(string).append("0.");
                                    } else {
                                        sb = new StringBuilder();
                                        sbAppend = sb.append(string).append(".");
                                    }
                                    textView.setText(sbAppend.toString());
                                }
                            } else if ("0".equals(string)) {
                                textViewTv.setText(str9);
                            } else {
                                textViewTv.setText(string + str9);
                            }
                        }
                        runnable2.run();
                    }
                });
                linearLayout8.addView(buttonBtn4);
                i6++;
                strArr20 = strArr22;
                editText = editText;
                length = i7;
                strArr21 = strArr21;
                i5 = i5;
                linearLayout6 = linearLayout6;
            }
            linearLayout7.addView(linearLayout8);
            i5++;
        }
        final EditText editText2 = editText;
        View view = linearLayout6;
        Button buttonBtn5 = btn("⌫  Delete last", 0, this.cMuted);
        buttonBtn5.setOnClickListener(new View.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.109
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                String string = textViewTv.getText().toString();
                textViewTv.setText(string.length() <= 1 ? "0" : string.substring(0, string.length() - 1));
                runnable2.run();
            }
        });
        buttonBtn5.setOnLongClickListener(new View.OnLongClickListener() { // from class: com.tracker.hisaab.MainActivity.110
            @Override // android.view.View.OnLongClickListener
            public boolean onLongClick(View view2) {
                textViewTv.setText("0");
                runnable2.run();
                return true;
            }
        });
        linearLayout7.addView(buttonBtn5);
        if (!this.prefKeypadDefault || d2 > d) {
            linearLayout7.setVisibility(8);
        }
        linearLayout.addView(linearLayout7);
        runnable2.run();
        addSpacer(linearLayout, 6);
        linearLayout.addView(tv("Description (optional)", 13, true, this.cMuted));
        if (tx != null) {
            str4 = tx.description == null ? "" : tx.description;
        } else {
            str4 = (template == null || template.description == null) ? "" : template.description;
        }
        final EditText editTextInput2 = input("Any extra detail", str4, 1);
        linearLayout.addView(editTextInput2);
        linearLayout.addView(view);
        linearLayout.addView(linearLayout4);
        AnonymousClass111 anonymousClass111 = new AnonymousClass111(linearLayout4, strArr18, jArr14, jArr15, jArr16, runnableArr5, jArr17, jArr13);
        runnableArr5[0] = anonymousClass111;
        anonymousClass111.run();
        LinearLayout linearLayoutHRow4 = hRow();
        if (tx != null) {
            str5 = tx.person;
        } else {
            str5 = template != null ? template.person : "";
        }
        final EditText editTextInput3 = input("Person (optional)", str5, 1);
        if (tx != null) {
            str6 = tx.place;
        } else {
            str6 = template != null ? template.place : "";
        }
        final EditText editTextInput4 = input("Place (optional)", str6, 1);
        LinearLayout.LayoutParams layoutParams5 = new LinearLayout.LayoutParams(0, -2, 1.0f);
        layoutParams5.setMargins(0, 4, dp(4), 10);
        editTextInput3.setLayoutParams(layoutParams5);
        LinearLayout.LayoutParams layoutParams6 = new LinearLayout.LayoutParams(0, -2, 1.0f);
        layoutParams6.setMargins(dp(4), 4, 0, 10);
        editTextInput4.setLayoutParams(layoutParams6);
        linearLayoutHRow4.addView(editTextInput3);
        linearLayoutHRow4.addView(editTextInput4);
        linearLayout.addView(linearLayoutHRow4);
        linearLayout.addView(tv("Receipt (optional)", 13, true, this.cMuted));
        addSpacer(linearLayout, 4);
        final ImageView imageView = new ImageView(this);
        imageView.setScaleType(ImageView.ScaleType.CENTER_CROP);
        imageView.setBackground(roundBg(this.cInput, 16));
        imageView.setLayoutParams(lpM(-1, dp(150), 0, 0, 0, 8));
        imageView.setContentDescription("Receipt photo");
        linearLayout.addView(imageView);
        LinearLayout linearLayoutHRow5 = hRow();
        final Button buttonBtn6 = btn("📎 Attach receipt", this.cInput, this.cText);
        buttonBtn6.setTextSize(13.0f);
        final Button buttonBtn7 = btn("View", this.cInput, this.cText);
        buttonBtn7.setTextSize(13.0f);
        final Button buttonBtn8 = btn("Remove", this.cInput, this.cExpense);
        buttonBtn8.setTextSize(13.0f);
        final Runnable runnable3 = new Runnable() { // from class: com.tracker.hisaab.MainActivity.112
            @Override // java.lang.Runnable
            public void run() {
                boolean z = strArr6[0] != null && strArr6[0].length() > 0;
                Bitmap bitmapReceiptBitmap = z ? MainActivity.this.receiptBitmap(strArr6[0], 600) : null;
                if (bitmapReceiptBitmap != null) {
                    imageView.setImageBitmap(bitmapReceiptBitmap);
                    imageView.setVisibility(0);
                } else {
                    imageView.setVisibility(8);
                }
                buttonBtn6.setText(z ? "📎 Replace receipt" : "📎 Attach receipt");
                buttonBtn7.setVisibility(z ? 0 : 8);
                buttonBtn8.setVisibility(z ? 0 : 8);
            }
        };
        buttonBtn6.setOnClickListener(new View.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.113
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                MainActivity.this.startReceiptPicker(new ReceiptPick() { // from class: com.tracker.hisaab.MainActivity.113.1
                    @Override // com.tracker.hisaab.MainActivity.ReceiptPick
                    public void picked(String str9) {
                        if (zArr5[0]) {
                            MainActivity.this.deleteReceiptFile(strArr6[0]);
                        }
                        strArr6[0] = str9;
                        zArr5[0] = true;
                        runnable3.run();
                        MainActivity.this.toast("Receipt attached");
                    }
                });
            }
        });
        buttonBtn7.setOnClickListener(new View.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.114
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                MainActivity.this.showReceiptViewerFile(strArr6[0], "Receipt");
            }
        });
        imageView.setOnClickListener(new View.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.115
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                MainActivity.this.showReceiptViewerFile(strArr6[0], "Receipt");
            }
        });
        buttonBtn8.setOnClickListener(new View.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.116
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                if (zArr5[0]) {
                    MainActivity.this.deleteReceiptFile(strArr6[0]);
                }
                strArr6[0] = "";
                zArr5[0] = false;
                runnable3.run();
            }
        });
        LinearLayout.LayoutParams layoutParams7 = new LinearLayout.LayoutParams(0, -2, 2.0f);
        layoutParams7.setMargins(0, 0, dp(4), 0);
        buttonBtn6.setLayoutParams(layoutParams7);
        LinearLayout.LayoutParams layoutParams8 = new LinearLayout.LayoutParams(0, -2, 1.0f);
        layoutParams8.setMargins(dp(4), 0, dp(4), 0);
        buttonBtn7.setLayoutParams(layoutParams8);
        LinearLayout.LayoutParams layoutParams9 = new LinearLayout.LayoutParams(0, -2, 1.0f);
        layoutParams9.setMargins(dp(4), 0, 0, 0);
        buttonBtn8.setLayoutParams(layoutParams9);
        linearLayoutHRow5.addView(buttonBtn6);
        linearLayoutHRow5.addView(buttonBtn7);
        linearLayoutHRow5.addView(buttonBtn8);
        linearLayout.addView(linearLayoutHRow5);
        runnable3.run();
        addSpacer(linearLayout, 10);
        final CheckBox checkBox = new CheckBox(themedCtx());
        checkBox.setText("Save as template for quick entry");
        checkBox.setTextColor(this.cText);
        checkBox.setChecked(false);
        final EditText editTextInput5 = input("Template name", template != null ? template.name : "", 1);
        editTextInput5.setVisibility(8);
        checkBox.setOnCheckedChangeListener(new CompoundButton.OnCheckedChangeListener() { // from class: com.tracker.hisaab.MainActivity.117
            @Override // android.widget.CompoundButton.OnCheckedChangeListener
            public void onCheckedChanged(CompoundButton compoundButton, boolean z) {
                editTextInput5.setVisibility(z ? 0 : 8);
                if (z && editTextInput5.getText().toString().trim().length() == 0) {
                    editTextInput5.setText(editText2.getText().toString().trim());
                }
            }
        });
        linearLayout.addView(checkBox);
        linearLayout.addView(editTextInput5);
        addSpacer(linearLayout, 8);
        final boolean[] addAnother = {false};
        final Button buttonBtn9 = btn(tx != null ? "💾  Update transaction" : "💾  Add transaction", this.cAccent, this.cOnAccent);
        buttonBtn9.setTextSize(17.0f);
        buttonBtn9.setTypeface(Typeface.DEFAULT_BOLD);
        buttonBtn9.setPadding(dp(16), dp(16), dp(16), dp(16));
        buttonBtn9.setBackground(rippleBg(this.cAccent, 20));
        buttonBtn9.setLayoutParams(lpM(-1, -2, 0, 6, 0, 4));
        buttonBtn9.setOnClickListener(new View.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.118
            @Override // android.view.View.OnClickListener
            public void onClick(View view2) {
                Account accountAccountById;
                Account account;
                long j7;
                char c;
                String str9;
                long j8;
                Goal goalGoalById;
                Account accountAccountById2;
                double dEvalExpr = MainActivity.this.evalExpr(textViewTv.getText().toString());
                if (Double.isNaN(dEvalExpr) || dEvalExpr <= 0.0d) {
                    MainActivity.this.toast("Enter a valid amount greater than 0");
                    return;
                }
                boolean zEquals = "transfer".equals(strArr18[0]);
                Account accountAccountById3 = null;
                if (!zEquals) {
                    accountAccountById = MainActivity.this.accountById(jArr16[0]);
                    if (accountAccountById == null) {
                        MainActivity.this.toast("Add an account first");
                        return;
                    }
                    account = null;
                } else {
                    if (jArr14[0] == 0 && jArr15[0] == 0) {
                        MainActivity.this.toast("Choose a From or To account");
                        return;
                    }
                    if (jArr14[0] != 0) {
                        accountAccountById2 = MainActivity.this.accountById(jArr14[0]);
                    } else {
                        accountAccountById2 = null;
                    }
                    if (jArr15[0] != 0) {
                        accountAccountById3 = MainActivity.this.accountById(jArr15[0]);
                    }
                    if (accountAccountById2 != null && accountAccountById3 != null && accountAccountById2.id == accountAccountById3.id) {
                        MainActivity.this.toast("From and To accounts are the same");
                        return;
                    }
                    if (accountAccountById2 != null && accountAccountById3 != null && !accountAccountById2.currency.equals(accountAccountById3.currency)) {
                        MainActivity.this.toast("Choose accounts in the same currency for a transfer");
                        return;
                    }
                    accountAccountById = accountAccountById2 != null ? accountAccountById2 : accountAccountById3;
                    Account account2 = accountAccountById2;
                    account = accountAccountById3;
                    accountAccountById3 = account2;
                }
                if ("saving".equals(strArr18[0]) && jArr13[0] != 0 && (goalGoalById = MainActivity.this.goalById(jArr13[0])) != null) {
                    if (!goalGoalById.currency.equals(accountAccountById.currency)) {
                        MainActivity.this.toast("Goal is in " + goalGoalById.currency + " — choose a " + goalGoalById.currency + " account");
                        return;
                    }
                    j7 = goalGoalById.id;
                } else {
                    j7 = 0;
                }
                Tx tx2 = tx != null ? tx : new Tx();
                if (tx == null) {
                    MainActivity mainActivity = MainActivity.this;
                    j8 = 0;
                    long j9 = mainActivity.nextId;
                    c = 0;
                    str9 = "transfer";
                    mainActivity.nextId = j9 + 1;
                    tx2.id = j9;
                    MainActivity.this.txs.add(tx2);
                } else {
                    c = 0;
                    str9 = "transfer";
                    j8 = 0;
                }
                tx2.type = strArr18[c];
                tx2.amount = Math.round(dEvalExpr * 100.0d) / 100.0d;
                if (jArr17[c] != j8) {
                    tx2.categoryId = jArr17[c];
                } else {
                    String str10 = str9;
                    Category categoryFindCategory = MainActivity.this.findCategory("Transfer", str10);
                    if (categoryFindCategory == null) {
                        categoryFindCategory = MainActivity.this.addCategory("Transfer", str10);
                    }
                    tx2.categoryId = categoryFindCategory.id;
                }
                tx2.accountId = accountAccountById.id;
                tx2.fromAccountId = (!zEquals || accountAccountById3 == null) ? j8 : accountAccountById3.id;
                tx2.toAccountId = (!zEquals || account == null) ? j8 : account.id;
                tx2.date = strArr15[c];
                tx2.time = strArr19[c];
                tx2.note = editText2.getText().toString().trim();
                tx2.description = editTextInput2.getText().toString().trim();
                tx2.goalId = zEquals ? j8 : j7;
                tx2.person = editTextInput3.getText().toString().trim();
                tx2.place = editTextInput4.getText().toString().trim();
                if (str7.length() > 0 && !str7.equals(strArr6[c])) {
                    MainActivity.this.deleteReceiptFile(str7);
                }
                tx2.receipt = strArr6[c];
                zArr6[c] = true;
                if (checkBox.isChecked()) {
                    Template template2 = new Template();
                    MainActivity mainActivity2 = MainActivity.this;
                    long j10 = mainActivity2.nextId;
                    mainActivity2.nextId = j10 + 1;
                    template2.id = j10;
                    String strTrim = editTextInput5.getText().toString().trim();
                    if (strTrim.length() == 0) {
                        Category categoryCategoryById = MainActivity.this.categoryById(tx2.categoryId);
                        strTrim = tx2.note.length() > 0 ? tx2.note : categoryCategoryById == null ? "Template" : categoryCategoryById.name;
                    }
                    template2.name = strTrim;
                    template2.type = tx2.type;
                    template2.amount = tx2.amount;
                    template2.categoryId = tx2.categoryId;
                    template2.accountId = tx2.accountId;
                    template2.note = tx2.note;
                    template2.description = tx2.description;
                    template2.person = tx2.person;
                    template2.place = tx2.place;
                    template2.goalId = tx2.goalId;
                    MainActivity.this.templates.add(template2);
                }
                MainActivity.this.save();
                MainActivity.this.toast(checkBox.isChecked() ? "Saved + template added" : "Saved");
                MainActivity.this.closeTxForm();
                MainActivity.this.show(MainActivity.this.screen);
                if (addAnother[0] && tx == null) {
                    MainActivity.this.showCalculatorFirst(strArr18[0], 0L, jArr16[0], jArr17[0]);
                }
            }
        });
        // v3.5: the Add/Update button lives in a sticky bottom bar (added
        // to the screen root below), always visible while the form scrolls.
        // No Cancel text under it — the header back arrow is the way out.
        final LinearLayout saveRow = hRow();
        buttonBtn9.setLayoutParams(new LinearLayout.LayoutParams(0, dp(58), 1.0f));
        saveRow.addView(buttonBtn9);
        Button dropBtn = btn("\u25be", this.cAccent, this.cOnAccent);
        dropBtn.setTextSize(20.0f);
        dropBtn.setTypeface(Typeface.DEFAULT_BOLD);
        dropBtn.setPadding(dp(18), 0, dp(18), 0);
        dropBtn.setBackground(rippleBg(this.cAccent, 20));
        dropBtn.setContentDescription("More save options");
        LinearLayout.LayoutParams dlp = new LinearLayout.LayoutParams(dp(58), dp(58));
        dlp.setMargins(dp(6), 0, 0, 0);
        dropBtn.setLayoutParams(dlp);
        dropBtn.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                final String[] items = tx == null
                    ? new String[]{"Save & add another", "Save as template"}
                    : new String[]{"Save as template"};
                builder().setTitle("Save options")
                    .setItems(items,
                        new DialogInterface.OnClickListener() {
                            public void onClick(DialogInterface d, int w) {
                                if (tx == null && w == 0) {
                                    addAnother[0] = true;
                                    buttonBtn9.performClick();
                                } else {
                                    checkBox.setChecked(true);
                                    if (editTextInput5.getText().toString().trim().length() == 0) {
                                        editTextInput5.setText(editText2.getText().toString().trim());
                                    }
                                    toast("Template name in the form \u2014 tap " + (tx != null ? "Update" : "Add") + " transaction to save both");
                                }
                            }
                        }).show();
            }
        });
        saveRow.addView(dropBtn);
        // ---- v3.5 full-screen presentation ----
        // Header (back + title) and the sticky save bar sit OUTSIDE the
        // scrolling form, so the title can never overlap form fields and
        // Add/Update is always reachable.
        final String formState0 = strArr18[0] + "|" + editText2.getText().toString()
            + "|" + textViewTv.getText().toString() + "|" + editTextInput2.getText().toString()
            + "|" + strArr15[0] + "|" + strArr19[0] + "|" + jArr16[0] + "|" + jArr17[0]
            + "|" + jArr14[0] + "|" + jArr15[0] + "|" + editTextInput3.getText().toString()
            + "|" + editTextInput4.getText().toString() + "|" + strArr6[0]
            + "|" + checkBox.isChecked() + "|" + editTextInput5.getText().toString();
        final Runnable discardForm = new Runnable() {
            public void run() {
                if (!zArr6[0] && zArr5[0]) {
                    deleteReceiptFile(strArr6[0]);
                }
                closeTxForm();
            }
        };
        this.txFormBack = new Runnable() {
            public void run() {
                String now = strArr18[0] + "|" + editText2.getText().toString()
                    + "|" + textViewTv.getText().toString() + "|" + editTextInput2.getText().toString()
                    + "|" + strArr15[0] + "|" + strArr19[0] + "|" + jArr16[0] + "|" + jArr17[0]
                    + "|" + jArr14[0] + "|" + jArr15[0] + "|" + editTextInput3.getText().toString()
                    + "|" + editTextInput4.getText().toString() + "|" + strArr6[0]
                    + "|" + checkBox.isChecked() + "|" + editTextInput5.getText().toString();
                if (now.equals(formState0)) {
                    discardForm.run();
                    return;
                }
                builder().setTitle("Discard changes?")
                    .setMessage("This entry has unsaved changes.")
                    .setNegativeButton("Keep editing", (DialogInterface.OnClickListener) null)
                    .setPositiveButton("Discard", new DialogInterface.OnClickListener() {
                        public void onClick(DialogInterface d, int w) {
                            discardForm.run();
                        }
                    }).show();
            }
        };
        LinearLayout formRoot = new LinearLayout(this);
        formRoot.setOrientation(1);
        formRoot.setBackgroundColor(this.cBg);
        formRoot.setElevation(dp(12));
        formRoot.setClickable(true);
        formRoot.setFocusable(true);
        LinearLayout formHeader = hRow();
        formHeader.setPadding(dp(6), dp(6), dp(10), dp(2));
        Button backBtn = btn("\u2190", 0, this.cText);
        backBtn.setTextSize(24.0f);
        backBtn.setPadding(dp(12), dp(6), dp(12), dp(6));
        backBtn.setBackground(rippleBg(0, 20));
        backBtn.setContentDescription("Back");
        backBtn.setOnClickListener(new View.OnClickListener() {
            public void onClick(View view) {
                if (txFormBack != null) {
                    txFormBack.run();
                } else {
                    closeTxForm();
                }
            }
        });
        formHeader.addView(backBtn);
        TextView formTitle = tv(tx != null ? "Edit transaction" : template != null ? template.name : "Transaction", 22, true, this.cText);
        formTitle.setMaxLines(1);
        formTitle.setEllipsize(TextUtils.TruncateAt.END);
        formHeader.addView(formTitle, new LinearLayout.LayoutParams(0, -2, 1.0f));
        if (tx != null) {
            Button deleteBtn = btn("Delete", 0, this.cExpense);
            deleteBtn.setTextSize(15.0f);
            deleteBtn.setTypeface(Typeface.DEFAULT_BOLD);
            deleteBtn.setPadding(dp(12), dp(8), dp(12), dp(8));
            deleteBtn.setBackground(rippleBg(0, 16));
            deleteBtn.setContentDescription("Delete this transaction");
            deleteBtn.setOnClickListener(new View.OnClickListener() {
                public void onClick(View view) {
                    confirmDeleteTx(tx);
                }
            });
            formHeader.addView(deleteBtn);
        }
        formRoot.addView(formHeader);
        ScrollView scrollView = new ScrollView(this);
        scrollView.setFillViewport(true);
        scrollView.setVerticalScrollBarEnabled(false);
        scrollView.addView(linearLayout);
        formRoot.addView(scrollView, new LinearLayout.LayoutParams(-1, 0, 1.0f));
        LinearLayout stickyBar = new LinearLayout(this);
        stickyBar.setOrientation(1);
        stickyBar.setPadding(dp(16), dp(10), dp(16), dp(12));
        GradientDrawable stickyBg = roundBg(this.cCard, 0);
        stickyBg.setStroke(dp(1), this.cBorder);
        stickyBar.setBackground(stickyBg);
        stickyBar.setElevation(dp(8));
        stickyBar.addView(saveRow);
        formRoot.addView(stickyBar);
        // Keep header below the status bar and the sticky bar above the
        // navigation bar / keyboard.
        formRoot.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener() {
            public WindowInsets onApplyWindowInsets(View view, WindowInsets windowInsets) {
                int top;
                int bottom;
                int left;
                int right;
                if (Build.VERSION.SDK_INT >= 30) {
                    Insets bars = windowInsets.getInsets(WindowInsets.Type.systemBars() | WindowInsets.Type.displayCutout());
                    Insets ime = windowInsets.getInsets(WindowInsets.Type.ime());
                    top = bars.top;
                    left = bars.left;
                    right = bars.right;
                    bottom = Math.max(bars.bottom, ime.bottom);
                } else {
                    top = windowInsets.getSystemWindowInsetTop();
                    bottom = windowInsets.getSystemWindowInsetBottom();
                    left = windowInsets.getSystemWindowInsetLeft();
                    right = windowInsets.getSystemWindowInsetRight();
                }
                view.setPadding(left, top, right, bottom);
                return windowInsets;
            }
        });
        this.txFormOverlay = formRoot;
        if (this.rootFrame != null) {
            this.rootFrame.addView(formRoot, new FrameLayout.LayoutParams(-1, -1));
            formRoot.requestApplyInsets();
            formRoot.setAlpha(0.0f);
            formRoot.setTranslationY(dp(28));
            formRoot.animate().alpha(1.0f).translationY(0.0f).setDuration(300L).setInterpolator(new DecelerateInterpolator()).start();
        }
    }

    /* renamed from: com.tracker.hisaab.MainActivity$111, reason: invalid class name */
    class AnonymousClass111 implements Runnable {
        final /* synthetic */ LinearLayout val$dyn;
        final /* synthetic */ long[] val$fromId;
        final /* synthetic */ long[] val$goalSelId;
        final /* synthetic */ Runnable[] val$rebuildDynHolder;
        final /* synthetic */ long[] val$selAccId;
        final /* synthetic */ long[] val$selCatId;
        final /* synthetic */ long[] val$toId;
        final /* synthetic */ String[] val$type;

        AnonymousClass111(LinearLayout linearLayout, String[] strArr, long[] jArr, long[] jArr2, long[] jArr3, Runnable[] runnableArr, long[] jArr4, long[] jArr5) {
            this.val$dyn = linearLayout;
            this.val$type = strArr;
            this.val$fromId = jArr;
            this.val$toId = jArr2;
            this.val$selAccId = jArr3;
            this.val$rebuildDynHolder = runnableArr;
            this.val$selCatId = jArr4;
            this.val$goalSelId = jArr5;
        }

        @Override // java.lang.Runnable
        public void run() throws Resources.NotFoundException {
            String str;
            char c;
            long j;
            this.val$dyn.removeAllViews();
            boolean z = false;
            String str2 = "transfer";
            LinearLayout accCard = MainActivity.this.card();
            LinearLayout accHead = MainActivity.this.hRow();
            accHead.addView(MainActivity.this.tv("\uD83D\uDC5B  ", 18, true, MainActivity.this.cAccent));
            LinearLayout accHeadMid = new LinearLayout(MainActivity.this);
            accHeadMid.setOrientation(1);
            accHeadMid.addView(MainActivity.this.tv("Account", 16, true, MainActivity.this.cText));
            Account selAccShow = MainActivity.this.accountById(this.val$selAccId[0]);
            accHeadMid.addView(MainActivity.this.tv("transfer".equals(this.val$type[0]) ? "Choose From and To accounts" : (selAccShow != null ? selAccShow.name + " \u00b7 " + selAccShow.currency : "Select account"), 12, false, MainActivity.this.cMuted));
            accHead.addView(accHeadMid, new LinearLayout.LayoutParams(0, -2, 1.0f));
            accCard.addView(accHead);
            MainActivity.this.addSpacer(accCard, 8);
            if ("transfer".equals(this.val$type[0])) {
                accCard.addView(MainActivity.this.tv("Transfers move money between accounts (or in/out from outside). They don’t count as income or spending.", 12, false, MainActivity.this.cMuted));
                MainActivity.this.addSpacer(accCard, 6);
                ArrayList arrayList = new ArrayList();
                arrayList.add("Outside (money in)");
                ArrayList arrayList2 = new ArrayList();
                arrayList2.add("Outside (money out)");
                int i = 0;
                int i2 = 0;
                int i3 = 0;
                while (i < MainActivity.this.accounts.size()) {
                    Account account = MainActivity.this.accounts.get(i);
                    boolean z2 = z;
                    arrayList.add(MainActivity.this.accEmoji(account) + "  " + account.name + " (" + account.currency + ")");
                    arrayList2.add(MainActivity.this.accEmoji(account) + "  " + account.name + " (" + account.currency + ")");
                    ArrayList arrayList3 = arrayList2;
                    if (this.val$fromId[z2 ? 1 : 0] == account.id) {
                        i2 = i + 1;
                    }
                    String str3 = str2;
                    if (this.val$toId[z2 ? 1 : 0] == account.id) {
                        i3 = i + 1;
                    }
                    i++;
                    arrayList2 = arrayList3;
                    str2 = str3;
                    z = z2;
                }
                str = str2;
                accCard.addView(MainActivity.this.tv("From account", 13, true, MainActivity.this.cMuted));
                Spinner spinner = MainActivity.this.spinner(arrayList, i2);
                spinner.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() { // from class: com.tracker.hisaab.MainActivity.111.1
                    @Override // android.widget.AdapterView.OnItemSelectedListener
                    public void onItemSelected(AdapterView<?> adapterView, View view, int i4, long j2) {
                        AnonymousClass111.this.val$fromId[0] = i4 == 0 ? 0L : MainActivity.this.accounts.get(i4 - 1).id;
                    }

                    @Override // android.widget.AdapterView.OnItemSelectedListener
                    public void onNothingSelected(AdapterView<?> adapterView) {
                    }
                });
                accCard.addView(spinner);
                accCard.addView(MainActivity.this.tv("To account", 13, true, MainActivity.this.cMuted));
                Spinner spinner2 = MainActivity.this.spinner(arrayList2, i3);
                spinner2.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() { // from class: com.tracker.hisaab.MainActivity.111.2
                    @Override // android.widget.AdapterView.OnItemSelectedListener
                    public void onItemSelected(AdapterView<?> adapterView, View view, int i4, long j2) {
                        AnonymousClass111.this.val$toId[0] = i4 == 0 ? 0L : MainActivity.this.accounts.get(i4 - 1).id;
                    }

                    @Override // android.widget.AdapterView.OnItemSelectedListener
                    public void onNothingSelected(AdapterView<?> adapterView) {
                    }
                });
                accCard.addView(spinner2);
            } else {
                str = "transfer";
                Iterator<Account> it = MainActivity.this.accounts.iterator();
                boolean z3 = false;
                while (it.hasNext()) {
                    if (it.next().id == this.val$selAccId[0]) {
                        z3 = true;
                    }
                }
                if (!z3 && !MainActivity.this.accounts.isEmpty()) {
                    this.val$selAccId[0] = MainActivity.this.accounts.get(0).id;
                }
                ArrayList<Button> arrayList4 = new ArrayList<>();
                Iterator<Account> it2 = MainActivity.this.accounts.iterator();
                while (it2.hasNext()) {
                    final Account next = it2.next();
                    Button buttonChipBtn = MainActivity.this.chipBtn(MainActivity.this.accEmoji(next) + " " + next.name + " (" + next.currency + ")", next.id == this.val$selAccId[0]);
                    buttonChipBtn.setOnClickListener(new View.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.111.3
                        @Override // android.view.View.OnClickListener
                        public void onClick(View view) throws Resources.NotFoundException {
                            AnonymousClass111.this.val$selAccId[0] = next.id;
                            AnonymousClass111.this.run();
                        }
                    });
                    arrayList4.add(buttonChipBtn);
                }
                Button buttonChipBtn2 = MainActivity.this.chipBtn("+ Add", false);
                buttonChipBtn2.setTextColor(MainActivity.this.cAccent);
                buttonChipBtn2.setOnClickListener(new View.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.111.4
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view) {
                        final Account[] accountArr = new Account[1];
                        MainActivity.this.showAccountDialog(null, accountArr, new Runnable() { // from class: com.tracker.hisaab.MainActivity.111.4.1
                            @Override // java.lang.Runnable
                            public void run() {
                                if (accountArr[0] != null) {
                                    AnonymousClass111.this.val$selAccId[0] = accountArr[0].id;
                                }
                                AnonymousClass111.this.val$rebuildDynHolder[0].run();
                            }
                        });
                    }
                });
                arrayList4.add(buttonChipBtn2);
                accCard.addView(MainActivity.this.chipFlow(arrayList4));
            }
            this.val$dyn.addView(accCard);
            LinearLayout catCard = MainActivity.this.card();
            LinearLayout catHead = MainActivity.this.hRow();
            catHead.addView(MainActivity.this.tv("\u25a6  ", 18, true, MainActivity.this.cAccent));
            LinearLayout catHeadMid = new LinearLayout(MainActivity.this);
            catHeadMid.setOrientation(1);
            catHeadMid.addView(MainActivity.this.tv("Category", 16, true, MainActivity.this.cText));
            Category selCatShow = MainActivity.this.categoryById(this.val$selCatId[0]);
            catHeadMid.addView(MainActivity.this.tv(selCatShow != null ? selCatShow.name : "Select category", 12, false, MainActivity.this.cMuted));
            catHead.addView(catHeadMid, new LinearLayout.LayoutParams(0, -2, 1.0f));
            catCard.addView(catHead);
            MainActivity.this.addSpacer(catCard, 8);
            ArrayList arrayList5 = new ArrayList();
            Iterator<Category> it3 = MainActivity.this.categories.iterator();
            while (it3.hasNext()) {
                Category next2 = it3.next();
                if (next2.type.equals(this.val$type[0]) || ("expense".equals(next2.type) && !str.equals(this.val$type[0]))) {
                    arrayList5.add(next2);
                }
            }
            Iterator it4 = arrayList5.iterator();
            boolean z4 = false;
            while (it4.hasNext()) {
                if (((Category) it4.next()).id == this.val$selCatId[0]) {
                    z4 = true;
                }
            }
            if (!z4) {
                long[] jArr = this.val$selCatId;
                if (arrayList5.isEmpty()) {
                    j = 0;
                    c = 0;
                } else {
                    c = 0;
                    j = ((Category) arrayList5.get(0)).id;
                }
                jArr[c] = j;
            }
            ArrayList<Button> arrayList6 = new ArrayList<>();
            Iterator it5 = arrayList5.iterator();
            while (it5.hasNext()) {
                final Category category = (Category) it5.next();
                String strCatEmoji = MainActivity.this.catEmoji(category);
                Button buttonChipBtn3 = MainActivity.this.chipBtn((strCatEmoji.length() > 0 ? strCatEmoji + " " : "") + category.name, category.id == this.val$selCatId[0]);
                if (category.emoji != null && category.emoji.startsWith("icon:")) {
                    String slug = category.emoji.substring(5);
                    Drawable drawable = null;
                    if (Logic.isLibraryIcon(slug)) {
                        drawable = MainActivity.this.iconChipDrawable(slug, 20);
                    } else {
                        int identifier = MainActivity.this.getResources().getIdentifier("cat_" + slug, "drawable", MainActivity.this.getPackageName());
                        if (identifier != 0) {
                            drawable = MainActivity.this.getResources().getDrawable(identifier, null);
                            drawable.setBounds(0, 0, MainActivity.this.dp(20), MainActivity.this.dp(20));
                        }
                    }
                    if (drawable != null) {
                        buttonChipBtn3.setCompoundDrawables(drawable, null, null, null);
                        buttonChipBtn3.setCompoundDrawablePadding(MainActivity.this.dp(6));
                    }
                }
                buttonChipBtn3.setOnClickListener(new View.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.111.5
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view) throws Resources.NotFoundException {
                        AnonymousClass111.this.val$selCatId[0] = category.id;
                        AnonymousClass111.this.run();
                    }
                });
                buttonChipBtn3.setOnLongClickListener(new View.OnLongClickListener() { // from class: com.tracker.hisaab.MainActivity.111.6
                    @Override // android.view.View.OnLongClickListener
                    public boolean onLongClick(View view) {
                        MainActivity.this.showDeleteCategoryDialog(category, new Runnable() { // from class: com.tracker.hisaab.MainActivity.111.6.1
                            @Override // java.lang.Runnable
                            public void run() {
                                if (MainActivity.this.categoryById(AnonymousClass111.this.val$selCatId[0]) == null) {
                                    AnonymousClass111.this.val$selCatId[0] = 0;
                                }
                                AnonymousClass111.this.val$rebuildDynHolder[0].run();
                            }
                        });
                        return true;
                    }
                });
                arrayList6.add(buttonChipBtn3);
            }
            Button buttonChipBtn4 = MainActivity.this.chipBtn("+ Add", false);
            buttonChipBtn4.setTextColor(MainActivity.this.cAccent);
            buttonChipBtn4.setOnClickListener(new View.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.111.7
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    final Category[] categoryArr = new Category[1];
                    MainActivity.this.showCategoryDialog(null, AnonymousClass111.this.val$type[0], categoryArr, new Runnable() { // from class: com.tracker.hisaab.MainActivity.111.7.1
                        @Override // java.lang.Runnable
                        public void run() {
                            if (categoryArr[0] != null) {
                                AnonymousClass111.this.val$selCatId[0] = categoryArr[0].id;
                            }
                            AnonymousClass111.this.val$rebuildDynHolder[0].run();
                        }
                    });
                }
            });
            arrayList6.add(buttonChipBtn4);
            catCard.addView(MainActivity.this.chipFlow(arrayList6));
            this.val$dyn.addView(catCard);
            if ("saving".equals(this.val$type[0])) {
                this.val$dyn.addView(MainActivity.this.tv("Savings goal (optional)", 13, true, MainActivity.this.cMuted));
                ArrayList arrayList7 = new ArrayList();
                arrayList7.add("No goal");
                int i4 = 0;
                for (int i5 = 0; i5 < MainActivity.this.goals.size(); i5++) {
                    Goal goal = MainActivity.this.goals.get(i5);
                    arrayList7.add(goal.name + " (" + goal.currency + ")");
                    if (this.val$goalSelId[0] == goal.id) {
                        i4 = i5 + 1;
                    }
                }
                Spinner spinner3 = MainActivity.this.spinner(arrayList7, i4);
                spinner3.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener() { // from class: com.tracker.hisaab.MainActivity.111.8
                    @Override // android.widget.AdapterView.OnItemSelectedListener
                    public void onItemSelected(AdapterView<?> adapterView, View view, int i6, long j2) {
                        AnonymousClass111.this.val$goalSelId[0] = i6 == 0 ? 0L : MainActivity.this.goals.get(i6 - 1).id;
                    }

                    @Override // android.widget.AdapterView.OnItemSelectedListener
                    public void onNothingSelected(AdapterView<?> adapterView) {
                    }
                });
                this.val$dyn.addView(spinner3);
            }
        }
    }

    void showTemplates() {
        this.content.addView(screenHeader("Templates"));
        this.content.addView(tv("Tap a template to add an entry in seconds. Long-press to edit or delete.", 13, false, this.cMuted));
        addSpacer(this.content, 10);
        Button buttonBtn = btn("+ Add template", this.cAccent, this.cOnAccent);
        buttonBtn.setOnClickListener(new View.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.121
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.showTemplateDialog(null);
            }
        });
        this.content.addView(buttonBtn);
        addSpacer(this.content, 12);
        if (this.templates.isEmpty()) {
            LinearLayout linearLayoutCard = card();
            linearLayoutCard.addView(tv("No templates yet.", 16, true, this.cText));
            linearLayoutCard.addView(tv("Save frequent entries like Breakfast, Transport or monthly Remittance as templates — tick ‘Save as template’ when adding an entry, or add one here.", 13, false, this.cMuted));
            this.content.addView(linearLayoutCard);
        }
        Iterator<Template> it = this.templates.iterator();
        while (it.hasNext()) {
            final Template next = it.next();
            Category categoryCategoryById = categoryById(next.categoryId);
            Account accountAccountById = accountById(next.accountId);
            LinearLayout linearLayoutCard2 = card();
            makeTappable(linearLayoutCard2, this.cCard, 24);
            LinearLayout linearLayoutHRow = hRow();
            linearLayoutHRow.addView(categoryAvatar(categoryCategoryById));
            LinearLayout linearLayout = new LinearLayout(this);
            linearLayout.setOrientation(1);
            linearLayout.addView(tv(next.name, 16, true, this.cText));
            linearLayout.addView(tv(next.type + (categoryCategoryById != null ? " · " + categoryCategoryById.name : "") + (accountAccountById != null ? " · " + accountAccountById.name : "") + (next.person.length() > 0 ? " · " + next.person : "") + (next.place.length() > 0 ? " · " + next.place : ""), 13, false, this.cMuted));
            linearLayoutHRow.addView(linearLayout, new LinearLayout.LayoutParams(0, -2, 1.0f));
            if (next.amount > 0.0d && accountAccountById != null) {
                linearLayoutHRow.addView(tv(money(accountAccountById.currency, next.amount), 15, true, this.cText));
            }
            linearLayoutCard2.addView(linearLayoutHRow);
            linearLayoutCard2.setOnClickListener(new View.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.122
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    MainActivity.this.showTxDialog(null, next.type, next.goalId, next);
                }
            });
            linearLayoutCard2.setOnLongClickListener(new View.OnLongClickListener() { // from class: com.tracker.hisaab.MainActivity.123
                @Override // android.view.View.OnLongClickListener
                public boolean onLongClick(View view) {
                    MainActivity.this.showTemplateDialog(next);
                    return true;
                }
            });
            this.content.addView(linearLayoutCard2);
        }
    }

    void showTemplateDialog(final Template template) {
        String str;
        String str2;
        Spinner spinner;
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setPadding(dp(18), dp(8), dp(18), 0);
        String str3 = "";
        final EditText editTextInput = input("Template name (e.g. Breakfast)", template != null ? template.name : "", 1);
        linearLayout.addView(editTextInput);
        final String[] strArr = {"income", "expense", "saving", "transfer"};
        String[] strArr2 = {"Income", "Expense", "Saving", "Transfer"};
        linearLayout.addView(tv("Type", 13, true, this.cMuted));
        int i = 1;
        if (template != null) {
            for (int i2 = 0; i2 < 4; i2++) {
                if (strArr[i2].equals(template.type)) {
                    i = i2;
                }
            }
        }
        final Spinner spinner2 = spinner(new ArrayList<>(Arrays.asList(strArr2)), i);
        linearLayout.addView(spinner2);
        final EditText editTextInput2 = input("Amount (optional, 0 = ask each time)", (template == null || template.amount <= 0.0d) ? "" : String.valueOf(template.amount), 8194);
        linearLayout.addView(editTextInput2);
        final ArrayList arrayList = new ArrayList(this.categories);
        ArrayList arrayList2 = new ArrayList();
        int i3 = 0;
        int i4 = 0;
        while (true) {
            str = " (";
            if (i3 >= arrayList.size()) {
                break;
            }
            String str4 = str3;
            arrayList2.add(catEmoji((Category) arrayList.get(i3)) + "  " + ((Category) arrayList.get(i3)).name + " (" + ((Category) arrayList.get(i3)).type + ")");
            if (template != null && template.categoryId == ((Category) arrayList.get(i3)).id) {
                i4 = i3;
            }
            i3++;
            str3 = str4;
        }
        String str5 = str3;
        linearLayout.addView(tv("Category", 13, true, this.cMuted));
        Spinner spinner3 = spinner(arrayList2, i4);
        linearLayout.addView(spinner3);
        ArrayList arrayList3 = new ArrayList();
        int i5 = 0;
        int i6 = 0;
        while (i5 < this.accounts.size()) {
            arrayList3.add(accEmoji(this.accounts.get(i5)) + "  " + this.accounts.get(i5).name + str + this.accounts.get(i5).currency + ")");
            if (template != null) {
                str2 = str;
                spinner = spinner3;
                if (template.accountId == this.accounts.get(i5).id) {
                    i6 = i5;
                }
            } else {
                str2 = str;
                spinner = spinner3;
            }
            i5++;
            str = str2;
            spinner3 = spinner;
        }
        final Spinner spinner4 = spinner3;
        linearLayout.addView(tv("Account", 13, true, this.cMuted));
        final Spinner spinner5 = spinner(arrayList3, i6);
        linearLayout.addView(spinner5);
        final EditText editTextInput3 = input("Name / title", template != null ? template.note : str5, 1);
        linearLayout.addView(editTextInput3);
        final EditText editTextInput4 = input("Description (optional)", (template == null || template.description == null) ? str5 : template.description, 1);
        linearLayout.addView(editTextInput4);
        final EditText editTextInput5 = input("Person (optional)", template != null ? template.person : str5, 1);
        linearLayout.addView(editTextInput5);
        final EditText editTextInput6 = input("Place (optional)", template != null ? template.place : str5, 1);
        linearLayout.addView(editTextInput6);
        ScrollView scrollView = new ScrollView(this);
        scrollView.addView(linearLayout);
        AlertDialog.Builder positiveButton = builder().setTitle(template != null ? "Edit template" : "Add template").setView(scrollView).setNegativeButton("Cancel", (DialogInterface.OnClickListener) null).setPositiveButton("Save", new DialogInterface.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.124
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i7) {
                if (editTextInput.getText().toString().trim().length() == 0) {
                    MainActivity.this.toast("Enter a template name");
                    return;
                }
                double dEvalExpr = editTextInput2.getText().toString().trim().length() == 0 ? 0.0d : MainActivity.this.evalExpr(editTextInput2.getText().toString());
                if (Double.isNaN(dEvalExpr) || dEvalExpr < 0.0d) {
                    MainActivity.this.toast("Enter a valid amount");
                    return;
                }
                Template template2 = template != null ? template : new Template();
                if (template == null) {
                    MainActivity mainActivity = MainActivity.this;
                    long j = mainActivity.nextId;
                    mainActivity.nextId = 1 + j;
                    template2.id = j;
                    MainActivity.this.templates.add(template2);
                }
                template2.name = editTextInput.getText().toString().trim();
                template2.type = strArr[spinner2.getSelectedItemPosition()];
                template2.amount = Math.round(dEvalExpr * 100.0d) / 100.0d;
                template2.categoryId = ((Category) arrayList.get(spinner4.getSelectedItemPosition())).id;
                template2.accountId = MainActivity.this.accounts.get(spinner5.getSelectedItemPosition()).id;
                template2.note = editTextInput3.getText().toString().trim();
                template2.description = editTextInput4.getText().toString().trim();
                template2.person = editTextInput5.getText().toString().trim();
                template2.place = editTextInput6.getText().toString().trim();
                MainActivity.this.save();
                MainActivity.this.show(MainActivity.this.screen);
                MainActivity.this.toast("Template saved");
            }
        });
        if (template != null) {
            positiveButton.setNeutralButton("Delete", new DialogInterface.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.125
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialogInterface, int i7) {
                    MainActivity.this.templates.remove(template);
                    MainActivity.this.save();
                    MainActivity.this.show(MainActivity.this.screen);
                    MainActivity.this.toast("Template deleted");
                }
            });
        }
        positiveButton.show();
    }

    Tx loanTransfer(Loan loan, double d, boolean z, String str) {
        Category categoryFindCategory = findCategory("Transfer", "transfer");
        if (categoryFindCategory == null) {
            categoryFindCategory = addCategory("Transfer", "transfer");
        }
        Tx tx = new Tx();
        long j = this.nextId;
        this.nextId = 1 + j;
        tx.id = j;
        tx.type = "transfer";
        tx.amount = Math.round(d * 100.0d) / 100.0d;
        tx.categoryId = categoryFindCategory.id;
        tx.accountId = loan.accountId;
        tx.date = today();
        tx.time = nowTime();
        tx.note = str;
        tx.person = loan.person;
        tx.place = "";
        tx.goalId = 0L;
        double dLoanRepayEffect = z ? Logic.loanRepayEffect(loan.direction, d) : Logic.loanCreateEffect(loan.direction, d);
        tx.fromAccountId = dLoanRepayEffect < 0.0d ? loan.accountId : 0L;
        tx.toAccountId = dLoanRepayEffect > 0.0d ? loan.accountId : 0L;
        this.txs.add(tx);
        loan.linkedTxIds = (loan.linkedTxIds.length() > 0 ? loan.linkedTxIds + "," : "") + tx.id;
        return tx;
    }

    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r6v0 */
    /* JADX WARN: Type inference failed for: r6v1, types: [boolean, int] */
    /* JADX WARN: Type inference failed for: r6v4 */
    void showLoans() {
        this.content.addView(screenHeader("Loans"));
        boolean z = false;
        this.content.addView(tv("Money you lent or borrowed. Loans move your balance as transfers, so they never count as income or spending.", 13, false, this.cMuted));
        addSpacer(this.content, 10);
        Button buttonBtn = btn("+ Add loan", this.cAccent, this.cOnAccent);
        buttonBtn.setOnClickListener(new View.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.126
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.showLoanDialog(null);
            }
        });
        this.content.addView(buttonBtn);
        addSpacer(this.content, 12);
        int i = 16;
        boolean r6 = true;
        if (this.loans.isEmpty()) {
            LinearLayout linearLayoutCard = card();
            linearLayoutCard.addView(tv("No loans yet.", 16, true, this.cText));
            linearLayoutCard.addView(tv("Track money lent to family or friends, and money you borrowed, with repayments and remaining balance.", 13, false, this.cMuted));
            this.content.addView(linearLayoutCard);
        }
        Iterator<Loan> it = this.loans.iterator();
        while (it.hasNext()) {
            final Loan next = it.next();
            double dLoanOutstanding = Logic.loanOutstanding(next.amount, next.repaid);
            boolean z2 = dLoanOutstanding <= 0.0d ? r6 : z;
            LinearLayout linearLayoutCard2 = card();
            makeTappable(linearLayoutCard2, this.cCard, 24);
            LinearLayout linearLayoutHRow = hRow();
            linearLayoutHRow.addView(avatar(next.person, "lent".equals(next.direction) ? this.cIncome : this.cExpense));
            LinearLayout linearLayout = new LinearLayout(this);
            linearLayout.setOrientation(1);
            linearLayout.addView(tv(("lent".equals(next.direction) ? "Lent to " : "Borrowed from ") + next.person, i, r6, this.cText));
            linearLayout.addView(tv(money(next.currency, next.amount) + " · repaid " + money(next.currency, next.repaid) + (next.date.length() > 0 ? " · " + prettyDate(next.date) : ""), 13, false, this.cMuted));
            if (next.note.length() > 0) {
                linearLayout.addView(tv(next.note, 13, false, this.cMuted));
            }
            linearLayoutHRow.addView(linearLayout, new LinearLayout.LayoutParams(0, -2, 1.0f));
            linearLayoutHRow.addView(tv(z2 ? "Settled" : money(next.currency, dLoanOutstanding), 16, true, z2 ? this.cIncome : this.cText));
            linearLayoutCard2.addView(linearLayoutHRow);
            linearLayoutCard2.addView(progress(next.amount > 0.0d ? next.repaid / next.amount : 0.0d, z2 ? this.cIncome : this.cAccent));
            if (!z2) {
                LinearLayout linearLayoutHRow2 = hRow();
                Button buttonBtn2 = btn("Record repayment", this.cAccent, this.cOnAccent);
                buttonBtn2.setOnClickListener(new View.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.127
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view) {
                        MainActivity.this.showRepayDialog(next);
                    }
                });
                Button buttonBtn3 = btn("Settle full", this.cInput, this.cText);
                buttonBtn3.setOnClickListener(new View.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.128
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view) {
                        double dLoanOutstanding2 = Logic.loanOutstanding(next.amount, next.repaid);
                        next.repaid = Logic.applyRepayment(next.amount, next.repaid, dLoanOutstanding2);
                        MainActivity.this.loanTransfer(next, dLoanOutstanding2, true, ("lent".equals(next.direction) ? "Loan repaid by " : "Loan repaid to ") + next.person);
                        MainActivity.this.save();
                        MainActivity.this.show(MainActivity.this.screen);
                        MainActivity.this.toast("Loan settled");
                    }
                });
                LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, -2, 1.0f);
                layoutParams.setMargins(0, 0, dp(4), 0);
                linearLayoutHRow2.addView(buttonBtn2, layoutParams);
                LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(0, -2, 1.0f);
                layoutParams2.setMargins(dp(4), 0, 0, 0);
                linearLayoutHRow2.addView(buttonBtn3, layoutParams2);
                linearLayoutCard2.addView(linearLayoutHRow2);
            }
            linearLayoutCard2.setOnClickListener(new View.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.129
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    MainActivity.this.showLoanDialog(next);
                }
            });
            linearLayoutCard2.setOnLongClickListener(new View.OnLongClickListener() { // from class: com.tracker.hisaab.MainActivity.130
                @Override // android.view.View.OnLongClickListener
                public boolean onLongClick(View view) {
                    MainActivity.this.showLoanDialog(next);
                    return true;
                }
            });
            this.content.addView(linearLayoutCard2);
            r6 = true;
            i = 16;
            z = false;
        }
        this.content.addView(tv("Tap a loan to edit details or delete it. Deleting also removes its balance entries.", 12, false, this.cMuted));
    }

    void showRepayDialog(final Loan loan) {
        double dLoanOutstanding = Logic.loanOutstanding(loan.amount, loan.repaid);
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setPadding(dp(18), dp(8), dp(18), 0);
        linearLayout.addView(tv("Outstanding: " + money(loan.currency, dLoanOutstanding), 14, false, this.cMuted));
        addSpacer(linearLayout, 8);
        final EditText editTextInput = input("Repayment amount", String.format(Locale.US, "%.2f", Double.valueOf(dLoanOutstanding)), 8194);
        linearLayout.addView(editTextInput);
        builder().setTitle("Record repayment").setView(linearLayout).setNegativeButton("Cancel", (DialogInterface.OnClickListener) null).setPositiveButton("Save", new DialogInterface.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.131
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i) {
                double dEvalExpr = MainActivity.this.evalExpr(editTextInput.getText().toString());
                if (Double.isNaN(dEvalExpr) || dEvalExpr <= 0.0d) {
                    MainActivity.this.toast("Enter a valid amount");
                    return;
                }
                double dMin = Math.min(dEvalExpr, Logic.loanOutstanding(loan.amount, loan.repaid));
                loan.repaid = Logic.applyRepayment(loan.amount, loan.repaid, dMin);
                MainActivity.this.loanTransfer(loan, dMin, true, ("lent".equals(loan.direction) ? "Loan repaid by " : "Loan repaid to ") + loan.person);
                MainActivity.this.save();
                MainActivity.this.show(MainActivity.this.screen);
                MainActivity.this.toast("Repayment recorded");
            }
        }).show();
    }

    void showLoanDialog(final Loan loan) {
        EditText editText;
        EditText editText2;
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setPadding(dp(18), dp(8), dp(18), 0);
        final EditText editTextInput = input("Person name", loan != null ? loan.person : "", 1);
        linearLayout.addView(editTextInput);
        linearLayout.addView(tv("Direction", 13, true, this.cMuted));
        final Spinner spinner = spinner(new ArrayList<>(Arrays.asList("I lent money", "I borrowed money")), (loan == null || !"borrowed".equals(loan.direction)) ? 0 : 1);
        linearLayout.addView(spinner);
        EditText editTextInput2 = input("Loan amount", loan != null ? String.valueOf(loan.amount) : "", 8194);
        linearLayout.addView(editTextInput2);
        ArrayList arrayList = new ArrayList();
        int i = 0;
        int i2 = 0;
        while (i < this.accounts.size()) {
            arrayList.add(accEmoji(this.accounts.get(i)) + "  " + this.accounts.get(i).name + " (" + this.accounts.get(i).currency + ")");
            if (loan != null) {
                editText2 = editTextInput2;
                if (loan.accountId == this.accounts.get(i).id) {
                    i2 = i;
                }
            } else {
                editText2 = editTextInput2;
            }
            i++;
            editTextInput2 = editText2;
        }
        EditText editText3 = editTextInput2;
        linearLayout.addView(tv("Account (money moves from/to here)", 13, true, this.cMuted));
        final Spinner spinner2 = spinner(arrayList, i2);
        linearLayout.addView(spinner2);
        final EditText editTextInput3 = input("Note (optional)", loan != null ? loan.note : "", 1);
        linearLayout.addView(editTextInput3);
        if (loan == null) {
            editText = editText3;
        } else {
            spinner.setEnabled(false);
            editText = editText3;
            editText.setEnabled(false);
            spinner2.setEnabled(false);
            linearLayout.addView(tv("Amount, direction and account are fixed after creation so balances stay correct. Delete and re-add to change them.", 12, false, this.cMuted));
        }
        ScrollView scrollView = new ScrollView(this);
        scrollView.addView(linearLayout);
        final EditText editText4 = editText;
        AlertDialog.Builder positiveButton = builder().setTitle(loan != null ? "Edit loan" : "Add loan").setView(scrollView).setNegativeButton("Cancel", (DialogInterface.OnClickListener) null).setPositiveButton("Save", new DialogInterface.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.132
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i3) {
                if (editTextInput.getText().toString().trim().length() == 0) {
                    MainActivity.this.toast("Enter the person's name");
                    return;
                }
                if (loan != null) {
                    loan.person = editTextInput.getText().toString().trim();
                    loan.note = editTextInput3.getText().toString().trim();
                    MainActivity.this.save();
                    MainActivity.this.show(MainActivity.this.screen);
                    MainActivity.this.toast("Loan updated");
                    return;
                }
                double dEvalExpr = MainActivity.this.evalExpr(editText4.getText().toString());
                if (Double.isNaN(dEvalExpr) || dEvalExpr <= 0.0d) {
                    MainActivity.this.toast("Enter a valid amount");
                    return;
                }
                Account account = MainActivity.this.accounts.get(spinner2.getSelectedItemPosition());
                Loan loan2 = new Loan();
                MainActivity mainActivity = MainActivity.this;
                long j = mainActivity.nextId;
                mainActivity.nextId = 1 + j;
                loan2.id = j;
                loan2.person = editTextInput.getText().toString().trim();
                loan2.direction = spinner.getSelectedItemPosition() == 1 ? "borrowed" : "lent";
                loan2.amount = Math.round(dEvalExpr * 100.0d) / 100.0d;
                loan2.repaid = 0.0d;
                loan2.currency = account.currency;
                loan2.accountId = account.id;
                loan2.date = MainActivity.this.today();
                loan2.note = editTextInput3.getText().toString().trim();
                loan2.linkedTxIds = "";
                MainActivity.this.loans.add(loan2);
                MainActivity.this.loanTransfer(loan2, loan2.amount, false, ("lent".equals(loan2.direction) ? "Loan to " : "Loan from ") + loan2.person);
                MainActivity.this.save();
                MainActivity.this.show(MainActivity.this.screen);
                MainActivity.this.toast("Loan added");
            }
        });
        if (loan != null) {
            positiveButton.setNeutralButton("Delete", new DialogInterface.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.133
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialogInterface, int i3) {
                    MainActivity.this.builder().setTitle("Delete loan?").setMessage("The loan and its balance entries will be removed, restoring your balance as if it never happened.").setNegativeButton("Cancel", (DialogInterface.OnClickListener) null).setPositiveButton("Delete", new DialogInterface.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.133.1
                        @Override // android.content.DialogInterface.OnClickListener
                        public void onClick(DialogInterface dialogInterface2, int i4) {
                            HashSet hashSet = new HashSet();
                            for (String str : loan.linkedTxIds.split(",")) {
                                if (str.trim().length() > 0) {
                                    try {
                                        hashSet.add(Long.valueOf(Long.parseLong(str.trim())));
                                    } catch (Exception e) {
                                    }
                                }
                            }
                            ArrayList arrayList2 = new ArrayList();
                            Iterator<Tx> it = MainActivity.this.txs.iterator();
                            while (it.hasNext()) {
                                Tx next = it.next();
                                if (!hashSet.contains(Long.valueOf(next.id))) {
                                    arrayList2.add(next);
                                }
                            }
                            MainActivity.this.txs.clear();
                            MainActivity.this.txs.addAll(arrayList2);
                            MainActivity.this.loans.remove(loan);
                            MainActivity.this.save();
                            MainActivity.this.show(MainActivity.this.screen);
                            MainActivity.this.toast("Loan deleted");
                        }
                    }).show();
                }
            });
        }
        positiveButton.show();
    }

    void showBudgets() {
        StringBuilder sbAppend;
        String strMoney;
        Iterator<Tx> it;
        this.content.addView(screenHeader("Budgets"));
        Button buttonBtn = btn("+ Add budget", this.cAccent, this.cOnAccent);
        buttonBtn.setOnClickListener(new View.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.134
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.showBudgetDialog(null);
            }
        });
        this.content.addView(buttonBtn);
        addSpacer(this.content, 12);
        char c = 0;
        if (this.budgets.isEmpty()) {
            LinearLayout linearLayoutCard = card();
            linearLayoutCard.addView(tv("No budgets yet. Add a weekly or monthly limit for a category like Food or Transport.", 14, false, this.cMuted));
            this.content.addView(linearLayoutCard);
        }
        String[] strArrWeekRange = weekRange();
        String str = today();
        Iterator<Budget> it2 = this.budgets.iterator();
        while (it2.hasNext()) {
            final Budget next = it2.next();
            Category categoryCategoryById = categoryById(next.categoryId);
            String strMonthStart = "weekly".equals(next.period) ? strArrWeekRange[c] : monthStart(str);
            String strMonthEnd = "weekly".equals(next.period) ? strArrWeekRange[1] : monthEnd(str);
            Iterator<Tx> it3 = this.txs.iterator();
            double d = 0.0d;
            double d2 = 0.0d;
            while (it3.hasNext()) {
                double d3 = d2;
                Tx next2 = it3.next();
                if ("expense".equals(next2.type)) {
                    it = it3;
                    if (next2.categoryId == next.categoryId && next.currency.equals(txCurrency(next2)) && next2.date.compareTo(strMonthStart) >= 0 && next2.date.compareTo(strMonthEnd) <= 0) {
                        d += next2.amount;
                    }
                } else {
                    it = it3;
                }
                d2 = d3;
                it3 = it;
            }
            double d4 = d2;
            LinearLayout linearLayoutCard2 = card();
            LinearLayout linearLayoutHRow = hRow();
            linearLayoutHRow.addView(categoryAvatar(categoryCategoryById));
            LinearLayout linearLayout = new LinearLayout(this);
            linearLayout.setOrientation(1);
            linearLayout.addView(tv(categoryCategoryById == null ? "Budget" : categoryCategoryById.name, 16, true, this.cText));
            linearLayout.addView(tv(("weekly".equals(next.period) ? "Weekly" : "Monthly") + " · " + money(next.currency, d) + " of " + money(next.currency, next.amount), 13, false, this.cMuted));
            linearLayoutHRow.addView(linearLayout, new LinearLayout.LayoutParams(0, -2, 1.0f));
            linearLayoutCard2.addView(linearLayoutHRow);
            linearLayoutCard2.addView(progress(next.amount > d4 ? d / next.amount : d4, d > next.amount ? this.cExpense : this.cAccent));
            if (d > next.amount) {
                sbAppend = new StringBuilder().append("Over by ");
                strMoney = money(next.currency, d - next.amount);
            } else {
                sbAppend = new StringBuilder().append(money(next.currency, next.amount - d));
                strMoney = " left";
            }
            linearLayoutCard2.addView(tv(sbAppend.append(strMoney).toString(), 13, true, d > next.amount ? this.cExpense : this.cIncome));
            linearLayoutCard2.setOnClickListener(new View.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.135
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    MainActivity.this.showBudgetDialog(next);
                }
            });
            linearLayoutCard2.setOnLongClickListener(new View.OnLongClickListener() { // from class: com.tracker.hisaab.MainActivity.136
                @Override // android.view.View.OnLongClickListener
                public boolean onLongClick(View view) {
                    MainActivity.this.builder().setTitle("Delete budget?").setNegativeButton("Cancel", (DialogInterface.OnClickListener) null).setPositiveButton("Delete", new DialogInterface.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.136.1
                        @Override // android.content.DialogInterface.OnClickListener
                        public void onClick(DialogInterface dialogInterface, int i) {
                            MainActivity.this.budgets.remove(next);
                            MainActivity.this.save();
                            MainActivity.this.show(MainActivity.this.screen);
                        }
                    }).show();
                    return true;
                }
            });
            this.content.addView(linearLayoutCard2);
            c = 0;
        }
        this.content.addView(tv("Tap a budget to edit · long-press to delete", 12, false, this.cMuted));
    }

    void showBudgetDialog(final Budget budget) {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setPadding(dp(18), dp(8), dp(18), 0);
        final ArrayList arrayList = new ArrayList();
        ArrayList arrayList2 = new ArrayList();
        Iterator<Category> it = this.categories.iterator();
        int size = 0;
        while (it.hasNext()) {
            Category next = it.next();
            if ("expense".equals(next.type)) {
                if (budget != null && budget.categoryId == next.id) {
                    size = arrayList.size();
                }
                arrayList.add(next);
                arrayList2.add(catEmoji(next) + "  " + next.name);
            }
        }
        linearLayout.addView(tv("Category", 13, true, this.cMuted));
        final Spinner spinner = spinner(arrayList2, size);
        linearLayout.addView(spinner);
        final EditText editTextInput = input("Budget amount", budget != null ? String.valueOf(budget.amount) : "", 8194);
        linearLayout.addView(editTextInput);
        linearLayout.addView(tv("Currency", 13, true, this.cMuted));
        final String[] strArr = {budget != null ? budget.currency : this.primaryCurrency};
        linearLayout.addView(currencyButton(strArr, null));
        ArrayList arrayList3 = new ArrayList();
        arrayList3.add("Monthly");
        arrayList3.add("Weekly");
        linearLayout.addView(tv("Period", 13, true, this.cMuted));
        final Spinner spinner2 = spinner(arrayList3, (budget == null || !"weekly".equals(budget.period)) ? 0 : 1);
        linearLayout.addView(spinner2);
        builder().setTitle(budget != null ? "Edit budget" : "Add budget").setView(linearLayout).setNegativeButton("Cancel", (DialogInterface.OnClickListener) null).setPositiveButton("Save", new DialogInterface.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.137
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i) {
                double dEvalExpr = MainActivity.this.evalExpr(editTextInput.getText().toString());
                if (Double.isNaN(dEvalExpr) || dEvalExpr <= 0.0d) {
                    MainActivity.this.toast("Enter a valid amount");
                    return;
                }
                Budget budget2 = budget != null ? budget : new Budget();
                if (budget == null) {
                    MainActivity mainActivity = MainActivity.this;
                    long j = mainActivity.nextId;
                    mainActivity.nextId = 1 + j;
                    budget2.id = j;
                    MainActivity.this.budgets.add(budget2);
                }
                budget2.categoryId = ((Category) arrayList.get(spinner.getSelectedItemPosition())).id;
                budget2.amount = dEvalExpr;
                budget2.currency = strArr[0];
                budget2.period = spinner2.getSelectedItemPosition() == 1 ? "weekly" : "monthly";
                MainActivity.this.save();
                MainActivity.this.show(MainActivity.this.screen);
            }
        }).show();
    }

    double goalContributed(Goal goal) {
        Iterator<Tx> it = this.txs.iterator();
        double d = 0.0d;
        while (it.hasNext()) {
            Tx next = it.next();
            if ("saving".equals(next.type) && next.goalId == goal.id && goal.currency.equals(txCurrency(next))) {
                d += next.amount;
            }
        }
        return d;
    }

    void showGoals() {
        LinearLayout linearLayout;
        String str;
        this.content.addView(screenHeader("Savings goals"));
        Button buttonBtn = btn("+ Add savings goal", this.cAccent, this.cOnAccent);
        buttonBtn.setOnClickListener(new View.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.138
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.showGoalDialog(null);
            }
        });
        this.content.addView(buttonBtn);
        addSpacer(this.content, 12);
        if (this.goals.isEmpty()) {
            LinearLayout linearLayoutCard = card();
            linearLayoutCard.addView(tv("No goals yet. Add one — for example, your house fund — and link saving entries to it.", 14, false, this.cMuted));
            this.content.addView(linearLayoutCard);
        }
        Iterator<Goal> it = this.goals.iterator();
        while (it.hasNext()) {
            final Goal next = it.next();
            double dGoalContributed = goalContributed(next);
            double dMax = Math.max(0.0d, next.target - dGoalContributed);
            LinearLayout linearLayoutCard2 = card();
            LinearLayout linearLayoutHRow = hRow();
            linearLayoutHRow.addView(avatar(next.name, this.cSaving));
            LinearLayout linearLayout2 = new LinearLayout(this);
            linearLayout2.setOrientation(1);
            linearLayout2.addView(tv(next.name, 16, true, this.cText));
            linearLayout2.addView(tv(money(next.currency, dGoalContributed) + " of " + money(next.currency, next.target), 13, false, this.cMuted));
            linearLayoutHRow.addView(linearLayout2, new LinearLayout.LayoutParams(0, -2, 1.0f));
            linearLayoutCard2.addView(linearLayoutHRow);
            linearLayoutCard2.addView(progress(next.target > 0.0d ? dGoalContributed / next.target : 0.0d, this.cSaving));
            if (dMax <= 0.0d) {
                str = "Goal reached. Well done!";
                linearLayout = linearLayoutCard2;
            } else if (next.deadline != null && next.deadline.length() == 10) {
                linearLayout = linearLayoutCard2;
                str = money(next.currency, dMax) + " to go · save about " + money(next.currency, dMax / Math.max(1L, monthsUntil(next.deadline))) + "/month by " + prettyDate(next.deadline);
            } else {
                linearLayout = linearLayoutCard2;
                str = money(next.currency, dMax) + " to go";
            }
            linearLayout.addView(tv(str, 13, false, this.cMuted));
            LinearLayout linearLayoutHRow2 = hRow();
            Button buttonBtn2 = btn("Add saving", this.cSaving, -1);
            buttonBtn2.setOnClickListener(new View.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.139
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    MainActivity.this.showTxDialog(null, "saving", next.id);
                }
            });
            Button buttonBtn3 = btn("Edit", this.cInput, this.cText);
            buttonBtn3.setOnClickListener(new View.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.140
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    MainActivity.this.showGoalDialog(next);
                }
            });
            linearLayoutHRow2.addView(buttonBtn2, new LinearLayout.LayoutParams(0, -2, 1.0f));
            linearLayoutHRow2.addView(buttonBtn3, new LinearLayout.LayoutParams(0, -2, 1.0f));
            linearLayout.addView(linearLayoutHRow2);
            linearLayout.setOnLongClickListener(new View.OnLongClickListener() { // from class: com.tracker.hisaab.MainActivity.141
                @Override // android.view.View.OnLongClickListener
                public boolean onLongClick(View view) {
                    MainActivity.this.builder().setTitle("Delete goal?").setMessage("Saving entries stay in your activity.").setNegativeButton("Cancel", (DialogInterface.OnClickListener) null).setPositiveButton("Delete", new DialogInterface.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.141.1
                        @Override // android.content.DialogInterface.OnClickListener
                        public void onClick(DialogInterface dialogInterface, int i) {
                            MainActivity.this.goals.remove(next);
                            MainActivity.this.save();
                            MainActivity.this.show(MainActivity.this.screen);
                        }
                    }).show();
                    return true;
                }
            });
            this.content.addView(linearLayout);
        }
        this.content.addView(tv("Long-press a goal to delete it", 12, false, this.cMuted));
    }

    long monthsUntil(String str) {
        try {
            Calendar calendar = Calendar.getInstance();
            Calendar calendar2 = Calendar.getInstance();
            calendar2.setTime(new SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(str));
            long j = ((calendar2.get(1) - calendar.get(1)) * 12) + (calendar2.get(2) - calendar.get(2));
            if (calendar2.get(5) > calendar.get(5)) {
                j++;
            }
            return Math.max(1L, j);
        } catch (Exception e) {
            return 1L;
        }
    }

    void showGoalDialog(final Goal goal) {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setPadding(dp(18), dp(8), dp(18), 0);
        final EditText editTextInput = input("Goal name (e.g. House Fund)", goal != null ? goal.name : "", 1);
        linearLayout.addView(editTextInput);
        final EditText editTextInput2 = input("Target amount", goal != null ? String.valueOf(goal.target) : "", 8194);
        linearLayout.addView(editTextInput2);
        linearLayout.addView(tv("Currency", 13, true, this.cMuted));
        final String[] strArr = {goal != null ? goal.currency : this.primaryCurrency};
        linearLayout.addView(currencyButton(strArr, null));
        final String[] strArr2 = {goal != null ? goal.deadline : ""};
        final Button buttonBtn = btn(strArr2[0].length() == 10 ? "Deadline: " + prettyDate(strArr2[0]) : "Set deadline (optional)", this.cInput, this.cText);
        buttonBtn.setOnClickListener(new View.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.142
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                Calendar calendar = Calendar.getInstance();
                calendar.add(2, 6);
                new DatePickerDialog(MainActivity.this.themedCtx(), new DatePickerDialog.OnDateSetListener() { // from class: com.tracker.hisaab.MainActivity.142.1
                    @Override // android.app.DatePickerDialog.OnDateSetListener
                    public void onDateSet(DatePicker datePicker, int i, int i2, int i3) {
                        strArr2[0] = String.format(Locale.US, "%04d-%02d-%02d", Integer.valueOf(i), Integer.valueOf(i2 + 1), Integer.valueOf(i3));
                        buttonBtn.setText("Deadline: " + MainActivity.this.prettyDate(strArr2[0]));
                    }
                }, calendar.get(1), calendar.get(2), calendar.get(5)).show();
            }
        });
        linearLayout.addView(buttonBtn);
        builder().setTitle(goal != null ? "Edit goal" : "Add goal").setView(linearLayout).setNegativeButton("Cancel", (DialogInterface.OnClickListener) null).setPositiveButton("Save", new DialogInterface.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.143
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i) {
                double dEvalExpr = MainActivity.this.evalExpr(editTextInput2.getText().toString());
                if (editTextInput.getText().toString().trim().length() == 0 || Double.isNaN(dEvalExpr) || dEvalExpr <= 0.0d) {
                    MainActivity.this.toast("Enter a name and valid target");
                    return;
                }
                Goal goal2 = goal != null ? goal : new Goal();
                if (goal == null) {
                    MainActivity mainActivity = MainActivity.this;
                    long j = mainActivity.nextId;
                    mainActivity.nextId = 1 + j;
                    goal2.id = j;
                    MainActivity.this.goals.add(goal2);
                }
                goal2.name = editTextInput.getText().toString().trim();
                goal2.target = dEvalExpr;
                goal2.currency = strArr[0];
                goal2.deadline = strArr2[0];
                MainActivity.this.save();
                MainActivity.this.show(MainActivity.this.screen);
            }
        }).show();
    }

    LinearLayout insightCard(String str, String str2, String str3, String str4, int i) {
        LinearLayout linearLayoutCard = card();
        LinearLayout linearLayoutHRow = hRow();
        TextView textViewTv = tv(str2, 14, true, this.cBrown);
        textViewTv.setGravity(17);
        textViewTv.setBackground(roundBg(this.cPeach, 10));
        textViewTv.setLayoutParams(lpM(dp(32), dp(32), 0, 0, 8, 0));
        linearLayoutHRow.addView(textViewTv);
        linearLayoutHRow.addView(tv(str, 14, true, this.cText));
        linearLayoutCard.addView(linearLayoutHRow);
        addSpacer(linearLayoutCard, 8);
        linearLayoutCard.addView(tv(str3, 22, true, i));
        if (str4 != null && str4.length() > 0) {
            linearLayoutCard.addView(tv(str4, 13, false, this.cMuted));
        }
        return linearLayoutCard;
    }

    /* JADX WARN: Removed duplicated region for block: B:139:0x05fc  */
    /* JADX WARN: Removed duplicated region for block: B:140:0x05ff  */
    /* JADX WARN: Removed duplicated region for block: B:143:0x062a  */
    /* JADX WARN: Removed duplicated region for block: B:144:0x062d  */
    /* JADX WARN: Removed duplicated region for block: B:147:0x0641  */
    /* JADX WARN: Removed duplicated region for block: B:148:0x0644  */
    /* JADX WARN: Removed duplicated region for block: B:151:0x066f  */
    /* JADX WARN: Removed duplicated region for block: B:152:0x0673  */
    /* JADX WARN: Removed duplicated region for block: B:155:0x067d  */
    /* JADX WARN: Removed duplicated region for block: B:156:0x0681  */
    /* JADX WARN: Removed duplicated region for block: B:159:0x06c0  */
    /* JADX WARN: Removed duplicated region for block: B:160:0x06c4  */
    /* JADX WARN: Removed duplicated region for block: B:163:0x0705  */
    /* JADX WARN: Removed duplicated region for block: B:164:0x070b  */
    /* JADX WARN: Removed duplicated region for block: B:167:0x0741  */
    /* JADX WARN: Removed duplicated region for block: B:177:0x0847  */
    /* JADX WARN: Removed duplicated region for block: B:188:0x08fb  */
    /* JADX WARN: Removed duplicated region for block: B:189:0x092f  */
    /* JADX WARN: Removed duplicated region for block: B:219:0x0be0  */
    /* JADX WARN: Removed duplicated region for block: B:227:0x0c45 A[LOOP:5: B:225:0x0c3f->B:227:0x0c45, LOOP_END] */
    /* JADX WARN: Removed duplicated region for block: B:231:0x0c6f  */
    /* JADX WARN: Removed duplicated region for block: B:239:0x0cc2  */
    /* JADX WARN: Removed duplicated region for block: B:246:0x0d45  */
    /* JADX WARN: Removed duplicated region for block: B:262:0x0e38  */
    /* JADX WARN: Removed duplicated region for block: B:265:0x0e71  */
    /* JADX WARN: Removed duplicated region for block: B:272:0x0ea2  */
    /* JADX WARN: Removed duplicated region for block: B:280:0x0f21  */
    /* JADX WARN: Removed duplicated region for block: B:294:0x0f84  */
    /* JADX WARN: Removed duplicated region for block: B:295:0x0f90  */
    /*
        Code decompiled incorrectly, please refer to instructions dump.
        To view partially-correct add '--show-bad-code' argument
    */
    // ---- Reports by month/year (v3.6) + main-currency-only + statement export (v3.7) ----
    static class ReportData {
        String mode, key, label, start, endFull, endEff, prevStart, prevEnd;
        String periodLabel = "", filename = "Hisaab-Statement.pdf";
        String currency = "SAR";
        double opening, closing, income, expense, saving, net, other;
        double prevIncome, prevExpense;
        int txCount, expenseCount, daysElapsed;
        String peakDate = ""; double peakAmount = 0;
        String topCat = ""; double topCatAmt = 0;
        Tx largest = null; double largestAmt = 0;
        ArrayList<Map.Entry<String,Double>> cats = new ArrayList<>();
        ArrayList<Tx> periodTxs = new ArrayList<>();
    }
    ReportData pendingPdfReport = null;

    // v3.7: Reports are main-currency only. No conversion anywhere in
    // Reports/statement: an entry counts only when its account's currency
    // is the main currency. A transfer's main side (out of a main account
    // -, into a main account +) still moves Opening/Closing and lands in
    // the reconciliation "other" line; the other-currency side is ignored.
    boolean isMainAccount(Account a){
        return a!=null&&primaryCurrency.equals(
            Currencies.normalize(a.currency,primaryCurrency));
    }
    // Counts toward Income/Expense/Saving totals.
    boolean txInMainReport(Tx t){
        if("transfer".equals(t.type)) return false;
        return isMainAccount(accountByIdExact(t.accountId));
    }
    // Touches a main account (statement rows: included entries plus
    // transfers with a main side).
    boolean txTouchesMain(Tx t){
        if("transfer".equals(t.type))
            return isMainAccount(accountByIdExact(t.fromAccountId))
                ||isMainAccount(accountByIdExact(t.toAccountId));
        return txInMainReport(t);
    }
    double txMainEffect(Tx t){
        if("transfer".equals(t.type)){
            double eff=0;
            if(isMainAccount(accountByIdExact(t.fromAccountId))) eff-=t.amount;
            if(isMainAccount(accountByIdExact(t.toAccountId))) eff+=t.amount;
            return eff;
        }
        if(!txInMainReport(t)) return 0;
        return "income".equals(t.type)?t.amount:-t.amount;
    }
    // Signed amount shown for a statement row (main side for transfers).
    double txStatementAmount(Tx t){
        if("transfer".equals(t.type)) return txMainEffect(t);
        return Logic.signedTxAmount(t.type,t.amount,t.fromAccountId,t.toAccountId);
    }
    String txStatementAccount(Tx t){
        if("transfer".equals(t.type)){
            Account from=accountByIdExact(t.fromAccountId);
            Account to=accountByIdExact(t.toAccountId);
            if(isMainAccount(from)&&isMainAccount(to))
                return from.name+" \u2192 "+to.name;
            if(isMainAccount(from)) return from.name;
            if(isMainAccount(to)) return to.name;
            return "Outside";
        }
        Account a=accountByIdExact(t.accountId);
        return a==null?"Outside":a.name;
    }
    String txDisplayName(Tx t){
        if(t.note!=null&&t.note.trim().length()>0) return t.note.trim();
        if(t.description!=null&&t.description.trim().length()>0)
            return t.description.trim();
        Category cat=categoryById(t.categoryId);
        if(cat!=null) return cat.name;
        return "transfer".equals(t.type)?"Transfer":t.type;
    }

    ReportData computeReport(String mode,String key){
        String[] range=Logic.reportPeriodRange(mode,key,today());
        ReportData r=computeReportRange(range[0],range[1],range[2],
            range[3],range[4],
            "Year".equals(mode)?key.substring(0,4):monthLabel(key,true));
        r.mode=mode; r.key=key;
        r.periodLabel=statementPeriodLabel(r);
        r.filename=Logic.statementPdfFilename(mode,key);
        return r;
    }
    // Arbitrary-range report (export periods, v3.8). Prev range only
    // feeds the Reports comparison cards; statement uses start..endEff.
    ReportData computeReportRange(String start,String endFull,String endEff,
            String prevStart,String prevEnd,String label){
        ReportData r=new ReportData();
        r.mode="Range"; r.key=start; r.currency=primaryCurrency;
        r.start=start; r.endFull=endFull; r.endEff=endEff;
        r.prevStart=prevStart; r.prevEnd=prevEnd;
        r.label=label; r.periodLabel=label;
        r.filename=Logic.statementRangeFilename(start,endFull);
        double accountsOpening=0;
        for(Account a:accounts) if(isMainAccount(a)) accountsOpening+=a.opening;
        int n=txs.size();
        String[] types=new String[n]; double[] amts=new double[n];
        double[] effs=new double[n]; String[] dates=new String[n];
        boolean[] included=new boolean[n];
        for(int i=0;i<n;i++){
            Tx t=txs.get(i);
            types[i]=t.type; amts[i]=t.amount;
            effs[i]=txMainEffect(t); dates[i]=t.date;
            included[i]=txInMainReport(t);
            if(t.date!=null&&t.date.compareTo(r.prevStart)>=0&&t.date.compareTo(r.prevEnd)<=0
                    &&included[i]){
                if("income".equals(t.type)) r.prevIncome+=amts[i];
                else if("expense".equals(t.type)) r.prevExpense+=amts[i];
            }
            if(t.date!=null&&t.date.compareTo(r.start)>=0&&t.date.compareTo(r.endEff)<=0
                    &&txTouchesMain(t)){
                r.periodTxs.add(t);
                if("expense".equals(t.type)&&included[i]){
                    r.expenseCount++;
                    if(r.largest==null||amts[i]>r.largestAmt){ r.largest=t; r.largestAmt=amts[i]; }
                }
            }
        }
        double[] v=Logic.mainReportPeriod(accountsOpening,types,amts,effs,
            included,dates,r.start,r.endEff);
        r.opening=v[0]; r.closing=v[1]; r.income=v[2]; r.expense=v[3];
        r.saving=v[4]; r.net=v[5]; r.other=v[6];
        r.txCount=r.periodTxs.size();
        r.daysElapsed=Logic.daysInclusive(r.start,r.endEff);
        Collections.sort(r.periodTxs,new Comparator<Tx>(){
            public int compare(Tx a,Tx b){
                int c=a.date.compareTo(b.date);
                if(c!=0) return c;
                String ta=a.time==null?"":a.time, tb=b.time==null?"":b.time;
                c=ta.compareTo(tb);
                return c!=0?c:Long.compare(a.id,b.id);
            }});
        HashMap<String,Double> byDay=new HashMap<>(), byCat=new HashMap<>();
        for(Tx t:r.periodTxs){
            if(!"expense".equals(t.type)||!txInMainReport(t)) continue;
            Double d=byDay.get(t.date); byDay.put(t.date,(d==null?0:d)+t.amount);
            Category cat=categoryById(t.categoryId);
            String cn=cat==null?"Other":cat.name;
            Double cv=byCat.get(cn); byCat.put(cn,(cv==null?0:cv)+t.amount);
        }
        for(Map.Entry<String,Double> e:byDay.entrySet())
            if(e.getValue()>r.peakAmount){ r.peakAmount=e.getValue(); r.peakDate=e.getKey(); }
        r.cats=new ArrayList<>(byCat.entrySet());
        Collections.sort(r.cats,new Comparator<Map.Entry<String,Double>>(){
            public int compare(Map.Entry<String,Double> a,Map.Entry<String,Double> b){
                return Double.compare(b.getValue(),a.getValue()); }});
        if(!r.cats.isEmpty()){ r.topCat=r.cats.get(0).getKey(); r.topCatAmt=r.cats.get(0).getValue(); }
        return r;
    }

    LinearLayout reportHalfCard(String label,String amount,String sub,int amountColor,int tint){
        LinearLayout c=card();
        c.setBackground(roundBg(tint,20));
        c.setPadding(dp(14),dp(12),dp(14),dp(12));
        TextView l=tv(label,13,true,cMuted); l.setMaxLines(1);
        l.setEllipsize(TextUtils.TruncateAt.END); c.addView(l);
        addSpacer(c,4);
        TextView a=tv(amount,18,true,amountColor); a.setMaxLines(1);
        a.setEllipsize(TextUtils.TruncateAt.END); c.addView(a);
        if(sub!=null&&sub.length()>0){
            addSpacer(c,3);
            TextView s=tv(sub,12,false,cMuted); s.setMaxLines(2); c.addView(s);
        }
        LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f);
        c.setLayoutParams(lp);
        return c;
    }
    LinearLayout reportCardRow(LinearLayout left,LinearLayout right){
        LinearLayout row=hRow(); row.setGravity(Gravity.TOP);
        LinearLayout.LayoutParams ll=(LinearLayout.LayoutParams)left.getLayoutParams();
        ll.setMargins(0,0,dp(6),dp(12)); left.setLayoutParams(ll);
        LinearLayout.LayoutParams rl=(LinearLayout.LayoutParams)right.getLayoutParams();
        rl.setMargins(dp(6),0,0,dp(12)); right.setLayoutParams(rl);
        row.addView(left); row.addView(right);
        return row;
    }
    String pctLabel(double cur,double prev){
        double p=Logic.pctChangeValue(cur,prev);
        if(Double.isNaN(p)) return "—";
        return (p>=0?"↗ ":"↘ ")+String.format(Locale.US,"%.0f%%",Math.abs(p));
    }

    void showReports() {
        try {
            final boolean yearMode=false; // v3.8: month reports only
            if(reportMonth==null) reportMonth=curMonthKey();
            if(reportYear==null) reportYear=today().substring(0,4);
            final String key=yearMode?reportYear:reportMonth;
            final ReportData r=computeReport(yearMode?"Year":"Month",key);
            // v3.7 sticky header: export icon LEFT (where the profile was),
            // title, logo right. No profile picture here.
            LinearLayout rh=hRow(); rh.setPadding(0,dp(2),0,dp(4));
            View exportBtn=iconBtn("export","Export statement",cText,
                new View.OnClickListener(){ public void onClick(View v){
                    showExportSheet(r); }});
            exportBtn.setLayoutParams(lpM(dp(44),dp(44),0,0,8,0));
            rh.addView(exportBtn);
            rh.addView(tv("Reports",24,true,cText),
                new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f));
            rh.addView(logoMenuView(44));
            setStickyHeader(rh);
            // period chips: periods present in data + current
            TreeSet<String> periods=new TreeSet<>();
            periods.add(yearMode?today().substring(0,4):curMonthKey());
            periods.add(key);
            for(Tx t:txs){
                if(t.date!=null&&t.date.length()>=7)
                    periods.add(yearMode?t.date.substring(0,4):t.date.substring(0,7));
            }
            ArrayList<String> periodList=new ArrayList<>(periods);
            Collections.reverse(periodList);
            HorizontalScrollView hsv=new HorizontalScrollView(this);
            hsv.setHorizontalScrollBarEnabled(false);
            LinearLayout chips=hRow();
            for(final String p:periodList){
                boolean sel=p.equals(key);
                int chipBg=sel?cAccent:mixColor(cAccent,cCard,dark?0.55f:0.72f);
                Button b=btn(Logic.monthChipLabel(p),chipBg,sel?cOnAccent:cText);
                b.setTextSize(15); b.setTypeface(sel?Typeface.DEFAULT_BOLD:Typeface.DEFAULT);
                b.setPadding(dp(20),dp(11),dp(20),dp(11));
                b.setBackground(rippleBg(chipBg,14));
                LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,ViewGroup.LayoutParams.WRAP_CONTENT);
                lp.setMargins(0,0,dp(8),0); b.setLayoutParams(lp);
                b.setOnClickListener(new View.OnClickListener(){
                    public void onClick(View v){
                        if(yearMode) reportYear=p; else reportMonth=p;
                        show("Reports");
                    }});
                chips.addView(b);
            }
            hsv.addView(chips); content.addView(hsv); addSpacer(content,8);
            // v3.7: main-currency accounts only, no conversion.
            TextView onlyLabel=tv(primaryCurrency+" accounts only",13,true,cAccent);
            onlyLabel.setPadding(dp(2),0,0,dp(10));
            content.addView(onlyLabel);
            // Opening / Closing
            boolean current=r.endEff.compareTo(r.endFull)<0;
            content.addView(reportCardRow(
                reportHalfCard("Opening balance",money(primaryCurrency,r.opening),
                    "Start of "+r.label,cText,mixColor(cCard,cAccent,dark?0.18f:0.10f)),
                reportHalfCard("Closing balance",money(primaryCurrency,r.closing),
                    current?"As of today":"End of "+r.label,cText,
                    mixColor(cCard,cAccent,dark?0.18f:0.10f))));
            // Income / Expense with previous-period comparison
            String prevLabel=yearMode?"last year":"last month";
            content.addView(reportCardRow(
                reportHalfCard("● Income",money(primaryCurrency,r.income),
                    pctLabel(r.income,r.prevIncome)+" vs "+prevLabel+"\nwas "
                    +money(primaryCurrency,r.prevIncome),cText,
                    mixColor(cCard,cIncome,dark?0.22f:0.14f)),
                reportHalfCard("● Expense",money(primaryCurrency,r.expense),
                    pctLabel(r.expense,r.prevExpense)+" vs "+prevLabel+"\nwas "
                    +money(primaryCurrency,r.prevExpense),cText,
                    mixColor(cCard,cExpense,dark?0.22f:0.14f))));
            // Net balance
            LinearLayout netCard=card();
            netCard.setBackground(roundBg(mixColor(cCard,cAccent,dark?0.28f:0.18f),20));
            LinearLayout netRow=hRow();
            netRow.addView(tv("Net balance",16,true,cText),
                new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f));
            TextView netAmt=tv(money(primaryCurrency,r.net),20,true,r.net>=0?cIncome:cExpense);
            netAmt.setMaxLines(1); netRow.addView(netAmt);
            netCard.addView(netRow);
            addSpacer(netCard,4);
            netCard.addView(tv("Income − Expense · "+r.label,12,false,cMuted));
            if(Math.abs(r.other)>=0.005){
                addSpacer(netCard,3);
                netCard.addView(tv("Closing also incl. savings/transfers "
                    +money(primaryCurrency,r.other),12,false,cMuted));
            }
            addSpacer(netCard,3);
            netCard.addView(tv(primaryCurrency+" accounts only",12,false,cMuted));
            content.addView(netCard);
            if(current)
                content.addView(tv("Up to today. Transactions dated later count on their day.",
                    12,false,cMuted));
            // Quick insights
            LinearLayout qiHead=hRow();
            qiHead.addView(sectionTitle("Quick Insights"),
                new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f));
            qiHead.addView(tv(r.txCount+" Transactions",12,true,cMuted));
            content.addView(qiHead);
            if(r.txCount==0){
                LinearLayout c=card();
                c.addView(tv("No transactions in "+r.label+" yet.",14,false,cMuted));
                content.addView(c);
            }else{
                double savingsRate=r.income>0?r.net/r.income*100:0;
                double avgDaily=r.daysElapsed>0?r.expense/r.daysElapsed:0;
                double avgTx=r.expenseCount>0?r.expense/r.expenseCount:0;
                content.addView(reportCardRow(
                    reportHalfCard("Savings Rate",
                        (savingsRate>=0?"+":"")+String.format(Locale.US,"%.1f%%",savingsRate),
                        money(primaryCurrency,r.net)+" kept",cText,cCard),
                    reportHalfCard("Avg. Daily",money(primaryCurrency,avgDaily),
                        "over "+r.daysElapsed+" days",cText,cCard)));
                String peakLabel=r.peakDate.length()>0?prettyDate(r.peakDate):"—";
                content.addView(reportCardRow(
                    reportHalfCard("Average Transaction",money(primaryCurrency,avgTx),
                        r.expenseCount+" expense",cText,cCard),
                    reportHalfCard("Peak Spending Day",peakLabel,
                        r.peakAmount>0?money(primaryCurrency,r.peakAmount):"",cText,cCard)));
                if(r.topCat.length()>0){
                    double pct=r.expense>0?r.topCatAmt/r.expense*100:0;
                    content.addView(insightCard("Top Category","★",r.topCat,
                        money(primaryCurrency,r.topCatAmt)+" · "
                        +String.format(Locale.US,"%.0f%%",pct)+" of expense",cAccent));
                }
                if(r.largest!=null){
                    String nm=r.largest.note==null||r.largest.note.length()==0
                        ?"Expense":r.largest.note;
                    content.addView(insightCard("Largest Expense","↘",
                        money(primaryCurrency,r.largestAmt),
                        nm+" · "+prettyDate(r.largest.date),cExpense));
                }
            }
            // Category breakdown, main-currency accounts only (tap -> detail)
            {
                ArrayList<Map.Entry<String,Double>> list=r.cats;
                if(!list.isEmpty()){
                    double tot=0; for(Map.Entry<String,Double> e:list) tot+=e.getValue();
                    content.addView(sectionTitle("Spending by category \u00b7 "
                        +primaryCurrency+" accounts only"));
                    LinearLayout cc=card(); boolean first=true;
                    for(Map.Entry<String,Double> e:list){
                        if(!first) cc.addView(txDivider());
                        first=false;
                        final Category cat=categoryByName(e.getKey());
                        LinearLayout row=hRow(); row.setPadding(0,dp(8),0,dp(8));
                        if(cat!=null) row.addView(categoryAvatar(cat));
                        TextView nm=tv(e.getKey(),15,false,cText); nm.setMaxLines(1);
                        nm.setEllipsize(TextUtils.TruncateAt.END);
                        row.addView(nm,new LinearLayout.LayoutParams(0,
                            ViewGroup.LayoutParams.WRAP_CONTENT,1f));
                        double pct=tot>0?e.getValue()/tot*100:0;
                        row.addView(tv(money(primaryCurrency,e.getValue())+"  "
                            +String.format(Locale.US,"%.0f%%",pct),14,true,cText));
                        if(cat!=null){
                            row.setClickable(true);
                            row.setOnClickListener(new View.OnClickListener(){
                                public void onClick(View v){ openCategoryDetail(cat); }});
                        }
                        cc.addView(row);
                    }
                    content.addView(cc);
                }
            }
            // Trend: year -> months of year; month -> last 6 months
            content.addView(sectionTitle(yearMode?"Months in "+r.label+" · net"
                :"Last 6 months · net"));
            LinearLayout trend=card(); boolean first=true;
            int trendCount=yearMode?12:6;
            for(int i=0;i<trendCount;i++){
                String mk=yearMode?key.substring(0,4)+"-"+String.format(Locale.US,"%02d",i+1)
                    :monthKeyAdd(curMonthKey(),-(5-i));
                String[] mr=monthRangeOf(mk);
                String eff=mr[1].compareTo(today())>0?today():mr[1];
                double kept=0; boolean future=mr[0].compareTo(today())>0;
                if(!future){
                    for(Tx t:txs){
                        if(t.date==null||t.date.compareTo(mr[0])<0||t.date.compareTo(eff)>0) continue;
                        if(!txInMainReport(t)) continue;
                        if("income".equals(t.type)) kept+=t.amount;
                        else if("expense".equals(t.type)) kept-=t.amount;
                    }
                }
                if(!first) trend.addView(txDivider());
                first=false;
                LinearLayout row=hRow(); row.setPadding(0,dp(8),0,dp(8));
                row.addView(tv(monthLabel(mk,true),14,false,cText),
                    new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f));
                row.addView(tv(future?"—":money(primaryCurrency,kept),14,true,
                    kept>=0?cIncome:cExpense));
                trend.addView(row);
            }
            content.addView(trend);
        } catch (Exception e) {
            LinearLayout c=card();
            c.addView(tv("Reports could not be loaded.",16,true,cText));
            c.addView(tv("Your data is safe. Please reopen Reports.",13,false,cMuted));
            content.addView(c);
        }
    }

    // ---- v3.7 Export sheet -> Statement preview -> PDF statement ----
    String statementPeriodLabel(ReportData r){
        return "Year".equals(r.mode)?r.key.substring(0,4)
            :Logic.txGroupLabel(r.key,"Monthly",today());
    }
    String statementEndShown(ReportData r){
        return r.endEff.compareTo(r.start)>=0?r.endEff:r.endFull;
    }
    LinkedHashMap<String,ArrayList<Tx>> statementMonths(ReportData r){
        LinkedHashMap<String,ArrayList<Tx>> months=new LinkedHashMap<>();
        for(Tx t:r.periodTxs){
            String mk=t.date==null?"":t.date.substring(0,7);
            ArrayList<Tx> list=months.get(mk);
            if(list==null){ list=new ArrayList<>(); months.put(mk,list); }
            list.add(t);
        }
        return months;
    }
    double[] statementMonthTotals(ArrayList<Tx> list){
        double inc=0,exp=0;
        for(Tx t:list){
            if(!txInMainReport(t)) continue;
            if("income".equals(t.type)) inc+=t.amount;
            else if("expense".equals(t.type)) exp+=t.amount;
        }
        return new double[]{inc,exp};
    }
    int statementAmountColor(Tx t){
        if("income".equals(t.type)) return 0xFF1B7A43;
        if("expense".equals(t.type)) return 0xFFB3261E;
        if("saving".equals(t.type)) return 0xFF6A4BC4;
        return 0xFF3A5A8C;
    }


    // ---- v3.8 export period selection ----
    String earliestTxDate(){
        String min=null;
        for(Tx t:txs) if(t.date!=null&&(min==null||t.date.compareTo(min)<0)) min=t.date;
        return min==null?today():min;
    }
    ReportData exportReportFor(ReportData shown){
        if(exportPeriodKind==null||"shown".equals(exportPeriodKind)) return shown;
        String kind=exportPeriodKind;
        if("custom".equals(kind))
            kind="custom:"+(exportCustomMonth==null?shown.key.substring(0,7)
                :exportCustomMonth);
        String[] range=Logic.exportPeriodRange(kind,today(),
            shown.start,shown.endFull,earliestTxDate());
        String prev=Logic.dayBefore(range[0]);
        ReportData r=computeReportRange(range[0],range[1],range[2],
            prev,prev,range[3]);
        r.periodLabel=range[3];
        return r;
    }
    // {kind, title, subtitle} rows for the Period selector.
    ArrayList<String[]> exportPeriodOptions(ReportData shown){
        ArrayList<String[]> out=new ArrayList<>();
        String[][] base={
            {"shown","Shown transactions"},
            {"thisMonth","This month"},{"lastMonth","Last month"},
            {"last3","Last 3 months"},{"last6","Last 6 months"},
            {"thisYear","This year"},{"lastYear","Last year"}};
        for(String[] b:base){
            String[] range=Logic.exportPeriodRange(b[0],today(),
                shown.start,shown.endFull,earliestTxDate());
            out.add(new String[]{b[0],b[1],
                Logic.exportRangeSubtitle(range[0],range[1])});
        }
        int curYear=Integer.parseInt(today().substring(0,4));
        TreeSet<String> years=new TreeSet<>();
        for(Tx t:txs) if(t.date!=null&&t.date.length()>=4){
            int y=Integer.parseInt(t.date.substring(0,4));
            if(y<curYear-1) years.add(t.date.substring(0,4));
        }
        ArrayList<String> yl=new ArrayList<>(years);
        Collections.reverse(yl);
        for(String y:yl){
            String[] range=Logic.exportPeriodRange("year:"+y,today(),
                shown.start,shown.endFull,earliestTxDate());
            out.add(new String[]{"year:"+y,y,
                Logic.exportRangeSubtitle(range[0],range[1])});
        }
        out.add(new String[]{"all","All time",
            Logic.exportRangeSubtitle(earliestTxDate(),today())});
        out.add(new String[]{"custom","Custom month",
            exportCustomMonth==null?"Pick any month and year"
                :Logic.monthLongLabel(exportCustomMonth)});
        return out;
    }
    Dialog bottomSheet(LinearLayout root){
        final Dialog dialog=new Dialog(this);
        dialog.requestWindowFeature(1);
        dialog.setContentView(root);
        Window window=dialog.getWindow();
        if(window!=null){
            window.setBackgroundDrawable(new ColorDrawable(0));
            window.setLayout(-1,-2);
            window.setGravity(80);
            window.setDimAmount(0.45f);
            window.setWindowAnimations(R.style.SheetAnimation);
        }
        return dialog;
    }
    LinearLayout sheetRoot(){
        LinearLayout root=new LinearLayout(this);
        root.setOrientation(1);
        root.setPadding(dp(20),dp(14),dp(20),dp(24));
        GradientDrawable bg=new GradientDrawable();
        bg.setColor(cBg);
        bg.setCornerRadii(new float[]{dp(28),dp(28),dp(28),dp(28),0,0,0,0});
        root.setBackground(bg);
        View handle=new View(this);
        handle.setBackground(roundBg(cBorder,3));
        LinearLayout.LayoutParams hlp=new LinearLayout.LayoutParams(dp(44),dp(5));
        hlp.gravity=Gravity.CENTER_HORIZONTAL;
        hlp.setMargins(0,0,0,dp(14));
        handle.setLayoutParams(hlp);
        root.addView(handle);
        return root;
    }
    void showExportPeriodSheet(final ReportData shown){
        LinearLayout root=sheetRoot();
        root.addView(tv("Period",26,true,cText));
        addSpacer(root,12);
        ScrollView scroll=new ScrollView(this);
        scroll.setLayoutParams(new LinearLayout.LayoutParams(-1,dp(430)));
        LinearLayout list=new LinearLayout(this);
        list.setOrientation(1);
        scroll.addView(list);
        root.addView(scroll);
        final Dialog dialog=bottomSheet(root);
        for(final String[] opt:exportPeriodOptions(shown)){
            boolean sel=opt[0].equals(exportPeriodKind);
            LinearLayout row=hRow();
            row.setGravity(Gravity.CENTER_VERTICAL);
            row.setPadding(dp(16),dp(13),dp(16),dp(13));
            row.setBackground(rippleBg(sel
                ?mixColor(cCard,cAccent,dark?0.35f:0.22f):cCard,18));
            row.setLayoutParams(lpM(-1,-2,0,0,0,8));
            LinearLayout texts=new LinearLayout(this);
            texts.setOrientation(1);
            texts.addView(tv(opt[1],16,sel,cText));
            TextView sub=tv(opt[2],13,false,cMuted);
            sub.setPadding(0,dp(2),0,0);
            texts.addView(sub);
            row.addView(texts,new LinearLayout.LayoutParams(
                0,ViewGroup.LayoutParams.WRAP_CONTENT,1f));
            if(sel) row.addView(tv("\u2713",20,true,cAccent));
            row.setClickable(true);
            row.setContentDescription(opt[1]+", "+opt[2]);
            row.setOnClickListener(new View.OnClickListener(){
                public void onClick(View v){
                    dialog.dismiss();
                    if("custom".equals(opt[0])){
                        showCustomMonthPicker(shown);
                    }else{
                        exportPeriodKind=opt[0];
                        showExportSheet(shown);
                    }
                }});
            list.addView(row);
        }
        addSpacer(root,6);
        Button cancel=btn("Cancel",cInput,cAccent);
        cancel.setTextSize(16); cancel.setTypeface(Typeface.DEFAULT_BOLD);
        cancel.setBackground(rippleBg(cInput,28));
        cancel.setLayoutParams(new LinearLayout.LayoutParams(-1,dp(56)));
        cancel.setOnClickListener(new View.OnClickListener(){
            public void onClick(View v){ dialog.dismiss(); }});
        root.addView(cancel);
        dialog.show();
    }
    void showCustomMonthPicker(final ReportData shown){
        LinearLayout root=sheetRoot();
        root.addView(tv("Custom month",24,true,cText));
        addSpacer(root,10);
        final int[] year={exportCustomMonth==null
            ?Integer.parseInt(today().substring(0,4))
            :Integer.parseInt(exportCustomMonth.substring(0,4))};
        final Dialog dialog=bottomSheet(root);
        LinearLayout yearRow=hRow();
        yearRow.setGravity(Gravity.CENTER_VERTICAL);
        final TextView yearTv=tv(String.valueOf(year[0]),20,true,cText);
        yearTv.setGravity(Gravity.CENTER);
        Button prevY=btn("\u2039",cInput,cText);
        prevY.setTextSize(22); prevY.setContentDescription("Previous year");
        prevY.setBackground(rippleBg(cInput,20));
        prevY.setLayoutParams(new LinearLayout.LayoutParams(dp(52),dp(48)));
        Button nextY=btn("\u203a",cInput,cText);
        nextY.setTextSize(22); nextY.setContentDescription("Next year");
        nextY.setBackground(rippleBg(cInput,20));
        nextY.setLayoutParams(new LinearLayout.LayoutParams(dp(52),dp(48)));
        yearRow.addView(prevY);
        yearRow.addView(yearTv,new LinearLayout.LayoutParams(
            0,ViewGroup.LayoutParams.WRAP_CONTENT,1f));
        yearRow.addView(nextY);
        root.addView(yearRow);
        addSpacer(root,12);
        final LinearLayout grid=new LinearLayout(this);
        grid.setOrientation(1);
        root.addView(grid);
        final Runnable[] render=new Runnable[1];
        render[0]=new Runnable(){ public void run(){
            yearTv.setText(String.valueOf(year[0]));
            grid.removeAllViews();
            String[] names={"Jan","Feb","Mar","Apr","May","Jun",
                "Jul","Aug","Sep","Oct","Nov","Dec"};
            for(int r=0;r<4;r++){
                LinearLayout row=hRow();
                for(int c=0;c<3;c++){
                    final int month=r*3+c+1;
                    String mk=String.format(Locale.US,"%04d-%02d",year[0],month);
                    boolean sel=mk.equals(exportCustomMonth)
                        &&"custom".equals(exportPeriodKind);
                    Button b=btn(names[month-1],sel?cAccent:cCard,
                        sel?cOnAccent:cText);
                    b.setTextSize(15);
                    b.setTypeface(sel?Typeface.DEFAULT_BOLD:Typeface.DEFAULT);
                    b.setBackground(rippleBg(sel?cAccent:cCard,16));
                    LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(
                        0,dp(50),1f);
                    lp.setMargins(c==0?0:dp(4),0,c==2?0:dp(4),dp(8));
                    b.setLayoutParams(lp);
                    b.setContentDescription(Logic.monthLongLabel(mk));
                    b.setOnClickListener(new View.OnClickListener(){
                        public void onClick(View v){
                            exportCustomMonth=String.format(Locale.US,
                                "%04d-%02d",year[0],month);
                            exportPeriodKind="custom";
                            dialog.dismiss();
                            showExportSheet(shown);
                        }});
                    row.addView(b);
                }
                grid.addView(row);
            }
        }};
        prevY.setOnClickListener(new View.OnClickListener(){
            public void onClick(View v){ year[0]--; render[0].run(); }});
        nextY.setOnClickListener(new View.OnClickListener(){
            public void onClick(View v){ year[0]++; render[0].run(); }});
        render[0].run();
        addSpacer(root,4);
        Button cancel=btn("Cancel",cInput,cAccent);
        cancel.setTextSize(16); cancel.setTypeface(Typeface.DEFAULT_BOLD);
        cancel.setBackground(rippleBg(cInput,28));
        cancel.setLayoutParams(new LinearLayout.LayoutParams(-1,dp(56)));
        cancel.setOnClickListener(new View.OnClickListener(){
            public void onClick(View v){
                dialog.dismiss(); showExportSheet(shown); }});
        root.addView(cancel);
        dialog.show();
    }

    void showExportSheet(final ReportData shown){
        final ReportData r=exportReportFor(shown);
        final Dialog dialog=new Dialog(this);
        dialog.requestWindowFeature(1);
        LinearLayout root=new LinearLayout(this);
        root.setOrientation(1);
        root.setPadding(dp(20),dp(14),dp(20),dp(24));
        GradientDrawable bg=new GradientDrawable();
        bg.setColor(cBg);
        bg.setCornerRadii(new float[]{dp(28),dp(28),dp(28),dp(28),0,0,0,0});
        root.setBackground(bg);
        View handle=new View(this);
        handle.setBackground(roundBg(cBorder,3));
        LinearLayout.LayoutParams hlp=new LinearLayout.LayoutParams(dp(44),dp(5));
        hlp.gravity=Gravity.CENTER_HORIZONTAL;
        hlp.setMargins(0,0,0,dp(14));
        handle.setLayoutParams(hlp);
        root.addView(handle);
        root.addView(tv("Export",26,true,cText));
        addSpacer(root,14);
        // PDF statement (selected; the only format in v3.7, no CSV here)
        LinearLayout pdfCard=hRow();
        pdfCard.setGravity(Gravity.CENTER_VERTICAL);
        pdfCard.setPadding(dp(16),dp(16),dp(16),dp(16));
        pdfCard.setBackground(roundBg(mixColor(cCard,cAccent,dark?0.30f:0.16f),24));
        pdfCard.setLayoutParams(lpM(-1,-2,0,0,0,12));
        pdfCard.setContentDescription("PDF statement, selected");
        LineIconView radio=new LineIconView("radio",cAccent,true);
        radio.setLayoutParams(lpM(dp(28),dp(28),0,0,12,0));
        pdfCard.addView(radio);
        LineIconView doc=new LineIconView("doc",cAccent);
        doc.setLayoutParams(lpM(dp(32),dp(32),0,0,14,0));
        pdfCard.addView(doc);
        LinearLayout pdfText=new LinearLayout(this);
        pdfText.setOrientation(1);
        pdfText.addView(tv("PDF statement",17,true,cText));
        TextView pdfSub=tv("Every transaction of the period with totals, ready to print or share.",
            14,false,cMuted);
        pdfSub.setPadding(0,dp(3),0,0);
        pdfText.addView(pdfSub);
        pdfCard.addView(pdfText,new LinearLayout.LayoutParams(
            0,ViewGroup.LayoutParams.WRAP_CONTENT,1f));
        root.addView(pdfCard);
        // Period row (the month/year selected in Reports)
        LinearLayout periodCard=hRow();
        periodCard.setGravity(Gravity.CENTER_VERTICAL);
        periodCard.setPadding(dp(16),dp(14),dp(16),dp(14));
        periodCard.setBackground(roundBg(cCard,24));
        periodCard.setLayoutParams(lpM(-1,-2,0,0,0,16));
        LineIconView cal=new LineIconView("calendar",cText);
        cal.setLayoutParams(lpM(dp(30),dp(30),0,0,14,0));
        periodCard.addView(cal);
        LinearLayout periodText=new LinearLayout(this);
        periodText.setOrientation(1);
        periodText.addView(tv("Period",16,true,cText));
        TextView periodSub=tv(r.periodLabel+" \u00b7 "
            +Logic.exportRangeSubtitle(r.start,r.endFull)+" \u00b7 "
            +primaryCurrency+" accounts only",14,false,cMuted);
        periodSub.setPadding(0,dp(2),0,0);
        periodText.addView(periodSub);
        periodCard.addView(periodText,new LinearLayout.LayoutParams(
            0,ViewGroup.LayoutParams.WRAP_CONTENT,1f));
        periodCard.addView(tv("\u203a",22,true,cMuted));
        periodCard.setClickable(true);
        periodCard.setContentDescription("Period: "+r.periodLabel
            +". Tap to change.");
        periodCard.setOnClickListener(new View.OnClickListener(){
            public void onClick(View v){
                dialog.dismiss();
                showExportPeriodSheet(shown);
            }});
        root.addView(periodCard);
        // Cancel + Preview
        LinearLayout btnRow=hRow();
        Button cancel=btn("Cancel",cInput,cAccent);
        cancel.setTextSize(16); cancel.setTypeface(Typeface.DEFAULT_BOLD);
        cancel.setBackground(rippleBg(cInput,28));
        LinearLayout.LayoutParams clp=new LinearLayout.LayoutParams(0,dp(56),1f);
        clp.setMargins(0,0,dp(6),0);
        cancel.setLayoutParams(clp);
        cancel.setOnClickListener(new View.OnClickListener(){
            public void onClick(View v){ dialog.dismiss(); }});
        btnRow.addView(cancel);
        Button preview=btn("Preview",cAccent,cOnAccent);
        preview.setTextSize(16); preview.setTypeface(Typeface.DEFAULT_BOLD);
        preview.setBackground(rippleBg(cAccent,28));
        LinearLayout.LayoutParams plp=new LinearLayout.LayoutParams(0,dp(56),1f);
        plp.setMargins(dp(6),0,0,0);
        preview.setLayoutParams(plp);
        preview.setOnClickListener(new View.OnClickListener(){
            public void onClick(View v){
                dialog.dismiss();
                showStatementPreview(r);
            }});
        btnRow.addView(preview);
        root.addView(btnRow);
        dialog.setContentView(root);
        Window window=dialog.getWindow();
        if(window!=null){
            window.setBackgroundDrawable(new ColorDrawable(0));
            window.setLayout(-1,-2);
            window.setGravity(80);
            window.setDimAmount(0.45f);
            window.setWindowAnimations(R.style.SheetAnimation);
        }
        dialog.show();
    }

    void showStatementPreview(final ReportData r){
        final Dialog dialog=new Dialog(this);
        dialog.requestWindowFeature(1);
        LinearLayout root=new LinearLayout(this);
        root.setOrientation(1);
        root.setBackgroundColor(cBg);
        // header: X, Statement + count/range, download
        LinearLayout head=hRow();
        head.setGravity(Gravity.CENTER_VERTICAL);
        head.setPadding(dp(8),dp(10),dp(8),dp(10));
        head.addView(iconBtn("close","Close statement preview",cText,
            new View.OnClickListener(){ public void onClick(View v){
                dialog.dismiss(); }}));
        LinearLayout headText=new LinearLayout(this);
        headText.setOrientation(1);
        headText.setPadding(dp(6),0,dp(6),0);
        headText.addView(tv("Statement",22,true,cText));
        String range=Logic.statementRangeLabel(r.start,statementEndShown(r));
        TextView sub=tv(r.txCount+(r.txCount==1?" transaction":" transactions")
            +" \u00b7 "+range,14,false,cMuted);
        sub.setMaxLines(1); sub.setEllipsize(TextUtils.TruncateAt.END);
        headText.addView(sub);
        head.addView(headText,new LinearLayout.LayoutParams(
            0,ViewGroup.LayoutParams.WRAP_CONTENT,1f));
        head.addView(iconBtn("download","Download statement PDF",cText,
            new View.OnClickListener(){ public void onClick(View v){
                saveReportPdf(r); }}));
        root.addView(head);
        View divider=new View(this);
        divider.setBackgroundColor(cBorder);
        divider.setLayoutParams(new LinearLayout.LayoutParams(-1,1));
        root.addView(divider);
        ScrollView scroll=new ScrollView(this);
        scroll.setFillViewport(true);
        LinearLayout paperWrap=new LinearLayout(this);
        paperWrap.setOrientation(1);
        paperWrap.setPadding(dp(8),dp(14),dp(8),dp(28));
        paperWrap.addView(statementPaperView(r));
        scroll.addView(paperWrap);
        root.addView(scroll,new LinearLayout.LayoutParams(-1,0,1f));
        dialog.setContentView(root);
        Window window=dialog.getWindow();
        if(window!=null){
            window.setBackgroundDrawable(new ColorDrawable(cBg));
            window.setLayout(-1,-1);
            window.setDimAmount(0f);
        }
        dialog.show();
    }

    // Native preview mirroring the PDF statement (white paper in both themes).
    View statementPaperView(ReportData r){
        final int ink=0xFF1A1A1A, muted=0xFF666666;
        LinearLayout paper=new LinearLayout(this);
        paper.setOrientation(1);
        paper.setBackground(roundBg(0xFFFFFFFF,6));
        paper.setElevation(dp(3));
        paper.setPadding(dp(14),dp(18),dp(14),dp(16));
        String range=Logic.statementRangeLabel(r.start,statementEndShown(r));
        // Hisaab left, Statement + range right
        LinearLayout top=hRow(); top.setGravity(Gravity.TOP);
        ImageView logo=logoView(30);
        logo.setLayoutParams(lpM(dp(30),dp(30),0,0,8,0));
        top.addView(logo);
        TextView brand=tv("Hisaab",18,true,ink);
        brand.setPadding(0,dp(3),0,0);
        top.addView(brand,new LinearLayout.LayoutParams(
            0,ViewGroup.LayoutParams.WRAP_CONTENT,1f));
        LinearLayout right=new LinearLayout(this);
        right.setOrientation(1);
        TextView st=tv("Statement",18,true,ink); st.setGravity(Gravity.END);
        right.addView(st);
        TextView rg=tv(range,11,false,muted); rg.setGravity(Gravity.END);
        right.addView(rg);
        top.addView(right);
        paper.addView(top);
        View rule=new View(this);
        rule.setBackgroundColor(ink);
        rule.setLayoutParams(lpM(-1,dp(2),0,10,0,10));
        paper.addView(rule);
        // Profile | Accounts | Generated on
        LinearLayout meta=hRow(); meta.setGravity(Gravity.TOP);
        String generated=new SimpleDateFormat("MMM d, yyyy h:mm a",Locale.US)
            .format(new Date());
        String[][] metaCols={
            {"Profile",profileName},
            {"Accounts",primaryCurrency+" accounts"},
            {"Generated on",generated}};
        float[] metaWeights={1f,1f,1.3f};
        for(int i=0;i<metaCols.length;i++){
            LinearLayout col=new LinearLayout(this);
            col.setOrientation(1);
            col.addView(tv(metaCols[i][0],10,false,muted));
            TextView val=tv(metaCols[i][1],12,true,ink);
            val.setMaxLines(1); val.setEllipsize(TextUtils.TruncateAt.END);
            val.setPadding(0,dp(2),dp(6),0);
            col.addView(val);
            meta.addView(col,new LinearLayout.LayoutParams(
                0,ViewGroup.LayoutParams.WRAP_CONTENT,metaWeights[i]));
        }
        paper.addView(meta);
        addSpacer(paper,12);
        // summary strip
        LinearLayout strip=hRow();
        strip.setPadding(dp(12),dp(10),dp(12),dp(10));
        strip.setBackground(roundBg(0xFFF2F2F2,10));
        String[] sumLabels={"Income","Expense","Net","Transactions"};
        String[] sumValues={
            plainMoney(primaryCurrency,r.income),
            plainMoney(primaryCurrency,r.expense),
            plainMoney(primaryCurrency,r.net),
            String.valueOf(r.txCount)};
        int[] sumColors={0xFF1B7A43,0xFFB3261E,ink,ink};
        for(int i=0;i<sumLabels.length;i++){
            LinearLayout col=new LinearLayout(this);
            col.setOrientation(1);
            TextView sumLabel=tv(sumLabels[i],10,false,muted);
            sumLabel.setMaxLines(1);
            sumLabel.setAutoSizeTextTypeUniformWithConfiguration(8,10,1,2);
            col.addView(sumLabel);
            TextView val=tv(sumValues[i],13,true,sumColors[i]);
            val.setMaxLines(1); val.setEllipsize(TextUtils.TruncateAt.END);
            val.setAutoSizeTextTypeUniformWithConfiguration(9,13,1,2);
            val.setPadding(0,dp(2),dp(4),0);
            col.addView(val);
            strip.addView(col,new LinearLayout.LayoutParams(
                0,ViewGroup.LayoutParams.WRAP_CONTENT,1f));
        }
        paper.addView(strip);
        // month sections + table
        LinkedHashMap<String,ArrayList<Tx>> months=statementMonths(r);
        if(months.isEmpty()){
            addSpacer(paper,16);
            paper.addView(tv("No transactions in this period.",12,false,muted));
        }
        for(Map.Entry<String,ArrayList<Tx>> e:months.entrySet()){
            addSpacer(paper,16);
            double[] mt=statementMonthTotals(e.getValue());
            LinearLayout mh=hRow(); mh.setGravity(Gravity.BOTTOM);
            mh.addView(tv(Logic.txGroupLabel(e.getKey(),"Monthly",today()),
                13,true,ink),new LinearLayout.LayoutParams(
                0,ViewGroup.LayoutParams.WRAP_CONTENT,1f));
            TextView inc=tv("+ "+plainMoney(primaryCurrency,mt[0]),
                11,false,0xFF1B7A43);
            inc.setMaxLines(1);
            mh.addView(inc);
            TextView exp=tv("  "+plainMoney(primaryCurrency,mt[1])+"\u2212",
                11,false,0xFFB3261E);
            exp.setMaxLines(1);
            mh.addView(exp);
            paper.addView(mh);
            addSpacer(paper,6);
            paper.addView(statementTableHeader(ink,muted));
            for(Tx t:e.getValue()){
                paper.addView(statementTableRow(r,t,ink,muted));
                View line=new View(this);
                line.setBackgroundColor(0xFFE8E8E8);
                line.setLayoutParams(new LinearLayout.LayoutParams(-1,1));
                paper.addView(line);
            }
        }
        addSpacer(paper,22);
        paper.addView(tv("A personal record made with Hisaab. Not a bank statement or a tax document.",
            9,false,muted));
        return paper;
    }

    LinearLayout statementTableHeader(int ink,int muted){
        LinearLayout row=hRow();
        row.setPadding(dp(4),dp(5),dp(4),dp(5));
        row.setBackgroundColor(0xFFEEEEEE);
        String[] heads={"Date","Description","Category","Account","Amount"};
        float[] weights={1.0f,1.35f,1.1f,0.9f,1.25f};
        for(int i=0;i<heads.length;i++){
            TextView h=tv(heads[i],11,true,ink);
            h.setMaxLines(1); h.setEllipsize(TextUtils.TruncateAt.END);
            h.setAutoSizeTextTypeUniformWithConfiguration(8,11,1,2);
            if(i==heads.length-1) h.setGravity(Gravity.END);
            row.addView(h,new LinearLayout.LayoutParams(
                0,ViewGroup.LayoutParams.WRAP_CONTENT,weights[i]));
        }
        return row;
    }

    LinearLayout statementTableRow(ReportData r,Tx t,int ink,int muted){
        LinearLayout row=hRow();
        row.setPadding(dp(4),dp(6),dp(4),dp(6));
        Category cat=categoryById(t.categoryId);
        String[] cells={
            Logic.statementDate(t.date),
            txDisplayName(t),
            cat==null?"\u2014":cat.name,
            txStatementAccount(t),
            statementAmountText(primaryCurrency,txStatementAmount(t))};
        float[] weights={1.0f,1.35f,1.1f,0.9f,1.25f};
        for(int i=0;i<cells.length;i++){
            boolean amt=i==cells.length-1;
            TextView c=tv(cells[i],11,amt,amt?statementAmountColor(t):ink);
            c.setMaxLines(1); c.setEllipsize(TextUtils.TruncateAt.END);
            c.setAutoSizeTextTypeUniformWithConfiguration(8,11,1,2);
            c.setPadding(0,0,dp(4),0);
            if(amt){ c.setGravity(Gravity.END); c.setPadding(0,0,0,0); }
            row.addView(c,new LinearLayout.LayoutParams(
                0,ViewGroup.LayoutParams.WRAP_CONTENT,weights[i]));
        }
        return row;
    }

    void saveReportPdf(ReportData r){
        pendingPdfReport=r;
        Intent intent=new Intent(Intent.ACTION_CREATE_DOCUMENT);
        intent.addCategory(Intent.CATEGORY_OPENABLE);
        intent.setType("application/pdf");
        intent.putExtra(Intent.EXTRA_TITLE,r.filename);
        try{ startActivityForResult(intent,REQ_REPORT_PDF); }
        catch(Exception e){ pendingPdfReport=null; toast("No app available to save the PDF"); }
    }

    float pdfAmountWidth(Paint p,String cur,double amt){
        String num=Logic.formatAmount(Math.abs(amt),prefDecimals);
        float w=p.measureText(num)+6;
        if(amt<0) w+=p.measureText("-");
        if("SAR".equals(cur)) w+=p.getTextSize()*0.92f;
        else if("AED".equals(cur)) w+=p.getTextSize()*1.0f;
        else w+=p.measureText(symbol(cur)+" ");
        return w;
    }
    // Draws amount with x as left edge; returns width. Saudi/UAE signs drawn as paths.
    float drawPdfAmount(Canvas cv,Paint p,String cur,double amt,float x,float y){
        float startX=x;
        int oldColor=p.getColor();
        if(amt<0){ cv.drawText("-",x,y,p); x+=p.measureText("-"); }
        if("SAR".equals(cur)){
            float h=p.getTextSize()*0.92f, w=h*1124.14f/1256.39f;
            cv.save(); cv.translate(x,y-h*0.88f);
            Paint fill=new Paint(Paint.ANTI_ALIAS_FLAG);
            fill.setColor(oldColor); fill.setStyle(Paint.Style.FILL);
            cv.drawPath(svgPath(SAR_PATH_1,w/1124.14f,h/1256.39f),fill);
            cv.drawPath(svgPath(SAR_PATH_2,w/1124.14f,h/1256.39f),fill);
            cv.restore(); x+=w+4;
        }else if("AED".equals(cur)){
            float h=p.getTextSize()*0.92f, w=h*1.08f;
            Paint stroke=new Paint(Paint.ANTI_ALIAS_FLAG);
            stroke.setColor(oldColor); stroke.setStyle(Paint.Style.STROKE);
            stroke.setStrokeWidth(Math.max(1.2f,h*0.11f));
            stroke.setStrokeCap(Paint.Cap.ROUND);
            float top=y-h*0.88f;
            Path path=new Path();
            path.moveTo(x+w*0.24f,top);
            path.lineTo(x+w*0.52f,top);
            path.cubicTo(x+w*0.78f,top+h*0.08f,x+w*0.78f,top+h*0.92f,x+w*0.52f,top+h);
            path.lineTo(x+w*0.24f,top+h); path.close();
            cv.drawPath(path,stroke);
            cv.drawLine(x+w*0.04f,top+h*0.38f,x+w*0.96f,top+h*0.38f,stroke);
            cv.drawLine(x+w*0.04f,top+h*0.62f,x+w*0.96f,top+h*0.62f,stroke);
            x+=w+4;
        }else{
            String sym=symbol(cur)+" ";
            cv.drawText(sym,x,y,p); x+=p.measureText(sym);
        }
        cv.drawText(Logic.formatAmount(Math.abs(amt),prefDecimals),x,y,p);
        return pdfAmountWidth(p,cur,amt)+(x-startX>0?0:0);
    }
    String pdfClip(Paint p,String s,float maxW){
        if(s==null) return "";
        if(p.measureText(s)<=maxW) return s;
        while(s.length()>1&&p.measureText(s+"…")>maxW) s=s.substring(0,s.length()-1);
        return s+"…";
    }

    // Statement-style signed amount, right-aligned at rightX:
    // "+ <sign> 800.00" / "<sign> 300.00-" (Saudi sign drawn as a path).
    float pdfStatementAmountWidth(Paint p,String cur,double signed){
        float w=pdfAmountWidth(p,cur,Math.abs(signed));
        if(signed>0) w+=p.measureText("+ ");
        else if(signed<0) w+=p.measureText("\u2212");
        return w;
    }
    void drawPdfStatementAmount(Canvas cv,Paint p,String cur,double signed,
            float rightX,float y){
        float w=pdfStatementAmountWidth(p,cur,signed);
        float x=rightX-w;
        if(signed>0){ cv.drawText("+ ",x,y,p); x+=p.measureText("+ "); }
        drawPdfAmount(cv,p,cur,Math.abs(signed),x,y);
        if(signed<0) cv.drawText("\u2212",rightX-p.measureText("\u2212"),y,p);
    }

    void writeReportPdf(Uri uri,ReportData r){
        android.graphics.pdf.PdfDocument doc=new android.graphics.pdf.PdfDocument();
        try{
            final int W=595,H=842,M=42;
            final float bottom=H-52;
            final float firstHeaderH=152, laterHeaderH=40;
            final float monthHeadH=22, tableHeadH=20, rowH=16.5f;
            final int ink=0xFF1A1A1A, mutedCol=0xFF666666;
            Paint title=new Paint(Paint.ANTI_ALIAS_FLAG);
            title.setColor(ink); title.setTextSize(16);
            title.setTypeface(Typeface.DEFAULT_BOLD);
            Paint stmtTitle=new Paint(Paint.ANTI_ALIAS_FLAG);
            stmtTitle.setColor(ink); stmtTitle.setTextSize(18);
            stmtTitle.setTypeface(Typeface.DEFAULT_BOLD);
            Paint head=new Paint(Paint.ANTI_ALIAS_FLAG);
            head.setColor(ink); head.setTextSize(11.5f);
            head.setTypeface(Typeface.DEFAULT_BOLD);
            Paint body=new Paint(Paint.ANTI_ALIAS_FLAG);
            body.setColor(ink); body.setTextSize(10);
            Paint bold=new Paint(body); bold.setTypeface(Typeface.DEFAULT_BOLD);
            Paint small=new Paint(Paint.ANTI_ALIAS_FLAG);
            small.setColor(mutedCol); small.setTextSize(9);
            Paint labelPaint=new Paint(Paint.ANTI_ALIAS_FLAG);
            labelPaint.setColor(mutedCol); labelPaint.setTextSize(8.5f);
            Paint line=new Paint(); line.setColor(0xFFE3E3E3);
            line.setStrokeWidth(0.7f);
            Paint rule=new Paint(); rule.setColor(ink); rule.setStrokeWidth(1.4f);
            Paint stripFill=new Paint(Paint.ANTI_ALIAS_FLAG);
            stripFill.setColor(0xFFF2F2F2);
            Paint tableHeadFill=new Paint(); tableHeadFill.setColor(0xFFEEEEEE);
            String range=Logic.statementRangeLabel(r.start,statementEndShown(r));
            String generated=new SimpleDateFormat("MMM d, yyyy h:mm a",Locale.US)
                .format(new Date());
            LinkedHashMap<String,ArrayList<Tx>> months=statementMonths(r);
            // ---- pass 1: count pages with the same heights used to draw ----
            int pages=1;
            {
                float y=M+firstHeaderH;
                if(months.isEmpty()){
                    y+=rowH;
                }
                for(Map.Entry<String,ArrayList<Tx>> e:months.entrySet()){
                    if(y+monthHeadH+tableHeadH+rowH>bottom){
                        pages++; y=M+laterHeaderH;
                    }
                    y+=monthHeadH+tableHeadH;
                    for(int i=0;i<e.getValue().size();i++){
                        if(y+rowH>bottom){
                            pages++; y=M+laterHeaderH+tableHeadH;
                        }
                        y+=rowH;
                    }
                }
            }
            // ---- pass 2: draw ----
            int page=0;
            android.graphics.pdf.PdfDocument.Page pg=doc.startPage(
                new android.graphics.pdf.PdfDocument.PageInfo.Builder(W,H,1).create());
            Canvas cv=pg.getCanvas();
            cv.drawColor(0xFFFFFFFF);
            float y=drawStatementFirstHeader(cv,r,W,M,range,generated,
                title,stmtTitle,body,bold,small,labelPaint,rule,stripFill);
            // local page-break helper via arrays (Java 8 anonymous-free)
            final android.graphics.pdf.PdfDocument.Page[] pgRef={pg};
            final Canvas[] cvRef={cv};
            final int[] pageRef={page};
            final float[] yRef={y};
            // (page breaks are handled inline below with these refs)
            if(months.isEmpty()){
                cvRef[0].drawText("No transactions in this period.",M,yRef[0]+12,body);
                yRef[0]+=rowH;
            }
            for(Map.Entry<String,ArrayList<Tx>> e:months.entrySet()){
                if(yRef[0]+monthHeadH+tableHeadH+rowH>bottom){
                    drawStatementFooter(cvRef[0],W,H,M,pageRef[0]+1,pages,small);
                    doc.finishPage(pgRef[0]);
                    pageRef[0]++;
                    pgRef[0]=doc.startPage(new android.graphics.pdf.PdfDocument
                        .PageInfo.Builder(W,H,pageRef[0]+1).create());
                    cvRef[0]=pgRef[0].getCanvas();
                    cvRef[0].drawColor(0xFFFFFFFF);
                    yRef[0]=drawStatementLaterHeader(cvRef[0],W,M,range,
                        title,small,rule);
                }
                // month heading + income/expense subtotal
                double[] mt=statementMonthTotals(e.getValue());
                cvRef[0].drawText(Logic.txGroupLabel(e.getKey(),"Monthly",today()),
                    M,yRef[0]+16,head);
                Paint expPaint=new Paint(small); expPaint.setColor(0xFFB3261E);
                Paint incPaint=new Paint(small); incPaint.setColor(0xFF1B7A43);
                float expW=pdfStatementAmountWidth(expPaint,primaryCurrency,-mt[1]);
                drawPdfStatementAmount(cvRef[0],expPaint,primaryCurrency,-mt[1],
                    W-M,yRef[0]+16);
                drawPdfStatementAmount(cvRef[0],incPaint,primaryCurrency,mt[0],
                    W-M-expW-14,yRef[0]+16);
                yRef[0]+=monthHeadH;
                drawStatementTableHeader(cvRef[0],W,M,yRef[0],bold,tableHeadFill);
                yRef[0]+=tableHeadH;
                for(Tx t:e.getValue()){
                    if(yRef[0]+rowH>bottom){
                        drawStatementFooter(cvRef[0],W,H,M,pageRef[0]+1,pages,small);
                        doc.finishPage(pgRef[0]);
                        pageRef[0]++;
                        pgRef[0]=doc.startPage(new android.graphics.pdf.PdfDocument
                            .PageInfo.Builder(W,H,pageRef[0]+1).create());
                        cvRef[0]=pgRef[0].getCanvas();
                        cvRef[0].drawColor(0xFFFFFFFF);
                        yRef[0]=drawStatementLaterHeader(cvRef[0],W,M,range,
                            title,small,rule);
                        drawStatementTableHeader(cvRef[0],W,M,yRef[0],bold,
                            tableHeadFill);
                        yRef[0]+=tableHeadH;
                    }
                    float baseline=yRef[0]+12;
                    Category cat=categoryById(t.categoryId);
                    cvRef[0].drawText(Logic.statementDate(t.date),M,baseline,body);
                    cvRef[0].drawText(pdfClip(body,txDisplayName(t),150),
                        M+68,baseline,body);
                    cvRef[0].drawText(pdfClip(body,cat==null?"\u2014":cat.name,100),
                        M+228,baseline,body);
                    cvRef[0].drawText(pdfClip(body,txStatementAccount(t),102),
                        M+338,baseline,body);
                    Paint amtPaint=new Paint(body);
                    amtPaint.setColor(statementAmountColor(t));
                    drawPdfStatementAmount(cvRef[0],amtPaint,primaryCurrency,
                        txStatementAmount(t),W-M,baseline);
                    cvRef[0].drawLine(M,yRef[0]+15,W-M,yRef[0]+15,line);
                    yRef[0]+=rowH;
                }
            }
            drawStatementFooter(cvRef[0],W,H,M,pageRef[0]+1,pages,small);
            doc.finishPage(pgRef[0]);
            OutputStream os=getContentResolver().openOutputStream(uri);
            if(os==null) throw new IOException("Could not open file");
            doc.writeTo(os); os.close();
            toast("Statement saved as PDF");
        }catch(Exception e){
            toast("Could not save PDF");
        }finally{
            doc.close();
        }
    }

    float drawStatementFirstHeader(Canvas cv,ReportData r,int W,int M,
            String range,String generated,Paint title,Paint stmtTitle,
            Paint body,Paint bold,Paint small,Paint labelPaint,Paint rule,
            Paint stripFill){
        Bitmap logo=logoBitmap(30);
        if(logo!=null) cv.drawBitmap(logo,M,M,body);
        cv.drawText("Hisaab",M+(logo!=null?38:0),M+22,title);
        String st="Statement";
        cv.drawText(st,W-M-stmtTitle.measureText(st),M+22,stmtTitle);
        cv.drawText(range,W-M-small.measureText(range),M+38,small);
        cv.drawLine(M,M+48,W-M,M+48,rule);
        String[][] meta={
            {"Profile",profileName},
            {"Accounts",primaryCurrency+" accounts"},
            {"Generated on",generated}};
        float[] metaX={M,M+180,M+360};
        for(int i=0;i<meta.length;i++){
            cv.drawText(meta[i][0],metaX[i],M+64,labelPaint);
            cv.drawText(pdfClip(bold,meta[i][1],i==2?150:165),
                metaX[i],M+79,bold);
        }
        // summary strip: Income / Expense / Net / Transactions
        float stripTop=M+90, stripH=46;
        cv.drawRoundRect(new RectF(M,stripTop,W-M,stripTop+stripH),8,8,stripFill);
        String[] labels={"Income","Expense","Net","Transactions"};
        double[] vals={r.income,r.expense,r.net,Double.NaN};
        int[] colors={0xFF1B7A43,0xFFB3261E,0xFF1A1A1A,0xFF1A1A1A};
        float colW=(W-2*M)/4f;
        Paint valPaint=new Paint(bold); valPaint.setTextSize(11.5f);
        for(int i=0;i<labels.length;i++){
            float x=M+i*colW+12;
            cv.drawText(labels[i],x,stripTop+16,labelPaint);
            valPaint.setColor(colors[i]);
            if(i==3){
                cv.drawText(String.valueOf(r.txCount),x,stripTop+34,valPaint);
            }else{
                drawPdfAmount(cv,valPaint,primaryCurrency,vals[i],x,stripTop+34);
            }
        }
        return M+152;
    }

    float drawStatementLaterHeader(Canvas cv,int W,int M,String range,
            Paint title,Paint small,Paint rule){
        Bitmap logo=logoBitmap(22);
        if(logo!=null) cv.drawBitmap(logo,M,M-4,small);
        Paint t=new Paint(title); t.setTextSize(13);
        cv.drawText("Hisaab",M+(logo!=null?28:0),M+13,t);
        String right="Statement \u00b7 "+range;
        cv.drawText(right,W-M-small.measureText(right),M+13,small);
        cv.drawLine(M,M+22,W-M,M+22,rule);
        return M+40;
    }

    void drawStatementTableHeader(Canvas cv,int W,int M,float y,Paint bold,
            Paint fill){
        cv.drawRect(M,y,W-M,y+18,fill);
        Paint h=new Paint(bold); h.setTextSize(10);
        cv.drawText("Date",M+2,y+13,h);
        cv.drawText("Description",M+68,y+13,h);
        cv.drawText("Category",M+228,y+13,h);
        cv.drawText("Account",M+338,y+13,h);
        String amt="Amount";
        cv.drawText(amt,W-M-h.measureText(amt),y+13,h);
    }

    void drawStatementFooter(Canvas cv,int W,int H,int M,int page,int pages,
            Paint small){
        Paint f=new Paint(small); f.setTextSize(8);
        cv.drawText("A personal record made with Hisaab. Not a bank statement or a tax document.",
            M,H-28,f);
        String pg="Page "+page+" of "+pages;
        cv.drawText(pg,W-M-f.measureText(pg),H-28,f);
    }


    void showProfileSheet() {
        char c;
        Dialog dialog = new Dialog(this);
        dialog.requestWindowFeature(1);
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setPadding(dp(20), dp(14), dp(20), dp(24));
        GradientDrawable gradientDrawable = new GradientDrawable();
        gradientDrawable.setColor(this.cBg);
        gradientDrawable.setCornerRadii(new float[]{dp(28), dp(28), dp(28), dp(28), 0.0f, 0.0f, 0.0f, 0.0f});
        linearLayout.setBackground(gradientDrawable);
        LinearLayout linearLayoutHRow = hRow();
        linearLayoutHRow.addView(new View(this), new LinearLayout.LayoutParams(0, 1, 1.0f));
        Button buttonBtn = btn("✕", 0, this.cText);
        buttonBtn.setTextSize(18.0f);
        buttonBtn.setOnClickListener(new View.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.152
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                dialog.dismiss();
            }
        });
        linearLayoutHRow.addView(buttonBtn);
        linearLayout.addView(linearLayoutHRow);
        addSpacer(linearLayout, 4);
        LinearLayout linearLayoutHRow2 = hRow();
        final String[] strArr = {"system", "light", "dark"};
        String[] strArr2 = {"System", "Light", "Dark"};
        int i = 0;
        while (i < 3) {
            final String str = strArr[i];
            boolean zEquals = str.equals(this.themePref);
            Button buttonBtn2 = btn(strArr2[i], zEquals ? this.cAccent : this.cInput, zEquals ? this.cOnAccent : this.cMuted);
            buttonBtn2.setTextSize(15.0f);
            buttonBtn2.setPadding(dp(6), dp(13), dp(6), dp(13));
            buttonBtn2.setBackground(rippleBg(zEquals ? this.cAccent : this.cInput, 18));
            buttonBtn2.setOnClickListener(new View.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.154
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    if (!str.equals(MainActivity.this.themePref)) {
                        MainActivity.this.themePref = str;
                        MainActivity.this.save();
                        dialog.dismiss();
                        MainActivity.this.recreate();
                    }
                }
            });
            LinearLayout.LayoutParams layoutParams2 = new LinearLayout.LayoutParams(0, -2, 1.0f);
            layoutParams2.setMargins(i == 0 ? 0 : dp(4), 0, i == 2 ? 0 : dp(4), 0);
            linearLayoutHRow2.addView(buttonBtn2, layoutParams2);
            i++;
        }
        linearLayout.addView(linearLayoutHRow2);
        addSpacer(linearLayout, 18);
        linearLayout.addView(tv("Shortcuts", 18, true, this.cText));
        char c2 = '\n';
        addSpacer(linearLayout, 10);
        ArrayList arrayList = new ArrayList();
        if (this.prefScHide) {
            arrayList.add(new String[]{this.hideAmounts ? "Show amounts" : "Hide amounts", "◎", "hide"});
        }
        if (this.prefScBackup) {
            arrayList.add(new String[]{"Data & Backup", "⇄", "backup"});
        }
        if (this.prefScExport) {
            arrayList.add(new String[]{"Export", "↗", "export"});
        }
        if (this.prefScCustomize) {
            arrayList.add(new String[]{"Customize", "☰", "customize"});
        }
        if (arrayList.isEmpty()) {
            linearLayout.addView(tv("No shortcuts chosen. Turn some on in Settings → Profile shortcuts.", 13, false, this.cMuted));
            addSpacer(linearLayout, 10);
        }
        for (int i2 = 0; i2 < arrayList.size(); i2 += 2) {
            LinearLayout linearLayoutHRow3 = hRow();
            int i3 = 0;
            while (i3 < 2) {
                int i4 = i2 + i3;
                if (i4 >= arrayList.size()) {
                    linearLayoutHRow3.addView(new View(this), new LinearLayout.LayoutParams(0, 1, 1.0f));
                    c = c2;
                } else {
                    final String str2 = ((String[]) arrayList.get(i4))[2];
                    LinearLayout linearLayout4 = new LinearLayout(this);
                    linearLayout4.setOrientation(1);
                    linearLayout4.setPadding(dp(16), dp(14), dp(16), dp(14));
                    linearLayout4.setElevation(dp(1));
                    makeTappable(linearLayout4, this.cCard, 20);
                    linearLayout4.addView(tv(((String[]) arrayList.get(i4))[1], 20, true, this.cAccent));
                    addSpacer(linearLayout4, 10);
                    linearLayout4.addView(tv(((String[]) arrayList.get(i4))[0], 16, true, this.cText));
                    linearLayout4.setOnClickListener(new View.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.155
                        @Override // android.view.View.OnClickListener
                        public void onClick(View view) {
                            dialog.dismiss();
                            if (!"hide".equals(str2)) {
                                if (!"backup".equals(str2)) {
                                    if (!"export".equals(str2)) {
                                        MainActivity.this.openSettings("customize");
                                        return;
                                    } else {
                                        MainActivity.this.shareCsv();
                                        return;
                                    }
                                }
                                MainActivity.this.openSettings("data");
                                return;
                            }
                            MainActivity.this.hideAmounts = !MainActivity.this.hideAmounts;
                            MainActivity.this.save();
                            MainActivity.this.show(MainActivity.this.screen);
                        }
                    });
                    LinearLayout.LayoutParams layoutParams3 = new LinearLayout.LayoutParams(0, -2, 1.0f);
                    c = '\n';
                    layoutParams3.setMargins(i3 == 0 ? 0 : dp(5), 0, i3 == 0 ? dp(5) : 0, 10);
                    linearLayout4.setLayoutParams(layoutParams3);
                    linearLayoutHRow3.addView(linearLayout4);
                }
                i3++;
                c2 = c;
            }
            linearLayout.addView(linearLayoutHRow3);
        }
        LinearLayout linearLayout5 = new LinearLayout(this);
        linearLayout5.setOrientation(0);
        linearLayout5.setGravity(16);
        linearLayout5.setPadding(dp(18), dp(16), dp(18), dp(16));
        linearLayout5.setElevation(dp(1));
        makeTappable(linearLayout5, this.cCard, 20);
        linearLayout5.addView(tv("⚙", 20, true, this.cText));
        linearLayout5.addView(tv("   Settings", 17, true, this.cText));
        linearLayout5.setOnClickListener(new View.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.156
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                dialog.dismiss();
                MainActivity.this.openSettings(null);
            }
        });
        if (this.prefScSettings) {
            linearLayout.addView(linearLayout5);
        }
        dialog.setContentView(linearLayout);
        Window window = dialog.getWindow();
        if (window != null) {
            window.setBackgroundDrawable(new ColorDrawable(0));
            window.setLayout(-1, -2);
            window.setGravity(80);
            window.setDimAmount(0.45f);
            window.setWindowAnimations(R.style.SheetAnimation);
        }
        dialog.show();
    }

    // Full-app theme picker with preview swatches (v3.3)
    LinearLayout themePickerGrid(final Runnable afterPick){
        // preview colors per theme: bg, accent, tint (light)
        java.util.HashMap<String,int[]> prev=new java.util.HashMap<String,int[]>();
        prev.put("peach",new int[]{0xFFFFF6EE,0xFF8A4B2A,0xFFFAD9C8});
        prev.put("teal",new int[]{0xFFF0FAF8,0xFF0B7285,0xFFD3F2EC});
        prev.put("midnight",new int[]{0xFFF2F4FA,0xFF2B3A67,0xFFDCE4F7});
        prev.put("rose",new int[]{0xFFFFF4F6,0xFFC2255C,0xFFFBDCE0});
        prev.put("forest",new int[]{0xFFF3F8F0,0xFF2B7A3D,0xFFD3F2D8});
        prev.put("royal",new int[]{0xFFF2F5FF,0xFF3B5BDB,0xFFDCE4FF});
        prev.put("sand",new int[]{0xFFFAF6EC,0xFF9A7B1E,0xFFF3E8C8});
        prev.put("lavender",new int[]{0xFFF7F3FF,0xFF7048E8,0xFFE9E2FF});
        LinearLayout grid=new LinearLayout(this); grid.setOrientation(LinearLayout.VERTICAL);
        for(int r0=0;r0<2;r0++){
            LinearLayout row=hRow();
            for(int c0=0;c0<4;c0++){
                final String key=Logic.THEMES[r0*4+c0][0];
                String label=Logic.THEMES[r0*4+c0][1];
                boolean sel=key.equals(Logic.normalizeTheme(accentPref));
                int[] cols=prev.get(key);
                LinearLayout tile=new LinearLayout(this); tile.setOrientation(LinearLayout.VERTICAL);
                tile.setGravity(Gravity.CENTER);
                tile.setPadding(dp(6),dp(10),dp(6),dp(10));
                GradientDrawable tbg=roundBg(cols[0],16);
                tbg.setStroke(dp(sel?3:1),sel?cols[1]:cBorder);
                tile.setBackground(tbg);
                tile.setElevation(dp(1));
                LinearLayout dots=hRow(); dots.setGravity(Gravity.CENTER);
                for(int dcol:cols){
                    TextView dot=tv("\u25cf",16,false,dcol);
                    dot.setPadding(dp(1),0,dp(1),0);
                    dots.addView(dot);
                }
                tile.addView(dots);
                TextView lab=tv((sel?"\u2713 ":"")+label,12,sel,0xFF2B2118);
                lab.setGravity(Gravity.CENTER);
                tile.addView(lab);
                tile.setContentDescription(label+" theme"+(sel?", selected":""));
                tile.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){
                    accentPref=key; save();
                    if(afterPick!=null) afterPick.run(); else recreate();
                }});
                LinearLayout.LayoutParams tlp=new LinearLayout.LayoutParams(0,
                    ViewGroup.LayoutParams.WRAP_CONTENT,1f);
                tlp.setMargins(c0==0?0:dp(4),0,c0==3?0:dp(4),8);
                tile.setLayoutParams(tlp);
                row.addView(tile);
            }
            grid.addView(row);
        }
        return grid;
    }
    void showCustomizeDialog() {
        LinearLayout linearLayout = new LinearLayout(this);
        boolean z = true;
        linearLayout.setOrientation(1);
        linearLayout.setPadding(dp(18), dp(8), dp(18), dp(6));
        linearLayout.addView(tv("Main currency", 14, true, this.cText));
        linearLayout.addView(tv("Your preferred currency, shown big on Home and Reports.", 12, false, this.cMuted));
        addSpacer(linearLayout, 8);
        final AlertDialog[] alertDialogArr = new AlertDialog[1];
        final String[] strArr = {this.primaryCurrency};
        linearLayout.addView(currencyButton(strArr, new Runnable() { // from class: com.tracker.hisaab.MainActivity.157
            @Override // java.lang.Runnable
            public void run() {
                MainActivity.this.setMainCurrency(strArr[0]);
                if (alertDialogArr[0] != null) {
                    alertDialogArr[0].dismiss();
                }
                MainActivity.this.show(MainActivity.this.screen);
                MainActivity.this.toast("Main currency: " + Currencies.label(MainActivity.this.primaryCurrency));
            }
        }));
        addSpacer(linearLayout, 14);
        linearLayout.addView(tv("Theme", 14, true, this.cText));
        linearLayout.addView(tv("A full colour palette for the whole app.", 12, false, this.cMuted));
        addSpacer(linearLayout, 8);
        linearLayout.addView(themePickerGrid(new Runnable() { public void run() {
            if (alertDialogArr[0] != null) alertDialogArr[0].dismiss();
            recreate();
        }}));
        addSpacer(linearLayout, 14);
        String[][] strArr3 = {new String[]{"Accounts", "Accounts"}, new String[]{"Budgets", "Budgets"}, new String[]{"Savings goals", "Goals"}, new String[]{"Templates", "Templates"}, new String[]{"Loans", "Loans"}, new String[]{"Categories, exchange rate & more", "Settings:manage"}};
        for (int i2 = 0; i2 < 6; i2++) {
            final String[] strArr4 = strArr3[i2];
            Button buttonBtn2 = btn(strArr4[0], this.cInput, this.cText);
            buttonBtn2.setGravity(8388627);
            buttonBtn2.setPadding(dp(14), dp(12), dp(14), dp(12));
            buttonBtn2.setBackground(rippleBg(this.cInput, 14));
            buttonBtn2.setOnClickListener(new View.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.159
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    if (alertDialogArr[0] != null) {
                        alertDialogArr[0].dismiss();
                    }
                    if (!strArr4[1].startsWith("Settings:")) {
                        MainActivity.this.screen = strArr4[1];
                        MainActivity.this.show(MainActivity.this.screen);
                        return;
                    }
                    MainActivity.this.openSettings(strArr4[1].substring(9));
                }
            });
            linearLayout.addView(buttonBtn2);
            addSpacer(linearLayout, 8);
        }
        alertDialogArr[0] = builder().setTitle("Customize").setView(linearLayout).setNegativeButton("Close", (DialogInterface.OnClickListener) null).show();
    }

    void openProfileFromHeader() {
        this.profileReturnScreen = this.screen;
        openSettings("profile");
        // openSettings must not lose the return target
        if (this.profileReturnScreen == null) this.profileReturnScreen = "Home";
    }

    void openSettings(String str) {
        if (!"profile".equals(str)) this.profileReturnScreen = null;
        this.navStack.clear();
        this.navDirection = str != null ? 1 : 0;
        this.settingsSection = str;
        this.screen = "Settings";
        show(this.screen);
    }

    LinearLayout settingsHeader(String str, final boolean z) {
        LinearLayout linearLayoutHRow = hRow();
        linearLayoutHRow.setPadding(0, dp(4), 0, dp(14));
        Button buttonBtn = btn("←", 0, this.cText);
        buttonBtn.setTextSize(24.0f);
        buttonBtn.setPadding(dp(4), dp(2), dp(14), dp(2));
        buttonBtn.setContentDescription(z ? "Back to Settings" : "Back");
        buttonBtn.setOnClickListener(new View.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.160
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.navDirection = -1;
                if (!z) {
                    MainActivity.this.settingsSection = null;
                    MainActivity.this.navStack.clear();
                    MainActivity.this.show("Home");
                } else if (MainActivity.this.profileReturnScreen != null
                        && "profile".equals(MainActivity.this.settingsSection)) {
                    String ret = MainActivity.this.profileReturnScreen;
                    MainActivity.this.profileReturnScreen = null;
                    MainActivity.this.settingsSection = null;
                    MainActivity.this.show(ret);
                } else {
                    MainActivity.this.settingsSection = null;
                    MainActivity.this.show("Settings");
                }
            }
        });
        linearLayoutHRow.addView(buttonBtn);
        TextView textViewTv = tv(str, 26, true, this.cText);
        textViewTv.setMaxLines(1);
        textViewTv.setEllipsize(TextUtils.TruncateAt.END);
        linearLayoutHRow.addView(textViewTv, new LinearLayout.LayoutParams(0, -2, 1.0f));
        if (this.stickyHeader != null) {
            this.stickyHeader.removeAllViews();
            this.stickyHeader.setBackgroundColor(this.cBg);
            this.stickyHeader.addView(linearLayoutHRow);
            this.stickyHeader.setVisibility(0);
            View view = new View(this);
            view.setLayoutParams(new LinearLayout.LayoutParams(1, dp(2)));
            LinearLayout linearLayout = new LinearLayout(this);
            linearLayout.addView(view);
            return linearLayout;
        }
        return linearLayoutHRow;
    }

    void toggleRow(LinearLayout linearLayout, final String str, String str2, boolean z, final BoolSetter boolSetter, final boolean z2) {
        LinearLayout linearLayoutHRow = hRow();
        linearLayoutHRow.setPadding(0, dp(8), 0, dp(8));
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(1);
        linearLayout2.addView(tv(str, 15, true, this.cText));
        if (str2 != null && str2.length() > 0) {
            linearLayout2.addView(tv(str2, 12, false, this.cMuted));
        }
        linearLayoutHRow.addView(linearLayout2, new LinearLayout.LayoutParams(0, -2, 1.0f));
        final boolean[] zArr = {z};
        final Button buttonBtn = btn(zArr[0] ? "On" : "Off", zArr[0] ? this.cAccent : this.cInput, zArr[0] ? this.cOnAccent : this.cMuted);
        buttonBtn.setTextSize(13.0f);
        buttonBtn.setPadding(dp(16), dp(7), dp(16), dp(7));
        buttonBtn.setBackground(rippleBg(zArr[0] ? this.cAccent : this.cInput, 16));
        buttonBtn.setContentDescription(str + (zArr[0] ? " on" : " off"));
        buttonBtn.setOnClickListener(new View.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.161
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                zArr[0] = !zArr[0];
                boolSetter.set(zArr[0]);
                MainActivity.this.save();
                if (!z2) {
                    buttonBtn.setText(zArr[0] ? "On" : "Off");
                    buttonBtn.setTextColor(zArr[0] ? MainActivity.this.cOnAccent : MainActivity.this.cMuted);
                    buttonBtn.setBackground(MainActivity.this.rippleBg(zArr[0] ? MainActivity.this.cAccent : MainActivity.this.cInput, 16));
                    buttonBtn.setContentDescription(str + (zArr[0] ? " on" : " off"));
                    MainActivity.this.buildNav();
                    return;
                }
                MainActivity.this.show(MainActivity.this.screen);
            }
        });
        linearLayoutHRow.addView(buttonBtn);
        linearLayout.addView(linearLayoutHRow);
    }

    void choiceSeg(LinearLayout linearLayout, String[] strArr, String[] strArr2, String str, final StrSetter strSetter) {
        LinearLayout linearLayoutHRow = hRow();
        int i = 0;
        while (i < strArr.length) {
            final String str2 = strArr[i];
            boolean zEquals = str2.equals(str);
            Button buttonBtn = btn(strArr2[i], zEquals ? this.cAccent : this.cInput, zEquals ? this.cOnAccent : this.cMuted);
            buttonBtn.setTextSize(13.0f);
            buttonBtn.setPadding(dp(4), dp(10), dp(4), dp(10));
            buttonBtn.setBackground(rippleBg(zEquals ? this.cAccent : this.cInput, 14));
            buttonBtn.setOnClickListener(new View.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.162
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    strSetter.set(str2);
                    MainActivity.this.save();
                    MainActivity.this.show(MainActivity.this.screen);
                }
            });
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, -2, 1.0f);
            layoutParams.setMargins(i == 0 ? 0 : dp(4), 0, i == strArr.length + (-1) ? 0 : dp(4), 0);
            linearLayoutHRow.addView(buttonBtn, layoutParams);
            i++;
        }
        linearLayout.addView(linearLayoutHRow);
    }

    LinearLayout settingsGroup() {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        GradientDrawable gradientDrawableRoundBg = roundBg(this.cCard, 24);
        gradientDrawableRoundBg.setStroke(dp(1), this.cBorder);
        linearLayout.setBackground(gradientDrawableRoundBg);
        linearLayout.setElevation(dp(2));
        linearLayout.setLayoutParams(lpM(-1, -2, 0, 0, 0, 14));
        return linearLayout;
    }

    void hubRow(LinearLayout linearLayout, String str, int i, String str2, String str3, final String str4, boolean z) {
        LinearLayout linearLayoutHRow = hRow();
        linearLayoutHRow.setPadding(dp(14), dp(13), dp(10), dp(13));
        makeTappable(linearLayoutHRow, 0, 0);
        TextView textViewTv = tv(str, 19, true, this.dark ? mixColor(i, -1, 0.45f) : mixColor(i, -16777216, 0.35f));
        textViewTv.setGravity(17);
        textViewTv.setBackground(roundBg(this.dark ? mixColor(i, -14871536, 0.68f) : mixColor(i, -1, 0.72f), 14));
        textViewTv.setLayoutParams(lpM(dp(48), dp(48), 0, 0, 14, 0));
        linearLayoutHRow.addView(textViewTv);
        LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(1);
        linearLayout2.addView(tv(str2, 16, true, this.cText));
        TextView textViewTv2 = tv(str3, 13, false, this.cMuted);
        textViewTv2.setMaxLines(2);
        linearLayout2.addView(textViewTv2);
        linearLayoutHRow.addView(linearLayout2, new LinearLayout.LayoutParams(0, -2, 1.0f));
        linearLayoutHRow.addView(tv("›", 22, true, this.cMuted));
        linearLayoutHRow.setOnClickListener(new View.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.163
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.navDirection = 1;
                MainActivity.this.settingsSection = str4;
                MainActivity.this.screen = "Settings";
                MainActivity.this.show(MainActivity.this.screen);
            }
        });
        linearLayout.addView(linearLayoutHRow);
        if (!z) {
            View view = new View(this);
            view.setBackgroundColor(this.cBorder);
            view.setLayoutParams(lpM(-1, 1, dp(76), 0, dp(14), 0));
            linearLayout.addView(view);
        }
    }

    void showSettings() {
        if (this.settingsSection != null) {
            if (!"profile".equals(this.settingsSection)) {
                if (!"customize".equals(this.settingsSection)) {
                    if (!"currency".equals(this.settingsSection)) {
                        if (!"entry".equals(this.settingsSection)) {
                            if (!"navigation".equals(this.settingsSection)) {
                                if (!"home".equals(this.settingsSection)) {
                                    if (!"shortcuts".equals(this.settingsSection)) {
                                        if (!"icons".equals(this.settingsSection)) {
                                            if (!"rowlayout".equals(this.settingsSection)) {
                                                if (!"reorder".equals(this.settingsSection)) {
                                                    if (!"manage".equals(this.settingsSection)) {
                                                        if (!"data".equals(this.settingsSection)) {
                                                            if (!"privacy".equals(this.settingsSection)) {
                                                                if (!"about".equals(this.settingsSection)) {
                                                                    this.settingsSection = null;
                                                                    showSettingsHub();
                                                                    return;
                                                                } else {
                                                                    showSettingsAbout();
                                                                    return;
                                                                }
                                                            }
                                                            showSettingsPrivacy();
                                                            return;
                                                        }
                                                        showSettingsData();
                                                        return;
                                                    }
                                                    showSettingsManage();
                                                    return;
                                                }
                                                showSettingsReorder();
                                                return;
                                            }
                                            showSettingsRowLayout();
                                            return;
                                        }
                                        showSettingsIcons();
                                        return;
                                    }
                                    showSettingsShortcuts();
                                    return;
                                }
                                showSettingsHome();
                                return;
                            }
                            showSettingsNavigation();
                            return;
                        }
                        showSettingsEntry();
                        return;
                    }
                    showSettingsCurrency();
                    return;
                }
                showSettingsCustomize();
                return;
            }
            showSettingsProfile();
            return;
        }
        showSettingsHub();
    }


    // ---- v3.8 currency selection from profile ----
    void swapMainSecondCurrency(){
        if(secondaryCurrency==null||secondaryCurrency.equals(primaryCurrency))
            return;
        String oldMain=primaryCurrency, oldSecond=secondaryCurrency;
        // Rewrite any user-set pair rate in the new direction
        // (1 newSecond = inverted rate newMain); defaults invert too.
        Double stored=userRates.get(oldSecond+">"+oldMain);
        Double storedInv=userRates.get(oldMain+">"+oldSecond);
        double pairRate=rateFor(oldSecond,oldMain);
        primaryCurrency=oldSecond;
        secondaryCurrency=oldMain;
        if(stored!=null||storedInv!=null){
            userRates.remove(oldSecond+">"+oldMain);
            userRates.remove(oldMain+">"+oldSecond);
            double inv=Logic.invertRate(pairRate);
            if(inv>0) userRates.put(oldMain+">"+oldSecond,inv);
        }
        invalidateCaches(); save();
    }
    void setMainCurrency(String code){
        if(code==null||code.equals(primaryCurrency)) return;
        if("dual".equals(currencyMode)&&code.equals(secondaryCurrency)){
            swapMainSecondCurrency();
        }else{
            primaryCurrency=code;
            if("dual".equals(currencyMode)
                    &&code.equals(secondaryCurrency))
                secondaryCurrency=code;
            invalidateCaches(); save();
        }
    }
    void showMainCurrencyPicker(){
        if("dual".equals(currencyMode)&&secondaryCurrency!=null
                &&!secondaryCurrency.equals(primaryCurrency)){
            LinearLayout root=sheetRoot();
            root.addView(tv("Main currency",24,true,cText));
            addSpacer(root,6);
            root.addView(tv("Choose which of your two currencies acts as main. "
                +"Home and Reports will use it.",13,false,cMuted));
            addSpacer(root,12);
            final Dialog dialog=bottomSheet(root);
            for(final String code:new String[]{primaryCurrency,secondaryCurrency}){
                boolean isMain=code.equals(primaryCurrency);
                LinearLayout row=hRow();
                row.setGravity(Gravity.CENTER_VERTICAL);
                row.setPadding(dp(16),dp(14),dp(16),dp(14));
                row.setBackground(rippleBg(isMain
                    ?mixColor(cCard,cAccent,dark?0.35f:0.22f):cCard,18));
                row.setLayoutParams(lpM(-1,-2,0,0,0,8));
                TextView sym=tv(symbol(code),17,true,cAccent);
                sym.setGravity(17);
                sym.setLayoutParams(lpM(dp(52),-2,0,0,8,0));
                row.addView(sym);
                LinearLayout texts=new LinearLayout(this);
                texts.setOrientation(1);
                texts.addView(tv(Currencies.label(code),16,isMain,cText));
                texts.addView(tv(isMain?"Main currency":"Second currency",
                    13,false,cMuted));
                row.addView(texts,new LinearLayout.LayoutParams(
                    0,ViewGroup.LayoutParams.WRAP_CONTENT,1f));
                if(isMain) row.addView(tv("\u2713",20,true,cAccent));
                row.setClickable(true);
                row.setContentDescription(Currencies.label(code)
                    +(isMain?", main currency":", tap to make main"));
                row.setOnClickListener(new View.OnClickListener(){
                    public void onClick(View v){
                        dialog.dismiss();
                        if(!code.equals(primaryCurrency)){
                            swapMainSecondCurrency();
                            toast("Main currency: "+Currencies.label(primaryCurrency));
                            show(screen);
                        }
                    }});
                root.addView(row);
            }
            Button cancel=btn("Cancel",cInput,cAccent);
            cancel.setTextSize(16); cancel.setTypeface(Typeface.DEFAULT_BOLD);
            cancel.setBackground(rippleBg(cInput,28));
            cancel.setLayoutParams(new LinearLayout.LayoutParams(-1,dp(56)));
            cancel.setOnClickListener(new View.OnClickListener(){
                public void onClick(View v){ dialog.dismiss(); }});
            root.addView(cancel);
            dialog.show();
        }else{
            showCurrencyPicker("Your main currency",primaryCurrency,
                new CurrencyPick(){
                    public void picked(String code){
                        setMainCurrency(code);
                        toast("Main currency: "+Currencies.label(primaryCurrency));
                        show(screen);
                    }});
        }
    }
    TextView currencyProfileLine(int textSize){
        TextView t=tv("Currency: "+primaryCurrency+"  \u203a",textSize,false,cAccent);
        t.setPadding(0,dp(3),dp(8),dp(3));
        t.setClickable(true);
        t.setContentDescription("Currency "+primaryCurrency
            +". Tap to change main currency.");
        t.setOnClickListener(new View.OnClickListener(){
            public void onClick(View v){ showMainCurrencyPicker(); }});
        return t;
    }

    void showSettingsHub() {
        this.content.addView(settingsHeader("Settings", false));
        LinearLayout linearLayoutHRow = hRow();
        linearLayoutHRow.setPadding(dp(16), dp(14), dp(16), dp(14));
        linearLayoutHRow.setElevation(dp(2));
        makeTappable(linearLayoutHRow, this.cCard, 24);
        linearLayoutHRow.setLayoutParams(lpM(-1, -2, 0, 0, 0, 14));
        View viewProfileAvatarView = profileAvatarView(56);
        viewProfileAvatarView.setLayoutParams(lpM(dp(56), dp(56), 0, 0, 14, 0));
        linearLayoutHRow.addView(viewProfileAvatarView);
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.addView(tv(this.profileName, 19, true, this.cText));
        linearLayout.addView(currencyProfileLine(14));
        linearLayoutHRow.addView(linearLayout, new LinearLayout.LayoutParams(0, -2, 1.0f));
        linearLayoutHRow.addView(tv("›", 22, true, this.cMuted));
        linearLayoutHRow.setOnClickListener(new View.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.164
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.openSettings("profile");
            }
        });
        this.content.addView(linearLayoutHRow);
        LinearLayout linearLayout2 = settingsGroup();
        hubRow(linearLayout2, "☷", -1685120, "Customize", "Theme palette and appearance", "customize", false);
        hubRow(linearLayout2, symbol(this.primaryCurrency), -1012736, "Currency & Formats", "Main currency, exchange rates and number formats", "currency", false);
        hubRow(linearLayout2, "✎", -15109694, "Entry & Suggestions", "Autofill suggestions from your history", "entry", false);
        hubRow(linearLayout2, "▭", -11768075, "Navigation bar", "Choose and reorder destinations", "navigation", false);
        hubRow(linearLayout2, "⌂", -15948168, "Home Screen", "Choose which overview cards appear", "home", false);
        hubRow(linearLayout2, "▦", -680192, "Profile shortcuts", "Choose shortcuts in the profile menu", "shortcuts", false);
        hubRow(linearLayout2, "◧", -1526784, "Icons & Visuals", "Icon shape and size", "icons", false);
        hubRow(linearLayout2, "☰", -9418520, "Transaction Row Layout", "Choose what appears in transaction rows", "rowlayout", true);
        this.content.addView(linearLayout2);
        LinearLayout linearLayout3 = settingsGroup();
        hubRow(linearLayout3, "≡", -7036142, "Reorder accounts", "Order used in Accounts, Home and entry chips", "reorder", false);
        hubRow(linearLayout3, "▤", -15689555, "Manage", "Accounts, categories, budgets, goals, templates, loans", "manage", false);
        hubRow(linearLayout3, "⇄", -14770601, "Data & Backup", "Backup, restore, import and export", "data", false);
        hubRow(linearLayout3, "◎", -2734779, "Privacy", this.hideAmounts ? "Amounts are hidden" : "Hide amounts", "privacy", false);
        hubRow(linearLayout3, "ⓘ", -6527420, "About", "Hisaab " + appVersionName() + " · Built with Muse", "about", true);
        this.content.addView(linearLayout3);
    }

    void showSettingsProfile() {
        this.content.addView(settingsHeader("Profile", true));
        LinearLayout linearLayoutCard = card();
        LinearLayout linearLayoutHRow = hRow();
        View viewProfileAvatarView = profileAvatarView(72);
        viewProfileAvatarView.setOnClickListener(new View.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.165
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.startPhotoPicker();
            }
        });
        linearLayoutHRow.addView(viewProfileAvatarView);
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.addView(tv(this.profileName, 18, true, this.cText));
        linearLayout.addView(tv(this.profileBitmap != null ? "Tap photo to change it" : "Add a photo to personalize your home screen", 12, false, this.cMuted));
        linearLayout.addView(currencyProfileLine(12));
        linearLayoutHRow.addView(linearLayout, new LinearLayout.LayoutParams(0, -2, 1.0f));
        linearLayoutCard.addView(linearLayoutHRow);
        addSpacer(linearLayoutCard, 6);
        final EditText editTextInput = input("Your name", this.profileName, 1);
        linearLayoutCard.addView(editTextInput);
        Button buttonBtn = btn("Save name", this.cAccent, this.cOnAccent);
        buttonBtn.setOnClickListener(new View.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.166
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                String strTrim = editTextInput.getText().toString().trim();
                if (strTrim.length() == 0) {
                    MainActivity.this.toast("Enter your name");
                    return;
                }
                MainActivity.this.profileName = strTrim;
                MainActivity.this.save();
                MainActivity.this.show(MainActivity.this.screen);
                MainActivity.this.toast("Name saved");
            }
        });
        linearLayoutCard.addView(buttonBtn);
        addSpacer(linearLayoutCard, 8);
        LinearLayout linearLayoutHRow2 = hRow();
        Button buttonBtn2 = btn(this.profileBitmap != null ? "Change photo" : "Add photo", this.cInput, this.cText);
        buttonBtn2.setOnClickListener(new View.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.167
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.startPhotoPicker();
            }
        });
        linearLayoutHRow2.addView(buttonBtn2, new LinearLayout.LayoutParams(0, -2, 1.0f));
        if (this.profileBitmap != null) {
            Button buttonBtn3 = btn("Remove photo", this.cInput, this.cExpense);
            buttonBtn3.setOnClickListener(new View.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.168
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    MainActivity.this.removePhoto();
                }
            });
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, -2, 1.0f);
            layoutParams.setMargins(dp(8), 0, 0, 0);
            linearLayoutHRow2.addView(buttonBtn3, layoutParams);
        }
        linearLayoutCard.addView(linearLayoutHRow2);
        this.content.addView(linearLayoutCard);
    }

    void showSettingsCustomize() {
        this.content.addView(settingsHeader("Customize", true));
        LinearLayout linearLayoutCard = card();
        linearLayoutCard.addView(tv("Theme", 15, true, this.cText));
        char c = 0;
        linearLayoutCard.addView(tv("Follow your phone, or always light or dark.", 12, false, this.cMuted));
        addSpacer(linearLayoutCard, 8);
        LinearLayout linearLayoutHRow = hRow();
        final String[] strArr = {"system", "light", "dark"};
        String[] strArr2 = {"System", "Light", "Dark"};
        int i = 0;
        while (i < 3) {
            final String str = strArr[i];
            boolean zEquals = str.equals(this.themePref);
            Button buttonBtn = btn(strArr2[i], zEquals ? this.cAccent : this.cInput, zEquals ? this.cOnAccent : this.cMuted);
            buttonBtn.setBackground(rippleBg(zEquals ? this.cAccent : this.cInput, 14));
            buttonBtn.setOnClickListener(new View.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.169
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    if (str.equals(MainActivity.this.themePref)) {
                        return;
                    }
                    MainActivity.this.themePref = str;
                    MainActivity.this.save();
                    MainActivity.this.recreate();
                }
            });
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(0, -2, 1.0f);
            layoutParams.setMargins(i == 0 ? 0 : dp(4), 0, i == 2 ? 0 : dp(4), 0);
            linearLayoutHRow.addView(buttonBtn, layoutParams);
            i++;
        }
        linearLayoutCard.addView(linearLayoutHRow);
        addSpacer(linearLayoutCard, 14);
        linearLayoutCard.addView(tv("Theme", 15, true, this.cText));
        linearLayoutCard.addView(tv("A full colour palette for the whole app \u2014 background, cards, buttons, charts and sheets.", 12, false, this.cMuted));
        addSpacer(linearLayoutCard, 8);
        linearLayoutCard.addView(themePickerGrid(null));
        addSpacer(linearLayoutCard, 8);
        toggleRow(linearLayoutCard, "Money quote on Home", "A short quote under your greeting; tap it for another", this.prefQuote, new BoolSetter() { // from class: com.tracker.hisaab.MainActivity.171
            @Override // com.tracker.hisaab.MainActivity.BoolSetter
            public void set(boolean z) {
                MainActivity.this.prefQuote = z;
            }
        }, false);
        this.content.addView(linearLayoutCard);
    }

    void showCurrencyPicker(String str, final String str2, final CurrencyPick currencyPick) {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setPadding(dp(18), dp(8), dp(18), dp(6));
        final EditText editTextInput = input("Search code or name, e.g. USD or rupee", "", 1);
        linearLayout.addView(editTextInput);
        ScrollView scrollView = new ScrollView(this);
        scrollView.setLayoutParams(new LinearLayout.LayoutParams(-1, dp(380)));
        final LinearLayout linearLayout2 = new LinearLayout(this);
        linearLayout2.setOrientation(1);
        scrollView.addView(linearLayout2);
        linearLayout.addView(scrollView);
        final AlertDialog[] alertDialogArr = new AlertDialog[1];
        alertDialogArr[0] = builder().setTitle(str).setView(linearLayout).setNegativeButton("Cancel", (DialogInterface.OnClickListener) null).show();
        final Runnable runnable = new Runnable() { // from class: com.tracker.hisaab.MainActivity.172
            @Override // java.lang.Runnable
            public void run() {
                linearLayout2.removeAllViews();
                LinkedHashSet linkedHashSet = new LinkedHashSet();
                String strTrim = editTextInput.getText().toString().trim();
                if (strTrim.length() == 0) {
                    if (str2 != null) {
                        linkedHashSet.add(MainActivity.this.primaryCurrency);
                        linkedHashSet.addAll(MainActivity.this.currenciesInUse());
                    }
                    linkedHashSet.addAll(Currencies.allCodes());
                } else {
                    linkedHashSet.addAll(Currencies.search(strTrim));
                }
                Iterator it = linkedHashSet.iterator();
                int i = 0;
                while (it.hasNext()) {
                    final String str3 = (String) it.next();
                    if (i >= 220) {
                        break;
                    }
                    i++;
                    boolean zEquals = str3.equals(str2);
                    LinearLayout linearLayoutHRow = MainActivity.this.hRow();
                    linearLayoutHRow.setLayoutDirection(View.LAYOUT_DIRECTION_LTR);
                    linearLayoutHRow.setPadding(MainActivity.this.dp(12), MainActivity.this.dp(10), MainActivity.this.dp(12), MainActivity.this.dp(10));
                    MainActivity.this.makeTappable(linearLayoutHRow, zEquals ? MainActivity.this.cPeach : 0, 14);
                    MainActivity mainActivity = MainActivity.this;
                    String strSymbol = MainActivity.this.symbol(str3);
                    MainActivity mainActivity2 = MainActivity.this;
                    TextView textViewTv = mainActivity.tv(strSymbol, 16, true, zEquals ? mainActivity2.cBrown : mainActivity2.cAccent);
                    textViewTv.setTextDirection(View.TEXT_DIRECTION_LTR);
                    textViewTv.setGravity(17);
                    textViewTv.setLayoutParams(MainActivity.this.lpM(MainActivity.this.dp(52), -2, 0, 0, 8, 0));
                    linearLayoutHRow.addView(textViewTv);
                    LinearLayout linearLayout3 = new LinearLayout(MainActivity.this);
                    linearLayout3.setOrientation(1);
                    linearLayout3.addView(MainActivity.this.tv(str3 + " · " + Currencies.name(str3), 15, zEquals, MainActivity.this.cText));
                    if (zEquals) {
                        linearLayout3.addView(MainActivity.this.tv("Selected", 12, false, MainActivity.this.cMuted));
                    }
                    linearLayoutHRow.addView(linearLayout3, new LinearLayout.LayoutParams(0, -2, 1.0f));
                    linearLayoutHRow.setContentDescription(Currencies.label(str3));
                    linearLayoutHRow.setOnClickListener(new View.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.172.1
                        @Override // android.view.View.OnClickListener
                        public void onClick(View view) {
                            if (alertDialogArr[0] != null) {
                                alertDialogArr[0].dismiss();
                            }
                            currencyPick.picked(str3);
                        }
                    });
                    linearLayout2.addView(linearLayoutHRow);
                }
                if (i == 0) {
                    linearLayout2.addView(MainActivity.this.tv("No currency matches that search.", 14, false, MainActivity.this.cMuted));
                }
            }
        };
        editTextInput.addTextChangedListener(new TextWatcher() { // from class: com.tracker.hisaab.MainActivity.173
            @Override // android.text.TextWatcher
            public void beforeTextChanged(CharSequence charSequence, int i, int i2, int i3) {
            }

            @Override // android.text.TextWatcher
            public void onTextChanged(CharSequence charSequence, int i, int i2, int i3) {
                runnable.run();
            }

            @Override // android.text.TextWatcher
            public void afterTextChanged(Editable editable) {
            }
        });
        runnable.run();
    }

    Button currencyButton(final String[] strArr, final Runnable runnable) {
        final Button buttonBtn = btn("", this.cInput, this.cText);
        buttonBtn.setGravity(8388627);
        buttonBtn.setPadding(dp(14), dp(12), dp(14), dp(12));
        buttonBtn.setBackground(rippleBg(this.cInput, 14));
        final Runnable runnable2 = new Runnable() { // from class: com.tracker.hisaab.MainActivity.174
            @Override // java.lang.Runnable
            public void run() {
                buttonBtn.setText(MainActivity.this.styled(MainActivity.this.symbol(strArr[0]) + "  " + Currencies.label(strArr[0]) + "   ▾", MainActivity.this.cText, 15));
            }
        };
        runnable2.run();
        buttonBtn.setOnClickListener(new View.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.175
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.showCurrencyPicker("Choose currency", strArr[0], new CurrencyPick() { // from class: com.tracker.hisaab.MainActivity.175.1
                    @Override // com.tracker.hisaab.MainActivity.CurrencyPick
                    public void picked(String str) {
                        strArr[0] = str;
                        runnable2.run();
                        if (runnable != null) {
                            runnable.run();
                        }
                    }
                });
            }
        });
        return buttonBtn;
    }

    void showSettingsCurrency() {
        this.content.addView(settingsHeader("Currency & Formats", true));
        LinearLayout linearLayoutCard = card();
        linearLayoutCard.addView(tv("Currency mode", 15, true, this.cText));
        linearLayoutCard.addView(tv("Single: one currency everywhere. Dual: main plus a second currency, with combined totals.", 12, false, this.cMuted));
        addSpacer(linearLayoutCard, 8);
        choiceSeg(linearLayoutCard, new String[]{"single", "dual"}, new String[]{"Single currency", "Dual currency"}, this.currencyMode, new StrSetter() { // from class: com.tracker.hisaab.MainActivity.176
            @Override // com.tracker.hisaab.MainActivity.StrSetter
            public void set(String str) {
                MainActivity.this.currencyMode = str;
            }
        });
        addSpacer(linearLayoutCard, 14);
        linearLayoutCard.addView(tv("Main currency", 15, true, this.cText));
        linearLayoutCard.addView(tv("Your preferred currency, shown big on Home and Reports. Accounts can each use any currency; other currencies stay visible too.", 12, false, this.cMuted));
        addSpacer(linearLayoutCard, 8);
        final String[] strArr = {this.primaryCurrency};
        linearLayoutCard.addView(currencyButton(strArr, new Runnable() { // from class: com.tracker.hisaab.MainActivity.177
            @Override // java.lang.Runnable
            public void run() {
                MainActivity.this.primaryCurrency = strArr[0];
                MainActivity.this.save();
                MainActivity.this.show(MainActivity.this.screen);
                MainActivity.this.toast("Main currency: " + Currencies.label(MainActivity.this.primaryCurrency));
            }
        }));
        if ("dual".equals(this.currencyMode)) {
            addSpacer(linearLayoutCard, 14);
            linearLayoutCard.addView(tv("Second currency", 15, true, this.cText));
            linearLayoutCard.addView(tv("Your other currency, shown beside the main one on Home and Reports.", 12, false, this.cMuted));
            addSpacer(linearLayoutCard, 8);
            final String[] strArr2 = {this.secondaryCurrency};
            linearLayoutCard.addView(currencyButton(strArr2, new Runnable() { // from class: com.tracker.hisaab.MainActivity.178
                @Override // java.lang.Runnable
                public void run() {
                    if (strArr2[0].equals(MainActivity.this.primaryCurrency)) {
                        MainActivity.this.toast("Second currency must differ from main");
                        MainActivity.this.show(MainActivity.this.screen);
                        return;
                    }
                    MainActivity.this.secondaryCurrency = strArr2[0];
                    MainActivity.this.save();
                    MainActivity.this.show(MainActivity.this.screen);
                    MainActivity.this.toast("Second currency: " + Currencies.label(MainActivity.this.secondaryCurrency));
                }
            }));
        }
        addSpacer(linearLayoutCard, 14);
        linearLayoutCard.addView(tv("Exchange rate",15,true,cText));
        java.util.List<String> pairRates=Logic.visibleRateCurrencies(
            currencyMode,primaryCurrency,secondaryCurrency);
        if(pairRates.isEmpty()){
            linearLayoutCard.addView(tv("Single currency mode \\u2014 no exchange rate needed. "
                +"Switch to Dual currency to set a rate between your two currencies.",12,false,cMuted));
        } else {
            linearLayoutCard.addView(tv("Used only for combined totals. The default is approximate \\u2014 "
                +"set your own rate for accuracy.",12,false,cMuted));
            for(final String oc:pairRates){
                addSpacer(linearLayoutCard,10);
                linearLayoutCard.addView(tv("1 "+oc+" = ? "+primaryCurrency
                    +(rateIsDefault(oc)?"  (default)":""),14,true,cText));
                LinearLayout rateRow=hRow();
                final EditText rateIn=input("e.g. 32.50",
                    String.format(Locale.US,"%.6g",rateFor(oc)),
                    InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_FLAG_DECIMAL);
                rateIn.setTextDirection(View.TEXT_DIRECTION_LTR);
                rateRow.addView(rateIn,new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f));
                Button saveRate=btn("Save",cAccent,cOnAccent);
                saveRate.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){
                    double r=evalExpr(rateIn.getText().toString());
                    if(Double.isNaN(r)||r<=0){ toast("Enter a valid rate"); return; }
                    setUserRate(oc,r); save(); toast("Rate saved"); show(screen);
                }});
                LinearLayout.LayoutParams srp=new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,ViewGroup.LayoutParams.WRAP_CONTENT);
                srp.setMargins(dp(8),0,0,0);
                rateRow.addView(saveRate,srp);
                linearLayoutCard.addView(rateRow);
                if(!Currencies.hasDefaultRate(oc)&&rateIsDefault(oc))
                    linearLayoutCard.addView(tv("No default rate known for "+oc+" \\u2014 combined totals "
                        +"currently count it 1:1. Please set a rate.",12,false,cExpense));
            }
        }
        addSpacer(linearLayoutCard, 8);
        toggleRow(linearLayoutCard, "Show decimals", "Amounts as " + symbol(this.primaryCurrency) + " 394.00 instead of " + symbol(this.primaryCurrency) + " 394", this.prefDecimals, new BoolSetter() { // from class: com.tracker.hisaab.MainActivity.180
            @Override // com.tracker.hisaab.MainActivity.BoolSetter
            public void set(boolean z) {
                MainActivity.this.prefDecimals = z;
            }
        }, true);
        addSpacer(linearLayoutCard, 8);
        linearLayoutCard.addView(tv("Date format", 15, true, this.cText));
        addSpacer(linearLayoutCard, 8);
        choiceSeg(linearLayoutCard, new String[]{"dmy", "mdy", "slash"}, new String[]{"11 Dec 2026", "Dec 11, 2026", "11/12/2026"}, this.prefDateFormat, new StrSetter() { // from class: com.tracker.hisaab.MainActivity.181
            @Override // com.tracker.hisaab.MainActivity.StrSetter
            public void set(String str) {
                MainActivity.this.prefDateFormat = str;
            }
        });
        addSpacer(linearLayoutCard, 8);
        linearLayoutCard.addView(tv("Example: " + prettyDate(today()), 13, false, this.cMuted));
        this.content.addView(linearLayoutCard);
    }

    void showSettingsEntry() {
        this.content.addView(settingsHeader("Entry & Suggestions", true));
        LinearLayout linearLayoutCard = card();
        toggleRow(linearLayoutCard, "Name suggestions", "Suggest previous entry names while you type", this.prefSuggestions, new BoolSetter() { // from class: com.tracker.hisaab.MainActivity.182
            @Override // com.tracker.hisaab.MainActivity.BoolSetter
            public void set(boolean z) {
                MainActivity.this.prefSuggestions = z;
            }
        }, false);
        toggleRow(linearLayoutCard, "Autofill category & account", "When you pick a suggestion, use its last category and account", this.prefAutofillCatAcc, new BoolSetter() { // from class: com.tracker.hisaab.MainActivity.183
            @Override // com.tracker.hisaab.MainActivity.BoolSetter
            public void set(boolean z) {
                MainActivity.this.prefAutofillCatAcc = z;
            }
        }, false);
        toggleRow(linearLayoutCard, "Calculator keypad by default", "Show the keypad when Add Entry opens", this.prefKeypadDefault, new BoolSetter() { // from class: com.tracker.hisaab.MainActivity.184
            @Override // com.tracker.hisaab.MainActivity.BoolSetter
            public void set(boolean z) {
                MainActivity.this.prefKeypadDefault = z;
            }
        }, false);
        addSpacer(linearLayoutCard, 10);
        linearLayoutCard.addView(tv("Default entry type", 15, true, this.cText));
        linearLayoutCard.addView(tv("What the + button starts with.", 12, false, this.cMuted));
        addSpacer(linearLayoutCard, 8);
        choiceSeg(linearLayoutCard, new String[]{"expense", "income"}, new String[]{"Expense", "Income"}, this.prefDefaultEntryType, new StrSetter() { // from class: com.tracker.hisaab.MainActivity.185
            @Override // com.tracker.hisaab.MainActivity.StrSetter
            public void set(String str) {
                MainActivity.this.prefDefaultEntryType = str;
            }
        });
        this.content.addView(linearLayoutCard);
    }

    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r6v0 */
    /* JADX WARN: Type inference failed for: r6v1, types: [boolean, int] */
    /* JADX WARN: Type inference failed for: r6v8 */
    void showSettingsNavigation() {
        char c;
        boolean z;
        this.content.addView(settingsHeader("Navigation bar", true));
        LinearLayout linearLayoutCard = card();
        linearLayoutCard.addView(tv("Order", 15, true, this.cText));
        int i = 12;
        boolean r6 = false;
        linearLayoutCard.addView(tv("Home stays first. Use the arrows to reorder the rest.", 12, false, this.cMuted));
        char c2 = '\b';
        addSpacer(linearLayoutCard, 8);
        List<String> listNormalizeNavOrder = Logic.normalizeNavOrder(this.prefNavOrder);
        HashMap map = new HashMap();
        map.put("Home", "⌂");
        map.put("Accounts", "▤");
        map.put("Reports", "◐");
        map.put("Search", "⌕");
        int i2 = 0;
        while (i2 < listNormalizeNavOrder.size()) {
            final String str = listNormalizeNavOrder.get(i2);
            LinearLayout linearLayoutHRow = hRow();
            linearLayoutHRow.setPadding(0, dp(6), 0, dp(6));
            linearLayoutHRow.addView(tv(((String) map.get(str)) + "   " + str, 16, true, this.cText), new LinearLayout.LayoutParams(0, -2, 1.0f));
            if (i2 == 0) {
                linearLayoutHRow.addView(tv("First", i, r6, this.cMuted));
                c = c2;
                z = r6;
            } else {
                Button buttonBtn = btn("↑", this.cInput, this.cText);
                buttonBtn.setTextSize(16.0f);
                buttonBtn.setPadding(dp(14), dp(6), dp(14), dp(6));
                buttonBtn.setContentDescription("Move " + str + " up");
                buttonBtn.setEnabled(i2 > 1);
                if (i2 <= 1) {
                    buttonBtn.setAlpha(0.35f);
                }
                buttonBtn.setOnClickListener(new View.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.186
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view) {
                        MainActivity.this.prefNavOrder = Logic.moveNavItem(MainActivity.this.prefNavOrder, str, -1);
                        MainActivity.this.save();
                        MainActivity.this.show(MainActivity.this.screen);
                    }
                });
                linearLayoutHRow.addView(buttonBtn);
                Button buttonBtn2 = btn("↓", this.cInput, this.cText);
                buttonBtn2.setTextSize(16.0f);
                buttonBtn2.setPadding(dp(14), dp(6), dp(14), dp(6));
                buttonBtn2.setContentDescription("Move " + str + " down");
                buttonBtn2.setEnabled(i2 < listNormalizeNavOrder.size() - 1);
                if (i2 >= listNormalizeNavOrder.size() - 1) {
                    buttonBtn2.setAlpha(0.35f);
                }
                buttonBtn2.setOnClickListener(new View.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.187
                    @Override // android.view.View.OnClickListener
                    public void onClick(View view) {
                        MainActivity.this.prefNavOrder = Logic.moveNavItem(MainActivity.this.prefNavOrder, str, 1);
                        MainActivity.this.save();
                        MainActivity.this.show(MainActivity.this.screen);
                    }
                });
                LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-2, -2);
                c = '\b';
                z = false;
                layoutParams.setMargins(dp(8), 0, 0, 0);
                buttonBtn2.setLayoutParams(layoutParams);
                linearLayoutHRow.addView(buttonBtn2);
            }
            linearLayoutCard.addView(linearLayoutHRow);
            i2++;
            c2 = c;
            r6 = z;
            i = 12;
        }
        addSpacer(linearLayoutCard, 6);
        toggleRow(linearLayoutCard, "Show labels", "Names under the navigation icons", this.prefNavLabels, new BoolSetter() { // from class: com.tracker.hisaab.MainActivity.188
            @Override // com.tracker.hisaab.MainActivity.BoolSetter
            public void set(boolean z2) {
                MainActivity.this.prefNavLabels = z2;
            }
        }, false);
        this.content.addView(linearLayoutCard);
    }

    void showSettingsHome() {
        this.content.addView(settingsHeader("Home Screen", true));
        LinearLayout linearLayoutCard = card();
        linearLayoutCard.addView(tv("Overview cards", 15, true, this.cText));
        linearLayoutCard.addView(tv("Choose which cards appear under Overview on Home.", 12, false, this.cMuted));
        addSpacer(linearLayoutCard, 4);
        String[][] strArr = {new String[]{"accounts", "Accounts"}, new String[]{"categories", "Categories"}, new String[]{"week", "This week"}, new String[]{"last30", "Last 30 days"}, new String[]{"budgets", "Budgets"}, new String[]{"goals", "Goals"}, new String[]{"templates", "Templates"}, new String[]{"people", "People"}, new String[]{"places", "Places"}, new String[]{"loans", "Loans"}, new String[]{"habits", "Spending habits"}};
        for (int i = 0; i < 11; i++) {
            final String[] strArr2 = strArr[i];
            toggleRow(linearLayoutCard, strArr2[1], "", homeCard(strArr2[0]), new BoolSetter() { // from class: com.tracker.hisaab.MainActivity.189
                @Override // com.tracker.hisaab.MainActivity.BoolSetter
                public void set(boolean z) {
                    MainActivity.this.prefHomeCards.put(strArr2[0], Boolean.valueOf(z));
                }
            }, false);
        }
        this.content.addView(linearLayoutCard);
    }

    void showSettingsShortcuts() {
        this.content.addView(settingsHeader("Profile shortcuts", true));
        LinearLayout linearLayoutCard = card();
        linearLayoutCard.addView(tv("Shortcuts in the profile menu", 15, true, this.cText));
        linearLayoutCard.addView(tv("Shown when you tap your photo. Theme choice always stays.", 12, false, this.cMuted));
        addSpacer(linearLayoutCard, 4);
        toggleRow(linearLayoutCard, "Hide amounts", "", this.prefScHide, new BoolSetter() { // from class: com.tracker.hisaab.MainActivity.190
            @Override // com.tracker.hisaab.MainActivity.BoolSetter
            public void set(boolean z) {
                MainActivity.this.prefScHide = z;
            }
        }, false);
        toggleRow(linearLayoutCard, "Data & Backup", "", this.prefScBackup, new BoolSetter() { // from class: com.tracker.hisaab.MainActivity.191
            @Override // com.tracker.hisaab.MainActivity.BoolSetter
            public void set(boolean z) {
                MainActivity.this.prefScBackup = z;
            }
        }, false);
        toggleRow(linearLayoutCard, "Export CSV", "", this.prefScExport, new BoolSetter() { // from class: com.tracker.hisaab.MainActivity.192
            @Override // com.tracker.hisaab.MainActivity.BoolSetter
            public void set(boolean z) {
                MainActivity.this.prefScExport = z;
            }
        }, false);
        toggleRow(linearLayoutCard, "Customize", "", this.prefScCustomize, new BoolSetter() { // from class: com.tracker.hisaab.MainActivity.193
            @Override // com.tracker.hisaab.MainActivity.BoolSetter
            public void set(boolean z) {
                MainActivity.this.prefScCustomize = z;
            }
        }, false);
        toggleRow(linearLayoutCard, "Settings", "", this.prefScSettings, new BoolSetter() { // from class: com.tracker.hisaab.MainActivity.194
            @Override // com.tracker.hisaab.MainActivity.BoolSetter
            public void set(boolean z) {
                MainActivity.this.prefScSettings = z;
            }
        }, false);
        this.content.addView(linearLayoutCard);
    }

    void showSettingsIcons() {
        Category next;
        this.content.addView(settingsHeader("Icons & Visuals", true));
        LinearLayout linearLayoutCard = card();
        linearLayoutCard.addView(tv("Icon shape", 15, true, this.cText));
        addSpacer(linearLayoutCard, 8);
        choiceSeg(linearLayoutCard, new String[]{"rounded", "square", "circle"}, new String[]{"Rounded", "Square", "Circle"}, this.prefIconShape, new StrSetter() { // from class: com.tracker.hisaab.MainActivity.195
            @Override // com.tracker.hisaab.MainActivity.StrSetter
            public void set(String str) {
                MainActivity.this.prefIconShape = str;
            }
        });
        addSpacer(linearLayoutCard, 14);
        linearLayoutCard.addView(tv("Icon size", 15, true, this.cText));
        addSpacer(linearLayoutCard, 8);
        choiceSeg(linearLayoutCard, new String[]{"small", "medium", "large"}, new String[]{"Small", "Medium", "Large"}, this.prefIconSize, new StrSetter() { // from class: com.tracker.hisaab.MainActivity.196
            @Override // com.tracker.hisaab.MainActivity.StrSetter
            public void set(String str) {
                MainActivity.this.prefIconSize = str;
            }
        });
        addSpacer(linearLayoutCard, 14);
        linearLayoutCard.addView(tv("Preview", 15, true, this.cText));
        addSpacer(linearLayoutCard, 8);
        LinearLayout linearLayoutHRow = hRow();
        Iterator<Category> it = this.categories.iterator();
        while (true) {
            if (!it.hasNext()) {
                next = null;
                break;
            } else {
                next = it.next();
                if ("expense".equals(next.type)) {
                    break;
                }
            }
        }
        linearLayoutHRow.addView(next != null ? categoryAvatar(next) : emojiTile("🥪", "Food", this.cAccent));
        linearLayoutHRow.addView(tv((next != null ? next.name : "Food") + "  ·  category", 14, false, this.cText), new LinearLayout.LayoutParams(0, -2, 1.0f));
        linearLayoutCard.addView(linearLayoutHRow);
        addSpacer(linearLayoutCard, 8);
        LinearLayout linearLayoutHRow2 = hRow();
        Account account = this.accounts.isEmpty() ? null : this.accounts.get(0);
        linearLayoutHRow2.addView(account != null ? accountAvatar(account) : emojiTile("💵", "Cash", this.cAccent));
        linearLayoutHRow2.addView(tv((account != null ? account.name : "Cash") + "  ·  account", 14, false, this.cText), new LinearLayout.LayoutParams(0, -2, 1.0f));
        linearLayoutCard.addView(linearLayoutHRow2);
        linearLayoutCard.addView(tv("Applies to category and account tiles in rows, chips and lists.", 12, false, this.cMuted));
        this.content.addView(linearLayoutCard);
    }

    void showSettingsRowLayout() {
        Tx tx;
        this.content.addView(settingsHeader("Transaction Row Layout", true));
        LinearLayout linearLayoutCard = card();
        linearLayoutCard.addView(tv("What appears in transaction rows", 15, true, this.cText));
        addSpacer(linearLayoutCard, 4);
        toggleRow(linearLayoutCard, "Time", "", this.prefRowTime, new BoolSetter() { // from class: com.tracker.hisaab.MainActivity.197
            @Override // com.tracker.hisaab.MainActivity.BoolSetter
            public void set(boolean z) {
                MainActivity.this.prefRowTime = z;
            }
        }, true);
        toggleRow(linearLayoutCard, "Account", "", this.prefRowAccount, new BoolSetter() { // from class: com.tracker.hisaab.MainActivity.198
            @Override // com.tracker.hisaab.MainActivity.BoolSetter
            public void set(boolean z) {
                MainActivity.this.prefRowAccount = z;
            }
        }, true);
        toggleRow(linearLayoutCard, "Category", "", this.prefRowCategory, new BoolSetter() { // from class: com.tracker.hisaab.MainActivity.199
            @Override // com.tracker.hisaab.MainActivity.BoolSetter
            public void set(boolean z) {
                MainActivity.this.prefRowCategory = z;
            }
        }, true);
        toggleRow(linearLayoutCard, "Person & place", "", this.prefRowPersonPlace, new BoolSetter() { // from class: com.tracker.hisaab.MainActivity.200
            @Override // com.tracker.hisaab.MainActivity.BoolSetter
            public void set(boolean z) {
                MainActivity.this.prefRowPersonPlace = z;
            }
        }, true);
        toggleRow(linearLayoutCard, "Description", "", this.prefRowDescription, new BoolSetter() { // from class: com.tracker.hisaab.MainActivity.201
            @Override // com.tracker.hisaab.MainActivity.BoolSetter
            public void set(boolean z) {
                MainActivity.this.prefRowDescription = z;
            }
        }, true);
        toggleRow(linearLayoutCard, "Compact rows", "Smaller text and tighter spacing", this.prefRowCompact, new BoolSetter() { // from class: com.tracker.hisaab.MainActivity.202
            @Override // com.tracker.hisaab.MainActivity.BoolSetter
            public void set(boolean z) {
                MainActivity.this.prefRowCompact = z;
            }
        }, true);
        this.content.addView(linearLayoutCard);
        this.content.addView(sectionTitle("Preview"));
        LinearLayout linearLayoutCard2 = card();
        Iterator<Tx> it = sortedTxs().iterator();
        while (true) {
            if (!it.hasNext()) {
                tx = null;
                break;
            } else {
                tx = it.next();
                if (!"transfer".equals(tx.type)) {
                    break;
                }
            }
        }
        if (tx == null) {
            tx = new Tx();
            tx.id = -1L;
            tx.type = "expense";
            tx.amount = 5.0d;
            tx.date = today();
            tx.time = nowTime();
            tx.note = "Breakfast";
            tx.description = "Tea and paratha";
            tx.person = "";
            tx.place = "Cafe";
            Iterator<Category> it2 = this.categories.iterator();
            while (true) {
                if (!it2.hasNext()) {
                    break;
                }
                Category next = it2.next();
                if ("expense".equals(next.type)) {
                    tx.categoryId = next.id;
                    break;
                }
            }
            if (!this.accounts.isEmpty()) {
                tx.accountId = this.accounts.get(0).id;
            }
        }
        View viewTxRow = txRow(tx);
        viewTxRow.setOnClickListener(null);
        viewTxRow.setOnLongClickListener(null);
        linearLayoutCard2.addView(viewTxRow);
        this.content.addView(linearLayoutCard2);
    }

    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r3v0 */
    /* JADX WARN: Type inference failed for: r3v1, types: [boolean, int] */
    /* JADX WARN: Type inference failed for: r3v13 */
    void showSettingsReorder() {
        boolean r3 = true;
        this.content.addView(settingsHeader("Reorder accounts", true));
        LinearLayout linearLayoutCard = card();
        int i = 15;
        linearLayoutCard.addView(tv("Account order", 15, true, this.cText));
        int i2 = 12;
        linearLayoutCard.addView(tv("Used in the Accounts tab, Home overview and entry chips.", 12, false, this.cMuted));
        addSpacer(linearLayoutCard, 8);
        int i3 = 0;
        while (i3 < this.accounts.size()) {
            Account account = this.accounts.get(i3);
            final int idx = i3;
            LinearLayout linearLayoutHRow = hRow();
            linearLayoutHRow.setPadding(0, dp(6), 0, dp(6));
            linearLayoutHRow.addView(accountAvatar(account));
            LinearLayout linearLayout = new LinearLayout(this);
            linearLayout.setOrientation(1);
            linearLayout.addView(tv(account.name + " (" + account.currency + ")", i, r3, this.cText));
            linearLayout.addView(tv(money(account.currency, accountBalance(account)), i2, false, this.cMuted));
            linearLayoutHRow.addView(linearLayout, new LinearLayout.LayoutParams(0, -2, 1.0f));
            Button buttonBtn = btn("↑", this.cInput, this.cText);
            buttonBtn.setTextSize(16.0f);
            boolean z = r3;
            buttonBtn.setPadding(dp(14), dp(6), dp(14), dp(6));
            buttonBtn.setContentDescription("Move " + account.name + " up");
            buttonBtn.setEnabled(i3 > 0 ? z : false);
            if (i3 == 0) {
                buttonBtn.setAlpha(0.35f);
            }
            buttonBtn.setOnClickListener(new View.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.203
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    Account account2 = MainActivity.this.accounts.get(idx - 1);
                    MainActivity.this.accounts.set(idx - 1, MainActivity.this.accounts.get(idx));
                    MainActivity.this.accounts.set(idx, account2);
                    MainActivity.this.save();
                    MainActivity.this.show(MainActivity.this.screen);
                }
            });
            linearLayoutHRow.addView(buttonBtn);
            Button buttonBtn2 = btn("↓", this.cInput, this.cText);
            buttonBtn2.setTextSize(16.0f);
            buttonBtn2.setPadding(dp(14), dp(6), dp(14), dp(6));
            buttonBtn2.setContentDescription("Move " + account.name + " down");
            buttonBtn2.setEnabled(i3 < this.accounts.size() + (-1) ? z : false);
            if (i3 >= this.accounts.size() - 1) {
                buttonBtn2.setAlpha(0.35f);
            }
            buttonBtn2.setOnClickListener(new View.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.204
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    Account account2 = MainActivity.this.accounts.get(idx + 1);
                    MainActivity.this.accounts.set(idx + 1, MainActivity.this.accounts.get(idx));
                    MainActivity.this.accounts.set(idx, account2);
                    MainActivity.this.save();
                    MainActivity.this.show(MainActivity.this.screen);
                }
            });
            LinearLayout.LayoutParams layoutParams = new LinearLayout.LayoutParams(-2, -2);
            layoutParams.setMargins(dp(8), 0, 0, 0);
            buttonBtn2.setLayoutParams(layoutParams);
            linearLayoutHRow.addView(buttonBtn2);
            linearLayoutCard.addView(linearLayoutHRow);
            i3++;
            r3 = z;
            i = 15;
            i2 = 12;
        }
        this.content.addView(linearLayoutCard);
    }

    void manageLink(LinearLayout linearLayout, String str, int i, String str2, String str3, final String str4, boolean z) {
        hubRow(linearLayout, str, i, str2, str3, "__link__", z);
        linearLayout.getChildAt(linearLayout.getChildCount() - (z ? 1 : 2)).setOnClickListener(new View.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.205
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.screen = str4;
                MainActivity.this.show(MainActivity.this.screen);
            }
        });
    }

    /* JADX WARN: Multi-variable type inference failed */
    /* JADX WARN: Type inference failed for: r8v0 */
    /* JADX WARN: Type inference failed for: r8v1, types: [boolean, int] */
    /* JADX WARN: Type inference failed for: r8v9 */
    void showSettingsManage() {
        int i;
        String str;
        boolean r8 = true;
        this.content.addView(settingsHeader("Manage", true));
        LinearLayout linearLayout = settingsGroup();
        manageLink(linearLayout, "▣", -9418520, "Budgets", "Monthly and weekly category limits", "Budgets", false);
        manageLink(linearLayout, "◎", -14770601, "Savings goals", "House fund and other targets", "Goals", false);
        manageLink(linearLayout, "▦", -1012736, "Templates", "One-tap frequent entries", "Templates", false);
        manageLink(linearLayout, "⇄", -15689555, "Loans", "Money lent and borrowed", "Loans", true);
        this.content.addView(linearLayout);
        LinearLayout linearLayoutCard = card();
        linearLayoutCard.addView(tv("Accounts & opening balances", 16, true, this.cText));
        addSpacer(linearLayoutCard, 6);
        Iterator<Account> it = this.accounts.iterator();
        while (it.hasNext()) {
            final Account next = it.next();
            LinearLayout linearLayoutHRow = hRow();
            linearLayoutHRow.addView(accountAvatar(next));
            LinearLayout linearLayout2 = new LinearLayout(this);
            linearLayout2.setOrientation(1);
            linearLayout2.addView(tv(accEmoji(next) + "  " + next.name + " (" + next.currency + ")", 15, r8, this.cText));
            linearLayout2.addView(tv("Opening " + money(next.currency, next.opening) + " · Balance " + money(next.currency, accountBalance(next)), 12, false, this.cMuted));
            linearLayoutHRow.addView(linearLayout2, new LinearLayout.LayoutParams(0, -2, 1.0f));
            Button buttonBtn = btn("Adjust", this.cPeach, this.cBrown);
            buttonBtn.setTextSize(12.0f);
            buttonBtn.setPadding(dp(8), dp(6), dp(8), dp(6));
            buttonBtn.setOnClickListener(new View.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.206
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    MainActivity.this.showAdjustBalanceDialog(next);
                }
            });
            linearLayoutHRow.addView(buttonBtn);
            Button buttonBtn2 = btn("Edit", this.cInput, this.cText);
            buttonBtn2.setTextSize(12.0f);
            buttonBtn2.setPadding(dp(8), dp(6), dp(8), dp(6));
            buttonBtn2.setOnClickListener(new View.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.207
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    MainActivity.this.showAccountDialog(next);
                }
            });
            linearLayoutHRow.addView(buttonBtn2);
            Button buttonBtn3 = btn("Delete", this.cInput, this.cExpense);
            buttonBtn3.setTextSize(12.0f);
            buttonBtn3.setPadding(dp(8), dp(6), dp(8), dp(6));
            buttonBtn3.setOnClickListener(new View.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.208
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    MainActivity.this.showDeleteAccountDialog(next);
                }
            });
            linearLayoutHRow.addView(buttonBtn3);
            linearLayoutCard.addView(linearLayoutHRow);
            addSpacer(linearLayoutCard, 8);
            r8 = true;
        }
        Button buttonBtn4 = btn("+ Add account", this.cAccent, this.cOnAccent);
        buttonBtn4.setOnClickListener(new View.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.209
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.showAccountDialog(null);
            }
        });
        linearLayoutCard.addView(buttonBtn4);
        this.content.addView(linearLayoutCard);
        LinearLayout linearLayoutCard2 = card();
        linearLayoutCard2.addView(tv("Categories", 16, true, this.cText));
        addSpacer(linearLayoutCard2, 6);
        final String[] strArr = {"expense", "income", "saving", "transfer"};
        int i2 = 0;
        while (i2 < 4) {
            String str2 = strArr[i2];
            linearLayoutCard2.addView(tv(str2.substring(0, 1).toUpperCase(Locale.US) + str2.substring(1), 13, true, this.cAccent));
            Iterator<Category> it2 = this.categories.iterator();
            while (it2.hasNext()) {
                final Category next2 = it2.next();
                if (!str2.equals(next2.type)) {
                    i = i2;
                    str = str2;
                } else {
                    LinearLayout linearLayoutHRow2 = hRow();
                    View viewCategoryAvatar = categoryAvatar(next2);
                    int iMin = Math.min(iconTileDp(), 42);
                    i = i2;
                    str = str2;
                    viewCategoryAvatar.setLayoutParams(lpM(dp(iMin), dp(iMin), 0, 2, 10, 2));
                    viewCategoryAvatar.setOnClickListener(new View.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.210
                        @Override // android.view.View.OnClickListener
                        public void onClick(View view) {
                            MainActivity.this.showIconLibraryPicker(next2.emoji == null ? "" : next2.emoji, new EmojiPick() { // from class: com.tracker.hisaab.MainActivity.210.1
                                @Override // com.tracker.hisaab.MainActivity.EmojiPick
                                public void picked(String str3) {
                                    next2.emoji = str3;
                                    MainActivity.this.save();
                                    MainActivity.this.show(MainActivity.this.screen);
                                }
                            });
                        }
                    });
                    linearLayoutHRow2.addView(viewCategoryAvatar);
                    linearLayoutHRow2.addView(tv(next2.name, 14, false, this.cText), new LinearLayout.LayoutParams(0, -2, 1.0f));
                    Button buttonBtn5 = btn("Edit", this.cInput, this.cText);
                    buttonBtn5.setTextSize(12.0f);
                    buttonBtn5.setPadding(dp(8), dp(6), dp(8), dp(6));
                    buttonBtn5.setOnClickListener(new View.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.211
                        @Override // android.view.View.OnClickListener
                        public void onClick(View view) {
                            MainActivity.this.showCategoryDialog(next2);
                        }
                    });
                    linearLayoutHRow2.addView(buttonBtn5);
                    Button buttonBtn6 = btn("Delete", this.cInput, this.cExpense);
                    buttonBtn6.setTextSize(12.0f);
                    buttonBtn6.setPadding(dp(8), dp(6), dp(8), dp(6));
                    buttonBtn6.setOnClickListener(new View.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.212
                        @Override // android.view.View.OnClickListener
                        public void onClick(View view) {
                            MainActivity.this.showDeleteCategoryDialog(next2);
                        }
                    });
                    linearLayoutHRow2.addView(buttonBtn6);
                    linearLayoutCard2.addView(linearLayoutHRow2);
                }
                i2 = i;
                str2 = str;
            }
            addSpacer(linearLayoutCard2, 6);
            i2++;
        }
        Button buttonBtn7 = btn("+ Add category", this.cAccent, this.cOnAccent);
        buttonBtn7.setOnClickListener(new View.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.213
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.showCategoryDialog();
            }
        });
        linearLayoutCard2.addView(buttonBtn7);
        this.content.addView(linearLayoutCard2);
    }

    void showSettingsData() {
        String str;
        File fileReceiptFile;
        this.content.addView(settingsHeader("Data & Backup", true));
        LinearLayout linearLayoutCard = card();
        linearLayoutCard.addView(tv("Backup & restore", 16, true, this.cText));
        Iterator<Tx> it = this.txs.iterator();
        int i = 0;
        long length = 0;
        while (it.hasNext()) {
            Tx next = it.next();
            if (next.receipt != null && next.receipt.length() > 0 && (fileReceiptFile = receiptFile(next.receipt)) != null && fileReceiptFile.exists()) {
                i++;
                length += fileReceiptFile.length();
            }
        }
        StringBuilder sbAppend = new StringBuilder().append("One backup file holds everything: entries, accounts, categories, budgets, goals, templates, loans, exchange rate, settings, your name, photo");
        String str2 = "";
        if (i <= 0) {
            str = "";
        } else {
            str = " and " + i + " receipt photo" + (i == 1 ? "" : "s") + " (" + String.format(Locale.US, "%.1f", Double.valueOf(length / 1048576.0d)) + " MB)";
        }
        StringBuilder sbAppend2 = sbAppend.append(str).append(". Keep a copy somewhere safe (Downloads, Drive, WhatsApp to yourself). Restore replaces all current data.");
        if (Logic.backupDue(this.lastBackupAt, System.currentTimeMillis())) {
            str2 = "\n\n⏰ " + (this.lastBackupAt <= 0 ? "No backup exported yet." : "Last backup was over a week ago.");
        }
        linearLayoutCard.addView(tv(sbAppend2.append(str2).toString(), 13, false, this.cMuted));
        addSpacer(linearLayoutCard, 8);
        Button buttonBtn = btn("Save backup to Downloads", this.cAccent, this.cOnAccent);
        buttonBtn.setOnClickListener(new View.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.214
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.saveBackupDownloads();
            }
        });
        linearLayoutCard.addView(buttonBtn);
        addSpacer(linearLayoutCard, 8);
        Button buttonBtn2 = btn("Share backup file", this.cInput, this.cText);
        buttonBtn2.setOnClickListener(new View.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.215
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.shareBackup();
            }
        });
        linearLayoutCard.addView(buttonBtn2);
        addSpacer(linearLayoutCard, 8);
        Button buttonBtn3 = btn("Restore from backup file", this.cInput, this.cSaving);
        buttonBtn3.setOnClickListener(new View.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.216
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.startRestorePicker();
            }
        });
        linearLayoutCard.addView(buttonBtn3);
        addSpacer(linearLayoutCard, 10);
        linearLayoutCard.addView(tv("Import from CSV", 15, true, this.cText));
        linearLayoutCard.addView(tv("Export a CSV from your other expense app, then choose it here. Duplicates are skipped automatically, so importing the same file twice is safe — re-importing after an update only adds what was missing, including transfers.", 13, false, this.cMuted));
        addSpacer(linearLayoutCard, 8);
        Button buttonBtn4 = btn("Import from CSV", this.cAccent, this.cOnAccent);
        buttonBtn4.setOnClickListener(new View.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.217
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.startImportPicker();
            }
        });
        linearLayoutCard.addView(buttonBtn4);
        this.content.addView(linearLayoutCard);
        LinearLayout linearLayoutCard2 = card();
        linearLayoutCard2.addView(tv("Export CSV", 16, true, this.cText));
        linearLayoutCard2.addView(tv("A spreadsheet of all entries, for viewing in Excel/Sheets. For a full backup you can restore later, use Backup & restore above.", 13, false, this.cMuted));
        addSpacer(linearLayoutCard2, 8);
        Button buttonBtn5 = btn("Export CSV (share)", this.cAccent, this.cOnAccent);
        buttonBtn5.setOnClickListener(new View.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.218
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.shareCsv();
            }
        });
        linearLayoutCard2.addView(buttonBtn5);
        addSpacer(linearLayoutCard2, 8);
        Button buttonBtn6 = btn("Save CSV to Downloads", this.cInput, this.cText);
        buttonBtn6.setOnClickListener(new View.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.219
            @Override // android.view.View.OnClickListener
            public void onClick(View view) {
                MainActivity.this.saveCsvDownloads();
            }
        });
        linearLayoutCard2.addView(buttonBtn6);
        this.content.addView(linearLayoutCard2);
    }

    void showSettingsPrivacy() {
        this.content.addView(settingsHeader("Privacy", true));
        LinearLayout linearLayoutCard = card();
        toggleRow(linearLayoutCard, "Hide amounts", "Mask every amount in the app with ••••", this.hideAmounts, new BoolSetter() { // from class: com.tracker.hisaab.MainActivity.220
            @Override // com.tracker.hisaab.MainActivity.BoolSetter
            public void set(boolean z) {
                MainActivity.this.hideAmounts = z;
            }
        }, false);
        addSpacer(linearLayoutCard, 6);
        linearLayoutCard.addView(tv("Hisaab works fully offline and Android Auto Backup is off, so nothing is copied to the cloud. No account, no ads, no tracking — your entries, photo and receipts stay on this phone unless you export a backup yourself.", 13, false, this.cMuted));
        this.content.addView(linearLayoutCard);
    }

    String appVersionName() {
        try {
            String v = getPackageManager().getPackageInfo(getPackageName(), 0).versionName;
            if (v != null && !v.trim().isEmpty()) return v;
        } catch (Exception ignored) {}
        return FALLBACK_VERSION_NAME;
    }

    int appVersionCode() {
        try {
            android.content.pm.PackageInfo info = getPackageManager().getPackageInfo(getPackageName(), 0);
            long code = Build.VERSION.SDK_INT >= 28 ? info.getLongVersionCode() : info.versionCode;
            if (code > 0) return (int) code;
        } catch (Exception ignored) {}
        return FALLBACK_VERSION_CODE;
    }

    void showSettingsAbout() {
        this.content.addView(settingsHeader("About", true));
        LinearLayout linearLayoutCard = card();
        LinearLayout linearLayoutHRow = hRow();
        linearLayoutHRow.addView(logoView(64));
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.addView(tv("Hisaab", 24, true, this.cText));
        linearLayout.addView(tv("Version " + appVersionName() + " (build " + appVersionCode() + ")", 13, true, this.cAccent));
        linearLayout.addView(tv("Built " + BUILD_DATE, 13, false, this.cMuted));
        linearLayoutHRow.addView(linearLayout, new LinearLayout.LayoutParams(0, -2, 1.0f));
        linearLayoutCard.addView(linearLayoutHRow);
        addSpacer(linearLayoutCard, 10);
        linearLayoutCard.addView(tv("Created with Muse", 15, true, this.cText));
        addSpacer(linearLayoutCard, 4);
        linearLayoutCard.addView(tv("Your daily hisaab in every currency · Works fully offline, your data stays on your phone.", 13, false, this.cMuted));
        addSpacer(linearLayoutCard, 10);
        linearLayoutCard.addView(tv("How totals work", 14, true, this.cText));
        addSpacer(linearLayoutCard, 4);
        linearLayoutCard.addView(tv("Spendable balance = opening balance + income − expenses − savings set aside ± transfers.\nSavings are counted in Saved totals and in goal progress, and deducted from spendable balance so the same money is never counted twice. Transfers and balance adjustments change account balances only — never income or spending totals.", 13, false, this.cMuted));
        addSpacer(linearLayoutCard, 10);
        linearLayoutCard.addView(tv("Acknowledgements", 14, true, this.cText));
        addSpacer(linearLayoutCard, 4);
        linearLayoutCard.addView(tv("Hisaab is an independent app with original code and design.", 13, false, this.cMuted));
        addSpacer(linearLayoutCard, 10);
        linearLayoutCard.addView(tv("Package com.tracker.hisaab · No account, no ads, no tracking.", 11, false, this.cMuted));
        addSpacer(linearLayoutCard, 14);
        Button upd = btn("Check for updates", this.cAccent, this.cOnAccent);
        upd.setPadding(dp(16), dp(12), dp(16), dp(12));
        upd.setBackground(rippleBg(this.cAccent, 16));
        upd.setContentDescription("Check for updates on GitHub. Current version " + appVersionName() + ".");
        upd.setOnClickListener(new View.OnClickListener() {
            @Override public void onClick(View view) {
                try {
                    startActivity(new Intent(Intent.ACTION_VIEW,
                        Uri.parse("https://github.com/mrbrown-mi/Hisaab/releases")));
                } catch (Exception e) {
                    toast("No browser found. Visit github.com/mrbrown-mi/Hisaab/releases");
                }
            }
        });
        linearLayoutCard.addView(upd);
        addSpacer(linearLayoutCard, 6);
        linearLayoutCard.addView(tv("Opens GitHub releases in your browser. Current version: " + appVersionName() + ".", 12, false, this.cMuted));
        this.content.addView(linearLayoutCard);
    }

    void showAdjustBalanceDialog(final Account account) {
        final double dAccountBalance = accountBalance(account);
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setPadding(dp(18), dp(8), dp(18), 0);
        linearLayout.addView(tv("Current balance in the app: " + money(account.currency, dAccountBalance), 14, false, this.cMuted));
        addSpacer(linearLayout, 8);
        linearLayout.addView(tv("Actual balance now (" + account.currency + ")", 13, true, this.cMuted));
        final EditText editTextInput = input("e.g. 394", String.format(Locale.US, "%.2f", Double.valueOf(dAccountBalance)), 12290);
        linearLayout.addView(editTextInput);
        linearLayout.addView(tv("The difference is added as a dated ‘Balance adjustment’ transfer. It fixes the balance without changing your income or spending totals.", 12, false, this.cMuted));
        builder().setTitle("Adjust balance · " + account.name).setView(linearLayout).setNegativeButton("Cancel", (DialogInterface.OnClickListener) null).setPositiveButton("Continue", new DialogInterface.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.221
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i) {
                double dEvalExpr = MainActivity.this.evalExpr(editTextInput.getText().toString());
                if (Double.isNaN(dEvalExpr)) {
                    MainActivity.this.toast("Enter a valid balance");
                    return;
                }
                final double dRound = Math.round((dEvalExpr - dAccountBalance) * 100.0d) / 100.0d;
                if (dRound == 0.0d) {
                    MainActivity.this.toast("Balance already matches");
                } else {
                    MainActivity.this.builder().setTitle("Confirm adjustment").setMessage("Current: " + MainActivity.this.money(account.currency, dAccountBalance) + "\nActual: " + MainActivity.this.money(account.currency, dEvalExpr) + "\nAdjustment: " + (dRound > 0.0d ? "+" : "−") + MainActivity.this.money(account.currency, Math.abs(dRound)) + "\n\nAdd this adjustment dated today?").setNegativeButton("Cancel", (DialogInterface.OnClickListener) null).setPositiveButton("Adjust", new DialogInterface.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.221.1
                        @Override // android.content.DialogInterface.OnClickListener
                        public void onClick(DialogInterface dialogInterface2, int i2) {
                            Category categoryFindCategory = MainActivity.this.findCategory("Balance adjustment", "transfer");
                            if (categoryFindCategory == null) {
                                categoryFindCategory = MainActivity.this.addCategory("Balance adjustment", "transfer");
                            }
                            Tx tx = new Tx();
                            MainActivity mainActivity = MainActivity.this;
                            long j = mainActivity.nextId;
                            mainActivity.nextId = 1 + j;
                            tx.id = j;
                            tx.type = "transfer";
                            tx.amount = Math.abs(dRound);
                            tx.categoryId = categoryFindCategory.id;
                            tx.accountId = account.id;
                            tx.fromAccountId = dRound < 0.0d ? account.id : 0L;
                            tx.toAccountId = dRound > 0.0d ? account.id : 0L;
                            tx.date = MainActivity.this.today();
                            tx.time = MainActivity.this.nowTime();
                            tx.note = "Balance adjustment";
                            tx.goalId = 0L;
                            MainActivity.this.txs.add(tx);
                            MainActivity.this.save();
                            MainActivity.this.show(MainActivity.this.screen);
                            MainActivity.this.toast("Balance adjusted to " + MainActivity.this.money(account.currency, MainActivity.this.accountBalance(account)));
                        }
                    }).show();
                }
            }
        }).show();
    }

    void showAccountDialog(Account account) {
        showAccountDialog(account, null, null);
    }

    void showAccountDialog(final Account account, final Account[] accountArr, final Runnable runnable) {
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        linearLayout.setPadding(dp(18), dp(8), dp(18), 0);
        final EditText editTextInput = input("Account name", account != null ? account.name : "", 1);
        linearLayout.addView(editTextInput);
        linearLayout.addView(tv("Currency", 13, true, this.cMuted));
        final String[] strArr = {account != null ? account.currency : this.primaryCurrency};
        linearLayout.addView(currencyButton(strArr, null));
        final String[] strArrEmojiSelectorRow = emojiSelectorRow(linearLayout, "Account icon", account != null ? accEmoji(account) : Logic.defaultAccountEmoji("Cash", "SAR"));
        final EditText editTextInput2 = input("Opening balance", account != null ? String.valueOf(account.opening) : "0", 12290);
        linearLayout.addView(editTextInput2);
        linearLayout.addView(tv("Opening balance = balance before your first entry. To fix today’s balance instead, use Adjust balance (tap the account card).", 12, false, this.cMuted));
        AlertDialog.Builder positiveButton = builder().setTitle(account != null ? "Edit account" : "Add account").setView(linearLayout).setNegativeButton("Cancel", (DialogInterface.OnClickListener) null).setPositiveButton("Save", new DialogInterface.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.222
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i) {
                double dEvalExpr = MainActivity.this.evalExpr(editTextInput2.getText().toString());
                if (editTextInput.getText().toString().trim().length() == 0 || Double.isNaN(dEvalExpr)) {
                    MainActivity.this.toast("Enter a name and valid opening balance");
                    return;
                }
                Account accountAddAccount = account != null ? account : MainActivity.this.addAccount(editTextInput.getText().toString().trim(), strArr[0], dEvalExpr);
                accountAddAccount.name = editTextInput.getText().toString().trim();
                accountAddAccount.currency = strArr[0];
                accountAddAccount.opening = dEvalExpr;
                accountAddAccount.emoji = strArrEmojiSelectorRow[0];
                if (accountArr != null) {
                    accountArr[0] = accountAddAccount;
                }
                MainActivity.this.save();
                if (runnable != null) {
                    runnable.run();
                } else {
                    MainActivity.this.show(MainActivity.this.screen);
                }
            }
        });
        if (account != null && runnable == null) {
            positiveButton.setNeutralButton("Delete account", new DialogInterface.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.223
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialogInterface, int i) {
                    MainActivity.this.showDeleteAccountDialog(account);
                }
            });
        }
        positiveButton.show();
    }

    void showCategoryDialog() {
        showCategoryDialog(null);
    }

    void showCategoryDialog(Category category) {
        showCategoryDialog(category, null, null, null);
    }

    void showCategoryDialog(final Category category, String str, final Category[] categoryArr, final Runnable runnable) {
        int i;
        LinearLayout linearLayout = new LinearLayout(this);
        linearLayout.setOrientation(1);
        int i2 = 0;
        linearLayout.setPadding(dp(18), dp(8), dp(18), 0);
        final EditText editTextInput = input("Category name", category != null ? category.name : "", 1);
        linearLayout.addView(editTextInput);
        ArrayList arrayList = new ArrayList();
        arrayList.add("Expense");
        arrayList.add("Income");
        arrayList.add("Saving");
        arrayList.add("Transfer");
        linearLayout.addView(tv("Type", 13, true, this.cMuted));
        String str2 = category != null ? category.type : str;
        if (str2 != null) {
            i = 0;
            for (int i3 = 0; i3 < arrayList.size(); i3++) {
                if (((String) arrayList.get(i3)).equalsIgnoreCase(str2)) {
                    i = i3;
                }
            }
        } else {
            i = 0;
        }
        final Spinner spinner = spinner(arrayList, i);
        linearLayout.addView(spinner);
        final String[] strArrEmojiSelectorRow = emojiSelectorRow(linearLayout, "Category icon", category != null && category.emoji != null ? category.emoji : "");
        AlertDialog.Builder positiveButton = builder().setTitle(category != null ? "Edit category" : "Add category").setView(linearLayout).setNegativeButton("Cancel", (DialogInterface.OnClickListener) null).setPositiveButton("Save", new DialogInterface.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.225
            @Override // android.content.DialogInterface.OnClickListener
            public void onClick(DialogInterface dialogInterface, int i7) {
                if (editTextInput.getText().toString().trim().length() == 0) {
                    MainActivity.this.toast("Enter a name");
                    return;
                }
                String strTrim = editTextInput.getText().toString().trim();
                String lowerCase = spinner.getSelectedItem().toString().toLowerCase(Locale.US);
                Category categoryAddCategory = category != null ? category : MainActivity.this.addCategory(strTrim, lowerCase);
                String str4 = strArrEmojiSelectorRow[0];
                if (str4 == null || str4.trim().length() == 0) {
                    if (category != null && category.emoji != null && category.emoji.startsWith("icon:")) {
                        str4 = category.emoji;
                    } else {
                        str4 = Logic.isLibraryIcon(Logic.categorySlug(strTrim)) ? "icon:" + Logic.categorySlug(strTrim) : Logic.defaultCategoryEmoji(strTrim, lowerCase);
                    }
                }
                categoryAddCategory.name = strTrim;
                categoryAddCategory.type = lowerCase;
                categoryAddCategory.emoji = str4;
                if (categoryArr != null) {
                    categoryArr[0] = categoryAddCategory;
                }
                MainActivity.this.save();
                if (runnable != null) {
                    runnable.run();
                } else {
                    MainActivity.this.show(MainActivity.this.screen);
                }
            }
        });
        if (category != null && runnable == null) {
            positiveButton.setNeutralButton("Delete category", new DialogInterface.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.226
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialogInterface, int i7) {
                    MainActivity.this.showDeleteCategoryDialog(category);
                }
            });
        }
        positiveButton.show();
    }

    String csvEscape(String str) {
        return "\"" + str.replace("\"", "\"\"") + "\"";
    }

    String buildCsv() {
        StringBuilder sb = new StringBuilder("date,time,type,amount,currency,category,account,from_account,to_account,goal,title,description,person,place,category_emoji,account_emoji,has_receipt\n");
        ArrayList arrayList = new ArrayList(this.txs);
        Collections.sort(arrayList, new Comparator<Tx>() { // from class: com.tracker.hisaab.MainActivity.227
            @Override // java.util.Comparator
            public int compare(Tx tx, Tx tx2) {
                int iCompareTo = tx.date.compareTo(tx2.date);
                if (iCompareTo != 0) {
                    return iCompareTo;
                }
                int iCompareTo2 = Logic.timeSortKey(tx.time).compareTo(Logic.timeSortKey(tx2.time));
                return iCompareTo2 != 0 ? iCompareTo2 : tx.id < tx2.id ? -1 : 1;
            }
        });
        Iterator it = arrayList.iterator();
        while (it.hasNext()) {
            Tx tx = (Tx) it.next();
            Category categoryCategoryById = categoryById(tx.categoryId);
            Account accountAccountById = accountById(tx.accountId);
            Goal goalGoalById = goalById(tx.goalId);
            Account accountAccountById2 = tx.fromAccountId != 0 ? accountById(tx.fromAccountId) : null;
            Account accountAccountById3 = tx.toAccountId != 0 ? accountById(tx.toAccountId) : null;
            sb.append(tx.date).append(',').append(tx.time == null ? "" : tx.time).append(',').append(tx.type).append(',').append(String.format(Locale.US, "%.2f", Double.valueOf(tx.amount))).append(',').append(txCurrency(tx)).append(',').append(csvEscape(categoryCategoryById == null ? "" : categoryCategoryById.name)).append(',').append(csvEscape(accountAccountById == null ? "" : accountAccountById.name)).append(',').append(csvEscape(accountAccountById2 == null ? "" : accountAccountById2.name)).append(',').append(csvEscape(accountAccountById3 == null ? "" : accountAccountById3.name)).append(',').append(csvEscape(goalGoalById == null ? "" : goalGoalById.name)).append(',').append(csvEscape(tx.note)).append(',').append(csvEscape(tx.description == null ? "" : tx.description)).append(',').append(csvEscape(tx.person == null ? "" : tx.person)).append(',').append(csvEscape(tx.place != null ? tx.place : "")).append(',').append(csvEscape(catEmoji(categoryCategoryById))).append(',').append(csvEscape(accEmoji(accountAccountById))).append(',').append((tx.receipt == null || tx.receipt.length() <= 0) ? "no" : "yes").append('\n');
        }
        return sb.toString();
    }

    void shareCsv() {
        try {
            File file = new File(getCacheDir(), "exports");
            file.mkdirs();
            FileOutputStream fileOutputStream = new FileOutputStream(new File(file, "hisaab.csv"));
            fileOutputStream.write(buildCsv().getBytes("UTF-8"));
            fileOutputStream.close();
            Uri uri = Uri.parse("content://com.tracker.hisaab.csvprovider/hisaab.csv");
            Intent intent = new Intent("android.intent.action.SEND");
            intent.setType("text/csv");
            intent.putExtra("android.intent.extra.STREAM", uri);
            intent.putExtra("android.intent.extra.SUBJECT", "Hisaab export");
            intent.addFlags(1);
            startActivity(Intent.createChooser(intent, "Export CSV"));
        } catch (Exception e) {
            toast("Export failed: " + e.getMessage());
        }
    }

    void saveCsvDownloads() {
        try {
            String str = "hisaab-" + today() + ".csv";
            if (Build.VERSION.SDK_INT >= 29) {
                ContentValues contentValues = new ContentValues();
                contentValues.put("_display_name", str);
                contentValues.put("mime_type", "text/csv");
                contentValues.put("relative_path", Environment.DIRECTORY_DOWNLOADS);
                Uri uriInsert = getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues);
                if (uriInsert == null) {
                    throw new Exception("Could not create file");
                }
                OutputStream outputStreamOpenOutputStream = getContentResolver().openOutputStream(uriInsert);
                outputStreamOpenOutputStream.write(buildCsv().getBytes("UTF-8"));
                outputStreamOpenOutputStream.close();
                toast("Saved to Downloads/" + str);
                return;
            }
            File externalFilesDir = getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS);
            if (externalFilesDir != null) {
                externalFilesDir.mkdirs();
            }
            File file = new File(externalFilesDir, str);
            FileOutputStream fileOutputStream = new FileOutputStream(file);
            fileOutputStream.write(buildCsv().getBytes("UTF-8"));
            fileOutputStream.close();
            toast("Saved to " + file.getAbsolutePath());
        } catch (Exception e) {
            toast("Save failed: " + e.getMessage());
        }
    }

    void startPhotoPicker() {
        try {
            Intent intent = new Intent("android.intent.action.OPEN_DOCUMENT");
            intent.addCategory("android.intent.category.OPENABLE");
            intent.setType("image/*");
            startActivityForResult(intent, REQ_PHOTO);
        } catch (Exception e) {
            toast("No photo picker available on this phone");
        }
    }

    void handlePhotoPicked(Uri uri) {
        try {
            BitmapFactory.Options options = new BitmapFactory.Options();
            options.inJustDecodeBounds = true;
            InputStream inputStreamOpenInputStream = getContentResolver().openInputStream(uri);
            BitmapFactory.decodeStream(inputStreamOpenInputStream, null, options);
            if (inputStreamOpenInputStream != null) {
                inputStreamOpenInputStream.close();
            }
            if (options.outWidth > 0 && options.outHeight > 0) {
                int i = 1;
                while (true) {
                    int i2 = i * 2;
                    if (options.outWidth / i2 < 512 || options.outHeight / i2 < 512) {
                        break;
                    } else {
                        i = i2;
                    }
                }
                BitmapFactory.Options options2 = new BitmapFactory.Options();
                options2.inSampleSize = i;
                InputStream inputStreamOpenInputStream2 = getContentResolver().openInputStream(uri);
                Bitmap bitmapDecodeStream = BitmapFactory.decodeStream(inputStreamOpenInputStream2, null, options2);
                if (inputStreamOpenInputStream2 != null) {
                    inputStreamOpenInputStream2.close();
                }
                if (bitmapDecodeStream == null) {
                    toast("Could not read that photo");
                    return;
                }
                try {
                    InputStream inputStreamOpenInputStream3 = getContentResolver().openInputStream(uri);
                    if (inputStreamOpenInputStream3 != null) {
                        int attributeInt = new ExifInterface(inputStreamOpenInputStream3).getAttributeInt("Orientation", 1);
                        Matrix matrix = new Matrix();
                        if (attributeInt == 6) {
                            matrix.postRotate(90.0f);
                        } else if (attributeInt == 3) {
                            matrix.postRotate(180.0f);
                        } else if (attributeInt == 8) {
                            matrix.postRotate(270.0f);
                        } else if (attributeInt == 2) {
                            matrix.postScale(-1.0f, 1.0f);
                        } else if (attributeInt == 4) {
                            matrix.postScale(1.0f, -1.0f);
                        }
                        if (!matrix.isIdentity()) {
                            bitmapDecodeStream = Bitmap.createBitmap(bitmapDecodeStream, 0, 0, bitmapDecodeStream.getWidth(), bitmapDecodeStream.getHeight(), matrix, true);
                        }
                        inputStreamOpenInputStream3.close();
                    }
                } catch (Exception e) {
                }
                int iMax = Math.max(bitmapDecodeStream.getWidth(), bitmapDecodeStream.getHeight());
                if (iMax > 512) {
                    float f = 512.0f / iMax;
                    bitmapDecodeStream = Bitmap.createScaledBitmap(bitmapDecodeStream, Math.max(1, Math.round(bitmapDecodeStream.getWidth() * f)), Math.max(1, Math.round(bitmapDecodeStream.getHeight() * f)), true);
                }
                File file = new File(getFilesDir(), "profile.tmp.jpg");
                FileOutputStream fileOutputStream = new FileOutputStream(file);
                bitmapDecodeStream.compress(Bitmap.CompressFormat.JPEG, 85, fileOutputStream);
                fileOutputStream.close();
                if (photoFile().exists()) {
                    photoFile().delete();
                }
                if (!file.renameTo(photoFile())) {
                    copyFile(file, photoFile());
                    file.delete();
                }
                loadProfilePhoto();
                save();
                show(this.screen);
                toast("Profile photo updated");
                if (this.onboardingPhotoPending && !this.welcomeDone) {
                    this.onboardingPhotoPending = false;
                    onboardingMode();
                }
                return;
            }
            toast("That file is not a readable image");
        } catch (Exception e2) {
            toast("Could not set photo: " + e2.getMessage());
        }
    }

    void removePhoto() {
        try {
            if (photoFile().exists()) {
                photoFile().delete();
            }
        } catch (Exception e) {
        }
        this.profileBitmap = null;
        show(this.screen);
        toast("Profile photo removed");
    }

    byte[] readAllBytes(InputStream inputStream, long j) throws Exception {
        ByteArrayOutputStream byteArrayOutputStream = new ByteArrayOutputStream();
        byte[] bArr = new byte[8192];
        long j2 = 0;
        while (true) {
            int i = inputStream.read(bArr);
            if (i != -1) {
                j2 += i;
                if (j > 0 && j2 > j) {
                    throw new Exception("File is too large");
                }
                byteArrayOutputStream.write(bArr, 0, i);
            } else {
                return byteArrayOutputStream.toByteArray();
            }
        }
    }

    void copyFile(File file, File file2) throws Exception {
        FileInputStream fileInputStream = new FileInputStream(file);
        FileOutputStream fileOutputStream = new FileOutputStream(file2);
        byte[] bArr = new byte[8192];
        while (true) {
            int i = fileInputStream.read(bArr);
            if (i == -1) {
                fileInputStream.close();
                fileOutputStream.close();
                return;
            }
            fileOutputStream.write(bArr, 0, i);
        }
    }

    String backupFileName() {
        return "Hisaab-backup-" + new SimpleDateFormat("yyyyMMdd-HHmm", Locale.US).format(new Date()) + ".json";
    }

    String buildBackupJson() throws Exception {
        File fileReceiptFile;
        JSONObject jSONObject = new JSONObject();
        jSONObject.put("format", "hisaab-tracker-backup");
        jSONObject.put("formatVersion", 4);
        jSONObject.put("appVersion", appVersionName());
        jSONObject.put("createdAt", new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).format(new Date()));
        jSONObject.put("data", buildDataJson());
        File filePhotoFile = photoFile();
        if (filePhotoFile.exists() && filePhotoFile.length() > 0) {
            FileInputStream fileInputStream = new FileInputStream(filePhotoFile);
            byte[] allBytes = readAllBytes(fileInputStream, 0L);
            fileInputStream.close();
            jSONObject.put("profilePhotoBase64", Base64.encodeToString(allBytes, 2));
        } else {
            jSONObject.put("profilePhotoBase64", JSONObject.NULL);
        }
        JSONObject jSONObject2 = new JSONObject();
        Iterator<Tx> it = this.txs.iterator();
        while (it.hasNext()) {
            Tx next = it.next();
            if (next.receipt != null && next.receipt.length() != 0) {
                String name = new File(next.receipt).getName();
                if (!jSONObject2.has(name) && (fileReceiptFile = receiptFile(name)) != null && fileReceiptFile.exists() && fileReceiptFile.length() > 0) {
                    FileInputStream fileInputStream2 = new FileInputStream(fileReceiptFile);
                    byte[] allBytes2 = readAllBytes(fileInputStream2, 0L);
                    fileInputStream2.close();
                    jSONObject2.put(name, Base64.encodeToString(allBytes2, 2));
                }
            }
        }
        jSONObject.put("receipts", jSONObject2);
        return jSONObject.toString(2);
    }

    void shareBackup() {
        try {
            String strBackupFileName = backupFileName();
            File file = new File(getCacheDir(), "exports");
            file.mkdirs();
            FileOutputStream fileOutputStream = new FileOutputStream(new File(file, strBackupFileName));
            fileOutputStream.write(buildBackupJson().getBytes("UTF-8"));
            fileOutputStream.close();
            Uri uri = Uri.parse("content://com.tracker.hisaab.csvprovider/" + strBackupFileName);
            Intent intent = new Intent("android.intent.action.SEND");
            intent.setType("application/json");
            intent.putExtra("android.intent.extra.STREAM", uri);
            intent.putExtra("android.intent.extra.SUBJECT", "Hisaab backup");
            intent.addFlags(1);
            this.lastBackupAt = System.currentTimeMillis();
            save();
            startActivity(Intent.createChooser(intent, "Share backup"));
        } catch (Exception e) {
            toast("Backup failed: " + e.getMessage());
        }
    }

    boolean saveBytesToDownloads(String str, String str2, byte[] bArr) throws Exception {
        try {
            if (Build.VERSION.SDK_INT >= 29) {
                ContentValues contentValues = new ContentValues();
                contentValues.put("_display_name", str);
                contentValues.put("mime_type", str2);
                contentValues.put("relative_path", Environment.DIRECTORY_DOWNLOADS);
                Uri uriInsert = getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, contentValues);
                if (uriInsert == null) {
                    throw new Exception("Could not create file");
                }
                OutputStream outputStreamOpenOutputStream = getContentResolver().openOutputStream(uriInsert);
                outputStreamOpenOutputStream.write(bArr);
                outputStreamOpenOutputStream.close();
                toast("Saved to Downloads/" + str);
                return true;
            }
            File externalFilesDir = getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS);
            if (externalFilesDir != null) {
                externalFilesDir.mkdirs();
            }
            File file = new File(externalFilesDir, str);
            FileOutputStream fileOutputStream = new FileOutputStream(file);
            fileOutputStream.write(bArr);
            fileOutputStream.close();
            toast("Saved to " + file.getAbsolutePath());
            return true;
        } catch (Exception e) {
            toast("Save failed: " + e.getMessage());
            return false;
        }
    }

    void saveBackupDownloads() {
        try {
            if (saveBytesToDownloads(backupFileName(), "application/json", buildBackupJson().getBytes("UTF-8"))) {
                this.lastBackupAt = System.currentTimeMillis();
                save();
            }
        } catch (Exception e) {
            toast("Backup failed: " + e.getMessage());
        }
    }

    void startRestorePicker() {
        try {
            Intent intent = new Intent("android.intent.action.OPEN_DOCUMENT");
            intent.addCategory("android.intent.category.OPENABLE");
            intent.setType("*/*");
            intent.putExtra("android.intent.extra.MIME_TYPES", new String[]{"application/json", "text/plain", "*/*"});
            startActivityForResult(intent, REQ_RESTORE);
        } catch (Exception e) {
            toast("No file picker available on this phone");
        }
    }

    void handleRestorePicked(Uri uri) {
        final byte[] bArrDecode;
        try {
            InputStream inputStreamOpenInputStream = getContentResolver().openInputStream(uri);
            if (inputStreamOpenInputStream == null) {
                throw new Exception("Could not open file");
            }
            byte[] allBytes = readAllBytes(inputStreamOpenInputStream, 157286400L);
            inputStreamOpenInputStream.close();
            JSONObject jSONObject = new JSONObject(new String(allBytes, "UTF-8"));
            String strOptString = jSONObject.optString("format", "");
            if (!"hisaab-tracker-backup".equals(strOptString) && !"daily-expense-tracker-backup".equals(strOptString)) {
                throw new Exception("This is not a Hisaab backup file");
            }
            JSONObject jSONObjectOptJSONObject = jSONObject.optJSONObject("data");
            if (jSONObjectOptJSONObject == null) {
                throw new Exception("Backup has no data section");
            }
            if (jSONObjectOptJSONObject.optJSONArray("accounts") == null || jSONObjectOptJSONObject.optJSONArray("categories") == null || jSONObjectOptJSONObject.optJSONArray("transactions") == null) {
                throw new Exception("Backup data is incomplete");
            }
            final Snapshot snapshot = parseSnapshot(jSONObjectOptJSONObject);
            if (snapshot.accounts.isEmpty() || snapshot.categories.isEmpty()) {
                throw new Exception("Backup has no accounts or categories");
            }
            String strReplace = jSONObject.optString("createdAt", "unknown date").replace("T", " ");
            if (!jSONObject.isNull("profilePhotoBase64")) {
                bArrDecode = Base64.decode(jSONObject.getString("profilePhotoBase64"), 0);
                if (BitmapFactory.decodeByteArray(bArrDecode, 0, bArrDecode.length) == null) {
                    throw new Exception("Backup photo is corrupt");
                }
            } else {
                bArrDecode = null;
            }
            JSONObject jSONObjectOptJSONObject2 = jSONObject.optJSONObject("receipts");
            if (jSONObjectOptJSONObject2 != null) {
                Iterator<String> itKeys = jSONObjectOptJSONObject2.keys();
                while (itKeys.hasNext()) {
                    String name = new File(itKeys.next()).getName();
                    if (name.length() != 0) {
                        byte[] bArrDecode2 = Base64.decode(jSONObjectOptJSONObject2.getString(name), 0);
                        if (BitmapFactory.decodeByteArray(bArrDecode2, 0, bArrDecode2.length) == null) {
                            throw new Exception("A receipt photo in the backup is corrupt");
                        }
                        snapshot.receipts.put(name, bArrDecode2);
                    }
                }
            }
            builder().setTitle("Restore backup?").setMessage("Backup from " + strReplace + "\n\n" + snapshot.txs.size() + " entries · " + snapshot.goals.size() + " goals · " + snapshot.budgets.size() + " budgets · " + snapshot.accounts.size() + " accounts\nProfile: " + snapshot.profileName + (bArrDecode != null ? " (with photo)" : "") + (snapshot.receipts.isEmpty() ? "" : "\nReceipt photos: " + snapshot.receipts.size()) + "\n\nThis replaces ALL current data in the app. Continue?").setNegativeButton("Cancel", (DialogInterface.OnClickListener) null).setPositiveButton("Restore", new DialogInterface.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.228
                @Override // android.content.DialogInterface.OnClickListener
                public void onClick(DialogInterface dialogInterface, int i) {
                    MainActivity.this.doRestore(snapshot, bArrDecode);
                }
            }).show();
        } catch (Exception e) {
            toast("Restore cancelled — " + e.getMessage() + ". Your current data is unchanged.");
            if (!this.welcomeDone) {
                maybeShowWelcome();
            }
        }
    }

    void deleteDirRecursive(File file) {
        File[] fileArrListFiles;
        if (file == null || !file.exists()) {
            return;
        }
        if (file.isDirectory() && (fileArrListFiles = file.listFiles()) != null) {
            for (File file2 : fileArrListFiles) {
                deleteDirRecursive(file2);
            }
        }
        file.delete();
    }

    void doRestore(Snapshot snapshot, byte[] bArr) {
        File file = new File(getFilesDir(), "data-before-restore.json");
        File file2 = new File(getFilesDir(), "profile-before-restore.jpg");
        File file3 = new File(getFilesDir(), "receipts-before-restore");
        boolean zExists = photoFile().exists();
        boolean zExists2 = receiptsDir().exists();
        try {
            if (dataFile().exists()) {
                copyFile(dataFile(), file);
            }
            if (zExists) {
                copyFile(photoFile(), file2);
            }
            deleteDirRecursive(file3);
            if (zExists2 && !receiptsDir().renameTo(file3)) {
                throw new Exception("Could not set current receipts aside");
            }
            applySnapshot(snapshot);
            File fileReceiptsDir = receiptsDir();
            for (Map.Entry<String, byte[]> entry : snapshot.receipts.entrySet()) {
                FileOutputStream fileOutputStream = new FileOutputStream(new File(fileReceiptsDir, entry.getKey()));
                fileOutputStream.write(entry.getValue());
                fileOutputStream.close();
            }
            if (bArr != null) {
                FileOutputStream fileOutputStream2 = new FileOutputStream(photoFile());
                fileOutputStream2.write(bArr);
                fileOutputStream2.close();
            } else if (photoFile().exists()) {
                photoFile().delete();
            }
            this.welcomeDone = true;
            save();
            loadProfilePhoto();
            file.delete();
            file2.delete();
            deleteDirRecursive(file3);
            this.settingsSection = null;
            this.screen = "Home";
            show(this.screen);
            toast("Backup restored — " + snapshot.txs.size() + " entries");
        } catch (Exception e) {
            try {
                if (file.exists()) {
                    copyFile(file, dataFile());
                    FileInputStream fileInputStream = new FileInputStream(file);
                    String str = new String(readAllBytes(fileInputStream, 0L), "UTF-8");
                    fileInputStream.close();
                    applySnapshot(parseSnapshot(new JSONObject(str)));
                }
                if (zExists && file2.exists()) {
                    copyFile(file2, photoFile());
                } else if (photoFile().exists()) {
                    photoFile().delete();
                }
                if (file3.exists()) {
                    deleteDirRecursive(receiptsDir());
                    file3.renameTo(receiptsDir());
                }
                loadProfilePhoto();
            } catch (Exception e2) {
            }
            show(this.screen);
            toast("Restore failed, your previous data was kept: " + e.getMessage());
        }
    }

    void showDataBackupDialog() {
        LinearLayout linearLayout = new LinearLayout(this);
        char c = 1;
        linearLayout.setOrientation(1);
        linearLayout.setPadding(dp(18), dp(8), dp(18), dp(6));
        linearLayout.addView(tv("Export a CSV from your other expense app, then choose it here. Duplicates are skipped automatically, so importing the same file twice is safe — re-importing only adds what was missing, including transfers.", 13, false, this.cMuted));
        addSpacer(linearLayout, 10);
        final AlertDialog[] alertDialogArr = new AlertDialog[1];
        String[][] strArr = {new String[]{"Import from CSV", "import"}, new String[]{"Save backup to Downloads", "bkdl"}, new String[]{"Share backup file", "bkshare"}, new String[]{"Restore from backup file", "restore"}, new String[]{"Export CSV (share)", "csv"}};
        int i = 0;
        while (i < 5) {
            final String[] strArr2 = strArr[i];
            boolean zEquals = "import".equals(strArr2[c]);
            Button buttonBtn = btn(strArr2[0], zEquals ? this.cAccent : this.cInput, zEquals ? this.cOnAccent : this.cText);
            buttonBtn.setGravity(8388627);
            buttonBtn.setPadding(dp(14), dp(12), dp(14), dp(12));
            buttonBtn.setBackground(rippleBg(zEquals ? this.cAccent : this.cInput, 14));
            buttonBtn.setOnClickListener(new View.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.229
                @Override // android.view.View.OnClickListener
                public void onClick(View view) {
                    if (alertDialogArr[0] != null) {
                        alertDialogArr[0].dismiss();
                    }
                    if (!"import".equals(strArr2[1])) {
                        if (!"bkdl".equals(strArr2[1])) {
                            if (!"bkshare".equals(strArr2[1])) {
                                if (!"restore".equals(strArr2[1])) {
                                    MainActivity.this.shareCsv();
                                    return;
                                } else {
                                    MainActivity.this.startRestorePicker();
                                    return;
                                }
                            }
                            MainActivity.this.shareBackup();
                            return;
                        }
                        MainActivity.this.saveBackupDownloads();
                        return;
                    }
                    MainActivity.this.startImportPicker();
                }
            });
            linearLayout.addView(buttonBtn);
            addSpacer(linearLayout, 8);
            i++;
            c = 1;
        }
        alertDialogArr[0] = builder().setTitle("Data & Backup").setView(linearLayout).setNegativeButton("Close", (DialogInterface.OnClickListener) null).show();
    }

    void startImportPicker() {
        try {
            Intent intent = new Intent("android.intent.action.OPEN_DOCUMENT");
            intent.addCategory("android.intent.category.OPENABLE");
            intent.setType("*/*");
            intent.putExtra("android.intent.extra.MIME_TYPES", new String[]{"text/csv", "text/plain", "text/*", "application/csv", "application/vnd.ms-excel", "*/*"});
            startActivityForResult(intent, REQ_IMPORT);
        } catch (Exception e) {
            toast("No file picker available on this phone");
        }
    }

    String displayName(Uri uri) {
        try {
            Cursor cursorQuery = getContentResolver().query(uri, null, null, null, null);
            if (cursorQuery != null) {
                int columnIndex = cursorQuery.getColumnIndex("_display_name");
                if (columnIndex >= 0 && cursorQuery.moveToFirst()) {
                    String string = cursorQuery.getString(columnIndex);
                    cursorQuery.close();
                    if (string != null) {
                        return string;
                    }
                }
                cursorQuery.close();
                return "CSV file";
            }
            return "CSV file";
        } catch (Exception e) {
            return "CSV file";
        }
    }

    String decodeTextBytes(byte[] bArr) throws Exception {
        if (bArr.length >= 2 && (bArr[0] & 255) == 255 && (bArr[1] & 255) == 254) {
            return new String(bArr, 2, bArr.length - 2, "UTF-16LE");
        }
        if (bArr.length >= 2 && (bArr[0] & 255) == 254 && (bArr[1] & 255) == 255) {
            return new String(bArr, 2, bArr.length - 2, "UTF-16BE");
        }
        if (bArr.length >= 3 && (bArr[0] & 255) == 239 && (bArr[1] & 255) == 187 && (bArr[2] & 255) == 191) {
            return new String(bArr, 3, bArr.length - 3, "UTF-8");
        }
        int iMin = Math.min(bArr.length, 400);
        int i = 0;
        for (int i2 = 0; i2 < iMin; i2++) {
            if (bArr[i2] == 0) {
                i++;
            }
        }
        return (iMin <= 0 || i <= iMin / 5) ? new String(bArr, "UTF-8") : new String(bArr, "UTF-16LE");
    }

    static class PlanRow {
        String accountName;
        String categoryName;
        String currency;
        String note;
        CsvImporter.Row r;
        String description = "";
        String fromName = "";
        String toName = "";
        String fromCurrency = "";
        String toCurrency = "";

        PlanRow() {
        }
    }

    static class ImportPlan {
        final ArrayList<PlanRow> rows = new ArrayList<>();
        final ArrayList<String> newAccounts = new ArrayList<>();
        final ArrayList<String> newCategories = new ArrayList<>();
        final ArrayList<String> newGoals = new ArrayList<>();
        final HashMap<String, Double> goalTargets = new HashMap<>();
        final HashMap<String, String> goalCurrencies = new HashMap<>();
        int duplicates = 0;
        String minDate = null;
        String maxDate = null;

        ImportPlan() {
        }
    }

    Account findAccount(String str, String str2) {
        Iterator<Account> it = this.accounts.iterator();
        while (it.hasNext()) {
            Account next = it.next();
            if (next.name.equalsIgnoreCase(str) && next.currency.equals(str2)) {
                return next;
            }
        }
        return null;
    }

    Account findAccountAny(String str) {
        Iterator<Account> it = this.accounts.iterator();
        Account account = null;
        while (it.hasNext()) {
            Account next = it.next();
            if (next.name.equalsIgnoreCase(str)) {
                if (this.primaryCurrency.equals(next.currency)) {
                    return next;
                }
                if (account == null) {
                    account = next;
                }
            }
        }
        return account;
    }

    Category findCategory(String str, String str2) {
        Iterator<Category> it = this.categories.iterator();
        while (it.hasNext()) {
            Category next = it.next();
            if (next.name.equalsIgnoreCase(str) && next.type.equals(str2)) {
                return next;
            }
        }
        return null;
    }

    Goal findGoal(String str) {
        Iterator<Goal> it = this.goals.iterator();
        while (it.hasNext()) {
            Goal next = it.next();
            if (next.name.equalsIgnoreCase(str)) {
                return next;
            }
        }
        return null;
    }

    ImportPlan buildImportPlan(CsvImporter.Result result) {
        String str;
        String str2;
        String strNormalize;
        HashSet hashSet;
        HashSet hashSet2;
        String[] strArr;
        String strFingerprint;
        String str3;
        Iterator<CsvImporter.Row> it;
        String str4;
        String str5;
        String str6;
        int i;
        String strFingerprint2;
        ImportPlan importPlan = new ImportPlan();
        HashSet hashSet3 = new HashSet();
        Iterator<Tx> it2 = this.txs.iterator();
        while (true) {
            str = "transfer";
            String str7 = "";
            if (!it2.hasNext()) {
                break;
            }
            Tx next = it2.next();
            Category categoryCategoryById = categoryById(next.categoryId);
            Account accountAccountById = accountById(next.accountId);
            String[] strArr2 = {CsvImporter.legacyNote(next.note, next.description, next.person, next.place), CsvImporter.legacyNote(next.note, next.person, next.place)};
            if ("transfer".equals(next.type)) {
                Account accountAccountById2 = accountById(next.fromAccountId);
                Account accountAccountById3 = accountById(next.toAccountId);
                int i2 = 0;
                for (int i3 = 2; i2 < i3; i3 = 2) {
                    String str8 = str7;
                    Account account = accountAccountById2;
                    hashSet3.add(CsvImporter.transferFingerprint(next.date, next.amount, (next.fromAccountId == 0 || accountAccountById2 == null) ? str8 : accountAccountById2.name, (next.toAccountId == 0 || accountAccountById3 == null) ? str8 : accountAccountById3.name, strArr2[i2]));
                    i2++;
                    accountAccountById2 = account;
                    str7 = str8;
                }
            } else {
                for (int i4 = 0; i4 < 2; i4++) {
                    hashSet3.add(CsvImporter.fingerprint(next.date, next.amount, next.type, categoryCategoryById == null ? "" : categoryCategoryById.name, accountAccountById == null ? "" : accountAccountById.name, strArr2[i4]));
                }
            }
        }
        HashSet hashSet4 = new HashSet();
        HashSet hashSet5 = new HashSet();
        Iterator<CsvImporter.Row> it3 = result.rows.iterator();
        while (it3.hasNext()) {
            CsvImporter.Row next2 = it3.next();
            boolean zEquals = str.equals(next2.type);
            String str9 = next2.account.length() > 0 ? next2.account : "Cash";
            if (next2.category.length() > 0) {
                str2 = next2.category;
            } else if ("income".equals(next2.type)) {
                str2 = "Other Income";
            } else if ("saving".equals(next2.type)) {
                str2 = "General Savings";
            } else {
                str2 = zEquals ? "Transfer" : "Other Expense";
            }
            String str10 = next2.note;
            if (Currencies.isValid(next2.currency)) {
                strNormalize = Currencies.normalize(next2.currency, this.primaryCurrency);
            } else if (next2.currency.length() > 0) {
                strNormalize = this.primaryCurrency;
                str10 = (str10.length() > 0 ? str10 + " " : "") + "[orig. " + next2.currency + "]";
            } else {
                Account accountFindAccountAny = findAccountAny(str9);
                strNormalize = accountFindAccountAny != null ? accountFindAccountAny.currency : this.primaryCurrency;
            }
            String[] strArr3 = {CsvImporter.legacyNote(str10, next2.description, next2.person, next2.place), CsvImporter.legacyNote(str10, next2.person, next2.place)};
            int i5 = 0;
            boolean z = false;
            while (i5 < 2) {
                String str11 = strArr3[i5];
                if (zEquals) {
                    str3 = str;
                    it = it3;
                    str6 = str9;
                    str4 = str10;
                    i = i5;
                    strFingerprint2 = CsvImporter.transferFingerprint(next2.date, next2.amount, next2.fromAccount, next2.toAccount, str11);
                    str5 = strNormalize;
                } else {
                    str3 = str;
                    it = it3;
                    str4 = str10;
                    str5 = strNormalize;
                    str6 = str9;
                    i = i5;
                    strFingerprint2 = CsvImporter.fingerprint(next2.date, next2.amount, next2.type, str2, str6, str11);
                }
                if (hashSet3.contains(strFingerprint2)) {
                    z = true;
                }
                i5 = i + 1;
                strNormalize = str5;
                str10 = str4;
                str9 = str6;
                str = str3;
                it3 = it;
            }
            String str12 = str;
            Iterator<CsvImporter.Row> it4 = it3;
            String str13 = str9;
            String str14 = str10;
            String str15 = strNormalize;
            if (z) {
                importPlan.duplicates++;
                it3 = it4;
                str = str12;
            } else {
                int i6 = 0;
                while (i6 < 2) {
                    String str16 = strArr3[i6];
                    if (zEquals) {
                        strArr = strArr3;
                        strFingerprint = CsvImporter.transferFingerprint(next2.date, next2.amount, next2.fromAccount, next2.toAccount, str16);
                    } else {
                        strArr = strArr3;
                        strFingerprint = CsvImporter.fingerprint(next2.date, next2.amount, next2.type, str2, str13, str16);
                    }
                    hashSet3.add(strFingerprint);
                    i6++;
                    str13 = str13;
                    strArr3 = strArr;
                }
                String str17 = str13;
                PlanRow planRow = new PlanRow();
                planRow.r = next2;
                planRow.currency = str15;
                planRow.accountName = str17;
                planRow.categoryName = str2;
                planRow.note = str14;
                planRow.description = next2.description;
                if (zEquals) {
                    planRow.fromName = next2.fromAccount;
                    planRow.toName = next2.toAccount;
                    Account accountFindAccountAny2 = planRow.fromName.length() > 0 ? findAccountAny(planRow.fromName) : null;
                    Account accountFindAccountAny3 = planRow.toName.length() > 0 ? findAccountAny(planRow.toName) : null;
                    planRow.fromCurrency = (accountFindAccountAny2 == null || next2.currency.length() != 0) ? str15 : accountFindAccountAny2.currency;
                    planRow.toCurrency = (accountFindAccountAny3 == null || next2.currency.length() != 0) ? str15 : accountFindAccountAny3.currency;
                    if (Currencies.isValid(next2.currency)) {
                        planRow.fromCurrency = str15;
                        planRow.toCurrency = str15;
                    }
                }
                importPlan.rows.add(planRow);
                if (importPlan.minDate == null || next2.date.compareTo(importPlan.minDate) < 0) {
                    importPlan.minDate = next2.date;
                }
                if (importPlan.maxDate == null || next2.date.compareTo(importPlan.maxDate) > 0) {
                    importPlan.maxDate = next2.date;
                }
                if (zEquals) {
                    String[][] strArr4 = {new String[]{planRow.fromName, planRow.fromCurrency}, new String[]{planRow.toName, planRow.toCurrency}};
                    int i7 = 0;
                    while (i7 < 2) {
                        String[] strArr5 = strArr4[i7];
                        if (strArr5[0].length() == 0) {
                            hashSet2 = hashSet3;
                        } else {
                            hashSet2 = hashSet3;
                            String str18 = strArr5[0].toLowerCase(Locale.US) + "|" + strArr5[1];
                            if (findAccount(strArr5[0], strArr5[1]) == null && !hashSet4.contains(str18)) {
                                hashSet4.add(str18);
                                importPlan.newAccounts.add(strArr5[0] + " (" + strArr5[1] + ")");
                            }
                        }
                        i7++;
                        hashSet3 = hashSet2;
                    }
                    hashSet = hashSet3;
                } else {
                    hashSet = hashSet3;
                    String str19 = str17.toLowerCase(Locale.US) + "|" + str15;
                    if (findAccount(str17, str15) == null && !hashSet4.contains(str19)) {
                        hashSet4.add(str19);
                        importPlan.newAccounts.add(str17 + " (" + str15 + ")");
                    }
                }
                String str20 = str2.toLowerCase(Locale.US) + "|" + next2.type;
                if (findCategory(str2, next2.type) == null && !hashSet5.contains(str20)) {
                    hashSet5.add(str20);
                    importPlan.newCategories.add(str2);
                }
                if (next2.goal.length() > 0) {
                    Double d = importPlan.goalTargets.get(next2.goal);
                    importPlan.goalTargets.put(next2.goal, Double.valueOf((d == null ? 0.0d : d.doubleValue()) + next2.amount));
                    importPlan.goalCurrencies.put(next2.goal, str15);
                    if (findGoal(next2.goal) == null && !importPlan.newGoals.contains(next2.goal)) {
                        importPlan.newGoals.add(next2.goal);
                    }
                }
                it3 = it4;
                hashSet3 = hashSet;
                str = str12;
            }
        }
        return importPlan;
    }

    void handleImportPicked(Uri uri) {
        String str;
        boolean z;
        int i;
        String str2;
        int i2;
        String str3;
        String str4;
        HashMap map;
        double d;
        double dNetBalanceEffect;
        int i3;
        int i4;
        String[] strArr;
        String str5;
        String str6 = "OK";
        String strDisplayName = displayName(uri);
        try {
            InputStream inputStreamOpenInputStream = getContentResolver().openInputStream(uri);
            if (inputStreamOpenInputStream != null) {
                byte[] allBytes = readAllBytes(inputStreamOpenInputStream, 26214400L);
                inputStreamOpenInputStream.close();
                if (allBytes.length == 0) {
                    throw new Exception("The file is empty");
                }
                CsvImporter.Result result = CsvImporter.parse(decodeTextBytes(allBytes));
                if (result.error != null) {
                    builder().setTitle("Import failed").setMessage(result.error + "\n\nYour current data is unchanged. The first line (header row) of the CSV is enough to help adapt the importer.").setPositiveButton("OK", (DialogInterface.OnClickListener) null).show();
                    return;
                }
                final ImportPlan importPlanBuildImportPlan = buildImportPlan(result);
                HashMap map2 = new HashMap();
                Iterator<PlanRow> it = importPlanBuildImportPlan.rows.iterator();
                while (true) {
                    str = "|";
                    z = true;
                    i = 0;
                    if (!it.hasNext()) {
                        break;
                    }
                    PlanRow next = it.next();
                    String str7 = next.r.type + "|" + next.currency;
                    double[] dArr = (double[]) map2.get(str7);
                    if (dArr == null) {
                        dArr = new double[2];
                        map2.put(str7, dArr);
                    }
                    dArr[0] = dArr[0] + 1.0d;
                    dArr[1] = dArr[1] + next.r.amount;
                }
                StringBuilder sb = new StringBuilder();
                sb.append(strDisplayName).append("\n\n");
                sb.append(result.totalDataRows).append(" rows found · ").append(importPlanBuildImportPlan.rows.size()).append(" to import\n");
                LinkedHashSet linkedHashSet = new LinkedHashSet();
                linkedHashSet.add(this.primaryCurrency);
                Iterator<PlanRow> it2 = importPlanBuildImportPlan.rows.iterator();
                while (it2.hasNext()) {
                    linkedHashSet.add(it2.next().currency);
                }
                String[] strArr2 = {"income", "expense", "saving"};
                int i5 = 0;
                while (true) {
                    boolean z2 = z;
                    str2 = "\n";
                    i2 = i;
                    if (i5 >= 3) {
                        break;
                    }
                    String str8 = strArr2[i5];
                    Iterator it3 = linkedHashSet.iterator();
                    while (it3.hasNext()) {
                        String str9 = (String) it3.next();
                        LinkedHashSet linkedHashSet2 = linkedHashSet;
                        double[] dArr2 = (double[]) map2.get(str8 + str + str9);
                        if (dArr2 == null) {
                            strArr = strArr2;
                            str5 = str;
                        } else {
                            strArr = strArr2;
                            str5 = str;
                            sb.append("• ").append(str8).append(": ").append((int) dArr2[i2]).append(" entries, ").append(String.format(Locale.US, "%s %,.2f", str9, Double.valueOf(dArr2[z2 ? 1 : 0]))).append("\n");
                        }
                        linkedHashSet = linkedHashSet2;
                        str = str5;
                        strArr2 = strArr;
                    }
                    i5++;
                    z = z2;
                    i = i2;
                }
                LinkedHashSet linkedHashSet3 = linkedHashSet;
                if (importPlanBuildImportPlan.minDate != null) {
                    sb.append("Dates: ").append(importPlanBuildImportPlan.minDate).append(" to ").append(importPlanBuildImportPlan.maxDate).append("\n");
                }
                if (importPlanBuildImportPlan.duplicates > 0) {
                    sb.append("Duplicates skipped: ").append(importPlanBuildImportPlan.duplicates).append("\n");
                }
                HashMap map3 = new HashMap();
                HashMap map4 = new HashMap();
                HashMap map5 = new HashMap();
                Iterator it4 = linkedHashSet3.iterator();
                while (it4.hasNext()) {
                    String str10 = (String) it4.next();
                    map5.put(str10, Double.valueOf(balanceFor(str10)));
                }
                Iterator<PlanRow> it5 = importPlanBuildImportPlan.rows.iterator();
                int i6 = i2;
                int i7 = i6;
                while (true) {
                    double dDoubleValue = 0.0d;
                    if (!it5.hasNext()) {
                        break;
                    }
                    PlanRow next2 = it5.next();
                    Iterator<PlanRow> it6 = it5;
                    String str11 = str6;
                    if ("transfer".equals(next2.r.type)) {
                        int i8 = i6 + 1;
                        if (next2.r.assumedDirection) {
                            i7++;
                        }
                        dNetBalanceEffect = CsvImporter.netBalanceEffect(next2.r);
                        Double d2 = (Double) map3.get(next2.currency);
                        map3.put(next2.currency, Double.valueOf((d2 == null ? 0.0d : d2.doubleValue()) + dNetBalanceEffect));
                        if (next2.fromName.length() <= 0) {
                            i3 = i8;
                            str4 = str2;
                            i4 = i7;
                        } else {
                            i3 = i8;
                            i4 = i7;
                            String str12 = next2.fromName + " (" + next2.fromCurrency + ")";
                            Double d3 = (Double) map4.get(str12);
                            str4 = str2;
                            map4.put(str12, Double.valueOf((d3 == null ? 0.0d : d3.doubleValue()) - next2.r.amount));
                        }
                        if (next2.toName.length() > 0) {
                            String str13 = next2.toName + " (" + next2.toCurrency + ")";
                            Double d4 = (Double) map4.get(str13);
                            map4.put(str13, Double.valueOf((d4 == null ? 0.0d : d4.doubleValue()) + next2.r.amount));
                        }
                        map = map4;
                        i6 = i3;
                        i7 = i4;
                    } else {
                        str4 = str2;
                        if ("income".equals(next2.r.type)) {
                            map = map4;
                            d = next2.r.amount;
                        } else {
                            map = map4;
                            d = -next2.r.amount;
                        }
                        dNetBalanceEffect = d;
                    }
                    Double d5 = (Double) map5.get(next2.currency);
                    String str14 = next2.currency;
                    if (d5 != null) {
                        dDoubleValue = d5.doubleValue();
                    }
                    map5.put(str14, Double.valueOf(dDoubleValue + dNetBalanceEffect));
                    map4 = map;
                    str6 = str11;
                    str2 = str4;
                    it5 = it6;
                }
                String str15 = str6;
                HashMap map6 = map4;
                String str16 = str2;
                if (i6 <= 0) {
                    str3 = str16;
                } else {
                    sb.append("• transfer: ").append(i6).append(" entries");
                    Iterator it7 = linkedHashSet3.iterator();
                    while (true) {
                        if (!it7.hasNext()) {
                            break;
                        }
                        String str17 = (String) it7.next();
                        Double d6 = (Double) map3.get(str17);
                        if (d6 != null && d6.doubleValue() != 0.0d) {
                            sb.append(", net ").append(d6.doubleValue() <= 0.0d ? "−" : "+").append(String.format(Locale.US, "%s %,.2f", str17, Double.valueOf(Math.abs(d6.doubleValue()))));
                        }
                    }
                    sb.append(" (balance only, not income/spending)\n");
                    ArrayList arrayList = new ArrayList(map6.entrySet());
                    Collections.sort(arrayList, new Comparator<Map.Entry<String, Double>>() { // from class: com.tracker.hisaab.MainActivity.230
                        @Override // java.util.Comparator
                        public int compare(Map.Entry<String, Double> entry, Map.Entry<String, Double> entry2) {
                            return Double.compare(Math.abs(entry2.getValue().doubleValue()), Math.abs(entry.getValue().doubleValue()));
                        }
                    });
                    Iterator it8 = arrayList.iterator();
                    int i9 = i2;
                    while (it8.hasNext()) {
                        Map.Entry entry = (Map.Entry) it8.next();
                        if (((Double) entry.getValue()).doubleValue() == 0.0d || i9 >= 5) {
                            str16 = str16;
                        } else {
                            sb.append("   ").append((String) entry.getKey()).append(": ").append(((Double) entry.getValue()).doubleValue() > 0.0d ? "+" : "−").append(String.format(Locale.US, "%,.2f", Double.valueOf(Math.abs(((Double) entry.getValue()).doubleValue())))).append(str16);
                            i9++;
                        }
                    }
                    str3 = str16;
                    if (i7 > 0) {
                        sb.append("   (").append(i7).append(" transfer(s) had no direction in the file — counted as money in. Check the net above.)\n");
                    }
                }
                Iterator it9 = linkedHashSet3.iterator();
                while (it9.hasNext()) {
                    String str18 = (String) it9.next();
                    Double d7 = (Double) map5.get(str18);
                    if (d7 != null && d7.doubleValue() < 0.0d) {
                        sb.append("\nNote: ").append(str18).append(" balance after import would be ").append(String.format(Locale.US, "%s %,.2f", str18, Double.valueOf(d7.doubleValue()))).append(". An opening balance or transfers may be missing from the file — you can reconcile later with Accounts → tap account → Adjust balance.\n");
                    }
                }
                if (result.invalidRows > 0) {
                    sb.append("Invalid rows skipped: ").append(result.invalidRows).append(str3);
                }
                if (result.otherCurrencyRows > 0) {
                    sb.append("Unknown-currency rows: ").append(result.otherCurrencyRows).append(" (imported as ").append(this.primaryCurrency).append(", original currency noted)\n");
                }
                if (!importPlanBuildImportPlan.newAccounts.isEmpty()) {
                    sb.append("New accounts: ").append(joinList(importPlanBuildImportPlan.newAccounts)).append(str3);
                }
                if (!importPlanBuildImportPlan.newCategories.isEmpty()) {
                    sb.append("New categories: ").append(joinList(importPlanBuildImportPlan.newCategories)).append(str3);
                }
                if (!importPlanBuildImportPlan.newGoals.isEmpty()) {
                    sb.append("New goals: ").append(joinList(importPlanBuildImportPlan.newGoals)).append(str3);
                }
                if (result.inferredTypeNote.length() > 0) {
                    sb.append(str3).append(result.inferredTypeNote).append(str3);
                }
                if (importPlanBuildImportPlan.rows.isEmpty()) {
                    sb.append("\nNothing new to import — everything is already in the app or was skipped.");
                    builder().setTitle("Import preview").setMessage(sb.toString()).setPositiveButton(str15, (DialogInterface.OnClickListener) null).show();
                    return;
                } else {
                    builder().setTitle("Import preview").setMessage(sb.toString()).setNegativeButton("Cancel", (DialogInterface.OnClickListener) null).setPositiveButton("Import", new DialogInterface.OnClickListener() { // from class: com.tracker.hisaab.MainActivity.231
                        @Override // android.content.DialogInterface.OnClickListener
                        public void onClick(DialogInterface dialogInterface, int i10) {
                            MainActivity.this.commitImport(importPlanBuildImportPlan);
                        }
                    }).show();
                    return;
                }
            }
            throw new Exception("Could not open file");
        } catch (Exception e) {
            builder().setTitle("Import failed").setMessage(e.getMessage() + "\n\nYour current data is unchanged.").setPositiveButton("OK", (DialogInterface.OnClickListener) null).show();
        }
    }

    String joinList(ArrayList<String> arrayList) {
        StringBuilder sb = new StringBuilder();
        int iMin = Math.min(arrayList.size(), 8);
        for (int i = 0; i < iMin; i++) {
            if (i > 0) {
                sb.append(", ");
            }
            sb.append(arrayList.get(i));
        }
        if (arrayList.size() > iMin) {
            sb.append(" +").append(arrayList.size() - iMin).append(" more");
        }
        return sb.toString();
    }

    void commitImport(ImportPlan importPlan) {
        Account account;
        Account account2;
        long j;
        long j2;
        Account accountFindAccount;
        File file = new File(getFilesDir(), "data-before-import.json");
        try {
            if (dataFile().exists()) {
                copyFile(dataFile(), file);
            }
            Iterator<PlanRow> it = importPlan.rows.iterator();
            int i = 0;
            while (true) {
                Account accountFindAccount2 = null;
                if (!it.hasNext()) {
                    break;
                }
                PlanRow next = it.next();
                Account accountFindAccount3 = findAccount(next.accountName, next.currency);
                if (accountFindAccount3 == null) {
                    accountFindAccount3 = addAccount(next.accountName, next.currency, 0.0d);
                    if (next.r.accountEmoji != null && next.r.accountEmoji.trim().length() > 0) {
                        accountFindAccount3.emoji = next.r.accountEmoji.trim();
                    }
                }
                Category categoryFindCategory = findCategory(next.categoryName, next.r.type);
                if (categoryFindCategory == null) {
                    categoryFindCategory = addCategory(next.categoryName, next.r.type);
                    if (next.r.categoryEmoji != null && next.r.categoryEmoji.trim().length() > 0) {
                        categoryFindCategory.emoji = next.r.categoryEmoji.trim();
                    }
                }
                if (!"transfer".equals(next.r.type)) {
                    account = accountFindAccount3;
                    account2 = null;
                } else {
                    i++;
                    if (next.fromName.length() > 0) {
                        accountFindAccount = findAccount(next.fromName, next.fromCurrency);
                        if (accountFindAccount == null) {
                            accountFindAccount = addAccount(next.fromName, next.fromCurrency, 0.0d);
                            if (next.r.accountEmoji != null && next.r.accountEmoji.trim().length() > 0) {
                                accountFindAccount.emoji = next.r.accountEmoji.trim();
                            }
                        }
                    } else {
                        accountFindAccount = null;
                    }
                    if (next.toName.length() > 0 && (accountFindAccount2 = findAccount(next.toName, next.toCurrency)) == null) {
                        accountFindAccount2 = addAccount(next.toName, next.toCurrency, 0.0d);
                        if (next.r.accountEmoji != null && next.r.accountEmoji.trim().length() > 0) {
                            accountFindAccount2.emoji = next.r.accountEmoji.trim();
                        }
                    }
                    account = accountFindAccount != null ? accountFindAccount : accountFindAccount2;
                    Account account3 = accountFindAccount;
                    account2 = accountFindAccount2;
                    accountFindAccount2 = account3;
                }
                if (next.r.goal.length() > 0) {
                    Goal goalFindGoal = findGoal(next.r.goal);
                    if (goalFindGoal != null) {
                        j = 1;
                    } else {
                        goalFindGoal = new Goal();
                        j = 1;
                        long j3 = this.nextId;
                        this.nextId = j3 + 1;
                        goalFindGoal.id = j3;
                        goalFindGoal.name = next.r.goal;
                        Double d = importPlan.goalTargets.get(next.r.goal);
                        goalFindGoal.target = d == null ? next.r.amount : d.doubleValue();
                        String str = importPlan.goalCurrencies.get(next.r.goal);
                        if (str == null) {
                            str = next.currency;
                        }
                        goalFindGoal.currency = str;
                        goalFindGoal.deadline = "";
                        this.goals.add(goalFindGoal);
                    }
                    j2 = goalFindGoal.id;
                } else {
                    j = 1;
                    j2 = 0;
                }
                Tx tx = new Tx();
                long j4 = this.nextId;
                Iterator<PlanRow> it2 = it;
                int i2 = i;
                this.nextId = j4 + j;
                tx.id = j4;
                tx.type = next.r.type;
                tx.amount = next.r.amount;
                tx.categoryId = categoryFindCategory.id;
                tx.accountId = account.id;
                tx.fromAccountId = accountFindAccount2 != null ? accountFindAccount2.id : 0L;
                tx.toAccountId = account2 != null ? account2.id : 0L;
                tx.date = next.r.date;
                tx.time = next.r.time;
                tx.note = next.note;
                tx.description = next.description;
                tx.goalId = j2;
                tx.person = next.r.person;
                tx.place = next.r.place;
                this.txs.add(tx);
                it = it2;
                i = i2;
            }
            FileOutputStream fileOutputStream = new FileOutputStream(dataFile());
            fileOutputStream.write(buildDataJson().toString().getBytes("UTF-8"));
            fileOutputStream.close();
            this.screen = "Home";
            show(this.screen);
            StringBuilder sb = new StringBuilder();
            sb.append("Imported ").append(importPlan.rows.size()).append(" entries.");
            if (i > 0) {
                sb.append("\nIncluding ").append(i).append(" transfers (balance only).");
            }
            if (importPlan.duplicates > 0) {
                sb.append("\n").append(importPlan.duplicates).append(" duplicates were skipped.");
            }
            if (!importPlan.newAccounts.isEmpty()) {
                sb.append("\nNew accounts: ").append(joinList(importPlan.newAccounts));
            }
            if (!importPlan.newCategories.isEmpty()) {
                sb.append("\nNew categories: ").append(joinList(importPlan.newCategories));
            }
            builder().setTitle("Import complete").setMessage(sb.toString()).setPositiveButton("OK", (DialogInterface.OnClickListener) null).show();
        } catch (Exception e) {
            try {
                if (file.exists()) {
                    copyFile(file, dataFile());
                    FileInputStream fileInputStream = new FileInputStream(file);
                    String str2 = new String(readAllBytes(fileInputStream, 0L), "UTF-8");
                    fileInputStream.close();
                    applySnapshot(parseSnapshot(new JSONObject(str2)));
                }
            } catch (Exception e2) {
            }
            show(this.screen);
            toast("Import failed, your previous data was kept: " + e.getMessage());
        }
    }

    @Override // android.app.Activity
    protected void onActivityResult(int i, int i2, Intent intent) {
        super.onActivityResult(i, i2, intent);
        if (i == REQ_REPORT_PDF && (i2 != -1 || intent == null || intent.getData() == null)) {
            this.pendingPdfReport = null;
            return;
        }
        if (i2 != -1 || intent == null || intent.getData() == null) {
            if (i == REQ_RESTORE && !this.welcomeDone) {
                maybeShowWelcome();
            }
            if (i == REQ_PHOTO && this.onboardingPhotoPending && !this.welcomeDone) {
                this.onboardingPhotoPending = false;
                onboardingMode();
                return;
            }
            return;
        }
        if (i == REQ_REPORT_PDF) {
            ReportData r = this.pendingPdfReport;
            this.pendingPdfReport = null;
            if (r != null) {
                writeReportPdf(intent.getData(), r);
            }
            return;
        }
        if (i != REQ_PHOTO) {
            if (i != REQ_RESTORE) {
                if (i != REQ_IMPORT) {
                    if (i == REQ_RECEIPT) {
                        handleReceiptPicked(intent.getData());
                        return;
                    }
                    return;
                }
                handleImportPicked(intent.getData());
                return;
            }
            handleRestorePicked(intent.getData());
            return;
        }
        handlePhotoPicked(intent.getData());
    }
}
