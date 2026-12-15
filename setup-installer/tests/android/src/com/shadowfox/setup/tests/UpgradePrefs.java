package com.shadowfox.setup.tests;
import android.app.*;import android.os.*;import android.content.*;
public final class UpgradePrefs extends Instrumentation {
 boolean seed;
 public void onCreate(Bundle args){super.onCreate(args);seed="seed".equals(args.getString("mode"));start();}
 public void onStart(){Bundle b=new Bundle();try{android.content.SharedPreferences p=getTargetContext().getSharedPreferences("setup",0);if(seed){if(!p.edit().putBoolean("fire",false).putString("upgrade-check","fresh-emulator-settings").commit())throw new AssertionError("Seed failed");}else{if(!"fresh-emulator-settings".equals(p.getString("upgrade-check",null))||p.getBoolean("fire",true))throw new AssertionError("Update lost settings");}b.putString("stream",seed?"Synthetic preferences seeded\n":"PASS: in-place upgrade preserved Setup preferences\n");finish(Activity.RESULT_OK,b);}catch(Throwable e){b.putString("stream","FAIL "+e);finish(Activity.RESULT_CANCELED,b);}}
}
