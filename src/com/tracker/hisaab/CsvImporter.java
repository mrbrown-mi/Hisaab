package com.tracker.hisaab;

import java.text.SimpleDateFormat;
import java.util.ArrayList;
import java.util.Calendar;
import java.util.Date;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;
import java.util.Map;
import java.util.TimeZone;
import java.util.regex.Matcher;
import java.util.regex.Pattern;

/**
 * Flexible CSV importer for Paisa exports and similar expense-tracker CSVs.
 * Pure Java (no Android dependencies) so it can be unit-tested on a JVM.
 *
 * The exact Paisa CSV schema is not assumed: headers are matched by synonyms,
 * the delimiter is auto-detected, and dates/amounts are parsed leniently.
 */
public class CsvImporter {

    public static class Row {
        public String date = "";        // yyyy-MM-dd
        public String type = "";        // income | expense | saving | transfer
        public double amount = 0;       // always positive
        public String currency = "";    // ISO code / "" if unknown
        public String category = "";
        public String account = "";     // primary account (from, else to, else account)
        public String fromAccount = ""; // transfers only; "" = outside / none
        public String toAccount = "";   // transfers only; "" = outside / none
        public String direction = "";   // transfers: in | out | both
        public boolean assumedDirection = false;
        public String note = "";        // title / name
        public String description = ""; // separate description (v2.5)
        public String time = "";        // HH:mm or "" (v2.5)
        public String goal = "";
        public String person = "";
        public String place = "";
        public String categoryEmoji = "";
        public String accountEmoji = "";
    }

    public static class Result {
        public final List<Row> rows = new ArrayList<Row>();
        public int totalDataRows = 0;
        public int invalidRows = 0;
        public int transferRows = 0;    // transfer rows parsed into rows (not skipped)
        public int assumedTransferRows = 0;
        public int otherCurrencyRows = 0;
        public char delimiter = ',';
        public String headersFound = "";
        public String inferredTypeNote = "";
        public String error = null;     // fatal error: nothing can be imported
    }

    // ------------------------------------------------------------------ CSV

    /** Split CSV text into records, honouring quotes, embedded commas/newlines. */
    static List<List<String>> parseCsv(String text, char delim) {
        List<List<String>> records = new ArrayList<List<String>>();
        List<String> cur = new ArrayList<String>();
        StringBuilder field = new StringBuilder();
        boolean inQuotes = false;
        boolean fieldStarted = false;
        int i = 0, n = text.length();
        while (i < n) {
            char c = text.charAt(i);
            if (inQuotes) {
                if (c == '"') {
                    if (i + 1 < n && text.charAt(i + 1) == '"') { field.append('"'); i += 2; }
                    else { inQuotes = false; i++; }
                } else { field.append(c); i++; }
            } else if (c == '"' && field.length() == 0 && !fieldStarted) {
                inQuotes = true; fieldStarted = true; i++;
            } else if (c == delim) {
                cur.add(field.toString()); field.setLength(0); fieldStarted = false; i++;
            } else if (c == '\r' || c == '\n') {
                if (c == '\r' && i + 1 < n && text.charAt(i + 1) == '\n') i++;
                i++;
                cur.add(field.toString()); field.setLength(0); fieldStarted = false;
                records.add(cur); cur = new ArrayList<String>();
            } else {
                field.append(c); fieldStarted = true; i++;
            }
        }
        if (field.length() > 0 || fieldStarted || !cur.isEmpty()) {
            cur.add(field.toString());
            records.add(cur);
        }
        // drop fully-empty records
        List<List<String>> out = new ArrayList<List<String>>();
        for (List<String> r : records) {
            boolean empty = true;
            for (String s : r) if (s.trim().length() > 0) { empty = false; break; }
            if (!empty) out.add(r);
        }
        return out;
    }

    static char detectDelimiter(String text) {
        // look at the first non-empty line, counting delimiters outside quotes
        String[] lines = text.split("\r\n|\r|\n", -1);
        String first = "";
        for (String l : lines) if (l.trim().length() > 0) { first = l; break; }
        int comma = 0, semi = 0, tab = 0;
        boolean inQ = false;
        for (int i = 0; i < first.length(); i++) {
            char c = first.charAt(i);
            if (c == '"') inQ = !inQ;
            else if (!inQ) {
                if (c == ',') comma++;
                else if (c == ';') semi++;
                else if (c == '\t') tab++;
            }
        }
        if (semi > comma && semi >= tab) return ';';
        if (tab > comma && tab > semi) return '\t';
        return ',';
    }

    // -------------------------------------------------------------- headers

    static String normHeader(String h) {
        return h.toLowerCase(Locale.US).replaceAll("[^a-z0-9]", "");
    }

    private static boolean in(String v, String... options) {
        for (String o : options) if (o.equals(v)) return true;
        return false;
    }

    /** Map a normalized header to a field key, or null. Order matters. */
    static String headerField(String norm) {
        if (in(norm, "time", "transactiontime", "entrytime", "txntime")) return "time";
        if (in(norm, "date", "transactiondate", "datetime", "dateandtime",
                "timestamp", "createdat", "entrydate", "day",
                "txndate", "valuedate", "postingdate")) return "date";
        if (in(norm, "categoryemoji", "categoryicon")) return "categoryemoji";
        if (in(norm, "accountemoji", "accounticon")) return "accountemoji";
        if (in(norm, "emoji", "icon")) return "categoryemoji";
        if (in(norm, "subcategory", "subcat")) return "subcategory";
        if (in(norm, "category", "categoryname", "group", "cat")) return "category";
        if (in(norm, "type", "transactiontype", "kind", "direction", "debitcredit",
                "drcr", "inout", "entrytype", "txntype")) return "type";
        if (in(norm, "debit", "debitamount", "moneyout", "expenseamount", "outflow", "paidout")) return "debit";
        if (in(norm, "credit", "creditamount", "moneyin", "incomeamount", "inflow", "paidin")) return "credit";
        if (in(norm, "amount", "value", "total", "money", "price", "cost", "sum",
                "transactionamount", "amt", "netamount")) return "amount";
        if (in(norm, "fromaccount", "sourceaccount", "accountfrom", "from",
                "senderaccount", "debitedaccount", "originaccount")) return "fromaccount";
        if (in(norm, "toaccount", "destinationaccount", "accountto", "to",
                "destination", "transferaccount", "counteraccount", "otheraccount",
                "linkedaccount", "targetaccount", "receivingaccount", "depositaccount",
                "beneficiaryaccount", "creditedaccount")) return "toaccount";
        if (in(norm, "account", "accountname", "paymentmethod", "wallet", "bank",
                "source", "payment", "mode", "paidvia", "paidfrom",
                "accounttype", "method")) return "account";
        if (in(norm, "currency", "curr", "currencycode", "ccy")) return "currency";
        if (in(norm, "goal", "savingsgoal", "savinggoal")) return "goal";
        if (in(norm, "tags", "tag", "labels", "label")) return "tags";
        if (in(norm, "person", "people", "withperson", "contact")) return "person";
        if (in(norm, "place", "location", "where")) return "place";
        if (in(norm, "description", "desc")) return "description";
        if (in(norm, "title", "name", "merchant", "payee", "item",
                "transaction", "particulars")) return "title";
        if (in(norm, "note", "notes", "details", "remark", "remarks", "memo",
                "comment", "comments")) return "note";
        // contains-based fallbacks for decorated headers e.g. "Amount (SAR)"
        if (norm.contains("amount")) return "amount";
        if (norm.contains("date")) return "date";
        if (norm.contains("categor")) return "category";
        if (norm.contains("from") && norm.contains("account")) return "fromaccount";
        if ((norm.contains("to") || norm.contains("destination") || norm.contains("transfer")
                || norm.contains("counter") || norm.contains("linked")) && norm.contains("account"))
            return "toaccount";
        if (norm.contains("account")) return "account";
        if (norm.contains("currenc")) return "currency";
        if (norm.contains("description")) return "description";
        if (norm.contains("type")) return "type";
        return null;
    }

    // --------------------------------------------------------------- dates

    private static String ymd(int y, int m, int d) {
        Calendar c = Calendar.getInstance();
        c.setLenient(false);
        c.clear();
        c.set(y, m - 1, d);
        try {
            c.getTime(); // validates
        } catch (Exception e) { return null; }
        if (y < 1970 || y > 2100) return null;
        return String.format(Locale.US, "%04d-%02d-%02d", y, m, d);
    }

    private static int fullYear(int y) {
        if (y < 100) return y < 70 ? 2000 + y : 1900 + y;
        return y;
    }

    /** Parse many date formats to yyyy-MM-dd, or null. Day-first for ambiguous numeric dates. */
    public static String parseDate(String raw) {
        if (raw == null) return null;
        String s = raw.trim();
        if (s.length() == 0) return null;

        // epoch seconds / millis
        if (s.matches("\\d{10}|\\d{13}")) {
            try {
                long v = Long.parseLong(s);
                if (s.length() == 10) v *= 1000L;
                Date d = new Date(v);
                return new SimpleDateFormat("yyyy-MM-dd", Locale.US).format(d);
            } catch (Exception e) { return null; }
        }

        // ISO-like: yyyy-MM-dd optionally followed by time
        Matcher m = Pattern.compile("^(\\d{4})[-/.](\\d{1,2})[-/.](\\d{1,2})([T ].*)?$").matcher(s);
        if (m.matches()) return ymd(Integer.parseInt(m.group(1)), Integer.parseInt(m.group(2)), Integer.parseInt(m.group(3)));

        // numeric d/m/Y, d-m-Y, d.m.Y (also M/d/Y when unambiguous)
        m = Pattern.compile("^(\\d{1,2})[/\\-.](\\d{1,2})[/\\-.](\\d{2,4})([T ].*)?$").matcher(s);
        if (m.matches()) {
            int a = Integer.parseInt(m.group(1));
            int b = Integer.parseInt(m.group(2));
            int y = fullYear(Integer.parseInt(m.group(3)));
            if (a > 12 && b <= 12) return ymd(y, b, a);          // d/m/Y
            if (b > 12 && a <= 12) return ymd(y, a, b);          // M/d/Y
            return ymd(y, b, a);                                  // ambiguous: day-first
        }

        // textual month formats; strip any trailing time portion
        String t = s.replaceAll("(?i)\\s+\\d{1,2}:\\d{2}(:\\d{2})?\\s*(am|pm)?$", "").trim();
        String[] patterns = {
            "dd MMM yyyy", "d MMM yyyy", "dd-MMM-yyyy", "d-MMM-yyyy",
            "MMM dd, yyyy", "MMM d, yyyy", "MMM dd yyyy", "MMM d yyyy",
            "dd MMMM yyyy", "d MMMM yyyy", "MMMM dd, yyyy", "MMMM d, yyyy",
            "yyyy MMM dd", "dd MMM yy", "d MMM yy"
        };
        for (String p : patterns) {
            try {
                SimpleDateFormat f = new SimpleDateFormat(p, Locale.ENGLISH);
                f.setLenient(false);
                Date d = f.parse(t);
                Calendar c = Calendar.getInstance();
                c.setTime(d);
                return ymd(c.get(Calendar.YEAR), c.get(Calendar.MONTH) + 1, c.get(Calendar.DAY_OF_MONTH));
            } catch (Exception ignored) { }
        }
        return null;
    }

    /** Extract HH:mm (24h) from a date/time string, or "" if none.
     *  Handles "2026-12-11 20:58", ISO T times, "8:58 PM", "20:58:30", epoch. */
    public static String parseTime(String raw) {
        if (raw == null) return "";
        String s = raw.trim();
        if (s.length() == 0) return "";
        if (s.matches("\\d{10}|\\d{13}")) {
            try {
                long v = Long.parseLong(s);
                if (s.length() == 10) v *= 1000L;
                return new SimpleDateFormat("HH:mm", Locale.US).format(new Date(v));
            } catch (Exception e) { return ""; }
        }
        Matcher m = Pattern.compile("(\\d{1,2}):(\\d{2})(?::\\d{2})?\\s*([AaPp][Mm])?").matcher(s);
        if (!m.find()) return "";
        int h = Integer.parseInt(m.group(1));
        int min = Integer.parseInt(m.group(2));
        String ap = m.group(3);
        if (ap != null) {
            if (h < 1 || h > 12) return "";
            if (ap.equalsIgnoreCase("pm") && h != 12) h += 12;
            if (ap.equalsIgnoreCase("am") && h == 12) h = 0;
        }
        if (h > 23 || min > 59) return "";
        return String.format(Locale.US, "%02d:%02d", h, min);
    }

    // -------------------------------------------------------------- amounts

    public static class Amount {
        public double value = Double.NaN;   // signed
        public String currency = "";        // detected currency code or ""
    }

    static String detectCurrency(String s) {
        String low = s.toLowerCase(Locale.US);
        if (s.contains("৳") || low.contains("bdt") || low.contains("taka") || low.contains(" tk")) return "BDT";
        if (s.contains("\u20C1") || s.contains("﷼") || s.contains("ر.س") || low.contains("sar") || low.contains("riyal") || low.contains(" sr")) return "SAR";
        if (s.contains("\u20C3")) return "AED";
        if (s.contains("₱") || low.contains("php") || low.contains("peso")) return "PHP";
        if (low.contains("idr") || low.contains("rupiah") || low.contains(" rp")) return "IDR";
        if (s.contains("¥") || low.contains("jpy") || low.contains("yen")) return "JPY";
        if (s.contains("₩") || low.contains("krw")) return "KRW";
        if (s.contains("฿") || low.contains("thb") || low.contains("baht")) return "THB";
        if (s.contains("₫") || low.contains("vnd")) return "VND";
        if (s.contains("₺") || low.contains("try") || low.contains("lira")) return "TRY";
        if (s.contains("₽") || low.contains("rub")) return "RUB";
        if (s.contains("₴") || low.contains("uah")) return "UAH";
        if (low.contains("myr") || low.contains("ringgit")) return "MYR";
        if (low.contains("sgd")) return "SGD";
        if (low.contains("hkd")) return "HKD";
        if (low.contains("aud")) return "AUD";
        if (low.contains("cad")) return "CAD";
        if (low.contains("nzd")) return "NZD";
        if (low.contains("chf")) return "CHF";
        if (low.contains("npr")) return "NPR";
        if (low.contains("lkr")) return "LKR";
        if (low.contains("mmk")) return "MMK";
        if (low.contains("cny") || low.contains("yuan")) return "CNY";
        if (low.contains("usd") || s.contains("$")) return "USD";
        if (low.contains("eur") || s.contains("€")) return "EUR";
        if (low.contains("gbp") || s.contains("£")) return "GBP";
        if (low.contains("inr") || s.contains("₹")) return "INR";
        if (low.contains("pkr")) return "PKR";
        if (low.contains("aed") || low.contains("dirham")) return "AED";
        if (low.contains("kwd")) return "KWD";
        if (low.contains("qar")) return "QAR";
        if (low.contains("omr")) return "OMR";
        if (low.contains("bhd")) return "BHD";
        return "";
    }

    /** Parse an amount like "SAR 1,250.50", "(300)", "-45", "1.234,56", "12,50" (decimal comma). */
    public static Amount parseAmount(String raw, char delimiter) {
        Amount a = new Amount();
        if (raw == null) return a;
        String s = raw.trim();
        if (s.length() == 0) return a;
        a.currency = detectCurrency(s);
        boolean negative = false;
        if (s.startsWith("(") && s.endsWith(")")) { negative = true; s = s.substring(1, s.length() - 1); }
        // keep digits, separators, sign
        StringBuilder keep = new StringBuilder();
        for (int i = 0; i < s.length(); i++) {
            char c = s.charAt(i);
            if (Character.isDigit(c) || c == '.' || c == ',' || c == '-' || c == '+') keep.append(c);
        }
        s = keep.toString();
        if (s.startsWith("-")) { negative = true; s = s.substring(1); }
        if (s.startsWith("+")) s = s.substring(1);
        if (s.endsWith("-")) { negative = true; s = s.substring(0, s.length() - 1); }
        s = s.replace("-", "").replace("+", "");
        if (s.length() == 0 || !s.matches(".*\\d.*")) return a;

        boolean hasDot = s.contains("."), hasComma = s.contains(",");
        if (hasDot && hasComma) {
            // last separator is the decimal separator
            if (s.lastIndexOf(',') > s.lastIndexOf('.')) s = s.replace(".", "").replace(",", ".");
            else s = s.replace(",", "");
        } else if (hasComma) {
            if (s.matches("\\d{1,3}(,\\d{3})+")) {
                s = s.replace(",", "");                       // thousands groups
            } else if (delimiter != ',' && s.matches("\\d+,\\d{1,2}")) {
                s = s.replace(",", ".");                      // decimal comma
            } else {
                s = s.replace(",", "");                       // fallback: thousands
            }
        } else if (hasDot && s.matches("\\d{1,3}(\\.\\d{3})+")) {
            s = s.replace(".", "");                           // European thousands
        }
        try {
            double v = Double.parseDouble(s);
            a.value = negative ? -v : v;
        } catch (Exception e) { a.value = Double.NaN; }
        return a;
    }

    // ---------------------------------------------------------------- types

    /** Returns income/expense/saving/transfer or "" if unrecognised. */
    static String parseType(String raw) {
        if (raw == null) return "";
        String t = raw.trim().toLowerCase(Locale.US);
        if (t.length() == 0) return "";
        if (t.contains("transfer")) return "transfer";
        if (t.contains("saving") || t.equals("save") || t.contains("investment")) return "saving";
        if (in(t, "income", "credit", "cr", "in", "earning", "earnings", "salary",
                "deposit", "received", "inflow", "plus") || t.contains("income")) return "income";
        if (in(t, "expense", "debit", "dr", "out", "spending", "payment", "withdrawal",
                "withdraw", "outflow", "minus", "purchase") || t.contains("expense")) return "expense";
        return "";
    }

    // ---------------------------------------------------------------- parse

    public static Result parse(String text) {
        Result res = new Result();
        if (text == null || text.trim().length() == 0) {
            res.error = "The file is empty.";
            return res;
        }
        if (text.charAt(0) == '\uFEFF') text = text.substring(1);
        res.delimiter = detectDelimiter(text);
        List<List<String>> records = parseCsv(text, res.delimiter);
        if (records.isEmpty()) {
            res.error = "No rows found in the file.";
            return res;
        }

        // header mapping from the first record
        List<String> header = records.get(0);
        Map<String, Integer> col = new HashMap<String, Integer>();
        StringBuilder hb = new StringBuilder();
        for (int i = 0; i < header.size(); i++) {
            String h = header.get(i).trim();
            if (hb.length() > 0) hb.append(", ");
            hb.append(h);
            String f = headerField(normHeader(h));
            if (f != null && !col.containsKey(f)) col.put(f, i);
        }
        res.headersFound = hb.toString();

        if (!col.containsKey("date") && col.containsKey("time"))
            col.put("date", col.get("time")); // datetime stored in a Time column
        boolean hasHeader = col.containsKey("date")
                && (col.containsKey("amount") || col.containsKey("debit") || col.containsKey("credit"));
        int firstData = 1;
        if (!hasHeader) {
            // headerless fallback: date,title,amount,type,category,account,note
            List<String> r0 = records.get(0);
            if (r0.size() >= 3 && parseDate(r0.get(0)) != null
                    && !Double.isNaN(parseAmount(r0.get(2), res.delimiter).value)) {
                col.clear();
                col.put("date", 0); col.put("title", 1); col.put("amount", 2);
                if (r0.size() > 3) col.put("type", 3);
                if (r0.size() > 4) col.put("category", 4);
                if (r0.size() > 5) col.put("account", 5);
                if (r0.size() > 6) col.put("note", 6);
                firstData = 0;
                res.headersFound = "(no header row)";
            } else {
                res.error = "Could not find date and amount columns. Header row found: " + res.headersFound;
                return res;
            }
        }

        // pre-scan: does the file use signed amounts (any negative)?
        boolean anyNegative = false;
        boolean hasTypeCol = col.containsKey("type");
        for (int r = firstData; r < records.size() && !anyNegative; r++) {
            String amtRaw = get(records.get(r), col, "amount");
            if (amtRaw != null && parseAmount(amtRaw, res.delimiter).value < 0) anyNegative = true;
        }
        if (!hasTypeCol) {
            res.inferredTypeNote = anyNegative
                    ? "No type column: negative amounts counted as expenses, positive as income."
                    : "No type column: all amounts counted as expenses (except savings categories).";
        }

        for (int r = firstData; r < records.size(); r++) {
            List<String> rec = records.get(r);
            res.totalDataRows++;

            String date = parseDate(get(rec, col, "date"));
            if (date == null) { res.invalidRows++; continue; }

            // amount (single column, or debit/credit pair)
            double signed;
            String amtCurrency = "";
            if (col.containsKey("amount")) {
                Amount am = parseAmount(get(rec, col, "amount"), res.delimiter);
                signed = am.value; amtCurrency = am.currency;
            } else {
                Amount dr = parseAmount(get(rec, col, "debit"), res.delimiter);
                Amount cr = parseAmount(get(rec, col, "credit"), res.delimiter);
                double d = Double.isNaN(dr.value) ? 0 : Math.abs(dr.value);
                double c = Double.isNaN(cr.value) ? 0 : Math.abs(cr.value);
                if (d == 0 && c == 0) { res.invalidRows++; continue; }
                signed = c - d;
                amtCurrency = cr.currency.length() > 0 ? cr.currency : dr.currency;
                if (!col.containsKey("type")) {
                    // debit = money out, credit = money in; handled below via sign
                }
            }
            if (Double.isNaN(signed) || signed == 0) { res.invalidRows++; continue; }

            String typeRaw = trimOr(get(rec, col, "type"), "");
            String type = parseType(typeRaw);
            String category = trimOr(get(rec, col, "category"), "");
            String titleRaw = trimOr(get(rec, col, "title"), "");
            String descRaw = trimOr(get(rec, col, "description"), "");
            String noteRaw = trimOr(get(rec, col, "note"), "");
            String hintText = (typeRaw + " " + category + " " + titleRaw + " " + descRaw + " " + noteRaw)
                    .toLowerCase(Locale.US);
            boolean openingBalance = hintText.contains("opening balance")
                    || hintText.contains("initial balance")
                    || hintText.contains("balance adjustment")
                    || hintText.contains("openingbalance");
            boolean transferCategory = category.toLowerCase(Locale.US).contains("transfer");
            if (openingBalance) type = "transfer";
            else if (transferCategory && type.length() == 0) type = "transfer";
            boolean savingCategory = category.toLowerCase(Locale.US).contains("saving");
            if (!"transfer".equals(type) && savingCategory && !"income".equals(type)) type = "saving";
            if (type.length() == 0) {
                if (signed < 0) type = "expense";
                else if (col.containsKey("debit") || col.containsKey("credit")) type = "income";
                else type = anyNegative ? "income" : "expense";
            }

            Row row = new Row();
            row.date = date;
            row.type = type;
            row.amount = Math.abs(signed);
            row.category = category;
            row.account = trimOr(get(rec, col, "account"), "");
            row.goal = "transfer".equals(type) ? "" : trimOr(get(rec, col, "goal"), "");

            if ("transfer".equals(type)) {
                String from = trimOr(get(rec, col, "fromaccount"), "");
                String to = trimOr(get(rec, col, "toaccount"), "");
                String acc = row.account;
                if (from.length() > 0 && to.length() > 0) {
                    row.fromAccount = from; row.toAccount = to; row.direction = "both";
                } else if (to.length() > 0 && acc.length() > 0 && !acc.equalsIgnoreCase(to)) {
                    row.fromAccount = acc; row.toAccount = to; row.direction = "both";
                } else if (from.length() > 0 && acc.length() > 0 && !acc.equalsIgnoreCase(from)) {
                    row.fromAccount = from; row.toAccount = acc; row.direction = "both";
                } else if (to.length() > 0) {
                    row.toAccount = to; row.direction = "in";
                } else if (from.length() > 0) {
                    // an explicit From Account column means money leaves that account,
                    // unless the amount is signed positive in a signed file
                    row.fromAccount = from;
                    row.direction = (openingBalance && signed > 0) ? "in" : "out";
                    if ("in".equals(row.direction)) { row.toAccount = from; row.fromAccount = ""; }
                } else if (acc.length() > 0) {
                    String dir = directionHint(typeRaw, hintText);
                    if (dir.length() == 0) {
                        if (signed < 0) dir = "out";
                        else if (col.containsKey("debit") || col.containsKey("credit")) dir = "in";
                        else if (openingBalance) dir = "in";
                        else if (anyNegative) dir = "in";
                        else { dir = "in"; row.assumedDirection = true; }
                    }
                    row.direction = dir;
                    if ("in".equals(dir)) row.toAccount = acc; else row.fromAccount = acc;
                } else {
                    res.invalidRows++; continue;
                }
                row.account = row.fromAccount.length() > 0 ? row.fromAccount : row.toAccount;
                if (row.category.length() == 0)
                    row.category = openingBalance ? "Opening balance" : "Transfer";
                res.transferRows++;
                if (row.assumedDirection) res.assumedTransferRows++;
            }

            String curCol = get(rec, col, "currency");
            String cur = curCol != null && curCol.trim().length() > 0
                    ? detectCurrency(curCol.trim())
                    : "";
            if (cur.length() == 0 && curCol != null) {
                String cc = curCol.trim().toUpperCase(Locale.US);
                if (cc.matches("[A-Z]{3}")) cur = cc;
            }
            if (cur.length() == 0) cur = amtCurrency;
            row.currency = cur;
            if (cur.length() > 0 && !Currencies.isValid(cur)) res.otherCurrencyRows++;

            // Title vs description (v2.5): note = title/name, description = the rest.
            // legacyNote(note, description, person, place) reconstructs the combined
            // note older versions stored, so duplicate fingerprints still match.
            row.categoryEmoji = trimOr(get(rec, col, "categoryemoji"), "");
            row.accountEmoji = trimOr(get(rec, col, "accountemoji"), "");
            row.person = trimOr(get(rec, col, "person"), "");
            row.place = trimOr(get(rec, col, "place"), "");
            String timeCol = parseTime(get(rec, col, "time"));
            row.time = timeCol.length() > 0 ? timeCol : parseTime(get(rec, col, "date"));
            StringBuilder desc = new StringBuilder();
            if (titleRaw.length() > 0) {
                row.note = titleRaw;
                appendNote(desc, descRaw);
                appendNote(desc, noteRaw);
            } else if (descRaw.length() > 0) {
                row.note = descRaw;
                appendNote(desc, noteRaw);
            } else {
                row.note = noteRaw;
            }
            appendNote(desc, get(rec, col, "subcategory"));
            appendNote(desc, get(rec, col, "tags"));
            // avoid duplicating the title inside the description
            row.description = desc.toString();
            if (row.description.equalsIgnoreCase(row.note)) row.description = "";
            res.rows.add(row);
        }
        return res;
    }

    private static String get(List<String> rec, Map<String, Integer> col, String field) {
        Integer i = col.get(field);
        if (i == null || i >= rec.size()) return null;
        return rec.get(i);
    }

    private static String trimOr(String s, String fallback) {
        if (s == null) return fallback;
        String t = s.trim();
        return t.length() == 0 ? fallback : t;
    }

    private static void appendNote(StringBuilder note, String part) {
        if (part == null) return;
        String p = part.trim();
        if (p.length() == 0) return;
        if (note.length() > 0) {
            if (note.toString().toLowerCase(Locale.US).contains(p.toLowerCase(Locale.US))) return;
            note.append(" · ");
        }
        note.append(p);
    }

    /** Direction hint from type/note text for single-account transfers: in/out or "". */
    static String directionHint(String typeRaw, String hintText) {
        String t = typeRaw.toLowerCase(Locale.US);
        if (t.contains("transfer in") || t.contains("incoming") || t.contains("received")
                || t.equals("credit") || t.contains("deposit")) return "in";
        if (t.contains("transfer out") || t.contains("outgoing") || t.contains("sent")
                || t.equals("debit") || t.contains("withdraw")) return "out";
        if (hintText.contains("transfer in") || hintText.contains("incoming transfer")
                || hintText.contains("received from")) return "in";
        if (hintText.contains("transfer out") || hintText.contains("outgoing transfer")
                || hintText.contains("sent to")) return "out";
        return "";
    }

    /** Net effect of a row on total balance across all accounts.
     *  Both-account transfers net to zero; single-account transfer-in is +,
     *  transfer-out is -. Income +, expense/saving -. */
    public static double netBalanceEffect(Row r) {
        if ("transfer".equals(r.type)) {
            if ("in".equals(r.direction)) return r.amount;
            if ("out".equals(r.direction)) return -r.amount;
            return 0;
        }
        return "income".equals(r.type) ? r.amount : -r.amount;
    }

    /** Duplicate fingerprint for transfers: date + amount + from + to + note. */
    public static String transferFingerprint(String date, double amount,
                                             String fromAccount, String toAccount, String note) {
        return date + "|" + String.format(Locale.US, "%.2f", amount) + "|transfer|"
                + normText(fromAccount) + "|" + normText(toAccount) + "|" + normText(note);
    }

    /** Duplicate fingerprint: date + amount + type + category + account + note.
     *  Unchanged from v2.1 so already-imported income/expense rows still match. */
    public static String fingerprint(String date, double amount, String type,
                                     String category, String account, String note) {
        return date + "|" + String.format(Locale.US, "%.2f", amount) + "|" + type + "|"
                + normText(category) + "|" + normText(account) + "|" + normText(note);
    }

    /** Note as pre-v2.3 imports stored it (person/place appended), so duplicate
     *  fingerprints still match entries imported before person/place fields existed. */
    public static String legacyNote(String note, String person, String place) {
        return legacyNote(note, "", person, place);
    }

    /** Combined note as pre-v2.5 imports stored it (title · description · person
     *  · place), so fingerprints match entries imported before the split. */
    public static String legacyNote(String note, String description, String person, String place) {
        StringBuilder sb = new StringBuilder();
        appendNote(sb, note);
        appendNote(sb, description);
        appendNote(sb, person);
        appendNote(sb, place);
        return sb.toString();
    }

    static String normText(String s) {
        if (s == null) return "";
        return s.trim().toLowerCase(Locale.US).replaceAll("\\s+", " ");
    }
}
