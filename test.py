from pathlib import Path
import subprocess,os,json,hashlib
ROOT=Path(__file__).resolve().parent
JAVA=Path(os.environ.get('JAVA_HOME','C:/Program Files/Android/Android Studio/jbr'))/'bin'
EXE='.exe' if os.name=='nt' else ''
dest=ROOT/'build/tests';dest.mkdir(parents=True,exist_ok=True)
subprocess.run([str(JAVA/('javac'+EXE)),'-d',str(dest),str(ROOT/'app/src/com/shadowfox/setup/InstallPolicy.java'),str(ROOT/'tests/InstallPolicyTest.java')],check=True)
subprocess.run([str(JAVA/('java'+EXE)),'-cp',str(dest),'InstallPolicyTest'],check=True)
subprocess.run([str(JAVA/('javac'+EXE)),'-d',str(dest),str(ROOT/'app/src/com/shadowfox/setup/CatalogSecurity.java'),str(ROOT/'tests/CatalogSecurityTest.java')],check=True)
subprocess.run([str(JAVA/('java'+EXE)),'-cp',str(dest),'CatalogSecurityTest',str(ROOT)],check=True)
subprocess.run([str(JAVA/('javac'+EXE)),'-d',str(dest),str(ROOT/'app/src/com/shadowfox/setup/SignerPolicy.java'),str(ROOT/'tests/SignerPolicyTest.java')],check=True)
subprocess.run([str(JAVA/('java'+EXE)),'-cp',str(dest),'SignerPolicyTest'],check=True)
data=json.loads((ROOT/'app/assets/apps.json').read_text())
assert 5<=len(data['apps'])<=60
assert {'launcher','player','movies','cleaner','vpn'} <= {a['id'] for a in data['apps']}
assert len({a['packageName'] for a in data['apps']})==len(data['apps'])
assert (ROOT/'catalogue.json').read_bytes()==(ROOT/'app/assets/apps.json').read_bytes()
for a in data['apps']:
    assert len(a['sha256'])==64 and len(a['certificateSha256'])==64
    assert a['url'].startswith('https://') and a['size']>0
    file=ROOT/'downloads'/f"{a['id']}.apk"
    if file.exists(): assert hashlib.sha256(file.read_bytes()).hexdigest()==a['sha256']
assert 'phantom' not in json.dumps(data).lower()
print('Extensible app catalogue, signatures, sizes, HTTPS URLs, and local release hashes passed')
