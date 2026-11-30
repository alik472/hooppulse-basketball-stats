import subprocess, time, re, xml.etree.ElementTree as ET
from pathlib import Path

ADB = str(Path.home() / "Library/Android/sdk/platform-tools/adb")
RAW = Path.home() / "Desktop/code/hooppulse-basketball-stats/store/raw"
RAW.mkdir(parents=True, exist_ok=True)

def adb(*args, capture=False):
    cmd = [ADB, *args]
    if capture:
        return subprocess.check_output(cmd, text=True, stderr=subprocess.STDOUT)
    subprocess.run(cmd, check=True)

def dump_nodes():
    adb("shell", "uiautomator", "dump", "/sdcard/ui.xml")
    xml_txt = adb("shell", "cat", "/sdcard/ui.xml", capture=True)
    idx = xml_txt.find("<?xml")
    if idx >= 0:
        xml_txt = xml_txt[idx:]
    root = ET.fromstring(xml_txt)
    nodes = []
    for n in root.iter("node"):
        t = (n.attrib.get("text") or n.attrib.get("content-desc") or "").strip()
        b = n.attrib.get("bounds", "")
        m = re.match(r"\[(\d+),(\d+)\]\[(\d+),(\d+)\]", b)
        if t and m:
            x1, y1, x2, y2 = map(int, m.groups())
            nodes.append((t, (x1 + x2) // 2, (y1 + y2) // 2, (x1, y1, x2, y2)))
    return nodes

def tap_text(substr, exact=False):
    nodes = dump_nodes()
    for t, cx, cy, _ in nodes:
        if (exact and t.lower() == substr.lower()) or (not exact and substr.lower() in t.lower()):
            adb("shell", "input", "tap", str(cx), str(cy))
            time.sleep(1.2)
            print(f"Tapped '{t}' at ({cx},{cy})")
            return True
    print(f"WARN: '{substr}' not found among {[n[0] for n in nodes[:15]]}")
    return False

def cap(name):
    out = RAW / name
    with open(out, "wb") as f:
        subprocess.run([ADB, "exec-out", "screencap", "-p"], stdout=f, check=True)
    print("Captured", name)

# 1. Load Demo Game -> Box Score
tap_text("LOAD DEMO GAME")
time.sleep(1.0)
cap("03_box_score.png")

# 2. Shot Chart tab
tap_text("SHOT CHART")
time.sleep(1.0)
cap("04_shot_chart.png")

# 3. Trigger Paywall via Share Card
tap_text("SHARE CARD")
time.sleep(1.2)
cap("qa_paywall.png")
tap_text("Close")
time.sleep(0.8)
tap_text("Back")
time.sleep(0.8)

# 4. Quick Tip-Off -> Live Game Tracking
tap_text("QUICK TIP-OFF")
time.sleep(1.0)
for label in ["+2 PT", "+3 PT", "OREB", "AST", "STL", "FOUL", "+2"]:
    tap_text(label, exact=True)
    time.sleep(0.3)
# Tap second player (#11) and log a 3PT
tap_text("#11")
tap_text("+3 PT", exact=True)
cap("01_live_pad.png")

# 5. Switch to Shot Court & tap 3 live shots
tap_text("SHOT COURT")
time.sleep(0.8)
# Find court bounds roughly around y=1100..1650 (1080x2400 screen)
for (sx, sy) in [(540, 1180), (140, 1160), (540, 1520)]:
    adb("shell", "input", "tap", str(sx), str(sy))
    time.sleep(0.4)
cap("02_shot_court.png")

# 6. Kill & Restore persistence check
adb("shell", "am", "force-stop", "com.solosoft.hooppulse")
time.sleep(1.0)
adb("shell", "am", "start", "-n", "com.solosoft.hooppulse/.MainActivity")
time.sleep(2.5)
tap_text("Live", exact=True)
time.sleep(0.8)
nodes_after = [n[0] for n in dump_nodes()]
print("After kill & restore Live texts:", nodes_after[:14])

# 7. Leaders & Teams tabs
tap_text("Leaders", exact=True)
time.sleep(0.8)
cap("05_leaders.png")

tap_text("Teams", exact=True)
time.sleep(0.8)
cap("qa_teams.png")

# 8. Large Text (1.3x) check on Games & Live
adb("shell", "settings", "put", "system", "font_scale", "1.3")
time.sleep(1.0)
tap_text("Games", exact=True)
time.sleep(0.8)
cap("qa_large_text_games.png")
adb("shell", "settings", "put", "system", "font_scale", "1.0")

# 9. Spanish locale check
adb("shell", "cmd", "locale", "set-app-locales", "com.solosoft.hooppulse", "--locales", "es")
time.sleep(1.5)
cap("qa_es.png")

# 10. German locale check
adb("shell", "cmd", "locale", "set-app-locales", "com.solosoft.hooppulse", "--locales", "de")
time.sleep(1.5)
cap("qa_de.png")

# Restore English
adb("shell", "cmd", "locale", "set-app-locales", "com.solosoft.hooppulse", "--locales", "en")
time.sleep(1.0)

# Crash check
logs = adb("logcat", "-d", "-s", "AndroidRuntime:E", capture=True)
print("CRASH CHECK:", "CLEAN (0 crashes)" if "FATAL EXCEPTION" not in logs else logs[-1000:])
