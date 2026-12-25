import importlib.util,unittest
from pathlib import Path
spec=importlib.util.spec_from_file_location("sync_catalogue",Path(__file__).resolve().parents[1]/"sync-catalogue.py");sync=importlib.util.module_from_spec(spec);spec.loader.exec_module(sync)
class ReleaseSelection(unittest.TestCase):
 def release(self,version,draft=False,preview=False,name=None):
  return dict(draft=draft,prerelease=preview,assets=[dict(name=name or "ShadowFox-Platinum-Player-"+version+".apk",browser_download_url="https://github.com/gervaism-afk/approved.apk")])
 def test_public_names(self):
  import json
  names={a['id']:a['name'] for a in json.loads((sync.ROOT/'catalogue.json').read_bytes())['apps']}
  for key,label in [('launcher','Launcher'),('player','Player'),('movies','Movies & Series'),('cleaner','Cleaner'),('vpn','VPN')]:
   self.assertEqual(names[key],'ShadowFox TV '+label)
 def test_numeric_latest(self):
  result=sync.stable([self.release("1.2.9"),self.release("1.2.131"),self.release("1.2.99")],r"ShadowFox-Platinum-Player-(\d+\.\d+\.\d+)\.apk")
  self.assertEqual(result[2],"1.2.131")
 def test_no_unpublished_or_preview(self):
  result=sync.stable([self.release("1.2.131"),self.release("2.0.0",draft=True),self.release("3.0.0",preview=True)],r"ShadowFox-Platinum-Player-(\d+\.\d+\.\d+)\.apk")
  self.assertEqual(result[2],"1.2.131")
 def test_other_assets_excluded(self):
  self.assertIsNone(sync.stable([self.release("9.0.0",name="Other-App-9.0.0.apk")],r"ShadowFox-Platinum-Player-(\d+\.\d+\.\d+)\.apk"))
 def test_version_suffix_not_stable(self):
  self.assertIsNone(sync.stable([self.release("1.2.132-beta")],r"ShadowFox-Platinum-Player-(\d+\.\d+\.\d+)\.apk"))
 def test_release_identity_url_is_bounded(self):
  with self.assertRaises(RuntimeError):sync.download("https://unapproved.example/app.apk",Path("must-not-exist.apk"))
 def test_trusted_source_still_requires_https(self):
  for url in ['http://example.com/app.apk','https://user:pass@example.com/app.apk','https://example.com/app.apk#fragment']:
   with self.assertRaises(RuntimeError):sync.download(url,Path('must-not-exist.apk'),trusted_url=url)
 def test_all_entries_have_sources(self):
  sync.ensure_coverage(sync.APP_IDS)
  with self.assertRaises(RuntimeError):sync.ensure_coverage(sync.APP_IDS|{'unknown-app'})
  with self.assertRaises(RuntimeError):sync.ensure_coverage(sync.APP_IDS-{'movies'})
 def test_only_stable_cleaner_is_listed(self):
  import json
  entries=json.loads((sync.ROOT/'catalogue.json').read_bytes())['apps']
  sync.ensure_coverage(a['id'] for a in entries)
  self.assertEqual([a['packageName'] for a in entries if a['id']=='cleaner'],['ca.shadowfoxtv.taskkiller'])
  self.assertNotIn('ca.shadowfoxtv.taskkiller.beta',[a['packageName'] for a in entries])
  with self.assertRaises(RuntimeError):sync.ensure_coverage(sync.APP_IDS|{'cleaner-beta'})
 def test_mail_stays_out_of_the_installer(self):
  self.assertNotIn('shadowfox-mail',sync.APP_IDS)
 def test_file_manager_selects_only_tv_apk(self):
  releases=[dict(draft=False,prerelease=False,tag_name='v2.3.1',assets=[dict(name='tv-foss-release.apk'),dict(name='ufm-windows-portable.exe')]),dict(draft=False,prerelease=True,tag_name='v3.0.0',assets=[dict(name='tv-foss-release.apk')])]
  selected=sync.tagged(releases,'tv-foss-release.apk');self.assertEqual(selected[0],(2,3,1));self.assertEqual(selected[1]['name'],'tv-foss-release.apk')
if __name__=="__main__":unittest.main()
