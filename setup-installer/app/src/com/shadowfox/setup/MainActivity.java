package com.shadowfox.setup;

import android.app.*;
import android.content.*;
import android.content.pm.*;
import android.graphics.Color;
import android.graphics.Typeface;
import android.graphics.drawable.GradientDrawable;
import android.net.Uri;
import android.os.*;
import android.provider.Settings;
import android.view.*;
import android.widget.*;
import org.json.*;
import java.io.*;
import java.net.*;
import java.security.MessageDigest;
import java.security.PublicKey;
import java.security.cert.CertificateFactory;
import android.util.Base64;
import java.util.*;
import java.util.concurrent.*;

public final class MainActivity extends Activity {
    private static final int INSTALL=42, ALLOW=43, HANDOFF=44;
    private static final int INSTALLER_CODE=17;
    private static final String SETUP_VERSION="1.2.11";
    private static final String UPDATE_URL="https://raw.githubusercontent.com/gervaism-afk/shadowfox-tv-releases/setup-installer/setup-installer/setup-update.json";
    private static final String CATALOGUE_URL="https://raw.githubusercontent.com/gervaism-afk/shadowfox-tv-releases/setup-installer/setup-installer/catalogue.json";
    private static final Uri APK=Uri.parse("content://com.shadowfox.setup.apks/current.apk");
    private static final int WHITE=0xffedf4fb, MUTED=0xffaab9ca, CYAN=0xff58dcff;
    private final ExecutorService worker=Executors.newSingleThreadExecutor();
    private final ExecutorService catalogueWorker=Executors.newSingleThreadExecutor();
    private final Handler handler=new Handler(Looper.getMainLooper());
    private final ArrayList<JSONObject> apps=new ArrayList<>();
    private final ArrayList<TextView> states=new ArrayList<>();
    private final ArrayList<Button> appButtons=new ArrayList<>();
    private TextView status,device,catalogueStatus,setupStatus;
    private ProgressBar progress;
    private Button primary,cancel,mode,checkApps,checkSetup,updateSetup;
    private final Map<String,Button> clientLogins=new HashMap<>();
    private String handoffRole="movies";
    private JSONObject availableSetup;
    private boolean checkingSetup,updatingSetup;
    private boolean externalPaused;
    private final Runnable recoverExternalReturn=()->{
        if(this.destroyed || isFinishing())return;
        if(this.waiting)onActivityResult(INSTALL,RESULT_CANCELED,null);
        else if(this.permissionPending)onActivityResult(ALLOW,RESULT_CANCELED,null);
    };
    private LinearLayout content,actions,cards;
    private Catalog catalogue,deferredCatalogue;
    private String catalogueBody,catalogueMessage="Saved app list";
    private PublicKey catalogueKey;
    private boolean checkingCatalogue,beginQueued,pendingBeginSequence;
    private String pendingBeginPackage;
    private volatile boolean cancelled;
    private volatile HttpURLConnection activeConnection;
    private boolean busy, fire, tv, all, waiting, permissionPending, destroyed;
    private int index=-1;
    private File current;
    private android.content.SharedPreferences prefs;

    @Override public void onCreate(Bundle saved) {
        super.onCreate(saved);
        prefs=getSharedPreferences("setup",MODE_PRIVATE);
        autoClient.configure(this);
        try{autoClient.restore(new DeviceVault(this).read());signedIn=autoClient.session()!=null;}catch(Exception ignored){signedIn=false;}
        tv=getPackageManager().hasSystemFeature("android.software.leanback") || ((UiModeManager)getSystemService(UI_MODE_SERVICE)).getCurrentModeType()==4;
        fire=InstallPolicy.fireTv(Build.MANUFACTURER,Build.MODEL,getPackageManager().hasSystemFeature("amazon.hardware.fire_tv"));
        fire=prefs.getBoolean("fire",fire);
        if(tv) setRequestedOrientation(ActivityInfo.SCREEN_ORIENTATION_LANDSCAPE);
        getWindow().setStatusBarColor(0xff080e18);getWindow().setNavigationBarColor(0xff080e18);
        current=new File(getFilesDir(),"current.apk");
        try(InputStream in=getAssets().open("apps.json");InputStream key=getAssets().open("catalogue-key.der")) {
            catalogueKey=CertificateFactory.getInstance("X.509").generateCertificate(key).getPublicKey();
            catalogueBody=read(in);catalogue=new Catalog(catalogueBody,INSTALLER_CODE);
            String savedBody=prefs.getString("catalogueBody",null),savedSignature=prefs.getString("catalogueSignature",null);
            if(savedBody!=null && savedSignature!=null)try {
                CatalogSecurity.verify(savedBody.getBytes("UTF-8"),Base64.decode(savedSignature,Base64.DEFAULT),catalogueKey);
                Catalog savedCatalogue=new Catalog(savedBody,INSTALLER_CODE);
                CatalogSecurity.revision(savedCatalogue.revision,catalogue.revision,savedBody.equals(catalogueBody));
                catalogue=savedCatalogue;catalogueBody=savedBody;
            }catch(Exception ignored){}
            apps.addAll(catalogue.apps);
        } catch(Exception e) { new AlertDialog.Builder(this).setMessage("Setup catalogue is unavailable. Reinstall Setup.").setPositiveButton("Close",(d,w)->finish()).show();return; }
        draw();
        int pending=prefs.getInt("pending",-1);
        String pendingPackage=prefs.getString("pendingPackage",null);
        if(pendingPackage!=null){pending=-1;for(int i=0;i<apps.size();i++)if(pendingPackage.equals(apps.get(i).optString("packageName")))pending=i;}
        if(pending>=0 && pending<apps.size()) {
            index=pending; all=false; waiting=false;
            prefs.edit().remove("pending").remove("pendingPackage").apply();
            status.setText(ready(index)?"Installation verified. Select Install remaining to continue.":"Previous installation did not finish. Select the app to retry.");
            index=-1;
        }
        refresh();
        if(!primary.isEnabled() && !appButtons.isEmpty())appButtons.get(0).requestFocus();
        refreshCatalogue(false);
        long expectedSetup=prefs.getLong("setupExpectedCode",0);
        if(expectedSetup>0){
            prefs.edit().remove("setupExpectedCode").apply();
            try{status.setText(code(AppSigners.installed(getPackageManager(),getPackageName()))>=expectedSetup
                    ?"ShadowFox TV Setup updated successfully.":"Setup update did not finish. Check for Setup updates to retry.");}catch(Exception ignored){}
        }
        refreshSetup(false);
        if(isStick() && getIntent().getBooleanExtra("fireHomeGuide",false) && homeReady())
            fireHome.post(()->{if(!isFinishing() && !destroyed)showFireHome();});
    }
    private int dp(float n){return (int)(getResources().getDisplayMetrics().density*n+.5f);}
    private GradientDrawable panel(int a,int b,int border){GradientDrawable d=new GradientDrawable(GradientDrawable.Orientation.TL_BR,new int[]{a,b});d.setCornerRadius(dp(15));d.setStroke(dp(1),border);return d;}
    private TextView text(String s,int size,int color){TextView t=new TextView(this);t.setText(s);t.setTextColor(color);t.setTextSize(size);t.setFontFeatureSettings("kern");return t;}
    private GradientDrawable control(boolean focus){
        GradientDrawable d=new GradientDrawable();d.setColor(focus?0xffd7b47b:0xff17202c);
        d.setCornerRadius(dp(6));return d;
    }
    private Button button(String s,Runnable action) {
        Button b=new Button(this);b.setText(s);b.setAllCaps(false);b.setTextColor(WHITE);
        b.setTextSize(14);b.setTypeface(Typeface.create("sans-serif-medium",Typeface.NORMAL));
        b.setPadding(dp(14),dp(6),dp(14),dp(6));b.setMinHeight(dp(44));b.setMinimumWidth(0);
        b.setElevation(0);b.setStateListAnimator(null);b.setBackground(control(false));
        b.setOnFocusChangeListener((v,focus)->{
            b.setTextColor(focus?0xff11151b:WHITE);b.setBackground(control(focus));
        });
        b.setOnClickListener(v->action.run());return b;
    }
    private LinearLayout row(){LinearLayout r=new LinearLayout(this);r.setGravity(Gravity.CENTER_VERTICAL);r.setOrientation(LinearLayout.HORIZONTAL);return r;}
    private void space(LinearLayout parent,int h){View v=new View(this);parent.addView(v,new LinearLayout.LayoutParams(1,dp(h)));}
    private void draw() {
        ScrollView scroll=new ScrollView(this);scroll.setFillViewport(true);scroll.setBackgroundColor(0xff0e141d);
        content=new LinearLayout(this);content.setOrientation(LinearLayout.VERTICAL);content.setPadding(dp(tv?44:22),dp(tv?24:30),dp(tv?44:22),dp(28));scroll.addView(content);
        LinearLayout header=row();ImageView brand=new ImageView(this);brand.setImageResource(R.drawable.brand);brand.setContentDescription("ShadowFox");header.addView(brand,new LinearLayout.LayoutParams(dp(56),dp(56)));
        LinearLayout titles=new LinearLayout(this);titles.setOrientation(1);titles.setPadding(dp(16),0,0,0);header.addView(titles,new LinearLayout.LayoutParams(0,-2,1));

        TextView title=text("ShadowFox TV Setup",tv?27:26,WHITE);title.setTypeface(Typeface.DEFAULT,Typeface.BOLD);titles.addView(title);
        titles.addView(text("Your ShadowFox TV collection. One place.",14,MUTED));content.addView(header);space(content,16);
        Button automatic=button("Automatic setup",this::showAuto);content.addView(automatic,new LinearLayout.LayoutParams(dp(tv?250:240),dp(46)));space(content,12);device=text("",13,CYAN);content.addView(device);space(content,12);
        fireHome=button("Set up Home on Fire",this::showFireHome);
        content.addView(fireHome);
        content.addView(text("Manual setup",tv?20:21,WHITE));space(content,5);
        content.addView(text("Android confirms each install. Existing accounts and settings stay in place.",tv?14:13,MUTED));space(content,14);
        space(content,6);progress=new ProgressBar(this,null,android.R.attr.progressBarStyleHorizontal);progress.setProgressTintList(android.content.res.ColorStateList.valueOf(CYAN));content.addView(progress,new LinearLayout.LayoutParams(-1,dp(5)));progress.setVisibility(View.GONE);
        status=text("Choose Install remaining, or install one app at a time.",14,MUTED);status.setPadding(0,dp(8),0,dp(9));status.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);content.addView(status);
        actions=row();primary=button("Install remaining",()->begin(0,true));actions.addView(primary,new LinearLayout.LayoutParams(0,dp(48),1));
        cancel=button("Cancel download",()->{cancelled=true;HttpURLConnection c=activeConnection;if(c!=null)c.disconnect();});cancel.setVisibility(View.GONE);LinearLayout.LayoutParams cp=new LinearLayout.LayoutParams(0,dp(48),1);cp.leftMargin=dp(8);actions.addView(cancel,cp);content.addView(actions);space(content,16);
        cards=new LinearLayout(this);cards.setOrientation(1);content.addView(cards);drawCards();

        catalogueStatus=text(catalogueMessage,12,MUTED);content.addView(catalogueStatus);space(content,7);
        checkApps=button("Refresh app list",()->refreshCatalogue(true));content.addView(checkApps);space(content,16);
        content.addView(text("Setup updates",20,WHITE));space(content,5);
        content.addView(text("Keep ShadowFox TV Setup itself up to date. Your app list refreshes separately.",13,MUTED));space(content,7);
        setupStatus=text("ShadowFox TV Setup "+SETUP_VERSION,13,MUTED);setupStatus.setAccessibilityLiveRegion(View.ACCESSIBILITY_LIVE_REGION_POLITE);content.addView(setupStatus);space(content,7);
        checkSetup=button("Check for Setup updates",()->refreshSetup(true));content.addView(checkSetup);space(content,7);
        updateSetup=button("Update ShadowFox TV Setup",this::beginSetupUpdate);updateSetup.setVisibility(View.GONE);content.addView(updateSetup);space(content,16);
        TextView setup=text("Make it yours",20,WHITE);content.addView(setup);space(content,5);
        content.addView(text("Fresh installs use each app's built-in defaults. Open an app to finish setup or sign in. Saved settings are never reset.",13,MUTED));space(content,10);
        LinearLayout shortcuts=row();shortcuts.addView(button("Open collection",this::openCollection),new LinearLayout.LayoutParams(0,dp(48),1));
        Button home=button(fire?"Fire TV home options":"Choose home app",()->{
            if(fire)showFireHome();
            else openSettings(new Intent(Settings.ACTION_HOME_SETTINGS));
        });LinearLayout.LayoutParams hp=new LinearLayout.LayoutParams(0,dp(48),1);hp.leftMargin=dp(8);shortcuts.addView(home,hp);content.addView(shortcuts);space(content,8);
        mode=button("Device options",()->new AlertDialog.Builder(this).setTitle("Launcher edition").setSingleChoiceItems(new String[]{"Android / Google TV / phone / tablet","Amazon Fire TV"},fire?1:0,(d,w)->{fire=w==1;prefs.edit().putBoolean("fire",fire).apply();d.dismiss();refresh();}).setNegativeButton("Close",null).show());content.addView(mode);space(content,12);
        content.addView(text("SHADOWFOX TV SETUP  "+SETUP_VERSION+"   ·   Verified ShadowFox releases",11,MUTED));
        scroll.setOnApplyWindowInsetsListener((v,insets)->{
            int top=insets.getSystemWindowInsetTop(),bottom=insets.getSystemWindowInsetBottom();
            content.setPadding(dp(tv?44:22),dp(tv?24:30)+top,dp(tv?44:22),dp(28)+bottom);
            return insets;
        });
        setContentView(scroll);scroll.requestApplyInsets();automatic.requestFocus();
    }
    private void drawCards(){
        String focused=null;for(Button b:appButtons)if(b.hasFocus())focused=(String)b.getTag();
        for(Map.Entry<String,Button> entry:clientLogins.entrySet())if(entry.getValue().hasFocus())focused="client-login:"+entry.getKey();
        clientLogins.clear();cards.removeAllViews();states.clear();appButtons.clear();
        for(int i=0;i<apps.size();i++) {
            final int n=i;JSONObject a=apps.get(i);LinearLayout card=row();card.setPadding(dp(15),dp(8),dp(12),dp(8));card.setBackgroundColor(Color.TRANSPARENT);
            int iconId=getResources().getIdentifier("collection_"+a.optString("id").replace('-','_'),"drawable",getPackageName());
            if(iconId!=0){ImageView icon=new ImageView(this);icon.setImageResource(iconId);icon.setScaleType(ImageView.ScaleType.FIT_CENTER);icon.setTag("app-icon:"+a.optString("id"));icon.setContentDescription(a.optString("name"));LinearLayout.LayoutParams ip=new LinearLayout.LayoutParams(dp(46),dp(46));ip.rightMargin=dp(13);card.addView(icon,ip);}
            else {TextView number=text(String.format(Locale.ROOT,"%02d",i+1),22,CYAN);number.setTypeface(Typeface.DEFAULT,Typeface.BOLD);card.addView(number,new LinearLayout.LayoutParams(dp(44),-2));}
            LinearLayout labels=new LinearLayout(this);labels.setOrientation(1);TextView name=text(a.optString("name"),tv?17:16,WHITE);name.setTypeface(Typeface.DEFAULT,Typeface.BOLD);labels.addView(name);
            TextView detail=text("",12,MUTED);labels.addView(detail);states.add(detail);card.addView(labels,new LinearLayout.LayoutParams(0,-2,1));
            Button install=button("Install",()->begin(n,false));install.setTag(a.optString("packageName"));appButtons.add(install);card.addView(install,new LinearLayout.LayoutParams(dp(tv?96:84),dp(46)));
            if ("movies".equals(a.optString("id")) || "player".equals(a.optString("id")) || "vpn".equals(a.optString("id"))) {
                Button refreshLogin=button("Sync login",()->openClientHandoff(a));clientLogins.put(a.optString("id"),refreshLogin);
                refreshLogin.setContentDescription("Refresh "+a.optString("name")+" client login");
                LinearLayout.LayoutParams rp=new LinearLayout.LayoutParams(dp(tv?146:124),dp(46));
                rp.leftMargin=dp(8);card.addView(refreshLogin,rp);
            }
            cards.addView(card,new LinearLayout.LayoutParams(-1,-2));space(cards,7);
            if(a.optString("packageName").equals(focused))install.requestFocus();
            else if(("client-login:"+a.optString("id")).equals(focused))clientLogins.get(a.optString("id")).requestFocus();
        }
    }
    private void refreshCatalogue(boolean manual){
        if(busy || checkingCatalogue)return;
        checkingCatalogue=true;checkApps.setEnabled(false);catalogueStatus.setText("Checking app list…");
        catalogueWorker.execute(()->{
            try {
                String nonce="?t="+System.currentTimeMillis();
                byte[] body=smallDownload(CATALOGUE_URL+nonce,CatalogSecurity.MAX_BYTES);
                String signature=new String(smallDownload(CATALOGUE_URL.replace(".json",".sig")+nonce,2048),"UTF-8").trim();
                CatalogSecurity.verify(body,Base64.decode(signature,Base64.DEFAULT),catalogueKey);
                String json=new String(body,"UTF-8");Catalog next=new Catalog(json,INSTALLER_CODE);
                handler.post(()->{
                    if(destroyed)return;
                    checkingCatalogue=false;boolean verified=false;
                    try {
                        CatalogSecurity.revision(next.revision,catalogue.revision,json.equals(catalogueBody));
                        if(!prefs.edit().putString("catalogueBody",json).putString("catalogueSignature",signature).commit())throw new IOException("Cannot save app list");
                        if(busy){deferredCatalogue=next;catalogueMessage="Updated app list ready after installation";}
                        else applyCatalogue(next);
                        verified=true;
                    }catch(Exception e){catalogueMessage="Keeping saved app list · update could not be verified";}
                    catalogueStatus.setText(catalogueMessage);checkApps.setEnabled(!busy);finishPendingBegin(verified);
                });
            }catch(Exception e){handler.post(()->{if(!destroyed){checkingCatalogue=false;catalogueMessage="Using saved app list · refresh unavailable";catalogueStatus.setText(catalogueMessage);checkApps.setEnabled(!busy);finishPendingBegin(false);}});}
        });
    }
    private void applyCatalogue(Catalog next){
        boolean changed=!next.body.equals(catalogueBody);
        catalogue=next;catalogueBody=next.body;
        if(changed){apps.clear();apps.addAll(next.apps);drawCards();refresh();}
        catalogueMessage="App list up to date · "+apps.size()+" apps";
    }
    private static byte[] smallDownload(String url,int max)throws IOException {
        HttpURLConnection c=connect(url);
        try(InputStream in=c.getInputStream();ByteArrayOutputStream out=new ByteArrayOutputStream()){
            byte[] b=new byte[4096];int n;while((n=in.read(b))!=-1){if(out.size()+n>max)throw new IOException("Catalogue size exceeded");out.write(b,0,n);}return out.toByteArray();
        }finally{c.disconnect();}
    }
    private void refreshSetup(boolean manual){
        if(busy || checkingSetup)return;
        checkingSetup=true;checkSetup.setEnabled(false);setupStatus.setText("Checking for Setup updates…");
        catalogueWorker.execute(()->{
            try{
                String nonce="?t="+System.currentTimeMillis();
                byte[] body=smallDownload(UPDATE_URL+nonce,16384);
                String signature=new String(smallDownload(UPDATE_URL.replace(".json",".sig")+nonce,2048),"UTF-8").trim();
                CatalogSecurity.verify(body,Base64.decode(signature,Base64.DEFAULT),catalogueKey);
                PackageInfo self=AppSigners.installed(getPackageManager(),getPackageName());
                JSONObject release=SetupUpdate.parse(new String(body,"UTF-8"),signer(self));
                boolean newer=SetupUpdate.newer(release.getLong("versionCode"),code(self));
                handler.post(()->{
                    if(destroyed)return;
                    checkingSetup=false;availableSetup=newer?release:null;
                    boolean supported=Build.VERSION.SDK_INT>=release.optInt("minSdk");
                    setupStatus.setText(!newer?"ShadowFox TV Setup "+SETUP_VERSION+" is up to date."
                            :!supported?"A newer Setup version requires a newer Android version."
                            :"ShadowFox TV Setup "+release.optString("version")+" is available.");
                    updateSetup.setText("Update Setup to "+release.optString("version"));
                    updateSetup.setVisibility(newer && supported?View.VISIBLE:View.GONE);refresh();
                });
            }catch(Exception e){handler.post(()->{
                if(destroyed)return;
                checkingSetup=false;availableSetup=null;updateSetup.setVisibility(View.GONE);
                setupStatus.setText("ShadowFox TV Setup "+SETUP_VERSION+" · Update check unavailable. Try again later.");refresh();
            });}
        });
    }
    private void beginSetupUpdate(){
        if(busy || checkingSetup || availableSetup==null)return;
        new AlertDialog.Builder(this).setTitle("Update ShadowFox TV Setup?")
                .setMessage("Install version "+availableSetup.optString("version")+". Android will ask you to confirm the update. Your installed apps and saved setup options stay in place.")
                .setPositiveButton("Download update",(d,w)->{if(!busy && availableSetup!=null){updatingSetup=true;all=false;index=-1;cancelled=false;requestSetupUpdate();}})
                .setNegativeButton("Not now",null).show();
    }
    private void requestSetupUpdate(){
        if(availableSetup==null){finishWork("Check for Setup updates again.");return;}
        if(Build.VERSION.SDK_INT>=26 && !getPackageManager().canRequestPackageInstalls()){
            busy=true;permissionPending=true;refresh();status.setText("Allow ShadowFox TV Setup to install updates, then return here.");
            try{startActivityForResult(new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,Uri.parse("package:"+getPackageName())),ALLOW);}
            catch(Exception e){finishWork("Allow ShadowFox TV Setup under Install unknown apps, then retry the update.");}
            return;
        }
        download(availableSetup);
    }
    private String signer(PackageInfo p)throws Exception {
        return AppSigners.digest(p);
    }
    private long code(PackageInfo p){return Build.VERSION.SDK_INT>=28?p.getLongVersionCode():p.versionCode;}
    private PackageInfo installed(JSONObject a) {try{return AppSigners.installed(getPackageManager(),a.optString("packageName"));}catch(Exception e){return null;}}
    private boolean supported(int i){return InstallPolicy.supported(Build.VERSION.SDK_INT,apps.get(i).optInt("minSdk"));}
    private boolean ready(int i){try{JSONObject a=apps.get(i);PackageInfo p=installed(a);return p!=null && InstallPolicy.satisfied(code(p),a.optLong("versionCode"),a.optString("certificateSha256").equals(signer(p)));}catch(Exception e){return false;}}
    private static final String HOF="io.github.toolicious.homeonfire", FOX="com.shadowfox.tvlauncher.review";
    private Button fireHome;
    private boolean isStick(){
        return fire && (Build.MODEL.startsWith("AFT") || getPackageManager().hasSystemFeature("amazon.hardware.fire_tv"));
    }
    private boolean trustedApp(String name){
        for(int i=0;i<apps.size();i++)if(name.equals(apps.get(i).optString("packageName")))return ready(i);
        return false;
    }
    private boolean homeReady(){return trustedApp(HOF)&&trustedApp(FOX);}
    private boolean serviceOn(){
        try{
            String list=Settings.Secure.getString(getContentResolver(),Settings.Secure.ENABLED_ACCESSIBILITY_SERVICES);
            if(list!=null)for(String value:list.split(":")){
                ComponentName c=ComponentName.unflattenFromString(value);
                if(c!=null&&HOF.equals(c.getPackageName())&&(HOF+".HijackService").equals(c.getClassName()))return true;
            }
        }catch(Exception ignored){}
        return false;
    }
    private String stickAddress(){
        try{
            for(NetworkInterface n:Collections.list(NetworkInterface.getNetworkInterfaces())){
                if(!n.isUp()||n.isLoopback()||n.isPointToPoint())continue;
                for(InetAddress a:Collections.list(n.getInetAddresses()))
                    if(a instanceof Inet4Address&&a.isSiteLocalAddress())return a.getHostAddress();
            }
        }catch(Exception ignored){}
        return "See My Fire TV > About > Network";
    }
    private void showFireHome(){
        if(!isStick()||busy||beginQueued||destroyed)return;
        if(!homeReady()){
            String missing=trustedApp(FOX)?HOF:FOX;
            for(int i=0;i<apps.size();i++)if(missing.equals(apps.get(i).optString("packageName"))){
                final int at=i;
                new AlertDialog.Builder(this).setTitle("Set up Home on Fire")
                    .setMessage("Install or update ShadowFox Launcher and Home on Fire first. Confirm each Android installation.")
                    .setPositiveButton("Install "+apps.get(at).optString("name"),(d,w)->begin(at,false))
                    .setNegativeButton("Later",null).show();return;
            }
            status.setText("Refresh the app list to find Home on Fire.");return;
        }
        boolean active=serviceOn();
        String message="Fire TV address  "+stickAddress()+"\n\n"+
            (active?"Home on Fire is enabled. Check that ShadowFox TV Launcher is the target and Launch on boot is on.":
            "On your PC, open Fire TV Setup and enter this address. Enable ADB debugging and accept the prompt on this TV. Leave this screen open.")+
            "\n\nHome on Fire needs system permission to handle Home and startup. Turn off ADB debugging when finished.";
        new AlertDialog.Builder(this).setTitle("ShadowFox home setup").setMessage(message)
            .setPositiveButton("Open Home on Fire",(d,w)->{for(JSONObject a:apps)if(HOF.equals(a.optString("packageName")))launch(a);})
            .setNegativeButton("Close",null).show();
    }
    private void refresh(){
        device.setText((fire?"FIRE TV EDITION":tv?"ANDROID / GOOGLE TV":"PHONE / TABLET")+"   ·   "+Build.MODEL+"   ·   Android "+Build.VERSION.RELEASE);
        fireHome.setVisibility(isStick()?View.VISIBLE:View.GONE);
        fireHome.setEnabled(!busy&&!beginQueued);
        boolean locked=busy||beginQueued;int complete=0,eligible=0;
        for(int i=0;i<apps.size();i++) {
            JSONObject a=apps.get(i);boolean ok=ready(i);if(supported(i)){eligible++;if(ok)complete++;}
            PackageInfo p=installed(a);boolean supported=Build.VERSION.SDK_INT>=a.optInt("minSdk");
            states.get(i).setText(ok?"Ready · installed "+p.versionName:!supported?"Requires Android "+(a.optInt("minSdk")==25?"7.1":"7.0"):"v"+a.optString("version")+" · "+(p==null?"Not installed":"Update available"));
            appButtons.get(i).setText(ok?"Open":"Install");appButtons.get(i).setEnabled(!locked && supported);
        }
        primary.setText(complete==eligible?(eligible==apps.size()?"All apps ready":"Compatible apps ready"):"Install remaining ("+(eligible-complete)+")");primary.setEnabled(!locked && complete<eligible);mode.setEnabled(!locked);checkApps.setEnabled(!locked && !checkingCatalogue);
        checkSetup.setEnabled(!locked && !checkingSetup);updateSetup.setEnabled(!locked && !checkingSetup);
        for(Button b:clientLogins.values())b.setEnabled(!locked);
    }
    private final AutoClient autoClient=ProvisionProvider.client;
    private boolean signedIn;
    private AssignedBatch assigned;
    private void startAssigned(List<String> plan){
        if(busy||beginQueued||destroyed)return;
        assigned=new AssignedBatch(plan);
        queueBegin(null,true);
    }
    private void showAuto(){
        if(busy||beginQueued)return;
        LinearLayout fields=new LinearLayout(this);
        fields.setOrientation(1);
        fields.setPadding(dp(22),dp(8),dp(22),dp(8));
        EditText user=new EditText(this),pass=new EditText(this);
        user.setHint("Setup username");pass.setHint("Setup password");
        pass.setInputType(129);user.setInputType(1|android.text.InputType.TYPE_TEXT_FLAG_NO_SUGGESTIONS);
        user.setSaveEnabled(false);pass.setSaveEnabled(false);
        fields.addView(user);fields.addView(pass);if(signedIn){user.setVisibility(View.GONE);pass.setVisibility(View.GONE);}
        TextView msg=text("Sign in with your Setup account. Review assigned apps before installing. A new Movies & Series installation can sign in automatically.",15,MUTED);
        fields.addView(msg);
        AlertDialog dialog=new AlertDialog.Builder(this).setTitle("Automatic setup").setView(fields)
            .setNegativeButton("Close",null).setPositiveButton(signedIn?"Refresh plan":"Sign in",null)
            .setNeutralButton(signedIn?"Switch client profile":null,(d,which)->confirmClientSwitch()).create();
        dialog.getWindow().addFlags(WindowManager.LayoutParams.FLAG_SECURE);
        dialog.show();
        Button submit=dialog.getButton(-1);
        submit.setOnClickListener(v->{
            String name=user.getText().toString().trim(),secret=pass.getText().toString();
            if(!signedIn&&(name.isEmpty()||secret.isEmpty())){msg.setText("Enter both fields.");return;}
            pass.setText("");submit.setEnabled(false);dialog.setCancelable(false);dialog.getButton(-2).setEnabled(false);
            if(dialog.getButton(-3)!=null)dialog.getButton(-3).setEnabled(false);
            msg.setText("Checking your setup…");
            final Map<String,String> titles=new HashMap<>();
            for(JSONObject app:apps)titles.put(app.optString("id"),app.optString("name"));
            new Thread(()->{
                List<String> selection=null;
                String result;boolean logged=signedIn;
                try{
                    DeviceVault vault=new DeviceVault(getApplicationContext());
                    if(!logged){
                        ProvisionProvider.enable(null);autoClient.login(name,secret);
                        vault.save(autoClient.session());logged=true;
                    }
                    List<String> ids=autoClient.plan();
                    StringBuilder summary=new StringBuilder("Assigned apps");
                    for(String id:ids){
                        String title=titles.get(id);
                        if(title==null)throw new SecurityException();
                        summary.append("\n• ").append(title);
                    }
                    if(isStick() && ids.contains("launcher"))summary.append("\n• Home on Fire (Fire TV launcher support)");
                    result=summary.toString()+"\n\nAndroid will ask before installing. Movies & Series will try your assigned VOD login if no account is saved. Other apps may require manual sign-in."; selection=ids;
                }catch(Exception e){
                    result=e.getClass()==IOException.class&&e.getMessage()!=null?e.getMessage():"Could not load the app list. Check the internet connection and retry.";
                    if(result.startsWith("Check the sign-in")){logged=false;new DeviceVault(getApplicationContext()).clear();autoClient.restore(null);ProvisionProvider.enable(null);}
                }
                final List<String> plan=selection;final boolean ok=logged;final String message=result;
                runOnUiThread(()->{
                    if(destroyed||!dialog.isShowing())return;
                    signedIn=ok;
                    if(plan!=null){
                        dialog.dismiss();
                        new AlertDialog.Builder(this).setTitle("Review installation").setMessage(message)
                            .setPositiveButton("Install assigned apps",(d,w)->startAssigned(plan))
                            .setNegativeButton("Cancel",null).show();
                        return;
                    }
                    msg.setText(message);
                    user.setVisibility(ok?View.GONE:View.VISIBLE);pass.setVisibility(ok?View.GONE:View.VISIBLE);
                    submit.setText(ok?"Refresh plan":"Sign in");submit.setEnabled(true);
                    if(dialog.getButton(-3)!=null){dialog.getButton(-3).setEnabled(ok);dialog.getButton(-3).setVisibility(ok?View.VISIBLE:View.GONE);}
                    dialog.setCancelable(true);dialog.getButton(-2).setEnabled(true);dialog.getButton(-2).requestFocus();
                });
            }).start();
        });
    }
    private void confirmClientSwitch(){
        if(busy||beginQueued||destroyed||!signedIn)return;
        AlertDialog confirmation=new AlertDialog.Builder(this).setTitle("Switch client profile?")
            .setMessage("This signs out of ShadowFox TV Setup on this TV. It does not remove or replace logins in Movies & Series, ShadowFox TV Player or VPN. The previous profile may still list this TV until you revoke it in the portal.")
            .setNegativeButton("Keep current profile",null)
            .setPositiveButton("Switch Setup profile",(d,which)->{
                if(busy||beginQueued||destroyed||!signedIn)return;
                ProvisionProvider.enable(null);
                autoClient.restore(null);
                signedIn=false;
                if(!new DeviceVault(this).clear()){
                    status.setText("Could not remove the saved Setup sign-in. Restart Setup and retry.");
                    return;
                }
                showAuto();
            }).show();
        confirmation.getButton(AlertDialog.BUTTON_NEGATIVE).requestFocus();
    }
    private void begin(int start,boolean sequence){
        if(busy||beginQueued)return;
        if(!sequence && ready(start)){launch(apps.get(start));return;}
        queueBegin(sequence?null:apps.get(start).optString("packageName"),sequence);
    }
    private void queueBegin(String packageName,boolean sequence){
        if(busy||beginQueued)return;
        pendingBeginPackage=packageName;pendingBeginSequence=sequence;beginQueued=true;
        status.setText("Checking the latest verified app list before downloading…");refresh();refreshCatalogue(true);
    }
    private void finishPendingBegin(boolean verified){
        if(!beginQueued)return;
        String packageName=pendingBeginPackage;boolean sequence=pendingBeginSequence;
        beginQueued=false;pendingBeginPackage=null;refresh();
        if(assigned!=null&&!verified){
            assigned=null;status.setText("Could not verify the app list. Retry Automatic setup.");return;
        }
        if(verified){continueBegin(packageName,sequence);return;}
        new AlertDialog.Builder(this).setTitle("Couldn’t refresh app list")
            .setMessage("The latest app list could not be verified. Retry to check for current releases, or explicitly use your saved verified list, which may contain older versions.")
            .setPositiveButton("Retry",(d,w)->queueBegin(packageName,sequence))
            .setNeutralButton("Use saved list",(d,w)->continueBegin(packageName,sequence))
            .setNegativeButton("Cancel",(d,w)->{status.setText("Download cancelled. Your apps are unchanged.");primary.requestFocus();})
            .setOnCancelListener(d->{status.setText("Download cancelled. Your apps are unchanged.");primary.requestFocus();}).show();
    }
    private void continueBegin(String packageName,boolean sequence){
        if(destroyed||busy)return;
        index=0;if(!sequence){index=-1;for(int i=0;i<apps.size();i++)if(packageName.equals(apps.get(i).optString("packageName"))){index=i;break;}}
        if(index<0){status.setText("This app is no longer in the current app list. Choose another app.");primary.requestFocus();return;}
        if(assigned!=null){
            List<String> available=new ArrayList<>();
            for(JSONObject a:apps)available.add(a.optString("id"));
            if(!assigned.covered(available)){assigned=null;status.setText("An assigned app is unavailable. Nothing installed.");return;}
            for(JSONObject a:apps)if(assigned.includes(a.optString("id")) && !InstallPolicy.supported(Build.VERSION.SDK_INT,a.optInt("minSdk"))){assigned=null;status.setText("An assigned app requires a newer Android version. Nothing installed. Contact support or install compatible apps individually.");return;}
        }
        all=sequence;cancelled=false;next();
    }
    private boolean hasUnsupportedApps(){for(int n=0;n<apps.size();n++)if(!supported(n))return true;return false;}
    private void next(){
        if(destroyed)return;
        if(all)while(index<apps.size() && ((assigned==null&&!supported(index))||(assigned!=null&&!assigned.includes(apps.get(index).optString("id"))&&!(isStick()&&assigned.includes("launcher")&&HOF.equals(apps.get(index).optString("packageName"))))||ready(index)))index++;
        if(index>=apps.size()){
            final List<JSONObject> signins=new ArrayList<>();
            if(assigned!=null){
                for(JSONObject app:apps)if(assigned.includes(app.optString("id")) && Arrays.asList("movies","player","vpn").contains(app.optString("id")))signins.add(app);
                new DeviceVault(this).approve(assigned);
                ProvisionProvider.enable(assigned);
            }
            boolean offerHome=isStick()&&(assigned==null||assigned.includes("launcher"))&&homeReady()&&!serviceOn();
            finishWork(!signins.isEmpty()?"Assigned apps ready. Finish client sign-in, or use Refresh client login on each app card.":assigned!=null?"Assigned apps are ready.":(hasUnsupportedApps()?"Compatible apps are ready. Apps needing a newer Android version were skipped. Open your collection to finish setup.":"All apps are ready. Open your collection to finish setup."));
            if(!signins.isEmpty() && !isFinishing() && !destroyed){
                String[] names=new String[signins.size()];for(int n=0;n<names.length;n++)names[n]=signins.get(n).optString("name");
                new AlertDialog.Builder(this).setTitle("Finish client sign-in")
                    .setItems(names,(d,which)->openClientHandoff(signins.get(which)))
                    .setNegativeButton("Later",null).setOnDismissListener(d->{
                        if(offerHome && !destroyed && !isFinishing())fireHome.requestFocus();
                    }).show();
            }else if(offerHome)showFireHome();
            return;
        }
        JSONObject a=apps.get(index);
        if(Build.VERSION.SDK_INT<a.optInt("minSdk")){finishWork(a.optString("name")+" requires a newer Android version. Other supported apps can be installed individually.");return;}
        PackageInfo existing=installed(a);
        try{if(existing!=null && !a.optString("certificateSha256").equals(signer(existing)))throw new SecurityException("A different signed edition is installed. Keep it, or contact ShadowFox support; Setup will not replace or remove it.");}
        catch(Exception e){finishWork(a.optString("name")+": "+e.getMessage());return;}
        if(Build.VERSION.SDK_INT>=26 && !getPackageManager().canRequestPackageInstalls()){
            busy=true;permissionPending=true;refresh();
            status.setText("Allow ShadowFox TV Setup to install apps, then return here.");
            try{startActivityForResult(new Intent(Settings.ACTION_MANAGE_UNKNOWN_APP_SOURCES,Uri.parse("package:"+getPackageName())),ALLOW);}catch(Exception e){permissionPending=false;finishWork("Open Settings > Install unknown apps and allow ShadowFox TV Setup, then retry.");}
            return;
        }
        download(a);
    }
    private void download(JSONObject a){
        busy=true;cancelled=false;refresh();cancel.setVisibility(View.VISIBLE);progress.setVisibility(View.VISIBLE);progress.setProgress(0);
        status.setText("Downloading "+a.optString("name")+"…");
        final boolean fireEdition=fire && a.has("fireTvUrl");
        final String url=a.optString(fireEdition?"fireTvUrl":"url"),expected=a.optString(fireEdition?"fireTvSha256":"sha256");
        final long size=a.optLong(fireEdition?"fireTvSize":"size");
        worker.execute(()->{
            File partial=new File(getFilesDir(),"download.apk");
            try{
                if(current.exists())current.delete();
                if(getFilesDir().getUsableSpace()<size+32L*1024*1024)throw new IOException("Not enough free space. Free some storage and retry.");
                MessageDigest digest=MessageDigest.getInstance("SHA-256");long total=0;
                HttpURLConnection connection=connect(url);activeConnection=connection;
                try(InputStream in=connection.getInputStream();OutputStream out=new FileOutputStream(partial)){
                    byte[] buffer=new byte[65536];int count,last=-1;
                    while((count=in.read(buffer))!=-1){
                        if(cancelled || Thread.currentThread().isInterrupted())throw new InterruptedIOException("Download cancelled.");
                        total+=count;if(total>size)throw new SecurityException("Download is larger than the verified release.");
                        digest.update(buffer,0,count);out.write(buffer,0,count);
                        int percent=(int)(total*100/size);
                        if(percent!=last){last=percent;final int value=percent;handler.post(()->{if(!destroyed){progress.setProgress(value);status.setText("Downloading "+a.optString("name")+" · "+value+"%");}});}
                    }
                }finally{connection.disconnect();activeConnection=null;}
                if(cancelled)throw new InterruptedIOException("Download cancelled.");
                if(total!=size || !hex(digest.digest()).equals(expected))throw new SecurityException("Download verification failed. Retry on a reliable connection.");
                PackageInfo archive=AppSigners.archive(getPackageManager(),partial);
                if(archive==null)throw new SecurityException("Downloaded APK cannot be read.");
                InstallPolicy.verify(a.optString("packageName"),archive.packageName,a.optLong("versionCode"),code(archive),a.optString("certificateSha256"),signer(archive));
                if(!partial.renameTo(current))throw new IOException("Could not prepare installation.");
                handler.post(()->{if(!destroyed){if(cancelled)finishWork("Download cancelled. Retry the same setup option.");else install(a);}});
            }catch(Exception e){partial.delete();handler.post(()->{if(!destroyed)finishWork(cancelled?"Download cancelled. Select Install remaining to retry.":"Could not install "+a.optString("name")+". "+safeMessage(e));});}
        });
    }
    static HttpURLConnection connect(String address)throws IOException {
        URL url=new URL(address);
        for(int redirects=0;redirects<8;redirects++){
            if(!"https".equals(url.getProtocol()))throw new IOException("Secure download required.");
            HttpURLConnection c=(HttpURLConnection)url.openConnection();c.setConnectTimeout(20000);c.setReadTimeout(30000);c.setInstanceFollowRedirects(false);c.setRequestProperty("User-Agent","ShadowFox-Platinum-Setup/"+SETUP_VERSION);
            int status=c.getResponseCode();
            if(status>=300 && status<400){String location=c.getHeaderField("Location");c.disconnect();if(location==null)throw new IOException("Invalid download redirect.");url=new URL(url,location);continue;}
            if(status!=200){c.disconnect();throw new IOException("Server returned HTTP "+status+". Please retry later.");}
            return c;
        }throw new IOException("Too many download redirects.");
    }
    private void install(JSONObject a){
        cancel.setVisibility(View.GONE);progress.setVisibility(View.GONE);status.setText("Confirm installation of "+a.optString("name")+", then choose Done to continue.");
        if(updatingSetup)prefs.edit().putLong("setupExpectedCode",a.optLong("versionCode")).commit();
        else prefs.edit().putString("pendingPackage",a.optString("packageName")).remove("pending").commit();waiting=true;
        Intent intent=new Intent(Intent.ACTION_INSTALL_PACKAGE).setDataAndType(APK,"application/vnd.android.package-archive").addFlags(Intent.FLAG_GRANT_READ_URI_PERMISSION).putExtra(Intent.EXTRA_RETURN_RESULT,true);
        intent.setClipData(ClipData.newRawUri("Verified ShadowFox APK",APK));
        try{startActivityForResult(intent,INSTALL);}catch(Exception e){waiting=false;prefs.edit().remove("pendingPackage").remove("setupExpectedCode").apply();finishWork("The Android package installer could not open. Check device installation restrictions and retry.");}
    }
    @Override protected void onActivityResult(int request,int result,Intent data){
        super.onActivityResult(request,result,data);
        if(request==HANDOFF){
            if("vpn".equals(handoffRole)){
                status.setText(result==3?"Client VPN login submitted. Check the sign-in result in ShadowFox TV VPN.":result==4?"VPN kept its current session or login form. Open VPN to check it.":result==2?"VPN login handoff unavailable. Your current VPN session is unchanged.":"VPN login handoff cancelled.");
                return;
            }
            status.setText(result==RESULT_OK?("movies".equals(handoffRole)?"Client login refreshed and VOD library reloaded.":"Player client login saved. Open Player to watch live TV.")
                :result==RESULT_FIRST_USER?"Client login saved, but the VOD library refresh failed."
                :result==RESULT_FIRST_USER+1?("movies".equals(handoffRole)?"Could not verify the assigned VOD login. The saved login was not changed.":"Player client login could not be applied. Open Player to check the saved accounts, then retry.")
                :"Client login refresh cancelled.");
            return;
        }
        if(request==ALLOW && permissionPending){permissionPending=false;busy=false;if(Build.VERSION.SDK_INT<26 || getPackageManager().canRequestPackageInstalls()){if(updatingSetup)requestSetupUpdate();else next();}else finishWork("Installation permission was not enabled. Retry when ready.");}
        if(request==INSTALL && waiting){waiting=false;prefs.edit().remove("pendingPackage").apply();
            revokeUriPermission(APK,Intent.FLAG_GRANT_READ_URI_PERMISSION);current.delete();
            if(updatingSetup){prefs.edit().remove("setupExpectedCode").apply();finishWork("If the Setup update was cancelled, select Update Setup to retry.");return;}
            if(ready(index)){if(all){index++;next();}else {
                String pkg=apps.get(index).optString("packageName");
                finishWork("Installation verified. "+apps.get(index).optString("name")+" is ready.");
                if(isStick()&&(HOF.equals(pkg)||FOX.equals(pkg))&&!serviceOn())showFireHome();
            }}
            else finishWork("Installation was cancelled or did not finish. Your existing apps are unchanged. Select Install remaining to retry.");
        }
    }
    private String safeMessage(Exception e){String m=e.getMessage();return m==null?"Check your connection and retry.":m.replaceAll("https?://\\S+","download server");}
    private void finishWork(String message){assigned=null;boolean wasSetup=updatingSetup;busy=false;waiting=false;permissionPending=false;all=false;updatingSetup=false;index=-1;progress.setVisibility(View.GONE);cancel.setVisibility(View.GONE);status.setText(message);if(deferredCatalogue!=null){applyCatalogue(deferredCatalogue);deferredCatalogue=null;catalogueStatus.setText(catalogueMessage);}refresh();if(wasSetup && updateSetup.getVisibility()==View.VISIBLE)updateSetup.requestFocus();else primary.requestFocus();}
    private void openClientHandoff(JSONObject app) {
        if (busy || beginQueued || destroyed) return;
        AssignedBatch approved = new DeviceVault(this).approved();
        if (!signedIn || approved == null || !approved.includes(app.optString("id"))) {
            status.setText("Approve "+app.optString("name")+" under Automatic setup first.");
            showAuto();
            return;
        }
        final String packageName = app.optString("packageName");
        try {
            PackageInfo local = installed(app);
            if (local == null || !app.optString("certificateSha256").equals(signer(local))) {
                status.setText("Install the verified "+app.optString("name")+" app before refreshing its login.");
                return;
            }
            Intent request = new Intent().setClassName(packageName,
                "player".equals(app.optString("id"))?"com.shadowfoxtv.ClientHandoffActivity":"vpn".equals(app.optString("id"))?"app.vpnportal.client.ClientHandoffActivity":"nl.vanvrouwerff.iptv.ui.settings.ClientHandoffActivity");
            handoffRole=app.optString("id");
            startActivityForResult(request,HANDOFF);
        } catch(Exception e) {
            status.setText("Update "+app.optString("name")+" before refreshing its client login.");
        }
    }
    private void launch(JSONObject a){Intent i=getPackageManager().getLeanbackLaunchIntentForPackage(a.optString("packageName"));if(i==null)i=getPackageManager().getLaunchIntentForPackage(a.optString("packageName"));if(i==null){status.setText("Install "+a.optString("name")+" first.");return;}try{startActivity(i);}catch(Exception e){status.setText("Could not open this app. Try opening it from your device's Apps screen.");}}
    private void openCollection(){String[] names=new String[apps.size()];for(int i=0;i<names.length;i++)names[i]=apps.get(i).optString("name");new AlertDialog.Builder(this).setTitle("Finish app setup").setItems(names,(d,w)->launch(apps.get(w))).setNegativeButton("Close",null).show();}
    private void openSettings(Intent i){try{startActivity(i);}catch(Exception e){try{startActivity(new Intent(Settings.ACTION_SETTINGS));}catch(Exception ignored){status.setText("Open device Settings to choose your home app.");}}}
    @Override protected void onPause(){
        if(waiting || permissionPending)externalPaused=true;
        super.onPause();
    }
    private void showActivation(){
        if(!signedIn)return;
        new Thread(()->{
            try{
                JSONObject who=autoClient.identity();
                String label="Account: "+who.getString("user")+"  |  Activation: "+who.getString("id");
                runOnUiThread(()->{if(!destroyed){device.setText(label);device.setContentDescription(label);}});
            }catch(Exception ignored){}
        }).start();
    }
    @Override protected void onResume(){
        super.onResume();showActivation();
        if(primary!=null && !busy)refresh();
        if(externalPaused){
            externalPaused=false;
            handler.removeCallbacks(recoverExternalReturn);
            if(waiting || permissionPending)handler.postDelayed(recoverExternalReturn,500);
        }
    }
    @Override public void onBackPressed(){if(beginQueued){assigned=null;beginQueued=false;pendingBeginPackage=null;status.setText("Download cancelled. Your apps are unchanged.");refresh();return;}if(busy && !waiting && !permissionPending){new AlertDialog.Builder(this).setTitle("Cancel download?").setMessage("You can return and retry at any time.").setPositiveButton("Cancel download",(d,w)->{cancelled=true;HttpURLConnection c=activeConnection;if(c!=null)c.disconnect();}).setNegativeButton("Keep downloading",null).show();}else if(!busy)super.onBackPressed();}
    @Override protected void onDestroy(){destroyed=true;cancelled=true;handler.removeCallbacks(recoverExternalReturn);HttpURLConnection c=activeConnection;if(c!=null)c.disconnect();worker.shutdownNow();catalogueWorker.shutdownNow();super.onDestroy();}
    private static String read(InputStream in)throws IOException{ByteArrayOutputStream out=new ByteArrayOutputStream();byte[] b=new byte[4096];int n;while((n=in.read(b))!=-1)out.write(b,0,n);return out.toString("UTF-8");}
    private static String hex(byte[] bytes){StringBuilder b=new StringBuilder();for(byte v:bytes)b.append(String.format(Locale.ROOT,"%02x",v&255));return b.toString();}
}
