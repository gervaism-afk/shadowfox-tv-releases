"""Publish the exact verified Ultra Cleaner Beta 2 to Platinum Setup using its ORIGINAL local signing key.
Run in the setup-installer checkout with the existing Android SDK, Java and authenticated gh.
Optional argument: path to the already downloaded signed APK. Otherwise retrieve the verified CI artifact.
"""
import argparse, hashlib, json, os, runpy, shutil, subprocess, sys, tempfile
from pathlib import Path

ROOT = Path(__file__).resolve().parent
REPO = ROOT.parent
NAME = 'ShadowFox-Ultra-Cleaner-8.0.0-beta.2.apk'
REL = Path('setup-installer/beta') / NAME
URL = 'https://raw.githubusercontent.com/gervaism-afk/shadowfox-tv-releases/setup-installer/' + REL.as_posix()
DIGEST = 'be4dba0627f62f5ac4fe80097fb31f8cdef1b4402e8104dc403f2c26e0066ad4'
CERT = 'dbeaa730922e43d84ac91a7ae2c9f22ee317884b36527ca2a05c8972a6e6d84a'
PACKAGE = 'ca.shadowfoxtv.taskkiller.beta'
SIZE = 10750257
CODE = 80002
VERSION = '8.0.0-beta.2'
TRACKED = ['setup-installer/catalogue.json','setup-installer/catalogue.sig','setup-installer/app/assets/apps.json']
CERT_PATH = 'setup-installer/app/assets/catalogue-key.der'

def run(*args, capture=False):
    return subprocess.run(list(map(str,args)),cwd=REPO,check=True,text=True,
                          stdout=subprocess.PIPE if capture else None).stdout

def main():
    parser=argparse.ArgumentParser(description=__doc__)
    parser.add_argument('apk',nargs='?',type=Path,help='Local signed Beta 2 APK')
    args=parser.parse_args()
    source=args.apk.resolve() if args.apk else None
    if run('git','branch','--show-current',capture=True).strip()!='setup-installer':
        raise RuntimeError('Use the dedicated setup-installer branch')
    if run('git','status','--porcelain',capture=True).strip():
        raise RuntimeError('Use a clean worktree; no existing changes will be overwritten')
    signing=Path(os.environ.get('SETUP_SIGNING_DIR',str(ROOT/'signing'))).resolve()
    if not all((signing/n).is_file() for n in ('platinum-setup.p12','password.txt')):
        raise RuntimeError('Original Platinum Setup signing directory required; do not create a new key')
    os.environ['SETUP_SIGNING_DIR']=str(signing)
    run('git','pull','--ff-only','origin','setup-installer')
    data=json.loads((ROOT/'catalogue.json').read_text(encoding='utf-8'))
    original_apps=json.loads(json.dumps(data['apps']))
    cleaner=next((a for a in data['apps'] if a['id']=='cleaner-beta'),None)
    if cleaner and cleaner['packageName']==PACKAGE and cleaner['versionCode']==CODE and cleaner['sha256']==DIGEST and cleaner['url']==URL:
        print('Beta 2 already in the signed catalogue. Refresh app list on the device.'); return
    if cleaner:
        raise RuntimeError('A different Cleaner beta already exists; inspect before publishing')
    cleaner=dict(id='cleaner-beta')
    old_public=(REPO/CERT_PATH).read_bytes()
    if (REPO/REL).exists(): raise RuntimeError('Beta destination already exists; inspect before publishing')
    sync=runpy.run_path(str(ROOT/'sync-catalogue.py'))
    with tempfile.TemporaryDirectory(prefix='cleaner-beta2-') as tmp:
        if source is None:
            gh=os.environ.get('GH_EXE') or shutil.which('gh')
            if not gh: raise RuntimeError('GitHub CLI required or supply the downloaded APK path')
            run(gh,'run','download','50205895310','--repo','gervaism-afk/ShadowFox-TV---Fast-Task-Killer',
                '--name','ShadowFox-Ultra-Cleaner-8.0.0-beta.2','--dir',tmp)
            source=Path(tmp)/NAME
        if source.stat().st_size!=SIZE or hashlib.sha256(source.read_bytes()).hexdigest()!=DIGEST:
            raise RuntimeError('APK is not the exact verified Beta 2 artifact')
        if sync['verify'](source,dict(packageName=PACKAGE,certificateSha256=CERT))!=(CODE,VERSION,23):
            raise RuntimeError('APK metadata differs from verified Beta 2')
        cleaner.update(name='Ultra Cleaner 8 Beta',packageName=PACKAGE,versionCode=CODE,version=VERSION,
                       minSdk=23,url=URL,sha256=DIGEST,size=SIZE,certificateSha256=CERT)
        data['apps'].append(cleaner)
        assert data['apps'][:-1]==original_apps, 'Existing apps must remain unchanged'
        data['catalogueVersion']+=1
        dest=REPO/REL
        try:
            dest.parent.mkdir(parents=True,exist_ok=True)
            shutil.copyfile(source,dest)
            (ROOT/'catalogue.json').write_text(json.dumps(data,ensure_ascii=False,indent=2)+'\n',encoding='utf-8',newline='\n')
            run(sys.executable,ROOT/'sign-catalogue.py')
            if (REPO/CERT_PATH).read_bytes()!=old_public:
                raise RuntimeError('Wrong Setup signing key; refusing publication')
            run(sys.executable,ROOT/'test.py')
            run(sys.executable,ROOT/'tests/test_catalogue_sync.py')
        except Exception:
            run('git','restore','--',*TRACKED,CERT_PATH)
            dest.unlink(missing_ok=True)
            raise
    run('git','add','--',*TRACKED)
    run('git','add','-f','--',REL)
    run('git','commit','-m','Add verified Ultra Cleaner 8 Beta 2 to Platinum Setup pilot catalogue')
    run('git','push','origin','HEAD:setup-installer')
    print('Published signed catalogue revision',data['catalogueVersion'],'— Refresh app list on Platinum Setup.')

if __name__=='__main__': main()
