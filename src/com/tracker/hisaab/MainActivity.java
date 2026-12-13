package com.tracker.hisaab;

import android.app.Activity;
import android.app.AlertDialog;
import android.app.Dialog;
import android.app.DatePickerDialog;
import android.app.TimePickerDialog;
import android.content.ContentValues;
import android.content.DialogInterface;
import android.content.Intent;
import android.content.res.Configuration;
import android.graphics.Bitmap;
import android.graphics.BitmapFactory;
import android.graphics.Canvas;
import android.graphics.Color;
import android.graphics.Matrix;
import android.graphics.Paint;
import android.graphics.Path;
import android.graphics.RectF;
import android.media.ExifInterface;
import android.util.Base64;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.graphics.drawable.StateListDrawable;
import android.graphics.drawable.ColorDrawable;
import android.graphics.drawable.RippleDrawable;
import android.content.res.ColorStateList;
import android.view.Window;
import android.view.animation.DecelerateInterpolator;
import android.view.ViewConfiguration;
import android.animation.ValueAnimator;
import android.net.Uri;
import android.os.Build;
import android.os.Bundle;
import android.os.Environment;
import android.provider.MediaStore;
import android.text.Editable;
import android.text.InputType;
import android.text.TextWatcher;
import android.text.SpannableString;
import android.text.Spanned;
import android.text.style.ImageSpan;
import android.graphics.drawable.Drawable;
import android.graphics.PixelFormat;
import android.view.ViewOutlineProvider;
import android.graphics.Outline;
import android.view.Gravity;
import android.view.MotionEvent;
import android.view.ScaleGestureDetector;
import android.view.View;
import android.view.ViewGroup;
import android.view.ViewParent;
import android.widget.AdapterView;
import android.widget.ArrayAdapter;
import android.widget.Button;
import android.widget.CheckBox;
import android.widget.DatePicker;
import android.widget.EditText;
import android.widget.FrameLayout;
import android.widget.ImageView;
import android.widget.LinearLayout;
import android.widget.ProgressBar;
import android.widget.ScrollView;
import android.widget.Spinner;
import android.widget.TextView;
import android.widget.TimePicker;
import android.widget.Toast;
import android.widget.HorizontalScrollView;

import org.json.JSONArray;
import org.json.JSONObject;

import java.io.BufferedReader;
import java.io.ByteArrayOutputStream;
import java.io.File;
import java.io.FileInputStream;
import java.io.FileOutputStream;
import java.io.InputStream;
import java.io.InputStreamReader;
import java.io.OutputStream;
import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Collections;
import java.util.Comparator;
import java.util.Date;
import java.util.HashMap;
import java.util.HashSet;
import java.util.LinkedHashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TreeSet;

public class MainActivity extends Activity {
    static class Account { long id; String name; String currency; double opening; String emoji=""; }
    static class Category { long id; String name; String type; String emoji=""; }
    static class Tx { long id; String type; double amount; long categoryId; long accountId; String date; String note; long goalId; long fromAccountId; long toAccountId; String person=""; String place=""; String description=""; String time=""; String receipt=""; }
    static class Budget { long id; long categoryId; double amount; String currency; String period; }
    static class Goal { long id; String name; double target; String currency; String deadline; }
    static class Template { long id; String name=""; String type="expense"; double amount=0; long categoryId; long accountId; String note=""; String person=""; String place=""; long goalId; String description=""; }
    static class Loan { long id; String person=""; String direction="lent"; double amount=0; double repaid=0; String currency="SAR"; long accountId; String date=""; String note=""; String linkedTxIds=""; }

    final ArrayList<Account> accounts = new ArrayList<Account>();
    final ArrayList<Category> categories = new ArrayList<Category>();
    final ArrayList<Tx> txs = new ArrayList<Tx>();
    final ArrayList<Budget> budgets = new ArrayList<Budget>();
    final ArrayList<Goal> goals = new ArrayList<Goal>();
    final ArrayList<Template> templates = new ArrayList<Template>();
    final ArrayList<Loan> loans = new ArrayList<Loan>();
    String accentPref = "peach";
    long lastBackupAt = 0;
    boolean welcomeDone = true;
    int lastQuoteIdx = -1;
    int quoteIdx = -1; // chosen fresh each cold start, tap to change
    long dataVersion = 0;
    final HashMap<String,Double> totalCache = new HashMap<String,Double>();
    final HashMap<String,Double> balanceCache = new HashMap<String,Double>();
    ArrayList<Tx> sortedCache = null;
    void invalidateCaches(){ dataVersion++; totalCache.clear(); balanceCache.clear(); sortedCache=null; }
    double rate = 0; // legacy: BDT per 1 SAR, user-set (kept for old backups)
    final HashMap<String,Double> userRates = new HashMap<String,Double>(); // "CUR>MAIN" -> multiplier
    long nextId = 1;
    String profileName = "My Hisaab";
    Bitmap profileBitmap = null;
    static final int REQ_PHOTO = 1001;
    static final int REQ_RESTORE = 1002;
    static final int REQ_IMPORT = 1003;
    static final int REQ_RECEIPT = 1004;
    interface ReceiptPick { void picked(String filename); }
    ReceiptPick pendingReceiptPick = null;

    String screen = "Home";
    String settingsSection = null; // null = Settings hub, else sub-screen key
    // v2.9 detail navigation: back stack of encoded frames
    // "screen|settingsSection|detailAccountId|detailCategoryId"
    final ArrayList<String> navStack = new ArrayList<String>();
    long detailAccountId = 0, detailCategoryId = 0;
    int detailAccountTxLimit = 60, detailCategoryTxLimit = 60;
    boolean accountCatDonut = false;
    int navDirection = 0; // 1 forward, -1 back, 0 tab/refresh (for transitions)
    View openSwipeFg = null; // foreground of the currently swiped-open row
    void closeOpenSwipe(View except){
        if(openSwipeFg!=null && openSwipeFg!=except){
            final View fg=openSwipeFg;
            fg.animate().translationX(0f).setDuration(260)
                .setInterpolator(new DecelerateInterpolator()).start();
        }
        if(except==null) openSwipeFg=null;
    }
    String encodeFrame(){
        return screen+"|"+(settingsSection==null?"":settingsSection)
            +"|"+detailAccountId+"|"+detailCategoryId;
    }
    void pushFrame(){ navStack.add(encodeFrame()); }
    boolean isDetailScreen(){ return "AccountDetail".equals(screen)||"CategoryDetail".equals(screen); }
    Account accountByIdExact(long id){ for(Account a:accounts) if(a.id==id) return a; return null; }
    // v2.8 scroll/state memory: scrollY per screen key (tab, Settings hub/sub-screen, ...)
    final HashMap<String,Integer> scrollPositions = new HashMap<String,Integer>();
    String currentScrollKey = null; // key of the content currently on screen
    String scrollKeyFor(String scr){
        if("Settings".equals(scr))
            return "Settings:"+(settingsSection==null?"hub":settingsSection);
        if("AccountDetail".equals(scr)) return "AccountDetail:"+detailAccountId;
        if("CategoryDetail".equals(scr)) return "CategoryDetail:"+detailCategoryId;
        return scr;
    }
    void captureScroll(){
        if(scrollView!=null && currentScrollKey!=null)
            scrollPositions.put(currentScrollKey,Integer.valueOf(scrollView.getScrollY()));
    }
    void rememberHScroll(final HorizontalScrollView hsv,final String key){
        Integer saved=scrollPositions.get("h:"+key);
        final int targetX=saved==null?0:saved.intValue();
        if(targetX>0) hsv.post(new Runnable(){ public void run(){ hsv.scrollTo(targetX,0); }});
        hsv.setOnScrollChangeListener(new View.OnScrollChangeListener(){
            public void onScrollChange(View v,int x,int y,int ox,int oy){
                scrollPositions.put("h:"+key,Integer.valueOf(x));
            }});
    }
    void restoreScroll(final int targetY){
        if(scrollView==null) return;
        if(targetY<=0){ scrollView.scrollTo(0,0); return; }
        // restore after the rebuilt content is laid out, clamped to max scroll;
        // run twice (post + short delay) so late-measuring cards/charts settle
        final Runnable r=new Runnable(){ public void run(){
            if(scrollView==null||content==null) return;
            int max=Math.max(0,content.getHeight()-scrollView.getHeight());
            scrollView.scrollTo(0,Math.min(targetY,max));
        }};
        scrollView.post(r);
        scrollView.postDelayed(r,60);
    }
    // v2.7 preferences (defaults = pre-v2.7 behaviour)
    boolean prefQuote = true;
    boolean prefDecimals = true;
    String prefDateFormat = "dmy";
    boolean prefSuggestions = true;
    boolean prefAutofillCatAcc = true;
    String prefDefaultEntryType = "expense";
    boolean prefKeypadDefault = true;
    String prefNavOrder = "Accounts,Reports,Search";
    boolean prefNavLabels = true;
    final java.util.HashMap<String,Boolean> prefHomeCards = new java.util.HashMap<String,Boolean>();
    boolean prefScHide = true, prefScBackup = true, prefScExport = true,
            prefScCustomize = true, prefScSettings = true;
    String prefIconShape = "rounded";
    String prefIconSize = "medium";
    boolean prefRowTime = true, prefRowAccount = true, prefRowCategory = true,
            prefRowPersonPlace = true, prefRowDescription = true, prefRowCompact = false;
    boolean homeCard(String key){
        Boolean b = prefHomeCards.get(key);
        return b == null || b.booleanValue();
    }
    boolean splashShown = false;
    android.os.Handler splashHandler = null;
    Runnable splashRunnable = null;
    View splashOverlay = null;
    String reportPeriod = "Month";
    String themePref = "system";
    boolean hideAmounts = false;
    String primaryCurrency = "SAR";
    String homeMonth = null;
    String reportMonth = null;
    Button fabBtn;
    ScrollView scrollView;
    String searchText = "";
    int searchLimit = 100;
    String filterType = "All";
    String filterMonth = "All months";

    boolean dark;
    int cBg, cCard, cText, cMuted, cAccent, cIncome, cExpense, cSaving, cBorder, cPeach, cBrown, cInput, cOnAccent;
    final int[] palette = {0xFF3B5BDB,0xFF1E9E57,0xFFF08C00,0xFF0CA678,0xFF7048E8,0xFFE64980,0xFF1098AD,0xFF66A80F,0xFFD64545,0xFF1971C2,0xFF9C6644,0xFF0B7285};
    LinearLayout content;
    LinearLayout navBar;
    LinearLayout stickyHeader;
    TextView titleView;

    protected void onSaveInstanceState(Bundle out){
        super.onSaveInstanceState(out);
        captureScroll();
        out.putString("screen",screen);
        out.putString("settingsSection",settingsSection);
        out.putString("homeMonth",homeMonth);
        out.putString("reportMonth",reportMonth);
        out.putString("searchText",searchText);
        out.putString("filterType",filterType);
        out.putString("filterMonth",filterMonth);
        out.putInt("searchLimit",searchLimit);
        out.putString("reportPeriod",reportPeriod);
        out.putSerializable("scrollPositions",new HashMap<String,Integer>(scrollPositions));
        out.putLong("detailAccountId",detailAccountId);
        out.putLong("detailCategoryId",detailCategoryId);
        out.putStringArrayList("navStack",new ArrayList<String>(navStack));
    }
    protected void onPause(){
        captureScroll();
        super.onPause();
    }
    protected void onCreate(Bundle b) {
        super.onCreate(b);
        if(b!=null){
            String sc=b.getString("screen"); if(sc!=null) screen=sc;
            settingsSection=b.getString("settingsSection");
            homeMonth=b.getString("homeMonth"); reportMonth=b.getString("reportMonth");
            String st=b.getString("searchText"); if(st!=null) searchText=st;
            String ft=b.getString("filterType"); if(ft!=null) filterType=ft;
            String fm=b.getString("filterMonth"); if(fm!=null) filterMonth=fm;
            searchLimit=b.getInt("searchLimit",100);
            String rp=b.getString("reportPeriod"); if(rp!=null) reportPeriod=rp;
            detailAccountId=b.getLong("detailAccountId",0);
            detailCategoryId=b.getLong("detailCategoryId",0);
            ArrayList<String> ns=b.getStringArrayList("navStack");
            if(ns!=null){ navStack.clear(); navStack.addAll(ns); }
            try{
                java.io.Serializable sp=b.getSerializable("scrollPositions");
                if(sp instanceof HashMap){
                    for(Object e:((HashMap)sp).entrySet()){
                        Map.Entry en=(Map.Entry)e;
                        if(en.getKey() instanceof String && en.getValue() instanceof Integer)
                            scrollPositions.put((String)en.getKey(),(Integer)en.getValue());
                    }
                }
            }catch(Exception ignored){}
        }
        load();
        applyTheme();
        buildShell();
        registerPredictiveBack();
        show(screen);
        if (b == null && !splashShown) showSplash();
        else if (!welcomeDone) maybeShowWelcome();
    }
    // Returns true when the back press was handled in-app.
    boolean handleBack() {
        if (splashOverlay != null && splashOverlay.getParent() != null) {
            if (splashHandler != null && splashRunnable != null)
                splashHandler.removeCallbacks(splashRunnable);
            if (splashRunnable != null) splashRunnable.run();
            return true;
        }
        if (isDetailScreen() && !navStack.isEmpty()) {
            String frame = navStack.remove(navStack.size()-1);
            String[] parts = frame.split("\\|",-1);
            settingsSection = parts.length>1&&parts[1].length()>0?parts[1]:null;
            try{
                detailAccountId = parts.length>2?Long.parseLong(parts[2]):0;
                detailCategoryId = parts.length>3?Long.parseLong(parts[3]):0;
            }catch(Exception ignored){}
            navDirection = -1;
            show(parts[0]);
            return true;
        }
        if ("Settings".equals(screen) && settingsSection != null) {
            settingsSection = null; navDirection = -1; show("Settings"); return true;
        }
        if (!"Home".equals(screen)) {
            settingsSection = null; navStack.clear(); navDirection = -1; show("Home"); return true;
        }
        return false;
    }
    public void onBackPressed() {
        if (!handleBack()) super.onBackPressed();
    }
    // Predictive back (API 33+): preview the in-app back transition while the
    // gesture is in progress, commit on release, reset if cancelled.
    void registerPredictiveBack(){
        if (Build.VERSION.SDK_INT < 33) return;
        try{
            android.window.OnBackInvokedCallback cb =
                new android.window.OnBackInvokedCallback(){
                    public void onBackStarted(android.window.BackEvent e){
                        if(content!=null && (isDetailScreen()
                                || ("Settings".equals(screen)&&settingsSection!=null)
                                || !"Home".equals(screen))){
                            content.animate().cancel();
                        }
                    }
                    public void onBackProgressed(android.window.BackEvent e){
                        if(content==null) return;
                        float p = e.getProgress();
                        float dir = e.getSwipeEdge()==android.window.BackEvent.EDGE_LEFT?1f:-1f;
                        content.setTranslationX(dir*dp(56)*p);
                        content.setAlpha(1f-0.25f*p);
                        float sc = 1f-0.04f*p;
                        content.setScaleX(sc); content.setScaleY(sc);
                    }
                    public void onBackCancelled(){
                        if(content==null) return;
                        content.animate().translationX(0f).alpha(1f)
                            .scaleX(1f).scaleY(1f).setDuration(260)
                            .setInterpolator(new DecelerateInterpolator()).start();
                    }
                    public void onBackInvoked(){
                        if(content!=null){
                            content.setTranslationX(0f); content.setAlpha(1f);
                            content.setScaleX(1f); content.setScaleY(1f);
                        }
                        if(!handleBack()) finish();
                    }
                };
            getOnBackInvokedDispatcher().registerOnBackInvokedCallback(
                android.window.OnBackInvokedDispatcher.PRIORITY_DEFAULT, cb);
        }catch(Exception ignored){}
    }
    protected void onDestroy() {
        if (splashHandler != null && splashRunnable != null)
            splashHandler.removeCallbacks(splashRunnable);
        super.onDestroy();
    }
    void applyTheme() {
        boolean systemDark = (getResources().getConfiguration().uiMode & Configuration.UI_MODE_NIGHT_MASK) == Configuration.UI_MODE_NIGHT_YES;
        dark = "dark".equals(themePref) || ("system".equals(themePref) && systemDark);
        if (dark) {
            cBg=0xFF1D1410; cCard=0xFF2B1E17; cText=0xFFF7E8DC; cMuted=0xFFC4A995;
            cAccent=0xFFE8A87C; cOnAccent=0xFF3B2318; cBrown=0xFFF0C9AE; cPeach=0xFF4A2E20;
            cBorder=0xFF453127; cInput=0xFF38271E;
        } else {
            cBg=0xFFFFF6EE; cCard=0xFFFFFFFF; cText=0xFF3B2318; cMuted=0xFF8A6D5F;
            cAccent=0xFF8A4B2A; cOnAccent=0xFFFFFFFF; cBrown=0xFF5C2E1F; cPeach=0xFFFAD9C8;
            cBorder=0xFFF3DFD2; cInput=0xFFFFEFE3;
        }
        if("teal".equals(accentPref)){
            if(dark){ cAccent=0xFF63E6BE; cOnAccent=0xFF06302B; cPeach=0xFF173A36; cBrown=0xFFB2F2E4; }
            else { cAccent=0xFF0B7285; cOnAccent=0xFFFFFFFF; cPeach=0xFFD3F2EC; cBrown=0xFF084C3E; }
        } else if("blue".equals(accentPref)){
            if(dark){ cAccent=0xFF91A7FF; cOnAccent=0xFF101B4D; cPeach=0xFF232B4D; cBrown=0xFFD0D8FF; }
            else { cAccent=0xFF3B5BDB; cOnAccent=0xFFFFFFFF; cPeach=0xFFDCE4FF; cBrown=0xFF1C2E6B; }
        } else if("purple".equals(accentPref)){
            if(dark){ cAccent=0xFFB197FC; cOnAccent=0xFF2B1A5E; cPeach=0xFF322650; cBrown=0xFFE5DBFF; }
            else { cAccent=0xFF7048E8; cOnAccent=0xFFFFFFFF; cPeach=0xFFE9E2FF; cBrown=0xFF3B2A6B; }
        }
        cIncome=0xFF1E9E57; cExpense=0xFFD64545; cSaving=0xFF6A4BC4;
        try {
            Window w=getWindow();
            w.setStatusBarColor(cBg); w.setNavigationBarColor(cCard);
            int flags=w.getDecorView().getSystemUiVisibility();
            if (!dark) flags|=View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR; else flags&=~View.SYSTEM_UI_FLAG_LIGHT_STATUS_BAR;
            w.getDecorView().setSystemUiVisibility(flags);
        } catch (Exception ignored) {}
    }
    int dp(int v) { return (int)(v * getResources().getDisplayMetrics().density + 0.5f); }
    String today() { return fmtDate(new Date()); }
    String fmtDate(Date d) { return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(d); }
    String prettyDate(String s) {
        String base = Logic.formatDatePref(s, prefDateFormat, true);
        if (s.equals(today())) return "Today \u00b7 " + base;
        return base;
    }
    String shortDate(String s) {
        try { Date d = new SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(s);
            return new SimpleDateFormat(Logic.shortDatePattern(prefDateFormat), Locale.US).format(d);
        } catch (Exception e) { return s; }
    }
    String money(String cur, double v) {
        if (hideAmounts) return "\u2022\u2022\u2022\u2022";
        return (v < 0 ? "-" : "") + symbol(cur) + " " + Logic.formatAmount(Math.abs(v), prefDecimals);
    }
    String moneyWhole(String cur, double v) {
        if (hideAmounts) return "\u2022\u2022\u2022\u2022";
        return (v < 0 ? "-" : "") + symbol(cur) + " " + String.format(Locale.US, "%,.0f", Math.abs(v));
    }
    String symbol(String cur) { return Currencies.symbol(cur); }
    // Multiplier converting an amount in cur into the main currency.
    double rateFor(String cur) { return rateFor(cur, primaryCurrency); }
    double rateFor(String cur, String to) {
        String from = Currencies.normalize(cur, primaryCurrency);
        String dest = Currencies.normalize(to, primaryCurrency);
        if (from.equals(dest)) return 1;
        Double u = userRates.get(from + ">" + dest);
        if (u != null && u.doubleValue() > 0) return u.doubleValue();
        Double inv = userRates.get(dest + ">" + from);
        if (inv != null && inv.doubleValue() > 0) return 1.0 / inv.doubleValue();
        if (rate > 0) { // legacy user-set BDT-per-SAR
            if ("SAR".equals(from) && "BDT".equals(dest)) return rate;
            if ("BDT".equals(from) && "SAR".equals(dest)) return 1.0 / rate;
        }
        return Currencies.defaultRate(from, dest);
    }
    boolean rateIsDefault(String cur) {
        String from = Currencies.normalize(cur, primaryCurrency);
        if (from.equals(primaryCurrency)) return false;
        if (userRates.containsKey(from + ">" + primaryCurrency)
                || userRates.containsKey(primaryCurrency + ">" + from)) return false;
        if (rate > 0 && (("SAR".equals(from) && "BDT".equals(primaryCurrency))
                || ("BDT".equals(from) && "SAR".equals(primaryCurrency)))) return false;
        return true;
    }
    void setUserRate(String cur, double r) {
        String from = Currencies.normalize(cur, primaryCurrency);
        if (r > 0) userRates.put(from + ">" + primaryCurrency, Double.valueOf(r));
        else userRates.remove(from + ">" + primaryCurrency);
        if ("SAR".equals(from) && "BDT".equals(primaryCurrency)) rate = r;
        if ("BDT".equals(from) && "SAR".equals(primaryCurrency)) rate = r > 0 ? 1.0 / r : 0;
    }
    double convert(double amount, String from, String to) { return amount * rateFor(from, to); }
    /** Currencies actually used by accounts/budgets/goals/loans, main first. */
    ArrayList<String> currenciesInUse() {
        java.util.LinkedHashSet<String> set = new java.util.LinkedHashSet<String>();
        set.add(primaryCurrency);
        for (Account a : accounts) set.add(Currencies.normalize(a.currency, primaryCurrency));
        for (Budget b : budgets) set.add(Currencies.normalize(b.currency, primaryCurrency));
        for (Goal g : goals) set.add(Currencies.normalize(g.currency, primaryCurrency));
        for (Loan l : loans) set.add(Currencies.normalize(l.currency, primaryCurrency));
        return new ArrayList<String>(set);
    }
    ArrayList<String> otherCurrenciesInUse() {
        ArrayList<String> out = currenciesInUse();
        out.remove(primaryCurrency);
        return out;
    }
    /** All account balances as of a date, converted into the main currency. */
    double combinedBalanceAsOf(String uptoDate) {
        double sum = balanceAsOf(primaryCurrency, uptoDate);
        for (String cur : otherCurrenciesInUse())
            sum += balanceAsOf(cur, uptoDate) * rateFor(cur);
        return sum;
    }
    void toast(String s) { Toast.makeText(this, styled(s, Color.WHITE, 14), Toast.LENGTH_LONG).show(); }
    android.content.Context themedCtx(){
        return new android.view.ContextThemeWrapper(this,
            dark?R.style.AppDialogThemeDark:R.style.AppDialogThemeLight);
    }
    class StyledBuilder extends AlertDialog.Builder {
        StyledBuilder(android.content.Context c){ super(c); }
        public AlertDialog.Builder setMessage(CharSequence m){
            return super.setMessage(m == null ? null : styled(m.toString(), cText, 16)); }
        public AlertDialog.Builder setTitle(CharSequence t){
            return super.setTitle(t == null ? null : styled(t.toString(), cText, 20)); }
    }
    AlertDialog.Builder builder(){ return new StyledBuilder(themedCtx()); }

    // ---------- persistence ----------
    File dataFile() { return new File(getFilesDir(), "data.json"); }
    void load() {
        try {
            File f = dataFile();
            if (!f.exists()) { welcomeDone=false; seed(); save(); return; }
            BufferedReader r = new BufferedReader(new InputStreamReader(new FileInputStream(f), "UTF-8"));
            StringBuilder sb = new StringBuilder(); String line;
            while ((line = r.readLine()) != null) sb.append(line);
            r.close();
            JSONObject o = new JSONObject(sb.toString());
            applySnapshot(parseSnapshot(o));
            if (accounts.isEmpty() || categories.isEmpty()) { seedMissing(); }
            ensureTransferCategories();
            loadProfilePhoto();
        } catch (Exception e) { if (accounts.isEmpty()) seed(); }
    }

    static class Snapshot {
        final ArrayList<Account> accounts = new ArrayList<Account>();
        final ArrayList<Category> categories = new ArrayList<Category>();
        final ArrayList<Tx> txs = new ArrayList<Tx>();
        final ArrayList<Budget> budgets = new ArrayList<Budget>();
        final ArrayList<Goal> goals = new ArrayList<Goal>();
        final ArrayList<Template> templates = new ArrayList<Template>();
        final ArrayList<Loan> loans = new ArrayList<Loan>();
        double rate = 0; long nextId = 1; String profileName = "My Hisaab";
        String themePref = "system"; boolean hideAmounts = false; String primaryCurrency = "SAR";
        String accentPref = "peach"; long lastBackupAt = 0;
        boolean welcomeDone = true; int lastQuoteIdx = -1;
        final HashMap<String,Double> rates = new HashMap<String,Double>();
        JSONObject settings = null;
        final HashMap<String,byte[]> receipts = new HashMap<String,byte[]>();
    }
    Snapshot parseSnapshot(JSONObject o) throws Exception {
        Snapshot sn = new Snapshot();
        sn.rate = o.optDouble("rate", 0); sn.nextId = o.optLong("nextId", 1);
        sn.profileName = o.optString("profileName", "My Hisaab");
        sn.themePref = o.optString("themePref", "system");
        sn.hideAmounts = o.optBoolean("hideAmounts", false);
        sn.primaryCurrency = o.optString("primaryCurrency", "SAR");
        sn.accentPref = o.optString("accentPref", "peach");
        sn.lastBackupAt = o.optLong("lastBackupAt", 0);
        sn.welcomeDone = o.optBoolean("welcomeDone", true);
        sn.lastQuoteIdx = o.optInt("lastQuoteIdx", -1);
        sn.settings = o.optJSONObject("settings");
        JSONObject ratesJson = o.optJSONObject("rates");
        if (ratesJson != null) {
            java.util.Iterator<String> rk = ratesJson.keys();
            while (rk.hasNext()) { String k = rk.next();
                double v = ratesJson.optDouble(k, 0);
                if (v > 0) sn.rates.put(k, Double.valueOf(v)); }
        }
        if (sn.profileName.trim().length() == 0) sn.profileName = "My Hisaab";
        JSONArray a = o.optJSONArray("accounts");
        if (a != null) for (int i=0;i<a.length();i++){ JSONObject x=a.getJSONObject(i); Account ac=new Account(); ac.id=x.getLong("id"); ac.name=x.getString("name"); ac.currency=Currencies.normalize(x.optString("currency","SAR"),"SAR"); ac.opening=x.optDouble("opening",0); ac.emoji=x.optString("emoji",""); if(ac.emoji.trim().length()==0) ac.emoji=Logic.defaultAccountEmoji(ac.name,ac.currency); sn.accounts.add(ac); }
        a = o.optJSONArray("categories");
        if (a != null) for (int i=0;i<a.length();i++){ JSONObject x=a.getJSONObject(i); Category c=new Category(); c.id=x.getLong("id"); c.name=x.getString("name"); c.type=x.getString("type"); c.emoji=x.optString("emoji",""); if(c.emoji.trim().length()==0) c.emoji=Logic.defaultCategoryEmoji(c.name,c.type); sn.categories.add(c); }
        a = o.optJSONArray("transactions");
        if (a != null) for (int i=0;i<a.length();i++){ JSONObject x=a.getJSONObject(i); Tx t=new Tx(); t.id=x.getLong("id"); t.type=x.getString("type"); t.amount=x.getDouble("amount"); t.categoryId=x.optLong("categoryId",0); t.accountId=x.optLong("accountId",0); t.date=x.getString("date"); t.note=x.optString("note",""); t.goalId=x.optLong("goalId",0); t.fromAccountId=x.optLong("fromAccountId",0); t.toAccountId=x.optLong("toAccountId",0); t.person=x.optString("person",""); t.place=x.optString("place",""); t.description=x.optString("description",""); t.time=x.optString("time",""); t.receipt=x.optString("receipt",""); sn.txs.add(t); }
        a = o.optJSONArray("budgets");
        if (a != null) for (int i=0;i<a.length();i++){ JSONObject x=a.getJSONObject(i); Budget bd=new Budget(); bd.id=x.getLong("id"); bd.categoryId=x.getLong("categoryId"); bd.amount=x.getDouble("amount"); bd.currency=Currencies.normalize(x.optString("currency","SAR"),"SAR"); bd.period=x.getString("period"); sn.budgets.add(bd); }
        a = o.optJSONArray("goals");
        if (a != null) for (int i=0;i<a.length();i++){ JSONObject x=a.getJSONObject(i); Goal g=new Goal(); g.id=x.getLong("id"); g.name=x.getString("name"); g.target=x.getDouble("target"); g.currency=Currencies.normalize(x.optString("currency","SAR"),"SAR"); g.deadline=x.optString("deadline",""); sn.goals.add(g); }
        a = o.optJSONArray("templates");
        if (a != null) for (int i=0;i<a.length();i++){ JSONObject x=a.getJSONObject(i); Template tp=new Template(); tp.id=x.getLong("id"); tp.name=x.optString("name",""); tp.type=x.optString("type","expense"); tp.amount=x.optDouble("amount",0); tp.categoryId=x.optLong("categoryId",0); tp.accountId=x.optLong("accountId",0); tp.note=x.optString("note",""); tp.person=x.optString("person",""); tp.place=x.optString("place",""); tp.goalId=x.optLong("goalId",0); tp.description=x.optString("description",""); sn.templates.add(tp); }
        a = o.optJSONArray("loans");
        if (a != null) for (int i=0;i<a.length();i++){ JSONObject x=a.getJSONObject(i); Loan ln=new Loan(); ln.id=x.getLong("id"); ln.person=x.optString("person",""); ln.direction=x.optString("direction","lent"); ln.amount=x.optDouble("amount",0); ln.repaid=x.optDouble("repaid",0); ln.currency=Currencies.normalize(x.optString("currency","SAR"),"SAR"); ln.accountId=x.optLong("accountId",0); ln.date=x.optString("date",""); ln.note=x.optString("note",""); ln.linkedTxIds=x.optString("linkedTxIds",""); sn.loans.add(ln); }
        // keep nextId ahead of every existing id so restored data never collides
        long maxId = 0;
        for (Account x : sn.accounts) maxId = Math.max(maxId, x.id);
        for (Category x : sn.categories) maxId = Math.max(maxId, x.id);
        for (Tx x : sn.txs) maxId = Math.max(maxId, x.id);
        for (Budget x : sn.budgets) maxId = Math.max(maxId, x.id);
        for (Goal x : sn.goals) maxId = Math.max(maxId, x.id);
        for (Template x : sn.templates) maxId = Math.max(maxId, x.id);
        for (Loan x : sn.loans) maxId = Math.max(maxId, x.id);
        if (sn.nextId <= maxId) sn.nextId = maxId + 1;
        return sn;
    }
    void applySnapshot(Snapshot sn) {
        accounts.clear(); accounts.addAll(sn.accounts);
        categories.clear(); categories.addAll(sn.categories);
        txs.clear(); txs.addAll(sn.txs);
        budgets.clear(); budgets.addAll(sn.budgets);
        goals.clear(); goals.addAll(sn.goals);
        templates.clear(); templates.addAll(sn.templates);
        loans.clear(); loans.addAll(sn.loans);
        accentPref = sn.accentPref; lastBackupAt = sn.lastBackupAt;
        welcomeDone = sn.welcomeDone; lastQuoteIdx = sn.lastQuoteIdx;
        invalidateCaches();
        rate = sn.rate; nextId = sn.nextId; profileName = sn.profileName;
        userRates.clear(); userRates.putAll(sn.rates);
        themePref = sn.themePref; hideAmounts = sn.hideAmounts;
        primaryCurrency = Currencies.normalize(sn.primaryCurrency, "SAR");
        applySettingsJson(sn.settings);
    }
    void applySettingsJson(JSONObject st) {
        // defaults first (old backups / first run = current behaviour)
        prefQuote = true; prefDecimals = true; prefDateFormat = "dmy";
        prefSuggestions = true; prefAutofillCatAcc = true;
        prefDefaultEntryType = "expense"; prefKeypadDefault = true;
        prefNavOrder = "Accounts,Reports,Search"; prefNavLabels = true;
        prefHomeCards.clear();
        prefScHide = prefScBackup = prefScExport = prefScCustomize = prefScSettings = true;
        prefIconShape = "rounded"; prefIconSize = "medium";
        prefRowTime = prefRowAccount = prefRowCategory = true;
        prefRowPersonPlace = prefRowDescription = true; prefRowCompact = false;
        if (st == null) return;
        prefQuote = st.optBoolean("quote", true);
        prefDecimals = st.optBoolean("decimals", true);
        prefDateFormat = Logic.choiceOr(st.optString("dateFormat", "dmy"), "dmy", "dmy", "mdy", "slash");
        prefSuggestions = st.optBoolean("suggestions", true);
        prefAutofillCatAcc = st.optBoolean("autofillCatAcc", true);
        prefDefaultEntryType = Logic.choiceOr(st.optString("defaultEntryType", "expense"),
            "expense", "expense", "income");
        prefKeypadDefault = st.optBoolean("keypadDefault", true);
        prefNavOrder = Logic.navOrderCsv(Logic.normalizeNavOrder(
            st.optString("navOrder", "Accounts,Reports,Search")));
        prefNavLabels = st.optBoolean("navLabels", true);
        JSONObject hc = st.optJSONObject("homeCards");
        if (hc != null) for (String k : Logic.HOME_CARDS)
            if (hc.has(k)) prefHomeCards.put(k, Boolean.valueOf(hc.optBoolean(k, true)));
        JSONObject sc = st.optJSONObject("shortcuts");
        if (sc != null) {
            prefScHide = sc.optBoolean("hide", true);
            prefScBackup = sc.optBoolean("backup", true);
            prefScExport = sc.optBoolean("export", true);
            prefScCustomize = sc.optBoolean("customize", true);
            prefScSettings = sc.optBoolean("settings", true);
        }
        prefIconShape = Logic.choiceOr(st.optString("iconShape", "rounded"),
            "rounded", "rounded", "square", "circle");
        prefIconSize = Logic.choiceOr(st.optString("iconSize", "medium"),
            "medium", "small", "medium", "large");
        JSONObject row = st.optJSONObject("rowLayout");
        if (row != null) {
            prefRowTime = row.optBoolean("time", true);
            prefRowAccount = row.optBoolean("account", true);
            prefRowCategory = row.optBoolean("category", true);
            prefRowPersonPlace = row.optBoolean("personPlace", true);
            prefRowDescription = row.optBoolean("description", true);
            prefRowCompact = row.optBoolean("compact", false);
        }
    }
    JSONObject buildSettingsJson() throws Exception {
        JSONObject st = new JSONObject();
        st.put("quote", prefQuote);
        st.put("decimals", prefDecimals);
        st.put("dateFormat", prefDateFormat);
        st.put("suggestions", prefSuggestions);
        st.put("autofillCatAcc", prefAutofillCatAcc);
        st.put("defaultEntryType", prefDefaultEntryType);
        st.put("keypadDefault", prefKeypadDefault);
        st.put("navOrder", prefNavOrder);
        st.put("navLabels", prefNavLabels);
        JSONObject hc = new JSONObject();
        for (String k : Logic.HOME_CARDS) hc.put(k, homeCard(k));
        st.put("homeCards", hc);
        JSONObject sc = new JSONObject();
        sc.put("hide", prefScHide); sc.put("backup", prefScBackup);
        sc.put("export", prefScExport); sc.put("customize", prefScCustomize);
        sc.put("settings", prefScSettings);
        st.put("shortcuts", sc);
        st.put("iconShape", prefIconShape);
        st.put("iconSize", prefIconSize);
        JSONObject row = new JSONObject();
        row.put("time", prefRowTime); row.put("account", prefRowAccount);
        row.put("category", prefRowCategory); row.put("personPlace", prefRowPersonPlace);
        row.put("description", prefRowDescription); row.put("compact", prefRowCompact);
        st.put("rowLayout", row);
        return st;
    }
    void seedMissing() {
        if (accounts.isEmpty()) { addAccount("Cash",primaryCurrency,0); addAccount("Bank",primaryCurrency,0); }
        if (categories.isEmpty()) seedCategories();
    }
    void seed() { seedMissing(); }
    void seedCategories() {
        String[] exp = {"Food","Transport","Rent","Family","Remittance","Bills","Shopping","Health","Education","Other Expense"};
        String[] inc = {"Salary","Business","Bonus","Other Income"};
        String[] sav = {"House Fund","Emergency Fund","Family Savings","General Savings"};
        for (String s: exp) addCategory(s,"expense");
        for (String s: inc) addCategory(s,"income");
        for (String s: sav) addCategory(s,"saving");
        addCategory("Transfer","transfer");
        addCategory("Balance adjustment","transfer");
    }
    void ensureTransferCategories(){
        boolean hasTransfer=false, hasAdjust=false;
        for(Category c:categories) if("transfer".equals(c.type)){
            if("Transfer".equalsIgnoreCase(c.name)) hasTransfer=true;
            if("Balance adjustment".equalsIgnoreCase(c.name)) hasAdjust=true;
        }
        if(!hasTransfer) addCategory("Transfer","transfer");
        if(!hasAdjust) addCategory("Balance adjustment","transfer");
    }
    Account addAccount(String n,String cur,double op){ Account a=new Account(); a.id=nextId++; a.name=n; a.currency=cur; a.opening=op; a.emoji=Logic.defaultAccountEmoji(n,cur); accounts.add(a); return a; }
    Category addCategory(String n,String t){ Category c=new Category(); c.id=nextId++; c.name=n; c.type=t; c.emoji=Logic.defaultCategoryEmoji(n,t); categories.add(c); return c; }
    JSONObject buildDataJson() throws Exception {
        JSONObject o = new JSONObject(); o.put("rate",rate); o.put("nextId",nextId); o.put("profileName",profileName);
        o.put("themePref",themePref); o.put("hideAmounts",hideAmounts); o.put("primaryCurrency",primaryCurrency);
        o.put("accentPref",accentPref); o.put("lastBackupAt",lastBackupAt);
        o.put("welcomeDone",welcomeDone); o.put("lastQuoteIdx",lastQuoteIdx);
        o.put("settings", buildSettingsJson());
        JSONObject ratesOut = new JSONObject();
        for (Map.Entry<String,Double> e : userRates.entrySet())
            ratesOut.put(e.getKey(), e.getValue().doubleValue());
        o.put("rates", ratesOut);
        JSONArray a=new JSONArray(); for(Account x:accounts){JSONObject j=new JSONObject();j.put("id",x.id);j.put("name",x.name);j.put("currency",x.currency);j.put("opening",x.opening);j.put("emoji",x.emoji==null?"":x.emoji);a.put(j);} o.put("accounts",a);
        a=new JSONArray(); for(Category x:categories){JSONObject j=new JSONObject();j.put("id",x.id);j.put("name",x.name);j.put("type",x.type);j.put("emoji",x.emoji==null?"":x.emoji);a.put(j);} o.put("categories",a);
        a=new JSONArray(); for(Tx x:txs){JSONObject j=new JSONObject();j.put("id",x.id);j.put("type",x.type);j.put("amount",x.amount);j.put("categoryId",x.categoryId);j.put("accountId",x.accountId);j.put("date",x.date);j.put("note",x.note);j.put("goalId",x.goalId);j.put("fromAccountId",x.fromAccountId);j.put("toAccountId",x.toAccountId);j.put("person",x.person==null?"":x.person);j.put("place",x.place==null?"":x.place);j.put("description",x.description==null?"":x.description);j.put("time",x.time==null?"":x.time);j.put("receipt",x.receipt==null?"":x.receipt);a.put(j);} o.put("transactions",a);
        a=new JSONArray(); for(Budget x:budgets){JSONObject j=new JSONObject();j.put("id",x.id);j.put("categoryId",x.categoryId);j.put("amount",x.amount);j.put("currency",x.currency);j.put("period",x.period);a.put(j);} o.put("budgets",a);
        a=new JSONArray(); for(Goal x:goals){JSONObject j=new JSONObject();j.put("id",x.id);j.put("name",x.name);j.put("target",x.target);j.put("currency",x.currency);j.put("deadline",x.deadline);a.put(j);} o.put("goals",a);
        a=new JSONArray(); for(Template x:templates){JSONObject j=new JSONObject();j.put("id",x.id);j.put("name",x.name);j.put("type",x.type);j.put("amount",x.amount);j.put("categoryId",x.categoryId);j.put("accountId",x.accountId);j.put("note",x.note);j.put("person",x.person);j.put("place",x.place);j.put("goalId",x.goalId);j.put("description",x.description==null?"":x.description);a.put(j);} o.put("templates",a);
        a=new JSONArray(); for(Loan x:loans){JSONObject j=new JSONObject();j.put("id",x.id);j.put("person",x.person);j.put("direction",x.direction);j.put("amount",x.amount);j.put("repaid",x.repaid);j.put("currency",x.currency);j.put("accountId",x.accountId);j.put("date",x.date);j.put("note",x.note);j.put("linkedTxIds",x.linkedTxIds);a.put(j);} o.put("loans",a);
        return o;
    }
    void save() {
        invalidateCaches();
        try {
            FileOutputStream fos=new FileOutputStream(dataFile()); fos.write(buildDataJson().toString().getBytes("UTF-8")); fos.close();
        } catch (Exception e) { toast("Could not save data"); }
    }

    Account accountById(long id){ for(Account a:accounts) if(a.id==id) return a; return accounts.isEmpty()?null:accounts.get(0); }
    Category categoryById(long id){ for(Category c:categories) if(c.id==id) return c; return null; }
    Goal goalById(long id){ for(Goal g:goals) if(g.id==id) return g; return null; }
    String txCurrency(Tx t){
        long id=t.accountId;
        if("transfer".equals(t.type)) id=t.fromAccountId!=0?t.fromAccountId:t.toAccountId;
        Account a=accountById(id); return a==null?primaryCurrency:a.currency;
    }
    // Signed effect of a transaction on one account's balance.
    // Transfers: from -= amount, to += amount (single-account in/out accordingly).
    // Income +, expense/saving -. Transfers never count as income/expense.
    double txEffectOnAccount(Tx t,long accountId){
        if("transfer".equals(t.type)){
            double e=0;
            if(t.fromAccountId==accountId) e-=t.amount;
            if(t.toAccountId==accountId) e+=t.amount;
            return e;
        }
        if(t.accountId!=accountId) return 0;
        return "income".equals(t.type)?t.amount:-t.amount;
    }
    double accountBalance(Account a){
        String k="acc|"+a.id;
        Double cached=balanceCache.get(k);
        if(cached!=null) return cached.doubleValue();
        double bal=a.opening;
        for(Tx t:txs) bal+=txEffectOnAccount(t,a.id);
        balanceCache.put(k,Double.valueOf(bal));
        return bal;
    }
    double balanceFor(String cur){ double s=0; for(Account a:accounts) if(cur.equals(a.currency)) s+=accountBalance(a); return s; }
    double total(String type,String cur,String from,String to){
        String k=type+"|"+cur+"|"+from+"|"+to;
        Double cached=totalCache.get(k);
        if(cached!=null) return cached.doubleValue();
        double s=0; for(Tx t:txs) if(type.equals(t.type)&&cur.equals(txCurrency(t))&&t.date.compareTo(from)>=0&&t.date.compareTo(to)<=0) s+=t.amount;
        totalCache.put(k,Double.valueOf(s));
        return s;
    }
    String monthStart(String any){ return any.substring(0,8)+"01"; }
    String monthEnd(String any){
        try{ Calendar c=Calendar.getInstance(); c.setTime(new SimpleDateFormat("yyyy-MM-dd",Locale.US).parse(any)); c.set(Calendar.DAY_OF_MONTH,c.getActualMaximum(Calendar.DAY_OF_MONTH)); return fmtDate(c.getTime()); }catch(Exception e){return any;}
    }
    String[] weekRange(){
        Calendar c=Calendar.getInstance(); int dow=c.get(Calendar.DAY_OF_WEEK); int diff=(dow==Calendar.SUNDAY)?-6:Calendar.MONDAY-dow;
        c.add(Calendar.DAY_OF_MONTH,diff); String from=fmtDate(c.getTime()); c.add(Calendar.DAY_OF_MONTH,6); return new String[]{from,fmtDate(c.getTime())};
    }
    int catColor(Category c){ if(c==null) return cAccent; int h=Math.abs(c.name.hashCode()); return palette[h%palette.length]; }
    String initials(String n){ String[] p=n.trim().split("\\s+"); if(p.length==0||p[0].length()==0) return "?"; if(p.length==1) return p[0].substring(0,1).toUpperCase(Locale.US); return (p[0].substring(0,1)+p[1].substring(0,1)).toUpperCase(Locale.US); }


    // ---------- profile ----------
    File photoFile() { return new File(getFilesDir(), "profile.jpg"); }
    void loadProfilePhoto() {
        profileBitmap = null;
        try {
            File f = photoFile();
            if (f.exists() && f.length() > 0) profileBitmap = BitmapFactory.decodeFile(f.getAbsolutePath());
        } catch (Exception e) { profileBitmap = null; }
    }
    Bitmap circularBitmap(Bitmap src, int sizePx) {
        Bitmap out = Bitmap.createBitmap(sizePx, sizePx, Bitmap.Config.ARGB_8888);
        Canvas canvas = new Canvas(out);
        Path path = new Path();
        path.addCircle(sizePx/2f, sizePx/2f, sizePx/2f, Path.Direction.CW);
        canvas.clipPath(path);
        float scale = Math.max((float)sizePx/src.getWidth(), (float)sizePx/src.getHeight());
        float w = src.getWidth()*scale, h = src.getHeight()*scale;
        RectF dst = new RectF((sizePx-w)/2f, (sizePx-h)/2f, (sizePx+w)/2f, (sizePx+h)/2f);
        Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG | Paint.FILTER_BITMAP_FLAG);
        canvas.drawBitmap(src, null, dst, paint);
        return out;
    }
    View profileAvatarView(int sizeDp) {
        if (profileBitmap != null) {
            ImageView iv = new ImageView(this);
            iv.setImageBitmap(circularBitmap(profileBitmap, dp(sizeDp)));
            iv.setLayoutParams(lpM(dp(sizeDp),dp(sizeDp),0,0,12,0));
            iv.setContentDescription("Profile photo");
            return iv;
        }
        TextView t = tv(initials(profileName), Math.max(14,sizeDp/3), true, Color.WHITE);
        t.setGravity(Gravity.CENTER);
        GradientDrawable g = new GradientDrawable(GradientDrawable.Orientation.TL_BR,
            new int[]{0xFFB4653A, 0xFF5C2E1F});
        g.setShape(GradientDrawable.OVAL);
        t.setBackground(g);
        t.setLayoutParams(lpM(dp(sizeDp),dp(sizeDp),0,0,12,0));
        return t;
    }
    String greeting() {
        return Logic.greetingForHour(Calendar.getInstance().get(Calendar.HOUR_OF_DAY));
    }
    // First run of the renamed package: old app data cannot carry over, so
    // offer restore-from-backup up front (backup format is unchanged).
    void maybeShowWelcome(){
        if(welcomeDone || isFinishing()) return;
        builder().setTitle("Welcome to Hisaab")
            .setMessage("Hisaab has a new package name (com.tracker.hisaab), so Android treats it as a brand-new app and data from the old Hisaab Tracker app does not carry over automatically.\n\n"
                +"Moving from the old app?\n"
                +"1. In the OLD app: Settings \u2192 Backup & restore \u2192 Save backup to Downloads.\n"
                +"2. Here, tap Restore backup and choose that file.\n"
                +"3. Check your balance and entries, then uninstall the old app.\n\n"
                +"Everything restores: entries, accounts, categories, templates, loans, goals, budgets, your photo and receipts.\n\nNew here? Tap Choose currency to set your preferred currency, then Start fresh.")
            .setCancelable(false)
            .setNeutralButton("Choose currency",new DialogInterface.OnClickListener(){
                public void onClick(DialogInterface d,int w){
                    showCurrencyPicker("Your main currency",primaryCurrency,new CurrencyPick(){
                        public void picked(String code){
                            primaryCurrency=code;
                            // fresh seed accounts follow the chosen currency
                            if(txs.isEmpty()) for(Account a:accounts) a.currency=code;
                            save(); show(screen); maybeShowWelcome();
                        }});
                }})
            .setNegativeButton("Start fresh",new DialogInterface.OnClickListener(){
                public void onClick(DialogInterface d,int w){ welcomeDone=true; save(); }})
            .setPositiveButton("Restore backup",new DialogInterface.OnClickListener(){
                public void onClick(DialogInterface d,int w){ startRestorePicker(); }})
            .show();
    }
    String money0(String cur, double v) { return moneyWhole(cur, v); }

    // ---------- UI helpers ----------
    LinearLayout.LayoutParams lp(int w,int h){ return new LinearLayout.LayoutParams(w,h); }
    LinearLayout.LayoutParams lpM(int w,int h,int l,int t,int r,int b){ LinearLayout.LayoutParams p=new LinearLayout.LayoutParams(w,h); p.setMargins(dp(l),dp(t),dp(r),dp(b)); return p; }
    TextView tv(String s,int size,boolean bold,int color){ TextView t=new TextView(this); t.setText(styled(s,color,size)); t.setTextSize(size); t.setTextColor(color); if(bold) t.setTypeface(Typeface.DEFAULT_BOLD); return t; }
    // ---- new Saudi riyal (U+20C1) / UAE dirham (U+20C3) signs ----
    // Phone fonts may not have these glyphs yet, so amounts carry the sign
    // character and we render it as a tinted vector drawable span.
    static final String SAR_PATH_1 = "M699.62,1113.02h0c-20.06,44.48-33.32,92.75-38.4,143.37l424.51-90.24c20.06-44.47,33.31-92.75,38.4-143.37l-424.51,90.24Z";
    static final String SAR_PATH_2 = "M1085.73,895.8c20.06-44.47,33.32-92.75,38.4-143.37l-330.68,70.33v-135.2l292.27-62.11c20.06-44.47,33.32-92.75,38.4-143.37l-330.68,70.27V66.13c-50.67,28.45-95.67,66.32-132.25,110.99v403.35l-132.25,28.11V0c-50.67,28.44-95.67,66.32-132.25,110.99v525.69l-295.91,62.88c-20.06,44.47-33.33,92.75-38.42,143.37l334.33-71.05v170.26l-358.3,76.14c-20.06,44.47-33.32,92.75-38.4,143.37l375.04-79.7c30.53-6.35,56.77-24.4,73.83-49.24l68.78-101.97v-.02c7.14-10.55,11.3-23.27,11.3-36.97v-149.98l132.25-28.11v270.4l424.53-90.28Z";
    static Path svgPath(String d, float scaleX, float scaleY) {
        Path path = new Path();
        java.util.regex.Matcher m = java.util.regex.Pattern
            .compile("([MmLlHhVvCcZz])|(-?\\d*\\.?\\d+(?:e[-+]?\\d+)?)").matcher(d);
        ArrayList<Object> tok = new ArrayList<Object>();
        while (m.find()) tok.add(m.group(1) != null ? (Object) m.group(1)
            : (Object) Float.valueOf(m.group(2)));
        float cx = 0, cy = 0, sx = 0, sy = 0; int i = 0; char cmd = 0;
        while (i < tok.size()) {
            if (tok.get(i) instanceof String) { cmd = ((String) tok.get(i)).charAt(0); i++; }
            if (cmd == 'Z' || cmd == 'z') { path.close(); cx = sx; cy = sy; continue; }
            boolean rel = Character.isLowerCase(cmd);
            char up = Character.toUpperCase(cmd);
            if (up == 'M' || up == 'L') {
                float x = ((Float) tok.get(i)).floatValue(), y = ((Float) tok.get(i + 1)).floatValue(); i += 2;
                if (rel) { x += cx; y += cy; }
                if (up == 'M') { path.moveTo(x * scaleX, y * scaleY); sx = x; sy = y; cmd = rel ? 'l' : 'L'; }
                else path.lineTo(x * scaleX, y * scaleY);
                cx = x; cy = y;
            } else if (up == 'H') {
                float x = ((Float) tok.get(i)).floatValue(); i++;
                if (rel) x += cx;
                path.lineTo(x * scaleX, cy * scaleY); cx = x;
            } else if (up == 'V') {
                float y = ((Float) tok.get(i)).floatValue(); i++;
                if (rel) y += cy;
                path.lineTo(cx * scaleX, y * scaleY); cy = y;
            } else if (up == 'C') {
                float[] v = new float[6];
                for (int k = 0; k < 6; k++) v[k] = ((Float) tok.get(i + k)).floatValue();
                i += 6;
                float x1 = v[0] + (rel ? cx : 0), y1 = v[1] + (rel ? cy : 0);
                float x2 = v[2] + (rel ? cx : 0), y2 = v[3] + (rel ? cy : 0);
                float x3 = v[4] + (rel ? cx : 0), y3 = v[5] + (rel ? cy : 0);
                path.cubicTo(x1 * scaleX, y1 * scaleY, x2 * scaleX, y2 * scaleY, x3 * scaleX, y3 * scaleY);
                cx = x3; cy = y3;
            } else break;
        }
        return path;
    }
    class CurrencySignDrawable extends Drawable {
        final boolean sar; final int color; final int w, h;
        CurrencySignDrawable(boolean sar, int color, int heightPx) {
            this.sar = sar; this.color = color;
            h = Math.max(8, heightPx);
            w = sar ? Math.round(h * 1124.14f / 1256.39f) : Math.round(h * 1.08f);
            setBounds(0, 0, w, h);
        }
        public void draw(Canvas cv) {
            Paint paint = new Paint(Paint.ANTI_ALIAS_FLAG);
            paint.setColor(color);
            if (sar) {
                paint.setStyle(Paint.Style.FILL);
                float sx = w / 1124.14f, sy = h / 1256.39f;
                cv.drawPath(svgPath(SAR_PATH_1, sx, sy), paint);
                cv.drawPath(svgPath(SAR_PATH_2, sx, sy), paint);
            } else {
                // UAE dirham: letter D crossed by two horizontal lines
                paint.setStyle(Paint.Style.STROKE);
                paint.setStrokeWidth(Math.max(1.4f, h * 0.11f));
                paint.setStrokeCap(Paint.Cap.ROUND);
                float x0 = w * 0.24f, x1 = w * 0.78f, y0 = h * 0.06f, y1 = h * 0.94f;
                Path d = new Path();
                d.moveTo(x0, y0); d.lineTo(w * 0.52f, y0);
                d.cubicTo(x1, y0 + h * 0.08f, x1, y1 - h * 0.08f, w * 0.52f, y1);
                d.lineTo(x0, y1); d.close();
                cv.drawPath(d, paint);
                cv.drawLine(w * 0.04f, h * 0.38f, w * 0.96f, h * 0.38f, paint);
                cv.drawLine(w * 0.04f, h * 0.62f, w * 0.96f, h * 0.62f, paint);
            }
        }
        public void setAlpha(int a) {}
        public void setColorFilter(android.graphics.ColorFilter cf) {}
        public int getOpacity() { return PixelFormat.TRANSLUCENT; }
        public int getIntrinsicWidth() { return w; }
        public int getIntrinsicHeight() { return h; }
    }
    CharSequence styled(String s, int color, int sizeSp) {
        if (s == null) return "";
        if (s.indexOf('\u20C1') < 0 && s.indexOf('\u20C3') < 0) return s;
        SpannableString sp = new SpannableString(s);
        int heightPx = Math.round(sizeSp * getResources().getDisplayMetrics().scaledDensity * 0.92f);
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (c == '\u20C1' || c == '\u20C3') {
                CurrencySignDrawable d = new CurrencySignDrawable(c == '\u20C1', color, heightPx);
                sp.setSpan(new ImageSpan(d, ImageSpan.ALIGN_BASELINE), i, i + 1,
                    Spanned.SPAN_EXCLUSIVE_EXCLUSIVE);
            }
        }
        return sp;
    }
    GradientDrawable roundBg(int color,int radius){ GradientDrawable g=new GradientDrawable(); g.setColor(color); g.setCornerRadius(dp(radius)); return g; }
    LinearLayout card(){ LinearLayout l=new LinearLayout(this); l.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable g=roundBg(cCard,24); g.setStroke(dp(1),cBorder); l.setBackground(g);
        l.setElevation(dp(2)); l.setPadding(dp(16),dp(14),dp(16),dp(14));
        l.setLayoutParams(lpM(ViewGroup.LayoutParams.MATCH_PARENT,ViewGroup.LayoutParams.WRAP_CONTENT,0,0,0,12)); return l; }
    LinearLayout hRow(){ LinearLayout l=new LinearLayout(this); l.setOrientation(LinearLayout.HORIZONTAL); l.setGravity(Gravity.CENTER_VERTICAL); return l; }
    Button btn(String s,int bg,int fg){ Button b=new Button(this); b.setText(styled(s,fg,15)); b.setTextColor(fg); b.setBackground(roundBg(bg,14)); b.setAllCaps(false); b.setPadding(dp(12),dp(8),dp(12),dp(8));
        // Material theme gives Buttons an 88dp min width; in weighted rows (keypad, nav,
        // segmented controls) that minimum overflows the row, so clear it everywhere.
        b.setMinWidth(0); b.setMinimumWidth(0); b.setMinHeight(0); b.setMinimumHeight(0);
        b.setGravity(Gravity.CENTER); return b; }
    StateListDrawable pressedBg(int normal,int pressed,int radius){
        StateListDrawable s=new StateListDrawable();
        s.addState(new int[]{android.R.attr.state_pressed},roundBg(pressed,radius));
        s.addState(new int[]{},roundBg(normal,radius));
        return s;
    }
    int mixColor(int color,int other,float f){
        int r=(int)(Color.red(color)*(1-f)+Color.red(other)*f);
        int g=(int)(Color.green(color)*(1-f)+Color.green(other)*f);
        int b=(int)(Color.blue(color)*(1-f)+Color.blue(other)*f);
        return Color.rgb(r,g,b);
    }
    int iconTileDp(){ return "small".equals(prefIconSize)?38:("large".equals(prefIconSize)?54:46); }
    int iconTileRadius(int sizeDp){
        if ("square".equals(prefIconShape)) return 4;
        if ("circle".equals(prefIconShape)) return sizeDp/2;
        return Math.max(8,sizeDp*14/46);
    }
    TextView avatar(String name,int color){
        int sz=iconTileDp();
        TextView t=tv(initials(name),"small".equals(prefIconSize)?12:("large".equals(prefIconSize)?16:14),
            true,dark?mixColor(color,Color.WHITE,0.35f):mixColor(color,Color.BLACK,0.25f));
        t.setGravity(Gravity.CENTER);
        t.setBackground(roundBg(dark?mixColor(color,0xFF1D1410,0.72f):mixColor(color,Color.WHITE,0.82f),iconTileRadius(sz)));
        t.setLayoutParams(lpM(dp(sz),dp(sz),0,0,12,0)); return t;
    }
    TextView emojiTile(String emoji,String name,int color){
        boolean has=emoji!=null&&emoji.trim().length()>0;
        int sz=iconTileDp();
        int fs=has?("small".equals(prefIconSize)?18:("large".equals(prefIconSize)?26:22))
                  :("small".equals(prefIconSize)?12:("large".equals(prefIconSize)?16:14));
        TextView t=tv(has?emoji.trim():initials(name),fs,!has,
            dark?mixColor(color,Color.WHITE,0.35f):mixColor(color,Color.BLACK,0.25f));
        t.setGravity(Gravity.CENTER);
        t.setBackground(roundBg(dark?mixColor(color,0xFF1D1410,0.72f):mixColor(color,Color.WHITE,0.82f),iconTileRadius(sz)));
        t.setLayoutParams(lpM(dp(sz),dp(sz),0,0,12,0)); return t;
    }
    TextView categoryAvatar(Category c){
        if(c==null) return emojiTile("\uD83C\uDFF7\uFE0F","Other",cAccent);
        String e=c.emoji!=null&&c.emoji.trim().length()>0?c.emoji:Logic.defaultCategoryEmoji(c.name,c.type);
        return emojiTile(e,c.name,catColor(c));
    }
    TextView accountAvatar(Account a){
        if(a==null) return emojiTile("\uD83D\uDC5B","Account",cAccent);
        String e=a.emoji!=null&&a.emoji.trim().length()>0?a.emoji:Logic.defaultAccountEmoji(a.name,a.currency);
        return emojiTile(e,a.name,cAccent);
    }
    String catEmoji(Category c){ return c==null?"\uD83C\uDFF7\uFE0F":(c.emoji!=null&&c.emoji.trim().length()>0?c.emoji:Logic.defaultCategoryEmoji(c.name,c.type)); }
    String accEmoji(Account a){ return a==null?"\uD83D\uDC5B":(a.emoji!=null&&a.emoji.trim().length()>0?a.emoji:Logic.defaultAccountEmoji(a.name,a.currency)); }
    Category categoryByName(String name){
        if(name==null) return null;
        for(Category c:categories) if(c.name.equalsIgnoreCase(name)) return c;
        return null;
    }
    // ---- logo + splash ----
    Bitmap logoBitmap(int sizePx){
        try{
            Bitmap src=BitmapFactory.decodeResource(getResources(),R.drawable.logo);
            if(src==null) return null;
            Bitmap scaled=Bitmap.createScaledBitmap(src,sizePx,sizePx,true);
            Bitmap out=Bitmap.createBitmap(sizePx,sizePx,Bitmap.Config.ARGB_8888);
            Canvas cv=new Canvas(out);
            Path p=new Path();
            float r=sizePx*0.22f;
            p.addRoundRect(new RectF(0,0,sizePx,sizePx),r,r,Path.Direction.CW);
            cv.clipPath(p);
            cv.drawBitmap(scaled,0,0,new Paint(Paint.ANTI_ALIAS_FLAG|Paint.FILTER_BITMAP_FLAG));
            return out;
        }catch(Exception e){ return null; }
    }
    ImageView logoView(int sizeDp){
        ImageView iv=new ImageView(this);
        Bitmap bm=logoBitmap(dp(sizeDp));
        if(bm!=null) iv.setImageBitmap(bm);
        iv.setScaleType(ImageView.ScaleType.CENTER_CROP);
        iv.setContentDescription("Hisaab logo");
        iv.setLayoutParams(lpM(dp(sizeDp),dp(sizeDp),0,0,10,0));
        return iv;
    }
    void showSplash(){
        splashShown=true;
        // overlay on top of the already-built shell (data loads underneath, no delay)
        final FrameLayout overlay=new FrameLayout(this);
        overlay.setBackgroundColor(0xFF0C1422);
        overlay.setClickable(true); overlay.setFocusable(true);
        LinearLayout col=new LinearLayout(this); col.setOrientation(LinearLayout.VERTICAL);
        col.setGravity(Gravity.CENTER);
        ImageView logo=logoView(150);
        logo.setLayoutParams(lpM(dp(150),dp(150),0,0,0,18));
        col.addView(logo);
        TextView name=tv("Hisaab",34,true,Color.WHITE); name.setGravity(Gravity.CENTER);
        col.addView(name);
        TextView tag=tv("Your daily hisaab \u00b7 every currency",15,false,0xFFB9D2E4);
        tag.setGravity(Gravity.CENTER); tag.setPadding(0,dp(6),0,0);
        col.addView(tag);
        FrameLayout.LayoutParams clp=new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,ViewGroup.LayoutParams.WRAP_CONTENT);
        clp.gravity=Gravity.CENTER;
        overlay.addView(col,clp);
        // find our root frame (first child of content view)
        ViewGroup contentRoot=(ViewGroup)findViewById(android.R.id.content);
        final ViewGroup parent=contentRoot;
        splashOverlay=overlay;
        parent.addView(overlay,new ViewGroup.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,ViewGroup.LayoutParams.MATCH_PARENT));
        logo.setAlpha(0f); logo.setScaleX(0.72f); logo.setScaleY(0.72f); logo.setTranslationY(dp(24));
        name.setAlpha(0f); name.setTranslationY(dp(14));
        tag.setAlpha(0f);
        logo.animate().alpha(1f).scaleX(1.04f).scaleY(1.04f).translationY(0f)
            .setDuration(650).setInterpolator(new DecelerateInterpolator())
            .withEndAction(new Runnable(){ public void run(){
                logo.animate().scaleX(1f).scaleY(1f).setDuration(350)
                    .setInterpolator(new DecelerateInterpolator()).start(); }}).start();
        name.animate().alpha(1f).translationY(0f).setDuration(550).setStartDelay(280)
            .setInterpolator(new DecelerateInterpolator()).start();
        tag.animate().alpha(1f).setDuration(550).setStartDelay(500).start();
        final boolean[] dismissed={false};
        final Runnable dismiss=new Runnable(){ public void run(){
            if(dismissed[0]) return; dismissed[0]=true;
            overlay.animate().alpha(0f).setDuration(320)
                .setInterpolator(new DecelerateInterpolator())
                .withEndAction(new Runnable(){ public void run(){
                    try{ parent.removeView(overlay); }catch(Exception ignored){}
                    if(splashOverlay==overlay) splashOverlay=null;
                    maybeShowWelcome();
                }}).start();
        }};
        splashRunnable=dismiss;
        splashHandler=new android.os.Handler(android.os.Looper.getMainLooper());
        splashHandler.postDelayed(dismiss,2000);
        overlay.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){
            if(splashHandler!=null&&splashRunnable!=null) splashHandler.removeCallbacks(splashRunnable);
            dismiss.run();
        }});
    }
    // ---- emoji picker ----
    static final String[] EMOJI_CHOICES={
        "\uD83C\uDFE6","\uD83D\uDCB0","\uD83C\uDF7F","\uD83D\uDCB3","\uD83E\uDD57","\uD83E\uDD6A",
        "\uD83D\uDCB5","\uD83D\uDCB8","\uD83D\uDC37","\uD83D\uDC5B","\uD83D\uDCF1","\uD83C\uDFE0",
        "\uD83C\uDFE1","\uD83D\uDE97","\uD83D\uDED2","\uD83D\uDECD\uFE0F","\uD83D\uDC8A","\uD83C\uDF10",
        "\uD83C\uDF9F\uFE0F","\uD83D\uDC6A","\uD83E\uDDFE","\uD83D\uDCBC","\uD83D\uDCDA","\uD83C\uDF81",
        "\u2615","\uD83C\uDF54","\uD83C\uDF55","\uD83C\uDF4E","\uD83E\uDD5A","\uD83C\uDF70",
        "\u26FD","\uD83D\uDE8C","\u2708\uFE0F","\uD83C\uDFD6\uFE0F","\uD83D\uDC55","\uD83D\uDC5E",
        "\uD83D\uDCBB","\uD83C\uDFAE","\uD83C\uDFB5","\u26BD","\uD83D\uDC76","\uD83D\uDC36",
        "\uD83C\uDF3F","\uD83D\uDCA1","\uD83D\uDD27","\uD83E\uDDFC","\uD83D\uDC84","\uD83C\uDF93",
        "\uD83C\uDFE5","\uD83D\uDE91","\uD83D\uDCC8","\uD83C\uDFAF","\u2B50","\u2764\uFE0F",
        "\uD83D\uDCE6","\uD83C\uDFF7\uFE0F","\uD83D\uDC64","\uD83E\uDD1D","\uD83D\uDD11","\uD83D\uDE80"
    };
    interface EmojiPick { void picked(String emoji); }
    void showEmojiPicker(final String current,final EmojiPick cb){
        LinearLayout form=new LinearLayout(this); form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(dp(16),dp(8),dp(16),0);
        form.addView(tv("Pick an icon, or type/paste any emoji below.",13,false,cMuted));
        addSpacer(form,8);
        final EditText custom=input("Type any emoji",current==null?"":current,InputType.TYPE_CLASS_TEXT);
        ScrollView sv=new ScrollView(this);
        LinearLayout grid=new LinearLayout(this); grid.setOrientation(LinearLayout.VERTICAL);
        final AlertDialog[] holder=new AlertDialog[1];
        for(int rowStart=0;rowStart<EMOJI_CHOICES.length;rowStart+=6){
            LinearLayout row=hRow();
            for(int i=rowStart;i<Math.min(rowStart+6,EMOJI_CHOICES.length);i++){
                final String em=EMOJI_CHOICES[i];
                Button b=btn(em,em.equals(current)?cPeach:cInput,cText);
                b.setTextSize(22); b.setPadding(0,dp(8),0,dp(8));
                b.setBackground(rippleBg(em.equals(current)?cPeach:cInput,14));
                b.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){
                    if(holder[0]!=null) holder[0].dismiss();
                    cb.picked(em);
                }});
                LinearLayout.LayoutParams blp=new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f);
                blp.setMargins(dp(3),0,dp(3),dp(6));
                row.addView(b,blp);
            }
            grid.addView(row);
        }
        sv.addView(grid);
        sv.setLayoutParams(new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,dp(300)));
        form.addView(sv);
        form.addView(custom);
        holder[0]=builder().setTitle("Choose icon").setView(form)
            .setNegativeButton("Cancel",null)
            .setNeutralButton("No icon",new DialogInterface.OnClickListener(){
                public void onClick(DialogInterface d,int w){ cb.picked(""); }})
            .setPositiveButton("Use typed",new DialogInterface.OnClickListener(){
                public void onClick(DialogInterface d,int w){ cb.picked(custom.getText().toString().trim()); }})
            .show();
    }
    /** Emoji selector row for edit dialogs; returns holder whose [0] is current emoji. */
    String[] emojiSelectorRow(LinearLayout form,String label,String initial){
        final String[] cur={initial==null?"":initial};
        form.addView(tv(label,13,true,cMuted));
        LinearLayout row=hRow();
        final Button pick=btn(cur[0].length()>0?cur[0]:"Pick icon",cInput,cText);
        pick.setTextSize(cur[0].length()>0?24:14);
        pick.setBackground(rippleBg(cInput,14));
        pick.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){
            showEmojiPicker(cur[0],new EmojiPick(){ public void picked(String em){
                cur[0]=em;
                pick.setText(em.length()>0?em:"Pick icon");
                pick.setTextSize(em.length()>0?24:14);
            }});
        }});
        row.addView(pick,new LinearLayout.LayoutParams(dp(96),ViewGroup.LayoutParams.WRAP_CONTENT));
        TextView hint=tv("  Tap to change icon",12,false,cMuted);
        row.addView(hint);
        form.addView(row); addSpacer(form,8);
        return cur;
    }
    RippleDrawable rippleBg(int bg,int radius){
        int rip=dark?0x33FFFFFF:0x22000000;
        return new RippleDrawable(ColorStateList.valueOf(rip),roundBg(bg,radius),roundBg(Color.WHITE,radius));
    }
    void makeTappable(View v,int bg,int radius){
        v.setBackground(rippleBg(bg,radius)); v.setClickable(true); v.setFocusable(true);
    }
    void animateIn(final View v){ animateIn(v,0); }
    void animateIn(final View v,long delay){
        v.setAlpha(0f); v.setTranslationY(dp(16));
        v.animate().alpha(1f).translationY(0f).setDuration(360).setStartDelay(delay)
            .setInterpolator(new DecelerateInterpolator()).start();
    }
    void staggerIn(LinearLayout parent){
        int n=Math.min(parent.getChildCount(),14);
        for(int i=0;i<n;i++) animateIn(parent.getChildAt(i),i*40L);
    }
    void countUp(final TextView t,final String cur,final double target){
        if(hideAmounts){ t.setText(styled(money(cur,target),t.getCurrentTextColor(),42)); return; }
        ValueAnimator a=ValueAnimator.ofFloat(0f,1f); a.setDuration(450);
        a.setInterpolator(new DecelerateInterpolator());
        a.addUpdateListener(new ValueAnimator.AnimatorUpdateListener(){
            public void onAnimationUpdate(ValueAnimator an){
                float f=((Float)an.getAnimatedValue()).floatValue();
                t.setText(styled(money(cur,target*f),t.getCurrentTextColor(),42));
            }});
        a.start();
    }
    // ---- month helpers ----
    String curMonthKey(){ return today().substring(0,7); }
    String monthKeyAdd(String key,int delta){
        try{ Calendar c=Calendar.getInstance();
            c.setTime(new SimpleDateFormat("yyyy-MM",Locale.US).parse(key));
            c.add(Calendar.MONTH,delta);
            return new SimpleDateFormat("yyyy-MM",Locale.US).format(c.getTime());
        }catch(Exception e){ return key; }
    }
    String[] monthRangeOf(String key){ String any=key+"-01"; return new String[]{monthStart(any),monthEnd(any)}; }
    String monthLabel(String key,boolean withYear){
        try{ Date d=new SimpleDateFormat("yyyy-MM",Locale.US).parse(key);
            return new SimpleDateFormat(withYear?"MMM yy":"MMMM",Locale.US).format(d);
        }catch(Exception e){ return key; }
    }
    // percent change; null when previous is zero (shown as a dash / "new")
    Double pctChange(double cur,double prev){
        if(prev==0) return null;
        return Double.valueOf((cur-prev)/Math.abs(prev)*100.0);
    }
    String pctText(Double pc){
        if(pc==null) return "\u2014";
        double v=pc.doubleValue();
        return (v>=0?"\u2197 ":"\u2198 ")+String.format(Locale.US,"%.0f%%",Math.abs(v));
    }
    double balanceAsOf(String cur,String uptoDate){
        String k="asof|"+cur+"|"+uptoDate;
        Double cached=balanceCache.get(k);
        if(cached!=null) return cached.doubleValue();
        double s=0;
        for(Account a:accounts) if(cur.equals(a.currency)){
            double bal=a.opening;
            for(Tx t:txs) if(t.date.compareTo(uptoDate)<=0) bal+=txEffectOnAccount(t,a.id);
            s+=bal;
        }
        balanceCache.put(k,Double.valueOf(s));
        return s;
    }
    String otherCurrency(){
        ArrayList<String> others = otherCurrenciesInUse();
        if (!others.isEmpty()) return others.get(0);
        return "SAR".equals(primaryCurrency) ? "BDT" : "SAR";
    }
    TextView sectionTitle(String s){ TextView t=tv(s,18,true,cText); t.setPadding(dp(2),dp(6),0,dp(8)); return t; }
    LinearLayout screenHeader(String title){
        LinearLayout h=hRow(); h.setPadding(0,dp(4),0,dp(10));
        ImageView mark=logoView(44);
        mark.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){
            if(!"Home".equals(screen)){ navStack.clear(); settingsSection=null; navDirection=0; screen="Home"; show(screen); } }});
        h.addView(mark);
        h.addView(tv(title,24,true,cText),new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f));
        View av=profileAvatarView(46);
        av.setLayoutParams(lpM(dp(46),dp(46),0,0,0,0));
        av.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){ showProfileSheet(); }});
        h.addView(av);
        return h;
    }

    interface FracSetter { void set(float f); }
    void animateFrac(final View v,final FracSetter setter){
        final ValueAnimator a=ValueAnimator.ofFloat(0f,1f); a.setDuration(540);
        a.setInterpolator(new DecelerateInterpolator());
        a.addUpdateListener(new ValueAnimator.AnimatorUpdateListener(){
            public void onAnimationUpdate(ValueAnimator an){
                setter.set(((Float)an.getAnimatedValue()).floatValue()); v.invalidate();
            }});
        v.post(new Runnable(){ public void run(){ a.start(); }});
    }
    // ---- small custom chart views (paints reused, no per-frame allocation) ----
    class SegmentedBarView extends View {
        final ArrayList<Double> vals; final ArrayList<Integer> cols; final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
        float frac=0f;
        SegmentedBarView(ArrayList<Double> v,ArrayList<Integer> c){ super(MainActivity.this); vals=v; cols=c; animateFrac(this,new FracSetter(){ public void set(float f){ frac=f; } }); }
        protected void onMeasure(int w,int h){ setMeasuredDimension(MeasureSpec.getSize(w),dp(64)); }
        protected void onDraw(Canvas cv){
            double total=0; for(Double v:vals) total+=v.doubleValue();
            if(total<=0){ paint.setColor(cInput); cv.drawRoundRect(new RectF(0,0,getWidth(),getHeight()),dp(14),dp(14),paint); return; }
            float x=0; float gap=dp(4);
            for(int i=0;i<vals.size();i++){
                float w=(float)(getWidth()*frac*vals.get(i).doubleValue()/total);
                if(i<vals.size()-1) w-=gap;
                if(w<dp(6)) w=dp(6);
                paint.setColor(cols.get(i).intValue());
                cv.drawRoundRect(new RectF(x,0,Math.min(getWidth(),x+w),getHeight()),dp(12),dp(12),paint);
                x+=w+gap; if(x>=getWidth()) break;
            }
        }
    }
    class WeekBarsView extends View {
        final double[] vals; final int todayIdx; final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
        float frac=0f;
        WeekBarsView(double[] v,int t){ super(MainActivity.this); vals=v; todayIdx=t; animateFrac(this,new FracSetter(){ public void set(float f){ frac=f; } }); }
        protected void onMeasure(int w,int h){ setMeasuredDimension(MeasureSpec.getSize(w),dp(74)); }
        protected void onDraw(Canvas cv){
            double max=0; for(double v:vals) max=Math.max(max,v);
            float slot=getWidth()/7f; float bw=slot*0.52f; float base=getHeight()-dp(18);
            paint.setTextAlign(Paint.Align.CENTER); paint.setTextSize(dp(10));
            String[] days={"M","T","W","T","F","S","S"};
            for(int i=0;i<7;i++){
                float cx=slot*i+slot/2f;
                float bh=max>0?(float)(vals[i]/max)*(base-dp(6))*frac:0;
                if(bh<dp(4)) bh=dp(4);
                paint.setColor(i==todayIdx?cAccent:(dark?0xFF5A4232:0xFFE8D5C4));
                cv.drawRoundRect(new RectF(cx-bw/2f,base-bh,cx+bw/2f,base),dp(6),dp(6),paint);
                paint.setColor(i==todayIdx?cAccent:cMuted);
                cv.drawText(days[i],cx,getHeight()-dp(4),paint);
            }
        }
    }
    class SparkView extends View {
        final double[] vals; final int color; final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
        float frac=0f;
        SparkView(double[] v,int c){ super(MainActivity.this); vals=v; color=c; animateFrac(this,new FracSetter(){ public void set(float f){ frac=f; } }); }
        protected void onMeasure(int w,int h){ setMeasuredDimension(MeasureSpec.getSize(w),dp(74)); }
        protected void onDraw(Canvas cv){
            if(vals.length<2) return;
            double max=0,sum=0; for(double v:vals){ max=Math.max(max,v); sum+=v; }
            double avg=sum/vals.length;
            float top=dp(8),base=getHeight()-dp(10);
            // dashed average line
            paint.setColor(cMuted); paint.setStrokeWidth(dp(1));
            float ay=max>0?(float)(base-(avg/max)*(base-top)):base;
            for(float x=0;x<getWidth();x+=dp(8)) cv.drawLine(x,ay,Math.min(getWidth(),x+dp(4)),ay,paint);
            Path path=new Path();
            int upto=Math.max(1,(int)Math.ceil(frac*(vals.length-1)));
            for(int i=0;i<=upto&&i<vals.length;i++){
                float x=(float)i/(vals.length-1)*getWidth();
                float y=max>0?(float)(base-(vals[i]/max)*(base-top)):base;
                if(i==0) path.moveTo(x,y); else path.lineTo(x,y);
            }
            paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(dp(2)); paint.setColor(color);
            paint.setStrokeJoin(Paint.Join.ROUND); paint.setStrokeCap(Paint.Cap.ROUND);
            cv.drawPath(path,paint); paint.setStyle(Paint.Style.FILL);
        }
    }
    class RingView extends View {
        final float target; final int color; final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
        float frac=0f;
        RingView(float f,int c){ super(MainActivity.this); target=Math.max(0,Math.min(1,f)); color=c;
            animateFrac(this,new FracSetter(){ public void set(float v){ frac=target*v; } }); }
        protected void onMeasure(int w,int h){ setMeasuredDimension(dp(84),dp(84)); }
        protected void onDraw(Canvas cv){
            float sw=dp(11); RectF r=new RectF(sw/2,sw/2,getWidth()-sw/2,getHeight()-sw/2);
            paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(sw); paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setColor(dark?0xFF453127:0xFFF0E2D6);
            cv.drawArc(r,0,360,false,paint);
            paint.setColor(color);
            cv.drawArc(r,-90,360*frac,false,paint);
            paint.setStyle(Paint.Style.FILL);
        }
    }
    class DonutView extends View {
        final ArrayList<Double> vals; final ArrayList<Integer> cols; final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
        float frac=0f;
        DonutView(ArrayList<Double> v,ArrayList<Integer> c){ super(MainActivity.this); vals=v; cols=c;
            animateFrac(this,new FracSetter(){ public void set(float f){ frac=f; } }); }
        protected void onMeasure(int w,int h){ setMeasuredDimension(dp(132),dp(132)); }
        protected void onDraw(Canvas cv){
            double total=0; for(Double v:vals) total+=v.doubleValue();
            float sw=dp(26); RectF r=new RectF(sw/2,sw/2,getWidth()-sw/2,getHeight()-sw/2);
            paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(sw);
            paint.setColor(dark?0xFF453127:0xFFF0E2D6);
            cv.drawArc(r,0,360,false,paint);
            if(total>0){
                float start=-90f;
                for(int i=0;i<vals.size();i++){
                    float sweep=(float)(360*vals.get(i).doubleValue()/total)*frac;
                    if(sweep>0.5f){
                        paint.setColor(cols.get(i).intValue());
                        cv.drawArc(r,start,Math.max(0,sweep-1.5f),false,paint);
                    }
                    start+=(float)(360*vals.get(i).doubleValue()/total)*frac;
                }
            }
            paint.setStyle(Paint.Style.FILL);
        }
    }
    class TrendView extends View {
        final double[] daily; final int daysInMonth; final int todayDay; final int color;
        final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
        TrendView(double[] d,int dim,int td,int c){ super(MainActivity.this); daily=d; daysInMonth=dim; todayDay=td; color=c; }
        protected void onMeasure(int w,int h){ setMeasuredDimension(MeasureSpec.getSize(w),dp(96)); }
        protected void onDraw(Canvas cv){
            double max=0,min=0;
            for(double v:daily){ max=Math.max(max,v); min=Math.min(min,v); }
            if(max==min) max=min+1;
            float left=dp(4),right=getWidth()-dp(4),top=dp(10),base=getHeight()-dp(20);
            paint.setColor(0x55000000); paint.setStrokeWidth(dp(1));
            for(int i=0;i<3;i++){ float y=top+(base-top)*i/2f; cv.drawLine(left,y,right,y,paint); }
            Path path=new Path(); float lastX=left,lastY=base;
            for(int i=0;i<daily.length;i++){
                float x=left+(right-left)*(daysInMonth<=1?0:(float)i/(daysInMonth-1));
                float y=(float)(base-((daily[i]-min)/(max-min))*(base-top));
                if(i==0) path.moveTo(x,y); else path.lineTo(x,y);
                lastX=x; lastY=y;
            }
            paint.setStyle(Paint.Style.STROKE); paint.setStrokeWidth(dp(2)); paint.setColor(color);
            paint.setStrokeJoin(Paint.Join.ROUND); paint.setStrokeCap(Paint.Cap.ROUND);
            cv.drawPath(path,paint);
            // dotted projection to month end at current balance
            paint.setStrokeWidth(dp(2));
            for(float x=lastX+dp(4);x<right;x+=dp(7)) cv.drawPoint(x,lastY,paint);
            paint.setStyle(Paint.Style.FILL);
            cv.drawCircle(lastX,lastY,dp(4),paint);
            paint.setTextSize(dp(10)); paint.setTextAlign(Paint.Align.LEFT);
            cv.drawText("1",left,getHeight()-dp(5),paint);
            paint.setTextAlign(Paint.Align.RIGHT);
            cv.drawText(String.valueOf(daysInMonth),right,getHeight()-dp(5),paint);
        }
    }
    void addSpacer(LinearLayout parent,int h){ View v=new View(this); v.setLayoutParams(lp(1,dp(h))); parent.addView(v); }
    EditText input(String hint,String value,int inputType){
        EditText e=new EditText(this); e.setHint(hint); e.setText(value); e.setInputType(inputType); e.setTextColor(cText); e.setHintTextColor(cMuted);
        e.setBackground(roundBg(cInput,14)); e.setPadding(dp(12),dp(10),dp(12),dp(10));
        e.setLayoutParams(lpM(ViewGroup.LayoutParams.MATCH_PARENT,ViewGroup.LayoutParams.WRAP_CONTENT,0,4,0,10)); return e;
    }
    Spinner spinner(List<String> items,int selected){
        Spinner s=new Spinner(themedCtx());
        ArrayAdapter<String> ad=new ArrayAdapter<String>(themedCtx(),android.R.layout.simple_spinner_item,items){
            public View getView(int pos,View cv,ViewGroup parent){
                View v=super.getView(pos,cv,parent);
                if(v instanceof TextView) ((TextView)v).setTextColor(cText);
                return v;
            }
        };
        ad.setDropDownViewResource(android.R.layout.simple_spinner_dropdown_item); s.setAdapter(ad);
        s.setBackground(roundBg(cInput,12)); s.setPadding(dp(10),dp(6),dp(10),dp(6));
        if(selected>=0&&selected<items.size()) s.setSelection(selected);
        s.setLayoutParams(lpM(ViewGroup.LayoutParams.MATCH_PARENT,ViewGroup.LayoutParams.WRAP_CONTENT,0,4,0,10)); return s;
    }
    ProgressBar progress(double frac,int color){
        ProgressBar p=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);
        p.setMax(1000); p.setProgress((int)(Math.max(0,Math.min(1,frac))*1000), true);
        p.getProgressDrawable().setColorFilter(color,android.graphics.PorterDuff.Mode.SRC_IN);
        p.setLayoutParams(lpM(ViewGroup.LayoutParams.MATCH_PARENT,dp(10),0,6,0,6)); return p;
    }

    // Bottom-nav icons redrawn as vector line icons (house / person+coin /
    // document chart / pill search bar), tinted by selection state.
    class NavIconView extends View {
        final String kind; final int color;
        NavIconView(String kind,int color){ super(MainActivity.this); this.kind=kind; this.color=color; }
        protected void onDraw(Canvas cv){
            Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
            paint.setColor(color); paint.setStyle(Paint.Style.STROKE);
            paint.setStrokeWidth(dp(2)); paint.setStrokeCap(Paint.Cap.ROUND);
            paint.setStrokeJoin(Paint.Join.ROUND);
            float w=getWidth(), h=getHeight();
            if("Home".equals(kind)){
                Path p=new Path();
                p.moveTo(w*0.08f,h*0.48f); p.lineTo(w*0.5f,h*0.08f); p.lineTo(w*0.92f,h*0.48f);
                p.moveTo(w*0.2f,h*0.4f); p.lineTo(w*0.2f,h*0.9f); p.lineTo(w*0.8f,h*0.9f);
                p.lineTo(w*0.8f,h*0.4f);
                p.moveTo(w*0.42f,h*0.9f); p.lineTo(w*0.42f,h*0.62f);
                p.lineTo(w*0.58f,h*0.62f); p.lineTo(w*0.58f,h*0.9f);
                cv.drawPath(p,paint);
            } else if("Accounts".equals(kind)){
                cv.drawCircle(w*0.42f,h*0.3f,h*0.2f,paint);
                Path p=new Path();
                p.moveTo(w*0.08f,h*0.92f);
                p.cubicTo(w*0.08f,h*0.62f,w*0.24f,h*0.56f,w*0.42f,h*0.56f);
                p.cubicTo(w*0.56f,h*0.56f,w*0.66f,h*0.6f,w*0.72f,h*0.68f);
                cv.drawPath(p,paint);
                cv.drawCircle(w*0.78f,h*0.78f,h*0.16f,paint);
            } else if("Reports".equals(kind)){
                float x0=w*0.22f,x1=w*0.78f,y0=h*0.06f,y1=h*0.94f,fold=w*0.18f;
                Path p=new Path();
                p.moveTo(x0,y0); p.lineTo(x1-fold,y0); p.lineTo(x1,y0+fold);
                p.lineTo(x1,y1); p.lineTo(x0,y1); p.close();
                p.moveTo(x1-fold,y0); p.lineTo(x1-fold,y0+fold); p.lineTo(x1,y0+fold);
                cv.drawPath(p,paint);
                float base=y1-h*0.14f;
                float[] bars={0.22f,0.4f,0.3f,0.52f};
                for(int i=0;i<4;i++){
                    float bx=x0+w*0.1f+i*w*0.11f;
                    cv.drawLine(bx,base,bx,base-h*bars[i],paint);
                }
                Path arrow=new Path();
                arrow.moveTo(x0+w*0.06f,base-h*0.3f);
                arrow.lineTo(x0+w*0.2f,base-h*0.44f);
                arrow.lineTo(x0+w*0.3f,base-h*0.36f);
                arrow.lineTo(x0+w*0.46f,base-h*0.58f);
                cv.drawPath(arrow,paint);
                cv.drawLine(x0+w*0.38f,base-h*0.58f,x0+w*0.46f,base-h*0.58f,paint);
                cv.drawLine(x0+w*0.46f,base-h*0.58f,x0+w*0.46f,base-h*0.48f,paint);
            } else { // Search pill
                RectF r=new RectF(w*0.04f,h*0.24f,w*0.96f,h*0.76f);
                cv.drawRoundRect(r,h*0.26f,h*0.26f,paint);
                cv.drawCircle(w*0.3f,h*0.48f,h*0.13f,paint);
                cv.drawLine(w*0.39f,h*0.58f,w*0.47f,h*0.66f,paint);
            }
        }
    }
    void buildShell(){
        FrameLayout root=new FrameLayout(this); root.setBackgroundColor(cBg);
        LinearLayout main=new LinearLayout(this); main.setOrientation(LinearLayout.VERTICAL);
        scrollView=new ScrollView(this); scrollView.setFillViewport(true);
        scrollView.setVerticalScrollBarEnabled(false);
        content=new LinearLayout(this); content.setOrientation(LinearLayout.VERTICAL);
        content.setPadding(dp(16),dp(14),dp(16),dp(104));
        scrollView.addView(content);
        stickyHeader=new LinearLayout(this); stickyHeader.setOrientation(LinearLayout.VERTICAL);
        stickyHeader.setBackgroundColor(cBg);
        stickyHeader.setPadding(dp(16),dp(10),dp(16),dp(2));
        stickyHeader.setVisibility(View.GONE);
        main.addView(stickyHeader);
        main.addView(scrollView,new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,0,1f));
        navBar=new LinearLayout(this); navBar.setOrientation(LinearLayout.HORIZONTAL);
        navBar.setBackgroundColor(cCard); navBar.setPadding(dp(8),dp(8),dp(8),dp(10)); navBar.setElevation(dp(10));
        main.addView(navBar);
        root.addView(main,new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,ViewGroup.LayoutParams.MATCH_PARENT));
        fabBtn=btn("+",cPeach,cBrown); fabBtn.setTextSize(28); fabBtn.setTypeface(Typeface.DEFAULT_BOLD);
        fabBtn.setBackground(rippleBg(cPeach,20));
        FrameLayout.LayoutParams fp=new FrameLayout.LayoutParams(dp(62),dp(62));
        fp.gravity=Gravity.BOTTOM|Gravity.END; fp.setMargins(0,0,dp(18),dp(88));
        fabBtn.setLayoutParams(fp); fabBtn.setElevation(dp(7));
        fabBtn.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){
            v.animate().scaleX(0.92f).scaleY(0.92f).setDuration(90).withEndAction(new Runnable(){
                public void run(){ fabBtn.animate().scaleX(1f).scaleY(1f).setDuration(140)
                    .setInterpolator(new DecelerateInterpolator()).start(); }}).start();
            if("Accounts".equals(screen)) showAccountDialog(null);
            else if("Templates".equals(screen)) showTemplateDialog(null);
            else if("Loans".equals(screen)) showLoanDialog(null);
            else if("AccountDetail".equals(screen))
                showTxDialog(null,prefDefaultEntryType,0,null,detailAccountId,0);
            else if("CategoryDetail".equals(screen)){
                Category dc=categoryById(detailCategoryId);
                showTxDialog(null,dc!=null?dc.type:prefDefaultEntryType,0,null,0,detailCategoryId);
            }
            else showTxDialog(null,prefDefaultEntryType,0);
        }});
        root.addView(fabBtn);
        // Edge-to-edge (targetSdk 35+): keep header, bottom nav and FAB clear of system bars
        final FrameLayout.LayoutParams fabParams=fp;
        final LinearLayout mainRef=main;
        root.setOnApplyWindowInsetsListener(new View.OnApplyWindowInsetsListener(){
            public android.view.WindowInsets onApplyWindowInsets(View v, android.view.WindowInsets insets){
                int top, bottom, left, right;
                if (Build.VERSION.SDK_INT>=30){
                    android.graphics.Insets bars=insets.getInsets(
                        android.view.WindowInsets.Type.systemBars()
                        | android.view.WindowInsets.Type.displayCutout());
                    top=bars.top; bottom=bars.bottom; left=bars.left; right=bars.right;
                } else {
                    top=insets.getSystemWindowInsetTop(); bottom=insets.getSystemWindowInsetBottom();
                    left=insets.getSystemWindowInsetLeft(); right=insets.getSystemWindowInsetRight();
                }
                mainRef.setPadding(left, top, right, bottom);
                fabParams.setMargins(0,0,dp(18)+right,dp(88)+bottom);
                fabBtn.setLayoutParams(fabParams);
                return insets;
            }
        });
        setContentView(root);
        root.requestApplyInsets();
    }
    void buildNav(){
        navBar.removeAllViews();
        java.util.List<String> order=Logic.normalizeNavOrder(prefNavOrder);
        String[] items=order.toArray(new String[0]);
        for(int i=0;i<items.length;i++){
            final String it=items[i];
            boolean sel=it.equals(screen);
            LinearLayout item=new LinearLayout(this); item.setOrientation(LinearLayout.VERTICAL);
            item.setGravity(Gravity.CENTER); item.setPadding(dp(2),dp(4),dp(2),dp(2));
            LinearLayout iconWrap=new LinearLayout(this); iconWrap.setGravity(Gravity.CENTER);
            iconWrap.setPadding(dp(14),dp(4),dp(14),dp(4));
            if(sel) iconWrap.setBackground(roundBg(cPeach,16));
            NavIconView icon=new NavIconView(it,sel?cBrown:cMuted);
            iconWrap.addView(icon,new LinearLayout.LayoutParams(dp(30),dp(26)));
            item.addView(iconWrap);
            if(prefNavLabels){
                TextView lab=tv(it,12,sel,sel?cText:cMuted); lab.setGravity(Gravity.CENTER);
                item.addView(lab);
            }
            item.setContentDescription(it);
            item.setBackground(rippleBg(Color.TRANSPARENT,18));
            item.setClickable(true); item.setFocusable(true);
            item.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){
                if(!it.equals(screen)){ settingsSection=null; navStack.clear(); navDirection=0; screen=it; show(screen); }
            }});
            navBar.addView(item,new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f));
            if(sel){ iconWrap.setScaleX(0.85f); iconWrap.setScaleY(0.85f);
                iconWrap.animate().scaleX(1f).scaleY(1f).setDuration(220)
                    .setInterpolator(new DecelerateInterpolator()).start(); }
        }
    }
    void show(String s){
        captureScroll(); // remember where we left the screen we're leaving/refreshing
        // detail entity deleted while viewing it: fall back to its parent list
        if("AccountDetail".equals(s)&&accountByIdExact(detailAccountId)==null){
            if(!navStack.isEmpty()){ handleBack(); return; }
            s="Accounts";
        }
        if("CategoryDetail".equals(s)&&categoryById(detailCategoryId)==null){
            if(!navStack.isEmpty()){ handleBack(); return; }
            s="Reports";
        }
        screen=s;
        closeOpenSwipe(null); openSwipeFg=null;
        final String key=scrollKeyFor(s);
        final boolean sameScreen=key.equals(currentScrollKey);
        Integer savedY=scrollPositions.get(key);
        final int targetY=savedY==null?0:savedY.intValue();
        currentScrollKey=key;
        buildNav();
        if(navBar!=null) navBar.setVisibility(
            (isDetailScreen()||"Settings".equals(s))?View.GONE:View.VISIBLE);
        if(stickyHeader!=null && !"Settings".equals(s)){
            stickyHeader.removeAllViews(); stickyHeader.setVisibility(View.GONE);
        }
        content.animate().cancel();
        content.setAlpha(1f); content.setTranslationX(0f); content.setTranslationY(0f);
        content.setScaleX(1f); content.setScaleY(1f);
        content.removeAllViews();
        if(scrollView!=null) scrollView.scrollTo(0,0);
        if(fabBtn!=null){
            fabBtn.setVisibility(("Reports".equals(s)||"Settings".equals(s))?View.GONE:View.VISIBLE);
            // detail screens hide the bottom nav, so the FAB sits lower
            FrameLayout.LayoutParams fp2=(FrameLayout.LayoutParams)fabBtn.getLayoutParams();
            fp2.setMargins(0,0,dp(18),dp(isDetailScreen()?24:88));
            fabBtn.setLayoutParams(fp2);
            fabBtn.setText("Accounts".equals(s)?"\u25ad+":"+");
            fabBtn.setTextSize("Accounts".equals(s)?19:28);
            fabBtn.setContentDescription("Templates".equals(s)?"Add template":"Loans".equals(s)?"Add loan":"Add entry");
        }
        if("Home".equals(s)) showHome();
        else if("Accounts".equals(s)) showAccounts();
        else if("Search".equals(s)||"Activity".equals(s)) showSearch();
        else if("Budgets".equals(s)) showBudgets();
        else if("Goals".equals(s)) showGoals();
        else if("Reports".equals(s)) showReports();
        else if("Settings".equals(s)) showSettings();
        else if("Templates".equals(s)) showTemplates();
        else if("Loans".equals(s)) showLoans();
        else if("AccountDetail".equals(s)) showAccountDetail();
        else if("CategoryDetail".equals(s)) showCategoryDetail();
        // Transitions: forward/back slide, tab switch gentle fade-rise.
        // Same-screen refreshes and scroll-restore returns never replay them.
        int dir=navDirection; navDirection=0;
        if(!sameScreen && dir!=0){
            content.setAlpha(0f);
            content.setTranslationX(dp(dir>0?44:-44));
            content.animate().alpha(1f).translationX(0f).setDuration(360)
                .setInterpolator(new DecelerateInterpolator()).start();
        } else if(targetY<=0 && !sameScreen){
            if("Home".equals(s)) staggerIn(content); else animateIn(content);
        }
        restoreScroll(targetY);
    }

    LinearLayout totalsCard(String title,String from,String to){
        LinearLayout c=card(); c.addView(tv(title,16,true,cText)); addSpacer(c,6);
        String[] types={"income","expense","saving"}; String[] labels={"In","Out","Saved"}; int[] cols={cIncome,cExpense,cSaving};
        for(int i=0;i<3;i++){
            LinearLayout r=hRow();
            TextView dot=tv("●",12,false,cols[i]); r.addView(dot);
            TextView lab=tv("  "+labels[i],14,false,cMuted); r.addView(lab,new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f));
            StringBuilder amounts=new StringBuilder();
            for(String cur:currenciesInUse()){
                double v=total(types[i],cur,from,to);
                if(v==0 && !cur.equals(primaryCurrency)) continue;
                if(amounts.length()>0) amounts.append("   ");
                amounts.append(money(cur,v));
            }
            TextView amtV=tv(amounts.toString(),13,true,cText);
            amtV.setMaxLines(2); amtV.setGravity(Gravity.END);
            r.addView(amtV);
            c.addView(r); addSpacer(c,4);
        }
        return c;
    }

    ArrayList<Map.Entry<String,Double>> catSpending(String cur,String from,String to){
        Map<String,Double> byCat=new HashMap<String,Double>();
        for(Tx x:txs) if("expense".equals(x.type)&&cur.equals(txCurrency(x))&&x.date.compareTo(from)>=0&&x.date.compareTo(to)<=0){
            Category c=categoryById(x.categoryId); String n=c==null?"Other":c.name;
            byCat.put(n,(byCat.containsKey(n)?byCat.get(n).doubleValue():0)+x.amount);
        }
        ArrayList<Map.Entry<String,Double>> e=new ArrayList<Map.Entry<String,Double>>(byCat.entrySet());
        Collections.sort(e,new Comparator<Map.Entry<String,Double>>(){
            public int compare(Map.Entry<String,Double> a,Map.Entry<String,Double> b){ return Double.compare(b.getValue(),a.getValue()); }});
        return e;
    }
    int colorForCatName(String name){
        for(Category c:categories) if(c.name.equals(name)) return catColor(c);
        return cAccent;
    }
    LinearLayout inOutTile(String label,String glyph,int glyphBg,int glyphFg,double amount,Double pc,boolean upIsGood,final String addType){
        LinearLayout t=new LinearLayout(this); t.setOrientation(LinearLayout.VERTICAL);
        t.setPadding(dp(12),dp(12),dp(12),dp(12)); t.setElevation(dp(2));
        makeTappable(t,cCard,20);
        LinearLayout head=hRow();
        TextView g=tv(glyph,14,true,glyphFg); g.setGravity(Gravity.CENTER);
        g.setBackground(roundBg(glyphBg,10)); g.setLayoutParams(lpM(dp(30),dp(30),0,0,7,0));
        head.addView(g); head.addView(tv(label,14,true,cText));
        t.addView(head); addSpacer(t,8);
        TextView amt=tv(moneyWhole(primaryCurrency,amount),16,true,"Kept".equals(label)?cIncome:cText);
        amt.setMaxLines(1); amt.setEllipsize(android.text.TextUtils.TruncateAt.END);
        t.addView(amt);
        int pcColor=cMuted;
        if(pc!=null){ boolean good=(pc.doubleValue()>=0)==upIsGood; pcColor=good?cIncome:cExpense; }
        t.addView(tv(pctText(pc),13,true,pcColor));
        t.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){ showTxDialog(null,addType,0); }});
        return t;
    }
    void showHome(){
        String t=today();
        if(homeMonth==null) homeMonth=curMonthKey();
        final String mk=homeMonth;
        String[] mr=monthRangeOf(mk); String mf=mr[0], mt=mr[1];
        String[] pr=monthRangeOf(monthKeyAdd(mk,-1));
        String cur=primaryCurrency, other=otherCurrency();

        content.addView(screenHeader(""));
        // greeting (header title intentionally blank on Home, greeting is the headline)
        TextView greet=tv(greeting()+", "+profileName+".",24,true,cText);
        content.addView(greet);
        if(prefQuote&&quoteIdx<0){
            quoteIdx=Logic.nextQuoteIndex(lastQuoteIdx,new java.util.Random());
            lastQuoteIdx=quoteIdx; save();
        }
        final TextView quoteV=tv("\uD83D\uDCA1 "+Logic.QUOTES[Math.max(0,quoteIdx)],13,false,cMuted);
        quoteV.setTypeface(null,Typeface.ITALIC);
        quoteV.setMaxLines(2);
        quoteV.setPadding(0,dp(3),0,0);
        quoteV.setContentDescription("Money quote. Tap for another.");
        quoteV.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){
            quoteIdx=Logic.nextQuoteIndex(quoteIdx,new java.util.Random());
            lastQuoteIdx=quoteIdx; save();
            quoteV.animate().alpha(0f).setDuration(150)
                .withEndAction(new Runnable(){ public void run(){
                    quoteV.setText("\uD83D\uDCA1 "+Logic.QUOTES[quoteIdx]);
                    quoteV.animate().alpha(1f).setDuration(220).start();
                }}).start();
        }});
        if(prefQuote) content.addView(quoteV);
        double todayOut=total("expense",cur,t,t);
        String sub=hideAmounts?"Amounts are hidden. Tap the eye on your balance card to show them."
            :(todayOut>0?"You've spent "+moneyWhole(cur,todayOut)+" today. Keep it steady."
            :"Nothing spent yet today. A calm start.");
        TextView subV=tv(sub,15,false,cMuted); subV.setPadding(0,dp(4),0,dp(14));
        content.addView(subV);

        // ---- total balance peach card ----
        FrameLayout balFrame=new FrameLayout(this);
        balFrame.setLayoutParams(lpM(ViewGroup.LayoutParams.MATCH_PARENT,ViewGroup.LayoutParams.WRAP_CONTENT,0,0,0,12));
        balFrame.setElevation(dp(3));
        View deco=new View(this){
            final Paint paint=new Paint(Paint.ANTI_ALIAS_FLAG);
            protected void onDraw(Canvas cv){
                GradientDrawable g=new GradientDrawable(GradientDrawable.Orientation.TL_BR,
                    dark?new int[]{0xFF5A3826,0xFF4A2E20}:new int[]{0xFFFBDCC9,0xFFF6C6AC});
                g.setCornerRadius(dp(28)); g.setBounds(0,0,getWidth(),getHeight()); g.draw(cv);
                paint.setColor(dark?0x22FFFFFF:0x33FFFFFF);
                cv.drawCircle(getWidth()*0.92f,getHeight()*0.08f,dp(90),paint);
                cv.drawCircle(getWidth()*0.72f,getHeight()*1.05f,dp(70),paint);
            }};
        balFrame.addView(deco,new FrameLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,ViewGroup.LayoutParams.MATCH_PARENT));
        LinearLayout bal=new LinearLayout(this); bal.setOrientation(LinearLayout.VERTICAL);
        bal.setPadding(dp(20),dp(16),dp(20),dp(18));
        LinearLayout balTop=hRow();
        balTop.addView(tv("Total balance",15,true,cBrown),new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f));
        Button monthChip=btn(monthLabel(mk,false)+"  \u25be",dark?0xFF6B4630:0xFFEBC3AC,cBrown);
        monthChip.setTextSize(13); monthChip.setPadding(dp(12),dp(6),dp(12),dp(6));
        monthChip.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){ pickMonth(mk,true); }});
        balTop.addView(monthChip);
        Button eye=btn(hideAmounts?"\u25ce":"\u25c9",Color.TRANSPARENT,cBrown);
        eye.setTextSize(19); eye.setPadding(dp(10),dp(4),dp(2),dp(4));
        eye.setContentDescription(hideAmounts?"Show amounts":"Hide amounts");
        eye.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){
            hideAmounts=!hideAmounts; save(); show(screen); }});
        balTop.addView(eye);
        bal.addView(balTop); addSpacer(bal,6);
        TextView bigBal=tv(money(cur,0),42,true,cBrown);
        bigBal.setMaxLines(1);
        bigBal.setAutoSizeTextTypeUniformWithConfiguration(26,42,2,android.util.TypedValue.COMPLEX_UNIT_SP);
        bal.addView(bigBal);
        countUp(bigBal,cur,balanceAsOf(cur,mt));
        double inM=total("income",cur,mf,mt), outM=total("expense",cur,mf,mt);
        double kept=inM-outM;
        LinearLayout keptRow=hRow(); addSpacer(bal,4);
        int keptPct=inM>0?(int)Math.round(100.0*kept/inM):0;
        TextView keptPill=tv("\u25a3 Kept "+keptPct+"%",14,true,cIncome);
        keptPill.setBackground(roundBg(dark?0xFF3A2A1E:0xFFF3D9C6,16));
        keptPill.setPadding(dp(12),dp(7),dp(12),dp(7));
        keptRow.addView(keptPill);
        TextView keptTxt=tv("  "+moneyWhole(cur,kept)+" of "+moneyWhole(cur,inM),14,false,cBrown);
        keptRow.addView(keptTxt);
        bal.addView(keptRow); addSpacer(bal,10);
        StringBuilder secondary=new StringBuilder();
        for(String oc:otherCurrenciesInUse()){
            if(secondary.length()>0) secondary.append("\n");
            secondary.append(oc).append(" balance ").append(money(oc,balanceAsOf(oc,mt)));
        }
        if(secondary.length()>0){
            secondary.append("   ·   Combined ").append(money(cur,combinedBalanceAsOf(mt)));
            TextView secV=tv(secondary.toString(),13,false,cBrown);
            secV.setLineSpacing(dp(2),1f);
            bal.addView(secV);
        }
        balFrame.addView(bal);
        content.addView(balFrame);

        // ---- In / Out / Kept tiles ----
        double inP=total("income",cur,pr[0],pr[1]), outP=total("expense",cur,pr[0],pr[1]);
        LinearLayout tiles=hRow();
        LinearLayout tIn=inOutTile("In","\u2199",dark?0xFF1E3A2A:0xFFD9F2E2,cIncome,inM,pctChange(inM,inP),true,"income");
        LinearLayout tOut=inOutTile("Out","\u2197",dark?0xFF3E2424:0xFFFBE0E0,cExpense,outM,pctChange(outM,outP),false,"expense");
        LinearLayout tKept=inOutTile("Kept","\u25a3",dark?0xFF3A3320:0xFFF7EBC8,0xFF9A7B1E,kept,pctChange(kept,inP-outP),true,"saving");
        LinearLayout.LayoutParams a=new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f); a.setMargins(0,0,dp(4),0);
        LinearLayout.LayoutParams b2=new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f); b2.setMargins(dp(4),0,dp(4),0);
        LinearLayout.LayoutParams c2=new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f); c2.setMargins(dp(4),0,0,0);
        tiles.addView(tIn,a); tiles.addView(tOut,b2); tiles.addView(tKept,c2);
        content.addView(tiles);
        addSpacer(content,12);

        content.addView(sectionTitle("Overview"));

        // ---- Accounts overview card ----
        LinearLayout accCard=card(); accCard.setElevation(dp(2));
        makeTappable(accCard,cCard,24);
        LinearLayout ah=hRow();
        ah.addView(tv("\u25a6  Accounts",16,true,cText),new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f));
        ah.addView(tv(accounts.size()+" accounts",13,false,cMuted));
        accCard.addView(ah); addSpacer(accCard,4);
        accCard.addView(tv(moneyWhole(cur,balanceFor(cur)),28,true,cText));
        addSpacer(accCard,8);
        int[] accCols={0xFF0CA678,0xFF4C6EF5,0xFFF08C00,0xFF7048E8,0xFFE64980,0xFF1098AD};
        int shownAcc=0;
        for(Account acc:accounts){
            if(shownAcc>=3) break;
            final Account stripAcc=acc;
            LinearLayout strip=new LinearLayout(this); strip.setOrientation(LinearLayout.VERTICAL);
            makeTappable(strip,accCols[shownAcc%accCols.length],16);
            strip.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){
                openAccountDetail(stripAcc); }});
            strip.setPadding(dp(14),dp(10),dp(14),dp(10));
            strip.addView(tv(accEmoji(acc)+"  "+acc.name,14,true,Color.WHITE));
            strip.addView(tv(money(acc.currency,accountBalance(acc)),13,false,0xE6FFFFFF));
            LinearLayout.LayoutParams slp=lpM(ViewGroup.LayoutParams.MATCH_PARENT,ViewGroup.LayoutParams.WRAP_CONTENT,0,0,0,shownAcc==Math.min(3,accounts.size())-1?0:8);
            strip.setLayoutParams(slp);
            accCard.addView(strip); shownAcc++;
        }
        accCard.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){ screen="Accounts"; show(screen); }});
        if(homeCard("accounts")) content.addView(accCard);

        // ---- Categories segmented bar ----
        LinearLayout catCard=card();
        LinearLayout ch=hRow();
        ch.addView(tv("\u25a6  Categories",16,true,cText),new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f));
        ch.addView(tv(monthLabel(mk,false),13,false,cMuted));
        catCard.addView(ch); addSpacer(catCard,4);
        catCard.addView(tv(moneyWhole(cur,outM),28,true,cText));
        addSpacer(catCard,8);
        ArrayList<Map.Entry<String,Double>> cats=catSpending(cur,mf,mt);
        if(cats.isEmpty()){
            catCard.addView(tv("No spending this month yet.",14,false,cMuted));
        } else {
            ArrayList<Double> vals=new ArrayList<Double>(); ArrayList<Integer> cols=new ArrayList<Integer>();
            double otherSum=0;
            for(int i=0;i<cats.size();i++){
                if(i<5){ vals.add(cats.get(i).getValue()); cols.add(Integer.valueOf(colorForCatName(cats.get(i).getKey()))); }
                else otherSum+=cats.get(i).getValue().doubleValue();
            }
            if(otherSum>0){ vals.add(Double.valueOf(otherSum)); cols.add(Integer.valueOf(0xFFADB5BD)); }
            catCard.addView(new SegmentedBarView(vals,cols),
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,dp(64)));
            addSpacer(catCard,8);
            Map.Entry<String,Double> top=cats.get(0);
            LinearLayout tr2=hRow();
            TextView dot=tv("\u25cf",12,false,colorForCatName(top.getKey())); tr2.addView(dot);
            tr2.addView(tv("  "+catEmoji(categoryByName(top.getKey()))+" "+top.getKey(),14,true,cText),new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f));
            tr2.addView(tv(moneyWhole(cur,top.getValue().doubleValue()),14,true,cText));
            tr2.setPadding(dp(6),dp(8),dp(6),dp(8));
            makeTappable(tr2,Color.TRANSPARENT,12);
            final Category topCat=categoryByName(top.getKey());
            tr2.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){
                openCategoryDetail(topCat); }});
            catCard.addView(tr2);
        }
        if(homeCard("categories")) content.addView(catCard);

        // ---- This week + Last 30 days ----
        LinearLayout weekRow=hRow();
        LinearLayout weekCard=card(); weekCard.setLayoutParams(new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f));
        String[] wr=weekRange();
        double weekOut=total("expense",cur,wr[0],wr[1]);
        // last week range
        Calendar lc=Calendar.getInstance();
        try{ lc.setTime(new SimpleDateFormat("yyyy-MM-dd",Locale.US).parse(wr[0])); }catch(Exception ignored){}
        lc.add(Calendar.DAY_OF_MONTH,-7); String lwFrom=fmtDate(lc.getTime());
        lc.add(Calendar.DAY_OF_MONTH,6); String lwTo=fmtDate(lc.getTime());
        double lastWeekOut=total("expense",cur,lwFrom,lwTo);
        LinearLayout wh=hRow();
        wh.addView(tv("This week",14,true,cText),new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f));
        Double wpc=pctChange(weekOut,lastWeekOut);
        wh.addView(tv(wpc==null?"vs last":pctText(wpc),12,true,wpc!=null&&wpc.doubleValue()>0?cExpense:cIncome));
        weekCard.addView(wh);
        weekCard.addView(tv(moneyWhole(cur,weekOut),22,true,cText));
        double[] dayVals=new double[7];
        Calendar dc=Calendar.getInstance();
        try{ dc.setTime(new SimpleDateFormat("yyyy-MM-dd",Locale.US).parse(wr[0])); }catch(Exception ignored){}
        int todayIdx=-1;
        for(int i=0;i<7;i++){ String ds=fmtDate(dc.getTime()); dayVals[i]=total("expense",cur,ds,ds);
            if(ds.equals(t)) todayIdx=i; dc.add(Calendar.DAY_OF_MONTH,1); }
        weekCard.addView(new WeekBarsView(dayVals,todayIdx),
            new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,dp(74)));
        LinearLayout.LayoutParams wlp=new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f); wlp.setMargins(0,0,dp(5),12);
        weekCard.setLayoutParams(wlp);
        if(homeCard("week")) weekRow.addView(weekCard);

        LinearLayout l30Card=card();
        double[] last30=new double[30]; double sum30=0,sumPrev30=0;
        for(int i=29;i>=0;i--){ Calendar d=Calendar.getInstance(); d.add(Calendar.DAY_OF_MONTH,-i);
            String ds=fmtDate(d.getTime()); last30[29-i]=total("expense",cur,ds,ds); sum30+=last30[29-i]; }
        for(int i=59;i>=30;i--){ Calendar d=Calendar.getInstance(); d.add(Calendar.DAY_OF_MONTH,-i);
            sumPrev30+=total("expense",cur,fmtDate(d.getTime()),fmtDate(d.getTime())); }
        LinearLayout lh=hRow();
        lh.addView(tv("Last 30 days",14,true,cText),new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f));
        Double lpc=pctChange(sum30,sumPrev30);
        lh.addView(tv(pctText(lpc),12,true,lpc!=null&&lpc.doubleValue()>0?cExpense:cIncome));
        l30Card.addView(lh);
        l30Card.addView(tv(moneyWhole(cur,sum30),22,true,cText));
        l30Card.addView(new SparkView(last30,cAccent),
            new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,dp(74)));
        LinearLayout.LayoutParams llp=new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f); llp.setMargins(dp(5),0,0,12);
        l30Card.setLayoutParams(llp);
        if(homeCard("last30")) weekRow.addView(l30Card);
        if(homeCard("week")&&!homeCard("last30")) wlp.setMargins(0,0,0,12);
        if(homeCard("last30")&&!homeCard("week")) llp.setMargins(0,0,0,12);
        if(homeCard("week")||homeCard("last30")) content.addView(weekRow);

        // ---- Budgets + Goals cards ----
        LinearLayout bgRow=hRow();
        LinearLayout budCard=card(); makeTappable(budCard,cCard,24);
        budCard.addView(tv("\u25a6  Budgets",15,true,cText)); addSpacer(budCard,4);
        if(budgets.isEmpty()) budCard.addView(tv("No budgets yet.\nTap to add one.",13,false,cMuted));
        else {
            int over=0;
            for(Budget bd:budgets){
                String from="weekly".equals(bd.period)?wr[0]:mf, to="weekly".equals(bd.period)?wr[1]:mt;
                double spent=0; for(Tx x:txs) if("expense".equals(x.type)&&x.categoryId==bd.categoryId&&bd.currency.equals(txCurrency(x))&&x.date.compareTo(from)>=0&&x.date.compareTo(to)<=0) spent+=x.amount;
                if(spent>bd.amount) over++;
            }
            budCard.addView(tv(budgets.size()+" active",20,true,cText));
            budCard.addView(tv(over>0?over+" over limit":"All within limits",13,true,over>0?cExpense:cIncome));
        }
        budCard.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){ screen="Budgets"; show(screen); }});
        LinearLayout.LayoutParams blp=new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f); blp.setMargins(0,0,dp(5),12);
        budCard.setLayoutParams(blp); if(homeCard("budgets")) bgRow.addView(budCard);

        LinearLayout goalCard=card(); makeTappable(goalCard,cCard,24);
        goalCard.addView(tv("\u25a3  Goals",15,true,cText)); addSpacer(goalCard,4);
        if(goals.isEmpty()) goalCard.addView(tv("No goals yet.\nTap to add one.",13,false,cMuted));
        else {
            Goal g=goals.get(0); double done=goalContributed(g);
            int pct=g.target>0?(int)Math.round(100*Math.min(1,done/g.target)):0;
            goalCard.addView(tv(g.name,15,true,cText));
            goalCard.addView(tv(moneyWhole(g.currency,done)+" of "+moneyWhole(g.currency,g.target)+" · "+pct+"%",13,false,cMuted));
            goalCard.addView(progress(g.target>0?done/g.target:0,cSaving));
        }
        goalCard.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){ screen="Goals"; show(screen); }});
        LinearLayout.LayoutParams glp=new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f); glp.setMargins(dp(5),0,0,12);
        goalCard.setLayoutParams(glp); if(homeCard("goals")) bgRow.addView(goalCard);
        if(homeCard("budgets")&&!homeCard("goals")) blp.setMargins(0,0,0,12);
        if(homeCard("goals")&&!homeCard("budgets")) glp.setMargins(0,0,0,12);
        if(homeCard("budgets")||homeCard("goals")) content.addView(bgRow);

        // ---- Templates ----
        LinearLayout tplCard=card();
        LinearLayout th=hRow();
        th.addView(tv("\u25a6  Templates",16,true,cText),
            new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f));
        Button tplManage=btn(templates.isEmpty()?"Add":"Manage",cPeach,cBrown); tplManage.setTextSize(13);
        tplManage.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){ screen="Templates"; show(screen); }});
        th.addView(tplManage); tplCard.addView(th); addSpacer(tplCard,8);
        if(templates.isEmpty()){
            tplCard.addView(tv("No templates yet. Save frequent entries for one-tap adding.",13,false,cMuted));
        } else {
            HorizontalScrollView thsv=new HorizontalScrollView(MainActivity.this);
            thsv.setHorizontalScrollBarEnabled(false);
            rememberHScroll(thsv,"Home:templates");
            thsv.setHorizontalScrollBarEnabled(false);
            LinearLayout trow=hRow();
            for(final Template tp:templates){
                Category tcat=categoryById(tp.categoryId);
                LinearLayout chip=new LinearLayout(MainActivity.this);
                chip.setOrientation(LinearLayout.VERTICAL); chip.setGravity(Gravity.CENTER);
                chip.setPadding(dp(14),dp(10),dp(14),dp(10));
                makeTappable(chip,cInput,18);
                TextView tav=categoryAvatar(tcat);
                int tsz2=Math.min(iconTileDp(),46);
                tav.setLayoutParams(lpM(dp(tsz2),dp(tsz2),0,0,0,4));
                chip.addView(tav);
                TextView tlab=tv(tp.name,12,true,cText); tlab.setGravity(Gravity.CENTER);
                tlab.setMaxLines(1); tlab.setEllipsize(android.text.TextUtils.TruncateAt.END);
                chip.addView(tlab);
                if(tp.amount>0){
                    Account tacc=accountById(tp.accountId);
                    if(tacc!=null) chip.addView(tv(moneyWhole(tacc.currency,tp.amount),11,false,cMuted));
                }
                chip.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){ showTxDialog(null,tp.type,tp.goalId,tp); }});
                chip.setOnLongClickListener(new View.OnLongClickListener(){ public boolean onLongClick(View v){ showTemplateDialog(tp); return true; }});
                LinearLayout.LayoutParams clp2=new LinearLayout.LayoutParams(dp(104),ViewGroup.LayoutParams.WRAP_CONTENT);
                clp2.setMargins(0,0,dp(8),0); chip.setLayoutParams(clp2);
                trow.addView(chip);
            }
            thsv.addView(trow); tplCard.addView(thsv);
        }
        if(homeCard("templates")) content.addView(tplCard);

        // ---- People & Places ----
        LinearLayout ppRow2=hRow();
        LinearLayout peopleCard=card(); makeTappable(peopleCard,cCard,24);
        peopleCard.addView(tv("\u263a  People",15,true,cText)); addSpacer(peopleCard,4);
        Map<String,Double> byPerson=new HashMap<String,Double>();
        Map<String,Double> byPlace=new HashMap<String,Double>();
        for(Tx x:txs){
            if(x.date.compareTo(mf)<0||x.date.compareTo(mt)>0) continue;
            if(!cur.equals(txCurrency(x))) continue;
            if(x.person!=null&&x.person.length()>0&&("expense".equals(x.type)||"income".equals(x.type))){
                double v=("income".equals(x.type)?x.amount:-x.amount);
                byPerson.put(x.person,(byPerson.containsKey(x.person)?byPerson.get(x.person).doubleValue():0)+v);
            }
            if(x.place!=null&&x.place.length()>0&&"expense".equals(x.type))
                byPlace.put(x.place,(byPlace.containsKey(x.place)?byPlace.get(x.place).doubleValue():0)+x.amount);
        }
        if(byPerson.isEmpty()) peopleCard.addView(tv("No people this month.\nTag entries with a person.",13,false,cMuted));
        else {
            ArrayList<Map.Entry<String,Double>> pe=new ArrayList<Map.Entry<String,Double>>(byPerson.entrySet());
            Collections.sort(pe,new Comparator<Map.Entry<String,Double>>(){
                public int compare(Map.Entry<String,Double> a,Map.Entry<String,Double> b){
                    return Double.compare(Math.abs(b.getValue()),Math.abs(a.getValue())); }});
            for(int i=0;i<Math.min(3,pe.size());i++){
                LinearLayout r=hRow();
                r.addView(tv(pe.get(i).getKey(),13,false,cText),
                    new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f));
                double v=pe.get(i).getValue().doubleValue();
                r.addView(tv((v>=0?"+":"\u2212")+moneyWhole(cur,Math.abs(v)),13,true,v>=0?cIncome:cExpense));
                peopleCard.addView(r);
            }
            peopleCard.addView(tv("Net in/out per person",11,false,cMuted));
        }
        peopleCard.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){ screen="Search"; show(screen); }});
        LinearLayout.LayoutParams ppl=new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f);
        ppl.setMargins(0,0,dp(5),12); peopleCard.setLayoutParams(ppl);
        if(homeCard("people")) ppRow2.addView(peopleCard);

        LinearLayout placesCard=card(); makeTappable(placesCard,cCard,24);
        placesCard.addView(tv("\u2316  Places",15,true,cText)); addSpacer(placesCard,4);
        if(byPlace.isEmpty()) placesCard.addView(tv("No places this month.\nTag entries with a place.",13,false,cMuted));
        else {
            ArrayList<Map.Entry<String,Double>> pl=new ArrayList<Map.Entry<String,Double>>(byPlace.entrySet());
            Collections.sort(pl,new Comparator<Map.Entry<String,Double>>(){
                public int compare(Map.Entry<String,Double> a,Map.Entry<String,Double> b){
                    return Double.compare(b.getValue(),a.getValue()); }});
            for(int i=0;i<Math.min(3,pl.size());i++){
                LinearLayout r=hRow();
                r.addView(tv(pl.get(i).getKey(),13,false,cText),
                    new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f));
                r.addView(tv(moneyWhole(cur,pl.get(i).getValue().doubleValue()),13,true,cText));
                placesCard.addView(r);
            }
            placesCard.addView(tv("Spending by place",11,false,cMuted));
        }
        placesCard.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){ screen="Search"; show(screen); }});
        LinearLayout.LayoutParams ppr=new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f);
        ppr.setMargins(dp(5),0,0,12); placesCard.setLayoutParams(ppr);
        if(homeCard("places")) ppRow2.addView(placesCard);
        if(homeCard("people")&&!homeCard("places")) ppl.setMargins(0,0,0,12);
        if(homeCard("places")&&!homeCard("people")) ppr.setMargins(0,0,0,12);
        if(homeCard("people")||homeCard("places")) content.addView(ppRow2);

        // ---- Loans ----
        LinearLayout loanCard=card(); makeTappable(loanCard,cCard,24);
        LinearLayout lh2=hRow();
        lh2.addView(tv("\u21c4  Loans",16,true,cText),
            new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f));
        Button loanBtn=btn(loans.isEmpty()?"Add loan":"Manage",cPeach,cBrown); loanBtn.setTextSize(13);
        loanBtn.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){ screen="Loans"; show(screen); }});
        lh2.addView(loanBtn); loanCard.addView(lh2); addSpacer(loanCard,6);
        if(loans.isEmpty()){
            loanCard.addView(tv("No loans yet. Track money lent or borrowed with repayments.",13,false,cMuted));
        } else {
            double lentOut=0,borrowedOut=0; int open=0;
            for(Loan ln:loans){
                double o=Logic.loanOutstanding(ln.amount,ln.repaid);
                if(o>0){ open++;
                    if(cur.equals(ln.currency)){
                        if("lent".equals(ln.direction)) lentOut+=o; else borrowedOut+=o;
                    }
                }
            }
            loanCard.addView(tv(open==0?"All settled. Well done!"
                :open+" open \u00b7 owed to you "+moneyWhole(cur,lentOut)
                 +" \u00b7 you owe "+moneyWhole(cur,borrowedOut),14,false,cMuted));
        }
        loanCard.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){ screen="Loans"; show(screen); }});
        if(homeCard("loans")) content.addView(loanCard);

        // ---- Spending habits ----
        LinearLayout hab=card();
        hab.addView(tv("\u25a6  Spending habits",16,true,cText)); addSpacer(hab,8);
        LinearLayout habRow=hRow();
        double savingsRate=inM>0?Math.max(0,Math.min(1,kept/inM)):0;
        double adherence=1;
        if(!budgets.isEmpty()){
            int ok=0;
            for(Budget bd:budgets){
                String from="weekly".equals(bd.period)?wr[0]:mf, to="weekly".equals(bd.period)?wr[1]:mt;
                double spent=0; for(Tx x:txs) if("expense".equals(x.type)&&x.categoryId==bd.categoryId&&bd.currency.equals(txCurrency(x))&&x.date.compareTo(from)>=0&&x.date.compareTo(to)<=0) spent+=x.amount;
                if(spent<=bd.amount) ok++;
            }
            adherence=(double)ok/budgets.size();
        }
        int score=inM>0?(int)Math.round(100*(0.7*Math.min(1,savingsRate/0.6)+0.3*adherence))
                       :(int)Math.round(100*adherence*0.5);
        habRow.addView(new RingView(score/100f,0xFFD97706));
        LinearLayout habMid=new LinearLayout(this); habMid.setOrientation(LinearLayout.VERTICAL);
        habMid.setPadding(dp(14),0,0,0);
        LinearLayout scoreRow=hRow();
        scoreRow.addView(tv(String.valueOf(score),30,true,cText));
        scoreRow.addView(tv("  of 100",15,false,cMuted));
        habMid.addView(scoreRow);
        // days under average this month
        int dayOfMonth=Calendar.getInstance().get(Calendar.DAY_OF_MONTH);
        double avgDaily=dayOfMonth>0?outM/dayOfMonth:0; int under=0;
        if(mk.equals(curMonthKey())){
            for(int d=1;d<=dayOfMonth;d++){
                String ds=mk+"-"+String.format(Locale.US,"%02d",d);
                if(total("expense",cur,ds,ds)<avgDaily) under++;
            }
            habMid.addView(tv(under+" days under average",13,false,cMuted));
        }
        habMid.addView(tv("Based on how much you keep and budget limits.",12,false,cMuted));
        habRow.addView(habMid,new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f));
        hab.addView(habRow);
        // top category movers vs last month
        ArrayList<Map.Entry<String,Double>> curCats=catSpending(cur,mf,mt);
        ArrayList<Map.Entry<String,Double>> prevCats=catSpending(cur,pr[0],pr[1]);
        Map<String,Double> prevMap=new HashMap<String,Double>();
        for(Map.Entry<String,Double> e:prevCats) prevMap.put(e.getKey(),e.getValue());
        ArrayList<Map.Entry<String,Double>> movers=new ArrayList<Map.Entry<String,Double>>();
        for(Map.Entry<String,Double> e:curCats){
            double prev=prevMap.containsKey(e.getKey())?prevMap.get(e.getKey()).doubleValue():0;
            movers.add(new java.util.AbstractMap.SimpleEntry<String,Double>(e.getKey(),
                Double.valueOf(e.getValue().doubleValue()-prev)));
        }
        Collections.sort(movers,new Comparator<Map.Entry<String,Double>>(){
            public int compare(Map.Entry<String,Double> a,Map.Entry<String,Double> b){
                return Double.compare(Math.abs(b.getValue()),Math.abs(a.getValue())); }});
        int shownMovers=0;
        for(Map.Entry<String,Double> e:movers){
            if(Math.abs(e.getValue().doubleValue())<1||shownMovers>=3) continue;
            addSpacer(hab,6);
            LinearLayout r=hRow();
            r.addView(tv(catEmoji(categoryByName(e.getKey()))+" "+e.getKey(),13,false,cText),
                new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f));
            double d=e.getValue().doubleValue();
            r.addView(tv((d>0?"\u2197 ":"\u2198 ")+moneyWhole(cur,Math.abs(d))+" vs last month",
                13,true,d>0?cExpense:cIncome));
            r.setPadding(dp(6),dp(6),dp(6),dp(6));
            makeTappable(r,Color.TRANSPARENT,12);
            final Category moverCat=categoryByName(e.getKey());
            r.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){
                openCategoryDetail(moverCat); }});
            hab.addView(r); shownMovers++;
        }
        if(homeCard("habits")) content.addView(hab);

        // ---- Recent transactions ----
        LinearLayout rh=hRow(); rh.setPadding(dp(2),dp(6),0,dp(8));
        rh.addView(tv("Recent transactions",18,true,cBrown),new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f));
        Button seeAll=btn("See all",cPeach,cBrown); seeAll.setTextSize(13); seeAll.setPadding(dp(14),dp(6),dp(14),dp(6));
        seeAll.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){ screen="Search"; show(screen); }});
        rh.addView(seeAll);
        content.addView(rh);
        ArrayList<Tx> sorted=sortedTxs();
        if(sorted.isEmpty()){
            LinearLayout c=card();
            c.addView(tv("No entries yet. Tap + to add today's first income, expense or saving.",14,false,cMuted));
            content.addView(c);
        }
        for(int i=0;i<Math.min(6,sorted.size());i++){
            LinearLayout wrap=new LinearLayout(this); wrap.setOrientation(LinearLayout.VERTICAL);
            wrap.setPadding(dp(14),dp(6),dp(14),dp(6)); wrap.setElevation(dp(1));
            makeTappable(wrap,cCard,20);
            wrap.setLayoutParams(lpM(ViewGroup.LayoutParams.MATCH_PARENT,ViewGroup.LayoutParams.WRAP_CONTENT,0,0,0,8));
            wrap.addView(txRow(sorted.get(i)));
            content.addView(wrap);
        }
        content.addView(tv("Balance = opening + income \u2212 expenses \u2212 savings set aside \u00b1 transfers. Transfers don\u2019t count as income or spending.",12,false,cMuted));
    }
    void pickMonth(final String current,final boolean forHome){
        final ArrayList<String> keys=new ArrayList<String>();
        ArrayList<String> labels=new ArrayList<String>();
        for(int i=0;i<12;i++){ String k=monthKeyAdd(curMonthKey(),-i); keys.add(k); labels.add(monthLabel(k,true)); }
        builder().setTitle("Choose month")
            .setItems(labels.toArray(new String[0]),new DialogInterface.OnClickListener(){
                public void onClick(DialogInterface d,int w){
                    if(forHome) homeMonth=keys.get(w); else reportMonth=keys.get(w);
                    show(screen);
                }}).show();
    }

    ArrayList<Tx> sortedTxs(){
        if(sortedCache!=null) return sortedCache;
        ArrayList<Tx> s=new ArrayList<Tx>(txs);
        Collections.sort(s,new Comparator<Tx>(){ public int compare(Tx a,Tx b){
            int c=b.date.compareTo(a.date); if(c!=0) return c;
            c=Logic.timeSortKey(b.time).compareTo(Logic.timeSortKey(a.time)); if(c!=0) return c;
            return a.id<b.id?1:-1; } });
        sortedCache=s;
        return s;
    }

    View txRow(final Tx t){
        Category cat=categoryById(t.categoryId); Account acc=accountById(t.accountId);
        boolean isTransfer="transfer".equals(t.type);
        LinearLayout r=hRow(); r.setPadding(0,dp(prefRowCompact?3:7),0,dp(prefRowCompact?3:7));
        if(isTransfer){
            int tsz=iconTileDp();
            TextView tile=tv("\u21c4","small".equals(prefIconSize)?15:("large".equals(prefIconSize)?21:18),
                true,dark?0xFF7FD1C0:0xFF0B7285);
            tile.setGravity(Gravity.CENTER);
            tile.setBackground(roundBg(dark?0xFF173A36:0xFFD3F2EC,iconTileRadius(tsz)));
            tile.setLayoutParams(lpM(dp(tsz),dp(tsz),0,0,12,0));
            r.addView(tile);
        } else r.addView(cat!=null?categoryAvatar(cat):emojiTile(Logic.defaultCategoryEmoji(t.type,t.type),t.type,catColor(cat)));
        LinearLayout mid=new LinearLayout(this); mid.setOrientation(LinearLayout.VERTICAL);
        String title=t.note!=null&&t.note.length()>0?t.note:(cat==null?t.type:cat.name);
        TextView titleV=tv(title,prefRowCompact?14:16,true,cText); titleV.setMaxLines(1);
        titleV.setEllipsize(android.text.TextUtils.TruncateAt.END);
        mid.addView(titleV);
        String dateShort=shortDate(t.date);
        String timeShort=Logic.formatTime12(t.time);
        ArrayList<String> parts=new ArrayList<String>();
        if(prefRowTime&&timeShort.length()>0) parts.add(timeShort);
        parts.add(dateShort);
        if(isTransfer){
            Account from=accountById(t.fromAccountId), to=accountById(t.toAccountId);
            if(prefRowAccount){
                if(t.fromAccountId!=0&&t.toAccountId!=0)
                    parts.add("Transfer \u00b7 "+(from==null?"?":from.name)+" \u2192 "+(to==null?"?":to.name));
                else if(t.toAccountId!=0) parts.add("Transfer in \u00b7 "+(to==null?"":to.name));
                else parts.add("Transfer out \u00b7 "+(from==null?"":from.name));
            } else parts.add("Transfer");
            if(prefRowCategory&&cat!=null&&t.note!=null&&t.note.length()>0) parts.add(cat.name);
        } else {
            if(prefRowAccount&&acc!=null) parts.add(acc.name);
            if(prefRowCategory&&t.note!=null&&t.note.length()>0&&cat!=null) parts.add(cat.name);
        }
        if(prefRowDescription&&t.description!=null&&t.description.length()>0) parts.add(t.description);
        if(prefRowPersonPlace){
            if(t.person!=null&&t.person.length()>0) parts.add(t.person);
            if(t.place!=null&&t.place.length()>0) parts.add(t.place);
        }
        StringBuilder subB=new StringBuilder();
        for(String part:parts){ if(subB.length()>0) subB.append(" \u00b7 "); subB.append(part); }
        String sub=subB.toString();
        TextView subV=tv(sub,prefRowCompact?12:13,false,cMuted); subV.setMaxLines(1);
        subV.setEllipsize(android.text.TextUtils.TruncateAt.END);
        mid.addView(subV);
        r.addView(mid,new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f));
        if(t.receipt!=null&&t.receipt.length()>0){
            TextView clip=tv("\uD83D\uDCCE",16,false,cMuted);
            clip.setGravity(Gravity.CENTER);
            clip.setLayoutParams(lpM(dp(36),dp(40),0,0,2,0));
            clip.setContentDescription("View receipt");
            clip.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){ showReceiptViewer(t); }});
            r.addView(clip);
        }
        int col=isTransfer?0xFF0B7285:("income".equals(t.type)?cIncome:("saving".equals(t.type)?cSaving:cExpense));
        String sign="income".equals(t.type)?"+ "
            :(isTransfer&&t.fromAccountId==0&&t.toAccountId!=0?"+ "
            :(isTransfer&&t.toAccountId==0&&t.fromAccountId!=0?"\u2212 ":""));
        r.addView(tv(sign+money(txCurrency(t),t.amount),prefRowCompact?14:16,true,col));
        return swipeWrapRow(r,t);
    }
    // Wrap a transaction row with swipe actions: swipe LEFT reveals Edit
    // (button on the right), swipe RIGHT reveals Delete (button on the left).
    // Tap opens the Edit/Delete action sheet; long-press does the same.
    View swipeWrapRow(final LinearLayout row,final Tx t){
        final int reveal=dp(92);
        FrameLayout root=new FrameLayout(this);
        root.setLayoutParams(lpM(ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,0,0,0,4));
        // One rounded outline clips foreground, action layer and pressed
        // states together so corners stay fully curved, never displaced.
        final int rowRadius=dp(18);
        root.setBackground(roundBg(cCard,18));
        root.setClipToOutline(true);
        root.setOutlineProvider(new ViewOutlineProvider(){
            public void getOutline(View v,Outline o){
                o.setRoundRect(0,0,v.getWidth(),v.getHeight(),rowRadius);
            }});
        root.setElevation(dp(1));
        // action layer behind the row
        LinearLayout actions=hRow();
        Button delBtn=btn("\uD83D\uDDD1\nDelete",cExpense,Color.WHITE);
        delBtn.setTextSize(13); delBtn.setTypeface(Typeface.DEFAULT_BOLD);
        delBtn.setBackground(roundBg(cExpense,18));
        delBtn.setContentDescription("Delete entry");
        actions.addView(delBtn,new LinearLayout.LayoutParams(reveal,
            ViewGroup.LayoutParams.MATCH_PARENT));
        actions.addView(new View(this),
            new LinearLayout.LayoutParams(0,1,1f));
        Button editBtn=btn("\u270E\nEdit",0xFF0B7285,Color.WHITE);
        editBtn.setTextSize(13); editBtn.setTypeface(Typeface.DEFAULT_BOLD);
        editBtn.setBackground(roundBg(0xFF0B7285,18));
        editBtn.setContentDescription("Edit entry");
        actions.addView(editBtn,new LinearLayout.LayoutParams(reveal,
            ViewGroup.LayoutParams.MATCH_PARENT));
        root.addView(actions,new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,ViewGroup.LayoutParams.MATCH_PARENT));
        // foreground row (opaque so actions stay hidden until swiped)
        GradientDrawable rowBg=roundBg(cCard,18); rowBg.setStroke(dp(1),cBorder);
        row.setBackground(rowBg);
        row.setClipToOutline(true);
        row.setOutlineProvider(new ViewOutlineProvider(){
            public void getOutline(View v,Outline o){
                o.setRoundRect(0,0,v.getWidth(),v.getHeight(),rowRadius);
            }});
        row.setPadding(dp(10),dp(prefRowCompact?5:9),dp(10),dp(prefRowCompact?5:9));
        root.addView(row,new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,ViewGroup.LayoutParams.WRAP_CONTENT));
        delBtn.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){
            closeOpenSwipe(null); confirmDeleteTx(t); }});
        editBtn.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){
            closeOpenSwipe(null); showTxDialog(t,t.type,t.goalId); }});
        final int slop=ViewConfiguration.get(this).getScaledTouchSlop();
        final float[] downX={0},downY={0},startTx={0};
        final boolean[] dragging={false},longFired={false};
        final long[] downAt={0};
        final Runnable longPress=new Runnable(){ public void run(){
            if(!dragging[0]){ longFired[0]=true; closeOpenSwipe(null);
                showTxActionSheet(t); } }};
        row.setOnTouchListener(new View.OnTouchListener(){
            public boolean onTouch(View v,MotionEvent e){
                switch(e.getActionMasked()){
                    case MotionEvent.ACTION_DOWN:
                        downX[0]=e.getRawX(); downY[0]=e.getRawY();
                        startTx[0]=row.getTranslationX();
                        dragging[0]=false; longFired[0]=false;
                        downAt[0]=System.currentTimeMillis();
                        if(openSwipeFg!=null&&openSwipeFg!=row) closeOpenSwipe(row);
                        row.postDelayed(longPress,480);
                        return true;
                    case MotionEvent.ACTION_MOVE: {
                        float dx=e.getRawX()-downX[0], dy=e.getRawY()-downY[0];
                        if(!dragging[0]&&Math.abs(dx)>slop
                                &&Math.abs(dx)>Math.abs(dy)*1.2f){
                            dragging[0]=true;
                            row.removeCallbacks(longPress);
                            ViewParent par=row.getParent();
                            if(par!=null) par.requestDisallowInterceptTouchEvent(true);
                        }
                        if(dragging[0]){
                            float tx=Math.max(-reveal,Math.min(reveal,startTx[0]+dx));
                            row.setTranslationX(tx);
                        }
                        return true;
                    }
                    case MotionEvent.ACTION_UP:
                    case MotionEvent.ACTION_CANCEL: {
                        row.removeCallbacks(longPress);
                        ViewParent par=row.getParent();
                        if(par!=null) par.requestDisallowInterceptTouchEvent(false);
                        if(longFired[0]) return true;
                        if(dragging[0]&&e.getActionMasked()==MotionEvent.ACTION_UP){
                            float target=Logic.swipeSnapTarget(row.getTranslationX(),reveal);
                            row.animate().translationX(target).setDuration(280)
                                .setInterpolator(new DecelerateInterpolator()).start();
                            openSwipeFg=target!=0?row:null;
                        } else if(dragging[0]){
                            row.animate().translationX(0f).setDuration(260)
                                .setInterpolator(new DecelerateInterpolator()).start();
                            if(openSwipeFg==row) openSwipeFg=null;
                        } else if(e.getActionMasked()==MotionEvent.ACTION_UP
                                &&System.currentTimeMillis()-downAt[0]<600){
                            if(startTx[0]!=0){
                                // tap while open just closes the row
                                row.animate().translationX(0f).setDuration(260)
                                    .setInterpolator(new DecelerateInterpolator()).start();
                                if(openSwipeFg==row) openSwipeFg=null;
                            } else showTxActionSheet(t);
                        }
                        dragging[0]=false;
                        return true;
                    }
                }
                return false;
            }});
        row.setContentDescription("Transaction. Tap for actions, swipe left to edit, swipe right to delete.");
        return root;
    }
    void duplicateTx(Tx t){
        Tx n=new Tx();
        n.id=nextId++; n.type=t.type; n.amount=t.amount;
        n.categoryId=t.categoryId; n.accountId=t.accountId;
        n.fromAccountId=t.fromAccountId; n.toAccountId=t.toAccountId;
        n.date=today(); n.time=nowTime(); n.note=t.note;
        n.description=t.description; n.person=t.person; n.place=t.place;
        n.goalId=t.goalId; n.receipt=""; // receipt file stays with the original
        txs.add(n); save(); show(screen);
        toast("Duplicated for today");
    }
    // Bottom action sheet for a transaction: summary + Edit/Delete/etc.
    void showTxActionSheet(final Tx t){
        Category cat=categoryById(t.categoryId);
        Account acc=accountById(t.accountId);
        final Dialog dialog=new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout sheet=new LinearLayout(this); sheet.setOrientation(LinearLayout.VERTICAL);
        sheet.setPadding(dp(20),dp(12),dp(20),dp(24));
        GradientDrawable bg=new GradientDrawable(); bg.setColor(cBg);
        bg.setCornerRadii(new float[]{dp(28),dp(28),dp(28),dp(28),0,0,0,0});
        sheet.setBackground(bg);
        View grab=new View(this);
        grab.setBackground(roundBg(cBorder,3));
        LinearLayout.LayoutParams glp=new LinearLayout.LayoutParams(dp(44),dp(5));
        glp.gravity=Gravity.CENTER_HORIZONTAL; glp.setMargins(0,0,0,dp(14));
        grab.setLayoutParams(glp); sheet.addView(grab);
        LinearLayout head=hRow();
        head.addView(cat!=null?categoryAvatar(cat)
            :emojiTile(Logic.defaultCategoryEmoji(t.type,t.type),t.type,catColor(cat)));
        LinearLayout mid=new LinearLayout(this); mid.setOrientation(LinearLayout.VERTICAL);
        String title=t.note!=null&&t.note.length()>0?t.note:(cat==null?t.type:cat.name);
        TextView titleV=tv(title,18,true,cText); titleV.setMaxLines(1);
        titleV.setEllipsize(android.text.TextUtils.TruncateAt.END);
        mid.addView(titleV);
        StringBuilder sub=new StringBuilder(prettyDate(t.date));
        String t12=Logic.formatTime12(t.time);
        if(t12.length()>0) sub.append(" \u00b7 ").append(t12);
        if(acc!=null) sub.append(" \u00b7 ").append(acc.name);
        if(cat!=null) sub.append(" \u00b7 ").append(cat.name);
        mid.addView(tv(sub.toString(),13,false,cMuted));
        head.addView(mid,new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f));
        int col="transfer".equals(t.type)?0xFF0B7285
            :("income".equals(t.type)?cIncome:("saving".equals(t.type)?cSaving:cExpense));
        head.addView(tv(money(txCurrency(t),t.amount),18,true,col));
        sheet.addView(head); addSpacer(sheet,16);
        final Runnable dismiss=new Runnable(){ public void run(){ dialog.dismiss(); }};
        addSheetAction(sheet,"\u270E  Edit",cAccent,cOnAccent,new Runnable(){
            public void run(){ dismiss.run(); showTxDialog(t,t.type,t.goalId); }});
        addSheetAction(sheet,"\u29C9  Duplicate",cInput,cText,new Runnable(){
            public void run(){ dismiss.run(); duplicateTx(t); }});
        if(t.receipt!=null&&t.receipt.length()>0)
            addSheetAction(sheet,"\uD83D\uDCCE  View receipt",cInput,cText,new Runnable(){
                public void run(){ dismiss.run(); showReceiptViewer(t); }});
        addSheetAction(sheet,"\uD83D\uDDD1  Delete",dark?0xFF3A2222:0xFFFBE3E0,cExpense,
            new Runnable(){ public void run(){ dismiss.run(); confirmDeleteTx(t); }});
        addSheetAction(sheet,"Cancel",Color.TRANSPARENT,cMuted,dismiss);
        dialog.setContentView(sheet);
        Window w=dialog.getWindow();
        if(w!=null){
            w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            w.setLayout(ViewGroup.LayoutParams.MATCH_PARENT,ViewGroup.LayoutParams.WRAP_CONTENT);
            w.setGravity(Gravity.BOTTOM);
            w.setDimAmount(0.45f);
            w.setWindowAnimations(R.style.SheetAnimation);
        }
        dialog.show();
    }
    void addSheetAction(LinearLayout sheet,String label,int bg,int fg,final Runnable action){
        Button b=btn(label,bg,fg);
        b.setTextSize(16); b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setPadding(dp(16),dp(15),dp(16),dp(15));
        b.setBackground(rippleBg(bg,18));
        b.setLayoutParams(lpM(ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,0,0,0,10));
        b.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){
            action.run(); }});
        sheet.addView(b);
    }
    void confirmDeleteTx(final Tx t){
        String nm=t.note!=null&&t.note.length()>0?t.note:t.type;
        builder().setTitle("Delete entry?")
            .setMessage("\u2018"+nm+"\u2019 \u00b7 "+money(txCurrency(t),t.amount)
                +"\n\nThis entry will be removed permanently.")
            .setNegativeButton("Cancel",null)
            .setPositiveButton("Delete",new DialogInterface.OnClickListener(){ public void onClick(DialogInterface d,int w){ deleteReceiptFile(t.receipt); txs.remove(t); save(); show(screen); toast("Deleted");} })
            .show();
    }



    // ---------- v2.9 account / category detail screens ----------
    void openAccountDetail(Account acc){
        if(acc==null) return;
        pushFrame();
        detailAccountId=acc.id; detailAccountTxLimit=60; accountCatDonut=false;
        navDirection=1;
        show("AccountDetail");
    }
    void openCategoryDetail(Category cat){
        if(cat==null) return;
        pushFrame();
        detailCategoryId=cat.id; detailCategoryTxLimit=60;
        navDirection=1;
        show("CategoryDetail");
    }
    LinearLayout detailHeader(String title){
        LinearLayout h=hRow(); h.setPadding(0,dp(4),0,dp(14));
        Button back=btn("\u2190",Color.TRANSPARENT,cText);
        back.setTextSize(24); back.setPadding(dp(4),dp(2),dp(14),dp(2));
        back.setContentDescription("Back");
        back.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){
            handleBack(); }});
        h.addView(back);
        TextView t=tv(title,26,true,cText); t.setMaxLines(1);
        t.setEllipsize(android.text.TextUtils.TruncateAt.END);
        h.addView(t,new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f));
        return h;
    }
    // Day-grouped transaction list with show-more paging (tap/swipe rows).
    void addGroupedTxList(LinearLayout parent,ArrayList<Tx> list,int limit,
                          final Runnable showMore){
        if(list.isEmpty()){
            LinearLayout c=card();
            c.addView(tv("No transactions yet.",14,false,cMuted));
            parent.addView(c); return;
        }
        String lastDate=null; LinearLayout dayCard=null; int shown=0;
        for(Tx t:list){
            if(shown>=limit) break;
            if(!t.date.equals(lastDate)){
                lastDate=t.date; dayCard=card();
                dayCard.addView(tv(prettyDate(t.date),14,true,cAccent));
                parent.addView(dayCard);
            }
            dayCard.addView(txRow(t)); shown++;
        }
        if(list.size()>shown){
            Button more=btn("Show more ("+(list.size()-shown)+" remaining)",cPeach,cBrown);
            more.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){
                showMore.run(); }});
            parent.addView(more); addSpacer(parent,8);
        }
    }
    void showAccountDetail(){
        final Account acc=accountByIdExact(detailAccountId);
        if(acc==null){ show("Accounts"); return; }
        content.addView(detailHeader(profileName));
        int idx=Math.max(0,accounts.indexOf(acc));
        int[] cardCols={0xFF63E6BE,0xFFD0BFFF,0xFFFFD8A8,0xFFA5D8FF,0xFFFFC9C9,0xFFB2F2BB};
        int[] inkCols={0xFF06402E,0xFF2B1A5E,0xFF5C3310,0xFF0B3556,0xFF5E1A1A,0xFF14532D};
        int bg=dark?mixColor(cardCols[idx%cardCols.length],0xFF1D1410,0.55f)
                   :cardCols[idx%cardCols.length];
        int ink=dark?0xFFF7E8DC:inkCols[idx%inkCols.length];
        // ---- balance card with month trend ----
        LinearLayout c=new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL);
        c.setPadding(dp(20),dp(18),dp(20),dp(16)); c.setElevation(dp(3));
        c.setBackground(roundBg(bg,28));
        c.setLayoutParams(lpM(ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,0,0,0,14));
        LinearLayout top=hRow();
        LinearLayout mid=new LinearLayout(this); mid.setOrientation(LinearLayout.VERTICAL);
        mid.addView(tv(accEmoji(acc)+"  "+acc.name,24,true,ink));
        mid.addView(tv(profileName+" \u00b7 "+acc.currency,14,false,ink));
        top.addView(mid,new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f));
        TextView balV=tv(money(acc.currency,accountBalance(acc)),26,true,ink);
        balV.setMaxLines(1);
        balV.setAutoSizeTextTypeUniformWithConfiguration(16,26,2,
            android.util.TypedValue.COMPLEX_UNIT_SP);
        top.addView(balV);
        c.addView(top); addSpacer(c,10);
        String mk=curMonthKey(); String[] mr=monthRangeOf(mk);
        Calendar now=Calendar.getInstance();
        int todayDay=now.get(Calendar.DAY_OF_MONTH);
        int daysInMonth=now.getActualMaximum(Calendar.DAY_OF_MONTH);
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
        for(Tx x:txs) if(x.accountId==acc.id&&x.date.compareTo(mr[0])>=0
                &&x.date.compareTo(mr[1])<=0){
            if("income".equals(x.type)) inM+=x.amount;
            else if("expense".equals(x.type)||"saving".equals(x.type)) outM+=x.amount;
        }
        LinearLayout io=hRow();
        io.addView(tv("\u2197 "+money(acc.currency,inM),15,true,ink),
            new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f));
        TextView outV=tv("\u2198 "+money(acc.currency,outM),15,true,ink);
        outV.setGravity(Gravity.END); io.addView(outV);
        c.addView(io);
        c.addView(tv(monthLabel(mk,true)+" \u00b7 balance trend",11,false,ink));
        content.addView(c);
        // ---- actions ----
        LinearLayout actRow=hRow();
        Button editB=btn("\u270E Edit",cInput,cText);
        editB.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){
            showAccountDialog(acc); }});
        Button adjB=btn("\u2696 Adjust",cInput,cText);
        adjB.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){
            showAdjustBalanceDialog(acc); }});
        Button delB=btn("\uD83D\uDDD1 Delete",dark?0xFF3A2222:0xFFFBE3E0,cExpense);
        delB.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){
            showDeleteAccountDialog(acc); }});
        Button[] actBtns={editB,adjB,delB};
        for(int i=0;i<actBtns.length;i++){
            actBtns[i].setTextSize(13);
            actBtns[i].setPadding(dp(6),dp(11),dp(6),dp(11));
            LinearLayout.LayoutParams alp=new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT,1f);
            alp.setMargins(i==0?0:dp(4),0,i==2?0:dp(4),12);
            actRow.addView(actBtns[i],alp);
        }
        content.addView(actRow);
        // ---- all-time income / expense ----
        double totIn=0,totOut=0,totSav=0;
        for(Tx x:txs) if(x.accountId==acc.id){
            if("income".equals(x.type)) totIn+=x.amount;
            else if("expense".equals(x.type)) totOut+=x.amount;
            else if("saving".equals(x.type)) totSav+=x.amount;
        }
        LinearLayout ioRow=hRow();
        LinearLayout inCard=card();
        inCard.addView(tv("\u2197 Income",15,true,cText)); addSpacer(inCard,4);
        inCard.addView(tv(money(acc.currency,totIn),21,true,cIncome));
        inCard.addView(tv("All time",12,false,cMuted));
        LinearLayout.LayoutParams ilp=new LinearLayout.LayoutParams(0,
            ViewGroup.LayoutParams.WRAP_CONTENT,1f);
        ilp.setMargins(0,0,dp(5),12); inCard.setLayoutParams(ilp);
        ioRow.addView(inCard);
        LinearLayout outCard=card();
        outCard.addView(tv("\u2198 Expense",15,true,cText)); addSpacer(outCard,4);
        outCard.addView(tv(money(acc.currency,totOut),21,true,cExpense));
        outCard.addView(tv(totSav>0?"All time \u00b7 saved "+money(acc.currency,totSav)
            :"All time",12,false,cMuted));
        LinearLayout.LayoutParams olp=new LinearLayout.LayoutParams(0,
            ViewGroup.LayoutParams.WRAP_CONTENT,1f);
        olp.setMargins(dp(5),0,0,12); outCard.setLayoutParams(olp);
        ioRow.addView(outCard);
        content.addView(ioRow);
        content.addView(tv("Transfers change the balance only \u2014 they are not counted as income or expense.",
            12,false,cMuted));
        addSpacer(content,12);
        // ---- categories (expenses in this account, all time) ----
        Map<Long,Double> byCat=new HashMap<Long,Double>();
        double catTotal=0;
        for(Tx x:txs) if(x.accountId==acc.id&&"expense".equals(x.type)){
            byCat.put(Long.valueOf(x.categoryId),
                Double.valueOf((byCat.containsKey(Long.valueOf(x.categoryId))
                    ?byCat.get(Long.valueOf(x.categoryId)).doubleValue():0)+x.amount));
            catTotal+=x.amount;
        }
        ArrayList<Map.Entry<Long,Double>> catList=
            new ArrayList<Map.Entry<Long,Double>>(byCat.entrySet());
        Collections.sort(catList,new Comparator<Map.Entry<Long,Double>>(){
            public int compare(Map.Entry<Long,Double> a,Map.Entry<Long,Double> b){
                return Double.compare(b.getValue(),a.getValue()); }});
        LinearLayout catCard=card();
        LinearLayout ch=hRow();
        ch.addView(tv("Categories",17,true,cText),
            new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f));
        Button toggle=btn(accountCatDonut?"\u25a6 Bar":"\u25d0 Donut",cPeach,cBrown);
        toggle.setTextSize(12); toggle.setPadding(dp(12),dp(6),dp(12),dp(6));
        toggle.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){
            accountCatDonut=!accountCatDonut; show(screen); }});
        ch.addView(toggle);
        catCard.addView(ch);
        catCard.addView(tv(money(acc.currency,catTotal),26,true,cText));
        catCard.addView(tv("Expenses by category \u00b7 all time",12,false,cMuted));
        addSpacer(catCard,10);
        if(catList.isEmpty()){
            catCard.addView(tv("No expenses in this account yet.",14,false,cMuted));
        } else {
            ArrayList<Double> vals=new ArrayList<Double>();
            ArrayList<Integer> cols=new ArrayList<Integer>();
            double otherSum=0;
            for(int i=0;i<catList.size();i++){
                Category cc=categoryById(catList.get(i).getKey().longValue());
                if(i<7){ vals.add(catList.get(i).getValue());
                    cols.add(Integer.valueOf(catColor(cc))); }
                else otherSum+=catList.get(i).getValue().doubleValue();
            }
            if(otherSum>0){ vals.add(Double.valueOf(otherSum));
                cols.add(Integer.valueOf(0xFFADB5BD)); }
            if(accountCatDonut){
                LinearLayout dr=hRow(); dr.setGravity(Gravity.CENTER);
                dr.addView(new DonutView(vals,cols),
                    new LinearLayout.LayoutParams(dp(150),dp(150)));
                catCard.addView(dr);
            } else {
                catCard.addView(new SegmentedBarView(vals,cols),
                    new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,dp(56)));
            }
            addSpacer(catCard,10);
            for(Map.Entry<Long,Double> e:catList){
                final Category cc=categoryById(e.getKey().longValue());
                LinearLayout r=hRow(); r.setPadding(dp(6),dp(8),dp(6),dp(8));
                makeTappable(r,Color.TRANSPARENT,12);
                r.addView(tv("\u25cf",12,false,catColor(cc)));
                r.addView(tv("  "+catEmoji(cc)+" "+(cc==null?"Other":cc.name),14,false,cText),
                    new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f));
                r.addView(tv(money(acc.currency,e.getValue().doubleValue()),14,true,cText));
                TextView pct=tv("  "+String.format(Locale.US,"%.0f%%",
                    Logic.percentShare(e.getValue().doubleValue(),catTotal)),13,true,cMuted);
                pct.setLayoutParams(lpM(dp(52),ViewGroup.LayoutParams.WRAP_CONTENT,0,0,0,0));
                pct.setGravity(Gravity.END);
                r.addView(pct);
                if(cc!=null) r.setOnClickListener(new View.OnClickListener(){
                    public void onClick(View v){ openCategoryDetail(cc); }});
                catCard.addView(r);
            }
        }
        content.addView(catCard);
        // ---- all transactions ----
        content.addView(sectionTitle("All transactions"));
        ArrayList<Tx> mine=new ArrayList<Tx>();
        for(Tx x:sortedTxs())
            if(x.accountId==acc.id||x.fromAccountId==acc.id||x.toAccountId==acc.id)
                mine.add(x);
        addGroupedTxList(content,mine,detailAccountTxLimit,new Runnable(){
            public void run(){ detailAccountTxLimit+=100; show(screen); }});
    }
    void showCategoryDetail(){
        final Category cat=categoryById(detailCategoryId);
        if(cat==null){ show("Reports"); return; }
        content.addView(detailHeader(cat.name));
        // aggregates per currency
        String curMk=curMonthKey(), lastMk=monthKeyAdd(curMk,-1);
        Map<String,double[]> agg=new LinkedHashMap<String,double[]>();
        int count=0; String firstDate=null,lastDate=null;
        ArrayList<Tx> mine=new ArrayList<Tx>();
        for(Tx x:sortedTxs()) if(x.categoryId==cat.id){
            mine.add(x); count++;
            if(firstDate==null||x.date.compareTo(firstDate)<0) firstDate=x.date;
            if(lastDate==null||x.date.compareTo(lastDate)>0) lastDate=x.date;
            String cur=txCurrency(x);
            double[] a=agg.get(cur);
            if(a==null){ a=new double[3]; agg.put(cur,a); }
            a[0]+=x.amount;
            if(x.date.startsWith(curMk)) a[1]+=x.amount;
            if(x.date.startsWith(lastMk)) a[2]+=x.amount;
        }
        String verb="income".equals(cat.type)?"earned"
            :("saving".equals(cat.type)?"saved"
            :("transfer".equals(cat.type)?"moved":"spent"));
        LinearLayout head=card();
        LinearLayout hr=hRow();
        hr.addView(categoryAvatar(cat));
        LinearLayout hmid=new LinearLayout(this); hmid.setOrientation(LinearLayout.VERTICAL);
        hmid.addView(tv(catEmoji(cat)+" "+cat.name,20,true,cText));
        hmid.addView(tv(cat.type.substring(0,1).toUpperCase(Locale.US)
            +cat.type.substring(1)+" category \u00b7 "+count+" entries",13,false,cMuted));
        if(firstDate!=null)
            hmid.addView(tv(shortDate(firstDate)+" \u2013 "+shortDate(lastDate),12,false,cMuted));
        hr.addView(hmid,new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f));
        head.addView(hr); addSpacer(head,12);
        if(agg.isEmpty()){
            head.addView(tv("No entries in this category yet.",14,false,cMuted));
        }
        // primary currency first
        ArrayList<String> curs=new ArrayList<String>(agg.keySet());
        Collections.sort(curs,new Comparator<String>(){
            public int compare(String a,String b){
                if(a.equals(primaryCurrency)) return -1;
                if(b.equals(primaryCurrency)) return 1;
                return a.compareTo(b); }});
        for(String cur:curs){
            double[] a=agg.get(cur);
            head.addView(tv("Total "+verb+" until now",13,true,cMuted));
            head.addView(tv(money(cur,a[0]),30,true,cText));
            addSpacer(head,8);
            LinearLayout mr=hRow();
            LinearLayout thisCard=new LinearLayout(this);
            thisCard.setOrientation(LinearLayout.VERTICAL);
            thisCard.setPadding(dp(14),dp(12),dp(14),dp(12));
            thisCard.setBackground(roundBg(cInput,18));
            thisCard.addView(tv("This month",13,true,cMuted));
            thisCard.addView(tv(money(cur,a[1]),19,true,cText));
            Double pc=Logic.percentChange(a[1],a[2]);
            thisCard.addView(tv(pc==null?"vs last month \u2014"
                :pctText(pc)+" vs last month",12,true,
                pc!=null&&pc.doubleValue()>0&&"expense".equals(cat.type)?cExpense:cIncome));
            LinearLayout.LayoutParams mlp=new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT,1f);
            mlp.setMargins(0,0,dp(5),0); thisCard.setLayoutParams(mlp);
            mr.addView(thisCard);
            LinearLayout lastCard=new LinearLayout(this);
            lastCard.setOrientation(LinearLayout.VERTICAL);
            lastCard.setPadding(dp(14),dp(12),dp(14),dp(12));
            lastCard.setBackground(roundBg(cInput,18));
            lastCard.addView(tv("Last month",13,true,cMuted));
            lastCard.addView(tv(money(cur,a[2]),19,true,cText));
            lastCard.addView(tv(monthLabel(lastMk,true),12,false,cMuted));
            LinearLayout.LayoutParams llp=new LinearLayout.LayoutParams(0,
                ViewGroup.LayoutParams.WRAP_CONTENT,1f);
            llp.setMargins(dp(5),0,0,0); lastCard.setLayoutParams(llp);
            mr.addView(lastCard);
            head.addView(mr); addSpacer(head,8);
            head.addView(tv("Average per entry: "
                +money(cur,Logic.averagePerEntry(a[0],count)),13,false,cMuted));
            addSpacer(head,10);
        }
        LinearLayout actRow=hRow();
        Button editB=btn("\u270E Edit category",cInput,cText);
        editB.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){
            showCategoryDialog(cat); }});
        Button delB=btn("\uD83D\uDDD1 Delete",dark?0xFF3A2222:0xFFFBE3E0,cExpense);
        delB.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){
            showDeleteCategoryDialog(cat); }});
        editB.setTextSize(13); delB.setTextSize(13);
        editB.setPadding(dp(6),dp(11),dp(6),dp(11));
        delB.setPadding(dp(6),dp(11),dp(6),dp(11));
        LinearLayout.LayoutParams e1=new LinearLayout.LayoutParams(0,
            ViewGroup.LayoutParams.WRAP_CONTENT,1f);
        e1.setMargins(0,0,dp(4),0); actRow.addView(editB,e1);
        LinearLayout.LayoutParams e2=new LinearLayout.LayoutParams(0,
            ViewGroup.LayoutParams.WRAP_CONTENT,1f);
        e2.setMargins(dp(4),0,0,0); actRow.addView(delB,e2);
        head.addView(actRow);
        content.addView(head);
        content.addView(sectionTitle("All transactions"));
        addGroupedTxList(content,mine,detailCategoryTxLimit,new Runnable(){
            public void run(){ detailCategoryTxLimit+=100; show(screen); }});
    }

    void showAccounts(){
        content.addView(screenHeader("Accounts"));
        content.addView(tv(accounts.size()+" accounts",17,true,cAccent));
        addSpacer(content,10);
        int[] cardCols={0xFF63E6BE,0xFFD0BFFF,0xFFFFD8A8,0xFFA5D8FF,0xFFFFC9C9,0xFFB2F2BB};
        int[] inkCols={0xFF06402E,0xFF2B1A5E,0xFF5C3310,0xFF0B3556,0xFF5E1A1A,0xFF14532D};
        String mk=curMonthKey(); String[] mr=monthRangeOf(mk);
        Calendar now=Calendar.getInstance();
        int todayDay=now.get(Calendar.DAY_OF_MONTH);
        int daysInMonth=now.getActualMaximum(Calendar.DAY_OF_MONTH);
        for(int idx=0;idx<accounts.size();idx++){
            final Account acc=accounts.get(idx);
            int bg=dark?mixColor(cardCols[idx%cardCols.length],0xFF1D1410,0.55f):cardCols[idx%cardCols.length];
            int ink=dark?0xFFF7E8DC:inkCols[idx%inkCols.length];
            LinearLayout c=new LinearLayout(this); c.setOrientation(LinearLayout.VERTICAL);
            c.setPadding(dp(20),dp(18),dp(20),dp(16)); c.setElevation(dp(3));
            makeTappable(c,bg,28);
            c.setLayoutParams(lpM(ViewGroup.LayoutParams.MATCH_PARENT,ViewGroup.LayoutParams.WRAP_CONTENT,0,0,0,14));
            LinearLayout top=hRow();
            LinearLayout mid=new LinearLayout(this); mid.setOrientation(LinearLayout.VERTICAL);
            mid.addView(tv(accEmoji(acc)+"  "+acc.name,
                "small".equals(prefIconSize)?19:("large".equals(prefIconSize)?25:22),true,ink));
            mid.addView(tv(profileName+" \u00b7 "+acc.currency,14,false,ink));
            top.addView(mid,new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f));
            TextView accBal=tv(money(acc.currency,accountBalance(acc)),24,true,ink);
            accBal.setMaxLines(1);
            accBal.setAutoSizeTextTypeUniformWithConfiguration(16,24,2,android.util.TypedValue.COMPLEX_UNIT_SP);
            top.addView(accBal);
            c.addView(top); addSpacer(c,10);
            // daily balance trend this month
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
                // transfers excluded from in/out
            }
            LinearLayout io=hRow();
            io.addView(tv("\u2197 "+money(acc.currency,inM),15,true,ink),
                new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f));
            TextView outV=tv("\u2198 "+money(acc.currency,outM),15,true,ink);
            outV.setGravity(Gravity.END); io.addView(outV);
            c.addView(io);
            c.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){
                openAccountDetail(acc); }});
            content.addView(c);
        }
        Button add=btn("+ Add account",cAccent,cOnAccent);
        add.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){ showAccountDialog(null); }});
        content.addView(add);
    }

    void showSearch(){
        content.addView(screenHeader("Search"));
        final EditText search=input("Search category, note, account, person or place",searchText,InputType.TYPE_CLASS_TEXT);
        try{ search.setSelection(searchText.length()); }catch(Exception ignored){}
        content.addView(search);
        LinearLayout chips=hRow();
        final String[] chipLabels={"All","Income","Expense","Saving","Transfers"};
        final Button[] chipBtns=new Button[chipLabels.length];
        final LinearLayout list=new LinearLayout(this); list.setOrientation(LinearLayout.VERTICAL);
        final Spinner[] monthSpHolder=new Spinner[1];
        final Runnable rebuild=new Runnable(){ public void run(){
            list.removeAllViews();
            String q=searchText.toLowerCase(Locale.US);
            String lastDate=null; LinearLayout dayCard=null; int shown=0;
            for(Tx t:sortedTxs()){
                if(!"All".equals(filterType)){
                    String want="Transfers".equals(filterType)?"transfer":filterType.toLowerCase(Locale.US);
                    if(!want.equals(t.type)) continue;
                }
                if(!"All months".equals(filterMonth)&&!t.date.startsWith(filterMonth)) continue;
                Category cat=categoryById(t.categoryId); Account acc=accountById(t.accountId);
                Account fromA=accountById(t.fromAccountId), toA=accountById(t.toAccountId);
                String hay=((cat==null?"":cat.name)+" "+t.note+" "+(t.description==null?"":t.description)+" "+(acc==null?"":acc.name)+" "+t.type
                    +" "+(fromA==null?"":fromA.name)+" "+(toA==null?"":toA.name)
                    +" "+(t.person==null?"":t.person)+" "+(t.place==null?"":t.place)).toLowerCase(Locale.US);
                if(q.length()>0&&!hay.contains(q)) continue;
                if(!t.date.equals(lastDate)){ lastDate=t.date; dayCard=card();
                    dayCard.addView(tv(prettyDate(t.date),14,true,cAccent)); list.addView(dayCard); }
                dayCard.addView(txRow(t)); shown++;
                if(shown>=searchLimit) break;
            }
            if(shown>=searchLimit){
                Button more=btn("Show more entries",cPeach,cBrown);
                more.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){
                    searchLimit+=200; run(); }});
                list.addView(more); addSpacer(list,8);
            }
            if(shown==0){ LinearLayout c=card(); c.addView(tv("No entries match. Tap + to add one.",14,false,cMuted)); list.addView(c); }
            list.addView(tv("Tap an entry for actions \u00b7 swipe left to edit \u00b7 swipe right to delete",12,false,cMuted));
        }};
        for(int i=0;i<chipLabels.length;i++){
            final String lab=chipLabels[i];
            boolean sel=lab.equals(filterType);
            chipBtns[i]=btn(lab,sel?cAccent:cInput,sel?cOnAccent:cMuted);
            chipBtns[i].setTextSize(13); chipBtns[i].setPadding(dp(6),dp(8),dp(6),dp(8));
            chipBtns[i].setOnClickListener(new View.OnClickListener(){ public void onClick(View v){
                filterType=lab; searchLimit=100;
                for(int j=0;j<chipLabels.length;j++){
                    boolean s2=chipLabels[j].equals(filterType);
                    chipBtns[j].setBackground(rippleBg(s2?cAccent:cInput,14));
                    chipBtns[j].setTextColor(s2?cOnAccent:cMuted);
                }
                rebuild.run();
            }});
            LinearLayout.LayoutParams clp=new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f);
            clp.setMargins(i==0?0:dp(3),0,i==chipLabels.length-1?0:dp(3),0);
            chips.addView(chipBtns[i],clp);
        }
        content.addView(chips); addSpacer(content,8);
        TreeSet<String> months=new TreeSet<String>(); for(Tx t:txs) months.add(t.date.substring(0,7));
        final ArrayList<String> monthItems=new ArrayList<String>(); monthItems.add("All months"); monthItems.addAll(months.descendingSet());
        monthSpHolder[0]=spinner(monthItems,monthItems.indexOf(filterMonth));
        content.addView(monthSpHolder[0]);
        content.addView(list);
        search.addTextChangedListener(new TextWatcher(){
            public void beforeTextChanged(CharSequence s,int a,int b,int c){}
            public void onTextChanged(CharSequence s,int a,int b,int c){ searchText=s.toString(); searchLimit=100; rebuild.run(); }
            public void afterTextChanged(Editable s){}
        });
        monthSpHolder[0].setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){
            public void onItemSelected(AdapterView<?> p,View v,int pos,long id){ filterMonth=monthItems.get(pos); searchLimit=100; rebuild.run(); }
            public void onNothingSelected(AdapterView<?> p){}
        });
        rebuild.run();
    }

    double evalExpr(String expr){
        try{
            expr=expr.replace(",","").replace("−","-").trim();
            if(expr.length()==0) return 0;
            ArrayList<Double> nums=new ArrayList<Double>(); ArrayList<Character> ops=new ArrayList<Character>();
            StringBuilder cur=new StringBuilder();
            for(int i=0;i<expr.length();i++){
                char ch=expr.charAt(i);
                if((ch=='+'||ch=='-'||ch=='*'||ch=='/')&&cur.length()>0){ nums.add(Double.parseDouble(cur.toString())); ops.add(ch); cur=new StringBuilder(); }
                else if(Character.isDigit(ch)||ch=='.'||(ch=='-'&&cur.length()==0)) cur.append(ch);
                else return Double.NaN;
            }
            if(cur.length()==0) return Double.NaN;
            nums.add(Double.parseDouble(cur.toString()));
            for(int i=0;i<ops.size();){
                char op=ops.get(i);
                if(op=='*'||op=='/'){ double v=op=='*'?nums.get(i)*nums.get(i+1):nums.get(i)/nums.get(i+1); nums.set(i,v); nums.remove(i+1); ops.remove(i); }
                else i++;
            }
            double res=nums.get(0);
            for(int i=0;i<ops.size();i++) res=ops.get(i)=='+'?res+nums.get(i+1):res-nums.get(i+1);
            return res;
        }catch(Exception e){ return Double.NaN; }
    }

    // ---------- entry helpers: chips, time, receipts, delete account ----------
    String nowTime(){ return new SimpleDateFormat("HH:mm",Locale.US).format(new Date()); }
    Button chipBtn(String label,boolean sel){
        Button b=btn(label,sel?cAccent:cInput,sel?cOnAccent:cText);
        b.setTextSize("small".equals(prefIconSize)?12:("large".equals(prefIconSize)?15:13));
        if(sel) b.setTypeface(Typeface.DEFAULT_BOLD);
        b.setPadding(dp(13),dp(8),dp(13),dp(8));
        b.setBackground(rippleBg(sel?cAccent:cInput,18));
        return b;
    }
    // Wrapping pill-chip flow (rows estimated by label length, fits 360dp sheet)
    LinearLayout chipFlow(ArrayList<Button> chips){
        LinearLayout box=new LinearLayout(this); box.setOrientation(LinearLayout.VERTICAL);
        LinearLayout row=hRow(); int used=0;
        for(Button chip:chips){
            int w=44+chip.getText().toString().length()*8;
            if(used>0&&used+w>322){ box.addView(row); row=hRow(); used=0; }
            LinearLayout.LayoutParams clp=new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,ViewGroup.LayoutParams.WRAP_CONTENT);
            clp.setMargins(0,0,dp(7),dp(8)); chip.setLayoutParams(clp);
            row.addView(chip); used+=w+7;
        }
        if(row.getChildCount()>0) box.addView(row);
        return box;
    }

    File receiptsDir(){ File d=new File(getFilesDir(),"receipts"); if(!d.exists()) d.mkdirs(); return d; }
    File receiptFile(String name){
        if(name==null||name.length()==0) return null;
        String safe=new File(name).getName();
        return new File(receiptsDir(),safe);
    }
    void deleteReceiptFile(String name){
        try{ File f=receiptFile(name); if(f!=null&&f.exists()) f.delete(); }catch(Exception ignored){}
    }
    Bitmap receiptBitmap(String name,int maxPx){
        try{
            File f=receiptFile(name); if(f==null||!f.exists()) return null;
            BitmapFactory.Options bounds=new BitmapFactory.Options();
            bounds.inJustDecodeBounds=true;
            BitmapFactory.decodeFile(f.getAbsolutePath(),bounds);
            if(bounds.outWidth<=0) return null;
            int sample=1;
            while(bounds.outWidth/(sample*2)>=maxPx||bounds.outHeight/(sample*2)>=maxPx) sample*=2;
            BitmapFactory.Options opts=new BitmapFactory.Options(); opts.inSampleSize=sample;
            return BitmapFactory.decodeFile(f.getAbsolutePath(),opts);
        }catch(Exception e){ return null; }
    }
    void startReceiptPicker(ReceiptPick cb){
        pendingReceiptPick=cb;
        try{
            Intent i=new Intent(Intent.ACTION_OPEN_DOCUMENT);
            i.addCategory(Intent.CATEGORY_OPENABLE);
            i.setType("image/*");
            startActivityForResult(i,REQ_RECEIPT);
        }catch(Exception e){ pendingReceiptPick=null; toast("No photo picker available on this phone"); }
    }
    void handleReceiptPicked(Uri uri){
        ReceiptPick cb=pendingReceiptPick; pendingReceiptPick=null;
        try{
            BitmapFactory.Options bounds=new BitmapFactory.Options();
            bounds.inJustDecodeBounds=true;
            InputStream in1=getContentResolver().openInputStream(uri);
            BitmapFactory.decodeStream(in1,null,bounds);
            if(in1!=null) in1.close();
            if(bounds.outWidth<=0||bounds.outHeight<=0){ toast("That file is not a readable image"); return; }
            int sample=1;
            while(bounds.outWidth/(sample*2)>=1600&&bounds.outHeight/(sample*2)>=1600) sample*=2;
            BitmapFactory.Options opts=new BitmapFactory.Options(); opts.inSampleSize=sample;
            InputStream in2=getContentResolver().openInputStream(uri);
            Bitmap bmp=BitmapFactory.decodeStream(in2,null,opts);
            if(in2!=null) in2.close();
            if(bmp==null){ toast("Could not read that image"); return; }
            try{
                InputStream in3=getContentResolver().openInputStream(uri);
                if(in3!=null){
                    ExifInterface exif=new ExifInterface(in3);
                    int orient=exif.getAttributeInt(ExifInterface.TAG_ORIENTATION,ExifInterface.ORIENTATION_NORMAL);
                    Matrix m=new Matrix();
                    if(orient==ExifInterface.ORIENTATION_ROTATE_90) m.postRotate(90);
                    else if(orient==ExifInterface.ORIENTATION_ROTATE_180) m.postRotate(180);
                    else if(orient==ExifInterface.ORIENTATION_ROTATE_270) m.postRotate(270);
                    else if(orient==ExifInterface.ORIENTATION_FLIP_HORIZONTAL) m.postScale(-1,1);
                    else if(orient==ExifInterface.ORIENTATION_FLIP_VERTICAL) m.postScale(1,-1);
                    if(!m.isIdentity()) bmp=Bitmap.createBitmap(bmp,0,0,bmp.getWidth(),bmp.getHeight(),m,true);
                    in3.close();
                }
            }catch(Exception ignored){}
            int maxSide=Math.max(bmp.getWidth(),bmp.getHeight());
            if(maxSide>1600){
                float f=1600f/maxSide;
                bmp=Bitmap.createScaledBitmap(bmp,Math.max(1,Math.round(bmp.getWidth()*f)),
                    Math.max(1,Math.round(bmp.getHeight()*f)),true);
            }
            String name="receipt_"+System.currentTimeMillis()+".jpg";
            File out=new File(receiptsDir(),name);
            FileOutputStream fos=new FileOutputStream(out);
            bmp.compress(Bitmap.CompressFormat.JPEG,80,fos);
            fos.close();
            if(cb!=null) cb.picked(name);
        }catch(Exception e){ toast("Could not attach receipt: "+e.getMessage()); }
    }
    void showReceiptViewer(Tx t){
        String title=t.note!=null&&t.note.length()>0?t.note:"Receipt";
        showReceiptViewerFile(t.receipt,title+"  ·  "+prettyDate(t.date));
    }
    void showReceiptViewerFile(String filename,String title){
        final Bitmap bmp=receiptBitmap(filename,2048);
        if(bmp==null){ toast("Receipt image not found"); return; }
        final Dialog dialog=new Dialog(this,android.R.style.Theme_Black_NoTitleBar_Fullscreen);
        FrameLayout root=new FrameLayout(this); root.setBackgroundColor(Color.BLACK);
        final ImageView iv=new ImageView(this);
        iv.setScaleType(ImageView.ScaleType.MATRIX);
        iv.setImageBitmap(bmp);
        root.addView(iv,new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,ViewGroup.LayoutParams.MATCH_PARENT));
        TextView cap=tv(title,14,true,Color.WHITE);
        cap.setPadding(dp(16),dp(14),dp(16),dp(14));
        cap.setBackgroundColor(0x66000000);
        FrameLayout.LayoutParams capLp=new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,ViewGroup.LayoutParams.WRAP_CONTENT);
        capLp.gravity=Gravity.BOTTOM; cap.setLayoutParams(capLp);
        root.addView(cap);
        Button close=btn("\u2715  Close",0x66000000,Color.WHITE);
        FrameLayout.LayoutParams closeLp=new FrameLayout.LayoutParams(
            ViewGroup.LayoutParams.WRAP_CONTENT,ViewGroup.LayoutParams.WRAP_CONTENT);
        closeLp.gravity=Gravity.TOP|Gravity.END; closeLp.setMargins(0,dp(12),dp(12),0);
        close.setLayoutParams(closeLp);
        close.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){ dialog.dismiss(); }});
        root.addView(close);
        final Matrix matrix=new Matrix();
        final float[] fitScale={1f}; final float[] curScale={1f};
        iv.post(new Runnable(){ public void run(){
            int vw=iv.getWidth(), vh=iv.getHeight();
            if(vw<=0||vh<=0) return;
            float sc=Math.min((float)vw/bmp.getWidth(),(float)vh/bmp.getHeight());
            fitScale[0]=sc; curScale[0]=sc;
            matrix.setScale(sc,sc);
            matrix.postTranslate((vw-bmp.getWidth()*sc)/2f,(vh-bmp.getHeight()*sc)/2f);
            iv.setImageMatrix(matrix);
        }});
        final ScaleGestureDetector sgd=new ScaleGestureDetector(this,
            new ScaleGestureDetector.SimpleOnScaleGestureListener(){
                public boolean onScale(ScaleGestureDetector d){
                    float factor=d.getScaleFactor();
                    float target=curScale[0]*factor;
                    float min=fitScale[0]*0.8f, max=fitScale[0]*6f;
                    if(target<min) factor=min/curScale[0];
                    if(target>max) factor=max/curScale[0];
                    curScale[0]*=factor;
                    matrix.postScale(factor,factor,d.getFocusX(),d.getFocusY());
                    iv.setImageMatrix(matrix);
                    return true;
                }});
        final float[] lastTouch={0f,0f};
        iv.setOnTouchListener(new View.OnTouchListener(){
            public boolean onTouch(View v,MotionEvent e){
                sgd.onTouchEvent(e);
                if(e.getPointerCount()==1){
                    if(e.getAction()==MotionEvent.ACTION_DOWN){
                        lastTouch[0]=e.getX(); lastTouch[1]=e.getY();
                    } else if(e.getAction()==MotionEvent.ACTION_MOVE&&!sgd.isInProgress()){
                        matrix.postTranslate(e.getX()-lastTouch[0],e.getY()-lastTouch[1]);
                        lastTouch[0]=e.getX(); lastTouch[1]=e.getY();
                        iv.setImageMatrix(matrix);
                    }
                }
                return true;
            }});
        dialog.setContentView(root);
        dialog.show();
    }

    // ---------- delete account ----------
    int accountEntryCount(long accountId){
        int n=0;
        for(Tx t:txs) if(t.accountId==accountId||t.fromAccountId==accountId||t.toAccountId==accountId) n++;
        return n;
    }
    void showDeleteAccountDialog(final Account acc){
        if(accounts.size()<=1){
            builder().setTitle("Keep at least one account")
                .setMessage("You need at least one account for your entries, so the last account can't be deleted. Add another account first if you want to remove this one.")
                .setPositiveButton("OK",null).show();
            return;
        }
        final int count=accountEntryCount(acc.id);
        String msg=accEmoji(acc)+" "+acc.name+" ("+acc.currency+")\nBalance: "
            +money(acc.currency,accountBalance(acc))+"\nEntries: "+count;
        if(count==0){
            builder().setTitle("Delete account?").setMessage(msg+"\n\nThis account has no entries. Delete it?")
                .setNegativeButton("Cancel",null)
                .setPositiveButton("Delete",new DialogInterface.OnClickListener(){
                    public void onClick(DialogInterface d,int w){ doDeleteAccount(acc,firstOtherAccount(acc)); }})
                .show();
            return;
        }
        builder().setTitle("Delete account?").setMessage(msg+"\n\nWhat should happen to its "+count+" entries?")
            .setItems(new String[]{
                "Move entries to another account\u2026",
                "Delete account and its entries",
                "Cancel"},
            new DialogInterface.OnClickListener(){ public void onClick(DialogInterface d,int w){
                if(w==0) pickMoveTargetAccount(acc,count);
                else if(w==1) confirmDeleteAccountWithEntries(acc,count);
            }}).show();
    }
    Account firstOtherAccount(Account acc){
        for(Account a:accounts) if(a.id!=acc.id) return a;
        return null;
    }
    void pickMoveTargetAccount(final Account acc,final int count){
        final ArrayList<Account> others=new ArrayList<Account>();
        ArrayList<String> labels=new ArrayList<String>();
        for(Account a:accounts) if(a.id!=acc.id){
            others.add(a);
            labels.add(accEmoji(a)+" "+a.name+" ("+a.currency+")  ·  "+money(a.currency,accountBalance(a)));
        }
        builder().setTitle("Move "+count+" entries to\u2026")
            .setItems(labels.toArray(new String[0]),
            new DialogInterface.OnClickListener(){ public void onClick(DialogInterface d,int w){
                final Account target=others.get(w);
                if(!target.currency.equals(acc.currency)){
                    builder().setTitle("Different currency")
                        .setMessage(acc.name+" is "+acc.currency+" but "+target.name+" is "+target.currency
                            +".\n\nEntries will keep the same amounts, but they will now count as "
                            +target.currency+" in your totals. Continue?")
                        .setNegativeButton("Cancel",null)
                        .setPositiveButton("Move anyway",new DialogInterface.OnClickListener(){
                            public void onClick(DialogInterface d2,int w2){ doDeleteAccount(acc,target); }})
                        .show();
                } else doDeleteAccount(acc,target);
            }}).show();
    }
    void confirmDeleteAccountWithEntries(final Account acc,final int count){
        builder().setTitle("Delete "+count+" entries too?")
            .setMessage("This permanently deletes "+acc.name+" and all "+count
                +" entries on it (including transfers and receipts). Your balances and totals will change.\n\n"
                +"Templates and loans using this account will move to another account.\n\n"
                +"This cannot be undone. Back up first if unsure.")
            .setNegativeButton("Cancel",null)
            .setPositiveButton("Delete everything",new DialogInterface.OnClickListener(){
                public void onClick(DialogInterface d,int w){ doDeleteAccount(acc,null); }})
            .show();
    }
    // moveTo != null: entries move there. moveTo == null: entries are deleted.
    void doDeleteAccount(Account acc,Account moveTo){
        Account fallback=moveTo!=null?moveTo:firstOtherAccount(acc);
        int moved=0, deleted=0;
        ArrayList<Tx> keep=new ArrayList<Tx>();
        for(Tx t:txs){
            boolean refs=t.accountId==acc.id||t.fromAccountId==acc.id||t.toAccountId==acc.id;
            if(!refs){ keep.add(t); continue; }
            if(moveTo==null){ deleteReceiptFile(t.receipt); deleted++; continue; }
            if(t.accountId==acc.id) t.accountId=moveTo.id;
            if(t.fromAccountId==acc.id) t.fromAccountId=moveTo.id;
            if(t.toAccountId==acc.id) t.toAccountId=moveTo.id;
            if("transfer".equals(t.type)&&t.fromAccountId!=0&&t.fromAccountId==t.toAccountId){
                // transfer between the deleted account and the target: now meaningless
                deleteReceiptFile(t.receipt); deleted++; continue;
            }
            keep.add(t); moved++;
        }
        txs.clear(); txs.addAll(keep);
        if(fallback!=null){
            for(Template tp:templates) if(tp.accountId==acc.id) tp.accountId=fallback.id;
            for(Loan ln:loans) if(ln.accountId==acc.id) ln.accountId=fallback.id;
        }
        accounts.remove(acc);
        save(); show(screen);
        toast(moveTo!=null
            ? "Account deleted · "+moved+" entries moved to "+moveTo.name
            : "Account and "+deleted+" entries deleted");
    }

    // ---------- delete category ----------
    int categoryEntryCount(long categoryId){
        int n=0;
        for(Tx t:txs) if(t.categoryId==categoryId) n++;
        return n;
    }
    String categoryTotalsText(Category cat){
        java.util.LinkedHashMap<String,Double> byCur=new java.util.LinkedHashMap<String,Double>();
        for(Tx t:txs) if(t.categoryId==cat.id){
            String cur=txCurrency(t);
            byCur.put(cur,Double.valueOf((byCur.containsKey(cur)?byCur.get(cur).doubleValue():0)+t.amount));
        }
        if(byCur.isEmpty()) return "Total: "+money(primaryCurrency,0);
        StringBuilder sb=new StringBuilder("Total: ");
        boolean first=true;
        for(Map.Entry<String,Double> e:byCur.entrySet()){
            if(!first) sb.append(" + ");
            sb.append(money(e.getKey(),e.getValue().doubleValue())); first=false;
        }
        return sb.toString();
    }
    boolean soleCategoryOfType(Category cat){
        for(Category c:categories) if(c.id!=cat.id&&c.type.equals(cat.type)) return false;
        return true;
    }
    String otherCategoryName(String type){
        if("income".equals(type)) return "Other Income";
        if("saving".equals(type)) return "General Savings";
        if("transfer".equals(type)) return "Transfer";
        return "Other Expense";
    }
    // Guarantee at least one usable category per entry type.
    void ensureCategoryTypes(){
        for(String type:new String[]{"expense","income","saving","transfer"}){
            boolean has=false;
            for(Category c:categories) if(type.equals(c.type)){ has=true; break; }
            if(!has) addCategory(otherCategoryName(type),type);
        }
        ensureTransferCategories();
    }
    void showDeleteCategoryDialog(final Category cat){ showDeleteCategoryDialog(cat,null); }
    void showDeleteCategoryDialog(final Category cat,final Runnable after){
        if(categories.size()<=1){
            builder().setTitle("Keep at least one category")
                .setMessage("You need at least one category for your entries, so the last category can't be deleted. Add another category first if you want to remove this one.")
                .setPositiveButton("OK",null).show();
            return;
        }
        final int count=categoryEntryCount(cat.id);
        String msg=catEmoji(cat)+" "+cat.name+" ("+cat.type+")\nEntries: "+count+"\n"+categoryTotalsText(cat);
        if(soleCategoryOfType(cat))
            msg+="\n\nThis is your only "+cat.type+" category, so a new \u2018"
                +otherCategoryName(cat.type)+"\u2019 category will be created to take its place.";
        if(count==0){
            builder().setTitle("Delete category?").setMessage(msg+"\n\nThis category has no entries. Delete it?")
                .setNegativeButton("Cancel",null)
                .setPositiveButton("Delete",new DialogInterface.OnClickListener(){
                    public void onClick(DialogInterface d,int w){
                        doDeleteCategory(cat,firstOtherCategory(cat),after); }})
                .show();
            return;
        }
        builder().setTitle("Delete category?").setMessage(msg+"\n\nWhat should happen to its "+count+" entries?")
            .setItems(new String[]{
                "Move entries to another category\u2026",
                "Delete category and its entries",
                "Cancel"},
            new DialogInterface.OnClickListener(){ public void onClick(DialogInterface d,int w){
                if(w==0) pickMoveTargetCategory(cat,count,after);
                else if(w==1) confirmDeleteCategoryWithEntries(cat,count,after);
            }}).show();
    }
    Category firstOtherCategory(Category cat){
        for(Category c:categories) if(c.id!=cat.id&&c.type.equals(cat.type)) return c;
        for(Category c:categories) if(c.id!=cat.id) return c;
        return null;
    }
    void pickMoveTargetCategory(final Category cat,final int count,final Runnable after){
        final ArrayList<Category> targets=new ArrayList<Category>(); // null entry = create Other
        ArrayList<String> labels=new ArrayList<String>();
        boolean hasSameType=false;
        for(Category c:categories) if(c.id!=cat.id&&c.type.equals(cat.type)) hasSameType=true;
        if(!hasSameType){
            targets.add(null);
            labels.add("\uD83D\uDCE6 New \u2018"+otherCategoryName(cat.type)+"\u2019 category ("+cat.type+")");
        }
        for(Category c:categories) if(c.id!=cat.id&&c.type.equals(cat.type)){
            targets.add(c);
            labels.add(catEmoji(c)+" "+c.name+" ("+c.type+")  \u00b7  "+categoryEntryCount(c.id)+" entries");
        }
        for(Category c:categories) if(c.id!=cat.id&&!c.type.equals(cat.type)){
            targets.add(c);
            labels.add(catEmoji(c)+" "+c.name+" ("+c.type+")  \u00b7  "+categoryEntryCount(c.id)+" entries");
        }
        builder().setTitle("Move "+count+" entries to\u2026")
            .setItems(labels.toArray(new String[0]),
            new DialogInterface.OnClickListener(){ public void onClick(DialogInterface d,int w){
                Category picked=targets.get(w);
                final Category target=picked!=null?picked:addCategory(otherCategoryName(cat.type),cat.type);
                if(picked!=null&&!target.type.equals(cat.type)){
                    builder().setTitle("Different type")
                        .setMessage(cat.name+" is an "+cat.type+" category but "+target.name+" is "+target.type
                            +".\n\nEntries keep their own type ("+cat.type+") and amounts, but they will sit under a "
                            +target.type+" category. Continue?")
                        .setNegativeButton("Cancel",null)
                        .setPositiveButton("Move anyway",new DialogInterface.OnClickListener(){
                            public void onClick(DialogInterface d2,int w2){ doDeleteCategory(cat,target,after); }})
                        .show();
                } else doDeleteCategory(cat,target,after);
            }}).show();
    }
    void confirmDeleteCategoryWithEntries(final Category cat,final int count,final Runnable after){
        builder().setTitle("Delete "+count+" entries too?")
            .setMessage("This permanently deletes "+cat.name+" and all "+count
                +" entries in it (including any receipt photos). Your balances and totals will change.\n\n"
                +"Budgets for this category will be removed; templates using it will move to another category.\n\n"
                +"This cannot be undone. Back up first if unsure.")
            .setNegativeButton("Cancel",null)
            .setPositiveButton("Delete everything",new DialogInterface.OnClickListener(){
                public void onClick(DialogInterface d,int w){ doDeleteCategory(cat,null,after); }})
            .show();
    }
    // moveTo != null: entries move there. moveTo == null: entries are deleted.
    void doDeleteCategory(Category cat,Category moveTo,Runnable after){
        int moved=0, deleted=0;
        ArrayList<Tx> keep=new ArrayList<Tx>();
        for(Tx t:txs){
            if(t.categoryId!=cat.id){ keep.add(t); continue; }
            if(moveTo==null){ deleteReceiptFile(t.receipt); deleted++; continue; }
            t.categoryId=moveTo.id; keep.add(t); moved++;
        }
        txs.clear(); txs.addAll(keep);
        // budgets: move (merging duplicates) or remove
        ArrayList<Budget> keepBudgets=new ArrayList<Budget>();
        for(Budget bd:budgets){
            if(bd.categoryId!=cat.id){ keepBudgets.add(bd); continue; }
            if(moveTo==null) continue;
            Budget dup=null;
            for(Budget k:keepBudgets)
                if(k.categoryId==moveTo.id&&k.currency.equals(bd.currency)&&k.period.equals(bd.period)) dup=k;
            if(dup!=null) dup.amount=Logic.round2(dup.amount+bd.amount);
            else { bd.categoryId=moveTo.id; keepBudgets.add(bd); }
        }
        budgets.clear(); budgets.addAll(keepBudgets);
        categories.remove(cat);
        ensureCategoryTypes();
        Category fallback=moveTo!=null?moveTo:firstOtherCategory(cat);
        if(fallback!=null)
            for(Template tp:templates) if(tp.categoryId==cat.id) tp.categoryId=fallback.id;
        save(); show(screen);
        if(after!=null) after.run();
        toast(moveTo!=null
            ? "Category deleted"+(moved>0?" \u00b7 "+moved+" entries moved to "+moveTo.name:"")
            : "Category and "+deleted+" entries deleted");
    }


    void showTxDialog(final Tx existing,String presetType,long presetGoalId){
        showTxDialog(existing,presetType,presetGoalId,null);
    }
    void showTxDialog(final Tx existing,String presetType,long presetGoalId,final Template tpl){
        showTxDialog(existing,presetType,presetGoalId,tpl,0,0);
    }
    void showTxDialog(final Tx existing,String presetType,long presetGoalId,final Template tpl,
                      long presetAccountId,long presetCategoryId){
        final String[] type={existing!=null?existing.type:(tpl!=null?tpl.type:presetType)};
        final String[] date={existing!=null?existing.date:today()};
        final String[] time={existing!=null?(existing.time==null?"":existing.time):nowTime()};
        final long[] selAccId={existing!=null?existing.accountId
            :(tpl!=null?tpl.accountId:(presetAccountId!=0?presetAccountId
            :(accounts.isEmpty()?0:accounts.get(0).id)))};
        final long[] selCatId={existing!=null?existing.categoryId
            :(tpl!=null?tpl.categoryId:presetCategoryId)};
        final long[] fromId={existing!=null?existing.fromAccountId
            :(tpl!=null?tpl.accountId:presetAccountId)};
        final long[] toId={existing!=null?existing.toAccountId:0};
        final long[] goalSelId={existing!=null?existing.goalId:(tpl!=null?tpl.goalId:presetGoalId)};
        final String origReceipt=existing!=null&&existing.receipt!=null?existing.receipt:"";
        final String[] receipt={origReceipt};
        final boolean[] receiptIsNew={false};
        final boolean[] saved={false};
        final AlertDialog[] dlgHolder=new AlertDialog[1];

        LinearLayout form=new LinearLayout(this); form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(dp(18),dp(10),dp(18),dp(16));

        // ---- type segmented ----
        LinearLayout seg=hRow(); final Button[] segBtns=new Button[4];
        final String[] typeKeys={"income","expense","saving","transfer"};
        final String[] typeLabels={"Income","Expense","Saving","Transfer"};
        final int[] typeCols={cIncome,cExpense,cSaving,0xFF0B7285};
        final LinearLayout dyn=new LinearLayout(this); dyn.setOrientation(LinearLayout.VERTICAL);
        final Runnable[] rebuildDynHolder=new Runnable[1];
        for(int i=0;i<4;i++){
            final int idx=i;
            segBtns[i]=btn(typeLabels[i],typeKeys[i].equals(type[0])?typeCols[i]:cInput,
                typeKeys[i].equals(type[0])?Color.WHITE:cMuted);
            segBtns[i].setTextSize(13);
            segBtns[i].setPadding(dp(2),dp(10),dp(2),dp(10));
            segBtns[i].setOnClickListener(new View.OnClickListener(){ public void onClick(View v){
                type[0]=typeKeys[idx];
                for(int j=0;j<4;j++){
                    segBtns[j].setBackground(roundBg(typeKeys[j].equals(type[0])?typeCols[j]:cInput,12));
                    segBtns[j].setTextColor(typeKeys[j].equals(type[0])?Color.WHITE:cMuted);
                }
                if(rebuildDynHolder[0]!=null) rebuildDynHolder[0].run();
            }});
            LinearLayout.LayoutParams slp=new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f);
            slp.setMargins(i==0?0:dp(3),0,i==3?0:dp(3),0);
            seg.addView(segBtns[i],slp);
        }
        form.addView(seg); addSpacer(form,12);

        // ---- 1) Name first ----
        form.addView(tv("Name",13,true,cMuted));
        final EditText nameIn=input("e.g. Breakfast, Salary, Remittance",
            existing!=null?existing.note:(tpl!=null?tpl.note:""),InputType.TYPE_CLASS_TEXT);
        nameIn.setTextSize(17);
        form.addView(nameIn);
        // name suggestions from history (Entry & Suggestions setting)
        final LinearLayout suggestBox=new LinearLayout(this);
        suggestBox.setOrientation(LinearLayout.VERTICAL);
        form.addView(suggestBox);
        if(prefSuggestions&&existing==null){
            nameIn.addTextChangedListener(new TextWatcher(){
                public void beforeTextChanged(CharSequence cs,int a,int b,int c){}
                public void afterTextChanged(Editable e){}
                public void onTextChanged(CharSequence cs,int a,int b,int c){
                    suggestBox.removeAllViews();
                    String q=cs.toString().trim().toLowerCase(Locale.US);
                    if(q.length()==0) return;
                    // distinct previous titles matching, most recent first
                    ArrayList<String> titles=new ArrayList<String>();
                    HashSet<String> seen=new HashSet<String>();
                    for(Tx x:sortedTxs()){
                        String n=x.note==null?"":x.note.trim();
                        if(n.length()==0) continue;
                        String low=n.toLowerCase(Locale.US);
                        if(seen.contains(low)) continue;
                        seen.add(low);
                        if(low.contains(q)&&!low.equals(q)) titles.add(n);
                        if(titles.size()>=6) break;
                    }
                    if(titles.isEmpty()) return;
                    suggestBox.addView(tv("Suggestions",11,true,cMuted));
                    ArrayList<Button> schips=new ArrayList<Button>();
                    for(final String title:titles){
                        Button chip=chipBtn(title,false);
                        chip.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){
                            nameIn.setText(title);
                            nameIn.setSelection(title.length());
                            suggestBox.removeAllViews();
                            if(prefAutofillCatAcc){
                                // latest entry with this title decides type/category/account
                                for(Tx x:sortedTxs()){
                                    if(x.note!=null&&x.note.trim().equalsIgnoreCase(title)){
                                        if(!"transfer".equals(x.type)){
                                            type[0]=x.type;
                                            for(int j=0;j<4;j++){
                                                segBtns[j].setBackground(roundBg(
                                                    typeKeys[j].equals(type[0])?typeCols[j]:cInput,12));
                                                segBtns[j].setTextColor(
                                                    typeKeys[j].equals(type[0])?Color.WHITE:cMuted);
                                            }
                                            if(x.accountId!=0) selAccId[0]=x.accountId;
                                            if(x.categoryId!=0) selCatId[0]=x.categoryId;
                                            if(rebuildDynHolder[0]!=null) rebuildDynHolder[0].run();
                                        }
                                        break;
                                    }
                                }
                            }
                        }});
                        schips.add(chip);
                    }
                    suggestBox.addView(chipFlow(schips));
                }
            });
        }

        // ---- 2) Date + Time side by side ----
        LinearLayout dtRow=hRow();
        final Button dateBtn=btn("",cInput,cText);
        dateBtn.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);
        dateBtn.setPadding(dp(14),dp(10),dp(10),dp(10));
        dateBtn.setBackground(rippleBg(cInput,16));
        final Button timeBtn=btn("",cInput,cText);
        timeBtn.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);
        timeBtn.setPadding(dp(14),dp(10),dp(10),dp(10));
        timeBtn.setBackground(rippleBg(cInput,16));
        final Runnable refreshDateTime=new Runnable(){ public void run(){
            String dShort=Logic.formatDatePref(date[0],prefDateFormat,false);
            dateBtn.setText("\uD83D\uDCC5  Date\n"+dShort);
            String t12=Logic.formatTime12(time[0]);
            timeBtn.setText("\uD83D\uDD50  Time\n"+(t12.length()>0?t12:"No time"));
        }};
        refreshDateTime.run();
        dateBtn.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){
            String[] p=date[0].split("-");
            new DatePickerDialog(themedCtx(),new DatePickerDialog.OnDateSetListener(){
                public void onDateSet(DatePicker view,int y,int m,int d){
                    date[0]=String.format(Locale.US,"%04d-%02d-%02d",y,m+1,d);
                    refreshDateTime.run();
                }
            },Integer.parseInt(p[0]),Integer.parseInt(p[1])-1,Integer.parseInt(p[2])).show();
        }});
        timeBtn.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){
            int h=Calendar.getInstance().get(Calendar.HOUR_OF_DAY);
            int min=Calendar.getInstance().get(Calendar.MINUTE);
            if(time[0]!=null&&time[0].length()==5){
                try{ h=Integer.parseInt(time[0].substring(0,2));
                     min=Integer.parseInt(time[0].substring(3,5)); }catch(Exception ignored){}
            }
            TimePickerDialog tpd=new TimePickerDialog(themedCtx(),
                new TimePickerDialog.OnTimeSetListener(){
                    public void onTimeSet(TimePicker view,int hh,int mm){
                        time[0]=String.format(Locale.US,"%02d:%02d",hh,mm);
                        refreshDateTime.run();
                    }},h,min,false);
            tpd.setButton(DialogInterface.BUTTON_NEUTRAL,"No time",
                new DialogInterface.OnClickListener(){ public void onClick(DialogInterface d,int w){
                    time[0]=""; refreshDateTime.run(); }});
            tpd.show();
        }});
        LinearLayout.LayoutParams dt1=new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f);
        dt1.setMargins(0,4,dp(4),10); dateBtn.setLayoutParams(dt1);
        LinearLayout.LayoutParams dt2=new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f);
        dt2.setMargins(dp(4),4,0,10); timeBtn.setLayoutParams(dt2);
        dtRow.addView(dateBtn); dtRow.addView(timeBtn);
        form.addView(dtRow);

        // ---- 3) Amount + calculator ----
        LinearLayout amtHead=hRow();
        amtHead.addView(tv("Amount",13,true,cMuted),
            new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f));
        final LinearLayout keypadBox=new LinearLayout(this);
        keypadBox.setOrientation(LinearLayout.VERTICAL);
        final Button calcToggle=btn("\u2328  Calculator",cPeach,cBrown);
        calcToggle.setTextSize(12); calcToggle.setPadding(dp(10),dp(5),dp(10),dp(5));
        calcToggle.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){
            keypadBox.setVisibility(keypadBox.getVisibility()==View.VISIBLE?View.GONE:View.VISIBLE);
        }});
        amtHead.addView(calcToggle);
        form.addView(amtHead); addSpacer(form,4);
        final TextView amountView=tv(existing!=null?String.format(Locale.US,"%.2f",existing.amount)
            :(tpl!=null&&tpl.amount>0?String.format(Locale.US,"%.2f",tpl.amount):"0"),30,true,cText);
        amountView.setGravity(Gravity.END); amountView.setPadding(dp(12),dp(10),dp(12),dp(10));
        amountView.setBackground(roundBg(cInput,14));
        amountView.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){
            keypadBox.setVisibility(View.VISIBLE); }});
        form.addView(amountView);
        final TextView preview=tv("",13,true,cMuted);
        preview.setGravity(Gravity.END); preview.setPadding(dp(4),dp(4),dp(4),0);
        form.addView(preview);
        final Runnable updatePreview=new Runnable(){ public void run(){
            String cur=amountView.getText().toString();
            double v=evalExpr(cur);
            boolean hasOp=cur.contains("+")||cur.contains("*")||cur.contains("/")||cur.lastIndexOf('-')>0;
            Account pacc=accountById(selAccId[0]);
            String pcur=pacc!=null?pacc.currency:primaryCurrency;
            preview.setText(hasOp&&!Double.isNaN(v)?styled("= "+money(pcur,v),cMuted,13):"");
        }};
        String[][] keyRows={{"7","8","9","÷"},{"4","5","6","×"},{"1","2","3","−"},{"C","0",".","+"}};
        for(String[] rowKeys:keyRows){
            LinearLayout row=new LinearLayout(this); row.setOrientation(LinearLayout.HORIZONTAL);
            row.setLayoutParams(new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.MATCH_PARENT,ViewGroup.LayoutParams.WRAP_CONTENT));
            for(final String k:rowKeys){
                boolean isOp="÷×−+".contains(k);
                int keyFg="C".equals(k)?cExpense:(isOp?cAccent:cText);
                Button kb=btn(k,cInput,keyFg); kb.setTextSize(19);
                kb.setTypeface(Typeface.DEFAULT_BOLD);
                kb.setPadding(0,0,0,0);
                kb.setBackground(pressedBg(cInput,cPeach,14));
                LinearLayout.LayoutParams kp=new LinearLayout.LayoutParams(0,dp(54),1f);
                kp.setMargins(dp(3),dp(3),dp(3),dp(3));
                kb.setLayoutParams(kp);
                kb.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){
                    String cur=amountView.getText().toString();
                    if("C".equals(k)){ amountView.setText("0"); }
                    else {
                        String ins=k.equals("÷")?"/":k.equals("×")?"*":k.equals("−")?"-":k;
                        char last=cur.length()>0?cur.charAt(cur.length()-1):' ';
                        boolean lastIsOp=last=='+'||last=='-'||last=='*'||last=='/';
                        if(ins.length()==1&&"+-*/".contains(ins)){
                            if(lastIsOp) amountView.setText(cur.substring(0,cur.length()-1)+ins);
                            else if(!"0".equals(cur)||"-".equals(ins)) amountView.setText(cur+ins);
                        } else if(".".equals(ins)){
                            int cut=Math.max(Math.max(cur.lastIndexOf('+'),cur.lastIndexOf('-')),
                                Math.max(cur.lastIndexOf('*'),cur.lastIndexOf('/')));
                            if(!cur.substring(cut+1).contains("."))
                                amountView.setText(lastIsOp?cur+"0.":cur+".");
                        } else if("0".equals(cur)) amountView.setText(ins);
                        else amountView.setText(cur+ins);
                    }
                    updatePreview.run();
                }});
                row.addView(kb);
            }
            keypadBox.addView(row);
        }
        Button back=btn("\u232B  Delete last",Color.TRANSPARENT,cMuted);
        back.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){
            String cur=amountView.getText().toString();
            amountView.setText(cur.length()<=1?"0":cur.substring(0,cur.length()-1));
            updatePreview.run(); }});
        back.setOnLongClickListener(new View.OnLongClickListener(){ public boolean onLongClick(View v){
            amountView.setText("0"); updatePreview.run(); return true; }});
        keypadBox.addView(back);
        if(!prefKeypadDefault) keypadBox.setVisibility(View.GONE);
        form.addView(keypadBox);
        updatePreview.run();
        addSpacer(form,6);

        // ---- 4) Description ----
        form.addView(tv("Description (optional)",13,true,cMuted));
        final EditText descIn=input("Any extra detail",
            existing!=null?(existing.description==null?"":existing.description)
                :(tpl!=null?(tpl.description==null?"":tpl.description):""),
            InputType.TYPE_CLASS_TEXT);
        form.addView(descIn);

        // ---- 5) Account / Category / Goal (dynamic) ----
        form.addView(dyn);
        final Runnable rebuildDyn=new Runnable(){ public void run(){
            dyn.removeAllViews();
            boolean isTransfer="transfer".equals(type[0]);
            if(isTransfer){
                dyn.addView(tv("Transfers move money between accounts (or in/out from outside). They don\u2019t count as income or spending.",12,false,cMuted));
                addSpacer(dyn,6);
                ArrayList<String> fromNames=new ArrayList<String>(); fromNames.add("Outside (money in)");
                ArrayList<String> toNames=new ArrayList<String>(); toNames.add("Outside (money out)");
                int selFrom=0, selTo=0;
                for(int i=0;i<accounts.size();i++){ Account a=accounts.get(i);
                    fromNames.add(accEmoji(a)+"  "+a.name+" ("+a.currency+")");
                    toNames.add(accEmoji(a)+"  "+a.name+" ("+a.currency+")");
                    if(fromId[0]==a.id) selFrom=i+1;
                    if(toId[0]==a.id) selTo=i+1;
                }
                dyn.addView(tv("From account",13,true,cMuted));
                Spinner fromSp=spinner(fromNames,selFrom);
                fromSp.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){
                    public void onItemSelected(AdapterView<?> p,View v,int pos,long id){
                        fromId[0]=pos==0?0:accounts.get(pos-1).id; }
                    public void onNothingSelected(AdapterView<?> p){} });
                dyn.addView(fromSp);
                dyn.addView(tv("To account",13,true,cMuted));
                Spinner toSp=spinner(toNames,selTo);
                toSp.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){
                    public void onItemSelected(AdapterView<?> p,View v,int pos,long id){
                        toId[0]=pos==0?0:accounts.get(pos-1).id; }
                    public void onNothingSelected(AdapterView<?> p){} });
                dyn.addView(toSp);
            } else {
                dyn.addView(tv("Account",13,true,cMuted)); addSpacer(dyn,4);
                boolean accValid=false;
                for(Account a:accounts) if(a.id==selAccId[0]) accValid=true;
                if(!accValid&&!accounts.isEmpty()) selAccId[0]=accounts.get(0).id;
                ArrayList<Button> accChips=new ArrayList<Button>();
                for(final Account a:accounts){
                    Button chip=chipBtn(accEmoji(a)+" "+a.name+" ("+a.currency+")",a.id==selAccId[0]);
                    chip.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){
                        selAccId[0]=a.id; run(); }});
                    accChips.add(chip);
                }
                Button addAccChip=chipBtn("+ Add",false);
                addAccChip.setTextColor(cAccent);
                addAccChip.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){
                    final Account[] out=new Account[1];
                    showAccountDialog(null,out,new Runnable(){ public void run(){
                        if(out[0]!=null) selAccId[0]=out[0].id;
                        rebuildDynHolder[0].run();
                    }});
                }});
                accChips.add(addAccChip);
                dyn.addView(chipFlow(accChips));
            }
            // category chips
            dyn.addView(tv("Category",13,true,cMuted)); addSpacer(dyn,4);
            ArrayList<Category> shownCats=new ArrayList<Category>();
            for(Category c:categories) if(c.type.equals(type[0])) shownCats.add(c);
            boolean catValid=false;
            for(Category c:shownCats) if(c.id==selCatId[0]) catValid=true;
            if(!catValid) selCatId[0]=shownCats.isEmpty()?0:shownCats.get(0).id;
            ArrayList<Button> catChips=new ArrayList<Button>();
            for(final Category c:shownCats){
                Button chip=chipBtn(catEmoji(c)+" "+c.name,c.id==selCatId[0]);
                chip.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){
                    selCatId[0]=c.id; run(); }});
                chip.setOnLongClickListener(new View.OnLongClickListener(){ public boolean onLongClick(View v){
                    showDeleteCategoryDialog(c,new Runnable(){ public void run(){
                        if(categoryById(selCatId[0])==null) selCatId[0]=0;
                        rebuildDynHolder[0].run();
                    }});
                    return true;
                }});
                catChips.add(chip);
            }
            Button addCatChip=chipBtn("+ Add",false);
            addCatChip.setTextColor(cAccent);
            addCatChip.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){
                final Category[] out=new Category[1];
                showCategoryDialog(null,type[0],out,new Runnable(){ public void run(){
                    if(out[0]!=null) selCatId[0]=out[0].id;
                    rebuildDynHolder[0].run();
                }});
            }});
            catChips.add(addCatChip);
            dyn.addView(chipFlow(catChips));
            if("saving".equals(type[0])){
                dyn.addView(tv("Savings goal (optional)",13,true,cMuted));
                ArrayList<String> goalNames=new ArrayList<String>(); goalNames.add("No goal");
                int selGoal=0;
                for(int i=0;i<goals.size();i++){ Goal g=goals.get(i);
                    goalNames.add(g.name+" ("+g.currency+")");
                    if(goalSelId[0]==g.id) selGoal=i+1; }
                Spinner goalSp=spinner(goalNames,selGoal);
                goalSp.setOnItemSelectedListener(new AdapterView.OnItemSelectedListener(){
                    public void onItemSelected(AdapterView<?> p,View v,int pos,long id){
                        goalSelId[0]=pos==0?0:goals.get(pos-1).id; }
                    public void onNothingSelected(AdapterView<?> p){} });
                dyn.addView(goalSp);
            }
        }};
        rebuildDynHolder[0]=rebuildDyn;
        rebuildDyn.run();

        // ---- 6) Person / Place ----
        LinearLayout ppRow=hRow();
        final EditText personIn=input("Person (optional)",
            existing!=null?existing.person:(tpl!=null?tpl.person:""),InputType.TYPE_CLASS_TEXT);
        final EditText placeIn=input("Place (optional)",
            existing!=null?existing.place:(tpl!=null?tpl.place:""),InputType.TYPE_CLASS_TEXT);
        LinearLayout.LayoutParams pp1=new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f);
        pp1.setMargins(0,4,dp(4),10); personIn.setLayoutParams(pp1);
        LinearLayout.LayoutParams pp2=new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f);
        pp2.setMargins(dp(4),4,0,10); placeIn.setLayoutParams(pp2);
        ppRow.addView(personIn); ppRow.addView(placeIn);
        form.addView(ppRow);

        // ---- 7) Receipt attachment ----
        form.addView(tv("Receipt (optional)",13,true,cMuted)); addSpacer(form,4);
        final ImageView receiptThumb=new ImageView(this);
        receiptThumb.setScaleType(ImageView.ScaleType.CENTER_CROP);
        receiptThumb.setBackground(roundBg(cInput,16));
        receiptThumb.setLayoutParams(lpM(ViewGroup.LayoutParams.MATCH_PARENT,dp(150),0,0,0,8));
        receiptThumb.setContentDescription("Receipt photo");
        form.addView(receiptThumb);
        LinearLayout receiptBtns=hRow();
        final Button attachBtn=btn("\uD83D\uDCCE Attach receipt",cInput,cText);
        attachBtn.setTextSize(13);
        final Button viewReceiptBtn=btn("View",cInput,cText); viewReceiptBtn.setTextSize(13);
        final Button removeReceiptBtn=btn("Remove",cInput,cExpense); removeReceiptBtn.setTextSize(13);
        final Runnable refreshReceipt=new Runnable(){ public void run(){
            boolean has=receipt[0]!=null&&receipt[0].length()>0;
            Bitmap bm=has?receiptBitmap(receipt[0],600):null;
            if(bm!=null){ receiptThumb.setImageBitmap(bm); receiptThumb.setVisibility(View.VISIBLE); }
            else receiptThumb.setVisibility(View.GONE);
            attachBtn.setText(has?"\uD83D\uDCCE Replace receipt":"\uD83D\uDCCE Attach receipt");
            viewReceiptBtn.setVisibility(has?View.VISIBLE:View.GONE);
            removeReceiptBtn.setVisibility(has?View.VISIBLE:View.GONE);
        }};
        attachBtn.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){
            startReceiptPicker(new ReceiptPick(){ public void picked(String filename){
                if(receiptIsNew[0]) deleteReceiptFile(receipt[0]);
                receipt[0]=filename; receiptIsNew[0]=true;
                refreshReceipt.run();
                toast("Receipt attached");
            }});
        }});
        viewReceiptBtn.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){
            showReceiptViewerFile(receipt[0],"Receipt"); }});
        receiptThumb.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){
            showReceiptViewerFile(receipt[0],"Receipt"); }});
        removeReceiptBtn.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){
            if(receiptIsNew[0]) deleteReceiptFile(receipt[0]);
            receipt[0]=""; receiptIsNew[0]=false;
            refreshReceipt.run();
        }});
        LinearLayout.LayoutParams rb1=new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,2f);
        rb1.setMargins(0,0,dp(4),0); attachBtn.setLayoutParams(rb1);
        LinearLayout.LayoutParams rb2=new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f);
        rb2.setMargins(dp(4),0,dp(4),0); viewReceiptBtn.setLayoutParams(rb2);
        LinearLayout.LayoutParams rb3=new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f);
        rb3.setMargins(dp(4),0,0,0); removeReceiptBtn.setLayoutParams(rb3);
        receiptBtns.addView(attachBtn); receiptBtns.addView(viewReceiptBtn); receiptBtns.addView(removeReceiptBtn);
        form.addView(receiptBtns);
        refreshReceipt.run();
        addSpacer(form,10);

        // ---- 8) Save as template ----
        final CheckBox saveTpl=new CheckBox(themedCtx());
        saveTpl.setText("Save as template for quick entry");
        saveTpl.setTextColor(cText); saveTpl.setChecked(false);
        final EditText tplName=input("Template name",tpl!=null?tpl.name:"",InputType.TYPE_CLASS_TEXT);
        tplName.setVisibility(View.GONE);
        saveTpl.setOnCheckedChangeListener(new android.widget.CompoundButton.OnCheckedChangeListener(){
            public void onCheckedChanged(android.widget.CompoundButton b,boolean checked){
                tplName.setVisibility(checked?View.VISIBLE:View.GONE);
                if(checked&&tplName.getText().toString().trim().length()==0)
                    tplName.setText(nameIn.getText().toString().trim());
            }});
        form.addView(saveTpl); form.addView(tplName);
        addSpacer(form,8);

        // ---- 9) Big save button ----
        Button saveBtn=btn(existing!=null?"\uD83D\uDCBE  Save changes":"\uD83D\uDCBE  Add transaction",
            cAccent,cOnAccent);
        saveBtn.setTextSize(17); saveBtn.setTypeface(Typeface.DEFAULT_BOLD);
        saveBtn.setPadding(dp(16),dp(16),dp(16),dp(16));
        saveBtn.setBackground(rippleBg(cAccent,20));
        saveBtn.setLayoutParams(lpM(ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,0,6,0,4));
        saveBtn.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){
            double amt=evalExpr(amountView.getText().toString());
            if(Double.isNaN(amt)||amt<=0){ toast("Enter a valid amount greater than 0"); return; }
            boolean isTransfer="transfer".equals(type[0]);
            Account fromAcc=null,toAcc=null,acc=null;
            if(isTransfer){
                if(fromId[0]==0&&toId[0]==0){ toast("Choose a From or To account"); return; }
                if(fromId[0]!=0) fromAcc=accountById(fromId[0]);
                if(toId[0]!=0) toAcc=accountById(toId[0]);
                if(fromAcc!=null&&toAcc!=null&&fromAcc.id==toAcc.id){
                    toast("From and To accounts are the same"); return; }
                if(fromAcc!=null&&toAcc!=null&&!fromAcc.currency.equals(toAcc.currency)){
                    toast("Choose accounts in the same currency for a transfer"); return; }
                acc=fromAcc!=null?fromAcc:toAcc;
            } else {
                acc=accountById(selAccId[0]);
                if(acc==null){ toast("Add an account first"); return; }
            }
            long goalId=0;
            if("saving".equals(type[0])&&goalSelId[0]!=0){
                Goal g=goalById(goalSelId[0]);
                if(g!=null){
                    if(!g.currency.equals(acc.currency)){
                        toast("Goal is in "+g.currency+" \u2014 choose a "+g.currency+" account");
                        return;
                    }
                    goalId=g.id;
                }
            }
            Tx t=existing!=null?existing:new Tx();
            if(existing==null){ t.id=nextId++; txs.add(t); }
            t.type=type[0]; t.amount=Math.round(amt*100.0)/100.0;
            if(selCatId[0]==0){
                Category tc=findCategory("Transfer","transfer");
                if(tc==null) tc=addCategory("Transfer","transfer");
                t.categoryId=tc.id;
            } else t.categoryId=selCatId[0];
            t.accountId=acc.id;
            t.fromAccountId=isTransfer&&fromAcc!=null?fromAcc.id:0;
            t.toAccountId=isTransfer&&toAcc!=null?toAcc.id:0;
            t.date=date[0]; t.time=time[0];
            t.note=nameIn.getText().toString().trim();
            t.description=descIn.getText().toString().trim();
            t.goalId=isTransfer?0:goalId;
            t.person=personIn.getText().toString().trim();
            t.place=placeIn.getText().toString().trim();
            if(origReceipt.length()>0&&!origReceipt.equals(receipt[0]))
                deleteReceiptFile(origReceipt);
            t.receipt=receipt[0];
            saved[0]=true;
            if(saveTpl.isChecked()){
                Template nt=new Template(); nt.id=nextId++;
                String nm=tplName.getText().toString().trim();
                if(nm.length()==0){
                    Category cc=categoryById(t.categoryId);
                    nm=t.note.length()>0?t.note:(cc==null?"Template":cc.name);
                }
                nt.name=nm; nt.type=t.type; nt.amount=t.amount;
                nt.categoryId=t.categoryId; nt.accountId=t.accountId;
                nt.note=t.note; nt.description=t.description;
                nt.person=t.person; nt.place=t.place; nt.goalId=t.goalId;
                templates.add(nt);
            }
            save(); show(screen);
            toast(saveTpl.isChecked()?"Saved + template added":"Saved");
            if(dlgHolder[0]!=null) dlgHolder[0].dismiss();
        }});
        form.addView(saveBtn);

        ScrollView sv=new ScrollView(this); sv.setFillViewport(true); sv.addView(form);
        AlertDialog.Builder b=builder();
        b.setTitle(existing!=null?"Edit entry":(tpl!=null?tpl.name:"Add entry"));
        b.setView(sv);
        b.setNegativeButton("Cancel",null);
        if(existing!=null) b.setNeutralButton("Delete",
            new DialogInterface.OnClickListener(){ public void onClick(DialogInterface d,int w){
                saved[0]=true; // receipt cleanup handled by confirmDeleteTx
                confirmDeleteTx(existing); }});
        AlertDialog dlg=b.show();
        dlgHolder[0]=dlg;
        dlg.setOnDismissListener(new DialogInterface.OnDismissListener(){
            public void onDismiss(DialogInterface d){
                // discard a newly attached receipt if the entry wasn't saved
                if(!saved[0]&&receiptIsNew[0]) deleteReceiptFile(receipt[0]);
            }});
        try{
            Window w=dlg.getWindow();
            if(w!=null){
                w.setBackgroundDrawable(new android.graphics.drawable.InsetDrawable(roundBg(cBg,26),dp(8)));
                w.setGravity(Gravity.BOTTOM);
                w.setLayout(ViewGroup.LayoutParams.MATCH_PARENT,ViewGroup.LayoutParams.WRAP_CONTENT);
                View decor=w.getDecorView();
                decor.setAlpha(0f); decor.setTranslationY(dp(140));
                w.setWindowAnimations(0);
                decor.animate().alpha(1f).translationY(0f).setDuration(380)
                    .setInterpolator(new DecelerateInterpolator()).start();
            }
        }catch(Exception ignored){}
    }


    // ---------- templates ----------
    void showTemplates(){
        content.addView(screenHeader("Templates"));
        content.addView(tv("Tap a template to add an entry in seconds. Long-press to edit or delete.",13,false,cMuted));
        addSpacer(content,10);
        Button add=btn("+ Add template",cAccent,cOnAccent);
        add.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){ showTemplateDialog(null); }});
        content.addView(add); addSpacer(content,12);
        if(templates.isEmpty()){
            LinearLayout c=card();
            c.addView(tv("No templates yet.",16,true,cText));
            c.addView(tv("Save frequent entries like Breakfast, Transport or monthly Remittance as templates — tick \u2018Save as template\u2019 when adding an entry, or add one here.",13,false,cMuted));
            content.addView(c);
        }
        for(final Template tp:templates){
            Category cat=categoryById(tp.categoryId); Account acc=accountById(tp.accountId);
            LinearLayout c=card(); makeTappable(c,cCard,24);
            LinearLayout r=hRow(); r.addView(categoryAvatar(cat));
            LinearLayout mid=new LinearLayout(this); mid.setOrientation(LinearLayout.VERTICAL);
            mid.addView(tv(tp.name,16,true,cText));
            String sub=tp.type+(cat!=null?" \u00b7 "+cat.name:"")+(acc!=null?" \u00b7 "+acc.name:"")
                +(tp.person.length()>0?" \u00b7 "+tp.person:"")+(tp.place.length()>0?" \u00b7 "+tp.place:"");
            mid.addView(tv(sub,13,false,cMuted));
            r.addView(mid,new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f));
            if(tp.amount>0&&acc!=null) r.addView(tv(money(acc.currency,tp.amount),15,true,cText));
            c.addView(r);
            c.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){ showTxDialog(null,tp.type,tp.goalId,tp); }});
            c.setOnLongClickListener(new View.OnLongClickListener(){ public boolean onLongClick(View v){ showTemplateDialog(tp); return true; }});
            content.addView(c);
        }
    }
    void showTemplateDialog(final Template existing){
        LinearLayout form=new LinearLayout(this); form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(dp(18),dp(8),dp(18),0);
        final EditText name=input("Template name (e.g. Breakfast)",existing!=null?existing.name:"",InputType.TYPE_CLASS_TEXT);
        form.addView(name);
        final String[] typeKeys={"income","expense","saving","transfer"};
        final String[] typeLabels={"Income","Expense","Saving","Transfer"};
        form.addView(tv("Type",13,true,cMuted));
        int selType=1;
        if(existing!=null) for(int i=0;i<4;i++) if(typeKeys[i].equals(existing.type)) selType=i;
        final Spinner typeSp=spinner(new ArrayList<String>(java.util.Arrays.asList(typeLabels)),selType);
        form.addView(typeSp);
        final EditText amt=input("Amount (optional, 0 = ask each time)",
            existing!=null&&existing.amount>0?String.valueOf(existing.amount):"",
            InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_FLAG_DECIMAL);
        form.addView(amt);
        final ArrayList<Category> allCats=new ArrayList<Category>(categories);
        ArrayList<String> catNames=new ArrayList<String>(); int selCat=0;
        for(int i=0;i<allCats.size();i++){ catNames.add(catEmoji(allCats.get(i))+"  "+allCats.get(i).name+" ("+allCats.get(i).type+")");
            if(existing!=null&&existing.categoryId==allCats.get(i).id) selCat=i; }
        form.addView(tv("Category",13,true,cMuted));
        final Spinner catSp=spinner(catNames,selCat); form.addView(catSp);
        ArrayList<String> accNames=new ArrayList<String>(); int selAcc=0;
        for(int i=0;i<accounts.size();i++){ accNames.add(accEmoji(accounts.get(i))+"  "+accounts.get(i).name+" ("+accounts.get(i).currency+")");
            if(existing!=null&&existing.accountId==accounts.get(i).id) selAcc=i; }
        form.addView(tv("Account",13,true,cMuted));
        final Spinner accSp=spinner(accNames,selAcc); form.addView(accSp);
        final EditText note=input("Name / title",existing!=null?existing.note:"",InputType.TYPE_CLASS_TEXT);
        form.addView(note);
        final EditText tplDesc=input("Description (optional)",
            existing!=null?(existing.description==null?"":existing.description):"",InputType.TYPE_CLASS_TEXT);
        form.addView(tplDesc);
        final EditText person=input("Person (optional)",existing!=null?existing.person:"",InputType.TYPE_CLASS_TEXT);
        form.addView(person);
        final EditText place=input("Place (optional)",existing!=null?existing.place:"",InputType.TYPE_CLASS_TEXT);
        form.addView(place);
        ScrollView sv=new ScrollView(this); sv.addView(form);
        AlertDialog.Builder b=builder().setTitle(existing!=null?"Edit template":"Add template").setView(sv)
            .setNegativeButton("Cancel",null)
            .setPositiveButton("Save",new DialogInterface.OnClickListener(){ public void onClick(DialogInterface d,int w){
                if(name.getText().toString().trim().length()==0){ toast("Enter a template name"); return; }
                double v=amt.getText().toString().trim().length()==0?0:evalExpr(amt.getText().toString());
                if(Double.isNaN(v)||v<0){ toast("Enter a valid amount"); return; }
                Template tp=existing!=null?existing:new Template();
                if(existing==null){ tp.id=nextId++; templates.add(tp); }
                tp.name=name.getText().toString().trim();
                tp.type=typeKeys[typeSp.getSelectedItemPosition()];
                tp.amount=Math.round(v*100.0)/100.0;
                tp.categoryId=allCats.get(catSp.getSelectedItemPosition()).id;
                tp.accountId=accounts.get(accSp.getSelectedItemPosition()).id;
                tp.note=note.getText().toString().trim();
                tp.description=tplDesc.getText().toString().trim();
                tp.person=person.getText().toString().trim();
                tp.place=place.getText().toString().trim();
                save(); show(screen); toast("Template saved");
            }});
        if(existing!=null) b.setNeutralButton("Delete",new DialogInterface.OnClickListener(){
            public void onClick(DialogInterface d,int w){
                templates.remove(existing); save(); show(screen); toast("Template deleted"); }});
        b.show();
    }

    // ---------- loans (lend & borrow) ----------
    // Creating/repaying a loan writes a transfer entry (balance only), so loans
    // never distort income/spending. Lending: money out; repayment received: in.
    // Borrowing: money in; repaying: out.
    Tx loanTransfer(Loan ln,double amount,boolean isRepay,String noteText){
        Category cat=findCategory("Transfer","transfer");
        if(cat==null) cat=addCategory("Transfer","transfer");
        Tx t=new Tx(); t.id=nextId++; t.type="transfer";
        t.amount=Math.round(amount*100.0)/100.0; t.categoryId=cat.id;
        t.accountId=ln.accountId; t.date=today(); t.time=nowTime(); t.note=noteText;
        t.person=ln.person; t.place=""; t.goalId=0;
        double effect=isRepay?Logic.loanRepayEffect(ln.direction,amount)
                             :Logic.loanCreateEffect(ln.direction,amount);
        t.fromAccountId=effect<0?ln.accountId:0;
        t.toAccountId=effect>0?ln.accountId:0;
        txs.add(t);
        ln.linkedTxIds=(ln.linkedTxIds.length()>0?ln.linkedTxIds+",":"")+t.id;
        return t;
    }
    void showLoans(){
        content.addView(screenHeader("Loans"));
        content.addView(tv("Money you lent or borrowed. Loans move your balance as transfers, so they never count as income or spending.",13,false,cMuted));
        addSpacer(content,10);
        Button add=btn("+ Add loan",cAccent,cOnAccent);
        add.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){ showLoanDialog(null); }});
        content.addView(add); addSpacer(content,12);
        if(loans.isEmpty()){
            LinearLayout c=card();
            c.addView(tv("No loans yet.",16,true,cText));
            c.addView(tv("Track money lent to family or friends, and money you borrowed, with repayments and remaining balance.",13,false,cMuted));
            content.addView(c);
        }
        for(final Loan ln:loans){
            double out=Logic.loanOutstanding(ln.amount,ln.repaid);
            boolean settled=out<=0;
            LinearLayout c=card(); makeTappable(c,cCard,24);
            LinearLayout r=hRow(); r.addView(avatar(ln.person,"lent".equals(ln.direction)?cIncome:cExpense));
            LinearLayout mid=new LinearLayout(this); mid.setOrientation(LinearLayout.VERTICAL);
            mid.addView(tv(("lent".equals(ln.direction)?"Lent to ":"Borrowed from ")+ln.person,16,true,cText));
            mid.addView(tv(money(ln.currency,ln.amount)+" \u00b7 repaid "+money(ln.currency,ln.repaid)
                +(ln.date.length()>0?" \u00b7 "+prettyDate(ln.date):""),13,false,cMuted));
            if(ln.note.length()>0) mid.addView(tv(ln.note,13,false,cMuted));
            r.addView(mid,new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f));
            r.addView(tv(settled?"Settled":money(ln.currency,out),16,true,settled?cIncome:cText));
            c.addView(r);
            c.addView(progress(ln.amount>0?ln.repaid/ln.amount:0,settled?cIncome:cAccent));
            if(!settled){
                LinearLayout br=hRow();
                Button repay=btn("Record repayment",cAccent,cOnAccent);
                repay.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){ showRepayDialog(ln); }});
                Button settle=btn("Settle full",cInput,cText);
                settle.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){
                    double due=Logic.loanOutstanding(ln.amount,ln.repaid);
                    ln.repaid=Logic.applyRepayment(ln.amount,ln.repaid,due);
                    loanTransfer(ln,due,true,("lent".equals(ln.direction)?"Loan repaid by ":"Loan repaid to ")+ln.person);
                    save(); show(screen); toast("Loan settled");
                }});
                LinearLayout.LayoutParams b1=new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f); b1.setMargins(0,0,dp(4),0);
                br.addView(repay,b1);
                LinearLayout.LayoutParams b2=new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f); b2.setMargins(dp(4),0,0,0);
                br.addView(settle,b2);
                c.addView(br);
            }
            c.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){ showLoanDialog(ln); }});
            c.setOnLongClickListener(new View.OnLongClickListener(){ public boolean onLongClick(View v){ showLoanDialog(ln); return true; }});
            content.addView(c);
        }
        content.addView(tv("Tap a loan to edit details or delete it. Deleting also removes its balance entries.",12,false,cMuted));
    }
    void showRepayDialog(final Loan ln){
        double due=Logic.loanOutstanding(ln.amount,ln.repaid);
        LinearLayout form=new LinearLayout(this); form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(dp(18),dp(8),dp(18),0);
        form.addView(tv("Outstanding: "+money(ln.currency,due),14,false,cMuted)); addSpacer(form,8);
        final EditText amt=input("Repayment amount",String.format(Locale.US,"%.2f",due),
            InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_FLAG_DECIMAL);
        form.addView(amt);
        builder().setTitle("Record repayment").setView(form)
            .setNegativeButton("Cancel",null)
            .setPositiveButton("Save",new DialogInterface.OnClickListener(){ public void onClick(DialogInterface d,int w){
                double v=evalExpr(amt.getText().toString());
                if(Double.isNaN(v)||v<=0){ toast("Enter a valid amount"); return; }
                double pay=Math.min(v,Logic.loanOutstanding(ln.amount,ln.repaid));
                ln.repaid=Logic.applyRepayment(ln.amount,ln.repaid,pay);
                loanTransfer(ln,pay,true,("lent".equals(ln.direction)?"Loan repaid by ":"Loan repaid to ")+ln.person);
                save(); show(screen); toast("Repayment recorded");
            }}).show();
    }
    void showLoanDialog(final Loan existing){
        LinearLayout form=new LinearLayout(this); form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(dp(18),dp(8),dp(18),0);
        final EditText person=input("Person name",existing!=null?existing.person:"",InputType.TYPE_CLASS_TEXT);
        form.addView(person);
        form.addView(tv("Direction",13,true,cMuted));
        final Spinner dirSp=spinner(new ArrayList<String>(java.util.Arrays.asList(
            new String[]{"I lent money","I borrowed money"})),
            existing!=null&&"borrowed".equals(existing.direction)?1:0);
        form.addView(dirSp);
        final EditText amt=input("Loan amount",existing!=null?String.valueOf(existing.amount):"",
            InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_FLAG_DECIMAL);
        form.addView(amt);
        ArrayList<String> accNames=new ArrayList<String>(); int selAcc=0;
        for(int i=0;i<accounts.size();i++){ accNames.add(accEmoji(accounts.get(i))+"  "+accounts.get(i).name+" ("+accounts.get(i).currency+")");
            if(existing!=null&&existing.accountId==accounts.get(i).id) selAcc=i; }
        form.addView(tv("Account (money moves from/to here)",13,true,cMuted));
        final Spinner accSp=spinner(accNames,selAcc); form.addView(accSp);
        final EditText note=input("Note (optional)",existing!=null?existing.note:"",InputType.TYPE_CLASS_TEXT);
        form.addView(note);
        if(existing!=null){
            dirSp.setEnabled(false); amt.setEnabled(false); accSp.setEnabled(false);
            form.addView(tv("Amount, direction and account are fixed after creation so balances stay correct. Delete and re-add to change them.",12,false,cMuted));
        }
        ScrollView sv=new ScrollView(this); sv.addView(form);
        AlertDialog.Builder b=builder().setTitle(existing!=null?"Edit loan":"Add loan").setView(sv)
            .setNegativeButton("Cancel",null)
            .setPositiveButton("Save",new DialogInterface.OnClickListener(){ public void onClick(DialogInterface d,int w){
                if(person.getText().toString().trim().length()==0){ toast("Enter the person's name"); return; }
                if(existing!=null){
                    existing.person=person.getText().toString().trim();
                    existing.note=note.getText().toString().trim();
                    save(); show(screen); toast("Loan updated"); return;
                }
                double v=evalExpr(amt.getText().toString());
                if(Double.isNaN(v)||v<=0){ toast("Enter a valid amount"); return; }
                Account acc=accounts.get(accSp.getSelectedItemPosition());
                Loan ln=new Loan(); ln.id=nextId++;
                ln.person=person.getText().toString().trim();
                ln.direction=dirSp.getSelectedItemPosition()==1?"borrowed":"lent";
                ln.amount=Math.round(v*100.0)/100.0; ln.repaid=0;
                ln.currency=acc.currency; ln.accountId=acc.id;
                ln.date=today(); ln.note=note.getText().toString().trim(); ln.linkedTxIds="";
                loans.add(ln);
                loanTransfer(ln,ln.amount,false,
                    ("lent".equals(ln.direction)?"Loan to ":"Loan from ")+ln.person);
                save(); show(screen); toast("Loan added");
            }});
        if(existing!=null) b.setNeutralButton("Delete",new DialogInterface.OnClickListener(){
            public void onClick(DialogInterface d,int w){
                builder().setTitle("Delete loan?")
                    .setMessage("The loan and its balance entries will be removed, restoring your balance as if it never happened.")
                    .setNegativeButton("Cancel",null)
                    .setPositiveButton("Delete",new DialogInterface.OnClickListener(){
                        public void onClick(DialogInterface d2,int w2){
                            java.util.HashSet<Long> ids=new java.util.HashSet<Long>();
                            for(String part:existing.linkedTxIds.split(","))
                                if(part.trim().length()>0) try{ ids.add(Long.parseLong(part.trim())); }catch(Exception ignored){}
                            ArrayList<Tx> keep=new ArrayList<Tx>();
                            for(Tx t:txs) if(!ids.contains(t.id)) keep.add(t);
                            txs.clear(); txs.addAll(keep);
                            loans.remove(existing);
                            save(); show(screen); toast("Loan deleted");
                        }}).show();
            }});
        b.show();
    }

    void showBudgets(){
        content.addView(screenHeader("Budgets"));
        Button add=btn("+ Add budget",cAccent,cOnAccent);
        add.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){ showBudgetDialog(null);} });
        content.addView(add); addSpacer(content,12);
        if(budgets.isEmpty()){ LinearLayout c=card(); c.addView(tv("No budgets yet. Add a weekly or monthly limit for a category like Food or Transport.",14,false,cMuted)); content.addView(c); }
        String[] wr=weekRange(); String t=today();
        for(final Budget bd:budgets){
            Category cat=categoryById(bd.categoryId);
            String from="weekly".equals(bd.period)?wr[0]:monthStart(t);
            String to="weekly".equals(bd.period)?wr[1]:monthEnd(t);
            double spent=0; for(Tx x:txs) if("expense".equals(x.type)&&x.categoryId==bd.categoryId&&bd.currency.equals(txCurrency(x))&&x.date.compareTo(from)>=0&&x.date.compareTo(to)<=0) spent+=x.amount;
            LinearLayout c=card();
            LinearLayout r=hRow(); r.addView(categoryAvatar(cat));
            LinearLayout mid=new LinearLayout(this); mid.setOrientation(LinearLayout.VERTICAL);
            mid.addView(tv(cat==null?"Budget":cat.name,16,true,cText));
            mid.addView(tv(("weekly".equals(bd.period)?"Weekly":"Monthly")+" · "+money(bd.currency,spent)+" of "+money(bd.currency,bd.amount),13,false,cMuted));
            r.addView(mid,new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f));
            c.addView(r);
            c.addView(progress(bd.amount>0?spent/bd.amount:0,spent>bd.amount?cExpense:cAccent));
            c.addView(tv(spent>bd.amount?"Over by "+money(bd.currency,spent-bd.amount):money(bd.currency,bd.amount-spent)+" left",13,true,spent>bd.amount?cExpense:cIncome));
            c.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){ showBudgetDialog(bd);} });
            c.setOnLongClickListener(new View.OnLongClickListener(){ public boolean onLongClick(View v){
                builder().setTitle("Delete budget?").setNegativeButton("Cancel",null)
                    .setPositiveButton("Delete",new DialogInterface.OnClickListener(){ public void onClick(DialogInterface d,int w){ budgets.remove(bd); save(); show(screen);} }).show();
                return true; }});
            content.addView(c);
        }
        content.addView(tv("Tap a budget to edit · long-press to delete",12,false,cMuted));
    }
    void showBudgetDialog(final Budget existing){
        LinearLayout form=new LinearLayout(this); form.setOrientation(LinearLayout.VERTICAL); form.setPadding(dp(18),dp(8),dp(18),0);
        final ArrayList<Category> expCats=new ArrayList<Category>(); ArrayList<String> names=new ArrayList<String>(); int sel=0;
        for(Category c:categories) if("expense".equals(c.type)){ if(existing!=null&&existing.categoryId==c.id) sel=expCats.size(); expCats.add(c); names.add(catEmoji(c)+"  "+c.name); }
        form.addView(tv("Category",13,true,cMuted));
        final Spinner catSp=spinner(names,sel); form.addView(catSp);
        final EditText amt=input("Budget amount",existing!=null?String.valueOf(existing.amount):"",InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_FLAG_DECIMAL);
        form.addView(amt);
        form.addView(tv("Currency",13,true,cMuted));
        final String[] curHolder={existing!=null?existing.currency:primaryCurrency};
        form.addView(currencyButton(curHolder,null));
        ArrayList<String> pers=new ArrayList<String>(); pers.add("Monthly"); pers.add("Weekly");
        form.addView(tv("Period",13,true,cMuted));
        final Spinner perSp=spinner(pers,existing!=null&&"weekly".equals(existing.period)?1:0); form.addView(perSp);
        builder().setTitle(existing!=null?"Edit budget":"Add budget").setView(form)
            .setNegativeButton("Cancel",null)
            .setPositiveButton("Save",new DialogInterface.OnClickListener(){ public void onClick(DialogInterface d,int w){
                double v=evalExpr(amt.getText().toString());
                if(Double.isNaN(v)||v<=0){ toast("Enter a valid amount"); return; }
                Budget bd=existing!=null?existing:new Budget();
                if(existing==null){ bd.id=nextId++; budgets.add(bd); }
                bd.categoryId=expCats.get(catSp.getSelectedItemPosition()).id; bd.amount=v;
                bd.currency=curHolder[0]; bd.period=perSp.getSelectedItemPosition()==1?"weekly":"monthly";
                save(); show(screen);
            }}).show();
    }

    double goalContributed(Goal g){ double s=0; for(Tx t:txs) if("saving".equals(t.type)&&t.goalId==g.id&&g.currency.equals(txCurrency(t))) s+=t.amount; return s; }
    void showGoals(){
        content.addView(screenHeader("Savings goals"));
        Button add=btn("+ Add savings goal",cAccent,cOnAccent);
        add.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){ showGoalDialog(null);} });
        content.addView(add); addSpacer(content,12);
        if(goals.isEmpty()){ LinearLayout c=card(); c.addView(tv("No goals yet. Add one — for example, your house fund — and link saving entries to it.",14,false,cMuted)); content.addView(c); }
        for(final Goal g:goals){
            double done=goalContributed(g); double left=Math.max(0,g.target-done);
            LinearLayout c=card();
            LinearLayout r=hRow(); r.addView(avatar(g.name,cSaving));
            LinearLayout mid=new LinearLayout(this); mid.setOrientation(LinearLayout.VERTICAL);
            mid.addView(tv(g.name,16,true,cText));
            mid.addView(tv(money(g.currency,done)+" of "+money(g.currency,g.target),13,false,cMuted));
            r.addView(mid,new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f));
            c.addView(r);
            c.addView(progress(g.target>0?done/g.target:0,cSaving));
            String guide;
            if(left<=0) guide="Goal reached. Well done!";
            else if(g.deadline!=null&&g.deadline.length()==10){
                long months=monthsUntil(g.deadline);
                guide=money(g.currency,left)+" to go · save about "+money(g.currency,left/Math.max(1,months))+"/month by "+prettyDate(g.deadline);
            } else guide=money(g.currency,left)+" to go";
            c.addView(tv(guide,13,false,cMuted));
            LinearLayout br=hRow();
            Button contrib=btn("Add saving",cSaving,Color.WHITE);
            contrib.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){ showTxDialog(null,"saving",g.id);} });
            Button edit=btn("Edit",cInput,cText);
            edit.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){ showGoalDialog(g);} });
            br.addView(contrib,new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f));
            br.addView(edit,new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f));
            c.addView(br);
            c.setOnLongClickListener(new View.OnLongClickListener(){ public boolean onLongClick(View v){
                builder().setTitle("Delete goal?").setMessage("Saving entries stay in your activity.")
                    .setNegativeButton("Cancel",null)
                    .setPositiveButton("Delete",new DialogInterface.OnClickListener(){ public void onClick(DialogInterface d,int w){ goals.remove(g); save(); show(screen);} }).show();
                return true; }});
            content.addView(c);
        }
        content.addView(tv("Long-press a goal to delete it",12,false,cMuted));
    }
    long monthsUntil(String deadline){
        try{
            Calendar now=Calendar.getInstance(); Calendar end=Calendar.getInstance();
            end.setTime(new SimpleDateFormat("yyyy-MM-dd",Locale.US).parse(deadline));
            long m=(end.get(Calendar.YEAR)-now.get(Calendar.YEAR))*12L+(end.get(Calendar.MONTH)-now.get(Calendar.MONTH));
            if(end.get(Calendar.DAY_OF_MONTH)>now.get(Calendar.DAY_OF_MONTH)) m++;
            return Math.max(1,m);
        }catch(Exception e){ return 1; }
    }
    void showGoalDialog(final Goal existing){
        LinearLayout form=new LinearLayout(this); form.setOrientation(LinearLayout.VERTICAL); form.setPadding(dp(18),dp(8),dp(18),0);
        final EditText name=input("Goal name (e.g. House Fund)",existing!=null?existing.name:"",InputType.TYPE_CLASS_TEXT); form.addView(name);
        final EditText target=input("Target amount",existing!=null?String.valueOf(existing.target):"",InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_FLAG_DECIMAL); form.addView(target);
        form.addView(tv("Currency",13,true,cMuted));
        final String[] curHolder={existing!=null?existing.currency:primaryCurrency};
        form.addView(currencyButton(curHolder,null));
        final String[] deadline={existing!=null?existing.deadline:""};
        final Button dateBtn=btn(deadline[0].length()==10?"Deadline: "+prettyDate(deadline[0]):"Set deadline (optional)",cInput,cText);
        dateBtn.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){
            Calendar c=Calendar.getInstance(); c.add(Calendar.MONTH,6);
            new DatePickerDialog(themedCtx(),new DatePickerDialog.OnDateSetListener(){
                public void onDateSet(DatePicker view,int y,int m,int d){ deadline[0]=String.format(Locale.US,"%04d-%02d-%02d",y,m+1,d); dateBtn.setText("Deadline: "+prettyDate(deadline[0])); }
            },c.get(Calendar.YEAR),c.get(Calendar.MONTH),c.get(Calendar.DAY_OF_MONTH)).show();
        }});
        form.addView(dateBtn);
        builder().setTitle(existing!=null?"Edit goal":"Add goal").setView(form)
            .setNegativeButton("Cancel",null)
            .setPositiveButton("Save",new DialogInterface.OnClickListener(){ public void onClick(DialogInterface d,int w){
                double v=evalExpr(target.getText().toString());
                if(name.getText().toString().trim().length()==0||Double.isNaN(v)||v<=0){ toast("Enter a name and valid target"); return; }
                Goal g=existing!=null?existing:new Goal();
                if(existing==null){ g.id=nextId++; goals.add(g); }
                g.name=name.getText().toString().trim(); g.target=v; g.currency=curHolder[0]; g.deadline=deadline[0];
                save(); show(screen);
            }}).show();
    }


    LinearLayout insightCard(String label,String glyph,String value,String sub,int valueColor){
        LinearLayout c=card();
        LinearLayout head=hRow();
        TextView g=tv(glyph,14,true,cBrown); g.setGravity(Gravity.CENTER);
        g.setBackground(roundBg(cPeach,10)); g.setLayoutParams(lpM(dp(32),dp(32),0,0,8,0));
        head.addView(g); head.addView(tv(label,14,true,cText));
        c.addView(head); addSpacer(c,8);
        c.addView(tv(value,22,true,valueColor));
        if(sub!=null&&sub.length()>0) c.addView(tv(sub,13,false,cMuted));
        return c;
    }
    void showReports(){
        content.addView(screenHeader("Reports"));
        if(reportMonth==null) reportMonth=curMonthKey();
        final String mk=reportMonth;
        String[] mr=monthRangeOf(mk); String mf=mr[0], mt=mr[1];
        String[] pr=monthRangeOf(monthKeyAdd(mk,-1));
        String cur=primaryCurrency, other=otherCurrency();

        // month chips
        HorizontalScrollView hsv=new HorizontalScrollView(this);
        hsv.setHorizontalScrollBarEnabled(false);
        rememberHScroll(hsv,"Reports:months");
        LinearLayout chipRow=hRow();
        for(int i=0;i<8;i++){
            final String k=monthKeyAdd(curMonthKey(),-i);
            boolean sel=k.equals(mk);
            Button chip=btn(monthLabel(k,true),sel?cAccent:(dark?0xFF4A3A28:0xFFF3E5B8),sel?cOnAccent:cBrown);
            chip.setTextSize(14); chip.setPadding(dp(18),dp(10),dp(18),dp(10));
            chip.setBackground(rippleBg(sel?cAccent:(dark?0xFF4A3A28:0xFFF3E5B8),18));
            LinearLayout.LayoutParams clp=new LinearLayout.LayoutParams(ViewGroup.LayoutParams.WRAP_CONTENT,ViewGroup.LayoutParams.WRAP_CONTENT);
            clp.setMargins(0,0,dp(8),0); chip.setLayoutParams(clp);
            chip.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){ reportMonth=k; show(screen); }});
            chipRow.addView(chip);
        }
        hsv.addView(chipRow);
        content.addView(hsv); addSpacer(content,14);

        LinearLayout balRow=hRow();
        balRow.addView(tv("Total balance",20,true,cAccent),new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f));
        balRow.addView(tv(money(cur,balanceAsOf(cur,mt)),18,true,cText));
        content.addView(balRow);
        for(String oc:otherCurrenciesInUse())
            content.addView(tv(oc+" "+money(oc,balanceAsOf(oc,mt)),13,false,cMuted));
        if(!otherCurrenciesInUse().isEmpty())
            content.addView(tv("Combined "+money(cur,combinedBalanceAsOf(mt)),13,true,cMuted));
        addSpacer(content,10);

        double inM=total("income",cur,mf,mt), outM=total("expense",cur,mf,mt), savM=total("saving",cur,mf,mt);
        double inP=total("income",cur,pr[0],pr[1]), outP=total("expense",cur,pr[0],pr[1]);
        LinearLayout ioRow=hRow();
        LinearLayout inCard=new LinearLayout(this); inCard.setOrientation(LinearLayout.VERTICAL);
        inCard.setPadding(dp(16),dp(14),dp(16),dp(14)); inCard.setElevation(dp(2));
        inCard.setBackground(roundBg(dark?0xFF1E3325:0xFFE4F0E2,24));
        LinearLayout ih=hRow();
        ih.addView(tv("\u25cf Income",15,true,cText),new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f));
        Double ipc=pctChange(inM,inP);
        TextView ipill=tv(pctText(ipc),12,true,ipc!=null&&ipc.doubleValue()<0?cExpense:cIncome);
        ipill.setBackground(roundBg(dark?0xFF2B1E17:0xFFFFFFFF,12)); ipill.setPadding(dp(8),dp(3),dp(8),dp(3));
        ih.addView(ipill); inCard.addView(ih); addSpacer(inCard,6);
        inCard.addView(tv(money(cur,inM),24,true,cText));
        inCard.addView(tv("was "+money(cur,inP),13,false,cMuted));
        LinearLayout.LayoutParams ilp=new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f); ilp.setMargins(0,0,dp(5),12);
        inCard.setLayoutParams(ilp); ioRow.addView(inCard);

        LinearLayout outCard=new LinearLayout(this); outCard.setOrientation(LinearLayout.VERTICAL);
        outCard.setPadding(dp(16),dp(14),dp(16),dp(14)); outCard.setElevation(dp(2));
        outCard.setBackground(roundBg(dark?0xFF3A2222:0xFFFBE3E0,24));
        LinearLayout oh=hRow();
        oh.addView(tv("\u25cf Expense",15,true,cText),new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f));
        Double opc=pctChange(outM,outP);
        TextView opill=tv(pctText(opc),12,true,opc!=null&&opc.doubleValue()>0?cExpense:cIncome);
        opill.setBackground(roundBg(dark?0xFF2B1E17:0xFFFFFFFF,12)); opill.setPadding(dp(8),dp(3),dp(8),dp(3));
        oh.addView(opill); outCard.addView(oh); addSpacer(outCard,6);
        outCard.addView(tv(money(cur,outM),24,true,cText));
        outCard.addView(tv("was "+money(cur,outP),13,false,cMuted));
        LinearLayout.LayoutParams olp=new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f); olp.setMargins(dp(5),0,0,12);
        outCard.setLayoutParams(olp); ioRow.addView(outCard);
        content.addView(ioRow);
        content.addView(tv("Saved this month: "+money(cur,savM)+"  \u00b7  "+money(other,total("saving",other,mf,mt)),13,false,cMuted));
        addSpacer(content,6);

        // quick insights
        int txCount=0,expCount=0; Tx largest=null;
        Map<String,Double> byDay=new HashMap<String,Double>();
        for(Tx x:txs) if(x.date.compareTo(mf)>=0&&x.date.compareTo(mt)<=0){
            if(!"transfer".equals(x.type)) txCount++;
            if("expense".equals(x.type)&&cur.equals(txCurrency(x))){
                expCount++;
                byDay.put(x.date,(byDay.containsKey(x.date)?byDay.get(x.date).doubleValue():0)+x.amount);
                if(largest==null||x.amount>largest.amount) largest=x;
            }
        }
        LinearLayout qh=hRow(); qh.setPadding(dp(2),dp(6),0,dp(8));
        qh.addView(tv("Quick Insights",18,true,cAccent),new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f));
        TextView countPill=tv(txCount+" Transactions",12,true,cMuted);
        countPill.setBackground(roundBg(cInput,12)); countPill.setPadding(dp(10),dp(4),dp(10),dp(4));
        qh.addView(countPill);
        content.addView(qh);
        double kept=inM-outM;
        double savingsRate=inM>0?kept/inM*100:0;
        int daysElapsed;
        if(mk.equals(curMonthKey())) daysElapsed=Calendar.getInstance().get(Calendar.DAY_OF_MONTH);
        else { Calendar cc=Calendar.getInstance();
            try{ cc.setTime(new SimpleDateFormat("yyyy-MM-dd",Locale.US).parse(mf)); }catch(Exception ignored){}
            daysElapsed=cc.getActualMaximum(Calendar.DAY_OF_MONTH); }
        String peakDay="\u2014"; double peakAmt=0;
        for(Map.Entry<String,Double> e:byDay.entrySet())
            if(e.getValue().doubleValue()>peakAmt){ peakAmt=e.getValue().doubleValue(); peakDay=e.getKey(); }
        String peakLabel=peakDay;
        try{ peakLabel=new SimpleDateFormat("EEE, MMM d",Locale.US).format(
            new SimpleDateFormat("yyyy-MM-dd",Locale.US).parse(peakDay)); }catch(Exception ignored){}
        LinearLayout grid1=hRow();
        LinearLayout ic1=insightCard("Savings Rate","\u25a3",
            (savingsRate>=0?"+":"")+String.format(Locale.US,"%.1f%%",savingsRate),
            (kept>=0?"+ ":"")+money(cur,kept),savingsRate>=0?cIncome:cExpense);
        LinearLayout.LayoutParams g1=new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f); g1.setMargins(0,0,dp(5),12);
        ic1.setLayoutParams(g1); grid1.addView(ic1);
        LinearLayout ic2=insightCard("Avg. Daily","\u25a6",
            money(cur,daysElapsed>0?outM/daysElapsed:0),
            String.format(Locale.US,"%.1f per day",daysElapsed>0?(double)expCount/daysElapsed:0),cText);
        LinearLayout.LayoutParams g2=new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f); g2.setMargins(dp(5),0,0,12);
        ic2.setLayoutParams(g2); grid1.addView(ic2);
        content.addView(grid1);
        LinearLayout grid2=hRow();
        LinearLayout ic3=insightCard("Average Transaction","\u25a6",
            money(cur,expCount>0?outM/expCount:0),expCount+" Expense",cText);
        LinearLayout.LayoutParams g3=new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f); g3.setMargins(0,0,dp(5),12);
        ic3.setLayoutParams(g3); grid2.addView(ic3);
        LinearLayout ic4=insightCard("Peak Spending Day","\u2197",peakLabel,
            peakAmt>0?money(cur,peakAmt):"",cText);
        LinearLayout.LayoutParams g4=new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f); g4.setMargins(dp(5),0,0,12);
        ic4.setLayoutParams(g4); grid2.addView(ic4);
        content.addView(grid2);

        // top category + largest expense
        ArrayList<Map.Entry<String,Double>> cats=catSpending(cur,mf,mt);
        if(!cats.isEmpty()){
            Map.Entry<String,Double> top=cats.get(0);
            LinearLayout tc=card();
            LinearLayout r=hRow(); r.addView(categoryAvatar(categoryByName(top.getKey())));
            LinearLayout mid=new LinearLayout(this); mid.setOrientation(LinearLayout.VERTICAL);
            mid.addView(tv("Top Category",13,false,cMuted));
            mid.addView(tv(top.getKey(),17,true,cText));
            r.addView(mid,new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f));
            LinearLayout right=new LinearLayout(this); right.setOrientation(LinearLayout.VERTICAL);
            right.setGravity(Gravity.END);
            TextView amt=tv(money(cur,top.getValue().doubleValue()),16,true,cText); amt.setGravity(Gravity.END);
            right.addView(amt);
            double share=outM>0?top.getValue().doubleValue()/outM*100:0;
            TextView sharePill=tv(String.format(Locale.US,"%.1f%%",share),12,true,cSaving);
            sharePill.setBackground(roundBg(dark?0xFF2E2A4A:0xFFE3E8FF,10));
            sharePill.setPadding(dp(8),dp(3),dp(8),dp(3)); sharePill.setGravity(Gravity.END);
            right.addView(sharePill);
            r.addView(right); tc.addView(r);
            makeTappable(tc,cCard,24);
            final Category repTopCat=categoryByName(top.getKey());
            tc.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){
                openCategoryDetail(repTopCat); }});
            content.addView(tc);
        }
        if(largest!=null){
            Category lc=categoryById(largest.categoryId);
            LinearLayout lcCard=card();
            LinearLayout r=hRow(); r.addView(categoryAvatar(lc));
            LinearLayout mid=new LinearLayout(this); mid.setOrientation(LinearLayout.VERTICAL);
            mid.addView(tv("Largest Expense",13,false,cMuted));
            mid.addView(tv(largest.note!=null&&largest.note.length()>0?largest.note:(lc==null?"Expense":lc.name),17,true,cText));
            mid.addView(tv(prettyDate(largest.date),12,false,cMuted));
            r.addView(mid,new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f));
            r.addView(tv(money(cur,largest.amount),16,true,cExpense));
            lcCard.addView(r);
            makeTappable(lcCard,cCard,24);
            final Tx largestTx=largest;
            lcCard.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){
                showTxActionSheet(largestTx); }});
            content.addView(lcCard);
        }

        // category breakdown
        LinearLayout br=card(); br.addView(tv("Where money went",16,true,cText)); addSpacer(br,8);
        if(cats.isEmpty()) br.addView(tv("No expenses in "+monthLabel(mk,true)+".",14,false,cMuted));
        else {
            ArrayList<Double> vals=new ArrayList<Double>(); ArrayList<Integer> cols=new ArrayList<Integer>();
            double otherSum=0;
            for(int i=0;i<cats.size();i++){
                if(i<5){ vals.add(cats.get(i).getValue()); cols.add(Integer.valueOf(colorForCatName(cats.get(i).getKey()))); }
                else otherSum+=cats.get(i).getValue().doubleValue();
            }
            if(otherSum>0){ vals.add(Double.valueOf(otherSum)); cols.add(Integer.valueOf(0xFFADB5BD)); }
            LinearLayout donutRow=hRow();
            donutRow.addView(new DonutView(vals,cols),
                new LinearLayout.LayoutParams(dp(132),dp(132)));
            LinearLayout legend=new LinearLayout(MainActivity.this);
            legend.setOrientation(LinearLayout.VERTICAL); legend.setPadding(dp(14),0,0,0);
            for(int i=0;i<Math.min(4,cats.size());i++){
                Map.Entry<String,Double> e=cats.get(i);
                LinearLayout r=hRow();
                r.addView(tv("\u25cf",12,false,colorForCatName(e.getKey())));
                double share=outM>0?e.getValue().doubleValue()/outM*100:0;
                r.addView(tv("  "+catEmoji(categoryByName(e.getKey()))+" "+e.getKey()+"  "+String.format(Locale.US,"%.0f%%",share),13,false,cText));
                r.setPadding(dp(6),dp(6),dp(6),dp(6));
                makeTappable(r,Color.TRANSPARENT,10);
                final Category legendCat=categoryByName(e.getKey());
                r.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){
                    openCategoryDetail(legendCat); }});
                legend.addView(r); addSpacer(legend,4);
            }
            donutRow.addView(legend,new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f));
            br.addView(donutRow); addSpacer(br,10);
            br.addView(new SegmentedBarView(vals,cols),
                new LinearLayout.LayoutParams(ViewGroup.LayoutParams.MATCH_PARENT,dp(52)));
            addSpacer(br,10);
            double max=cats.get(0).getValue().doubleValue();
            for(Map.Entry<String,Double> e:cats){
                LinearLayout r=hRow();
                r.addView(tv("\u25cf",12,false,colorForCatName(e.getKey())));
                r.addView(tv("  "+catEmoji(categoryByName(e.getKey()))+" "+e.getKey(),14,false,cText),new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f));
                r.addView(tv(money(cur,e.getValue().doubleValue()),14,true,cText));
                r.setPadding(dp(6),dp(8),dp(6),dp(4));
                makeTappable(r,Color.TRANSPARENT,12);
                final Category rankedCat=categoryByName(e.getKey());
                r.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){
                    openCategoryDetail(rankedCat); }});
                br.addView(r); br.addView(progress(max>0?e.getValue().doubleValue()/max:0,colorForCatName(e.getKey())));
            }
        }
        for(String oc:otherCurrenciesInUse()){
            double otherOut=total("expense",oc,mf,mt);
            if(otherOut>0) br.addView(tv(oc+" expenses: "+money(oc,otherOut),13,false,cMuted));
        }
        content.addView(br);

        // category movers vs previous month
        ArrayList<Map.Entry<String,Double>> prevCats2=catSpending(cur,pr[0],pr[1]);
        Map<String,Double> prevMap2=new HashMap<String,Double>();
        for(Map.Entry<String,Double> e:prevCats2) prevMap2.put(e.getKey(),e.getValue());
        ArrayList<Map.Entry<String,Double>> movers2=new ArrayList<Map.Entry<String,Double>>();
        java.util.HashSet<String> moverSeen=new java.util.HashSet<String>();
        for(Map.Entry<String,Double> e:cats){
            double prev=prevMap2.containsKey(e.getKey())?prevMap2.get(e.getKey()).doubleValue():0;
            movers2.add(new java.util.AbstractMap.SimpleEntry<String,Double>(e.getKey(),
                Double.valueOf(e.getValue().doubleValue()-prev)));
            moverSeen.add(e.getKey());
        }
        for(Map.Entry<String,Double> e:prevCats2) if(!moverSeen.contains(e.getKey()))
            movers2.add(new java.util.AbstractMap.SimpleEntry<String,Double>(e.getKey(),
                Double.valueOf(-e.getValue().doubleValue())));
        Collections.sort(movers2,new Comparator<Map.Entry<String,Double>>(){
            public int compare(Map.Entry<String,Double> a,Map.Entry<String,Double> b){
                return Double.compare(Math.abs(b.getValue()),Math.abs(a.getValue())); }});
        LinearLayout mv=card(); mv.addView(tv("Category movers",16,true,cText));
        mv.addView(tv("Change vs "+monthLabel(monthKeyAdd(mk,-1),true),12,false,cMuted));
        addSpacer(mv,8);
        int shownMv=0;
        for(Map.Entry<String,Double> e:movers2){
            if(Math.abs(e.getValue().doubleValue())<1||shownMv>=5) continue;
            LinearLayout r=hRow();
            r.addView(tv("\u25cf",12,false,colorForCatName(e.getKey())));
            r.addView(tv("  "+catEmoji(categoryByName(e.getKey()))+" "+e.getKey(),14,false,cText),
                new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f));
            double d=e.getValue().doubleValue();
            r.addView(tv((d>0?"\u2197 +":"\u2198 \u2212")+money(cur,Math.abs(d)),14,true,d>0?cExpense:cIncome));
            r.setPadding(dp(6),dp(6),dp(6),dp(6));
            makeTappable(r,Color.TRANSPARENT,12);
            final Category mvCat=categoryByName(e.getKey());
            r.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){
                openCategoryDetail(mvCat); }});
            mv.addView(r); addSpacer(mv,6); shownMv++;
        }
        if(shownMv==0) mv.addView(tv("No big changes vs last month.",13,false,cMuted));
        content.addView(mv);

        // trend last 6 months
        LinearLayout tr=card(); tr.addView(tv("Spending trend",16,true,cText)); addSpacer(tr,8);
        double maxV=0; ArrayList<Double> tvals=new ArrayList<Double>(); ArrayList<String> tlabels=new ArrayList<String>();
        for(int i=5;i>=0;i--){
            String k=monthKeyAdd(mk,-i); String[] rr=monthRangeOf(k);
            double v=total("expense",cur,rr[0],rr[1]); tvals.add(Double.valueOf(v)); tlabels.add(monthLabel(k,true));
            if(v>maxV) maxV=v;
        }
        for(int i=0;i<tvals.size();i++){
            LinearLayout r=hRow();
            r.addView(tv(tlabels.get(i),13,false,cMuted),new LinearLayout.LayoutParams(dp(76),ViewGroup.LayoutParams.WRAP_CONTENT));
            r.addView(tv(money(cur,tvals.get(i).doubleValue()),13,false,cText));
            tr.addView(r); tr.addView(progress(maxV>0?tvals.get(i).doubleValue()/maxV:0,cAccent));
        }
        content.addView(tr);

        // period totals (week/month/year still accessible)
        content.addView(sectionTitle("Totals by period"));
        LinearLayout seg=hRow();
        for(final String p:new String[]{"Week","Month","Year"}){
            boolean sel=p.equals(reportPeriod);
            Button b=btn(p,sel?cAccent:cInput,sel?cOnAccent:cMuted);
            b.setBackground(rippleBg(sel?cAccent:cInput,14));
            b.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){ reportPeriod=p; show(screen); }});
            LinearLayout.LayoutParams slp=new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f);
            slp.setMargins(0,0,dp(4),0);
            seg.addView(b,slp);
        }
        content.addView(seg); addSpacer(content,12);
        String t=today(); String from,to;
        if("Week".equals(reportPeriod)){ String[] wr=weekRange(); from=wr[0]; to=wr[1]; }
        else if("Year".equals(reportPeriod)){ from=t.substring(0,4)+"-01-01"; to=t.substring(0,4)+"-12-31"; }
        else { from=monthStart(t); to=monthEnd(t); }
        content.addView(totalsCard(reportPeriod+" totals",from,to));
    }


    void showProfileSheet(){
        final Dialog dialog=new Dialog(this);
        dialog.requestWindowFeature(Window.FEATURE_NO_TITLE);
        LinearLayout sheet=new LinearLayout(this); sheet.setOrientation(LinearLayout.VERTICAL);
        sheet.setPadding(dp(20),dp(14),dp(20),dp(24));
        GradientDrawable bg=new GradientDrawable(); bg.setColor(cBg);
        bg.setCornerRadii(new float[]{dp(28),dp(28),dp(28),dp(28),0,0,0,0});
        sheet.setBackground(bg);
        LinearLayout top=hRow();
        top.addView(new View(this),new LinearLayout.LayoutParams(0,1,1f));
        Button close=btn("\u2715",Color.TRANSPARENT,cText); close.setTextSize(18);
        close.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){ dialog.dismiss(); }});
        top.addView(close); sheet.addView(top);

        // profile card
        LinearLayout prof=new LinearLayout(this); prof.setOrientation(LinearLayout.HORIZONTAL);
        prof.setGravity(Gravity.CENTER_VERTICAL); prof.setPadding(dp(16),dp(14),dp(16),dp(14));
        prof.setElevation(dp(2)); makeTappable(prof,cCard,24);
        FrameLayout avWrap=new FrameLayout(this);
        View av=profileAvatarView(72); av.setLayoutParams(lpM(dp(72),dp(72),0,0,0,0));
        avWrap.addView(av);
        TextView pencil=tv("\u270e",13,true,cBrown); pencil.setGravity(Gravity.CENTER);
        pencil.setBackground(roundBg(cPeach,12));
        FrameLayout.LayoutParams pp=new FrameLayout.LayoutParams(dp(26),dp(26));
        pp.gravity=Gravity.BOTTOM|Gravity.END; pencil.setLayoutParams(pp);
        avWrap.addView(pencil);
        prof.addView(avWrap);
        LinearLayout pmid=new LinearLayout(this); pmid.setOrientation(LinearLayout.VERTICAL);
        pmid.setPadding(dp(14),0,0,0);
        pmid.addView(tv(profileName,22,true,cText));
        pmid.addView(tv(Currencies.name(primaryCurrency)+" \u00b7 "+primaryCurrency,14,false,cMuted));
        prof.addView(pmid,new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f));
        TextView chev=tv("\u25be",18,true,cBrown); chev.setGravity(Gravity.CENTER);
        chev.setBackground(roundBg(cPeach,16)); chev.setLayoutParams(lpM(dp(40),dp(40),0,0,0,0));
        prof.addView(chev);
        prof.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){
            dialog.dismiss(); openSettings("profile"); }});
        sheet.addView(prof); addSpacer(sheet,16);

        // theme segmented
        LinearLayout themeSeg=hRow();
        final String[] themeKeys={"system","light","dark"};
        final String[] themeLabels={"System","Light","Dark"};
        for(int i=0;i<3;i++){
            final String key=themeKeys[i];
            boolean sel=key.equals(themePref);
            Button b=btn(themeLabels[i],sel?cAccent:cInput,sel?cOnAccent:cMuted);
            b.setTextSize(15); b.setPadding(dp(6),dp(13),dp(6),dp(13));
            b.setBackground(rippleBg(sel?cAccent:cInput,18));
            b.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){
                if(!key.equals(themePref)){ themePref=key; save(); dialog.dismiss(); recreate(); }
            }});
            LinearLayout.LayoutParams tlp=new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f);
            tlp.setMargins(i==0?0:dp(4),0,i==2?0:dp(4),0);
            themeSeg.addView(b,tlp);
        }
        sheet.addView(themeSeg); addSpacer(sheet,18);
        sheet.addView(tv("Shortcuts",18,true,cText)); addSpacer(sheet,10);

        // shortcuts (chosen in Settings > Profile shortcuts)
        ArrayList<String[]> shortcutList=new ArrayList<String[]>();
        if(prefScHide) shortcutList.add(new String[]{hideAmounts?"Show amounts":"Hide amounts","\u25ce","hide"});
        if(prefScBackup) shortcutList.add(new String[]{"Data & Backup","\u21c4","backup"});
        if(prefScExport) shortcutList.add(new String[]{"Export","\u2197","export"});
        if(prefScCustomize) shortcutList.add(new String[]{"Customize","\u2630","customize"});
        if(shortcutList.isEmpty()){
            sheet.addView(tv("No shortcuts chosen. Turn some on in Settings \u2192 Profile shortcuts.",13,false,cMuted));
            addSpacer(sheet,10);
        }
        for(int i=0;i<shortcutList.size();i+=2){
            LinearLayout r=hRow();
            for(int col=0;col<2;col++){
                int idx=i+col;
                if(idx>=shortcutList.size()){
                    r.addView(new View(this),new LinearLayout.LayoutParams(0,1,1f));
                    continue;
                }
                final String action=shortcutList.get(idx)[2];
                LinearLayout tile=new LinearLayout(this); tile.setOrientation(LinearLayout.VERTICAL);
                tile.setPadding(dp(16),dp(14),dp(16),dp(14)); tile.setElevation(dp(1));
                makeTappable(tile,cCard,20);
                tile.addView(tv(shortcutList.get(idx)[1],20,true,cAccent));
                addSpacer(tile,10);
                tile.addView(tv(shortcutList.get(idx)[0],16,true,cText));
                tile.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){
                    dialog.dismiss();
                    if("hide".equals(action)){ hideAmounts=!hideAmounts; save(); show(screen); }
                    else if("backup".equals(action)){ openSettings("data"); }
                    else if("export".equals(action)){ shareCsv(); }
                    else openSettings("customize");
                }});
                LinearLayout.LayoutParams tlp=new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f);
                tlp.setMargins(col==0?0:dp(5),0,col==0?dp(5):0,10);
                tile.setLayoutParams(tlp);
                r.addView(tile);
            }
            sheet.addView(r);
        }
        LinearLayout settingsRow=new LinearLayout(this); settingsRow.setOrientation(LinearLayout.HORIZONTAL);
        settingsRow.setGravity(Gravity.CENTER_VERTICAL); settingsRow.setPadding(dp(18),dp(16),dp(18),dp(16));
        settingsRow.setElevation(dp(1)); makeTappable(settingsRow,cCard,20);
        settingsRow.addView(tv("\u2699",20,true,cText));
        settingsRow.addView(tv("   Settings",17,true,cText));
        settingsRow.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){
            dialog.dismiss(); openSettings(null); }});
        if(prefScSettings) sheet.addView(settingsRow);

        dialog.setContentView(sheet);
        Window w=dialog.getWindow();
        if(w!=null){
            w.setBackgroundDrawable(new ColorDrawable(Color.TRANSPARENT));
            w.setLayout(ViewGroup.LayoutParams.MATCH_PARENT,ViewGroup.LayoutParams.WRAP_CONTENT);
            w.setGravity(Gravity.BOTTOM);
            w.setDimAmount(0.45f);
            w.setWindowAnimations(R.style.SheetAnimation);
        }
        dialog.show();
    }
    void showCustomizeDialog(){
        LinearLayout form=new LinearLayout(this); form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(dp(18),dp(8),dp(18),dp(6));
        form.addView(tv("Main currency",14,true,cText));
        form.addView(tv("Your preferred currency, shown big on Home and Reports.",12,false,cMuted));
        addSpacer(form,8);
        final AlertDialog[] holder=new AlertDialog[1];
        final String[] mainHolder={primaryCurrency};
        form.addView(currencyButton(mainHolder,new Runnable(){ public void run(){
            primaryCurrency=mainHolder[0]; save();
            if(holder[0]!=null) holder[0].dismiss();
            show(screen); toast("Main currency: "+Currencies.label(primaryCurrency));
        }}));
        addSpacer(form,14);
        form.addView(tv("Accent colour",14,true,cText));
        form.addView(tv("Changes highlights, buttons and the balance card tint.",12,false,cMuted));
        addSpacer(form,8);
        LinearLayout accRow=hRow();
        String[][] accents={{"peach","Peach"},{"teal","Teal"},{"blue","Blue"},{"purple","Purple"}};
        int[] accCols={0xFFFAD9C8,0xFFD3F2EC,0xFFDCE4FF,0xFFE9E2FF};
        for(int i=0;i<accents.length;i++){
            final String key=accents[i][0];
            boolean sel=key.equals(accentPref);
            Button b=btn((sel?"\u2713 ":"")+accents[i][1],accCols[i],0xFF3B2318);
            b.setTextSize(13); b.setPadding(dp(4),dp(10),dp(4),dp(10));
            b.setBackground(rippleBg(accCols[i],14));
            b.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){
                accentPref=key; save();
                if(holder[0]!=null) holder[0].dismiss();
                recreate();
            }});
            LinearLayout.LayoutParams alp=new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f);
            alp.setMargins(i==0?0:dp(4),0,i==accents.length-1?0:dp(4),0);
            accRow.addView(b,alp);
        }
        form.addView(accRow); addSpacer(form,14);
        String[][] links={{"Accounts","Accounts"},{"Budgets","Budgets"},{"Savings goals","Goals"},{"Templates","Templates"},{"Loans","Loans"},{"Categories, exchange rate & more","Settings:manage"}};
        for(final String[] link:links){
            Button b=btn(link[0],cInput,cText);
            b.setGravity(Gravity.START|Gravity.CENTER_VERTICAL); b.setPadding(dp(14),dp(12),dp(14),dp(12));
            b.setBackground(rippleBg(cInput,14));
            b.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){
                if(holder[0]!=null) holder[0].dismiss();
                if(link[1].startsWith("Settings:")) openSettings(link[1].substring(9));
                else { screen=link[1]; show(screen); }
            }});
            form.addView(b); addSpacer(form,8);
        }
        holder[0]=builder().setTitle("Customize").setView(form)
            .setNegativeButton("Close",null).show();
    }

    void openSettings(String section){
        navStack.clear();
        navDirection=section!=null?1:0;
        settingsSection=section;
        screen="Settings";
        show(screen);
    }
    LinearLayout settingsHeader(String title,final boolean toHub){
        LinearLayout h=hRow(); h.setPadding(0,dp(4),0,dp(14));
        Button back=btn("\u2190",Color.TRANSPARENT,cText);
        back.setTextSize(24); back.setPadding(dp(4),dp(2),dp(14),dp(2));
        back.setContentDescription(toHub?"Back to Settings":"Back");
        back.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){
            navDirection=-1;
            if(toHub){ settingsSection=null; show("Settings"); }
            else { settingsSection=null; navStack.clear(); show("Home"); }
        }});
        h.addView(back);
        TextView titleV=tv(title,26,true,cText);
        titleV.setMaxLines(1); titleV.setEllipsize(android.text.TextUtils.TruncateAt.END);
        h.addView(titleV,new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f));
        // Sticky: header lives above the scroll area and stays visible
        // while the Settings list scrolls underneath it.
        if(stickyHeader!=null){
            stickyHeader.removeAllViews();
            stickyHeader.setBackgroundColor(cBg);
            stickyHeader.addView(h);
            stickyHeader.setVisibility(View.VISIBLE);
            View spacer=new View(this);
            spacer.setLayoutParams(new LinearLayout.LayoutParams(1,dp(2)));
            LinearLayout wrap=new LinearLayout(this);
            wrap.addView(spacer);
            return wrap;
        }
        return h;
    }
    interface BoolSetter { void set(boolean v); }
    interface StrSetter { void set(String v); }
    void toggleRow(LinearLayout parent,String title,String subtitle,boolean checked,
                   final BoolSetter setter,final boolean refresh){
        LinearLayout r=hRow(); r.setPadding(0,dp(8),0,dp(8));
        LinearLayout mid=new LinearLayout(this); mid.setOrientation(LinearLayout.VERTICAL);
        mid.addView(tv(title,15,true,cText));
        if(subtitle!=null&&subtitle.length()>0) mid.addView(tv(subtitle,12,false,cMuted));
        r.addView(mid,new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f));
        final boolean[] state={checked};
        final Button pill=btn(state[0]?"On":"Off",state[0]?cAccent:cInput,state[0]?cOnAccent:cMuted);
        pill.setTextSize(13); pill.setPadding(dp(16),dp(7),dp(16),dp(7));
        pill.setBackground(rippleBg(state[0]?cAccent:cInput,16));
        pill.setContentDescription(title+(state[0]?" on":" off"));
        pill.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){
            state[0]=!state[0];
            setter.set(state[0]);
            save();
            if(refresh) show(screen);
            else {
                pill.setText(state[0]?"On":"Off");
                pill.setTextColor(state[0]?cOnAccent:cMuted);
                pill.setBackground(rippleBg(state[0]?cAccent:cInput,16));
                pill.setContentDescription(title+(state[0]?" on":" off"));
                buildNav();
            }
        }});
        r.addView(pill);
        parent.addView(r);
    }
    void choiceSeg(LinearLayout parent,String[] keys,String[] labels,String current,
                   final StrSetter setter){
        LinearLayout row=hRow();
        for(int i=0;i<keys.length;i++){
            final String key=keys[i];
            boolean sel=key.equals(current);
            Button b=btn(labels[i],sel?cAccent:cInput,sel?cOnAccent:cMuted);
            b.setTextSize(13); b.setPadding(dp(4),dp(10),dp(4),dp(10));
            b.setBackground(rippleBg(sel?cAccent:cInput,14));
            b.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){
                setter.set(key); save(); show(screen);
            }});
            LinearLayout.LayoutParams lp=new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f);
            lp.setMargins(i==0?0:dp(4),0,i==keys.length-1?0:dp(4),0);
            row.addView(b,lp);
        }
        parent.addView(row);
    }
    LinearLayout settingsGroup(){
        LinearLayout g=new LinearLayout(this); g.setOrientation(LinearLayout.VERTICAL);
        GradientDrawable bg=roundBg(cCard,24); bg.setStroke(dp(1),cBorder);
        g.setBackground(bg); g.setElevation(dp(2));
        g.setLayoutParams(lpM(ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,0,0,0,14));
        return g;
    }
    void hubRow(LinearLayout group,String glyph,int tileColor,String title,String subtitle,
                final String section,boolean last){
        LinearLayout r=hRow(); r.setPadding(dp(14),dp(13),dp(10),dp(13));
        makeTappable(r,Color.TRANSPARENT,0);
        TextView tile=tv(glyph,19,true,dark?mixColor(tileColor,Color.WHITE,0.45f)
            :mixColor(tileColor,Color.BLACK,0.35f));
        tile.setGravity(Gravity.CENTER);
        tile.setBackground(roundBg(dark?mixColor(tileColor,0xFF1D1410,0.68f)
            :mixColor(tileColor,Color.WHITE,0.72f),14));
        tile.setLayoutParams(lpM(dp(48),dp(48),0,0,14,0));
        r.addView(tile);
        LinearLayout mid=new LinearLayout(this); mid.setOrientation(LinearLayout.VERTICAL);
        mid.addView(tv(title,16,true,cText));
        TextView sub=tv(subtitle,13,false,cMuted); sub.setMaxLines(2);
        mid.addView(sub);
        r.addView(mid,new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f));
        r.addView(tv("\u203a",22,true,cMuted));
        r.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){
            navDirection=1; settingsSection=section; screen="Settings"; show(screen); }});
        group.addView(r);
        if(!last){
            View div=new View(this);
            div.setBackgroundColor(cBorder);
            div.setLayoutParams(lpM(ViewGroup.LayoutParams.MATCH_PARENT,1,dp(76),0,dp(14),0));
            group.addView(div);
        }
    }
    void showSettings(){
        if(settingsSection==null) showSettingsHub();
        else if("profile".equals(settingsSection)) showSettingsProfile();
        else if("customize".equals(settingsSection)) showSettingsCustomize();
        else if("currency".equals(settingsSection)) showSettingsCurrency();
        else if("entry".equals(settingsSection)) showSettingsEntry();
        else if("navigation".equals(settingsSection)) showSettingsNavigation();
        else if("home".equals(settingsSection)) showSettingsHome();
        else if("shortcuts".equals(settingsSection)) showSettingsShortcuts();
        else if("icons".equals(settingsSection)) showSettingsIcons();
        else if("rowlayout".equals(settingsSection)) showSettingsRowLayout();
        else if("reorder".equals(settingsSection)) showSettingsReorder();
        else if("manage".equals(settingsSection)) showSettingsManage();
        else if("data".equals(settingsSection)) showSettingsData();
        else if("privacy".equals(settingsSection)) showSettingsPrivacy();
        else if("about".equals(settingsSection)) showSettingsAbout();
        else { settingsSection=null; showSettingsHub(); }
    }
    void showSettingsHub(){
        content.addView(settingsHeader("Settings",false));
        // profile card
        LinearLayout prof=hRow(); prof.setPadding(dp(16),dp(14),dp(16),dp(14));
        prof.setElevation(dp(2)); makeTappable(prof,cCard,24);
        prof.setLayoutParams(lpM(ViewGroup.LayoutParams.MATCH_PARENT,
            ViewGroup.LayoutParams.WRAP_CONTENT,0,0,0,14));
        View pav=profileAvatarView(56);
        pav.setLayoutParams(lpM(dp(56),dp(56),0,0,14,0));
        prof.addView(pav);
        LinearLayout pmid=new LinearLayout(this); pmid.setOrientation(LinearLayout.VERTICAL);
        pmid.addView(tv(profileName,19,true,cText));
        pmid.addView(tv("Currency: "+primaryCurrency,14,false,cMuted));
        prof.addView(pmid,new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f));
        prof.addView(tv("\u203a",22,true,cMuted));
        prof.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){
            openSettings("profile"); }});
        content.addView(prof);

        LinearLayout g1=settingsGroup();
        hubRow(g1,"\u2637",0xFFE64980,"Customize","Theme, accent colour and appearance","customize",false);
        hubRow(g1,symbol(primaryCurrency),0xFFF08C00,"Currency & Formats","Main currency, exchange rates and number formats","currency",false);
        hubRow(g1,"\u270e",0xFF1971C2,"Entry & Suggestions","Autofill suggestions from your history","entry",false);
        hubRow(g1,"\u25ad",0xFF4C6EF5,"Navigation bar","Choose and reorder destinations","navigation",false);
        hubRow(g1,"\u2302",0xFF0CA678,"Home Screen","Choose which overview cards appear","home",false);
        hubRow(g1,"\u25a6",0xFFF59F00,"Profile shortcuts","Choose shortcuts in the profile menu","shortcuts",false);
        hubRow(g1,"\u25e7",0xFFE8B400,"Icons & Visuals","Icon shape and size","icons",false);
        hubRow(g1,"\u2630",0xFF7048E8,"Transaction Row Layout","Choose what appears in transaction rows","rowlayout",true);
        content.addView(g1);

        LinearLayout g2=settingsGroup();
        hubRow(g2,"\u2261",0xFF94A312,"Reorder accounts","Order used in Accounts, Home and entry chips","reorder",false);
        hubRow(g2,"\u25a4",0xFF1098AD,"Manage","Accounts, categories, budgets, goals, templates, loans","manage",false);
        hubRow(g2,"\u21c4",0xFF1E9E57,"Data & Backup","Backup, restore, import and export","data",false);
        hubRow(g2,"\u25ce",0xFFD64545,"Privacy",hideAmounts?"Amounts are hidden":"Hide amounts","privacy",false);
        hubRow(g2,"\u24d8",0xFF9C6644,"About","Hisaab 3.1 \u00b7 Built with Muse","about",true);
        content.addView(g2);
    }
    void showSettingsProfile(){
        content.addView(settingsHeader("Profile",true));
        LinearLayout prof=card();
        LinearLayout pr=hRow();
        View pav=profileAvatarView(72);
        pav.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){ startPhotoPicker();} });
        pr.addView(pav);
        LinearLayout pmid=new LinearLayout(this); pmid.setOrientation(LinearLayout.VERTICAL);
        pmid.addView(tv(profileName,18,true,cText));
        pmid.addView(tv(profileBitmap!=null?"Tap photo to change it":"Add a photo to personalize your home screen",12,false,cMuted));
        pmid.addView(tv("Currency: "+primaryCurrency,12,false,cMuted));
        pr.addView(pmid,new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f));
        prof.addView(pr); addSpacer(prof,6);
        final EditText nameIn=input("Your name",profileName,InputType.TYPE_CLASS_TEXT);
        prof.addView(nameIn);
        Button saveName=btn("Save name",cAccent,cOnAccent);
        saveName.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){
            String n=nameIn.getText().toString().trim();
            if(n.length()==0){ toast("Enter your name"); return; }
            profileName=n; save(); show(screen); toast("Name saved");
        }});
        prof.addView(saveName); addSpacer(prof,8);
        LinearLayout photoBtns=hRow();
        Button changePhoto=btn(profileBitmap!=null?"Change photo":"Add photo",cInput,cText);
        changePhoto.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){ startPhotoPicker();} });
        photoBtns.addView(changePhoto,new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f));
        if(profileBitmap!=null){
            Button rmPhoto=btn("Remove photo",cInput,cExpense);
            rmPhoto.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){ removePhoto();} });
            LinearLayout.LayoutParams rlp=new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f); rlp.setMargins(dp(8),0,0,0);
            photoBtns.addView(rmPhoto,rlp);
        }
        prof.addView(photoBtns);
        content.addView(prof);
    }
    void showSettingsCustomize(){
        content.addView(settingsHeader("Customize",true));
        LinearLayout c=card();
        c.addView(tv("Theme",15,true,cText));
        c.addView(tv("Follow your phone, or always light or dark.",12,false,cMuted));
        addSpacer(c,8);
        LinearLayout themeSeg=hRow();
        final String[] themeKeys={"system","light","dark"};
        final String[] themeLabels={"System","Light","Dark"};
        for(int i=0;i<3;i++){
            final String key=themeKeys[i];
            boolean sel=key.equals(themePref);
            Button b=btn(themeLabels[i],sel?cAccent:cInput,sel?cOnAccent:cMuted);
            b.setBackground(rippleBg(sel?cAccent:cInput,14));
            b.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){
                if(!key.equals(themePref)){ themePref=key; save(); recreate(); } }});
            LinearLayout.LayoutParams tlp=new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f);
            tlp.setMargins(i==0?0:dp(4),0,i==2?0:dp(4),0);
            themeSeg.addView(b,tlp);
        }
        c.addView(themeSeg); addSpacer(c,14);
        c.addView(tv("Accent colour",15,true,cText));
        c.addView(tv("Changes highlights, buttons and the balance card tint.",12,false,cMuted));
        addSpacer(c,8);
        LinearLayout accRow=hRow();
        String[][] accents={{"peach","Peach"},{"teal","Teal"},{"blue","Blue"},{"purple","Purple"}};
        int[] accCols={0xFFFAD9C8,0xFFD3F2EC,0xFFDCE4FF,0xFFE9E2FF};
        for(int i=0;i<accents.length;i++){
            final String key=accents[i][0];
            boolean sel=key.equals(accentPref);
            Button b=btn((sel?"\u2713 ":"")+accents[i][1],accCols[i],0xFF3B2318);
            b.setTextSize(13); b.setPadding(dp(4),dp(10),dp(4),dp(10));
            b.setBackground(rippleBg(accCols[i],14));
            b.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){
                accentPref=key; save(); recreate(); }});
            LinearLayout.LayoutParams alp=new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f);
            alp.setMargins(i==0?0:dp(4),0,i==accents.length-1?0:dp(4),0);
            accRow.addView(b,alp);
        }
        c.addView(accRow); addSpacer(c,8);
        toggleRow(c,"Money quote on Home","A short quote under your greeting; tap it for another",
            prefQuote,new BoolSetter(){ public void set(boolean v){ prefQuote=v; }},false);
        content.addView(c);
    }

    interface CurrencyPick { void picked(String code); }
    /** Searchable all-currency picker (ISO 4217). */
    void showCurrencyPicker(String title, final String current, final CurrencyPick onPick){
        LinearLayout form=new LinearLayout(this); form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(dp(18),dp(8),dp(18),dp(6));
        final EditText search=input("Search code or name, e.g. USD or rupee","",
            InputType.TYPE_CLASS_TEXT);
        form.addView(search);
        final ScrollView listScroll=new ScrollView(this);
        listScroll.setLayoutParams(new LinearLayout.LayoutParams(
            ViewGroup.LayoutParams.MATCH_PARENT,dp(380)));
        final LinearLayout list=new LinearLayout(this); list.setOrientation(LinearLayout.VERTICAL);
        listScroll.addView(list);
        form.addView(listScroll);
        final AlertDialog[] holder=new AlertDialog[1];
        final Runnable rebuild=new Runnable(){ public void run(){
            list.removeAllViews();
            // currencies in use first, then the rest alphabetically
            java.util.LinkedHashSet<String> ordered=new java.util.LinkedHashSet<String>();
            String q=search.getText().toString().trim();
            if(q.length()==0){
                ordered.add(primaryCurrency);
                ordered.addAll(currenciesInUse());
                ordered.addAll(Currencies.allCodes());
            } else ordered.addAll(Currencies.search(q));
            int shown=0;
            for(final String code:ordered){
                if(shown>=220) break; shown++;
                boolean sel=code.equals(current);
                LinearLayout row=hRow();
                row.setPadding(dp(12),dp(10),dp(12),dp(10));
                makeTappable(row,sel?cPeach:Color.TRANSPARENT,14);
                TextView symV=tv(symbol(code),16,true,sel?cBrown:cAccent);
                symV.setGravity(Gravity.CENTER);
                symV.setLayoutParams(lpM(dp(52),ViewGroup.LayoutParams.WRAP_CONTENT,0,0,8,0));
                row.addView(symV);
                LinearLayout mid=new LinearLayout(MainActivity.this);
                mid.setOrientation(LinearLayout.VERTICAL);
                mid.addView(tv(code+" \u00b7 "+Currencies.name(code),15,sel,cText));
                if(sel) mid.addView(tv("Selected",12,false,cMuted));
                row.addView(mid,new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f));
                row.setContentDescription(Currencies.label(code));
                row.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){
                    if(holder[0]!=null) holder[0].dismiss();
                    onPick.picked(code);
                }});
                list.addView(row);
            }
            if(shown==0) list.addView(tv("No currency matches that search.",14,false,cMuted));
        }};
        search.addTextChangedListener(new TextWatcher(){
            public void beforeTextChanged(CharSequence a,int b,int c,int d){}
            public void onTextChanged(CharSequence a,int b,int c,int d){ rebuild.run(); }
            public void afterTextChanged(Editable e){}
        });
        rebuild.run();
        holder[0]=builder().setTitle(title).setView(form)
            .setNegativeButton("Cancel",null).show();
    }
    /** Button showing the chosen currency; opens the picker. */
    Button currencyButton(final String[] holder, final Runnable after){
        final Button b=btn("",cInput,cText);
        b.setGravity(Gravity.START|Gravity.CENTER_VERTICAL);
        b.setPadding(dp(14),dp(12),dp(14),dp(12));
        b.setBackground(rippleBg(cInput,14));
        final Runnable refresh=new Runnable(){ public void run(){
            b.setText(styled(symbol(holder[0])+"  "+Currencies.label(holder[0])+"   \u25be",cText,15));
        }};
        refresh.run();
        b.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){
            showCurrencyPicker("Choose currency",holder[0],new CurrencyPick(){
                public void picked(String code){ holder[0]=code; refresh.run();
                    if(after!=null) after.run(); }});
        }});
        return b;
    }
    void showSettingsCurrency(){
        content.addView(settingsHeader("Currency & Formats",true));
        LinearLayout c=card();
        c.addView(tv("Main currency",15,true,cText));
        c.addView(tv("Your preferred currency, shown big on Home and Reports. "
            +"Accounts can each use any currency; other currencies stay visible too.",12,false,cMuted));
        addSpacer(c,8);
        final String[] mainHolder={primaryCurrency};
        c.addView(currencyButton(mainHolder,new Runnable(){ public void run(){
            primaryCurrency=mainHolder[0]; save(); show(screen);
            toast("Main currency: "+Currencies.label(primaryCurrency));
        }}));
        addSpacer(c,14);
        c.addView(tv("Exchange rates",15,true,cText));
        ArrayList<String> others=otherCurrenciesInUse();
        if(others.isEmpty()){
            c.addView(tv("Add an account in another currency and its rate to "
                +primaryCurrency+" will appear here. Rates are only used for combined totals, "
                +"and you can edit them any time \u2014 the app stays offline.",12,false,cMuted));
        } else {
            c.addView(tv("Used only for combined totals. Defaults are approximate \u2014 "
                +"set your own rate for accuracy.",12,false,cMuted));
            for(final String oc:others){
                addSpacer(c,10);
                c.addView(tv("1 "+oc+" = ? "+primaryCurrency
                    +(rateIsDefault(oc)?"  (default)":""),14,true,cText));
                LinearLayout rateRow=hRow();
                final EditText rateIn=input("e.g. 32.50",
                    String.format(Locale.US,"%.6g",rateFor(oc)),
                    InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_FLAG_DECIMAL);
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
                c.addView(rateRow);
                if(!Currencies.hasDefaultRate(oc)&&rateIsDefault(oc))
                    c.addView(tv("No default rate known for "+oc+" \u2014 combined totals "
                        +"currently count it 1:1. Please set a rate.",12,false,cExpense));
            }
        }
        addSpacer(c,8);
        toggleRow(c,"Show decimals","Amounts as "+symbol(primaryCurrency)+" 394.00 instead of "
            +symbol(primaryCurrency)+" 394",prefDecimals,
            new BoolSetter(){ public void set(boolean v){ prefDecimals=v; }},true);
        addSpacer(c,8);
        c.addView(tv("Date format",15,true,cText)); addSpacer(c,8);
        choiceSeg(c,new String[]{"dmy","mdy","slash"},
            new String[]{"11 Dec 2026","Dec 11, 2026","11/12/2026"},prefDateFormat,
            new StrSetter(){ public void set(String v){ prefDateFormat=v; }});
        addSpacer(c,8);
        c.addView(tv("Example: "+prettyDate(today()),13,false,cMuted));
        content.addView(c);
    }
    void showSettingsEntry(){
        content.addView(settingsHeader("Entry & Suggestions",true));
        LinearLayout c=card();
        toggleRow(c,"Name suggestions","Suggest previous entry names while you type",
            prefSuggestions,new BoolSetter(){ public void set(boolean v){ prefSuggestions=v; }},false);
        toggleRow(c,"Autofill category & account",
            "When you pick a suggestion, use its last category and account",
            prefAutofillCatAcc,new BoolSetter(){ public void set(boolean v){ prefAutofillCatAcc=v; }},false);
        toggleRow(c,"Calculator keypad by default","Show the keypad when Add Entry opens",
            prefKeypadDefault,new BoolSetter(){ public void set(boolean v){ prefKeypadDefault=v; }},false);
        addSpacer(c,10);
        c.addView(tv("Default entry type",15,true,cText));
        c.addView(tv("What the + button starts with.",12,false,cMuted));
        addSpacer(c,8);
        choiceSeg(c,new String[]{"expense","income"},new String[]{"Expense","Income"},
            prefDefaultEntryType,new StrSetter(){ public void set(String v){ prefDefaultEntryType=v; }});
        content.addView(c);
    }
    void showSettingsNavigation(){
        content.addView(settingsHeader("Navigation bar",true));
        LinearLayout c=card();
        c.addView(tv("Order",15,true,cText));
        c.addView(tv("Home stays first. Use the arrows to reorder the rest.",12,false,cMuted));
        addSpacer(c,8);
        java.util.List<String> order=Logic.normalizeNavOrder(prefNavOrder);
        java.util.HashMap<String,String> glyphs=new java.util.HashMap<String,String>();
        glyphs.put("Home","\u2302"); glyphs.put("Accounts","\u25a4");
        glyphs.put("Reports","\u25d0"); glyphs.put("Search","\u2315");
        for(int i=0;i<order.size();i++){
            final String item=order.get(i);
            LinearLayout r=hRow(); r.setPadding(0,dp(6),0,dp(6));
            r.addView(tv(glyphs.get(item)+"   "+item,16,true,cText),
                new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f));
            if(i==0){
                r.addView(tv("First",12,false,cMuted));
            } else {
                Button up=btn("\u2191",cInput,cText); up.setTextSize(16);
                up.setPadding(dp(14),dp(6),dp(14),dp(6));
                up.setContentDescription("Move "+item+" up");
                up.setEnabled(i>1);
                if(i<=1) up.setAlpha(0.35f);
                up.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){
                    prefNavOrder=Logic.moveNavItem(prefNavOrder,item,-1); save(); show(screen); }});
                r.addView(up);
                Button down=btn("\u2193",cInput,cText); down.setTextSize(16);
                down.setPadding(dp(14),dp(6),dp(14),dp(6));
                down.setContentDescription("Move "+item+" down");
                down.setEnabled(i<order.size()-1);
                if(i>=order.size()-1) down.setAlpha(0.35f);
                down.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){
                    prefNavOrder=Logic.moveNavItem(prefNavOrder,item,1); save(); show(screen); }});
                LinearLayout.LayoutParams dlp=new LinearLayout.LayoutParams(
                    ViewGroup.LayoutParams.WRAP_CONTENT,ViewGroup.LayoutParams.WRAP_CONTENT);
                dlp.setMargins(dp(8),0,0,0); down.setLayoutParams(dlp);
                r.addView(down);
            }
            c.addView(r);
        }
        addSpacer(c,6);
        toggleRow(c,"Show labels","Names under the navigation icons",
            prefNavLabels,new BoolSetter(){ public void set(boolean v){ prefNavLabels=v; }},false);
        content.addView(c);
    }
    void showSettingsHome(){
        content.addView(settingsHeader("Home Screen",true));
        LinearLayout c=card();
        c.addView(tv("Overview cards",15,true,cText));
        c.addView(tv("Choose which cards appear under Overview on Home.",12,false,cMuted));
        addSpacer(c,4);
        String[][] cards={
            {"accounts","Accounts"},{"categories","Categories"},{"week","This week"},
            {"last30","Last 30 days"},{"budgets","Budgets"},{"goals","Goals"},
            {"templates","Templates"},{"people","People"},{"places","Places"},
            {"loans","Loans"},{"habits","Spending habits"}};
        for(final String[] cd:cards){
            toggleRow(c,cd[1],"",homeCard(cd[0]),
                new BoolSetter(){ public void set(boolean v){
                    prefHomeCards.put(cd[0],Boolean.valueOf(v)); }},false);
        }
        content.addView(c);
    }
    void showSettingsShortcuts(){
        content.addView(settingsHeader("Profile shortcuts",true));
        LinearLayout c=card();
        c.addView(tv("Shortcuts in the profile menu",15,true,cText));
        c.addView(tv("Shown when you tap your photo. Theme choice always stays.",12,false,cMuted));
        addSpacer(c,4);
        toggleRow(c,"Hide amounts","",prefScHide,
            new BoolSetter(){ public void set(boolean v){ prefScHide=v; }},false);
        toggleRow(c,"Data & Backup","",prefScBackup,
            new BoolSetter(){ public void set(boolean v){ prefScBackup=v; }},false);
        toggleRow(c,"Export CSV","",prefScExport,
            new BoolSetter(){ public void set(boolean v){ prefScExport=v; }},false);
        toggleRow(c,"Customize","",prefScCustomize,
            new BoolSetter(){ public void set(boolean v){ prefScCustomize=v; }},false);
        toggleRow(c,"Settings","",prefScSettings,
            new BoolSetter(){ public void set(boolean v){ prefScSettings=v; }},false);
        content.addView(c);
    }
    void showSettingsIcons(){
        content.addView(settingsHeader("Icons & Visuals",true));
        LinearLayout c=card();
        c.addView(tv("Icon shape",15,true,cText)); addSpacer(c,8);
        choiceSeg(c,new String[]{"rounded","square","circle"},
            new String[]{"Rounded","Square","Circle"},prefIconShape,
            new StrSetter(){ public void set(String v){ prefIconShape=v; }});
        addSpacer(c,14);
        c.addView(tv("Icon size",15,true,cText)); addSpacer(c,8);
        choiceSeg(c,new String[]{"small","medium","large"},
            new String[]{"Small","Medium","Large"},prefIconSize,
            new StrSetter(){ public void set(String v){ prefIconSize=v; }});
        addSpacer(c,14);
        c.addView(tv("Preview",15,true,cText)); addSpacer(c,8);
        LinearLayout prev=hRow();
        Category pc=null;
        for(Category x:categories) if("expense".equals(x.type)){ pc=x; break; }
        prev.addView(pc!=null?categoryAvatar(pc):emojiTile("\uD83E\uDD6A","Food",cAccent));
        prev.addView(tv((pc!=null?pc.name:"Food")+"  \u00b7  category",14,false,cText),
            new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f));
        c.addView(prev); addSpacer(c,8);
        LinearLayout prev2=hRow();
        Account pa=accounts.isEmpty()?null:accounts.get(0);
        prev2.addView(pa!=null?accountAvatar(pa):emojiTile("\uD83D\uDCB5","Cash",cAccent));
        prev2.addView(tv((pa!=null?pa.name:"Cash")+"  \u00b7  account",14,false,cText),
            new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f));
        c.addView(prev2);
        c.addView(tv("Applies to category and account tiles in rows, chips and lists.",12,false,cMuted));
        content.addView(c);
    }
    void showSettingsRowLayout(){
        content.addView(settingsHeader("Transaction Row Layout",true));
        LinearLayout c=card();
        c.addView(tv("What appears in transaction rows",15,true,cText));
        addSpacer(c,4);
        toggleRow(c,"Time","",prefRowTime,
            new BoolSetter(){ public void set(boolean v){ prefRowTime=v; }},true);
        toggleRow(c,"Account","",prefRowAccount,
            new BoolSetter(){ public void set(boolean v){ prefRowAccount=v; }},true);
        toggleRow(c,"Category","",prefRowCategory,
            new BoolSetter(){ public void set(boolean v){ prefRowCategory=v; }},true);
        toggleRow(c,"Person & place","",prefRowPersonPlace,
            new BoolSetter(){ public void set(boolean v){ prefRowPersonPlace=v; }},true);
        toggleRow(c,"Description","",prefRowDescription,
            new BoolSetter(){ public void set(boolean v){ prefRowDescription=v; }},true);
        toggleRow(c,"Compact rows","Smaller text and tighter spacing",prefRowCompact,
            new BoolSetter(){ public void set(boolean v){ prefRowCompact=v; }},true);
        content.addView(c);
        content.addView(sectionTitle("Preview"));
        LinearLayout pc=card();
        Tx sample=null;
        for(Tx x:sortedTxs()) if(!"transfer".equals(x.type)){ sample=x; break; }
        if(sample==null){
            sample=new Tx(); sample.id=-1; sample.type="expense"; sample.amount=5;
            sample.date=today(); sample.time=nowTime(); sample.note="Breakfast";
            sample.description="Tea and paratha"; sample.person=""; sample.place="Cafe";
            for(Category x:categories) if("expense".equals(x.type)){ sample.categoryId=x.id; break; }
            if(!accounts.isEmpty()) sample.accountId=accounts.get(0).id;
        }
        final Tx shown=sample;
        View row=txRow(shown);
        row.setOnClickListener(null); row.setOnLongClickListener(null);
        pc.addView(row);
        content.addView(pc);
    }
    void showSettingsReorder(){
        content.addView(settingsHeader("Reorder accounts",true));
        LinearLayout c=card();
        c.addView(tv("Account order",15,true,cText));
        c.addView(tv("Used in the Accounts tab, Home overview and entry chips.",12,false,cMuted));
        addSpacer(c,8);
        for(int i=0;i<accounts.size();i++){
            final int idx=i;
            final Account acc=accounts.get(i);
            LinearLayout r=hRow(); r.setPadding(0,dp(6),0,dp(6));
            r.addView(accountAvatar(acc));
            LinearLayout mid=new LinearLayout(this); mid.setOrientation(LinearLayout.VERTICAL);
            mid.addView(tv(acc.name+" ("+acc.currency+")",15,true,cText));
            mid.addView(tv(money(acc.currency,accountBalance(acc)),12,false,cMuted));
            r.addView(mid,new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f));
            Button up=btn("\u2191",cInput,cText); up.setTextSize(16);
            up.setPadding(dp(14),dp(6),dp(14),dp(6));
            up.setContentDescription("Move "+acc.name+" up");
            up.setEnabled(idx>0); if(idx==0) up.setAlpha(0.35f);
            up.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){
                Account tmp=accounts.get(idx-1);
                accounts.set(idx-1,accounts.get(idx)); accounts.set(idx,tmp);
                save(); show(screen); }});
            r.addView(up);
            Button down=btn("\u2193",cInput,cText); down.setTextSize(16);
            down.setPadding(dp(14),dp(6),dp(14),dp(6));
            down.setContentDescription("Move "+acc.name+" down");
            down.setEnabled(idx<accounts.size()-1);
            if(idx>=accounts.size()-1) down.setAlpha(0.35f);
            down.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){
                Account tmp=accounts.get(idx+1);
                accounts.set(idx+1,accounts.get(idx)); accounts.set(idx,tmp);
                save(); show(screen); }});
            LinearLayout.LayoutParams dlp=new LinearLayout.LayoutParams(
                ViewGroup.LayoutParams.WRAP_CONTENT,ViewGroup.LayoutParams.WRAP_CONTENT);
            dlp.setMargins(dp(8),0,0,0); down.setLayoutParams(dlp);
            r.addView(down);
            c.addView(r);
        }
        content.addView(c);
    }
    void manageLink(LinearLayout group,String glyph,int color,String title,String subtitle,
                    final String target,boolean last){
        hubRow(group,glyph,color,title,subtitle,"__link__",last);
        // rewire the row just added to open a top-level screen
        View row=group.getChildAt(group.getChildCount()-(last?1:2));
        row.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){
            screen=target; show(screen); }});
    }
    void showSettingsManage(){
        content.addView(settingsHeader("Manage",true));
        LinearLayout g=settingsGroup();
        manageLink(g,"\u25a3",0xFF7048E8,"Budgets","Monthly and weekly category limits","Budgets",false);
        manageLink(g,"\u25ce",0xFF1E9E57,"Savings goals","House fund and other targets","Goals",false);
        manageLink(g,"\u25a6",0xFFF08C00,"Templates","One-tap frequent entries","Templates",false);
        manageLink(g,"\u21c4",0xFF1098AD,"Loans","Money lent and borrowed","Loans",true);
        content.addView(g);

        LinearLayout accCard=card(); accCard.addView(tv("Accounts & opening balances",16,true,cText)); addSpacer(accCard,6);
        for(final Account a:accounts){
            LinearLayout r=hRow(); r.addView(accountAvatar(a));
            LinearLayout mid=new LinearLayout(this); mid.setOrientation(LinearLayout.VERTICAL);
            mid.addView(tv(accEmoji(a)+"  "+a.name+" ("+a.currency+")",15,true,cText));
            mid.addView(tv("Opening "+money(a.currency,a.opening)+" \u00b7 Balance "+money(a.currency,accountBalance(a)),12,false,cMuted));
            r.addView(mid,new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f));
            Button adjust=btn("Adjust",cPeach,cBrown); adjust.setTextSize(12);
            adjust.setPadding(dp(8),dp(6),dp(8),dp(6));
            adjust.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){ showAdjustBalanceDialog(a);} });
            r.addView(adjust);
            Button edit=btn("Edit",cInput,cText); edit.setTextSize(12);
            edit.setPadding(dp(8),dp(6),dp(8),dp(6));
            edit.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){ showAccountDialog(a);} });
            r.addView(edit);
            Button del=btn("Delete",cInput,cExpense); del.setTextSize(12);
            del.setPadding(dp(8),dp(6),dp(8),dp(6));
            del.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){ showDeleteAccountDialog(a);} });
            r.addView(del); accCard.addView(r); addSpacer(accCard,8);
        }
        Button addAcc=btn("+ Add account",cAccent,cOnAccent);
        addAcc.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){ showAccountDialog(null);} });
        accCard.addView(addAcc); content.addView(accCard);

        LinearLayout catCard=card(); catCard.addView(tv("Categories",16,true,cText)); addSpacer(catCard,6);
        for(String type:new String[]{"expense","income","saving","transfer"}){
            catCard.addView(tv(type.substring(0,1).toUpperCase(Locale.US)+type.substring(1),13,true,cAccent));
            for(final Category c:categories) if(type.equals(c.type)){
                LinearLayout r=hRow();
                TextView tile=categoryAvatar(c);
                int tsz=Math.min(iconTileDp(),42);
                tile.setLayoutParams(lpM(dp(tsz),dp(tsz),0,2,10,2));
                tile.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){
                    showEmojiPicker(catEmoji(c),new EmojiPick(){ public void picked(String em){
                        c.emoji=em; save(); show(screen); }}); }});
                r.addView(tile);
                r.addView(tv(c.name,14,false,cText),
                    new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f));
                Button edit=btn("Edit",cInput,cText); edit.setTextSize(12);
                edit.setPadding(dp(8),dp(6),dp(8),dp(6));
                edit.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){ showCategoryDialog(c); }});
                r.addView(edit);
                Button del=btn("Delete",cInput,cExpense); del.setTextSize(12);
                del.setPadding(dp(8),dp(6),dp(8),dp(6));
                del.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){ showDeleteCategoryDialog(c); }});
                r.addView(del);
                catCard.addView(r);
            }
            addSpacer(catCard,6);
        }
        Button addCat=btn("+ Add category",cAccent,cOnAccent);
        addCat.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){ showCategoryDialog();} });
        catCard.addView(addCat); content.addView(catCard);
    }
    void showSettingsData(){
        content.addView(settingsHeader("Data & Backup",true));
        LinearLayout bk=card(); bk.addView(tv("Backup & restore",16,true,cText));
        int receiptCount=0; long receiptBytes=0;
        for(Tx x:txs) if(x.receipt!=null&&x.receipt.length()>0){
            File rf=receiptFile(x.receipt);
            if(rf!=null&&rf.exists()){ receiptCount++; receiptBytes+=rf.length(); }
        }
        bk.addView(tv("One backup file holds everything: entries, accounts, categories, budgets, goals, templates, loans, exchange rate, settings, your name, photo"
            +(receiptCount>0?" and "+receiptCount+" receipt photo"+(receiptCount==1?"":"s")
                +" ("+String.format(Locale.US,"%.1f",receiptBytes/1048576.0)+" MB)":"")
            +". Keep a copy somewhere safe (Downloads, Drive, WhatsApp to yourself). Restore replaces all current data."
            +(Logic.backupDue(lastBackupAt,System.currentTimeMillis())
                ?"\n\n\u23f0 "+(lastBackupAt<=0?"No backup exported yet.":"Last backup was over a week ago."):""),
            13,false,cMuted));
        addSpacer(bk,8);
        Button bkDl=btn("Save backup to Downloads",cAccent,cOnAccent);
        bkDl.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){ saveBackupDownloads();} });
        bk.addView(bkDl); addSpacer(bk,8);
        Button bkShare=btn("Share backup file",cInput,cText);
        bkShare.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){ shareBackup();} });
        bk.addView(bkShare); addSpacer(bk,8);
        Button bkRestore=btn("Restore from backup file",cInput,cSaving);
        bkRestore.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){ startRestorePicker();} });
        bk.addView(bkRestore); addSpacer(bk,10);
        bk.addView(tv("Import from Paisa (CSV)",15,true,cText));
        bk.addView(tv("Export a CSV from Paisa, then choose it here. Duplicates are skipped automatically, so importing the same file twice is safe \u2014 re-importing after an update only adds what was missing, including transfers.",13,false,cMuted));
        addSpacer(bk,8);
        Button bkImport=btn("Import from Paisa (CSV)",cAccent,cOnAccent);
        bkImport.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){ startImportPicker();} });
        bk.addView(bkImport);
        content.addView(bk);

        LinearLayout exp=card(); exp.addView(tv("Export CSV",16,true,cText));
        exp.addView(tv("A spreadsheet of all entries, for viewing in Excel/Sheets. For a full backup you can restore later, use Backup & restore above.",13,false,cMuted));
        addSpacer(exp,8);
        Button share=btn("Export CSV (share)",cAccent,cOnAccent);
        share.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){ shareCsv();} });
        exp.addView(share); addSpacer(exp,8);
        Button dl=btn("Save CSV to Downloads",cInput,cText);
        dl.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){ saveCsvDownloads();} });
        exp.addView(dl); content.addView(exp);
    }
    void showSettingsPrivacy(){
        content.addView(settingsHeader("Privacy",true));
        LinearLayout c=card();
        toggleRow(c,"Hide amounts","Mask every amount in the app with \u2022\u2022\u2022\u2022",
            hideAmounts,new BoolSetter(){ public void set(boolean v){ hideAmounts=v; }},false);
        addSpacer(c,6);
        c.addView(tv("Hisaab works fully offline and Android Auto Backup is off, so nothing is copied to the cloud. No account, no ads, no tracking \u2014 "
            +"your entries, photo and receipts stay on this phone unless you export a backup yourself.",
            13,false,cMuted));
        content.addView(c);
    }
    void showSettingsAbout(){
        content.addView(settingsHeader("About",true));
        LinearLayout about=card();
        LinearLayout aboutHead=hRow();
        aboutHead.addView(logoView(64));
        LinearLayout aboutMid=new LinearLayout(this); aboutMid.setOrientation(LinearLayout.VERTICAL);
        aboutMid.addView(tv("Hisaab",24,true,cText));
        aboutMid.addView(tv("Version 3.1 (build 15)",13,true,cAccent));
        aboutMid.addView(tv("Built 13 December 2026",13,false,cMuted));
        aboutHead.addView(aboutMid,new LinearLayout.LayoutParams(0,ViewGroup.LayoutParams.WRAP_CONTENT,1f));
        about.addView(aboutHead); addSpacer(about,10);
        about.addView(tv("Created with Muse \u2014 your personal AI agent \uD83D\uDE00",15,true,cText));
        addSpacer(about,4);
        about.addView(tv("Your daily hisaab in every currency \u00b7 Works fully offline, your data stays on your phone.",13,false,cMuted));
        addSpacer(about,10);
        about.addView(tv("How totals work",14,true,cText)); addSpacer(about,4);
        about.addView(tv("Spendable balance = opening balance + income \u2212 expenses \u2212 savings set aside \u00b1 transfers.\nSavings are counted in Saved totals and in goal progress, and deducted from spendable balance so the same money is never counted twice. Transfers and balance adjustments change account balances only \u2014 never income or spending totals.",13,false,cMuted));
        addSpacer(about,10);
        about.addView(tv("Acknowledgements",14,true,cText)); addSpacer(about,4);
        about.addView(tv("Inspired by the Paisa expense tracker's user experience. Hisaab is an independent app with original code and design, and is not affiliated with or endorsed by Paisa or its developer.",13,false,cMuted));
        addSpacer(about,10);
        about.addView(tv("Package com.tracker.hisaab \u00b7 No account, no ads, no tracking.",11,false,cMuted));
        content.addView(about);
    }
    void showAdjustBalanceDialog(final Account acc){
        final double current=accountBalance(acc);
        LinearLayout form=new LinearLayout(this); form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(dp(18),dp(8),dp(18),0);
        form.addView(tv("Current balance in the app: "+money(acc.currency,current),14,false,cMuted));
        addSpacer(form,8);
        form.addView(tv("Actual balance now ("+acc.currency+")",13,true,cMuted));
        final EditText actual=input("e.g. 394",String.format(Locale.US,"%.2f",current),
            InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_FLAG_DECIMAL|InputType.TYPE_NUMBER_FLAG_SIGNED);
        form.addView(actual);
        form.addView(tv("The difference is added as a dated \u2018Balance adjustment\u2019 transfer. It fixes the balance without changing your income or spending totals.",12,false,cMuted));
        builder().setTitle("Adjust balance \u00b7 "+acc.name).setView(form)
            .setNegativeButton("Cancel",null)
            .setPositiveButton("Continue",new DialogInterface.OnClickListener(){ public void onClick(DialogInterface d,int w){
                final double target=evalExpr(actual.getText().toString());
                if(Double.isNaN(target)){ toast("Enter a valid balance"); return; }
                final double diff=Math.round((target-current)*100.0)/100.0;
                if(diff==0){ toast("Balance already matches"); return; }
                String msg="Current: "+money(acc.currency,current)
                    +"\nActual: "+money(acc.currency,target)
                    +"\nAdjustment: "+(diff>0?"+":"\u2212")+money(acc.currency,Math.abs(diff))
                    +"\n\nAdd this adjustment dated today?";
                builder().setTitle("Confirm adjustment").setMessage(msg)
                    .setNegativeButton("Cancel",null)
                    .setPositiveButton("Adjust",new DialogInterface.OnClickListener(){ public void onClick(DialogInterface d2,int w2){
                        Category cat=findCategory("Balance adjustment","transfer");
                        if(cat==null) cat=addCategory("Balance adjustment","transfer");
                        Tx t=new Tx(); t.id=nextId++; t.type="transfer";
                        t.amount=Math.abs(diff); t.categoryId=cat.id; t.accountId=acc.id;
                        t.fromAccountId=diff<0?acc.id:0;
                        t.toAccountId=diff>0?acc.id:0;
                        t.date=today(); t.time=nowTime(); t.note="Balance adjustment"; t.goalId=0;
                        txs.add(t); save(); show(screen);
                        toast("Balance adjusted to "+money(acc.currency,accountBalance(acc)));
                    }}).show();
            }}).show();
    }
    void showAccountDialog(final Account existing){ showAccountDialog(existing,null,null); }
    void showAccountDialog(final Account existing,final Account[] out,final Runnable onSaved){
        LinearLayout form=new LinearLayout(this); form.setOrientation(LinearLayout.VERTICAL); form.setPadding(dp(18),dp(8),dp(18),0);
        final EditText name=input("Account name",existing!=null?existing.name:"",InputType.TYPE_CLASS_TEXT); form.addView(name);
        form.addView(tv("Currency",13,true,cMuted));
        final String[] curHolder={existing!=null?existing.currency:primaryCurrency};
        form.addView(currencyButton(curHolder,null));
        final String[] accEmojiSel=emojiSelectorRow(form,"Account icon",
            existing!=null?accEmoji(existing):Logic.defaultAccountEmoji("Cash","SAR"));
        final EditText opening=input("Opening balance",existing!=null?String.valueOf(existing.opening):"0",InputType.TYPE_CLASS_NUMBER|InputType.TYPE_NUMBER_FLAG_DECIMAL|InputType.TYPE_NUMBER_FLAG_SIGNED);
        form.addView(opening);
        form.addView(tv("Opening balance = balance before your first entry. To fix today\u2019s balance instead, use Adjust balance (tap the account card).",12,false,cMuted));
        AlertDialog.Builder ab=builder().setTitle(existing!=null?"Edit account":"Add account").setView(form)
            .setNegativeButton("Cancel",null)
            .setPositiveButton("Save",new DialogInterface.OnClickListener(){ public void onClick(DialogInterface d,int w){
                double v=evalExpr(opening.getText().toString());
                if(name.getText().toString().trim().length()==0||Double.isNaN(v)){ toast("Enter a name and valid opening balance"); return; }
                Account a=existing!=null?existing:addAccount(name.getText().toString().trim(),curHolder[0],v);
                a.name=name.getText().toString().trim(); a.currency=curHolder[0]; a.opening=v;
                a.emoji=accEmojiSel[0];
                if(out!=null) out[0]=a;
                save();
                if(onSaved!=null) onSaved.run(); else show(screen);
            }});
        if(existing!=null&&onSaved==null)
            ab.setNeutralButton("Delete account",new DialogInterface.OnClickListener(){
                public void onClick(DialogInterface d,int w){ showDeleteAccountDialog(existing); }});
        ab.show();
    }
    void showCategoryDialog(){ showCategoryDialog(null); }
    void showCategoryDialog(final Category existing){ showCategoryDialog(existing,null,null,null); }
    void showCategoryDialog(final Category existing,final String presetType,
                            final Category[] out,final Runnable onSaved){
        LinearLayout form=new LinearLayout(this); form.setOrientation(LinearLayout.VERTICAL); form.setPadding(dp(18),dp(8),dp(18),0);
        final EditText name=input("Category name",existing!=null?existing.name:"",InputType.TYPE_CLASS_TEXT); form.addView(name);
        ArrayList<String> types=new ArrayList<String>(); types.add("Expense"); types.add("Income"); types.add("Saving"); types.add("Transfer");
        form.addView(tv("Type",13,true,cMuted));
        int selType=0;
        String wantType=existing!=null?existing.type:presetType;
        if(wantType!=null) for(int i=0;i<types.size();i++)
            if(types.get(i).equalsIgnoreCase(wantType)) selType=i;
        final Spinner typeSp=spinner(types,selType); form.addView(typeSp);
        final String[] catEmojiSel=emojiSelectorRow(form,"Category icon",
            existing!=null?catEmoji(existing):Logic.defaultCategoryEmoji("Food","expense"));
        AlertDialog.Builder cb=builder().setTitle(existing!=null?"Edit category":"Add category").setView(form)
            .setNegativeButton("Cancel",null)
            .setPositiveButton("Save",new DialogInterface.OnClickListener(){ public void onClick(DialogInterface d,int w){
                if(name.getText().toString().trim().length()==0){ toast("Enter a name"); return; }
                String nm=name.getText().toString().trim();
                String tp=typeSp.getSelectedItem().toString().toLowerCase(Locale.US);
                Category c=existing!=null?existing:addCategory(nm,tp);
                c.name=nm; c.type=tp; c.emoji=catEmojiSel[0];
                if(out!=null) out[0]=c;
                save();
                if(onSaved!=null) onSaved.run(); else show(screen);
            }});
        if(existing!=null&&onSaved==null)
            cb.setNeutralButton("Delete category",new DialogInterface.OnClickListener(){
                public void onClick(DialogInterface d,int w){ showDeleteCategoryDialog(existing); }});
        cb.show();
    }
    String csvEscape(String s){ return "\""+s.replace("\"","\"\"")+"\""; }
    String buildCsv(){
        StringBuilder sb=new StringBuilder("date,time,type,amount,currency,category,account,from_account,to_account,goal,title,description,person,place,category_emoji,account_emoji,has_receipt\n");
        ArrayList<Tx> s=new ArrayList<Tx>(txs);
        Collections.sort(s,new Comparator<Tx>(){ public int compare(Tx a,Tx b){
            int c=a.date.compareTo(b.date); if(c!=0) return c;
            c=Logic.timeSortKey(a.time).compareTo(Logic.timeSortKey(b.time));
            return c!=0?c:(a.id<b.id?-1:1); } });
        for(Tx t:s){
            Category c=categoryById(t.categoryId); Account a=accountById(t.accountId); Goal g=goalById(t.goalId);
            Account fromA=t.fromAccountId!=0?accountById(t.fromAccountId):null;
            Account toA=t.toAccountId!=0?accountById(t.toAccountId):null;
            sb.append(t.date).append(',').append(t.time==null?"":t.time).append(',').append(t.type).append(',').append(String.format(Locale.US,"%.2f",t.amount)).append(',')
              .append(txCurrency(t)).append(',').append(csvEscape(c==null?"":c.name)).append(',')
              .append(csvEscape(a==null?"":a.name)).append(',')
              .append(csvEscape(fromA==null?"":fromA.name)).append(',')
              .append(csvEscape(toA==null?"":toA.name)).append(',')
              .append(csvEscape(g==null?"":g.name)).append(',')
              .append(csvEscape(t.note)).append(',')
              .append(csvEscape(t.description==null?"":t.description)).append(',')
              .append(csvEscape(t.person==null?"":t.person)).append(',')
              .append(csvEscape(t.place==null?"":t.place)).append(',')
              .append(csvEscape(catEmoji(c))).append(',')
              .append(csvEscape(accEmoji(a))).append(',')
              .append(t.receipt!=null&&t.receipt.length()>0?"yes":"no").append('\n');
        }
        return sb.toString();
    }
    void shareCsv(){
        try{
            File dir=new File(getCacheDir(),"exports"); dir.mkdirs();
            File f=new File(dir,"hisaab.csv");
            FileOutputStream fos=new FileOutputStream(f); fos.write(buildCsv().getBytes("UTF-8")); fos.close();
            Uri uri=Uri.parse("content://com.tracker.hisaab.csvprovider/hisaab.csv");
            Intent i=new Intent(Intent.ACTION_SEND); i.setType("text/csv");
            i.putExtra(Intent.EXTRA_STREAM,uri); i.putExtra(Intent.EXTRA_SUBJECT,"Hisaab export");
            i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            startActivity(Intent.createChooser(i,"Export CSV"));
        }catch(Exception e){ toast("Export failed: "+e.getMessage()); }
    }
    void saveCsvDownloads(){
        try{
            String name="hisaab-"+today()+".csv";
            if(Build.VERSION.SDK_INT>=29){
                ContentValues cv=new ContentValues();
                cv.put(MediaStore.Downloads.DISPLAY_NAME,name);
                cv.put(MediaStore.Downloads.MIME_TYPE,"text/csv");
                cv.put(MediaStore.Downloads.RELATIVE_PATH,Environment.DIRECTORY_DOWNLOADS);
                Uri uri=getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI,cv);
                if(uri==null) throw new Exception("Could not create file");
                OutputStream os=getContentResolver().openOutputStream(uri);
                os.write(buildCsv().getBytes("UTF-8")); os.close();
                toast("Saved to Downloads/"+name);
            } else {
                File dir=getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS); if(dir!=null) dir.mkdirs();
                File f=new File(dir,name);
                FileOutputStream fos=new FileOutputStream(f); fos.write(buildCsv().getBytes("UTF-8")); fos.close();
                toast("Saved to "+f.getAbsolutePath());
            }
        }catch(Exception e){ toast("Save failed: "+e.getMessage()); }
    }

    // ---------- profile photo picker ----------
    void startPhotoPicker() {
        try {
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            i.addCategory(Intent.CATEGORY_OPENABLE);
            i.setType("image/*");
            startActivityForResult(i, REQ_PHOTO);
        } catch (Exception e) { toast("No photo picker available on this phone"); }
    }
    void handlePhotoPicked(Uri uri) {
        try {
            // decode bounds first, then sample down so huge photos are safe
            BitmapFactory.Options bounds = new BitmapFactory.Options();
            bounds.inJustDecodeBounds = true;
            InputStream in1 = getContentResolver().openInputStream(uri);
            BitmapFactory.decodeStream(in1, null, bounds);
            if (in1 != null) in1.close();
            if (bounds.outWidth <= 0 || bounds.outHeight <= 0) { toast("That file is not a readable image"); return; }
            int sample = 1;
            while (bounds.outWidth/(sample*2) >= 512 && bounds.outHeight/(sample*2) >= 512) sample *= 2;
            BitmapFactory.Options opts = new BitmapFactory.Options();
            opts.inSampleSize = sample;
            InputStream in2 = getContentResolver().openInputStream(uri);
            Bitmap bmp = BitmapFactory.decodeStream(in2, null, opts);
            if (in2 != null) in2.close();
            if (bmp == null) { toast("Could not read that photo"); return; }
            // respect EXIF rotation
            try {
                InputStream in3 = getContentResolver().openInputStream(uri);
                if (in3 != null) {
                    ExifInterface exif = new ExifInterface(in3);
                    int orient = exif.getAttributeInt(ExifInterface.TAG_ORIENTATION, ExifInterface.ORIENTATION_NORMAL);
                    Matrix m = new Matrix();
                    if (orient == ExifInterface.ORIENTATION_ROTATE_90) m.postRotate(90);
                    else if (orient == ExifInterface.ORIENTATION_ROTATE_180) m.postRotate(180);
                    else if (orient == ExifInterface.ORIENTATION_ROTATE_270) m.postRotate(270);
                    else if (orient == ExifInterface.ORIENTATION_FLIP_HORIZONTAL) m.postScale(-1, 1);
                    else if (orient == ExifInterface.ORIENTATION_FLIP_VERTICAL) m.postScale(1, -1);
                    if (!m.isIdentity()) bmp = Bitmap.createBitmap(bmp, 0, 0, bmp.getWidth(), bmp.getHeight(), m, true);
                    in3.close();
                }
            } catch (Exception ignored) { }
            // cap at 512px on the longest side
            int maxSide = Math.max(bmp.getWidth(), bmp.getHeight());
            if (maxSide > 512) {
                float f = 512f/maxSide;
                bmp = Bitmap.createScaledBitmap(bmp, Math.max(1,Math.round(bmp.getWidth()*f)), Math.max(1,Math.round(bmp.getHeight()*f)), true);
            }
            File tmp = new File(getFilesDir(), "profile.tmp.jpg");
            FileOutputStream fos = new FileOutputStream(tmp);
            bmp.compress(Bitmap.CompressFormat.JPEG, 85, fos);
            fos.close();
            if (photoFile().exists()) photoFile().delete();
            if (!tmp.renameTo(photoFile())) { copyFile(tmp, photoFile()); tmp.delete(); }
            loadProfilePhoto();
            save();
            show(screen);
            toast("Profile photo updated");
        } catch (Exception e) { toast("Could not set photo: " + e.getMessage()); }
    }
    void removePhoto() {
        try { if (photoFile().exists()) photoFile().delete(); } catch (Exception ignored) { }
        profileBitmap = null;
        show(screen);
        toast("Profile photo removed");
    }

    // ---------- backup & restore ----------
    byte[] readAllBytes(InputStream in, long capBytes) throws Exception {
        ByteArrayOutputStream bos = new ByteArrayOutputStream();
        byte[] buf = new byte[8192]; int n; long total = 0;
        while ((n = in.read(buf)) != -1) {
            total += n;
            if (capBytes > 0 && total > capBytes) throw new Exception("File is too large");
            bos.write(buf, 0, n);
        }
        return bos.toByteArray();
    }
    void copyFile(File from, File to) throws Exception {
        InputStream in = new FileInputStream(from);
        FileOutputStream out = new FileOutputStream(to);
        byte[] buf = new byte[8192]; int n;
        while ((n = in.read(buf)) != -1) out.write(buf, 0, n);
        in.close(); out.close();
    }
    String backupFileName() {
        return "Hisaab-backup-" + new SimpleDateFormat("yyyyMMdd-HHmm", Locale.US).format(new Date()) + ".json";
    }
    String buildBackupJson() throws Exception {
        JSONObject root = new JSONObject();
        root.put("format", "hisaab-tracker-backup");
        root.put("formatVersion", 4);
        root.put("appVersion", "3.1");
        root.put("createdAt", new SimpleDateFormat("yyyy-MM-dd'T'HH:mm:ss", Locale.US).format(new Date()));
        root.put("data", buildDataJson());
        File pf = photoFile();
        if (pf.exists() && pf.length() > 0) {
            InputStream in = new FileInputStream(pf);
            byte[] bytes = readAllBytes(in, 0);
            in.close();
            root.put("profilePhotoBase64", Base64.encodeToString(bytes, Base64.NO_WRAP));
        } else {
            root.put("profilePhotoBase64", JSONObject.NULL);
        }
        // receipt photos (base64), keyed by filename; only files entries reference
        JSONObject receiptsJson = new JSONObject();
        for (Tx t : txs) {
            if (t.receipt == null || t.receipt.length() == 0) continue;
            String safe = new File(t.receipt).getName();
            if (receiptsJson.has(safe)) continue;
            File rf = receiptFile(safe);
            if (rf != null && rf.exists() && rf.length() > 0) {
                InputStream rin = new FileInputStream(rf);
                byte[] rbytes = readAllBytes(rin, 0);
                rin.close();
                receiptsJson.put(safe, Base64.encodeToString(rbytes, Base64.NO_WRAP));
            }
        }
        root.put("receipts", receiptsJson);
        return root.toString(2);
    }
    void shareBackup() {
        try {
            String name = backupFileName();
            File dir = new File(getCacheDir(), "exports"); dir.mkdirs();
            File f = new File(dir, name);
            FileOutputStream fos = new FileOutputStream(f);
            fos.write(buildBackupJson().getBytes("UTF-8")); fos.close();
            Uri uri = Uri.parse("content://com.tracker.hisaab.csvprovider/" + name);
            Intent i = new Intent(Intent.ACTION_SEND); i.setType("application/json");
            i.putExtra(Intent.EXTRA_STREAM, uri);
            i.putExtra(Intent.EXTRA_SUBJECT, "Hisaab backup");
            i.addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION);
            lastBackupAt=System.currentTimeMillis(); save();
            startActivity(Intent.createChooser(i, "Share backup"));
        } catch (Exception e) { toast("Backup failed: " + e.getMessage()); }
    }
    boolean saveBytesToDownloads(String name, String mime, byte[] bytes) {
        try {
            if (Build.VERSION.SDK_INT >= 29) {
                ContentValues cv = new ContentValues();
                cv.put(MediaStore.Downloads.DISPLAY_NAME, name);
                cv.put(MediaStore.Downloads.MIME_TYPE, mime);
                cv.put(MediaStore.Downloads.RELATIVE_PATH, Environment.DIRECTORY_DOWNLOADS);
                Uri uri = getContentResolver().insert(MediaStore.Downloads.EXTERNAL_CONTENT_URI, cv);
                if (uri == null) throw new Exception("Could not create file");
                OutputStream os = getContentResolver().openOutputStream(uri);
                os.write(bytes); os.close();
                toast("Saved to Downloads/" + name);
                return true;
            } else {
                File dir = getExternalFilesDir(Environment.DIRECTORY_DOWNLOADS);
                if (dir != null) dir.mkdirs();
                File f = new File(dir, name);
                FileOutputStream fos = new FileOutputStream(f);
                fos.write(bytes); fos.close();
                toast("Saved to " + f.getAbsolutePath());
                return true;
            }
        } catch (Exception e) { toast("Save failed: " + e.getMessage()); }
        return false;
    }
    void saveBackupDownloads() {
        try { if(saveBytesToDownloads(backupFileName(), "application/json", buildBackupJson().getBytes("UTF-8"))){ lastBackupAt=System.currentTimeMillis(); save(); } }
        catch (Exception e) { toast("Backup failed: " + e.getMessage()); }
    }
    void startRestorePicker() {
        try {
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            i.addCategory(Intent.CATEGORY_OPENABLE);
            i.setType("*/*");
            i.putExtra(Intent.EXTRA_MIME_TYPES, new String[]{"application/json", "text/plain", "*/*"});
            startActivityForResult(i, REQ_RESTORE);
        } catch (Exception e) { toast("No file picker available on this phone"); }
    }
    void handleRestorePicked(Uri uri) {
        final Snapshot sn; final byte[] photoBytes; final String createdAt;
        try {
            InputStream in = getContentResolver().openInputStream(uri);
            if (in == null) throw new Exception("Could not open file");
            byte[] bytes = readAllBytes(in, 150L*1024*1024);
            in.close();
            JSONObject root = new JSONObject(new String(bytes, "UTF-8"));
            String fmt=root.optString("format", "");
            if (!"hisaab-tracker-backup".equals(fmt) && !"daily-expense-tracker-backup".equals(fmt))
                throw new Exception("This is not a Hisaab backup file");
            JSONObject data = root.optJSONObject("data");
            if (data == null) throw new Exception("Backup has no data section");
            if (data.optJSONArray("accounts") == null || data.optJSONArray("categories") == null
                    || data.optJSONArray("transactions") == null)
                throw new Exception("Backup data is incomplete");
            sn = parseSnapshot(data);
            if (sn.accounts.isEmpty() || sn.categories.isEmpty())
                throw new Exception("Backup has no accounts or categories");
            createdAt = root.optString("createdAt", "unknown date").replace("T", " ");
            if (!root.isNull("profilePhotoBase64")) {
                photoBytes = Base64.decode(root.getString("profilePhotoBase64"), Base64.DEFAULT);
                if (BitmapFactory.decodeByteArray(photoBytes, 0, photoBytes.length) == null)
                    throw new Exception("Backup photo is corrupt");
            } else photoBytes = null;
            JSONObject receiptsJson = root.optJSONObject("receipts");
            if (receiptsJson != null) {
                java.util.Iterator<String> keys = receiptsJson.keys();
                while (keys.hasNext()) {
                    String name = new File(keys.next()).getName();
                    if (name.length() == 0) continue;
                    byte[] rb = Base64.decode(receiptsJson.getString(name), Base64.DEFAULT);
                    if (BitmapFactory.decodeByteArray(rb, 0, rb.length) == null)
                        throw new Exception("A receipt photo in the backup is corrupt");
                    sn.receipts.put(name, rb);
                }
            }
        } catch (Exception e) {
            toast("Restore cancelled — " + e.getMessage() + ". Your current data is unchanged.");
            if(!welcomeDone) maybeShowWelcome();
            return;
        }
        String msg = "Backup from " + createdAt + "\n\n"
            + sn.txs.size() + " entries · " + sn.goals.size() + " goals · "
            + sn.budgets.size() + " budgets · " + sn.accounts.size() + " accounts\n"
            + "Profile: " + sn.profileName + (photoBytes != null ? " (with photo)" : "")
            + (sn.receipts.isEmpty() ? "" : "\nReceipt photos: " + sn.receipts.size()) + "\n\n"
            + "This replaces ALL current data in the app. Continue?";
        builder().setTitle("Restore backup?")
            .setMessage(msg)
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Restore", new DialogInterface.OnClickListener() {
                public void onClick(DialogInterface d, int w) { doRestore(sn, photoBytes); }
            }).show();
    }
    void deleteDirRecursive(File f) {
        if (f == null || !f.exists()) return;
        if (f.isDirectory()) {
            File[] kids = f.listFiles();
            if (kids != null) for (File k : kids) deleteDirRecursive(k);
        }
        f.delete();
    }
    void doRestore(Snapshot sn, byte[] photoBytes) {
        File safetyData = new File(getFilesDir(), "data-before-restore.json");
        File safetyPhoto = new File(getFilesDir(), "profile-before-restore.jpg");
        File safetyReceipts = new File(getFilesDir(), "receipts-before-restore");
        boolean hadPhoto = photoFile().exists();
        boolean hadReceipts = receiptsDir().exists();
        try {
            // safety copies of current data, kept until restore fully succeeds
            if (dataFile().exists()) copyFile(dataFile(), safetyData);
            if (hadPhoto) copyFile(photoFile(), safetyPhoto);
            deleteDirRecursive(safetyReceipts);
            if (hadReceipts && !receiptsDir().renameTo(safetyReceipts))
                throw new Exception("Could not set current receipts aside");
            applySnapshot(sn);
            // write restored receipt photos (old backups: none, dir stays empty)
            File rdir = receiptsDir();
            for (Map.Entry<String,byte[]> e : sn.receipts.entrySet()) {
                FileOutputStream rfos = new FileOutputStream(new File(rdir, e.getKey()));
                rfos.write(e.getValue()); rfos.close();
            }
            if (photoBytes != null) {
                FileOutputStream fos = new FileOutputStream(photoFile());
                fos.write(photoBytes); fos.close();
            } else if (photoFile().exists()) photoFile().delete();
            welcomeDone=true;
            save();
            loadProfilePhoto();
            safetyData.delete(); safetyPhoto.delete();
            deleteDirRecursive(safetyReceipts);
            settingsSection = null;
            screen = "Home"; show(screen);
            toast("Backup restored — " + sn.txs.size() + " entries");
        } catch (Exception e) {
            // roll back from safety copies
            try {
                if (safetyData.exists()) {
                    copyFile(safetyData, dataFile());
                    InputStream in = new FileInputStream(safetyData);
                    String txt = new String(readAllBytes(in, 0), "UTF-8"); in.close();
                    applySnapshot(parseSnapshot(new JSONObject(txt)));
                }
                if (hadPhoto && safetyPhoto.exists()) copyFile(safetyPhoto, photoFile());
                else if (photoFile().exists()) photoFile().delete();
                if (safetyReceipts.exists()) {
                    deleteDirRecursive(receiptsDir());
                    safetyReceipts.renameTo(receiptsDir());
                }
                loadProfilePhoto();
            } catch (Exception ignored) { }
            show(screen);
            toast("Restore failed, your previous data was kept: " + e.getMessage());
        }
    }

    // ---------- CSV import (Paisa etc.) ----------
    void showDataBackupDialog(){
        LinearLayout form=new LinearLayout(this); form.setOrientation(LinearLayout.VERTICAL);
        form.setPadding(dp(18),dp(8),dp(18),dp(6));
        form.addView(tv("Export a CSV from Paisa, then choose it here. Duplicates are skipped automatically, so importing the same file twice is safe \u2014 re-importing only adds what was missing, including transfers.",13,false,cMuted));
        addSpacer(form,10);
        final AlertDialog[] holder=new AlertDialog[1];
        String[][] items={
            {"Import from Paisa (CSV)","import"},
            {"Save backup to Downloads","bkdl"},
            {"Share backup file","bkshare"},
            {"Restore from backup file","restore"},
            {"Export CSV (share)","csv"}};
        for(final String[] item:items){
            boolean primary="import".equals(item[1]);
            Button b=btn(item[0],primary?cAccent:cInput,primary?cOnAccent:cText);
            b.setGravity(Gravity.START|Gravity.CENTER_VERTICAL); b.setPadding(dp(14),dp(12),dp(14),dp(12));
            b.setBackground(rippleBg(primary?cAccent:cInput,14));
            b.setOnClickListener(new View.OnClickListener(){ public void onClick(View v){
                if(holder[0]!=null) holder[0].dismiss();
                if("import".equals(item[1])) startImportPicker();
                else if("bkdl".equals(item[1])) saveBackupDownloads();
                else if("bkshare".equals(item[1])) shareBackup();
                else if("restore".equals(item[1])) startRestorePicker();
                else shareCsv();
            }});
            form.addView(b); addSpacer(form,8);
        }
        holder[0]=builder().setTitle("Data & Backup").setView(form)
            .setNegativeButton("Close",null).show();
    }
    void startImportPicker() {
        try {
            Intent i = new Intent(Intent.ACTION_OPEN_DOCUMENT);
            i.addCategory(Intent.CATEGORY_OPENABLE);
            i.setType("*/*");
            i.putExtra(Intent.EXTRA_MIME_TYPES,
                new String[]{"text/csv", "text/plain", "text/*", "application/csv",
                             "application/vnd.ms-excel", "*/*"});
            startActivityForResult(i, REQ_IMPORT);
        } catch (Exception e) { toast("No file picker available on this phone"); }
    }
    String displayName(Uri uri) {
        try {
            android.database.Cursor c = getContentResolver().query(uri, null, null, null, null);
            if (c != null) {
                int idx = c.getColumnIndex(android.provider.OpenableColumns.DISPLAY_NAME);
                if (idx >= 0 && c.moveToFirst()) { String n = c.getString(idx); c.close(); if (n != null) return n; }
                c.close();
            }
        } catch (Exception ignored) { }
        return "CSV file";
    }
    String decodeTextBytes(byte[] b) throws Exception {
        if (b.length >= 2 && (b[0] & 0xFF) == 0xFF && (b[1] & 0xFF) == 0xFE)
            return new String(b, 2, b.length - 2, "UTF-16LE");
        if (b.length >= 2 && (b[0] & 0xFF) == 0xFE && (b[1] & 0xFF) == 0xFF)
            return new String(b, 2, b.length - 2, "UTF-16BE");
        if (b.length >= 3 && (b[0] & 0xFF) == 0xEF && (b[1] & 0xFF) == 0xBB && (b[2] & 0xFF) == 0xBF)
            return new String(b, 3, b.length - 3, "UTF-8");
        int zeros = 0, sample = Math.min(b.length, 400);
        for (int i = 0; i < sample; i++) if (b[i] == 0) zeros++;
        if (sample > 0 && zeros > sample / 5) return new String(b, "UTF-16LE");
        return new String(b, "UTF-8");
    }

    static class PlanRow {
        CsvImporter.Row r; String currency, accountName, categoryName, note, description = "";
        String fromName = "", toName = "", fromCurrency = "", toCurrency = "";
    }
    static class ImportPlan {
        final ArrayList<PlanRow> rows = new ArrayList<PlanRow>();
        final ArrayList<String> newAccounts = new ArrayList<String>();   // "Name (CUR)"
        final ArrayList<String> newCategories = new ArrayList<String>();
        final ArrayList<String> newGoals = new ArrayList<String>();
        final HashMap<String, Double> goalTargets = new HashMap<String, Double>();
        final HashMap<String, String> goalCurrencies = new HashMap<String, String>();
        int duplicates = 0;
        String minDate = null, maxDate = null;
    }
    Account findAccount(String name, String cur) {
        for (Account a : accounts)
            if (a.name.equalsIgnoreCase(name) && a.currency.equals(cur)) return a;
        return null;
    }
    Account findAccountAny(String name) {
        Account fallback = null;
        for (Account a : accounts) if (a.name.equalsIgnoreCase(name)) {
            if (primaryCurrency.equals(a.currency)) return a;
            if (fallback == null) fallback = a;
        }
        return fallback;
    }
    Category findCategory(String name, String type) {
        for (Category c : categories)
            if (c.name.equalsIgnoreCase(name) && c.type.equals(type)) return c;
        return null;
    }
    Goal findGoal(String name) {
        for (Goal g : goals) if (g.name.equalsIgnoreCase(name)) return g;
        return null;
    }
    ImportPlan buildImportPlan(CsvImporter.Result res) {
        ImportPlan plan = new ImportPlan();
        HashSet<String> seen = new HashSet<String>();
        for (Tx t : txs) {
            Category c = categoryById(t.categoryId);
            Account a = accountById(t.accountId);
            // Both fingerprint variants (with and without description) so rows
            // imported before the title/description split still match as duplicates.
            String[] noteVariants = {
                CsvImporter.legacyNote(t.note, t.description, t.person, t.place),
                CsvImporter.legacyNote(t.note, t.person, t.place) };
            if ("transfer".equals(t.type)) {
                Account from = accountById(t.fromAccountId);
                Account to = accountById(t.toAccountId);
                for (String nv : noteVariants)
                    seen.add(CsvImporter.transferFingerprint(t.date, t.amount,
                            t.fromAccountId != 0 && from != null ? from.name : "",
                            t.toAccountId != 0 && to != null ? to.name : "", nv));
            } else {
                for (String nv : noteVariants)
                    seen.add(CsvImporter.fingerprint(t.date, t.amount, t.type,
                            c == null ? "" : c.name, a == null ? "" : a.name, nv));
            }
        }
        HashSet<String> plannedAcc = new HashSet<String>();
        HashSet<String> plannedCat = new HashSet<String>();
        for (CsvImporter.Row r : res.rows) {
            boolean isTransfer = "transfer".equals(r.type);
            String accountName = r.account.length() > 0 ? r.account : "Cash";
            String categoryName = r.category.length() > 0 ? r.category
                    : ("income".equals(r.type) ? "Other Income"
                    : "saving".equals(r.type) ? "General Savings"
                    : isTransfer ? "Transfer" : "Other Expense");
            String note = r.note;
            String currency;
            if (Currencies.isValid(r.currency)) {
                currency = Currencies.normalize(r.currency, primaryCurrency);
            } else if (r.currency.length() > 0) {
                currency = primaryCurrency;
                note = (note.length() > 0 ? note + " " : "") + "[orig. " + r.currency + "]";
            } else {
                Account existing = findAccountAny(accountName);
                currency = existing != null ? existing.currency : primaryCurrency;
            }
            String[] rowNoteVariants = {
                CsvImporter.legacyNote(note, r.description, r.person, r.place),
                CsvImporter.legacyNote(note, r.person, r.place) };
            boolean isDup = false;
            for (String nv : rowNoteVariants) {
                String fp = isTransfer
                        ? CsvImporter.transferFingerprint(r.date, r.amount, r.fromAccount, r.toAccount, nv)
                        : CsvImporter.fingerprint(r.date, r.amount, r.type, categoryName, accountName, nv);
                if (seen.contains(fp)) isDup = true;
            }
            if (isDup) { plan.duplicates++; continue; }
            for (String nv : rowNoteVariants) {
                String fp = isTransfer
                        ? CsvImporter.transferFingerprint(r.date, r.amount, r.fromAccount, r.toAccount, nv)
                        : CsvImporter.fingerprint(r.date, r.amount, r.type, categoryName, accountName, nv);
                seen.add(fp);
            }
            PlanRow pr = new PlanRow();
            pr.r = r; pr.currency = currency; pr.accountName = accountName;
            pr.categoryName = categoryName; pr.note = note; pr.description = r.description;
            if (isTransfer) {
                pr.fromName = r.fromAccount; pr.toName = r.toAccount;
                Account ef = pr.fromName.length() > 0 ? findAccountAny(pr.fromName) : null;
                Account et = pr.toName.length() > 0 ? findAccountAny(pr.toName) : null;
                pr.fromCurrency = ef != null && r.currency.length() == 0 ? ef.currency : currency;
                pr.toCurrency = et != null && r.currency.length() == 0 ? et.currency : currency;
                // keep both sides in the row currency when one was specified
                if (Currencies.isValid(r.currency)) {
                    pr.fromCurrency = currency; pr.toCurrency = currency;
                }
            }
            plan.rows.add(pr);
            if (plan.minDate == null || r.date.compareTo(plan.minDate) < 0) plan.minDate = r.date;
            if (plan.maxDate == null || r.date.compareTo(plan.maxDate) > 0) plan.maxDate = r.date;
            if (isTransfer) {
                String[][] sides = {{pr.fromName, pr.fromCurrency}, {pr.toName, pr.toCurrency}};
                for (String[] side : sides) {
                    if (side[0].length() == 0) continue;
                    String accKey = side[0].toLowerCase(Locale.US) + "|" + side[1];
                    if (findAccount(side[0], side[1]) == null && !plannedAcc.contains(accKey)) {
                        plannedAcc.add(accKey);
                        plan.newAccounts.add(side[0] + " (" + side[1] + ")");
                    }
                }
            } else {
                String accKey = accountName.toLowerCase(Locale.US) + "|" + currency;
                if (findAccount(accountName, currency) == null && !plannedAcc.contains(accKey)) {
                    plannedAcc.add(accKey);
                    plan.newAccounts.add(accountName + " (" + currency + ")");
                }
            }
            String catKey = categoryName.toLowerCase(Locale.US) + "|" + r.type;
            if (findCategory(categoryName, r.type) == null && !plannedCat.contains(catKey)) {
                plannedCat.add(catKey);
                plan.newCategories.add(categoryName);
            }
            if (r.goal.length() > 0) {
                Double cur = plan.goalTargets.get(r.goal);
                plan.goalTargets.put(r.goal, (cur == null ? 0 : cur) + r.amount);
                plan.goalCurrencies.put(r.goal, currency);
                if (findGoal(r.goal) == null && !plan.newGoals.contains(r.goal))
                    plan.newGoals.add(r.goal);
            }
        }
        return plan;
    }
    void handleImportPicked(Uri uri) {
        final CsvImporter.Result res;
        final String fileName = displayName(uri);
        try {
            InputStream in = getContentResolver().openInputStream(uri);
            if (in == null) throw new Exception("Could not open file");
            byte[] bytes = readAllBytes(in, 25L * 1024 * 1024);
            in.close();
            if (bytes.length == 0) throw new Exception("The file is empty");
            res = CsvImporter.parse(decodeTextBytes(bytes));
        } catch (Exception e) {
            builder().setTitle("Import failed")
                .setMessage(e.getMessage() + "\n\nYour current data is unchanged.")
                .setPositiveButton("OK", null).show();
            return;
        }
        if (res.error != null) {
            builder().setTitle("Import failed")
                .setMessage(res.error + "\n\nYour current data is unchanged. If this came from Paisa, the first line (header row) of the CSV is enough to help adapt the importer.")
                .setPositiveButton("OK", null).show();
            return;
        }
        final ImportPlan plan = buildImportPlan(res);
        // totals per type + currency
        HashMap<String, double[]> totals = new HashMap<String, double[]>();
        for (PlanRow pr : plan.rows) {
            String k = pr.r.type + "|" + pr.currency;
            double[] v = totals.get(k);
            if (v == null) { v = new double[2]; totals.put(k, v); }
            v[0]++; v[1] += pr.r.amount;
        }
        StringBuilder msg = new StringBuilder();
        msg.append(fileName).append("\n\n");
        msg.append(res.totalDataRows).append(" rows found · ")
           .append(plan.rows.size()).append(" to import\n");
        java.util.LinkedHashSet<String> importCurrencies = new java.util.LinkedHashSet<String>();
        importCurrencies.add(primaryCurrency);
        for (PlanRow pr : plan.rows) importCurrencies.add(pr.currency);
        for (String type : new String[]{"income", "expense", "saving"})
            for (String cur : importCurrencies) {
                double[] v = totals.get(type + "|" + cur);
                if (v != null) msg.append("• ").append(type).append(": ")
                    .append((int) v[0]).append(" entries, ")
                    .append(String.format(Locale.US, "%s %,.2f", cur, v[1])).append("\n");
            }
        if (plan.minDate != null)
            msg.append("Dates: ").append(plan.minDate).append(" to ").append(plan.maxDate).append("\n");
        if (plan.duplicates > 0)
            msg.append("Duplicates skipped: ").append(plan.duplicates).append("\n");
        // transfers: count, net balance effect, per-account effect
        int transferCount = 0, assumedCount = 0;
        HashMap<String, Double> transferNet = new HashMap<String, Double>();
        HashMap<String, Double> accountNet = new HashMap<String, Double>();
        HashMap<String, Double> projected = new HashMap<String, Double>();
        for (String cur : importCurrencies)
            projected.put(cur, balanceFor(cur));
        for (PlanRow pr : plan.rows) {
            double effect;
            if ("transfer".equals(pr.r.type)) {
                transferCount++;
                if (pr.r.assumedDirection) assumedCount++;
                effect = CsvImporter.netBalanceEffect(pr.r);
                Double tn = transferNet.get(pr.currency);
                transferNet.put(pr.currency, (tn == null ? 0 : tn) + effect);
                if (pr.fromName.length() > 0) {
                    String k = pr.fromName + " (" + pr.fromCurrency + ")";
                    Double v = accountNet.get(k);
                    accountNet.put(k, (v == null ? 0 : v) - pr.r.amount);
                }
                if (pr.toName.length() > 0) {
                    String k = pr.toName + " (" + pr.toCurrency + ")";
                    Double v = accountNet.get(k);
                    accountNet.put(k, (v == null ? 0 : v) + pr.r.amount);
                }
            } else {
                effect = "income".equals(pr.r.type) ? pr.r.amount : -pr.r.amount;
            }
            Double pv = projected.get(pr.currency);
            projected.put(pr.currency, (pv == null ? 0 : pv) + effect);
        }
        if (transferCount > 0) {
            msg.append("\u2022 transfer: ").append(transferCount).append(" entries");
            for (String cur : importCurrencies) {
                Double tn = transferNet.get(cur);
                if (tn != null && tn.doubleValue() != 0)
                    msg.append(", net ").append(tn.doubleValue() > 0 ? "+" : "\u2212")
                       .append(String.format(Locale.US, "%s %,.2f", cur, Math.abs(tn.doubleValue())));
            }
            msg.append(" (balance only, not income/spending)\n");
            ArrayList<Map.Entry<String, Double>> nets =
                new ArrayList<Map.Entry<String, Double>>(accountNet.entrySet());
            Collections.sort(nets, new Comparator<Map.Entry<String, Double>>() {
                public int compare(Map.Entry<String, Double> a, Map.Entry<String, Double> b) {
                    return Double.compare(Math.abs(b.getValue()), Math.abs(a.getValue()));
                }});
            int shownNet = 0;
            for (Map.Entry<String, Double> e : nets) {
                if (e.getValue().doubleValue() == 0 || shownNet >= 5) continue;
                msg.append("   ").append(e.getKey()).append(": ")
                   .append(e.getValue().doubleValue() > 0 ? "+" : "\u2212")
                   .append(String.format(Locale.US, "%,.2f", Math.abs(e.getValue().doubleValue())))
                   .append("\n");
                shownNet++;
            }
            if (assumedCount > 0)
                msg.append("   (").append(assumedCount)
                   .append(" transfer(s) had no direction in the file \u2014 counted as money in. Check the net above.)\n");
        }
        for (String cur : importCurrencies) {
            Double pv = projected.get(cur);
            if (pv != null && pv.doubleValue() < 0)
                msg.append("\nNote: ").append(cur).append(" balance after import would be ")
                   .append(String.format(Locale.US, "%s %,.2f", cur, pv.doubleValue()))
                   .append(". An opening balance or transfers may be missing from the file \u2014 you can reconcile later with Accounts \u2192 tap account \u2192 Adjust balance.\n");
        }
        if (res.invalidRows > 0)
            msg.append("Invalid rows skipped: ").append(res.invalidRows).append("\n");
        if (res.otherCurrencyRows > 0)
            msg.append("Unknown-currency rows: ").append(res.otherCurrencyRows)
               .append(" (imported as ").append(primaryCurrency)
               .append(", original currency noted)\n");
        if (!plan.newAccounts.isEmpty())
            msg.append("New accounts: ").append(joinList(plan.newAccounts)).append("\n");
        if (!plan.newCategories.isEmpty())
            msg.append("New categories: ").append(joinList(plan.newCategories)).append("\n");
        if (!plan.newGoals.isEmpty())
            msg.append("New goals: ").append(joinList(plan.newGoals)).append("\n");
        if (res.inferredTypeNote.length() > 0)
            msg.append("\n").append(res.inferredTypeNote).append("\n");
        if (plan.rows.isEmpty()) {
            msg.append("\nNothing new to import — everything is already in the app or was skipped.");
            builder().setTitle("Import preview").setMessage(msg.toString())
                .setPositiveButton("OK", null).show();
            return;
        }
        builder().setTitle("Import preview").setMessage(msg.toString())
            .setNegativeButton("Cancel", null)
            .setPositiveButton("Import", new DialogInterface.OnClickListener() {
                public void onClick(DialogInterface d, int w) { commitImport(plan); }
            }).show();
    }
    String joinList(ArrayList<String> list) {
        StringBuilder sb = new StringBuilder();
        int shown = Math.min(list.size(), 8);
        for (int i = 0; i < shown; i++) { if (i > 0) sb.append(", "); sb.append(list.get(i)); }
        if (list.size() > shown) sb.append(" +").append(list.size() - shown).append(" more");
        return sb.toString();
    }
    void commitImport(ImportPlan plan) {
        File safety = new File(getFilesDir(), "data-before-import.json");
        try {
            if (dataFile().exists()) copyFile(dataFile(), safety);
            int transfersImported = 0;
            for (PlanRow pr : plan.rows) {
                Account acc = findAccount(pr.accountName, pr.currency);
                if (acc == null) { acc = addAccount(pr.accountName, pr.currency, 0); if(pr.r.accountEmoji!=null&&pr.r.accountEmoji.trim().length()>0) acc.emoji=pr.r.accountEmoji.trim(); }
                Category cat = findCategory(pr.categoryName, pr.r.type);
                if (cat == null) { cat = addCategory(pr.categoryName, pr.r.type); if(pr.r.categoryEmoji!=null&&pr.r.categoryEmoji.trim().length()>0) cat.emoji=pr.r.categoryEmoji.trim(); }
                Account fromAcc = null, toAcc = null;
                if ("transfer".equals(pr.r.type)) {
                    transfersImported++;
                    if (pr.fromName.length() > 0) {
                        fromAcc = findAccount(pr.fromName, pr.fromCurrency);
                        if (fromAcc == null) { fromAcc = addAccount(pr.fromName, pr.fromCurrency, 0); if(pr.r.accountEmoji!=null&&pr.r.accountEmoji.trim().length()>0) fromAcc.emoji=pr.r.accountEmoji.trim(); }
                    }
                    if (pr.toName.length() > 0) {
                        toAcc = findAccount(pr.toName, pr.toCurrency);
                        if (toAcc == null) { toAcc = addAccount(pr.toName, pr.toCurrency, 0); if(pr.r.accountEmoji!=null&&pr.r.accountEmoji.trim().length()>0) toAcc.emoji=pr.r.accountEmoji.trim(); }
                    }
                    acc = fromAcc != null ? fromAcc : toAcc;
                }
                long goalId = 0;
                if (pr.r.goal.length() > 0) {
                    Goal g = findGoal(pr.r.goal);
                    if (g == null) {
                        g = new Goal(); g.id = nextId++; g.name = pr.r.goal;
                        Double target = plan.goalTargets.get(pr.r.goal);
                        g.target = target == null ? pr.r.amount : target;
                        String gc = plan.goalCurrencies.get(pr.r.goal);
                        g.currency = gc == null ? pr.currency : gc;
                        g.deadline = "";
                        goals.add(g);
                    }
                    goalId = g.id;
                }
                Tx t = new Tx();
                t.id = nextId++; t.type = pr.r.type; t.amount = pr.r.amount;
                t.categoryId = cat.id; t.accountId = acc.id;
                t.fromAccountId = fromAcc != null ? fromAcc.id : 0;
                t.toAccountId = toAcc != null ? toAcc.id : 0;
                t.date = pr.r.date; t.time = pr.r.time; t.note = pr.note;
                t.description = pr.description; t.goalId = goalId;
                t.person = pr.r.person; t.place = pr.r.place;
                txs.add(t);
            }
            FileOutputStream fos = new FileOutputStream(dataFile());
            fos.write(buildDataJson().toString().getBytes("UTF-8"));
            fos.close();
            screen = "Home"; show(screen);
            StringBuilder done = new StringBuilder();
            done.append("Imported ").append(plan.rows.size()).append(" entries.");
            if (transfersImported > 0)
                done.append("\nIncluding ").append(transfersImported)
                    .append(" transfers (balance only).");
            if (plan.duplicates > 0)
                done.append("\n").append(plan.duplicates).append(" duplicates were skipped.");
            if (!plan.newAccounts.isEmpty())
                done.append("\nNew accounts: ").append(joinList(plan.newAccounts));
            if (!plan.newCategories.isEmpty())
                done.append("\nNew categories: ").append(joinList(plan.newCategories));
            builder().setTitle("Import complete").setMessage(done.toString())
                .setPositiveButton("OK", null).show();
        } catch (Exception e) {
            try {
                if (safety.exists()) {
                    copyFile(safety, dataFile());
                    InputStream in = new FileInputStream(safety);
                    String txt = new String(readAllBytes(in, 0), "UTF-8"); in.close();
                    applySnapshot(parseSnapshot(new JSONObject(txt)));
                }
            } catch (Exception ignored) { }
            show(screen);
            toast("Import failed, your previous data was kept: " + e.getMessage());
        }
    }

    protected void onActivityResult(int requestCode, int resultCode, Intent data) {
        super.onActivityResult(requestCode, resultCode, data);
        if (resultCode != RESULT_OK || data == null || data.getData() == null) {
            if(requestCode==REQ_RESTORE && !welcomeDone) maybeShowWelcome();
            return;
        }
        if (requestCode == REQ_PHOTO) handlePhotoPicked(data.getData());
        else if (requestCode == REQ_RESTORE) handleRestorePicked(data.getData());
        else if (requestCode == REQ_IMPORT) handleImportPicked(data.getData());
        else if (requestCode == REQ_RECEIPT) handleReceiptPicked(data.getData());
    }
}
