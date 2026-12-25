"""Offline checks for ZURA's source manifest and packaged identity."""
from pathlib import Path
from xml.etree import ElementTree
import json
import re

root = Path(__file__).resolve().parents[1]
app = root / 'app/src/main'
resources = app / 'res'
android = '{http://schemas.android.com/apk/res/android}'
identity = 'com.ngoprek.zura'
build = (root / 'app/build.gradle.kts').read_text()
assert f'applicationId = "{identity}"' in build
assert 'namespace = "com.ngoprek.zura"' in build
assert 'signingConfigs.findByName("zuraLocal")' in build
manifest = ElementTree.parse(app / 'AndroidManifest.xml')
aliases = list(manifest.iter('activity-alias'))
assert len(aliases) == 14
assert all(x.get(android+'name').startswith('${applicationId}.icon.') for x in aliases)
providers = list(manifest.iter('provider'))
assert {p.get(android+'authorities') for p in providers} == {'${applicationId}.share', '${applicationId}.artwork', '${applicationId}.androidx-startup'}
assert all(p.get(android+'exported') == 'false' for p in providers)
assert all('REQUEST_INSTALL_PACKAGES' not in x.get(android+'name') for x in manifest.iter('uses-permission'))
assert ElementTree.parse(resources / 'values/strings.xml').find("string[@name='app_name']").text == 'ZURA'
for name in ['LICENSE', 'THIRD_PARTY_NOTICES.md']:
    assert (app/'assets/licenses'/name).read_bytes() == (root/name).read_bytes()
for file in ['Core.kt','Updater.kt','settings/AppSettings.kt']:
    assert identity in (root/'core/src/main/java/com/ngoprek/zura/data'/file).read_text()
for file in (resources/'mipmap-anydpi').glob('ic_launcher*.xml'):
    icon = ElementTree.parse(file)
    for layer in ['foreground', 'background', 'monochrome']:
        ref = icon.find(layer).get(android+'drawable')
        assert (resources / (ref[1:]+'.xml')).exists(), ref
front = ElementTree.parse(resources/'drawable/ic_launcher_foreground.xml')
mark = (app/'java/com/ngoprek/zura/ui/components/LogoMark.kt').read_text()
data = re.search(r'MARK_PATH_DATA = "([^"]+)"', mark).group(1)
original = ' '.join(node.get(android+'pathData') for node in front.iter('path'))
assert re.sub(r'\d+(?:\.\d+)?', lambda m: format(float(m[0])/10,'.6f').rstrip('0').rstrip('.'), original) == data
print("Phone ID, 14 aliases, two private providers, update guards, launcher resources, path geometry and license copies passed")
