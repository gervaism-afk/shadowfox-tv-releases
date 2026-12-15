package com.shadowfox.setup.tests;
import android.app.*;
import android.content.*;
import android.os.*;
import android.widget.*;
import com.shadowfox.setup.*;
import org.json.*;
import java.lang.reflect.*;
import java.util.*;

public final class InstallFlowTests extends Instrumentation {
    MainActivity screen; int count;
    interface Work { void run() throws Exception; }
    Field field(String name)throws Exception {Field f=MainActivity.class.getDeclaredField(name);f.setAccessible(true);return f;}
    Object get(String name)throws Exception{return field(name).get(screen);}
    void set(String name,Object value)throws Exception{field(name).set(screen,value);}
    void call(String name,Class<?>[] types,Object...args)throws Exception{Method m=MainActivity.class.getDeclaredMethod(name,types);m.setAccessible(true);m.invoke(screen,args);}
    void main(Work work)throws Exception{final Throwable[] error={null};runOnMainSync(()->{try{work.run();}catch(Throwable e){error[0]=e;}});if(error[0]!=null)throw new Exception(error[0]);}
    void check(boolean value,String message){if(!value)throw new AssertionError(message);count++;}
    String status()throws Exception{return ((TextView)get("status")).getText().toString();}
    JSONObject entry(String id,String pkg,int minimum)throws Exception{return new JSONObject().put("id",id).put("name",id).put("packageName",pkg).put("version","1.2.4").put("versionCode",10).put("minSdk",minimum).put("certificateSha256","8e07a86501b08c7539a575377162184cb54b63db38c108c2ab74943f4e624859");}
    void fixture(JSONObject...entries)throws Exception {
        set("busy",false);set("waiting",false);set("permissionPending",false);set("externalPaused",false);set("all",false);set("assigned",null);set("index",0);
        List<JSONObject> apps=(List<JSONObject>)get("apps");apps.clear();Collections.addAll(apps,entries);call("drawCards",new Class<?>[]{});call("refresh",new Class<?>[]{});
    }
    void returnWithoutCallback()throws Exception {call("onPause",new Class<?>[]{});call("onResume",new Class<?>[]{});}
    public void onCreate(Bundle args){super.onCreate(args);start();}
    public void onStart(){Bundle result=new Bundle();try{
        screen=(MainActivity)startActivitySync(new Intent().setClassName("com.shadowfox.setup","com.shadowfox.setup.MainActivity").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
        main(()->{
            fixture(entry("unsupported","com.fixture.unsupported",9999),entry("ready","com.shadowfox.setup",24));
            check(!((Button)get("primary")).isEnabled(),"unsupported apps must not keep Install remaining enabled");
            call("continueBegin",new Class<?>[]{String.class,boolean.class},null,true);
            check(status().contains("Compatible apps are ready"),"manual batch must skip unsupported apps");
            check(!(Boolean)get("busy"),"completed compatible batch idle");
            fixture(entry("movies","com.fixture.unsupported",9999));
            Class<?> type=Class.forName("com.shadowfox.setup.AssignedBatch");Constructor<?> constructor=type.getDeclaredConstructor(List.class);constructor.setAccessible(true);set("assigned",constructor.newInstance(Arrays.asList("movies")));
            call("continueBegin",new Class<?>[]{String.class,boolean.class},null,true);
            check(status().contains("Nothing installed"),"unsupported assignment must reject before installation");
            check(get("assigned")==null && !(Boolean)get("busy"),"unsupported assignment must not approve");
            fixture(entry("ready","com.shadowfox.setup",24));set("busy",true);set("waiting",true);returnWithoutCallback();
        });
        Thread.sleep(800);waitForIdleSync();
        main(()->{
            check(!(Boolean)get("waiting") && !(Boolean)get("busy"),"missing installer callback must recover");
            check(status().startsWith("Installation verified"),"recovery must verify installed package");
            fixture(entry("missing","com.fixture.missing",24));set("busy",true);set("waiting",true);returnWithoutCallback();
        });
        Thread.sleep(800);waitForIdleSync();
        main(()->{
            check(!(Boolean)get("waiting") && status().contains("cancelled"),"cancelled installer must become retryable");
            fixture(entry("ready","com.shadowfox.setup",24));set("busy",true);set("waiting",true);call("onPause",new Class<?>[]{});
            call("onActivityResult",new Class<?>[]{int.class,int.class,Intent.class},42,Activity.RESULT_OK,null);call("onResume",new Class<?>[]{});
        });
        Thread.sleep(800);waitForIdleSync();
        main(()->{
            check(status().startsWith("Installation verified") && (Integer)get("index")==-1,"normal callback must not be processed twice");
            if(Build.VERSION.SDK_INT>=26 && !screen.getPackageManager().canRequestPackageInstalls()){
                fixture(entry("missing","com.fixture.missing",24));set("busy",true);set("permissionPending",true);returnWithoutCallback();
            }
        });
        Thread.sleep(800);waitForIdleSync();
        main(()->{
            check(!(Boolean)get("permissionPending"),"permission return must not stay busy without callback");
            screen.finish();
        });
        result.putString("stream",count+" installer recovery, compatibility, cancellation and assignment preflight assertions passed\n");finish(Activity.RESULT_OK,result);
    }catch(Throwable error){result.putString("stream","FAIL: "+error);finish(Activity.RESULT_CANCELED,result);}}
}
