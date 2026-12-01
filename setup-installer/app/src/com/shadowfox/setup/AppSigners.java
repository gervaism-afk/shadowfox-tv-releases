package com.shadowfox.setup;
import android.content.pm.*;
import android.os.Build;
import java.io.File;

/** Fire OS forks may expose SigningInfo but populate only legacy signatures. */
public final class AppSigners {
    private static android.content.pm.Signature[] modern(PackageInfo info){
        if(info==null || Build.VERSION.SDK_INT<28)return null;
        try{return info.signingInfo==null?null:info.signingInfo.getApkContentsSigners();}
        catch(LinkageError|RuntimeException unavailable){return null;}
    }
    private static byte[][] bytes(android.content.pm.Signature[] values){
        if(values==null)return null;
        byte[][] result=new byte[values.length][];
        for(int i=0;i<values.length;i++)result[i]=values[i]==null?null:values[i].toByteArray();
        return result;
    }
    private static boolean missing(PackageInfo info){
        if(info==null)return true;
        android.content.pm.Signature[] current=modern(info);
        return (current==null || current.length==0) && (info.signatures==null || info.signatures.length==0);
    }
    private static int flags(){return PackageManager.GET_SIGNATURES | (Build.VERSION.SDK_INT>=28?PackageManager.GET_SIGNING_CERTIFICATES:0);}
    public static PackageInfo installed(PackageManager pm,String name)throws PackageManager.NameNotFoundException {
        PackageInfo info=pm.getPackageInfo(name,flags());
        if(missing(info)){
            PackageInfo legacy=pm.getPackageInfo(name,PackageManager.GET_SIGNATURES);
            if(!missing(legacy))return legacy;
        }
        return info;
    }
    public static PackageInfo archive(PackageManager pm,File apk){
        PackageInfo info=pm.getPackageArchiveInfo(apk.getAbsolutePath(),flags());
        if(missing(info)){
            PackageInfo legacy=pm.getPackageArchiveInfo(apk.getAbsolutePath(),PackageManager.GET_SIGNATURES);
            if(!missing(legacy))return legacy;
        }
        return info;
    }
    public static String digest(PackageInfo info)throws Exception {
        if(info==null)throw new SecurityException("Cannot read APK signing information.");
        return SignerPolicy.digest(bytes(modern(info)),bytes(info.signatures));
    }
    private AppSigners(){}
}
