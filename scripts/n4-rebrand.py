#!/usr/bin/env python3
"""Apply the N4Carplay name to the DiPlay sources. Safe to run again after merging upstream.

Only what a driver sees changes: texts, notification and report names. Package names, log tags,
protocol headers and settings keys stay as upstream has them, so merges and saved settings keep working.
"""
import pathlib, re, subprocess, sys

ROOT = pathlib.Path(__file__).resolve().parent.parent
OLD, NEW = "DiPlay", "N4Carplay"
WORD = re.compile(r"(?<![A-Za-z0-9_])DiPlay(?![A-Za-z0-9_])(?! (?:Home|map host)\b)")
J = "common/src/main/java/com/shilapi/xcertplay/"
S = "shared/src/main/java/com/shilapi/xcertplay/"

# file -> exact snippets whose DiPlay is shown to the driver, sent to the iPhone or used as a folder name
LITERALS = {
    J + "AirPlayPersistence.kt": ['DEFAULT_MANUFACTURER = "DiPlay"', 'DEFAULT_MODEL = "DiPlay"'],
    J + "CarPlayHostActivity.kt": ['label = "DiPlay"', 'deviceName = "DiPlay"'],
    J + "CarPlayMediaKeys.kt": ['"DiPlay CarPlay"'],
    J + "DiPlayActivity.kt": ['"DiPlay/${version()}"', '"DiPlay ADB Command"', '"DiPlay-${SimpleDateFormat',
                              '"Downloads/DiPlay/', '"DiPlay ${version()} ·'],
    J + "DiPlaySessionService.kt": ['setContentTitle("DiPlay")'],
    J + "DiagnosticExportStore.kt": ['DIRECTORY_DOWNLOADS), "DiPlay")', '{Environment.DIRECTORY_DOWNLOADS}/DiPlay'],
    J + "NavigationWidget.kt": ['R.id.widget_distance, "DiPlay"'],
    J + "ProjectionWaitingView.kt": ['drawText("DiPlay"'],
    J + "update/BackgroundUpdateWorker.kt": ['"DiPlay/$installedVersion"'],
    J + "update/UpdateApkExport.kt": ['{Environment.DIRECTORY_DOWNLOADS}/DiPlay'],
    J + "update/UpdateClient.kt": ['shihabal3amri/DiPlay/releases'],
    S + "network/WifiP2pGroupManager.kt": ['devices for DiPlay in', 'Location for DiPlay in'],
    S + "orchestration/CarPlayController.kt": ['again in DiPlay.'],
    S + "telecom/TelecomPhoneAudioBackend.kt": ['"DiPlay call audio"'],
}

# The car button inside CarPlay: its default badge is N4Carplay's (res/raw/ic_car_home.png), not BYD's.
DEFAULT_BADGE = re.compile(r'(<string name="settings_car_brand_default">[^<]*)BYD')
LABEL = (J + "AirPlayPersistence.kt", 'DEFAULT_OEM_LABEL = "BYD"', 'DEFAULT_OEM_LABEL = "N4Carplay"')

changed, missing = [], []
listed = subprocess.run(["git", "ls-files", "common/src/main/res", "mobile/src/main/res"],
                        cwd=ROOT, capture_output=True, text=True, check=True).stdout.split("\n")
for name in (n for n in listed if n.endswith("strings.xml")):
    path = ROOT / name
    text = path.read_text(encoding="utf-8")
    new = DEFAULT_BADGE.sub(rf"\1{NEW}", WORD.sub(NEW, text))
    if new != text:
        path.write_text(new, encoding="utf-8")
        changed.append(name)

for name, snippets in LITERALS.items():
    path = ROOT / name
    text = new = path.read_text(encoding="utf-8")
    for snippet in snippets:
        wanted = snippet.replace("shihabal3amri/", "afimeth/").replace(OLD, NEW)
        if snippet in new:
            new = new.replace(snippet, wanted)
        elif wanted not in new:
            missing.append(f"{name}: {snippet}")
    if new != text:
        path.write_text(new, encoding="utf-8")
        changed.append(name)

path = ROOT / LABEL[0]
text = path.read_text(encoding="utf-8")
if LABEL[1] in text:
    path.write_text(text.replace(LABEL[1], LABEL[2]), encoding="utf-8")
    changed.append(LABEL[0])
elif LABEL[2] not in text:
    missing.append(f"{LABEL[0]}: {LABEL[1]}")

print(f"{len(changed)} files changed")
if missing:
    print("Not found, upstream moved them:\n  " + "\n  ".join(missing))
    sys.exit(1)
