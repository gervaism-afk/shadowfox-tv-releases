package com.shadowfox.setup;
import android.content.*;
import android.content.pm.*;
import android.database.Cursor;
import android.net.Uri;
import android.os.*;
import org.json.*;
import java.io.*;
public final class ProvisionProvider extends ContentProvider {
    static final AutoClient client=new AutoClient();
    private static volatile AssignedBatch enabled;
    static void enable(AssignedBatch batch){enabled=batch;}
    public boolean onCreate(){
        DeviceVault vault=new DeviceVault(getContext());
        try{client.restore(vault.read());enabled=vault.approved();}
        catch(Exception unavailable){enabled=null;client.restore(null);}
        return true;
    }
    @Override public Bundle call(String method,String arg,Bundle extras){
        if(!"settings".equals(method)||enabled==null)throw new SecurityException();
        int uid=Binder.getCallingUid();
        PackageManager pm=getContext().getPackageManager();
        String[] names=pm.getPackagesForUid(uid);
        if(names==null||names.length!=1||!names[0].equals(getCallingPackage()))throw new SecurityException();
        String role=null;
        try(InputStream in=getContext().getAssets().open("apps.json")){
            ByteArrayOutputStream data=new ByteArrayOutputStream();
            byte[] buf=new byte[4096];int n;
            while((n=in.read(buf))!=-1)data.write(buf,0,n);
            JSONArray apps=new JSONObject(data.toString("UTF-8")).getJSONArray("apps");
            PackageInfo installed=AppSigners.installed(pm,names[0]);
            if(installed.applicationInfo.uid!=uid)throw new SecurityException();
            String signer=AppSigners.digest(installed);
            for(int i=0;i<apps.length();i++){
                JSONObject app=apps.getJSONObject(i);
                if(names[0].equals(app.getString("packageName"))&&signer.equals(app.getString("certificateSha256"))&&enabled.includes(app.getString("id")))role=app.getString("id");
            }
        }catch(Exception e){throw new SecurityException();}
        if(!"movies".equals(role) && !"player".equals(role) && !"vpn".equals(role))throw new SecurityException();
        long identity=Binder.clearCallingIdentity();
        try{
            Bundle result=new Bundle();
            result.putString("config",client.config(role).toString());
            return result;
        }catch(Exception denied){throw new SecurityException("Configuration unavailable");}
        finally{Binder.restoreCallingIdentity(identity);}
    }
    public Cursor query(Uri uri,String[] columns,String selection,String[] args,String order){throw new SecurityException();}
    public String getType(Uri uri){return null;}
    public Uri insert(Uri uri,ContentValues v){throw new SecurityException();}
    public int update(Uri uri,ContentValues v,String where,String[] args){throw new SecurityException();}
    public int delete(Uri uri,String where,String[] args){throw new SecurityException();}
}
