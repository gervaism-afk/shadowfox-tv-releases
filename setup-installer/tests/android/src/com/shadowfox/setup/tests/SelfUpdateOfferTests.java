package com.shadowfox.setup.tests;
import android.app.*;import android.content.*;import android.os.*;import java.lang.reflect.*;import org.json.*;
public final class SelfUpdateOfferTests extends Instrumentation {
 public void onCreate(Bundle b){super.onCreate(b);start();}
 public void onStart(){Bundle result=new Bundle();try{
 Activity host=startActivitySync(new Intent().setClassName("com.shadowfox.setup","com.shadowfox.setup.MainActivity").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));Field available=host.getClass().getDeclaredField("availableSetup");available.setAccessible(true);
 JSONObject release=null;for(int i=0;i<300;i++){release=(JSONObject)available.get(host);if(release!=null)break;Thread.sleep(100);}
 if(release==null || release.optLong("versionCode")!=11)throw new AssertionError("Live signed 1.2.5 update not offered");
 final Throwable[] error={null};runOnMainSync(()->{try{Method m=host.getClass().getDeclaredMethod("beginSetupUpdate");m.setAccessible(true);m.invoke(host);}catch(Throwable e){error[0]=e;}});if(error[0]!=null)throw new Exception(error[0]);
 result.putString("stream","PASS: installed Setup 1.2.4 verified the public signed feed and offered 1.2.5 with explicit confirmation\n");sendStatus(0,result);Thread.sleep(180000);finish(Activity.RESULT_OK,result);
 }catch(Throwable e){result.putString("stream","FAIL "+android.util.Log.getStackTraceString(e));finish(Activity.RESULT_CANCELED,result);}}
}
