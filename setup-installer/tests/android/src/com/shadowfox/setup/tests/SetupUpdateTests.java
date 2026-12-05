package com.shadowfox.setup.tests;
import android.app.*;
import android.os.Bundle;
import com.shadowfox.setup.SetupUpdate;
import org.json.*;
public final class SetupUpdateTests extends Instrumentation {
    int count;
    interface Test { void run() throws Exception; }
    void check(boolean value){if(!value)throw new AssertionError();count++;}
    void reject(Test test)throws Exception{try{test.run();throw new AssertionError("Accepted invalid Setup update");}catch(SecurityException|JSONException expected){count++;}}
    public void onCreate(Bundle args){super.onCreate(args);start();}
    public void onStart(){
        Bundle result=new Bundle();
        try{
            String pin=new String(new char[64]).replace('\0','a');
            JSONObject release=new JSONObject().put("schemaVersion",1).put("packageName","com.shadowfox.setup")
                .put("version","1.2.0").put("versionCode",6).put("minSdk",24).put("certificateSha256",pin)
                .put("url","https://example.com/setup.apk").put("sha256",pin).put("size",123456);
            check(SetupUpdate.parse(release.toString(),pin).getString("name").equals("Platinum Setup"));
            check(SetupUpdate.newer(6,5));check(!SetupUpdate.newer(6,6));check(!SetupUpdate.newer(5,6));
            for(String field:new String[]{"schemaVersion","packageName","certificateSha256","url","sha256","size","versionCode","minSdk","version"}){
                JSONObject missing=new JSONObject(release.toString());missing.remove(field);reject(()->SetupUpdate.parse(missing.toString(),pin));
            }
            Object[][] bad={{"schemaVersion",2},{"packageName","com.other.app"},{"certificateSha256",new String(new char[64]).replace('\0','b')},
                {"url","http://example.com/setup.apk"},{"url","https://user:pass@example.com/setup.apk"},{"url","https://example.com/setup.apk#fragment"},
                {"sha256","bad"},{"size",0},{"size",134217729L},{"versionCode",0},{"minSdk",23},{"version",""},{"version","bad\nversion"}};
            for(Object[] mutation:bad){JSONObject invalid=new JSONObject(release.toString()).put((String)mutation[0],mutation[1]);reject(()->SetupUpdate.parse(invalid.toString(),pin));}
            result.putString("stream",count+" Setup update identity, signer, version, URL and size assertions passed\n");finish(Activity.RESULT_OK,result);
        }catch(Throwable e){result.putString("stream","FAIL: "+e);finish(Activity.RESULT_CANCELED,result);}
    }
}
