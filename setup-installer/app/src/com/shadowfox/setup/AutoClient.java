package com.shadowfox.setup;
import java.net.*;
import java.io.*;
import java.util.*;
import org.json.*;
final class AutoClient {
    private JSONObject post(String route, JSONObject data) throws Exception {
        HttpURLConnection c=(HttpURLConnection)new URL("https://autosetup-production.up.railway.app/api/"+route).openConnection(Proxy.NO_PROXY);
        try {
            c.setConnectTimeout(4000); c.setReadTimeout(6000);
            c.setInstanceFollowRedirects(false); c.setUseCaches(false);
            c.setDoOutput(true); c.setRequestProperty("Content-Type","application/json");
            try(OutputStream o=c.getOutputStream()){o.write(data.toString().getBytes("UTF-8"));}
            int code=c.getResponseCode();
            if(code==409)throw new IOException("Device limit reached. Revoke a previous device before retrying.");
            if(code==403)throw new IOException("Check the sign-in details and account expiry.");
            if(code!=200)throw new IOException("Setup server unavailable.");
            try(InputStream in=c.getInputStream()){
                ByteArrayOutputStream buf=new ByteArrayOutputStream();
                byte[] chunk=new byte[1024]; int n;
                while((n=in.read(chunk))!=-1){
                    if(buf.size()+n>16384)throw new IOException();
                    buf.write(chunk,0,n);
                }
                return new JSONObject(buf.toString("UTF-8"));
            }
        } finally {c.disconnect();}
    }
    private volatile String token;
    JSONObject identity()throws Exception{return post("identity",new JSONObject().put("token",token));}
    String session(){return token;}
    void restore(String saved){token=saved;}
    JSONObject config(String role)throws Exception{
        String current=token;
        if(current==null)throw new SecurityException();
        return post("config",new JSONObject().put("token",current).put("app",role));
    }
    void login(String name,String password)throws Exception{
        token=post("enroll",new JSONObject().put("user",name).put("pw",password)).getString("token");
    }
    List<String> plan()throws Exception{
        JSONArray ids=post("plan",new JSONObject().put("token",token)).getJSONArray("apps");
        Set<String> allowed=new HashSet<>(Arrays.asList("player","movies","vpn","launcher"));
        List<String> out=new ArrayList<>();
        for(int i=0;i<ids.length();i++){
            String id=ids.getString(i);
            if(!allowed.remove(id))throw new SecurityException();
            out.add(id);
        }
        if(out.isEmpty())throw new SecurityException();
        return out;
    }
}
