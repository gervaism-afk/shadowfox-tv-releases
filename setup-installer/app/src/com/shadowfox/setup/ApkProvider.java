package com.shadowfox.setup;

import android.content.*;
import android.database.*;
import android.net.Uri;
import android.os.ParcelFileDescriptor;
import android.provider.OpenableColumns;
import java.io.*;

/** Exposes only the single validated current APK, with temporary read grants. */
public final class ApkProvider extends ContentProvider {
    public boolean onCreate() { return true; }
    private File file(Uri uri) throws FileNotFoundException {
        if (!"com.shadowfox.setup.apks".equals(uri.getAuthority()) || !"/current.apk".equals(uri.getPath()) || uri.getQuery()!=null)
            throw new FileNotFoundException();
        File f = new File(getContext().getFilesDir(), "current.apk");
        if (!f.isFile()) throw new FileNotFoundException();
        return f;
    }
    public ParcelFileDescriptor openFile(Uri uri,String mode) throws FileNotFoundException {
        if (!"r".equals(mode)) throw new FileNotFoundException("Read only");
        return ParcelFileDescriptor.open(file(uri),ParcelFileDescriptor.MODE_READ_ONLY);
    }
    public String getType(Uri uri) { return "application/vnd.android.package-archive"; }
    public Cursor query(Uri uri,String[] projection,String selection,String[] args,String sort) {
        try {
            File f=file(uri);
            String[] cols=projection==null?new String[]{OpenableColumns.DISPLAY_NAME,OpenableColumns.SIZE}:projection;
            MatrixCursor cursor=new MatrixCursor(cols); Object[] row=new Object[cols.length];
            for(int i=0;i<cols.length;i++) row[i]=OpenableColumns.DISPLAY_NAME.equals(cols[i])?"ShadowFox.apk":OpenableColumns.SIZE.equals(cols[i])?f.length():null;
            cursor.addRow(row); return cursor;
        } catch(IOException e) { return null; }
    }
    public Uri insert(Uri u,ContentValues v) { throw new UnsupportedOperationException(); }
    public int update(Uri u,ContentValues v,String s,String[] a) { throw new UnsupportedOperationException(); }
    public int delete(Uri u,String s,String[] a) { throw new UnsupportedOperationException(); }
}
