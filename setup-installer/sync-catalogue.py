"""Synchronise only approved ShadowFox catalogue entries from their official published releases.
Use --apply for a reviewed local update; --publish also fast-forwards and pushes the signed list.
Requires gh, Android build tools, the ORIGINAL private Setup key via SETUP_SIGNING_DIR.
"""
from pathlib import Path
import argparse,base64,hashlib,json,os,re,shutil,subprocess,sys,tempfile,urllib.request,urllib.parse
ROOT=Path(__file__).resolve().parent;REPO='gervaism-afk/shadowfox-tv-releases'
GH=os.environ.get('GH_EXE') or shutil.which('gh')
SDK=Path(os.environ.get('ANDROID_HOME',str(Path(os.environ.get('LOCALAPPDATA',''))/'Android/Sdk')))
JAVA=Path(os.environ.get('JAVA_HOME','C:/Program Files/Android/Android Studio/jbr'))/'bin'
EXE='.exe' if os.name=='nt' else '';TOOLS=SDK/'build-tools/35.0.0'
ARMOURY_URL='https://pub-590228bf3ce649d19e161b7df48bf806.r2.dev/RainmanAppArmory.apk'
APP_IDS={'launcher','player','movies','cleaner','cleaner-beta','vpn','armoury','projectivy-icons','ultimate-file-manager'}
EXTERNAL_RELEASES={'projectivy-icons':('SicMundus86/ProjectivyIconPack',r'Projectivy_Icon_Pack_(\d+\.\d+\.\d+)\.apk'),'ultimate-file-manager':('Kilowatch/ultimate-file-manager-pro','tv-foss-release.apk')}
TRACKED=['catalogue.json','catalogue.sig','app/assets/apps.json']
def run(args,cwd=ROOT):
 p=subprocess.run(list(map(str,args)),cwd=cwd,text=True,encoding='utf-8',capture_output=True)
 if p.returncode:raise RuntimeError(p.stderr or p.stdout)
 return p.stdout

def api(path):
 if not GH:raise RuntimeError('GitHub CLI not found; set GH_EXE')
 return json.loads(run([GH,'api',path]))
def feed(path):return json.loads(base64.b64decode(api('repos/'+REPO+'/contents/'+path+'?ref=main')['content']))
def version(text):
 if not re.fullmatch(r'\d+\.\d+\.\d+',text):raise ValueError('Not a stable semantic version: '+text)
 return tuple(map(int,text.split('.')))
def stable(releases,pattern):
 found=[]
 for release in releases:
  if release['draft'] or release['prerelease']:continue
  for asset in release['assets']:
   match=re.fullmatch(pattern,asset['name'])
   if match:found.append((version(match[1]),asset,match[1]))
 return max(found,key=lambda x:x[0]) if found else None

def tagged(releases,asset_name):
 found=[]
 for release in releases:
  if release['draft'] or release['prerelease']:continue
  try:v=version(release['tag_name'].removeprefix('v'))
  except ValueError:continue
  for asset in release['assets']:
   if asset['name']==asset_name:found.append((v,asset,None))
 return max(found,key=lambda x:x[0]) if found else None

def cleaner_beta_pinned(item):
 if item['packageName']!='ca.shadowfoxtv.taskkiller.beta':return False
 if not re.fullmatch(r'8\.0\.0-beta\.\d+',item['version']):raise RuntimeError('Unrecognized Cleaner beta version')
 return True
def ensure_coverage(ids):
 if set(ids)!=APP_IDS:raise RuntimeError('Catalogue entries changed; every app needs an explicit latest-release source')

def download(url,destination,expected=None,trusted_url=None):
 parsed=urllib.parse.urlsplit(url)
 if parsed.scheme!='https' or not parsed.hostname or parsed.username or parsed.password or parsed.fragment:raise RuntimeError('Release download must use HTTPS without credentials or fragments')
 if url!=trusted_url and not url.startswith('https://github.com/gervaism-afk/') and not url.startswith('https://raw.githubusercontent.com/gervaism-afk/'):raise RuntimeError('Unexpected release host/path')
 h=hashlib.sha256();size=0
 with urllib.request.urlopen(urllib.request.Request(url,headers={'User-Agent':'ShadowFox-Platinum-Setup/1.2.0'}),timeout=60) as reply,destination.open('wb') as out:
  while True:
   chunk=reply.read(1024*1024)
   if not chunk:break
   size+=len(chunk)
   if size>1024**3:raise RuntimeError('APK exceeds catalogue size limit')
   h.update(chunk);out.write(chunk)
 if expected and h.hexdigest()!=expected:raise RuntimeError('Official feed hash differs from downloaded APK')
 return h.hexdigest(),size

def verify(path,current):
 badging=run([TOOLS/('aapt2'+EXE),'dump','badging',path])
 package=re.search(r"package: name='([^']+)' versionCode='(\d+)' versionName='([^']+)'",badging)
 minimum=re.search(r"(?:minSdkVersion|sdkVersion):'(\d+)'",badging)
 if not package or not minimum:raise RuntimeError('Unreadable APK metadata')
 signer=run([JAVA/('java'+EXE),'-jar',TOOLS/'lib/apksigner.jar','verify','--print-certs',path])
 certs=re.findall(r'Signer #\d+ certificate SHA-256 digest: ([a-f0-9]+)',signer)
 if package[1]!=current['packageName'] or certs!=[current['certificateSha256']]:raise RuntimeError('APK package or signing identity differs; refusing replacement')
 return int(package[2]),package[3],int(minimum[1])

def main():
 parser=argparse.ArgumentParser();parser.add_argument('--apply',action='store_true');parser.add_argument('--publish',action='store_true');args=parser.parse_args()
 if args.publish:
  if run(['git','status','--porcelain']).strip():raise RuntimeError('Worktree has pending changes; refusing automatic publication')
  run(['git','fetch','origin','setup-installer']);run(['git','merge','--ff-only','origin/setup-installer'])
 data=json.loads((ROOT/'catalogue.json').read_text(encoding='utf-8'));before=json.loads(json.dumps(data));items={a['id']:a for a in data['apps']}
 ensure_coverage(items)
 if not cleaner_beta_pinned(items['cleaner-beta']):raise RuntimeError('Cleaner beta entry must use its separate pinned beta package')
 releases=api('repos/'+REPO+'/releases?per_page=100');cleaner=api('repos/gervaism-afk/ShadowFox-TV---Fast-Task-Killer/releases?per_page=100')
 candidates={}
 for ident,path in [('launcher','launcher/launcher-update.json'),('movies','movies-series/update.json')]:
  f=feed(path);a=items[ident]
  if f['packageName']!=a['packageName'] or int(f['versionCode'])<a['versionCode']:raise RuntimeError('Official feed identity changed or version regressed')
  if int(f['versionCode'])==a['versionCode']:
   if f['sha256']!=a['sha256']:raise RuntimeError('Same version has different APK hash')
   continue
  candidates[ident]=(f['versionName'],f['apkUrl'],f['sha256'],int(f['versionCode']))
 for ident,rs,pattern in [('player',releases,r'ShadowFox-Platinum-Player-(\d+\.\d+\.\d+)\.apk'),('vpn',releases,r'ShadowFoxTV-Ultimate-VPN-(\d+\.\d+\.\d+)\.apk'),('cleaner',cleaner,r'ShadowFox-TV-Cache-Cleaner-v(\d+\.\d+\.\d+)\.apk')]:
  if ident=='cleaner' and cleaner_beta_pinned(items[ident]):
   print('Cleaner beta is explicitly pinned; stable releases cannot replace its distinct package')
   continue
  candidate=stable(rs,pattern)
  if candidate and candidate[0]>version(items[ident]['version']):candidates[ident]=(candidate[2],candidate[1]['browser_download_url'],None,None)
 for ident,(repo,pattern) in EXTERNAL_RELEASES.items():
  rs=api('repos/'+repo+'/releases?per_page=100')
  candidate=tagged(rs,pattern) if ident=='ultimate-file-manager' else stable(rs,pattern)
  if candidate is None:raise RuntimeError('No official stable APK found for '+ident)
  if candidate[0]==version(items[ident]['version'].split('-')[0]):
   digest=candidate[1].get('digest') or ''
   if digest.startswith('sha256:') and digest[7:]!=items[ident]['sha256']:raise RuntimeError('Published asset changed without a higher version: '+ident)
  if candidate[0]>version(items[ident]['version'].split('-')[0]):
   asset=candidate[1];digest=asset.get('digest') or '';expected=digest[7:] if digest.startswith('sha256:') else None
   candidates[ident]=(candidate[2],asset['browser_download_url'],expected,None)
 if 'armoury' in items:
  if items['armoury']['packageName']!='ca.rainman.store' or items['armoury']['url']!=ARMOURY_URL:raise RuntimeError('Armoury source identity changed')
  candidates['armoury']=(None,ARMOURY_URL,None,None)
 changes=[]
 with tempfile.TemporaryDirectory(prefix='shadowfox-catalogue-') as temp:
  for ident,(name,url,expected,expectedCode) in candidates.items():
   a=items[ident];path=Path(temp)/(ident+'.apk');sha,size=download(url,path,expected,url if ident in EXTERNAL_RELEASES or ident=='armoury' else None);code,actual,minimum=verify(path,a)
   if ident=='armoury' and code==a['versionCode']:
    if sha!=a['sha256']:raise RuntimeError('Armoury has a changed APK without a higher version code')
    continue
   if name is not None and actual!=name or code<=a['versionCode'] or expectedCode is not None and code!=expectedCode:raise RuntimeError('Release version is not a matching forward upgrade')
   a.update(versionCode=code,version=actual,minSdk=minimum,url=url,sha256=sha,size=size)
   if ident=='launcher':
    tag=url.split('/releases/download/')[1].split('/')[0];release=api('repos/'+REPO+'/releases/tags/'+tag)
    fire=next(x for x in release['assets'] if x['name']=='ShadowFoxTV-Launcher-Pro-'+actual+'-FireTV.apk');firePath=Path(temp)/'fire.apk';fh,fs=download(fire['browser_download_url'],firePath);fc,fv,fm=verify(firePath,a)
    if (fc,fv,fm)!=(code,actual,minimum):raise RuntimeError('Fire TV variant identity does not match')
    a.update(fireTvUrl=fire['browser_download_url'],fireTvSha256=fh,fireTvSize=fs)
   changes.append(ident+': '+next(x['version'] for x in before['apps'] if x['id']==ident)+' -> '+actual)
 print('Checked all '+str(len(items))+' apps: '+', '.join(a['id']+' '+a['version'] for a in data['apps']))
 if not changes:print('Catalogue already matches the latest approved published releases');return
 print('\n'.join(changes))
 if not args.apply and not args.publish:print('Audit only; rerun with --apply or --publish to sign and save');return
 key=Path(os.environ.get('SETUP_SIGNING_DIR',''))
 if not (key/'platinum-setup.p12').is_file() or not (key/'password.txt').is_file():raise RuntimeError('Original Setup signing directory is required')
 certificate=(ROOT/'app/assets/catalogue-key.der').read_bytes();data['catalogueVersion']+=1
 (ROOT/'catalogue.json').write_text(json.dumps(data,ensure_ascii=False,indent=2)+'\n',encoding='utf-8',newline='\n')
 try:
  run([sys.executable,ROOT/'sign-catalogue.py'])
  if (ROOT/'app/assets/catalogue-key.der').read_bytes()!=certificate:raise RuntimeError('Catalogue signing key changed')
  print(run([sys.executable,ROOT/'test.py']))
 except Exception:
  for file in TRACKED+['app/assets/catalogue-key.der']:run(['git','restore','--',str(Path('setup-installer')/file)],cwd=ROOT.parent)
  raise
 if args.publish:
  run(['git','add',*TRACKED]);run(['git','commit','-m','Refresh signed Setup catalogue to latest verified app releases']);run(['git','push','origin','HEAD:setup-installer'])
 print('Signed catalogue revision',data['catalogueVersion'],'saved'+(' and published' if args.publish else ''))
if __name__=='__main__':main()
