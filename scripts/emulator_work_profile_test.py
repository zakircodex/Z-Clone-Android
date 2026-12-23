"""Sets up a real Work Profile on an emulator and checks Z-Clone against it.

For emulators only: it creates a Work Profile without asking first.
"""
import pathlib
import re
import subprocess
import sys
import time
import xml.etree.ElementTree as ET

APP = "com.zclone.android"
TARGET = "com.google.android.deskclock"
SETUP_BUTTONS = ("Accept & continue", "Accept and continue", "Agree", "Next", "Continue", "Done", "Got it", "OK")
SCREENS = pathlib.Path("screens")
SCREENS.mkdir(exist_ok=True)


def adb(*args, check=False):
    done = subprocess.run(["adb", *args], capture_output=True, text=True)
    if check and done.returncode:
        raise RuntimeError(done.stderr)
    return done.stdout + done.stderr


def shell(command):
    return adb("shell", command)


def nodes():
    for _ in range(5):
        shell("uiautomator dump /sdcard/ui.xml")
        text = subprocess.run(["adb", "exec-out", "cat", "/sdcard/ui.xml"], capture_output=True).stdout.decode()
        try:
            return list(ET.fromstring(text).iter("node"))
        except ET.ParseError:
            time.sleep(1)
    return []


def texts():
    return [n.get("text") or n.get("content-desc") for n in nodes() if n.get("text") or n.get("content-desc")]


def center(node):
    left, top, right, bottom = map(int, re.findall(r"\d+", node.get("bounds")))
    return (left + right) // 2, (top + bottom) // 2


def tap(*labels, scroll=True, timeout=20):
    end = time.time() + timeout
    while time.time() < end:
        for node in nodes():
            if node.get("text") in labels or node.get("content-desc") in labels:
                x, y = center(node)
                shell(f"input tap {x} {y}")
                time.sleep(2)
                return node.get("text") or node.get("content-desc")
        if scroll:
            shell("input swipe 500 1500 500 900 300")
        time.sleep(1)
    return None


def shot(name):
    with open(SCREENS / f"{name}.png", "wb") as file:
        subprocess.run(["adb", "exec-out", "screencap", "-p"], stdout=file)


def fail(reason):
    shot("failure")
    print("ZTEST FAIL", reason)
    print("ZTEST on screen:", texts())
    print("ZTEST activity:", resumed())
    log = adb("logcat", "-d").splitlines()
    for line in [line for line in log if re.search(r"provision|DevicePolicy|zclone", line, re.I)][-80:]:
        print("ZTEST log:", line)
    sys.exit(1)


def expect(label, timeout=30):
    end = time.time() + timeout
    while time.time() < end:
        if any(label in text for text in texts()):
            print("ZTEST PASS shows:", label)
            time.sleep(2)  # let the list settle before the next tap
            return
        time.sleep(1)
    fail(f"did not show: {label}")


def need(*labels, **options):
    if not tap(*labels, **options):
        fail(f"no button: {labels}")


def resumed():
    lines = [line for line in shell("dumpsys activity activities").splitlines() if "ResumedActivity" in line]
    return " | ".join(line.strip() for line in lines)


def expect_resumed(package, user):
    wanted = f"u{user} {package}/"
    for _ in range(30):
        if wanted in resumed():
            print("ZTEST PASS opened:", wanted)
            return
        time.sleep(1)
    fail(f"expected {wanted}")


def open_app():
    shell(f"am force-stop --user 0 {APP}")
    shell(f"am start --user 0 -n {APP}/.MainActivity")
    time.sleep(4)


def work_user():
    users = re.findall(r"UserInfo\{(\d+):[^:]*:(\w+)\}", shell("pm list users"))
    return next((number for number, _ in users if number != "0"), None)


allowed = {f"{APP}.DYNAMIC_RECEIVER_NOT_EXPORTED_PERMISSION"}  # added by AndroidX, private to the app
section = shell(f"dumpsys package {APP}").split("requested permissions:")[1].split("install permissions:")[0]
requested = set(re.findall(r"^\s+([\w.]+\.[A-Z_]+)", section, re.M))
if requested - allowed:
    fail(f"unexpected permissions: {requested - allowed}")
print("ZTEST PASS requests no permissions of its own:", requested)

open_app()
expect("Ready to set up")
shot("1-home")
need("Set up Work Profile")
shot("2-setup")
need("Start setup")
for step in range(40):
    if work_user() and APP in resumed() and "provision" not in resumed().lower():
        break
    visible = texts()
    if any("Can't set up" in text for text in visible):
        fail("Android refused the setup")
    print("ZTEST setup screen:", visible[:6])
    shot(f"3-android-{step:02d}")
    tap(*SETUP_BUTTONS, scroll=False, timeout=3)
    time.sleep(3)
user = work_user()
if not user:
    fail("no Work Profile was created")
print("ZTEST PASS Work Profile user:", user)
print("ZTEST users:", shell("pm list users").split("\n"))
print("ZTEST owner:", re.findall(r"admin=.*|package=.*zclone.*", shell("dumpsys device_policy"))[:4])

open_app()
expect("Work Profile is on")
shot("4-active")
need("See details")
tap("nothing", timeout=6)
expect("Managed by Z-Clone: Yes")
shot("5-details")

shell(f"pm uninstall --user {user} {TARGET}")


def select_app(package, search):
    open_app()
    need("Apps", scroll=False)
    need("Select apps", scroll=False)
    need("Search apps", scroll=False)
    shell(f"input text {search}")
    time.sleep(2)
    need(package, scroll=False)


select_app(TARGET, "deskclock")
shot("6-select")
open_app()
need("Apps", scroll=False)
expect("Work: Not installed")
shot("7-apps")
store = "".join(re.findall(rf"User {user}:.*", shell("dumpsys package com.android.vending"))[:1])
print("ZTEST store:", store)
adb("logcat", "-c")
need("Add to Work", scroll=False)
if "installed=true" in store:
    # Play Store may close itself on an emulator without an account, so read the launch log.
    time.sleep(5)
    launches = [line for line in adb("logcat", "-d", "-s", "ActivityTaskManager:I").splitlines() if "START u" in line]
    print("ZTEST launches:", launches)
    if not any(f"START u{user} " in line and "dat=market://details" in line for line in launches) \
            and f"u{user} com.android.vending/" not in resumed():
        fail("Play Store page was not requested in the Work Profile")
    print("ZTEST PASS requested the Play Store page in user", user)
else:
    expect("Play Store is not available in the Work Profile")
shot("8-store")

# Stands in for the user tapping Install in Play Store, which needs a Google account.
installed = shell(f"pm install-existing --user {user} {TARGET}")
print("ZTEST install:", installed.strip().split("\n")[0])
if "installed for user" not in installed:
    # Android 16 does not let adb do this, so use an app that both profiles already have.
    open_app()
    need("Apps", scroll=False)
    need("Remove from list", scroll=False)
    TARGET = "com.android.vending"
    select_app(TARGET, "vending")
open_app()
need("Apps", scroll=False)
expect("Work: Installed")
need("Open Work", scroll=False)
expect_resumed(TARGET, user)
open_app()
need("Apps", scroll=False)
need("Open Personal", scroll=False)
expect_resumed(TARGET, 0)

# The home screen: rename the Work copy, then open it by its new name.
open_app()
expect("Press and hold an icon")
shot("9-home")
work_label = [node for node in nodes() if node.get("text") == "Work"]
if not work_label:
    fail("no Work icon on the home screen")
x, y = center(work_label[0])
shell(f"input swipe {x} {y} {x} {y} 1200")
expect("Name this copy")
need("For example: Office, Support", scroll=False)
shell("input text Office")
need("Save", scroll=False)
expect("Office")
shot("9-renamed")
need("Office", scroll=False)
expect_resumed(TARGET, user)

open_app()
need("Settings", scroll=False)
need("Dark", scroll=False)
shot("9-dark")
if int(shell("getprop ro.build.version.sdk")) >= 33:
    need("Bengali")
    expect("ভাষা")
    shot("10-bengali")
print("ZTEST ALL PASSED")
