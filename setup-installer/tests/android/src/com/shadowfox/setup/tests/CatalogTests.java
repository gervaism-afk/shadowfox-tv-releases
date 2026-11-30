package com.shadowfox.setup.tests;
import android.app.*;
import android.os.Bundle;
import com.shadowfox.setup.Catalog;
import com.shadowfox.setup.MainActivity;
import android.content.Intent;
import android.view.*;
import android.widget.TextView;
import org.json.*;
import java.io.*;
public final class CatalogTests extends Instrumentation {
    int count;
    interface Test {void run()throws Exception;}
    void reject(Test test)throws Exception{try{test.run();throw new AssertionError("Accepted invalid app list");}catch(SecurityException|JSONException expected){count++;}}
    void check(boolean b){if(!b)throw new AssertionError();count++;}
    boolean contains(View v,String text){if(v instanceof TextView && text.equals(((TextView)v).getText().toString()))return true;if(v instanceof ViewGroup){ViewGroup g=(ViewGroup)v;for(int i=0;i<g.getChildCount();i++)if(contains(g.getChildAt(i),text))return true;}return false;}
    public void onCreate(Bundle args){super.onCreate(args);start();}
    public void onStart(){
        Bundle result=new Bundle();
        try {
            ByteArrayOutputStream out=new ByteArrayOutputStream();
            try(InputStream in=getTargetContext().getAssets().open("apps.json")){byte[] b=new byte[4096];int n;while((n=in.read(b))!=-1)out.write(b,0,n);}
            String body=out.toString("UTF-8");Catalog catalog=new Catalog(body,3);
            check(catalog.apps.size()>=5);check(catalog.apps.get(4).getString("id").equals("vpn"));
            JSONObject extended=new JSONObject(body);JSONObject extra=new JSONObject(extended.getJSONArray("apps").getJSONObject(4).toString());
            extra.put("id","future");extra.put("name","Future app");extra.put("packageName","com.example.future");extended.getJSONArray("apps").put(extra);extended.put("catalogueVersion",2);
            check(new Catalog(extended.toString(),3).apps.size()==catalog.apps.size()+1);
            JSONObject schema=new JSONObject(body).put("schemaVersion",2);reject(()->new Catalog(schema.toString(),3));
            JSONObject newer=new JSONObject(body).put("minInstallerCode",4);reject(()->new Catalog(newer.toString(),3));
            JSONObject dup=new JSONObject(body);dup.getJSONArray("apps").put(dup.getJSONArray("apps").getJSONObject(0));reject(()->new Catalog(dup.toString(),3));
            JSONObject wrongHash=new JSONObject(body);wrongHash.getJSONArray("apps").getJSONObject(4).put("sha256","bad");reject(()->new Catalog(wrongHash.toString(),3));
            JSONObject http=new JSONObject(body);http.getJSONArray("apps").getJSONObject(4).put("url","http://example.com/app.apk");reject(()->new Catalog(http.toString(),3));
            JSONObject missing=new JSONObject(body);missing.getJSONArray("apps").getJSONObject(0).remove("fireTvSha256");reject(()->new Catalog(missing.toString(),3));
            JSONObject self=new JSONObject(body);self.getJSONArray("apps").getJSONObject(4).put("packageName","com.shadowfox.setup");reject(()->new Catalog(self.toString(),3));
            JSONObject empty=new JSONObject(body).put("apps",new JSONArray());reject(()->new Catalog(empty.toString(),3));
            JSONObject giant=new JSONObject(body);JSONArray many=new JSONArray();for(int i=0;i<61;i++)many.put(giant.getJSONArray("apps").getJSONObject(0));giant.put("apps",many);reject(()->new Catalog(giant.toString(),3));
            MainActivity screen=(MainActivity)startActivitySync(new Intent().setClassName("com.shadowfox.setup","com.shadowfox.setup.MainActivity").addFlags(Intent.FLAG_ACTIVITY_NEW_TASK));
            Catalog future=new Catalog(extended.toString(),3);
            java.lang.reflect.Method apply=MainActivity.class.getDeclaredMethod("applyCatalogue",Catalog.class);apply.setAccessible(true);
            runOnMainSync(()->{try{apply.invoke(screen,future);check(contains(screen.getWindow().getDecorView(),"Future app"));apply.invoke(screen,catalog);screen.finish();}catch(Exception e){throw new RuntimeException(e);}});
            result.putString("stream",count+" Android catalogue schema and future-app assertions passed\n");finish(Activity.RESULT_OK,result);
        }catch(Throwable e){result.putString("stream","FAIL: "+e.toString());finish(Activity.RESULT_CANCELED,result);}
    }
}
