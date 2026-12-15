package com.shadowfox.setup.tests;
import android.app.*;import android.content.*;import android.os.*;import android.widget.*;import java.lang.reflect.*;import java.util.*;import org.json.*;import com.shadowfox.setup.*;
public final class InstallBatchProbe extends Instrumentation {
 MainActivity host;
 Object field(String n)throws Exception{Field f=MainActivity.class.getDeclaredField(n);f.setAccessible(true);return f.get(host);}
 void call(String n,Class<?>[] t,Object...args)throws Exception{Method m=MainActivity.class.getDeclaredMethod(n,t);m.setAccessible(true);m.invoke(host,args);}
 void main(Runnable r)throws Exception{final Throwable[] failure={null};runOnMainSync(()->{try{r.run();}catch(Throwable e){failure[0]=e;}});if(failure[0]!=null)throw new Exception(failure[0]);}
 boolean ready(JSONObject a)throws Exception{try{android.content.pm.PackageInfo p=AppSigners.installed(getTargetContext().getPackageManager(),a.getString("packageName"));return p.getLongVersionCode()>=a.getLong("versionCode") && AppSigners.digest(p).equals(a.getString("certificateSha256"));}catch(android.content.pm.PackageManager.NameNotFoundException e){return false;}}
 public void onCreate(Bundle b){super.onCreate(b);start();}
 public void onStart(){Bundle result=new Bundle();try{
 host=(MainActivity)startActivitySync(new Intent().setClassName("com.shadowfox.setup","com.shadowfox.setup.MainActivity").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
 JSONArray signed=new JSONObject(new String(getTargetContext().getAssets().open("apps.json").readAllBytes(),"UTF-8")).getJSONArray("apps");List<JSONObject> chosen=new ArrayList<>();
 for(String id:new String[]{"movies","cleaner"})for(int i=0;i<signed.length();i++)if(id.equals(signed.getJSONObject(i).getString("id")))chosen.add(signed.getJSONObject(i));
 if(chosen.size()!=2)throw new AssertionError("Expected two approved test apps");
 main(()->{try{List<JSONObject> apps=(List<JSONObject>)field("apps");apps.clear();apps.addAll(chosen);call("drawCards",new Class<?>[]{});call("refresh",new Class<?>[]{});call("continueBegin",new Class<?>[]{String.class,boolean.class},null,true);}catch(Exception e){throw new RuntimeException(e);}});
 String last="";boolean finished=false;
 for(int i=0;i<960;i++){
  final String[] message={""};final boolean[] busy={true};main(()->{try{message[0]=((TextView)field("status")).getText().toString();busy[0]=(Boolean)field("busy");}catch(Exception e){throw new RuntimeException(e);}});
  if(!last.equals(message[0])){Bundle b=new Bundle();b.putString("stream",message[0]+"\n");sendStatus(0,b);last=message[0];}
  if(!busy[0]){finished=true;break;}Thread.sleep(250);
 }
 if(!finished)throw new AssertionError("Batch did not return to idle");
 result.putString("stream","BATCH RESULT: "+last+"\nMovies verified="+ready(chosen.get(0))+", Cleaner verified="+ready(chosen.get(1))+"\n");finish(Activity.RESULT_OK,result);
 }catch(Throwable e){result.putString("stream","FAIL "+android.util.Log.getStackTraceString(e));finish(Activity.RESULT_CANCELED,result);}}
}
