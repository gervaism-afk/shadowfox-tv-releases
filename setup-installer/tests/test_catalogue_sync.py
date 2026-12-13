import importlib.util,unittest
from pathlib import Path
spec=importlib.util.spec_from_file_location("sync_catalogue",Path(__file__).resolve().parents[1]/"sync-catalogue.py");sync=importlib.util.module_from_spec(spec);spec.loader.exec_module(sync)
class ReleaseSelection(unittest.TestCase):
 def release(self,version,draft=False,preview=False,name=None):
  return dict(draft=draft,prerelease=preview,assets=[dict(name=name or "ShadowFox-Platinum-Player-"+version+".apk",browser_download_url="https://github.com/gervaism-afk/approved.apk")])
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
if __name__=="__main__":unittest.main()
