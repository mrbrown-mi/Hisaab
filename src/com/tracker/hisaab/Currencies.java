package com.tracker.hisaab;

import java.util.ArrayList;
import java.util.HashMap;
import java.util.List;
import java.util.Locale;

/** ISO 4217 currencies: code, English name, display symbol, and
 *  approximate default exchange rates (units per 1 USD) used only as
 *  editable starting points for combined totals. Pure JVM-testable. */
public class Currencies {
    public static final String SAR_SIGN = "\u20C1"; // official Saudi riyal sign
    public static final String AED_SIGN = "\u20C3"; // official UAE dirham sign
    // code|name|symbol
    private static final String[] DATA = {
        "AED|United Arab Emirates Dirham|\u20c3",
        "AFN|Afghan Afghani|\u060b",
        "ALL|Albanian Lek|L",
        "AMD|Armenian Dram|\u058f",
        "ANG|Netherlands Antillean Guilder|\u0192",
        "AOA|Angolan Kwanza|Kz",
        "ARS|Argentine Peso|$",
        "AUD|Australian Dollar|A$",
        "AWG|Aruban Florin|\u0192",
        "AZN|Azerbaijani Manat|\u20bc",
        "BAM|Bosnia-Herzegovina Convertible Mark|KM",
        "BBD|Barbadian Dollar|Bds$",
        "BDT|Bangladeshi Taka|\u09f3",
        "BGN|Bulgarian Lev|\u043b\u0432",
        "BHD|Bahraini Dinar|BD",
        "BIF|Burundian Franc|BIF",
        "BMD|Bermudan Dollar|BMD",
        "BND|Brunei Dollar|B$",
        "BOB|Bolivian Boliviano|Bs",
        "BOV|Bolivian Mvdol|BOV",
        "BRL|Brazilian Real|R$",
        "BSD|Bahamian Dollar|B$",
        "BTN|Bhutanese Ngultrum|Nu",
        "BWP|Botswanan Pula|P",
        "BYN|Belarusian Ruble|Br",
        "BZD|Belize Dollar|BZ$",
        "CAD|Canadian Dollar|C$",
        "CDF|Congolese Franc|FC",
        "CHE|WIR Euro|CHE",
        "CHF|Swiss Franc|CHF",
        "CHW|WIR Franc|CHW",
        "CLF|Chilean Unit of Account (UF)|CLF",
        "CLP|Chilean Peso|$",
        "CNY|Chinese Yuan|\u5143",
        "COP|Colombian Peso|$",
        "COU|Colombian Real Value Unit|COU",
        "CRC|Costa Rican Col\u00f3n|\u20a1",
        "CUC|Cuban Convertible Peso|CUC",
        "CUP|Cuban Peso|$",
        "CVE|Cape Verdean Escudo|$",
        "CZK|Czech Koruna|K\u010d",
        "DJF|Djiboutian Franc|Fdj",
        "DKK|Danish Krone|kr",
        "DOP|Dominican Peso|RD$",
        "DZD|Algerian Dinar|DA",
        "EGP|Egyptian Pound|E\u00a3",
        "ERN|Eritrean Nakfa|Nfk",
        "ETB|Ethiopian Birr|Br",
        "EUR|Euro|\u20ac",
        "FJD|Fijian Dollar|FJ$",
        "FKP|Falkland Islands Pound|\u00a3",
        "GBP|British Pound|\u00a3",
        "GEL|Georgian Lari|\u20be",
        "GHS|Ghanaian Cedi|GH\u20b5",
        "GIP|Gibraltar Pound|\u00a3",
        "GMD|Gambian Dalasi|D",
        "GNF|Guinean Franc|FG",
        "GTQ|Guatemalan Quetzal|Q",
        "GYD|Guyanaese Dollar|G$",
        "HKD|Hong Kong Dollar|HK$",
        "HNL|Honduran Lempira|L",
        "HTG|Haitian Gourde|G",
        "HUF|Hungarian Forint|Ft",
        "IDR|Indonesian Rupiah|Rp",
        "ILS|Israeli New Shekel|\u20aa",
        "INR|Indian Rupee|\u20b9",
        "IQD|Iraqi Dinar|IQD",
        "IRR|Iranian Rial|\ufdfc",
        "ISK|Icelandic Kr\u00f3na|kr",
        "JMD|Jamaican Dollar|J$",
        "JOD|Jordanian Dinar|JD",
        "JPY|Japanese Yen|\u00a5",
        "KES|Kenyan Shilling|KSh",
        "KGS|Kyrgystani Som|\u0441",
        "KHR|Cambodian Riel|\u17db",
        "KMF|Comorian Franc|CF",
        "KPW|North Korean Won|\u20a9",
        "KRW|South Korean Won|\u20a9",
        "KWD|Kuwaiti Dinar|KD",
        "KYD|Cayman Islands Dollar|KYD",
        "KZT|Kazakhstani Tenge|\u20b8",
        "LAK|Laotian Kip|\u20ad",
        "LBP|Lebanese Pound|L\u00a3",
        "LKR|Sri Lankan Rupee|Rs",
        "LRD|Liberian Dollar|L$",
        "LSL|Lesotho Loti|L",
        "LYD|Libyan Dinar|LD",
        "MAD|Moroccan Dirham|MAD",
        "MDL|Moldovan Leu|L",
        "MGA|Malagasy Ariary|Ar",
        "MKD|Macedonian Denar|\u0434\u0435\u043d",
        "MMK|Myanmar Kyat|K",
        "MNT|Mongolian Tugrik|\u20ae",
        "MOP|Macanese Pataca|MOP$",
        "MRU|Mauritanian Ouguiya|UM",
        "MUR|Mauritian Rupee|Rs",
        "MVR|Maldivian Rufiyaa|Rf",
        "MWK|Malawian Kwacha|MK",
        "MXN|Mexican Peso|MX$",
        "MXV|Mexican Investment Unit|MXV",
        "MYR|Malaysian Ringgit|RM",
        "MZN|Mozambican Metical|MT",
        "NAD|Namibian Dollar|N$",
        "NGN|Nigerian Naira|\u20a6",
        "NIO|Nicaraguan C\u00f3rdoba|C$",
        "NOK|Norwegian Krone|kr",
        "NPR|Nepalese Rupee|Rs",
        "NZD|New Zealand Dollar|NZ$",
        "OMR|Omani Rial|OMR",
        "PAB|Panamanian Balboa|B/.",
        "PEN|Peruvian Sol|S/",
        "PGK|Papua New Guinean Kina|K",
        "PHP|Philippine Peso|\u20b1",
        "PKR|Pakistani Rupee|Rs",
        "PLN|Polish Zloty|z\u0142",
        "PYG|Paraguayan Guarani|\u20b2",
        "QAR|Qatari Rial|QR",
        "RON|Romanian Leu|lei",
        "RUB|Russian Ruble|\u20bd",
        "RUR|Russian Ruble (1991\u20131998)|RUR",
        "RWF|Rwandan Franc|RF",
        "SAR|Saudi Riyal|\u20c1",
        "SBD|Solomon Islands Dollar|SI$",
        "SCR|Seychellois Rupee|Rs",
        "SDD|Sudanese Dinar (1992\u20132007)|SDD",
        "SDG|Sudanese Pound|SDG",
        "SEK|Swedish Krona|kr",
        "SGD|Singapore Dollar|S$",
        "SHP|St. Helena Pound|\u00a3",
        "SLE|Sierra Leonean Leone|Le",
        "SOS|Somali Shilling|Sh",
        "SRD|Surinamese Dollar|$",
        "SSP|South Sudanese Pound|SSP",
        "STD|S\u00e3o Tom\u00e9 & Pr\u00edncipe Dobra (1977\u20132017)|STD",
        "STN|Sao Tome Dobra|Db",
        "SVC|Salvadoran Col\u00f3n|SVC",
        "SYP|Syrian Pound|S\u00a3",
        "SZL|Swazi Lilangeni|L",
        "THB|Thai Baht|\u0e3f",
        "TJS|Tajikistani Somoni|SM",
        "TMT|Turkmenistani Manat|T",
        "TND|Tunisian Dinar|DT",
        "TOP|Tongan Pa\u02bbanga|T$",
        "TPE|Timorese Escudo|TPE",
        "TRY|Turkish Lira|\u20ba",
        "TTD|Trinidad & Tobago Dollar|TT$",
        "TWD|New Taiwan Dollar|NT$",
        "TZS|Tanzanian Shilling|TSh",
        "UAH|Ukrainian Hryvnia|\u20b4",
        "UGX|Ugandan Shilling|USh",
        "USD|US Dollar|$",
        "USN|US Dollar (Next day)|USN",
        "USS|US Dollar (Same day)|USS",
        "UYI|Uruguayan Peso (Indexed Units)|UYI",
        "UYU|Uruguayan Peso|$U",
        "UZS|Uzbekistani Som|so\u2019m",
        "VED|Venezuelan Bol\u00edvar Soberano|VED",
        "VES|Venezuelan Bolivar|Bs",
        "VND|Vietnamese Dong|\u20ab",
        "VUV|Vanuatu Vatu|VT",
        "WST|Samoan Tala|WS$",
        "XAD|Arab Accounting Dinar|XAD",
        "XAF|Central African CFA Franc|FCFA",
        "XCD|East Caribbean Dollar|EC$",
        "XCG|Caribbean Guilder|XCG",
        "XOF|West African CFA Franc|CFA",
        "XPF|CFP Franc|\u20a3",
        "YER|Yemeni Rial|YR",
        "YUM|Yugoslavian New Dinar (1994\u20132002)|YUM",
        "ZAR|South African Rand|R",
        "ZMW|Zambian Kwacha|ZK",
        "ZWG|Zimbabwe Gold|ZiG",
        "ZWL|Zimbabwean Dollar|ZWL",
        "ZWN|ZWN|ZWN",
        "ZWR|Zimbabwean Dollar (2008)|ZWR",
    };
    private static final HashMap<String,String[]> BY_CODE = new HashMap<String,String[]>();
    private static final HashMap<String,Double> PER_USD = new HashMap<String,Double>();
    static {
        for (String row : DATA) { String[] p = row.split("\\|", -1); BY_CODE.put(p[0], p); }
        PER_USD.put("AED", 3.67);
        PER_USD.put("AFN", 71.0);
        PER_USD.put("ARS", 900.0);
        PER_USD.put("AUD", 1.52);
        PER_USD.put("BDT", 122.0);
        PER_USD.put("BHD", 0.376);
        PER_USD.put("BRL", 5.1);
        PER_USD.put("CAD", 1.36);
        PER_USD.put("CHF", 0.88);
        PER_USD.put("CLP", 930.0);
        PER_USD.put("CNY", 7.2);
        PER_USD.put("COP", 4100.0);
        PER_USD.put("DKK", 6.9);
        PER_USD.put("DZD", 134.0);
        PER_USD.put("EGP", 48.0);
        PER_USD.put("ETB", 120.0);
        PER_USD.put("EUR", 0.92);
        PER_USD.put("GBP", 0.79);
        PER_USD.put("GHS", 15.0);
        PER_USD.put("HKD", 7.8);
        PER_USD.put("IDR", 16000.0);
        PER_USD.put("ILS", 3.7);
        PER_USD.put("INR", 88.0);
        PER_USD.put("IQD", 1310.0);
        PER_USD.put("IRR", 42000.0);
        PER_USD.put("JOD", 0.71);
        PER_USD.put("JPY", 155.0);
        PER_USD.put("KES", 129.0);
        PER_USD.put("KHR", 4100.0);
        PER_USD.put("KRW", 1380.0);
        PER_USD.put("KWD", 0.31);
        PER_USD.put("KZT", 460.0);
        PER_USD.put("LBP", 89500.0);
        PER_USD.put("LKR", 300.0);
        PER_USD.put("MAD", 10.0);
        PER_USD.put("MMK", 2100.0);
        PER_USD.put("MXN", 17.0);
        PER_USD.put("MYR", 4.7);
        PER_USD.put("NGN", 1550.0);
        PER_USD.put("NOK", 10.8);
        PER_USD.put("NPR", 133.0);
        PER_USD.put("NZD", 1.67);
        PER_USD.put("OMR", 0.385);
        PER_USD.put("PEN", 3.75);
        PER_USD.put("PHP", 58.0);
        PER_USD.put("PKR", 280.0);
        PER_USD.put("PLN", 4.0);
        PER_USD.put("QAR", 3.64);
        PER_USD.put("RUB", 92.0);
        PER_USD.put("SAR", 3.75);
        PER_USD.put("SEK", 10.5);
        PER_USD.put("SGD", 1.34);
        PER_USD.put("THB", 36.0);
        PER_USD.put("TND", 3.1);
        PER_USD.put("TRY", 34.0);
        PER_USD.put("TWD", 32.0);
        PER_USD.put("TZS", 2500.0);
        PER_USD.put("UAH", 41.0);
        PER_USD.put("UGX", 3700.0);
        PER_USD.put("USD", 1.0);
        PER_USD.put("UZS", 12700.0);
        PER_USD.put("VND", 25400.0);
        PER_USD.put("ZAR", 18.2);
    }

    public static boolean isValid(String code) {
        return code != null && BY_CODE.containsKey(code.trim().toUpperCase(Locale.US));
    }
    public static String normalize(String code, String fallback) {
        if (code == null) return fallback;
        String c = code.trim().toUpperCase(Locale.US);
        return BY_CODE.containsKey(c) ? c : fallback;
    }
    public static String name(String code) {
        String[] p = code == null ? null : BY_CODE.get(code.trim().toUpperCase(Locale.US));
        return p == null ? (code == null ? "" : code) : p[1];
    }
    /** Display symbol only; falls back to the code when no clear symbol exists. */
    public static String symbol(String code) {
        String[] p = code == null ? null : BY_CODE.get(code.trim().toUpperCase(Locale.US));
        if (p == null) return code == null ? "" : code.trim().toUpperCase(Locale.US);
        return p[2].length() > 0 ? p[2] : p[0];
    }
    public static List<String> allCodes() {
        ArrayList<String> out = new ArrayList<String>();
        for (String row : DATA) out.add(row.substring(0, 3));
        return out;
    }
    public static int count() { return DATA.length; }
    /** Search by code or name (case-insensitive); empty query returns all. */
    public static List<String> search(String query) {
        String q = query == null ? "" : query.trim().toLowerCase(Locale.US);
        ArrayList<String> out = new ArrayList<String>();
        for (String row : DATA) {
            String[] p = row.split("\\|", -1);
            if (q.length() == 0 || p[0].toLowerCase(Locale.US).contains(q)
                    || p[1].toLowerCase(Locale.US).contains(q)) out.add(p[0]);
        }
        return out;
    }
    public static boolean hasDefaultRate(String code) {
        return code != null && PER_USD.containsKey(code.trim().toUpperCase(Locale.US));
    }
    /** Default multiplier converting an amount in {@code from} into {@code to}
     *  (1 when either side has no known default; user can edit the rate). */
    public static double defaultRate(String from, String to) {
        if (from == null || to == null) return 1;
        String f = from.trim().toUpperCase(Locale.US), t = to.trim().toUpperCase(Locale.US);
        if (f.equals(t)) return 1;
        Double pf = PER_USD.get(f), pt = PER_USD.get(t);
        if (pf == null || pt == null || pf.doubleValue() <= 0) return 1;
        return pt.doubleValue() / pf.doubleValue();
    }
    /** "SAR · Saudi Riyal" label for pickers. */
    public static String label(String code) {
        String c = normalize(code, code == null ? "" : code);
        return c + " \u00b7 " + name(c);
    }
}
