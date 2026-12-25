package com.shadowfox.setup;

import org.json.*;
import java.net.URI;
import java.util.*;

public final class Catalog {
    public final long revision;
    public final String body;
    public final ArrayList<JSONObject> apps=new ArrayList<>();
    public Catalog(String json,int installerCode)throws Exception {
        body=json;
        JSONObject root=new JSONObject(json);
        if(root.getInt("schemaVersion")!=1 || root.getInt("minInstallerCode")>installerCode)throw new SecurityException("Catalogue requires a newer Setup version");
        revision=root.getLong("catalogueVersion");if(revision<1)throw new SecurityException("Invalid catalogue revision");
        JSONArray list=root.getJSONArray("apps");
        if(list.length()<1 || list.length()>60)throw new SecurityException("Invalid app count");
        HashSet<String> ids=new HashSet<>(),packages=new HashSet<>();
        for(int i=0;i<list.length();i++) {
            JSONObject a=list.getJSONObject(i);
            String id=a.getString("id"),pkg=a.getString("packageName");
            if(!id.matches("[a-z][a-z0-9_-]{0,39}") || !ids.add(id) || !packages.add(pkg) || !pkg.matches("[A-Za-z][A-Za-z0-9_]*(\\.[A-Za-z][A-Za-z0-9_]*)+") || "com.shadowfox.setup".equals(pkg))throw new SecurityException("Invalid or duplicate app identity");
            bounded(a.getString("name"),80);bounded(a.getString("version"),40);
            if(a.getLong("versionCode")<1 || a.getInt("minSdk")<21 || a.getInt("minSdk")>100)throw new SecurityException("Invalid app version");
            variant(a,"url","sha256","size");
            if(!a.getString("certificateSha256").matches("[a-f0-9]{64}"))throw new SecurityException("Invalid signer pin");
            if(a.has("fireTvUrl"))variant(a,"fireTvUrl","fireTvSha256","fireTvSize");
            switch(pkg) {
                case "com.shadowfoxtv": a.put("name","ShadowFox TV Player"); break;
                case "com.shadowfox.tvlauncher.review": a.put("name","ShadowFox TV Launcher"); break;
                case "ca.shadowfoxtv.movieseries": a.put("name","ShadowFox TV Movies & Series"); break;
                case "ca.shadowfoxtv.taskkiller": a.put("name","ShadowFox TV Cleaner"); break;
                case "app.vpnportal.client": a.put("name","ShadowFox TV VPN"); break;
                case "ca.shadowfoxtv.mail.next": a.put("name","ShadowFox TV Mail"); break;
            }
            apps.add(a);
        }
    }
    private static void bounded(String text,int max){if(text.trim().isEmpty() || text.length()>max || text.matches("(?s).*[\\p{Cntrl}].*"))throw new SecurityException("Invalid catalogue text");}
    private static void variant(JSONObject a,String url,String hash,String size)throws Exception {
        URI uri=new URI(a.getString(url));
        if(!"https".equals(uri.getScheme()) || uri.getHost()==null || uri.getUserInfo()!=null || uri.getFragment()!=null || a.getString(url).length()>2048)throw new SecurityException("Invalid download URL");
        if(!a.getString(hash).matches("[a-f0-9]{64}") || a.getLong(size)<1 || a.getLong(size)>1073741824L)throw new SecurityException("Invalid release integrity data");
    }
}
