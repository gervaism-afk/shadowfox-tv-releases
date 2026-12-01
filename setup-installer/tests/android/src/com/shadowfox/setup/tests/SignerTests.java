package com.shadowfox.setup.tests;
import android.app.*;
import android.os.Bundle;
import android.content.pm.*;
import com.shadowfox.setup.AppSigners;
import java.io.*;
import java.security.*;
import java.util.*;

public final class SignerTests extends Instrumentation {
    int count;
    void check(boolean value){if(!value)throw new AssertionError();count++;}
    public void onCreate(Bundle args){super.onCreate(args);start();}
    public void onStart(){
        Bundle result=new Bundle();File fixture=new File(getTargetContext().getFilesDir(),"signer-fixture.apk");
        try {
            String moviePin="c018a048630b67d1b82a80308bb5e5c725fbbd7487eca6c0c461464884984e90";
            try(InputStream in=getContext().getAssets().open("movies.apk");OutputStream out=new FileOutputStream(fixture)){byte[] b=new byte[65536];int n;while((n=in.read(b))!=-1)out.write(b,0,n);}
            PackageManager pm=getTargetContext().getPackageManager();
            PackageInfo archive=AppSigners.archive(pm,fixture);
            check(archive!=null);check("ca.shadowfoxtv.movieseries".equals(archive.packageName));
            check(moviePin.equals(AppSigners.digest(archive)));
            PackageInfo legacy=pm.getPackageArchiveInfo(fixture.getAbsolutePath(),PackageManager.GET_SIGNATURES);
            check(moviePin.equals(AppSigners.digest(legacy)));
            PackageInfo legacyOnly=new PackageInfo();legacyOnly.signatures=legacy.signatures;
            check(moviePin.equals(AppSigners.digest(legacyOnly)));
            if(android.os.Build.VERSION.SDK_INT>=28){legacyOnly.signingInfo=new SigningInfo();check(moviePin.equals(AppSigners.digest(legacyOnly)));}
            PackageInfo installed=AppSigners.installed(pm,"com.shadowfox.setup");
            check("8e07a86501b08c7539a575377162184cb54b63db38c108c2ab74943f4e624859".equals(AppSigners.digest(installed)));
            PackageInfo absent=new PackageInfo();try{AppSigners.digest(absent);throw new AssertionError("Accepted missing signer");}catch(SecurityException expected){count++;}
            result.putString("stream",count+" native Movies APK and signer fallback assertions passed\n");finish(Activity.RESULT_OK,result);
        }catch(Throwable e){result.putString("stream","FAIL: "+e.toString());finish(Activity.RESULT_CANCELED,result);}
        finally{fixture.delete();}
    }
}
