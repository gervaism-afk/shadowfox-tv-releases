package com.shadowfox.setup.tests;
import android.app.*;import android.content.*;import android.os.*;import android.widget.*;import java.lang.reflect.*;import java.util.*;import org.json.*;
public final class CatalogueFlowTests extends Instrumentation {
 Activity host;Throwable failure;
 Object field(String n)throws Exception{Field f=host.getClass().getDeclaredField(n);f.setAccessible(true);return f.get(host);}
 void call(String n,Class<?>[] t,Object...v)throws Exception{Method m=host.getClass().getDeclaredMethod(n,t);m.setAccessible(true);m.invoke(host,v);}
 interface Work{void run()throws Exception;}
 void main(Work r)throws Exception{runOnMainSync(()->{try{r.run();}catch(Throwable e){failure=e;}});if(failure!=null)throw new Exception(failure);}
 public void onCreate(Bundle b){super.onCreate(b);start();}
 public void onStart(){Bundle result=new Bundle();try{
 host=startActivitySync(new Intent().setClassName("com.shadowfox.setup","com.shadowfox.setup.MainActivity").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK|Intent.FLAG_ACTIVITY_CLEAR_TASK));
 for(int i=0;i<300;i++){boolean[] v={true};main(()->v[0]=(Boolean)field("checkingCatalogue"));if(!v[0])break;Thread.sleep(100);}
 String saved=getTargetContext().getSharedPreferences("setup",0).getString("catalogueBody","{}");if(new JSONObject(saved).optLong("catalogueVersion")<31)throw new AssertionError("Current signed catalogue was not saved");
 final String[] selected={null};main(()->{ArrayList<JSONObject> apps=(ArrayList<JSONObject>)field("apps");for(int i=0;i<apps.size();i++)if("vpn".equals(apps.get(i).optString("id"))){selected[0]=apps.get(i).getString("packageName");call("begin",new Class<?>[]{int.class,boolean.class},i,false);break;}});
 if(selected[0]==null)throw new AssertionError("Test app missing");
 for(int i=0;i<300;i++){boolean[] v={true};main(()->v[0]=(Boolean)field("beginQueued"));if(!v[0])break;Thread.sleep(100);}
 main(()->{ArrayList<JSONObject> apps=(ArrayList<JSONObject>)field("apps");int selectedIndex=(Integer)field("index");if(!(Boolean)field("permissionPending")||!(Boolean)field("busy")||selectedIndex<0||!selected[0].equals(apps.get(selectedIndex).getString("packageName")))throw new AssertionError("Verified refresh did not preserve chosen package at permission gate");});
 try(java.io.InputStream in=new android.os.ParcelFileDescriptor.AutoCloseInputStream(getUiAutomation().executeShellCommand("input keyevent 4"))){in.readAllBytes();}
 Thread.sleep(1000);waitForIdleSync();main(()->{if((Boolean)field("busy")||(Boolean)field("permissionPending"))throw new AssertionError("Permission denial did not become retryable");host.finish();});
 result.putString("stream","PASS: live signed catalogue 31 fetched, pre-install refresh preserved chosen package, real denied permission return recovered without installing an app\n");finish(Activity.RESULT_OK,result);
 }catch(Throwable e){result.putString("stream","FAIL "+android.util.Log.getStackTraceString(e));finish(Activity.RESULT_CANCELED,result);}}
}
