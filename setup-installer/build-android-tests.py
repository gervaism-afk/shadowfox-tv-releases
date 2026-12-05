from pathlib import Path
import os,subprocess,zipfile,shutil
ROOT=Path(__file__).resolve().parent
SDK=Path(os.environ.get('ANDROID_HOME',str(Path.home()/'AppData/Local/Android/Sdk')))
JAVA=Path(os.environ.get('JAVA_HOME','C:/Program Files/Android/Android Studio/jbr'))/'bin'
TOOLS=SDK/'build-tools/35.0.0';ANDROID=SDK/'platforms/android-35/android.jar'
BUILD=ROOT/'build/android-tests';BUILD.mkdir(parents=True,exist_ok=True)
def run(*args):subprocess.run([str(x) for x in args],check=True)
assets=BUILD/'assets';assets.mkdir(exist_ok=True)
shutil.copyfile(ROOT/'downloads/movies.apk',assets/'movies.apk')
run(TOOLS/'aapt2.exe','link','-o',BUILD/'unsigned.apk','--manifest',ROOT/'tests/android/AndroidManifest.xml','-I',ANDROID,'-A',assets)
classes=BUILD/'classes';classes.mkdir(exist_ok=True)
run(JAVA/'javac.exe','-encoding','UTF-8','-source','8','-target','8','-classpath',str(ANDROID)+os.pathsep+str(ROOT/'build/classes'),'-d',classes,*list((ROOT/'tests/android/src').rglob('*.java')))
run(JAVA/'java.exe','-cp',TOOLS/'lib/d8.jar','com.android.tools.r8.D8','--lib',ANDROID,'--min-api','24','--output',BUILD,*list(classes.rglob('*.class')))
with zipfile.ZipFile(BUILD/'unsigned.apk','a') as z:z.write(BUILD/'classes.dex','classes.dex')
run(TOOLS/'zipalign.exe','-f','4',BUILD/'unsigned.apk',BUILD/'aligned.apk')
sign=Path(os.environ.get('SETUP_SIGNING_DIR',str(ROOT/'signing')))
run(JAVA/'java.exe','-jar',TOOLS/'lib/apksigner.jar','sign','--ks',sign/'platinum-setup.p12','--ks-pass','file:'+str(sign/'password.txt'),'--out',BUILD/'tests.apk',BUILD/'aligned.apk')
