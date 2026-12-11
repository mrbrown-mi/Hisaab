package com.mohammad.hisaabtracker;
import android.content.ContentProvider;
import android.content.ContentValues;
import android.database.Cursor;
import android.database.MatrixCursor;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import android.provider.OpenableColumns;
import java.io.File;
import java.io.FileNotFoundException;
/** Serves files from cache/exports (CSV export and JSON backup) to the share sheet. */
public class CsvProvider extends ContentProvider {
    public boolean onCreate() { return true; }
    private File file(Uri uri) {
        String name = uri.getLastPathSegment();
        if (name == null || name.length() == 0) name = "hisaab-tracker.csv";
        // only a plain file name inside exports/ — never a path
        name = new File(name).getName();
        return new File(new File(getContext().getCacheDir(), "exports"), name);
    }
    public Cursor query(Uri uri, String[] projection, String selection, String[] selectionArgs, String sortOrder) {
        MatrixCursor c = new MatrixCursor(new String[]{OpenableColumns.DISPLAY_NAME, OpenableColumns.SIZE});
        File f = file(uri);
        c.addRow(new Object[]{f.getName(), f.exists() ? f.length() : 0L});
        return c;
    }
    public String getType(Uri uri) {
        String name = uri.getLastPathSegment();
        if (name != null && name.endsWith(".json")) return "application/json";
        return "text/csv";
    }
    public Uri insert(Uri uri, ContentValues values) { return null; }
    public int delete(Uri uri, String selection, String[] selectionArgs) { return 0; }
    public int update(Uri uri, ContentValues values, String selection, String[] selectionArgs) { return 0; }
    public ParcelFileDescriptor openFile(Uri uri, String mode) throws FileNotFoundException {
        return ParcelFileDescriptor.open(file(uri), ParcelFileDescriptor.MODE_READ_ONLY);
    }
}
