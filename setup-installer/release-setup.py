"""Prepare and sign the Setup-only update feed after a verified release build."""
from pathlib import Path
import hashlib, json, os, subprocess, xml.etree.ElementTree as ET
ROOT=Path(__file__).resolve().parent
manifest=ET.parse(ROOT/'app/AndroidManifest.xml').getroot()
ns='{http://schemas.android.com/apk/res/android}'
version=manifest.get(ns+'versionName')
apk=ROOT/f'ShadowFox-TV-Platinum-Setup-{version}.apk'
receipt=json.loads((ROOT/'build-verification.json').read_text())
digest=hashlib.sha256(apk.read_bytes()).hexdigest()
assert receipt['sha256']==digest and receipt['size']==apk.stat().st_size
release=dict(schemaVersion=1,packageName=manifest.get('package'),version=version,
             versionCode=int(manifest.get(ns+'versionCode')),minSdk=24,
             url=f'https://github.com/gervaism-afk/shadowfox-tv-releases/releases/download/setup-v{version}/{apk.name}',
             sha256=digest,size=apk.stat().st_size,
             certificateSha256=hashlib.sha256((ROOT/'app/assets/catalogue-key.der').read_bytes()).hexdigest())
feed=ROOT/'setup-update.json'
feed.write_text(json.dumps(release,indent=2)+'\n',encoding='utf-8',newline='\n')
java=Path(os.environ.get('JAVA_HOME','C:/Program Files/Android/Android Studio/jbr'))/'bin'
exe='.exe' if os.name=='nt' else ''
classes=ROOT/'build/catalogue-tools';classes.mkdir(parents=True,exist_ok=True)
subprocess.run([str(java/('javac'+exe)),'-d',str(classes),str(ROOT/'tools/CatalogSigner.java')],check=True)
subprocess.run([str(java/('java'+exe)),'-cp',str(classes),'CatalogSigner',
               os.environ.get('SETUP_SIGNING_DIR',str(ROOT/'signing')),str(feed),
               str(ROOT/'setup-update.sig'),str(ROOT/'app/assets/catalogue-key.der')],check=True)
print(json.dumps(release,indent=2))
