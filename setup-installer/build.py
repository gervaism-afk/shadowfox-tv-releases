"""Dependency-free Android SDK build. Keep signing/ private and backed up."""
from pathlib import Path
import os,subprocess,zipfile,hashlib,json,secrets,sys,xml.etree.ElementTree as ET
ROOT=Path(__file__).resolve().parent
APP=ROOT/'app';BUILD=ROOT/'build';BUILD.mkdir(exist_ok=True)
SDK=Path(os.environ.get('ANDROID_HOME',str(Path.home()/'AppData/Local/Android/Sdk')))
JAVA=Path(os.environ.get('JAVA_HOME','C:/Program Files/Android/Android Studio/jbr'))/'bin'
VERSION=os.environ.get('ANDROID_BUILD_TOOLS','35.0.0')
TOOLS=SDK/'build-tools'/VERSION;ANDROID=SDK/'platforms/android-35/android.jar'
EXE='.exe' if os.name=='nt' else ''
def run(*args):
    result=subprocess.run([str(a) for a in args],capture_output=True,text=True)
    if result.returncode:raise RuntimeError(result.stdout+'\n'+result.stderr)
    if result.stdout.strip(): print(result.stdout.strip())
def tool(name):return TOOLS/(name+EXE)
run(tool('aapt2'),'compile','--no-crunch','--dir',APP/'res','-o',BUILD/'resources.zip')
run(tool('aapt2'),'link','-o',BUILD/'unsigned.apk','--manifest',APP/'AndroidManifest.xml','-I',ANDROID,'--java',BUILD/'generated','-A',APP/'assets',BUILD/'resources.zip')
classes=BUILD/'classes';classes.mkdir(exist_ok=True)
run(JAVA/('javac'+EXE),'-encoding','UTF-8','-source','8','-target','8','-classpath',ANDROID,'-d',classes,*list((APP/'src').rglob('*.java')),*list((BUILD/'generated').rglob('*.java')))
run(JAVA/('java'+EXE),'-cp',TOOLS/'lib/d8.jar','com.android.tools.r8.D8','--lib',ANDROID,'--min-api','24','--output',BUILD,*list(classes.rglob('*.class')))
with zipfile.ZipFile(BUILD/'unsigned.apk','a') as z:z.write(BUILD/'classes.dex','classes.dex')
run(tool('zipalign'),'-f','4',BUILD/'unsigned.apk',BUILD/'aligned.apk')
if '--unsigned' in sys.argv: print('Unsigned CI build complete');sys.exit(0)
SIGN=Path(os.environ.get('SETUP_SIGNING_DIR',str(ROOT/'signing')));SIGN.mkdir(exist_ok=True)
key=SIGN/'platinum-setup.p12';password=SIGN/'password.txt'
if not key.exists():
    if password.exists():raise RuntimeError('Signing key is missing; restore it before building.')
    password.write_text(secrets.token_urlsafe(36),encoding='utf-8')
    run(JAVA/('keytool'+EXE),'-genkeypair','-keystore',key,'-storetype','PKCS12','-storepass:file',password,'-alias','platinum-setup','-keyalg','RSA','-keysize','3072','-validity','10000','-dname','CN=ShadowFox Platinum Setup, O=ShadowFox TV, C=CA')
appVersion=ET.parse(APP/'AndroidManifest.xml').getroot().get('{http://schemas.android.com/apk/res/android}versionName')
APK=ROOT/f'ShadowFox-TV-Platinum-Setup-{appVersion}.apk'
run(JAVA/('java'+EXE),'-jar',TOOLS/'lib/apksigner.jar','sign','--ks',key,'--ks-pass','file:'+str(password),'--out',APK,BUILD/'aligned.apk')
run(JAVA/('java'+EXE),'-jar',TOOLS/'lib/apksigner.jar','verify','--verbose','--print-certs',APK)
with zipfile.ZipFile(APK) as z:
    assert z.testzip() is None
    assert z.read('assets/apps.json')==(APP/'assets/apps.json').read_bytes()
    for name in ('brand.png','banner.png'):
        assert z.read('res/drawable-nodpi-v4/'+name)==(APP/'res/drawable-nodpi'/name).read_bytes()
receipt=dict(file=APK.name,sha256=hashlib.sha256(APK.read_bytes()).hexdigest(),size=APK.stat().st_size)
(ROOT/'build-verification.json').write_text(json.dumps(receipt,indent=2)+'\n')
print(json.dumps(receipt))
