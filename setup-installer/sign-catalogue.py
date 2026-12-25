"""Sign catalogue.json after reviewing app APK identity, hash, size and signer."""
from pathlib import Path
import subprocess,os,json,shutil
ROOT=Path(__file__).resolve().parent
JAVA=Path(os.environ.get('JAVA_HOME','C:/Program Files/Android/Android Studio/jbr'))/'bin'
EXE='.exe' if os.name=='nt' else ''
BUILD=ROOT/'build/catalogue-tools';BUILD.mkdir(parents=True,exist_ok=True)
data=json.loads((ROOT/'catalogue.json').read_text(encoding='utf-8'))
# Sign canonical UTF-8/LF bytes so Windows edits survive GitHub/Linux transport.
(ROOT/'catalogue.json').write_text(json.dumps(data,ensure_ascii=False,indent=2)+'\n',encoding='utf-8',newline='\n')
assert data['schemaVersion']==1 and 1<=len(data['apps'])<=60 and data['catalogueVersion']>=1
assert len({a['id'] for a in data['apps']})==len(data['apps'])
assert len({a['packageName'] for a in data['apps']})==len(data['apps'])
subprocess.run([str(JAVA/('javac'+EXE)),'-d',str(BUILD),str(ROOT/'tools/CatalogSigner.java')],check=True)
subprocess.run([str(JAVA/('java'+EXE)),'-cp',str(BUILD),'CatalogSigner',os.environ.get('SETUP_SIGNING_DIR',str(ROOT/'signing')),str(ROOT/'catalogue.json'),str(ROOT/'catalogue.sig'),str(ROOT/'app/assets/catalogue-key.der')],check=True)
shutil.copyfile(ROOT/'catalogue.json',ROOT/'app/assets/apps.json')
shutil.copyfile(ROOT/'catalogue.json',ROOT/'apps.json')
