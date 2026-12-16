package com.shadowfox.setup.tests;
import android.view.*;import android.app.*;import android.content.*;import android.os.*;import android.widget.*;import org.json.*;import java.lang.reflect.*;import java.util.*;
import com.shadowfox.setup.MainActivity;
public final class ClientHandoffProbe extends Instrumentation {
 MainActivity screen;Throwable error;int count;Bundle options;
 Object get(String name)throws Exception{Field f=MainActivity.class.getDeclaredField(name);f.setAccessible(true);return f.get(screen);}
 void check(boolean ok,String why){if(!ok)throw new AssertionError(why);count++;}
 Button find(View view){if(view instanceof Button && ((Button)view).getText().toString().equals("Refresh client login"))return (Button)view;if(view instanceof ViewGroup){ViewGroup group=(ViewGroup)view;for(int i=0;i<group.getChildCount();i++){Button b=find(group.getChildAt(i));if(b!=null)return b;}}return null;}
 public void onCreate(Bundle args){super.onCreate(args);options=args;start();}
 public void onStart(){Bundle result=new Bundle();try{
 screen=(MainActivity)startActivitySync(new Intent().setClassName("com.shadowfox.setup","com.shadowfox.setup.MainActivity").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
 runOnMainSync(()->{try{
  Field signed=MainActivity.class.getDeclaredField("signedIn");signed.setAccessible(true);signed.set(screen,true);
  Class<?> batch=Class.forName("com.shadowfox.setup.AssignedBatch");Constructor<?> b=batch.getDeclaredConstructor(List.class);b.setAccessible(true);Object approved=b.newInstance(Arrays.asList("movies"));
  Class<?> vault=Class.forName("com.shadowfox.setup.DeviceVault");Constructor<?> v=vault.getDeclaredConstructor(Context.class);v.setAccessible(true);Object saved=v.newInstance(screen);Method approve=vault.getDeclaredMethod("approve",batch);approve.setAccessible(true);approve.invoke(saved,approved);
  if(options.containsKey("fixtureToken")){
   Class<?> provider=Class.forName("com.shadowfox.setup.ProvisionProvider");Field client=provider.getDeclaredField("client");client.setAccessible(true);Object auto=client.get(null);Method restore=auto.getClass().getDeclaredMethod("restore",String.class);restore.setAccessible(true);restore.invoke(auto,options.getString("fixtureToken"));
   Method enable=provider.getDeclaredMethod("enable",batch);enable.setAccessible(true);enable.invoke(null,approved);
  }
  List<JSONObject> apps=(List<JSONObject>)get("apps");JSONObject movie=null;for(JSONObject app:apps)if("movies".equals(app.optString("id")))movie=app;
  check(movie!=null,"Movies app is in the signed catalogue");
  Button refresh=find(screen.getWindow().getDecorView());check(refresh!=null && refresh.isFocusable(),"Refresh login is a remote-focusable button");refresh.requestFocus();check(refresh.hasFocus(),"Refresh login accepts remote focus");
 }catch(Throwable e){error=e;}});
 if(error!=null)throw new Exception(error);
 sendKeyDownUpSync(KeyEvent.KEYCODE_DPAD_CENTER);
 boolean cancelled=false;
 for(int n=0;n<120;n++){
  Thread.sleep(500);final boolean[] yes={false};runOnMainSync(()->{try{yes[0]=((TextView)get("status")).getText().toString().equals(options.getString("expected","Client login refresh cancelled."));}catch(Exception e){error=e;}});
  if(yes[0]){cancelled=true;break;}
 }
 check(cancelled,"Handoff returns the expected result to Setup");
 result.putString("stream",count+" signed app handoff/result assertions passed\n");finish(Activity.RESULT_OK,result);
 }catch(Throwable e){result.putString("stream","FAIL: "+e);finish(Activity.RESULT_CANCELED,result);}}
}
