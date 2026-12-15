package com.shadowfox.setup.tests;
import android.app.*;import android.content.*;import android.os.*;import java.lang.reflect.*;import java.util.*;import org.json.*;
public final class OpenInstalledAppTests extends Instrumentation {
 public void onCreate(Bundle b){super.onCreate(b);start();}
 public void onStart(){Bundle result=new Bundle();try{
 Activity screen=startActivitySync(new Intent().setClassName("com.shadowfox.setup","com.shadowfox.setup.MainActivity").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
 Field f=screen.getClass().getDeclaredField("apps");f.setAccessible(true);List<JSONObject> apps=(List<JSONObject>)f.get(screen);JSONObject movie=null;for(JSONObject a:apps)if("movies".equals(a.optString("id")))movie=a;
 if(movie==null)throw new AssertionError("Movies missing");final JSONObject selected=movie;final Throwable[] failure={null};
 runOnMainSync(()->{try{Method m=screen.getClass().getDeclaredMethod("launch",JSONObject.class);m.setAccessible(true);m.invoke(screen,selected);}catch(Throwable e){failure[0]=e;}});if(failure[0]!=null)throw new Exception(failure[0]);
 boolean visible=false;for(int i=0;i<50;i++){android.view.accessibility.AccessibilityNodeInfo n=getUiAutomation().getRootInActiveWindow();if(n!=null && "ca.shadowfoxtv.movieseries".contentEquals(n.getPackageName())){visible=true;break;}Thread.sleep(100);}
 if(!visible)throw new AssertionError("Installed Movies app did not open");
 result.putString("stream","PASS: Finish setup opens the verified installed Movies app for its own first-run setup\n");finish(Activity.RESULT_OK,result);
 }catch(Throwable e){result.putString("stream","FAIL "+android.util.Log.getStackTraceString(e));finish(Activity.RESULT_CANCELED,result);}}
}
