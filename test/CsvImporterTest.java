import com.tracker.hisaab.CsvImporter;
import com.tracker.hisaab.Logic;
import com.tracker.hisaab.Currencies;
import java.nio.charset.StandardCharsets;
import java.nio.file.Files;
import java.nio.file.Paths;

/** JVM test harness for CsvImporter. Usage: java CsvImporterTest <test-dir> */
public class CsvImporterTest {
    static int passed = 0, failed = 0;
    static void check(String name, boolean ok) {
        if (ok) { passed++; System.out.println("PASS " + name); }
        else { failed++; System.out.println("FAIL " + name); }
    }
    static String read(String dir, String f) throws Exception {
        return new String(Files.readAllBytes(Paths.get(dir, f)), StandardCharsets.UTF_8);
    }
    public static void main(String[] args) throws Exception {
        String dir = args.length > 0 ? args[0] : "test";

        // 1) typical Paisa-like headers
        CsvImporter.Result r = CsvImporter.parse(read(dir, "paisa-typical.csv"));
        check("typical: no error", r.error == null);
        check("typical: 5 rows", r.rows.size() == 5);
        check("typical: salary income", "income".equals(r.rows.get(0).type) && r.rows.get(0).amount == 3000);
        check("typical: saving type", "saving".equals(r.rows.get(3).type));
        check("typical: title kept", "Monthly salary".equals(r.rows.get(0).note));
        check("typical: note -> description", "December pay".equals(r.rows.get(0).description));

        // 2) semicolon delimiter, dd/MM/yyyy, signed amounts, quoted commas, decimal comma
        r = CsvImporter.parse(read(dir, "semicolon-signed.csv"));
        check("semi: delimiter detected", r.delimiter == ';');
        check("semi: 4 rows", r.rows.size() == 4);
        check("semi: quoted comma note", r.rows.get(0).note.contains("Fruits, bread and milk"));
        check("semi: decimal comma expense", "expense".equals(r.rows.get(0).type) && r.rows.get(0).amount == 25.50);
        check("semi: day-first date", "2026-12-05".equals(r.rows.get(0).date));
        check("semi: positive = income (signed file)", "income".equals(r.rows.get(1).type));
        check("semi: savings category -> saving", "saving".equals(r.rows.get(2).type));
        check("semi: SAR prefix + thousands", r.rows.get(3).amount == 1120.75 && "SAR".equals(r.rows.get(3).currency));

        // 3) our own export format round-trip
        r = CsvImporter.parse(read(dir, "own-export.csv"));
        check("own: 6 rows", r.rows.size() == 6);
        check("own: goal parsed", "New House".equals(r.rows.get(2).goal));
        check("own: BDT currency", "BDT".equals(r.rows.get(3).currency));
        check("own: escaped quotes in note", r.rows.get(1).note.contains("extra"));

        // 4) duplicates / transfer / invalid / other currency / textual + epoch dates
        r = CsvImporter.parse(read(dir, "messy.csv"));
        check("messy: transfer imported (not skipped)", r.transferRows == 1);
        check("messy: invalid rows = 3", r.invalidRows == 3);
        check("messy: valid rows = 6", r.rows.size() == 6);
        boolean usdRow=false; for (CsvImporter.Row row : r.rows) if ("USD".equals(row.currency)) usdRow=true;
        check("messy: USD now a real currency", r.otherCurrencyRows == 0 && usdRow);
        String f1 = CsvImporter.fingerprint(r.rows.get(0).date, r.rows.get(0).amount, r.rows.get(0).type,
                r.rows.get(0).category, r.rows.get(0).account, r.rows.get(0).note);
        String f2 = CsvImporter.fingerprint(r.rows.get(1).date, r.rows.get(1).amount, r.rows.get(1).type,
                r.rows.get(1).category, r.rows.get(1).account, r.rows.get(1).note);
        check("messy: duplicate fingerprint matches", f1.equals(f2));
        boolean textual = false, epoch = false;
        for (CsvImporter.Row row : r.rows) {
            if ("2026-12-01".equals(row.date) && row.note.contains("Textual")) textual = true;
            if (row.note.contains("Epoch") && (row.date.equals("2025-01-01") || row.date.equals("2024-12-31"))) epoch = true;
        }
        check("messy: textual date parsed", textual);
        check("messy: epoch millis parsed", epoch);
        boolean personPlace = false;
        for (CsvImporter.Row row : r.rows)
            if ("Ahmed".equals(row.person) && "Restaurant".equals(row.place)
                    && !row.note.contains("Ahmed")) personPlace = true;
        check("messy: person/place mapped to fields", personPlace);
        check("legacy note reconstructs pre-v2.3 note",
                "Dinner with friend \u00b7 Ahmed \u00b7 Restaurant".equals(
                    CsvImporter.legacyNote("Dinner with friend", "Ahmed", "Restaurant")));

        // 5) unit checks: dates & amounts
        check("date MM/dd unambiguous", "2026-12-25".equals(CsvImporter.parseDate("12/25/2026")));
        check("date ISO datetime", "2026-12-05".equals(CsvImporter.parseDate("2026-12-05T10:30:00")));
        check("date invalid", CsvImporter.parseDate("32/13/2026") == null);
        check("amount parentheses negative", CsvImporter.parseAmount("(300)", ',').value == -300);
        check("amount european", CsvImporter.parseAmount("1.234,56", ';').value == 1234.56);
        check("amount taka symbol", "BDT".equals(CsvImporter.parseAmount("৳ 1,200", ',').currency));
        check("empty file error", CsvImporter.parse("").error != null);
        check("bad header error", CsvImporter.parse("foo,bar\n1,2\n").error != null);

        // 6) transfers: both-accounts, signed single, paired, opening, assumed, invalid
        r = CsvImporter.parse(read(dir, "transfers.csv"));
        check("transfer: no error", r.error == null);
        check("transfer: 9 rows imported", r.rows.size() == 9);
        check("transfer: count = 9", r.transferRows == 9);
        check("transfer: invalid (no account) = 1", r.invalidRows == 1);
        check("transfer: both-accounts direction", "both".equals(r.rows.get(0).direction)
                && "Al Zaheer".equals(r.rows.get(0).fromAccount)
                && "Monthly Savings".equals(r.rows.get(0).toAccount));
        check("transfer: both nets zero", CsvImporter.netBalanceEffect(r.rows.get(0)) == 0);
        check("transfer: unsigned single in signed file = in", "in".equals(r.rows.get(1).direction));
        check("transfer: signed negative = out", "out".equals(r.rows.get(2).direction)
                && CsvImporter.netBalanceEffect(r.rows.get(2)) == -150);
        check("transfer: paired rows net zero",
                CsvImporter.netBalanceEffect(r.rows.get(3)) + CsvImporter.netBalanceEffect(r.rows.get(4)) == 0);
        check("transfer: opening balance = transfer in", "transfer".equals(r.rows.get(5).type)
                && "in".equals(r.rows.get(5).direction) && r.rows.get(5).amount == 1722);
        check("transfer: signed file needs no assumption", r.assumedTransferRows == 0);
        CsvImporter.Result ra = CsvImporter.parse(
            "Date,Title,Amount,Type,Category,Account\n2026-12-01,Move,75,Transfer,Transfer,Al Zaheer\n");
        check("transfer: all-unsigned file assumed in + flagged",
                ra.rows.size() == 1 && "in".equals(ra.rows.get(0).direction)
                && ra.rows.get(0).assumedDirection && ra.assumedTransferRows == 1);
        check("transfer: explicit in/out", "in".equals(r.rows.get(7).direction)
                && "out".equals(r.rows.get(8).direction));
        double transferNet = 0;
        for (CsvImporter.Row row : r.rows) transferNet += CsvImporter.netBalanceEffect(row);
        check("transfer: total net = 1722+200-150+75+60-40", transferNet == 1867);

        // own-export transfer round-trip
        r = CsvImporter.parse(read(dir, "own-export.csv"));
        check("own: transfer both round-trip", "transfer".equals(r.rows.get(4).type)
                && "both".equals(r.rows.get(4).direction)
                && "Cash".equals(r.rows.get(4).fromAccount) && "Bank".equals(r.rows.get(4).toAccount));
        check("own: adjustment single-in round-trip", "in".equals(r.rows.get(5).direction)
                && "Cash".equals(r.rows.get(5).toAccount));

        // 7) re-import scenario (user case): existing income/expense are duplicates,
        // only the 17 previously-skipped transfers are new, net +1722 fixes -1328 -> 394
        StringBuilder first = new StringBuilder("Date,Title,Amount,Type,Category,Account,Currency\n");
        first.append("2026-12-01,Salary,800,Income,Salary,Al Zaheer,SAR\n");
        first.append("2026-12-02,Food,412,Expense,Food,Al Zaheer,SAR\n");
        StringBuilder second = new StringBuilder(first);
        double[] transferAmounts = {500,300,200,150,100,80,70,60,50,40,30,25,20,15,10,5,67};
        for (int i = 0; i < transferAmounts.length; i++)
            second.append("2024-01-").append(String.format("%02d", i + 1))
                  .append(",Transfer in ").append(i).append(",").append(transferAmounts[i])
                  .append(",Transfer,Transfer,Al Zaheer,SAR\n");
        CsvImporter.Result r1 = CsvImporter.parse(first.toString());
        java.util.HashSet<String> seen = new java.util.HashSet<String>();
        for (CsvImporter.Row row : r1.rows)
            seen.add(CsvImporter.fingerprint(row.date, row.amount, row.type, row.category, row.account, row.note));
        CsvImporter.Result r2 = CsvImporter.parse(second.toString());
        int newRows = 0, dupRows = 0; double newNet = 0;
        for (CsvImporter.Row row : r2.rows) {
            String fp = "transfer".equals(row.type)
                ? CsvImporter.transferFingerprint(row.date, row.amount, row.fromAccount, row.toAccount, row.note)
                : CsvImporter.fingerprint(row.date, row.amount, row.type, row.category, row.account, row.note);
            if (seen.contains(fp)) { dupRows++; continue; }
            seen.add(fp); newRows++; newNet += CsvImporter.netBalanceEffect(row);
        }
        check("reimport: existing rows are duplicates", dupRows == 2);
        check("reimport: only 17 transfers new", newRows == 17);
        check("reimport: transfer net +1722", newNet == 1722);
        check("reimport: -1328 + 1722 = 394", -1328 + newNet == 394);
        // transfers excluded from income/expense totals
        double inSum = 0, outSum = 0;
        for (CsvImporter.Row row : r2.rows) {
            if ("income".equals(row.type)) inSum += row.amount;
            if ("expense".equals(row.type)) outSum += row.amount;
        }
        check("reimport: In/Out unaffected by transfers", inSum == 800 && outSum == 412);

        // 8) Logic: loans, streak, backup reminder
        check("loan: outstanding", Logic.loanOutstanding(500, 200) == 300);
        check("loan: outstanding floor 0", Logic.loanOutstanding(500, 600) == 0);
        check("loan: lending sends money out", Logic.loanCreateEffect("lent", 500) == -500);
        check("loan: borrowing brings money in", Logic.loanCreateEffect("borrowed", 500) == 500);
        check("loan: repayment received is in", Logic.loanRepayEffect("lent", 200) == 200);
        check("loan: repaying borrowed is out", Logic.loanRepayEffect("borrowed", 200) == -200);
        check("loan: repayment capped", Logic.applyRepayment(500, 450, 200) == 500);
        check("loan: full cycle nets zero",
                Logic.loanCreateEffect("lent", 500) + Logic.loanRepayEffect("lent", 500) == 0);
        java.util.HashSet<String> days = new java.util.HashSet<String>(
                java.util.Arrays.asList("2026-12-09", "2026-12-10", "2026-12-11"));
        check("streak: 3 days ending today", Logic.entryStreak(days, "2026-12-11") == 3);
        check("streak: alive from yesterday", Logic.entryStreak(days, "2026-12-12") == 3);
        check("streak: broken", Logic.entryStreak(days, "2026-12-14") == 0);
        check("backup: never = due", Logic.backupDue(0, 100000000L));
        check("backup: recent = not due", !Logic.backupDue(100000000L, 100000000L + 86400000L));
        check("backup: 8 days = due", Logic.backupDue(100000000L, 100000000L + 8L * 86400000L));


        // 9) emoji defaults + CSV emoji columns (v2.4 Hisaab Tracker)
        check("emoji: food", "\uD83E\uDD6A".equals(Logic.defaultCategoryEmoji("Food","expense")));
        check("emoji: remittance", "\uD83D\uDCB8".equals(Logic.defaultCategoryEmoji("Remittance","expense")));
        check("emoji: shopping bags", Logic.defaultCategoryEmoji("Shopping \uD83D\uDECD\uFE0F","expense").length()>0);
        check("emoji: internet", "\uD83C\uDF10".equals(Logic.defaultCategoryEmoji("Internet","expense")));
        check("emoji: salary", "\uD83D\uDCB0".equals(Logic.defaultCategoryEmoji("Salary","income")));
        check("emoji: house fund", "\uD83C\uDFE1".equals(Logic.defaultCategoryEmoji("House Fund","saving")));
        check("emoji: bank account", "\uD83C\uDFE6".equals(Logic.defaultAccountEmoji("Bank","SAR")));
        check("emoji: cash account", "\uD83D\uDCB5".equals(Logic.defaultAccountEmoji("Cash","SAR")));
        check("emoji: mobile banking", "\uD83D\uDCF1".equals(Logic.defaultAccountEmoji("Mobile Banking","BDT")));
        check("emoji: card account", "\uD83D\uDCB3".equals(Logic.defaultAccountEmoji("Visa Card","SAR")));
        CsvImporter.Result re = CsvImporter.parse(
            "date,type,amount,currency,category,account,note,person,place,category_emoji,account_emoji\n"
            + "2026-12-01,expense,15.00,SAR,Food,Cash,Breakfast,,,\uD83C\uDF7F,\uD83C\uDFE6\n");
        check("csv emoji: category parsed", re.rows.size()==1 && "\uD83C\uDF7F".equals(re.rows.get(0).categoryEmoji));
        check("csv emoji: account parsed", re.rows.size()==1 && "\uD83C\uDFE6".equals(re.rows.get(0).accountEmoji));
        check("csv emoji: fingerprint ignores emoji",
            CsvImporter.fingerprint("2026-12-01",15,"expense","Food","Cash","Breakfast")
            .equals(CsvImporter.fingerprint(re.rows.get(0).date,re.rows.get(0).amount,
                re.rows.get(0).type,re.rows.get(0).category,re.rows.get(0).account,re.rows.get(0).note)));

        // 10) v2.5: description split + time parsing + legacy fingerprints
        CsvImporter.Result rd = CsvImporter.parse(
            "Date,Time,Title,Description,Amount,Type,Category,Account\n"
            + "2026-12-11,8:58 PM,Breakfast,Tea and paratha,5,Expense,Food,Cash\n"
            + "2026-12-11,13:05,Lunch,,12,Expense,Food,Cash\n");
        check("desc: title kept separate", "Breakfast".equals(rd.rows.get(0).note));
        check("desc: description field", "Tea and paratha".equals(rd.rows.get(0).description));
        check("time: separate column 12h", "20:58".equals(rd.rows.get(0).time));
        check("time: separate column 24h", "13:05".equals(rd.rows.get(1).time));
        CsvImporter.Result rdt = CsvImporter.parse(
            "Date,Title,Amount,Type,Category,Account\n"
            + "2026-12-11 20:58,Breakfast,5,Expense,Food,Cash\n"
            + "2026-12-11T09:15:00,Tea,2,Expense,Food,Cash\n"
            + "11/12/2026 8:05 AM,Coffee,3,Expense,Food,Cash\n");
        check("time: from datetime", "20:58".equals(rdt.rows.get(0).time)
            && "2026-12-11".equals(rdt.rows.get(0).date));
        check("time: from ISO T", "09:15".equals(rdt.rows.get(1).time));
        check("time: am/pm in date", "08:05".equals(rdt.rows.get(2).time));
        check("time: none stays empty", "".equals(CsvImporter.parseTime("2026-12-11")));
        check("time: parseTime direct", "20:58".equals(CsvImporter.parseTime("8:58 PM"))
            && "00:30".equals(CsvImporter.parseTime("12:30 AM"))
            && "12:30".equals(CsvImporter.parseTime("12:30 PM")));
        // description-only column becomes title (old behaviour), note column -> description
        CsvImporter.Result rdo = CsvImporter.parse(
            "Date,Description,Note,Amount,Type,Category,Account\n"
            + "2026-12-11,Groceries,weekly shop,40,Expense,Food,Cash\n");
        check("desc: description-only is title", "Groceries".equals(rdo.rows.get(0).note));
        check("desc: note becomes description", "weekly shop".equals(rdo.rows.get(0).description));
        // legacy fingerprint: pre-v2.5 stored combined note matches new split row
        String legacyCombined = CsvImporter.legacyNote("Breakfast", "Tea and paratha", "", "");
        check("legacy: combined note", "Breakfast \u00b7 Tea and paratha".equals(legacyCombined));
        String fpOld = CsvImporter.fingerprint("2026-12-11", 5, "expense", "Food", "Cash",
            "Breakfast \u00b7 Tea and paratha");
        String fpNew = CsvImporter.fingerprint(rd.rows.get(0).date, rd.rows.get(0).amount,
            rd.rows.get(0).type, rd.rows.get(0).category, rd.rows.get(0).account,
            CsvImporter.legacyNote(rd.rows.get(0).note, rd.rows.get(0).description, "", ""));
        check("legacy: fingerprint matches pre-split import", fpOld.equals(fpNew));
        // own v2.5 export round-trip (time, description, has_receipt ignored)
        CsvImporter.Result rex = CsvImporter.parse(
            "date,time,type,amount,currency,category,account,from_account,to_account,goal,title,description,person,place,category_emoji,account_emoji,has_receipt\n"
            + "2026-12-11,20:58,expense,5.00,SAR,Food,Cash,,,,Breakfast,Tea and paratha,,,\uD83E\uDD6A,\uD83D\uDCB5,yes\n");
        check("export v2.5: round-trip", rex.rows.size() == 1
            && "20:58".equals(rex.rows.get(0).time)
            && "Breakfast".equals(rex.rows.get(0).note)
            && "Tea and paratha".equals(rex.rows.get(0).description));
        check("logic: formatTime12", "8:58 PM".equals(Logic.formatTime12("20:58"))
            && "12:05 AM".equals(Logic.formatTime12("00:05"))
            && "".equals(Logic.formatTime12("")));
        check("logic: timeSortKey empty last", Logic.timeSortKey("").compareTo(Logic.timeSortKey("00:01")) < 0);
        // v2.6 greeting boundaries + quote picker
        check("greeting: 04 night", "Good night".equals(Logic.greetingForHour(4)));
        check("greeting: 05 morning", "Good morning".equals(Logic.greetingForHour(5)));
        check("greeting: 11 morning", "Good morning".equals(Logic.greetingForHour(11)));
        check("greeting: 12 afternoon", "Good afternoon".equals(Logic.greetingForHour(12)));
        check("greeting: 16 afternoon", "Good afternoon".equals(Logic.greetingForHour(16)));
        check("greeting: 17 evening", "Good evening".equals(Logic.greetingForHour(17)));
        check("greeting: 20 evening", "Good evening".equals(Logic.greetingForHour(20)));
        check("greeting: 21 night", "Good night".equals(Logic.greetingForHour(21)));
        check("greeting: 00 night", "Good night".equals(Logic.greetingForHour(0)));
        check("quotes: at least 30", Logic.QUOTES.length >= 30);
        java.util.Random qrnd = new java.util.Random(42);
        boolean quoteOk = true; int cur = -1;
        for (int i = 0; i < 200; i++) {
            int nxt = Logic.nextQuoteIndex(cur, qrnd);
            if (nxt == cur || nxt < 0 || nxt >= Logic.QUOTES.length) quoteOk = false;
            cur = nxt;
        }
        check("quotes: picker never repeats, in range", quoteOk);


        // v2.7 settings preferences: defaults / migration helpers
        check("nav: default order", Logic.normalizeNavOrder(null).toString()
            .equals("[Home, Accounts, Reports, Search]"));
        check("nav: saved order kept", Logic.normalizeNavOrder("Search,Accounts,Reports").toString()
            .equals("[Home, Search, Accounts, Reports]"));
        check("nav: junk repaired", Logic.normalizeNavOrder("Home,Search,Search,Bogus").toString()
            .equals("[Home, Search, Accounts, Reports]"));
        check("nav: move up", "Reports,Accounts,Search".equals(
            Logic.moveNavItem("Accounts,Reports,Search", "Reports", -1)));
        check("nav: move down", "Accounts,Search,Reports".equals(
            Logic.moveNavItem("Accounts,Reports,Search", "Reports", 1)));
        check("nav: first movable cannot pass Home", "Accounts,Reports,Search".equals(
            Logic.moveNavItem("Accounts,Reports,Search", "Accounts", -1)));
        check("nav: last cannot move down", "Accounts,Reports,Search".equals(
            Logic.moveNavItem("Accounts,Reports,Search", "Search", 1)));
        check("pref: choice valid", "teal".equals(Logic.choiceOr("teal", "peach", "peach", "teal")));
        check("pref: choice fallback on junk", "dmy".equals(Logic.choiceOr("junk", "dmy", "dmy", "mdy")));
        check("pref: choice fallback on null", "expense".equals(Logic.choiceOr(null, "expense", "expense", "income")));
        check("date: dmy", "11 Dec 2026".equals(Logic.formatDatePref("2026-12-11", "dmy", false)));
        check("date: mdy", "Dec 11, 2026".equals(Logic.formatDatePref("2026-12-11", "mdy", false)));
        check("date: slash", "11/12/2026".equals(Logic.formatDatePref("2026-12-11", "slash", false)));
        check("date: weekday dmy", Logic.formatDatePref("2026-12-11", "dmy", true).endsWith("11 Dec 2026"));
        check("date: invalid passthrough", "nope".equals(Logic.formatDatePref("nope", "dmy", false)));
        check("amount: decimals on", "394.00".equals(Logic.formatAmount(394, true)));
        check("amount: decimals off", "394".equals(Logic.formatAmount(394.4, false)));
        check("amount: thousands", "1,234.50".equals(Logic.formatAmount(1234.5, true)));
        check("home cards: 11 keys", Logic.HOME_CARDS.length == 11);

        // v2.9 detail aggregates + swipe snap
        check("share: 69pct", Math.abs(Logic.percentShare(43257, 62326) - 69.4) < 0.1);
        check("share: zero total", Logic.percentShare(5, 0) == 0);
        check("share: full", Logic.percentShare(10, 10) == 100);
        check("pctchange: up", Math.abs(Logic.percentChange(150, 100).doubleValue() - 50) < 0.001);
        check("pctchange: down", Math.abs(Logic.percentChange(50, 100).doubleValue() + 50) < 0.001);
        check("pctchange: prev zero null", Logic.percentChange(50, 0) == null);
        check("swipe: left opens edit", Logic.swipeSnapTarget(-60f, 100f) == -100f);
        check("swipe: right opens delete", Logic.swipeSnapTarget(60f, 100f) == 100f);
        check("swipe: small drag closes", Logic.swipeSnapTarget(20f, 100f) == 0f);
        check("swipe: zero reveal", Logic.swipeSnapTarget(60f, 0f) == 0f);
        check("avg: per entry", Logic.averagePerEntry(100, 4) == 25);
        check("avg: no entries", Logic.averagePerEntry(100, 0) == 0);


        // v3.1 currencies / symbols / quotes
        check("cur: 150+ currencies", Currencies.count() >= 150);
        check("cur: SAR valid", Currencies.isValid("SAR"));
        check("cur: lowercase normalized", "USD".equals(Currencies.normalize("usd", "SAR")));
        check("cur: junk fallback", "SAR".equals(Currencies.normalize("ZZZ", "SAR")));
        check("cur: SAR new sign", "\u20C1".equals(Currencies.symbol("SAR")));
        check("cur: AED new sign", "\u20C3".equals(Currencies.symbol("AED")));
        check("cur: BDT symbol", "\u09F3".equals(Currencies.symbol("BDT")));
        check("cur: USD symbol", "$".equals(Currencies.symbol("USD")));
        check("cur: EUR symbol", "\u20AC".equals(Currencies.symbol("EUR")));
        check("cur: AUD disambiguated", "A$".equals(Currencies.symbol("AUD")));
        check("cur: search rupee finds INR", Currencies.search("rupee").contains("INR"));
        check("cur: search code", Currencies.search("kwd").contains("KWD"));
        check("cur: name", "Saudi Riyal".equals(Currencies.name("SAR")));
        check("rate: same currency 1", Currencies.defaultRate("SAR", "SAR") == 1);
        check("rate: SAR->BDT about 32.5", Math.abs(Currencies.defaultRate("SAR", "BDT") - 32.53) < 0.1);
        check("rate: BDT->SAR inverse", Math.abs(Currencies.defaultRate("BDT", "SAR")
                * Currencies.defaultRate("SAR", "BDT") - 1) < 0.001);
        check("rate: USD->EUR sane", Currencies.defaultRate("USD", "EUR") > 0.5
                && Currencies.defaultRate("USD", "EUR") < 1.5);
        check("rate: unknown defaults 1", Currencies.defaultRate("XPF", "SAR") == 1
                && !Currencies.hasDefaultRate("XPF"));
        check("rate: common pairs known", Currencies.hasDefaultRate("PKR")
                && Currencies.hasDefaultRate("PHP") && Currencies.hasDefaultRate("IDR")
                && Currencies.hasDefaultRate("QAR") && Currencies.hasDefaultRate("KWD")
                && Currencies.hasDefaultRate("BHD") && Currencies.hasDefaultRate("OMR"));
        check("csv: peso amount", "PHP".equals(CsvImporter.parseAmount("\u20B1 500", ',').currency));
        check("csv: new riyal sign amount", "SAR".equals(CsvImporter.parseAmount("\u20C1 500", ',').currency));
        check("quotes: 100+", Logic.QUOTES.length >= 100);
        java.util.HashSet<String> quoteSet = new java.util.HashSet<String>();
        for (String q : Logic.QUOTES) quoteSet.add(q);
        check("quotes: all unique", quoteSet.size() == Logic.QUOTES.length);

        // v3.3 categories: 18 fresh defaults, restore preserves exactly
        check("cat: 18 defaults", Logic.DEFAULT_CATEGORIES.length == 18);
        check("cat: defaults include salary", Logic.isDefaultCategory("Salary"));
        check("cat: defaults include others", Logic.isDefaultCategory("Others"));
        check("cat: salary income", "income".equals(Logic.defaultCategoryType("Salary")));
        check("cat: business income", "income".equals(Logic.defaultCategoryType("Business")));
        check("cat: gifts income", "income".equals(Logic.defaultCategoryType("Gifts")));
        check("cat: investments income", "income".equals(Logic.defaultCategoryType("Investments")));
        check("cat: savings saving", "saving".equals(Logic.defaultCategoryType("Savings")));
        check("cat: food expense", "expense".equals(Logic.defaultCategoryType("Food")));
        check("cat: slug personal", "personal_care".equals(Logic.categorySlug("Personal Care")));
        // CRITICAL: no mapping ever - old backup categories kept exactly
        check("cat: no map food&shopping", Logic.mapOldCategory("Food & Shopping","expense") == null);
        check("cat: no map transport", Logic.mapOldCategory("Transport","expense") == null);
        check("cat: no map rent", Logic.mapOldCategory("Rent","expense") == null);
        check("cat: no map salary", Logic.mapOldCategory("Salary","income") == null);
        check("cat: no map house fund", Logic.mapOldCategory("House Fund","saving") == null);
        check("cat: user category kept", Logic.mapOldCategory("Zakat","expense") == null);
        // icon library
        check("icons: 60+", Logic.ICON_LIBRARY.length >= 60);
        check("icons: default slugs in library", Logic.isLibraryIcon("bills")
                && Logic.isLibraryIcon("salary") && Logic.isLibraryIcon("savings"));
        check("icons: extra slugs", Logic.isLibraryIcon("coffee")
                && Logic.isLibraryIcon("pets") && Logic.isLibraryIcon("taxes"));
        check("icons: unknown slug", !Logic.isLibraryIcon("nope_nope"));
        check("icons: glyph present", Logic.iconGlyph("food").length() > 0);
        check("icons: bg opaque", (Logic.iconBg("food") & 0xFF000000) == 0xFF000000);
        // themes persist/normalize
        check("theme: 8 themes", Logic.THEMES.length == 8);
        check("theme: keep teal", "teal".equals(Logic.normalizeTheme("teal")));
        check("theme: blue->royal", "royal".equals(Logic.normalizeTheme("blue")));
        check("theme: purple->lavender", "lavender".equals(Logic.normalizeTheme("purple")));
        check("theme: unknown->peach", "peach".equals(Logic.normalizeTheme("zzz")));
        check("theme: null->peach", "peach".equals(Logic.normalizeTheme(null)));
        // account views persist/normalize
        check("accounts view: carousel", "carousel".equals(Logic.normalizeAccountView("carousel")));
        check("accounts view: grouped", "grouped".equals(Logic.normalizeAccountView("grouped")));
        check("accounts view: unknown->stacked", "stacked".equals(Logic.normalizeAccountView("zzz")));
        check("accounts view: null->stacked", "stacked".equals(Logic.normalizeAccountView(null)));
        // exchange UI pair only
        check("rates: dual pair only", Logic.visibleRateCurrencies("dual","AFN","AUD").size() == 1
                && "AUD".equals(Logic.visibleRateCurrencies("dual","AFN","AUD").get(0)));
        check("rates: single none", Logic.visibleRateCurrencies("single","AFN","AUD").isEmpty());
        check("rates: same currency none", Logic.visibleRateCurrencies("dual","SAR","SAR").isEmpty());
        check("rates: null second none", Logic.visibleRateCurrencies("dual","SAR",null).isEmpty());
        check("split: valid", Logic.splitValid(100, new double[]{60,40}));
        check("split: 3 parts cents", Logic.splitValid(10, new double[]{3.33,3.33,3.34}));
        check("split: wrong total", !Logic.splitValid(100, new double[]{60,30}));
        check("split: one part invalid", !Logic.splitValid(100, new double[]{100}));
        check("split: zero part invalid", !Logic.splitValid(100, new double[]{100,0}));
        check("calc: sum", Logic.evalExpression("12+8") == 20);
        check("calc: precedence", Logic.evalExpression("2+3*4") == 14);
        check("calc: division", Logic.evalExpression("100/4") == 25);
        check("calc: invalid", Double.isNaN(Logic.evalExpression("12+")));
        check("calc: div zero", Double.isNaN(Logic.evalExpression("5/0")));

        // v3.4 reports aggregation (Mohammad-like SAR/BDT, old+new categories data)
        String[] rt={"income","expense","expense","saving","transfer","expense",null,"expense"};
        double[] ram={800,3,415,100,1722,400000,50,9};
        String[] rc={"SAR","SAR","SAR","SAR","SAR","BDT","SAR","SAR"};
        String[] rda={"2026-12-01","2026-12-13","2026-12-08","2026-12-05","2026-12-11","2026-12-02","2026-12-03",null};
        double[] sar=Logic.reportTotals(rt,ram,rc,rda,"SAR","2026-12-01","2026-12-31");
        check("reports: SAR income", sar[0]==800);
        check("reports: SAR expense excl transfer", sar[1]==418);
        check("reports: SAR saving", sar[2]==100);
        check("reports: kept", sar[0]-sar[1]==382);
        double[] bdt=Logic.reportTotals(rt,ram,rc,rda,"BDT","2026-12-01","2026-12-31");
        check("reports: BDT separate", bdt[0]==0&&bdt[1]==400000&&bdt[2]==0);
        double[] empty=Logic.reportTotals(rt,ram,rc,rda,"SAR","2025-01-01","2025-01-31");
        check("reports: empty month zeros", empty[0]==0&&empty[1]==0&&empty[2]==0);
        check("reports: null safe", Logic.reportTotals(null,null,null,null,"SAR","2026-12-01","2026-12-31")[1]==0);
        check("reports: ragged arrays safe",
            Logic.reportTotals(new String[]{"expense"},new double[]{5,6},
                new String[]{"SAR"},new String[]{"2026-12-01"},"SAR",
                "2026-12-01","2026-12-31")[1]==5);
        System.out.println("---- " + passed + " passed, " + failed + " failed");
        if (failed > 0) System.exit(1);
    }
}
