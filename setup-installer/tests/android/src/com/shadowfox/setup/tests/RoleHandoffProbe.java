package com.shadowfox.setup.tests;
import android.view.*;import android.app.*;import android.content.*;import android.os.*;import android.widget.*;import org.json.*;import java.lang.reflect.*;import java.util.*;
import com.shadowfox.setup.MainActivity;
public final class RoleHandoffProbe extends Instrumentation {
 MainActivity screen;Throwable error;int count;Bundle options;
 Object get(String name)throws Exception{Field f=MainActivity.class.getDeclaredField(name);f.setAccessible(true);return f.get(screen);}
 void check(boolean v,String why){if(!v)throw new AssertionError(why);count++;}
 public void onCreate(Bundle args){super.onCreate(args);options=args;start();}
 public void onStart(){Bundle result=new Bundle();try{
 final String role=options.getString("role","player");
 screen=(MainActivity)startActivitySync(new Intent().setClassName("com.shadowfox.setup","com.shadowfox.setup.MainActivity").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
 runOnMainSync(()->{try{
  Field signed=MainActivity.class.getDeclaredField("signedIn");signed.setAccessible(true);signed.set(screen,true);
  Class<?> batch=Class.forName("com.shadowfox.setup.AssignedBatch");Constructor<?> b=batch.getDeclaredConstructor(List.class);b.setAccessible(true);Object approved=b.newInstance(Arrays.asList(role,"movies"));
  Class<?> vault=Class.forName("com.shadowfox.setup.DeviceVault");Constructor<?> v=vault.getDeclaredConstructor(Context.class);v.setAccessible(true);Object saved=v.newInstance(screen);
  Method save=vault.getDeclaredMethod("save",String.class);save.setAccessible(true);save.invoke(saved,"fixture-device-token");
  Method approve=vault.getDeclaredMethod("approve",batch);approve.setAccessible(true);approve.invoke(saved,approved);
  Class<?> provider=Class.forName("com.shadowfox.setup.ProvisionProvider");Field client=provider.getDeclaredField("client");client.setAccessible(true);Object auto=client.get(null);Method restore=auto.getClass().getDeclaredMethod("restore",String.class);restore.setAccessible(true);restore.invoke(auto,"fixture-device-token");
  Method enable=provider.getDeclaredMethod("enable",batch);enable.setAccessible(true);enable.invoke(null,approved);
  Button refresh=(Button)((Map)get("clientLogins")).get(role);
  check(refresh!=null && refresh.isFocusable(),"Per-app refresh is focusable");refresh.requestFocus();check(refresh.hasFocus(),"Per-app refresh accepts remote focus");
 }catch(Throwable e){error=e;}});
 if(error!=null)throw new Exception(error);
 if(options.getString("expected","").equals("seed")){check(screen.getSharedPreferences("activation",0).edit().putBoolean("fixtureSeeded",true).commit(),"Synthetic approval persisted before instrumentation exits");result.putString("stream","PASS seeded approved synthetic "+role+" role\n");finish(Activity.RESULT_OK,result);return;}
 boolean windowReady=false;
 for(int n=0;n<40;n++){final boolean[] focused={false};runOnMainSync(()->focused[0]=screen.hasWindowFocus());if(focused[0]){windowReady=true;break;}Thread.sleep(250);}
 check(windowReady,"Setup window receives remote input before handoff");
 sendKeyDownUpSync(KeyEvent.KEYCODE_DPAD_CENTER);
 boolean matched=false;
 for(int n=0;n<120;n++){
  Thread.sleep(500);final boolean[] yes={false};runOnMainSync(()->{try{yes[0]=((TextView)get("status")).getText().toString().equals(options.getString("expected"));}catch(Exception e){error=e;}});
  if(yes[0]){matched=true;break;}
 }
 check(matched,"Handoff result matches expected status; actual="+((TextView)get("status")).getText());result.putString("stream","PASS "+count+" signed "+role+" remote and result assertions\n");finish(Activity.RESULT_OK,result);
 }catch(Throwable e){result.putString("stream","FAIL: "+e);finish(Activity.RESULT_CANCELED,result);}}
}
