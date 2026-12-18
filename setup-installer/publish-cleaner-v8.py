"""Publish a verified V8 APK to both Platinum Setup and the signed in-app update feed.
Usage: python setup-installer/publish-cleaner-v8.py path/to/ShadowFox-Ultra-Cleaner-8.x.apk
Requires the ORIGINAL Setup signing directory in SETUP_SIGNING_DIR and the verified SDK/JDK.
"""
import argparse,base64,hashlib,json,os,re,runpy,shutil,subprocess,sys,tempfile,zipfile
from pathlib import Path

ROOT=Path(__file__).resolve().parent
REPO=ROOT.parent
PACKAGE='ca.shadowfoxtv.taskkiller.beta'
CERT='dbeaa730922e43d84ac91a7ae2c9f22ee317884b36527ca2a05c8972a6e6d84a'
FEED=ROOT/'beta/cleaner-v8-update.json'
TRACKED=['setup-installer/catalogue.json','setup-installer/catalogue.sig','setup-installer/app/assets/apps.json']
PUBLIC=ROOT/'app/assets/catalogue-key.der'
def run(*args,capture=False):
    return subprocess.run(list(map(str,args)),cwd=REPO,check=True,text=True,
        stdout=subprocess.PIPE if capture else None).stdout

def main():
    parser=argparse.ArgumentParser(description=__doc__);parser.add_argument('apk',type=Path);args=parser.parse_args()
    apk=args.apk.resolve()
    if run('git','branch','--show-current',capture=True).strip()!='setup-installer':raise RuntimeError('Use the setup-installer branch')
    if run('git','status','--porcelain',capture=True).strip():raise RuntimeError('Use a clean worktree')
    signing=Path(os.environ.get('SETUP_SIGNING_DIR',str(ROOT/'signing'))).resolve()
    if not all((signing/n).is_file() for n in ('platinum-setup.p12','password.txt')):raise RuntimeError('Original Setup signing key required')
    os.environ['SETUP_SIGNING_DIR']=str(signing)
    run('git','pull','--ff-only','origin','setup-installer')
    data=json.loads((ROOT/'catalogue.json').read_text(encoding='utf-8'))
    before=[dict(a) for a in data['apps'] if a['id']!='cleaner-beta']
    beta=next(a for a in data['apps'] if a['id']=='cleaner-beta')
    assert beta['packageName']==PACKAGE and beta['certificateSha256']==CERT
    verify=runpy.run_path(str(ROOT/'sync-catalogue.py'))['verify']
    code,version,minimum=verify(apk,dict(packageName=PACKAGE,certificateSha256=CERT))
    assert code>beta['versionCode'] and re.fullmatch(r'8\.\d+\.\d+(?:-beta\.\d+)?',version) and minimum>=23
    public=PUBLIC.read_bytes()
    with zipfile.ZipFile(apk) as archive:assert archive.read('assets/cleaner-update-key.der')==public
    name='ShadowFox-Ultra-Cleaner-'+version+'.apk'
    dest=ROOT/'beta'/name
    assert not dest.exists(), 'Published APKs are immutable'
    previousFeed=FEED.read_bytes() if FEED.exists() else None
    beta.update(versionCode=code,version=version,minSdk=minimum,sha256=hashlib.sha256(apk.read_bytes()).hexdigest(),size=apk.stat().st_size,
        url='https://raw.githubusercontent.com/gervaism-afk/shadowfox-tv-releases/setup-installer/setup-installer/beta/'+name)
    assert [a for a in data['apps'] if a['id']!='cleaner-beta']==before
    data['catalogueVersion']+=1
    try:
        dest.parent.mkdir(parents=True,exist_ok=True);shutil.copyfile(apk,dest)
        (ROOT/'catalogue.json').write_text(json.dumps(data,ensure_ascii=False,indent=2)+'\n',encoding='utf-8',newline='\n')
        run(sys.executable,ROOT/'sign-catalogue.py')
        assert PUBLIC.read_bytes()==public
        payload=dict(schemaVersion=1,channel='cleaner-v8-beta',**{key:beta[key] for key in (
            'packageName','versionCode','version','minSdk','url','sha256','size','certificateSha256')})
        body=(json.dumps(payload,indent=2)+'\n').encode('utf-8')
        with tempfile.TemporaryDirectory(prefix='v8-feed-') as tmp:
            tmp=Path(tmp);(tmp/'payload.json').write_bytes(body)
            java=Path(os.environ.get('JAVA_HOME','C:/Program Files/Android/Android Studio/jbr'))/'bin'/('java.exe' if os.name=='nt' else 'java')
            run(java,'-cp',ROOT/'build/catalogue-tools','CatalogSigner',signing,tmp/'payload.json',tmp/'payload.sig',tmp/'public.der')
            assert (tmp/'public.der').read_bytes()==public
            envelope=dict(payload=base64.b64encode(body).decode('ascii'),signature=(tmp/'payload.sig').read_text().strip())
        FEED.write_text(json.dumps(envelope,indent=2)+'\n',encoding='utf-8',newline='\n')
        run(sys.executable,ROOT/'test.py');run(sys.executable,ROOT/'tests/test_catalogue_sync.py')
    except Exception:
        run('git','restore','--',*TRACKED,str(PUBLIC.relative_to(REPO)))
        dest.unlink(missing_ok=True)
        if previousFeed is None:FEED.unlink(missing_ok=True)
        else:FEED.write_bytes(previousFeed)
        raise
    run('git','add','--',*TRACKED,str(FEED.relative_to(REPO)))
    run('git','add','-f','--',str(dest.relative_to(REPO)))
    run('git','commit','-m','Publish verified Cleaner '+version+' to Setup and signed V8 updater')
    run('git','push','origin','HEAD:setup-installer')
    print(json.dumps(dict(catalogueVersion=data['catalogueVersion'],release=payload),indent=2))
if __name__=='__main__':main()
