"""Railway Platinum Setup catalogue maintenance. Publishes only signed catalogue metadata."""
from pathlib import Path
import base64,concurrent.futures,copy,datetime,hashlib,json,os,re,runpy,subprocess,sys,tempfile,time,urllib.request,urllib.error,shutil
ROOT=Path(__file__).resolve().parent
os.chdir(ROOT)
s=runpy.run_path(str(ROOT/'sync-catalogue.py'))
repo=s['REPO']
branch='setup-installer'
prefix='repos/'+repo+'/'
pins={a['id']:a for a in json.loads(Path('pins.json').read_bytes())['apps']}
stable,tagged,version,verify=s['stable'],s['tagged'],s['version'],s['verify']
token=None
def require(ok,msg):
 if not ok:raise ValueError(msg)
def http(url):
 r=urllib.request.Request(url,headers={'User-Agent':'PlatinumSetup-Catalogue'})
 with urllib.request.urlopen(r,timeout=45) as f:
  require(f.url.startswith('https://'),'non-HTTPS response')
  return f.read()
def api(path):
 return json.loads(http('https://api.github.com/'+path))
def git(*args):
 return subprocess.check_output(['git','-C',str(cache),*args],timeout=120)
def head():
 return git('ls-remote','origin','refs/heads/'+branch).split()[0].decode()
def content(f,sha):
 return git('show',sha+':setup-installer/'+f)
def init(directory):
 global cache
 cache=directory/'git'
 os.umask(0o077)
 for name,file in [('SETUP_STORE_B64','platinum-setup.p12'),('SETUP_PASS_B64','password.txt'),('RELEASE_DEPLOY_B64','deploy')]:
  (directory/file).write_bytes(base64.b64decode(os.environ.pop(name),validate=True))
 os.environ.update(SETUP_SIGNING_DIR=str(directory),GIT_TERMINAL_PROMPT='0',GIT_SSH_COMMAND='ssh -o BatchMode=yes -o ConnectTimeout=15 -o IdentitiesOnly=yes -o StrictHostKeyChecking=yes -o UserKnownHostsFile=/opt/catalogue/known_hosts -i '+str(directory/'deploy'))
 cache.mkdir()
 git('init','-q')
 git('remote','add','origin','ssh://git@ssh.github.com:443/'+repo+'.git')
 git('fetch','--quiet','--depth=1','--filter=blob:none','origin','refs/heads/'+branch)
 git('reset','--soft','FETCH_HEAD')
 git('read-tree','HEAD')
 git('push','--dry-run','origin','HEAD:refs/heads/'+branch)
 print('Repository access verified')
def read_signed(raw,sig):
 with tempfile.TemporaryDirectory() as td:
  d=Path(td);(d/'body').write_bytes(raw);(d/'sig').write_bytes(sig)
  subprocess.run([s['JAVA']/'java','-cp','checks','Verify',d/'body',d/'sig'],check=True,timeout=20)
 data=json.loads(raw)
 ids=[a['id'] for a in data['apps']]
 require(len(set(ids))==len(ids) and data['schemaVersion']==1,'invalid catalogue')
 for a in data['apps']:
  if a['id'] in pins:
   require(all(a[k]==pins[a['id']][k] for k in ['packageName','certificateSha256']),'identity pin changed')
 return data
def source(i):
 if i in ('player','movies','launcher'):
  if i=='player':
   f=json.loads(http('https://iptv-backend-production-399e.up.railway.app/api/app-update'))
  else:
   path={'movies':'movies-series/update.json','launcher':'launcher/launcher-update.json'}[i]
   f=json.loads(http('https://raw.githubusercontent.com/'+repo+'/main/'+path))
  require(f['packageName']==pins[i]['packageName'] and re.fullmatch('[0-9a-f]{64}',f['sha256']),'unexpected manifest')
  v=f['versionName'];version(v)
  url=f['apkUrl']
  require(url.startswith(('https://github.com/'+repo+'/releases/download/','https://raw.githubusercontent.com/'+repo+'/main/')),'unexpected URL')
  return v,url,f['sha256'],int(f['versionCode']),f.get('sizeBytes')
 if i=='armoury':return None,s['ARMOURY_URL'],None,None,None
 r,pat={'cleaner':('gervaism-afk/ShadowFox-TV---Fast-Task-Killer',r'ShadowFox-TV-Cache-Cleaner-v(\d+\.\d+\.\d+)\.apk'),'vpn':(repo,r'(?:ShadowFox-TV-VPN|ShadowFoxTV-Ultimate-VPN)-(\d+\.\d+\.\d+)\.apk'),**s['EXTERNAL_RELEASES']}[i]
 for page in range(1,21):
  releases=api('repos/'+r+'/releases?per_page=100&page='+str(page))
  pick=(tagged if i in ('home-on-fire','ultimate-file-manager') else stable)(releases,pat)
  if pick or len(releases)<100:break
 require(pick,'missing stable release')
 ver,asset,_=pick;url=asset['browser_download_url']
 require(url.startswith('https://github.com/'+r+'/releases/download/'),'unapproved URL')
 return '.'.join(map(str,ver)),url,(asset.get('digest') or '').removeprefix('sha256:'),None,asset['size']
def inspect(i,a,full=False):
 name,url,digest,code,size=source(i)
 if name:
  current=version(a['version'].split('-')[0])
  require(version(name)>=current,'older source')
  if version(name)==current:
   require((not digest or digest==a['sha256']) and (not size or size==a['size']) and (not code or code==a['versionCode']),'same version changed')
   if not full and url==a['url']:return a
 with tempfile.TemporaryDirectory() as td:
  path=Path(td)/'app.apk'
  sha,n=s['download'](url,path,digest,url)
  actual,v,minimum=verify(path,a)
  require((not name or v.split('-')[0]==name) and (not code or actual==code) and (not size or size==n),'version or size mismatch')
  require(actual>a['versionCode'] or (actual==a['versionCode'] and sha==a['sha256'] and n==a['size']),'downgrade or same-code change')
  new=dict(a,versionCode=actual,version=v,minSdk=minimum,url=url,sha256=sha,size=n)
  if i=='launcher':
   tag=url.split('/releases/download/')[1].split('/')[0]
   require(re.fullmatch('[a-zA-Z0-9._-]+',tag),'bad tag')
   rel=api(prefix+'releases/tags/'+tag)
   require(not rel['draft'] and not rel['prerelease'],'preview')
   fire,=[x for x in rel['assets'] if x['name'] in ('ShadowFox-TV-Launcher-'+v+'-FireTV.apk','ShadowFoxTV-Launcher-Pro-'+v+'-FireTV.apk')]
   u=fire['browser_download_url']
   require(u.startswith('https://github.com/'+repo+'/releases/download/'+tag+'/'),'unexpected Fire TV URL')
   fh,fs=s['download'](u,path,(fire.get('digest') or '').removeprefix('sha256:'))
   require(verify(path,a)==(actual,v,minimum) and fs==fire['size'] and (actual>a['versionCode'] or fh==a['fireTvSha256']),'Fire TV mismatch')
   new.update(fireTvUrl=u,fireTvSize=fs,fireTvSha256=fh)
  return new
def sign(data):
 oldcert=Path('app/assets/catalogue-key.der').read_bytes()
 Path('catalogue.json').write_bytes((json.dumps(data,indent=2,ensure_ascii=False)+'\n').encode())
 subprocess.run([sys.executable,'sign-catalogue.py'],check=True,timeout=60)
 require(Path('app/assets/catalogue-key.der').read_bytes()==oldcert,'signer changed')
 require(read_signed(Path('catalogue.json').read_bytes(),Path('catalogue.sig').read_bytes())==data,'bad signature')
 subprocess.run([sys.executable,'test.py'],check=True,timeout=90)
def publish(ref,data):
 sign(data)
 require(head()==ref,'Concurrent publication')
 for f in s['TRACKED']:
  p=cache/'setup-installer'/f
  p.parent.mkdir(parents=True,exist_ok=True)
  p.write_bytes(Path(f).read_bytes())
  git('add','--','setup-installer/'+f)
 git('-c','user.name=Platinum Setup','-c','user.email=catalogue@localhost','commit','-m','Update verified Platinum Setup catalogue '+str(data['catalogueVersion']))
 sha=git('rev-parse','HEAD').decode().strip()
 for f in s['TRACKED']:require(content(f,sha)==Path(f).read_bytes(),'staging mismatch')
 git('push','origin','HEAD:refs/heads/'+branch)
 return sha
def main():
 ref=git('rev-parse','HEAD').decode().strip()
 prev=read_signed(content('catalogue.json',ref),content('catalogue.sig',ref))
 require(prev['catalogueVersion']>=69,'rollback')
 data=copy.deepcopy(prev)
 full=os.environ.get('VERIFY_ALL')=='1'
 mode=os.environ.get('PUBLISH_VERIFIED')=='1'
 if not mode:sign(prev)
 changes=[];errors=[]
 ids={a['id'] for a in data['apps']}
 if ids!=set(pins):errors.append('coverage')
 with concurrent.futures.ThreadPoolExecutor(2) as pool:
  jobs={a['id']:pool.submit(inspect,a['id'],a,full) for a in data['apps'] if a['id'] in pins}
  for a in data['apps']:
   i=a['id']
   if i not in jobs: continue
   try:
    item=jobs[i].result()
    if item!=a:changes.append(i);a.update(item)
    print('Checked',i,item['version'])
   except Exception as e:
    print('Failed',i,type(e).__name__,getattr(e,'code',None))
    errors.append(i)
 if changes and mode:
  data['catalogueVersion']+=1
  ref=publish(ref,data)
 expect=data if mode else prev
 base='https://raw.githubusercontent.com/'+repo+'/setup-installer/setup-installer/'
 for delay in [0,5,15]:
  time.sleep(delay)
  try:
   q='?t='+str(time.time_ns())
   if read_signed(http(base+'catalogue.json'+q),http(base+'catalogue.sig'+q))==expect:break
  except Exception:pass
 else:errors.append('public verification')
 print(json.dumps(dict(head=ref,revision=expect['catalogueVersion'],publish=mode,changed=changes,errors=errors)))
 if errors:raise SystemExit(1)
if __name__=='__main__':
 if not os.getenv('SETUP_STORE_B64'):
  print('No signing configuration. Standby.');sys.exit(0)
 with tempfile.TemporaryDirectory() as tmp:
  init(Path(tmp))
  main()
