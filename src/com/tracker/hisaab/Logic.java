package com.tracker.hisaab;

import java.text.SimpleDateFormat;
import java.util.Calendar;
import java.util.Date;
import java.util.Locale;
import java.util.Set;
import java.util.ArrayList;
import java.util.List;

/** Pure, JVM-testable arithmetic for loans, streaks, backup reminders and emoji defaults. */
public class Logic {
    /** Amount still outstanding on a loan (never negative). */
    public static double loanOutstanding(double amount, double repaid) {
        return Math.max(0, round2(amount - repaid));
    }

    /** Balance effect of creating a loan: lending sends money out (-),
     *  borrowing brings money in (+). Recorded as a transfer, so it never
     *  counts as income or spending. */
    public static double loanCreateEffect(String direction, double amount) {
        return "borrowed".equals(direction) ? amount : -amount;
    }

    /** Balance effect of a repayment: being repaid brings money in (+),
     *  repaying what you borrowed sends money out (-). */
    public static double loanRepayEffect(String direction, double amount) {
        return "borrowed".equals(direction) ? -amount : amount;
    }

    /** Apply a repayment, capped at the outstanding amount. Returns new repaid total. */
    public static double applyRepayment(double amount, double repaid, double payment) {
        double pay = Math.max(0, Math.min(payment, loanOutstanding(amount, repaid)));
        return round2(repaid + pay);
    }

    public static double round2(double v) { return Math.round(v * 100.0) / 100.0; }

    /** Consecutive days with at least one entry, ending today (or yesterday
     *  if nothing logged yet today, so the streak is not shown broken early). */
    public static int entryStreak(Set<String> entryDates, String today) {
        try {
            SimpleDateFormat f = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
            Calendar c = Calendar.getInstance();
            c.setTime(f.parse(today));
            if (!entryDates.contains(today)) c.add(Calendar.DAY_OF_MONTH, -1);
            int streak = 0;
            while (entryDates.contains(f.format(c.getTime()))) {
                streak++;
                c.add(Calendar.DAY_OF_MONTH, -1);
            }
            return streak;
        } catch (Exception e) { return 0; }
    }

    /** True when no backup was ever exported or the last one is over 7 days old. */
    public static boolean backupDue(long lastBackupAt, long nowMillis) {
        if (lastBackupAt <= 0) return true;
        return nowMillis - lastBackupAt > 7L * 24 * 60 * 60 * 1000;
    }

    /** Default emoji for a category name (keyword match, order matters). */
    public static String defaultCategoryEmoji(String name, String type) {
        String n = name == null ? "" : name.toLowerCase(Locale.US);
        if (containsAny(n, "remittance", "transfer to bd", "send money")) return "\uD83D\uDCB8"; // 💸
        if (containsAny(n, "house fund", "home fund")) return "\uD83C\uDFE1"; // 🏡
        if (containsAny(n, "emergency")) return "\uD83D\uDE91"; // 🚑
        if (containsAny(n, "salad", "healthy")) return "\uD83E\uDD57"; // 🥗
        if (containsAny(n, "grocer", "supermarket", "market")) return "\uD83D\uDED2"; // 🛒
        if (containsAny(n, "food", "breakfast", "lunch", "dinner", "restaurant", "meal", "snack", "fruit", "coffee", "tea")) return "\uD83E\uDD6A"; // 🥪
        if (containsAny(n, "transport", "car", "fuel", "petrol", "taxi", "bus", "travel")) return "\uD83D\uDE97"; // 🚗
        if (containsAny(n, "rent", "housing", "house", "home")) return "\uD83C\uDFE0"; // 🏠
        if (containsAny(n, "family", "kids", "children")) return "\uD83D\uDC6A"; // 👪
        if (containsAny(n, "bill", "utility", "electric", "water")) return "\uD83E\uDDFE"; // 🧾
        if (containsAny(n, "shopping", "clothes", "shoes")) return "\uD83D\uDECD\uFE0F"; // 🛍️
        if (containsAny(n, "health", "medicine", "medical", "doctor", "pharmacy")) return "\uD83D\uDC8A"; // 💊
        if (containsAny(n, "education", "school", "course", "book")) return "\uD83D\uDCDA"; // 📚
        if (containsAny(n, "salary", "income", "bonus", "wage")) return "\uD83D\uDCB0"; // 💰
        if (containsAny(n, "part time", "part-time", "business", "work", "job")) return "\uD83D\uDCBC"; // 💼
        if (containsAny(n, "internet", "wifi", "mobile data", "phone")) return "\uD83C\uDF10"; // 🌐
        if (containsAny(n, "ticket", "flight", "air")) return "\uD83C\uDF9F\uFE0F"; // 🎟️
        if (containsAny(n, "entertainment", "movie", "cinema", "game")) return "\uD83C\uDF7F"; // 🍿
        if (containsAny(n, "saving", "savings", "deposit")) return "\uD83D\uDC37"; // 🐷
        if (containsAny(n, "transfer", "adjustment")) return "\u21C4"; // ⇄
        if (containsAny(n, "gift")) return "\uD83C\uDF81"; // 🎁
        if (containsAny(n, "other")) return "\uD83D\uDCE6"; // 📦
        if ("income".equals(type)) return "\uD83D\uDCB0";
        if ("saving".equals(type)) return "\uD83D\uDC37";
        if ("transfer".equals(type)) return "\u21C4";
        return "\uD83C\uDFF7\uFE0F"; // 🏷️
    }

    /** Default emoji for an account name. */
    public static String defaultAccountEmoji(String name, String currency) {
        String n = name == null ? "" : name.toLowerCase(Locale.US);
        if (containsAny(n, "mobile", "bkash", "nagad", "rocket", "wallet app")) return "\uD83D\uDCF1"; // 📱
        if (containsAny(n, "card", "visa", "mastercard")) return "\uD83D\uDCB3"; // 💳
        if (containsAny(n, "bank", "savings account")) return "\uD83C\uDFE6"; // 🏦
        if (containsAny(n, "cash")) return "\uD83D\uDCB5"; // 💵
        if (containsAny(n, "saving")) return "\uD83D\uDC37"; // 🐷
        if (containsAny(n, "personal", "my account")) return "\uD83D\uDC64"; // 👤
        return "\uD83D\uDC5B"; // 👛
    }

    static boolean containsAny(String s, String... keys) {
        for (String k : keys) if (s.contains(k)) return true;
        return false;
    }

    /** "20:58" -> "8:58 PM"; "" or invalid -> "". */
    public static String formatTime12(String hhmm) {
        if (hhmm == null) return "";
        String[] p = hhmm.trim().split(":");
        if (p.length != 2) return "";
        try {
            int h = Integer.parseInt(p[0]), m = Integer.parseInt(p[1]);
            if (h < 0 || h > 23 || m < 0 || m > 59) return "";
            String ap = h >= 12 ? "PM" : "AM";
            int h12 = h % 12; if (h12 == 0) h12 = 12;
            return h12 + ":" + String.format(Locale.US, "%02d", m) + " " + ap;
        } catch (Exception e) { return ""; }
    }

    /** Sort key for entry time within a day: empty time sorts last (desc order). */
    public static String timeSortKey(String hhmm) {
        return (hhmm == null || hhmm.length() == 0) ? "" : hhmm;
    }

    /** Time-of-day greeting: 05-11 morning, 12-16 afternoon,
     *  17-20 evening, 21-04 night. */
    public static String greetingForHour(int hour) {
        if (hour >= 5 && hour < 12) return "Good morning";
        if (hour >= 12 && hour < 17) return "Good afternoon";
        if (hour >= 17 && hour < 21) return "Good evening";
        return "Good night";
    }

    /** Casual greetings mixed with the time-of-day one (v3.8). */
    public static final String[] CASUAL_GREETINGS = {
        "Hey", "Hiya", "Howdy", "Hello", "Hi there", "Hey there"
    };

    /** Deterministic greeting for a seed: the time-of-day greeting is in
        the rotation twice so it stays common, casual ones share the rest.
        Same seed + hour always gives the same greeting (no flicker on
        recompose); a new app-open seed / daypart can change it. */
    public static String greetingFor(int hour, int seed) {
        String[] options = new String[CASUAL_GREETINGS.length + 2];
        options[0] = greetingForHour(hour);
        options[1] = greetingForHour(hour);
        System.arraycopy(CASUAL_GREETINGS, 0, options, 2,
            CASUAL_GREETINGS.length);
        int idx = ((seed % options.length) + options.length) % options.length;
        return options[idx];
    }

    /** "Dec 26" chip label for a yyyy-MM month key (v3.8). */
    public static String monthChipLabel(String monthKey) {
        try {
            return new SimpleDateFormat("MMM yy", Locale.US).format(
                new SimpleDateFormat("yyyy-MM", Locale.US)
                    .parse(monthKey.substring(0, 7)));
        } catch (Exception e) { return monthKey; }
    }

    /** "Dec '26" label for a yyyy-MM month key (v3.8). */
    public static String monthYearShortLabel(String monthKey) {
        try {
            return new SimpleDateFormat("MMM ''yy", Locale.US).format(
                new SimpleDateFormat("yyyy-MM", Locale.US)
                    .parse(monthKey.substring(0, 7)));
        } catch (Exception e) { return monthKey; }
    }

    /** 120 short original lines about saving, spending and daily hisaab. */
    public static final String[] QUOTES = {
        "Small coins saved daily become a quiet safety net.",
        "Spend with a plan and sleep with a calm mind.",
        "Patience turns little savings into lasting strength.",
        "Avoid debt today and buy freedom tomorrow.",
        "A family budget is love written in numbers.",
        "Quiet wealth grows without showing off.",
        "Check your hisaab daily and stay in control.",
        "Tiny habits build a strong money life.",
        "Every remittance carries care across distance.",
        "Gratitude makes enough feel truly enough.",
        "Save first, then spend what remains with peace.",
        "A clear list stops needless spending.",
        "Slow saving is still real progress.",
        "Borrow only when the need is truly urgent.",
        "Teach children that coins have value.",
        "Real wealth is time, health, and calm.",
        "Five minutes of hisaab saves hours of worry.",
        "Track every expense, even the smallest one.",
        "Money sent home can build a bright future.",
        "Thankful hearts spend with greater wisdom.",
        "Put aside a little before the day begins.",
        "Want less, need less, worry less.",
        "Patience pays more than quick spending.",
        "Debt steals choices from tomorrow.",
        "Share goals at home and save together.",
        "Wealth whispers; it does not shout.",
        "Write it down and the truth becomes clear.",
        "Small steps repeated daily change everything.",
        "Support family with love and a wise plan.",
        "Gratitude turns simple meals into feasts.",
        "A saved coin today helps on a hard day.",
        "Price is not value; choose with care.",
        "Wait one day before a big purchase.",
        "Pay dues on time and protect your name.",
        "Home grows stronger when money is managed well.",
        "Simple living leaves room for peace.",
        "Daily hisaab keeps surprises small.",
        "One good habit can repair a budget.",
        "Send home with purpose, save with hope.",
        "Count blessings before counting expenses.",
        "Emergency savings bring quiet confidence.",
        "Spend on needs first, wants second.",
        "Growth takes time, like a young tree.",
        "Interest grows fast; freedom grows faster without it.",
        "A shared meal costs little and means much.",
        "Rich is having enough and knowing it.",
        "Review the week and learn from numbers.",
        "Carry a list and avoid impulse buys.",
        "Distance fades when care reaches home.",
        "A grateful mind finds wealth in small things.",
        "Save for goals, not only for problems.",
        "Cheap can be costly if it breaks soon.",
        "Calm decisions beat rushed spending.",
        "Clear one debt, then breathe easier.",
        "Family first means planning beyond today.",
        "Keep wealth quiet and kindness visible.",
        "Know where money goes each single day.",
        "Drink water, walk more, spend less.",
        "Remittance with planning helps twice.",
        "Gratitude softens every hard season.",
        "Little by little, the jar becomes full.",
        "A budget is a map, not a cage.",
        "Patience today prevents regret tomorrow.",
        "Do not borrow for things that fade fast.",
        "Talk about money at home with respect.",
        "True security is not for display.",
        "Hisaab daily, worry rarely.",
        "Fix one leak in spending each week.",
        "Money for home should also build savings.",
        "Thank life for work, health, and family.",
        "Start saving small; start saving now.",
        "Sale prices still cost real money.",
        "Good money habits need steady time.",
        "Debt free days feel light and bright.",
        "Protect family with savings for rainy days.",
        "Wealth built slowly lasts longer.",
        "Numbers tell a story; read it daily.",
        "Cook at home and save with flavor.",
        "Every transfer home is a promise kept.",
        "Gratitude makes work feel meaningful.",
        "A coin saved is a choice preserved.",
        "Think twice, spend once, enjoy fully.",
        "Patience turns income into assets.",
        "Avoid loans for show and status.",
        "Children learn money by watching home.",
        "Quiet wealth sleeps well at night.",
        "Close the day with honest hisaab.",
        "Small habits compound like interest.",
        "Plan remittance dates and avoid stress.",
        "Be thankful for progress, however small.",
        "Savings give courage to say no.",
        "Buy quality once rather than often.",
        "Time rewards those who save steadily.",
        "Pay yourself before paying shops.",
        "Love at home grows with shared plans.",
        "Enough is a beautiful place to live.",
        "Track income, expenses, and dreams together.",
        "Walk past temptation; keep your goal.",
        "Home is built by sacrifice and care.",
        "Gratitude turns earnings into contentment.",
        "Future you will thank present you.",
        "Spending less is earning more quietly.",
        "Patience is profit without risk.",
        "Debt is heavy; travel through life light.",
        "Family security begins with one savings account.",
        "Wealth is freedom, not applause.",
        "Daily hisaab builds monthly confidence.",
        "Repair, reuse, and respect your money.",
        "Send love home, and keep some saved.",
        "Thankful people waste less and share more.",
        "Save today for choices tomorrow.",
        "A calm wallet supports a calm home.",
        "Slow and steady wins money peace.",
        "Borrow less, plan more, live free.",
        "Home budgets work when everyone helps.",
        "Quiet wealth needs no audience.",
        "Write expenses before memory fades.",
        "One small habit today, stronger tomorrow.",
        "Remittance planned well brings double joy.",
        "Gratitude is wealth no one can steal."
    };

    /** Random quote index, never repeating the current one. */
    public static int nextQuoteIndex(int current, java.util.Random rnd) {
        if (QUOTES.length <= 1) return 0;
        int idx;
        do { idx = rnd.nextInt(QUOTES.length); } while (idx == current);
        return idx;
    }

    public static String datePlusDays(String date, int days) {
        try {
            SimpleDateFormat f = new SimpleDateFormat("yyyy-MM-dd", Locale.US);
            Calendar c = Calendar.getInstance();
            c.setTime(f.parse(date));
            c.add(Calendar.DAY_OF_MONTH, days);
            Date d = c.getTime();
            return f.format(d);
        } catch (Exception e) { return date; }
    }

    // ---------- v2.7 settings preferences (pure helpers) ----------
    /** Canonical bottom-nav order: Home first, then the user's saved order of
     *  Accounts/Reports/Search, repairing missing/duplicate/unknown entries. */
    public static List<String> normalizeNavOrder(String saved) {
        String[] movable = {"Accounts", "Reports", "Search"};
        ArrayList<String> out = new ArrayList<String>();
        out.add("Home");
        if (saved != null) {
            for (String part : saved.split(",")) {
                String v = part.trim();
                for (String m : movable)
                    if (m.equals(v) && !out.contains(v)) out.add(v);
            }
        }
        for (String m : movable) if (!out.contains(m)) out.add(m);
        return out;
    }
    public static String navOrderCsv(List<String> order) {
        StringBuilder sb = new StringBuilder();
        for (String v : order) {
            if ("Home".equals(v)) continue;
            if (sb.length() > 0) sb.append(',');
            sb.append(v);
        }
        return sb.toString();
    }
    /** Move one movable nav destination up/down; Home stays first. Returns new csv. */
    public static String moveNavItem(String saved, String item, int delta) {
        List<String> order = normalizeNavOrder(saved);
        int i = order.indexOf(item);
        int j = i + delta;
        if (i < 1 || j < 1 || j >= order.size()) return navOrderCsv(order);
        order.set(i, order.get(j));
        order.set(j, item);
        return navOrderCsv(order);
    }
    /** Valid choice or fallback (preference migration / old backups). */
    public static String choiceOr(String value, String fallback, String... allowed) {
        if (value != null) for (String a : allowed) if (a.equals(value)) return value;
        return fallback;
    }
    /** Date display pattern for a format preference. */
    public static String datePattern(String pref, boolean withWeekday) {
        String base;
        if ("mdy".equals(pref)) base = "MMM d, yyyy";
        else if ("slash".equals(pref)) base = "dd/MM/yyyy";
        else base = "d MMM yyyy";
        return withWeekday ? "EEE, " + base : base;
    }
    public static String shortDatePattern(String pref) {
        if ("mdy".equals(pref)) return "MMM d";
        if ("slash".equals(pref)) return "dd/MM";
        return "d MMM";
    }
    public static String formatDatePref(String isoDate, String pref, boolean withWeekday) {
        try {
            Date d = new SimpleDateFormat("yyyy-MM-dd", Locale.US).parse(isoDate);
            return new SimpleDateFormat(datePattern(pref, withWeekday), Locale.US).format(d);
        } catch (Exception e) { return isoDate; }
    }
    /** Amount text honoring the decimals preference (no currency symbol). */
    public static String formatAmount(double v, boolean decimals) {
        return String.format(Locale.US, decimals ? "%,.2f" : "%,.0f", v);
    }
    // ---------- v2.9 detail / swipe helpers ----------
    /** Share of a total as a percentage (0 when total is 0). */
    public static double percentShare(double part, double total) {
        if (total == 0) return 0;
        return part / total * 100.0;
    }
    /** Percent change vs previous; null when previous is zero. */
    public static Double percentChange(double current, double previous) {
        if (previous == 0) return null;
        return Double.valueOf((current - previous) / Math.abs(previous) * 100.0);
    }
    /** Where a swiped row should snap: -reveal (Edit, swiped left),
     *  +reveal (Delete, swiped right), or 0 (closed). */
    public static float swipeSnapTarget(float translationX, float revealPx) {
        if (revealPx <= 0) return 0f;
        if (translationX <= -revealPx * 0.45f) return -revealPx;
        if (translationX >= revealPx * 0.45f) return revealPx;
        return 0f;
    }
    /** Average amount per entry (0 when no entries). */
    public static double averagePerEntry(double total, int count) {
        return count <= 0 ? 0 : round2(total / count);
    }

    /** Home overview card keys in display order. */
    public static final String[] HOME_CARDS = {
        "accounts","categories","week","last30","budgets","goals",
        "templates","people","places","loans","habits"
    };

    // ---------- v3.3 categories / icons / themes ----------
    /** Fresh-install default categories only. Restored/existing categories are
     *  NEVER mapped, merged or renamed (v3.3 critical rule). */
    public static final String[] DEFAULT_CATEGORIES = {
        "Bills","Rent","Travel","Food","Transport","Shopping","Entertainment",
        "Health","Education","Utilities","Housing","Groceries","Others",
        "Salary","Business","Gifts","Investments","Savings"
    };
    public static String defaultCategoryType(String name){
        if(name==null) return "expense";
        String n=name.trim();
        if(n.equalsIgnoreCase("Salary")||n.equalsIgnoreCase("Business")
                ||n.equalsIgnoreCase("Gifts")||n.equalsIgnoreCase("Investments")) return "income";
        if(n.equalsIgnoreCase("Savings")) return "saving";
        return "expense";
    }
    public static String categorySlug(String name){
        return name==null?"misc":name.toLowerCase(Locale.US).replaceAll("[^a-z0-9]+","_").replaceAll("^_+|_+$","");
    }
    public static boolean isDefaultCategory(String name){
        if(name==null) return false;
        for(String c:DEFAULT_CATEGORIES) if(c.equalsIgnoreCase(name.trim())) return true;
        return false;
    }
    /** v3.3: categories are preserved exactly; there is no mapping any more. */
    public static String mapOldCategory(String name,String type){ return null; }

    /** Category icon library: slug, label, glyph, pastel bg, ink.
     *  Stored in Category.emoji as "icon:<slug>" (backup-compatible). */
    public static final String[][] ICON_LIBRARY = {
        {"bills","Bills","\u25A4","#D6EAF8","#1B3A5C"},
        {"rent","Rent","\u2302","#E4DEF7","#3B2A6B"},
        {"travel","Travel","\u2708","#C8F2EC","#0B4F45"},
        {"food","Food","\uD83C\uDF74","#FBDCE0","#6E1F2A"},
        {"transport","Transport","\uD83D\uDE97","#D3F2D8","#14532D"},
        {"shopping","Shopping","\uD83D\uDECD","#D6EAF8","#1B3A5C"},
        {"entertainment","Entertainment","\uD83C\uDFAE","#E4DEF7","#3B2A6B"},
        {"health","Health","\u271A","#C8F2EC","#0B4F45"},
        {"education","Education","\uD83C\uDF93","#FDEBC8","#6B4A08"},
        {"utilities","Utilities","\uD83D\uDCA1","#FDEBC8","#6B4A08"},
        {"housing","Housing","\u2302","#FBDCE0","#6E1F2A"},
        {"groceries","Groceries","\uD83D\uDED2","#FBE3D3","#7A3B12"},
        {"others","Others","\u24D8","#FBE3D3","#7A3B12"},
        {"salary","Salary","\uD83C\uDFE6","#C8F2EC","#0B4F45"},
        {"business","Business","\uD83D\uDCBC","#D3F2D8","#14532D"},
        {"gifts","Gifts","\uD83C\uDF81","#E4DEF7","#3B2A6B"},
        {"investments","Investments","\uD83D\uDCC8","#D6EAF8","#1B3A5C"},
        {"savings","Savings","\uD83D\uDC37","#FBDCE0","#6E1F2A"},
        {"coffee","Coffee","\u2615","#EFE0D0","#5C3A21"},
        {"dining","Dining","\uD83C\uDF7D","#FBE3D3","#7A3B12"},
        {"fuel","Fuel","\u26FD","#FDEBC8","#6B4A08"},
        {"car","Car","\uD83D\uDE99","#DCE6F2","#243A56"},
        {"transit","Transit","\uD83D\uDE8C","#C8F2EC","#0B4F45"},
        {"parking","Parking","P","#D6EAF8","#1B3A5C"},
        {"medical","Medical","\uD83E\uDE7A","#C8F2EC","#0B4F45"},
        {"pharmacy","Pharmacy","\uD83D\uDC8A","#FBDCE0","#6E1F2A"},
        {"fitness","Fitness","\uD83C\uDFCB","#FBE3D3","#7A3B12"},
        {"hotel","Hotel","\uD83D\uDECF","#FDEBC8","#6B4A08"},
        {"phone","Phone","\uD83D\uDCF1","#E4DEF7","#3B2A6B"},
        {"internet","Internet","\uD83C\uDF10","#D6EAF8","#1B3A5C"},
        {"water","Water","\uD83D\uDCA7","#D6EAF8","#1B3A5C"},
        {"electric","Electric","\u26A1","#FDEBC8","#6B4A08"},
        {"childcare","Childcare","\uD83D\uDC76","#FBE3D3","#7A3B12"},
        {"pets","Pets","\uD83D\uDC3E","#EFE0D0","#5C3A21"},
        {"clothing","Clothing","\uD83D\uDC55","#E4DEF7","#3B2A6B"},
        {"personal_care","Personal Care","\u2702","#FBDCE0","#6E1F2A"},
        {"streaming","Streaming","\u25B6","#E4DEF7","#3B2A6B"},
        {"insurance","Insurance","\uD83D\uDEE1","#C8F2EC","#0B4F45"},
        {"taxes","Taxes","\uD83E\uDDFE","#C8F2EC","#0B4F45"},
        {"family","Family","\uD83D\uDC6A","#FBE3D3","#7A3B12"},
        {"remittance","Remittance","\uD83D\uDCB8","#D3F2D8","#14532D"},
        {"charity","Charity","\u2764","#FBDCE0","#6E1F2A"},
        {"books","Books","\uD83D\uDCDA","#D6EAF8","#1B3A5C"},
        {"music","Music","\u266B","#E4DEF7","#3B2A6B"},
        {"movies","Movies","\uD83C\uDFAC","#E4DEF7","#3B2A6B"},
        {"sports","Sports","\u26BD","#D3F2D8","#14532D"},
        {"beauty","Beauty","\uD83D\uDC84","#FBDCE0","#6E1F2A"},
        {"home_repair","Home Repair","\uD83D\uDD27","#EFE0D0","#5C3A21"},
        {"garden","Garden","\uD83C\uDF3F","#D3F2D8","#14532D"},
        {"bank","Bank","\uD83C\uDFE6","#D6EAF8","#1B3A5C"},
        {"card","Card","\uD83D\uDCB3","#DCE6F2","#243A56"},
        {"cash","Cash","\uD83D\uDCB5","#D3F2D8","#14532D"},
        {"wallet","Wallet","\uD83D\uDC5B","#EFE0D0","#5C3A21"},
        {"loan","Loan","\u21C4","#FDEBC8","#6B4A08"},
        {"flight","Flight","\u2708","#D6EAF8","#1B3A5C"},
        {"ticket","Ticket","\uD83C\uDF9F","#FBE3D3","#7A3B12"},
        {"birthday","Birthday","\uD83C\uDF82","#FBDCE0","#6E1F2A"},
        {"wedding","Wedding","\uD83D\uDC8D","#E4DEF7","#3B2A6B"},
        {"baby","Baby","\uD83C\uDF7C","#D6EAF8","#1B3A5C"},
        {"school","School","\uD83C\uDFEB","#FDEBC8","#6B4A08"},
        {"work","Work","\uD83D\uDCBB","#DCE6F2","#243A56"},
        {"tools","Tools","\uD83E\uDDF0","#EFE0D0","#5C3A21"},
        {"cleaning","Cleaning","\uD83E\uDDF9","#C8F2EC","#0B4F45"},
        {"laundry","Laundry","\uD83E\uDDFA","#D6EAF8","#1B3A5C"},
        {"furniture","Furniture","\uD83D\uDECB","#EFE0D0","#5C3A21"},
        {"electronics","Electronics","\uD83D\uDCF7","#DCE6F2","#243A56"},
        {"misc","Misc","\uD83D\uDCE6","#E8E4DE","#4A4238"}
    };
    public static String[] iconEntry(String slug){
        if(slug==null) return null;
        for(String[] e:ICON_LIBRARY) if(e[0].equals(slug)) return e;
        return null;
    }
    public static boolean isLibraryIcon(String slug){ return iconEntry(slug)!=null; }
    public static String iconGlyph(String slug){
        String[] e=iconEntry(slug); return e==null?"\uD83C\uDFF7":e[2];
    }
    public static int iconBg(String slug){
        String[] e=iconEntry(slug);
        try{ return (int)Long.parseLong((e==null?"#E8E4DE":e[3]).substring(1),16)|0xFF000000; }
        catch(Exception ex){ return 0xFFE8E4DE; }
    }
    public static int iconInk(String slug){
        String[] e=iconEntry(slug);
        try{ return (int)Long.parseLong((e==null?"#4A4238":e[4]).substring(1),16)|0xFF000000; }
        catch(Exception ex){ return 0xFF4A4238; }
    }

    /** Full-app themes (stored in accentPref for backup compatibility). */
    public static final String[][] THEMES = {
        {"peach","Peach"},{"teal","Teal"},{"midnight","Midnight"},{"rose","Rose"},
        {"forest","Forest"},{"royal","Royal"},{"sand","Sand"},{"lavender","Lavender"}
    };
    public static String normalizeTheme(String saved){
        if(saved!=null){
            String v=saved.trim().toLowerCase(Locale.US);
            if("blue".equals(v)) return "royal";
            if("purple".equals(v)) return "lavender";
            for(String[] t:THEMES) if(t[0].equals(v)) return v;
        }
        return "peach";
    }
    public static final String[] ACCOUNT_VIEWS =
        {"carousel","grid","compact","grouped","stacked"};
    public static String normalizeAccountView(String saved){
        if(saved!=null) for(String v:ACCOUNT_VIEWS)
            if(v.equals(saved.trim().toLowerCase(Locale.US))) return v;
        return "stacked";
    }
    /** Exchange-rate rows shown in Settings: only the chosen dual pair. */
    public static java.util.List<String> visibleRateCurrencies(
            String mode,String main,String second){
        ArrayList<String> out=new ArrayList<String>();
        if("dual".equals(mode)&&main!=null&&second!=null
                &&!second.equals(main)) out.add(second);
        return out;
    }
    /** Split parts valid: >=2, each >0, sum equals original within a cent. */
    public static boolean splitValid(double original,double[] parts){
        if(parts==null||parts.length<2||original<=0) return false;
        double sum=0; for(double v:parts){ if(v<=0||Double.isNaN(v)) return false; sum+=v; }
        return Math.abs(round2(sum)-round2(original))<0.005;
    }
    public static double evalExpression(String expr){
        if(expr==null) return Double.NaN;
        String e=expr.replace(",","").replace("\u00d7","*").replace("\u00f7","/").replace("\u2212","-").trim();
        if(e.length()==0) return Double.NaN;
        try{
            double result=0; char op='+'; int start=0;
            // simple left-to-right with * / precedence via two passes is overkill;
            // amounts are sums/products of a few terms: evaluate term by term.
            java.util.ArrayList<Double> terms=new java.util.ArrayList<Double>();
            java.util.ArrayList<Character> ops=new java.util.ArrayList<Character>();
            int i=0; boolean neg=false;
            if(e.charAt(0)=='-'){ neg=true; i=1; }
            StringBuilder num=new StringBuilder();
            for(;i<=e.length();i++){
                char c=i<e.length()?e.charAt(i):'+';
                if(c=='+'||c=='-'||c=='*'||c=='/'){
                    if(num.length()==0) return Double.NaN;
                    double v=Double.parseDouble(num.toString());
                    terms.add(Double.valueOf(neg?-v:v)); neg=false; num.setLength(0);
                    if(i<e.length()) ops.add(Character.valueOf(c));
                } else if(Character.isDigit(c)||c=='.') num.append(c);
                else if(c!=' ') return Double.NaN;
            }
            // * and / first
            for(int k=0;k<ops.size();){
                char o=ops.get(k).charValue();
                if(o=='*'||o=='/'){
                    double a=terms.get(k).doubleValue(), b=terms.get(k+1).doubleValue();
                    if(o=='/'&&b==0) return Double.NaN;
                    terms.set(k,Double.valueOf(o=='*'?a*b:a/b));
                    terms.remove(k+1); ops.remove(k);
                } else k++;
            }
            result=terms.get(0).doubleValue();
            for(int k=0;k<ops.size();k++){
                double b=terms.get(k+1).doubleValue();
                result=ops.get(k).charValue()=='+'?result+b:result-b;
            }
            return result;
        }catch(Exception ex){ return Double.NaN; }
    }

    /** Reports aggregation (v3.4): sums by type for one currency/date range.
        Null-safe: unknown types, null dates/currencies and transfers ignored.
        Returns {income, expense, saving}. */
    public static double[] reportTotals(String[] types,double[] amounts,
            String[] currencies,String[] dates,String currency,
            String from,String to){
        double[] out=new double[3];
        if(types==null||amounts==null||currencies==null||dates==null
                ||currency==null||from==null||to==null) return out;
        int n=Math.min(Math.min(types.length,amounts.length),
                Math.min(currencies.length,dates.length));
        for(int i=0;i<n;i++){
            if(types[i]==null||dates[i]==null||!currency.equals(currencies[i])) continue;
            if(dates[i].compareTo(from)<0||dates[i].compareTo(to)>0) continue;
            if(Double.isNaN(amounts[i])) continue;
            if("income".equals(types[i])) out[0]+=amounts[i];
            else if("expense".equals(types[i])) out[1]+=amounts[i];
            else if("saving".equals(types[i])) out[2]+=amounts[i];
        }
        return out;
    }

    // ---- v3.6 Reports by month/year + PDF (pure logic) ----

    /** Period range {start, endFull, endEffective, prevStart, prevEndFull}.
        mode "Year" + key "2026", or month key "2026-12". Effective end is
        capped at today for the current period (future entries excluded). */
    public static String[] reportPeriodRange(String mode,String key,String today){
        try{
            String start,end,prevStart,prevEnd;
            if("Year".equals(mode)){
                int y=Integer.parseInt(key.substring(0,4));
                start=y+"-01-01"; end=y+"-12-31";
                prevStart=(y-1)+"-01-01"; prevEnd=(y-1)+"-12-31";
            }else{
                SimpleDateFormat mf=new SimpleDateFormat("yyyy-MM",Locale.US);
                SimpleDateFormat df=new SimpleDateFormat("yyyy-MM-dd",Locale.US);
                Calendar c=Calendar.getInstance(); c.setTime(mf.parse(key.substring(0,7)));
                c.set(Calendar.DAY_OF_MONTH,1); start=df.format(c.getTime());
                c.set(Calendar.DAY_OF_MONTH,c.getActualMaximum(Calendar.DAY_OF_MONTH));
                end=df.format(c.getTime());
                c.add(Calendar.MONTH,-1);
                c.set(Calendar.DAY_OF_MONTH,1); prevStart=df.format(c.getTime());
                c.set(Calendar.DAY_OF_MONTH,c.getActualMaximum(Calendar.DAY_OF_MONTH));
                prevEnd=df.format(c.getTime());
            }
            String eff=end;
            if(today!=null&&today.compareTo(start)>=0&&today.compareTo(end)<0) eff=today;
            if(today!=null&&today.compareTo(start)<0) eff=dayBefore(start);
            return new String[]{start,end,eff,prevStart,prevEnd};
        }catch(Exception e){ return new String[]{"1970-01-01","1970-01-31","1970-01-31","1969-12-01","1969-12-31"}; }
    }

    public static String dayBefore(String date){
        try{
            SimpleDateFormat df=new SimpleDateFormat("yyyy-MM-dd",Locale.US);
            Calendar c=Calendar.getInstance(); c.setTime(df.parse(date));
            c.add(Calendar.DAY_OF_MONTH,-1); return df.format(c.getTime());
        }catch(Exception e){ return date; }
    }

    /** Inclusive day count; 0 if end before start. */
    public static int daysInclusive(String from,String to){
        try{
            SimpleDateFormat df=new SimpleDateFormat("yyyy-MM-dd",Locale.US);
            long a=df.parse(from).getTime(), b=df.parse(to).getTime();
            if(b<a) return 0;
            return (int)((b-a)/86400000L)+1;
        }catch(Exception e){ return 0; }
    }

    /** Opening/closing/net for a period from converted amounts.
        amounts: positive converted amount per entry. effects: signed total
        balance effect across all accounts (income +, expense -, saving -,
        internal transfer 0, Outside in +, Outside out -, cross-currency
        transfer = converted difference). accountsOpening: sum of account
        opening balances, converted. Returns {opening, closing, income,
        expense, saving, net, other} where net=income-expense and
        other=closing-opening-net (savings/transfers/adjustments). */
    public static double[] reportPeriod(double accountsOpening,String[] types,
            double[] amounts,double[] effects,String[] dates,
            String start,String endEffective){
        double[] out=new double[7];
        double opening=accountsOpening, inPeriodEffect=0;
        if(types!=null&&amounts!=null&&effects!=null&&dates!=null
                &&start!=null&&endEffective!=null){
            int n=Math.min(Math.min(types.length,amounts.length),
                    Math.min(effects.length,dates.length));
            for(int i=0;i<n;i++){
                if(dates[i]==null||Double.isNaN(amounts[i])||Double.isNaN(effects[i])) continue;
                if(dates[i].compareTo(start)<0){ opening+=effects[i]; continue; }
                if(dates[i].compareTo(endEffective)>0) continue;
                inPeriodEffect+=effects[i];
                if("income".equals(types[i])) out[2]+=amounts[i];
                else if("expense".equals(types[i])) out[3]+=amounts[i];
                else if("saving".equals(types[i])) out[4]+=amounts[i];
            }
        }
        out[0]=opening; out[1]=opening+inPeriodEffect;
        out[5]=out[2]-out[3]; out[6]=out[1]-out[0]-out[5];
        return out;
    }

    /** Percent change vs previous; NaN when previous is 0 (show a dash). */
    public static double pctChangeValue(double cur,double prev){
        if(prev==0) return Double.NaN;
        return (cur-prev)/Math.abs(prev)*100.0;
    }

    public static String reportPdfFilename(String mode,String key){
        return "Year".equals(mode)?"Hisaab-Report-"+key.substring(0,4)+".pdf"
            :"Hisaab-Report-"+key.substring(0,7)+".pdf";
    }


    // ---- v3.7 main-currency-only reports, Transactions grouping, statement ----

    /** Main-currency-only period report (v3.7). No conversion: entries on
        other-currency accounts are excluded from income/expense/saving.
        amounts: raw positive amount per entry. mainEffects: signed effect
        on main-currency accounts only (income/expense/saving on a main
        account +/-, a transfer's main side only: out of main -, into
        main +, internal/other-currency 0, cross-currency = main side).
        mainIncluded: entry counts toward income/expense/saving (its
        account is a main-currency account; transfers never included).
        accountsOpeningMain: opening balances of main accounts only.
        Returns {opening, closing, income, expense, saving, net, other};
        other reconciles closing-opening-net (legacy savings, transfers
        incl. the main side of cross-currency transfers, adjustments). */
    public static double[] mainReportPeriod(double accountsOpeningMain,
            String[] types,double[] amounts,double[] mainEffects,
            boolean[] mainIncluded,String[] dates,
            String start,String endEffective){
        double[] out=new double[7];
        double opening=accountsOpeningMain, inPeriodEffect=0;
        if(types!=null&&amounts!=null&&mainEffects!=null&&dates!=null
                &&start!=null&&endEffective!=null){
            int n=Math.min(Math.min(types.length,amounts.length),
                    Math.min(mainEffects.length,dates.length));
            for(int i=0;i<n;i++){
                if(dates[i]==null||Double.isNaN(amounts[i])
                        ||Double.isNaN(mainEffects[i])) continue;
                if(dates[i].compareTo(start)<0){ opening+=mainEffects[i]; continue; }
                if(dates[i].compareTo(endEffective)>0) continue;
                inPeriodEffect+=mainEffects[i];
                if(mainIncluded==null||i>=mainIncluded.length||!mainIncluded[i])
                    continue;
                if("income".equals(types[i])) out[2]+=amounts[i];
                else if("expense".equals(types[i])) out[3]+=amounts[i];
                else if("saving".equals(types[i])) out[4]+=amounts[i];
            }
        }
        out[0]=opening; out[1]=opening+inPeriodEffect;
        out[5]=out[2]-out[3]; out[6]=out[1]-out[0]-out[5];
        return out;
    }

    // ---- v3.8 export period selection ----

    /** Export period range {start, endFull, endEffective, label}.
        kind: shown (uses shownStart/shownEndFull), thisMonth, lastMonth,
        last3 (previous 3 complete months), last6, thisYear, lastYear,
        year:YYYY, all (from earliest), custom:yyyy-MM.
        Effective end capped at today; future period -> eff before start. */
    public static String[] exportPeriodRange(String kind,String today,
            String shownStart,String shownEndFull,String earliest){
        try{
            SimpleDateFormat df=new SimpleDateFormat("yyyy-MM-dd",Locale.US);
            Calendar now=Calendar.getInstance();
            now.setTime(df.parse(today));
            int y=now.get(Calendar.YEAR), m=now.get(Calendar.MONTH);
            String start,end,label;
            if(kind==null||"shown".equals(kind)){
                start=shownStart; end=shownEndFull;
                label=monthLongLabel(start.substring(0,7));
            }else if("thisMonth".equals(kind)){
                start=monthStartOf(y,m); end=monthEndOf(y,m);
                label="This month";
            }else if("lastMonth".equals(kind)){
                Calendar c=calOf(y,m); c.add(Calendar.MONTH,-1);
                start=monthStartOf(c.get(Calendar.YEAR),c.get(Calendar.MONTH));
                end=monthEndOf(c.get(Calendar.YEAR),c.get(Calendar.MONTH));
                label="Last month";
            }else if("last3".equals(kind)||"last6".equals(kind)){
                int n="last3".equals(kind)?3:6;
                Calendar c=calOf(y,m); c.add(Calendar.MONTH,-n);
                start=monthStartOf(c.get(Calendar.YEAR),c.get(Calendar.MONTH));
                Calendar e=calOf(y,m); e.add(Calendar.MONTH,-1);
                end=monthEndOf(e.get(Calendar.YEAR),e.get(Calendar.MONTH));
                label="Last "+n+" months";
            }else if("thisYear".equals(kind)){
                start=y+"-01-01"; end=y+"-12-31"; label="This year";
            }else if("lastYear".equals(kind)){
                start=(y-1)+"-01-01"; end=(y-1)+"-12-31"; label="Last year";
            }else if(kind.startsWith("year:")){
                String yy=kind.substring(5,9);
                start=yy+"-01-01"; end=yy+"-12-31"; label=yy;
            }else if("all".equals(kind)){
                start=(earliest!=null&&earliest.length()>=10)
                    ?earliest.substring(0,10):today;
                end=today; label="All time";
            }else if(kind.startsWith("custom:")){
                String mk=kind.substring(7,14);
                String[] r=reportPeriodRange("Month",mk,today);
                start=r[0]; end=r[1]; label=monthLongLabel(mk);
            }else{
                start=shownStart; end=shownEndFull;
                label=monthLongLabel(start.substring(0,7));
            }
            String eff=end;
            if(today.compareTo(start)>=0&&today.compareTo(end)<0) eff=today;
            if(today.compareTo(start)<0) eff=dayBefore(start);
            return new String[]{start,end,eff,label};
        }catch(Exception e){
            return new String[]{shownStart,shownEndFull,shownEndFull,"Shown transactions"};
        }
    }
    static Calendar calOf(int y,int m){
        Calendar c=Calendar.getInstance(); c.clear();
        c.set(y,m,1); return c;
    }
    static String monthStartOf(int y,int m){
        return String.format(Locale.US,"%04d-%02d-01",y,m+1);
    }
    static String monthEndOf(int y,int m){
        Calendar c=calOf(y,m);
        return String.format(Locale.US,"%04d-%02d-%02d",y,m+1,
            c.getActualMaximum(Calendar.DAY_OF_MONTH));
    }
    public static String monthLongLabel(String monthKey){
        try{
            return new SimpleDateFormat("MMMM yyyy",Locale.US).format(
                new SimpleDateFormat("yyyy-MM",Locale.US)
                    .parse(monthKey.substring(0,7)));
        }catch(Exception e){ return monthKey; }
    }
    /** "Dec 1 – Dec 31, 2026" style range subtitle. */
    public static String exportRangeSubtitle(String start,String endFull){
        return statementRangeLabel(start,endFull);
    }
    /** Statement filename from an arbitrary range. */
    public static String statementRangeFilename(String start,String endFull){
        if(start!=null&&endFull!=null&&start.length()>=7&&endFull.length()>=7){
            if(start.substring(0,7).equals(endFull.substring(0,7)))
                return "Hisaab-Statement-"+start.substring(0,7)+".pdf";
            if(start.endsWith("-01-01")&&endFull.endsWith("-12-31")
                    &&start.substring(0,4).equals(endFull.substring(0,4)))
                return "Hisaab-Statement-"+start.substring(0,4)+".pdf";
            return "Hisaab-Statement-"+start+"_to_"+endFull+".pdf";
        }
        return "Hisaab-Statement.pdf";
    }
    /** Inverted exchange rate; 0 when invalid. */
    public static double invertRate(double rate){
        return rate>0&&!Double.isNaN(rate)&&!Double.isInfinite(rate)
            ?1.0/rate:0;
    }

    public static String statementPdfFilename(String mode,String key){
        return "Year".equals(mode)?"Hisaab-Statement-"+key.substring(0,4)+".pdf"
            :"Hisaab-Statement-"+key.substring(0,7)+".pdf";
    }

    /** Transactions filter chips are All|Expense|Income|Transfer (v3.7).
        Legacy saved values normalize: "Transfers"->"Transfer",
        "Saving"->"All" (legacy Saving entries show under All only). */
    public static String normalizeTxFilter(String saved){
        if(saved==null) return "All";
        String v=saved.trim();
        if("Expense".equals(v)||"Income".equals(v)||"Transfer".equals(v)) return v;
        if("Transfers".equals(v)) return "Transfer";
        return "All";
    }
    public static boolean txTypeMatchesFilter(String filter,String type){
        String f=normalizeTxFilter(filter);
        if("All".equals(f)) return true;
        return f.toLowerCase(Locale.US).equals(type);
    }

    /** Initial type for the Add/Edit form (v3.7): Saving is no longer
        selectable. Editing an existing entry keeps its type (including
        legacy Saving) until the user taps another type; a goal
        contribution or an existing Saving template also keeps Saving.
        Any other new entry starts as Expense/Income/Transfer. */
    public static String formInitialType(String existingType,
            String templateType,String requestedType,boolean goalContribution){
        if(existingType!=null&&existingType.length()>0) return existingType;
        if(goalContribution) return "saving";
        if(templateType!=null&&templateType.length()>0) return templateType;
        if("income".equals(requestedType)||"transfer".equals(requestedType))
            return requestedType;
        return "expense";
    }

    public static String normalizeTxGranularity(String saved){
        if(saved!=null){
            String v=saved.trim();
            if("Weekly".equals(v)||"Monthly".equals(v)||"Yearly".equals(v))
                return v;
        }
        return "Daily";
    }

    /** Group key for a yyyy-MM-dd date: Daily = the date, Weekly = the
        Monday of its week, Monthly = yyyy-MM, Yearly = yyyy. */
    public static String txGroupKey(String date,String granularity){
        if(date==null||date.length()<10) return date==null?"":date;
        String g=normalizeTxGranularity(granularity);
        if("Yearly".equals(g)) return date.substring(0,4);
        if("Monthly".equals(g)) return date.substring(0,7);
        if("Weekly".equals(g)){
            try{
                SimpleDateFormat df=new SimpleDateFormat("yyyy-MM-dd",Locale.US);
                Calendar c=Calendar.getInstance(); c.setTime(df.parse(date));
                int dow=c.get(Calendar.DAY_OF_WEEK); // Sun=1 .. Sat=7
                c.add(Calendar.DAY_OF_MONTH,dow==1?-6:2-dow);
                return df.format(c.getTime());
            }catch(Exception e){ return date; }
        }
        return date;
    }

    /** Group header label, e.g. Daily "Wed, Dec 16" (year added when it
        differs from today's year), Weekly "Dec 14 \u2013 Dec 20",
        Monthly "December 2026", Yearly "2026". */
    public static String txGroupLabel(String key,String granularity,String today){
        if(key==null) return "";
        String g=normalizeTxGranularity(granularity);
        try{
            SimpleDateFormat df=new SimpleDateFormat("yyyy-MM-dd",Locale.US);
            if("Yearly".equals(g)) return key.substring(0,4);
            if("Monthly".equals(g)){
                return new SimpleDateFormat("MMMM yyyy",Locale.US)
                    .format(new SimpleDateFormat("yyyy-MM",Locale.US)
                        .parse(key.substring(0,7)));
            }
            if("Weekly".equals(g)){
                Calendar c=Calendar.getInstance(); c.setTime(df.parse(key));
                String a=new SimpleDateFormat("MMM d",Locale.US).format(c.getTime());
                c.add(Calendar.DAY_OF_MONTH,6);
                String b=new SimpleDateFormat("MMM d",Locale.US).format(c.getTime());
                String yr=new SimpleDateFormat("yyyy",Locale.US).format(c.getTime());
                boolean sameYear=today!=null&&today.startsWith(yr);
                return a+" \u2013 "+b+(sameYear?"":", "+yr);
            }
            String base=new SimpleDateFormat("EEE, MMM d",Locale.US)
                .format(df.parse(key));
            boolean sameYear=today!=null&&key.startsWith(today.substring(0,4));
            return sameYear?base:base+", "+key.substring(0,4);
        }catch(Exception e){ return key; }
    }

    /** Signed amount for display/group totals: income +, expense and
        legacy saving -, transfer in-only +, out-only -, internal 0. */
    public static double signedTxAmount(String type,double amount,
            long fromAccountId,long toAccountId){
        if("income".equals(type)) return amount;
        if("expense".equals(type)||"saving".equals(type)) return -amount;
        if("transfer".equals(type)){
            if(fromAccountId==0&&toAccountId!=0) return amount;
            if(toAccountId==0&&fromAccountId!=0) return -amount;
            return 0;
        }
        return 0;
    }

    /** Relative day label for a transaction row: Today / Yesterday /
        "Dec 14" (year added when it differs from today's year). */
    public static String relativeDayLabel(String date,String today){
        if(date==null) return "";
        if(date.equals(today)) return "Today";
        if(today!=null&&date.equals(dayBefore(today))) return "Yesterday";
        try{
            SimpleDateFormat df=new SimpleDateFormat("yyyy-MM-dd",Locale.US);
            String base=new SimpleDateFormat("MMM d",Locale.US)
                .format(df.parse(date));
            boolean sameYear=today!=null&&date.startsWith(today.substring(0,4));
            return sameYear?base:base+", "+date.substring(0,4);
        }catch(Exception e){ return date; }
    }

    /** Statement table date, e.g. 12/1/2026. */
    public static String statementDate(String isoDate){
        try{
            SimpleDateFormat df=new SimpleDateFormat("yyyy-MM-dd",Locale.US);
            return new SimpleDateFormat("M/d/yyyy",Locale.US)
                .format(df.parse(isoDate));
        }catch(Exception e){ return isoDate==null?"":isoDate; }
    }

    /** Statement range label, e.g. "Dec 1, 2026 \u2013 Dec 16, 2026". */
    public static String statementRangeLabel(String start,String end){
        try{
            SimpleDateFormat df=new SimpleDateFormat("yyyy-MM-dd",Locale.US);
            SimpleDateFormat out=new SimpleDateFormat("MMM d, yyyy",Locale.US);
            return out.format(df.parse(start))+" \u2013 "+out.format(df.parse(end));
        }catch(Exception e){ return start+" \u2013 "+end; }
    }

    /** PDF pagination: first page holds fewer rows (summary above table). */
    public static int pdfPageCount(int rows,int firstPageRows,int laterPageRows){
        if(firstPageRows<=0) firstPageRows=1;
        if(laterPageRows<=0) laterPageRows=1;
        if(rows<=firstPageRows) return 1;
        int rest=rows-firstPageRows;
        return 1+(rest+laterPageRows-1)/laterPageRows;
    }
    public static int pdfRowsOnPage(int rows,int firstPageRows,int laterPageRows,int page){
        if(page<0||rows<=0) return 0;
        if(page==0) return Math.min(rows,firstPageRows);
        int rest=rows-firstPageRows-(page-1)*laterPageRows;
        return Math.max(0,Math.min(laterPageRows,rest));
    }
}
