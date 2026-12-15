# GraphiumOS feature index

Issue numbers are GrapheneOS/os-issue-tracker. Status as of 2026-12-07.
Nothing here has been run on a device yet (phase 7 of the plan).

Status key: **done** = in the tree and committed; **partial** = some of the issue
is done; **pending** = not started. Evidence is a commit or file, so a row can be
re-checked. `graphene_feature_audit.txt` in the tree root is the working audit.

## Privacy and Scopes

| Feature | Issues | Repos | Status |
|---|---|---|---|
| Approximate location only (per app) | #7817 | frameworks/base, Settings | done |
| Play Integrity default block | #7751 | frameworks/base, Settings | done |
| Clear data resets Network and Sensors permissions | #7150 | frameworks/base | done |
| Per-app ANDROID_ID | #395 | frameworks/base | done |
| Calendar Scopes | #4801 | frameworks/base, Permission, Settings | done |
| SMS Scopes | #2624 | frameworks/base, Permission, Settings | done |
| Location Scopes | #4075 | frameworks/base, Permission, Settings | done |
| Contact Scopes: all numbers and emails, create contacts | #2205 #3424 | frameworks/base, Permission | done |
| Call Log Scopes | none recorded | frameworks/base, Permission, Settings | done |
| Account access page | #2244 | Settings | done |
| Scopes page in Settings > Privacy | none recorded | Settings | done |
| Single number or email in a contact scope label | #7366 | | pending (needs design) |
| App-visibility scopes | #2197 | | pending (issue has only a title) |

## Anti-fingerprinting

| Feature | Issues | Repos | Status |
|---|---|---|---|
| Battery state spoofing | #7934 | frameworks/base, Settings | done |
| Per-app time zone, any zone (Settings.Secure.APP_TIME_ZONES) | #5726 | frameworks/base, Settings | done |
| Install-source spoofing | #5409 | frameworks/base, Settings | done |

## Sensors, permissions and indicators

| Feature | Issues | Repos | Status |
|---|---|---|---|
| Wake lock permission | #5505 | frameworks/base, Permission | done |
| Wake lock indicator ("Keeping awake") | #5506 | frameworks/base | done |
| NFC permission | #5768 | frameworks/base, Permission | partial (UWB not done) |
| Sensors off switch and tile | #2136 | frameworks/base, Settings | done |
| Sensors permission indicator | #5728 | frameworks/base | done |
| Sensors permission: only while using the app | #5293 | frameworks/base, Permission | done (48b92a6d4d78, 1794ccbfb0) |

## Security and lockdown

| Feature | Issues | Repos | Status |
|---|---|---|---|
| Double-press power: flashlight, lockdown, with options | #8956 #9035 | frameworks/base, Settings | done |
| Lockdown mode lock screen text, status bar icon, tile | none recorded | frameworks/base | done |
| USB-C port tile | #7615 | frameworks/base | done |
| USB-C port auto-revert timer | #4156 | frameworks/base, Settings | done |
| USB-C protection reminder (hourly while fully enabled) | #7500 | frameworks/base | done (dd04d5991214) |
| Double-press power: profile selector action | #7835 | frameworks/base, Settings | done (5268ab28b233) |
| Quick Settings off on the lock screen | #4995 | frameworks/base, Settings | done (9a41fbb83ecf) |
| Auto-reboot after 10 hours | #8473 #2153 | Settings | done (75466e9d93b) |

## Quick Settings and display

| Feature | Issues | Repos | Status |
|---|---|---|---|
| USB and Bluetooth tethering tiles | #7379 #7380 | frameworks/base | done |
| Data SIM tile | #8930 | frameworks/base | done |
| Charge to 100% tile, charging optimization improvements | #6903 #4624 #7402 #4715 #5811 | frameworks/base | done (these were wrongly listed as pending) |
| Extra dim up to 97% | #6918 | frameworks/base | done |
| Screen timeouts of 45 min, 1 h, 2 h | #5663 | Settings | done (75466e9d93b) |
| Internet speed indicator in the status bar | none recorded | frameworks/base, Settings | done (f5e8eb84bc84) |
| Adaptive brightness "A" switch beside the slider | #5294 | frameworks/base | partial (switch, not a tile) |

## Automation

| Feature | Issues | Repos | Status |
|---|---|---|---|
| Automation framework service and scenarios | none recorded | frameworks/base | done |
| Triggers: time, contact, Bluetooth, Wi-Fi, call ongoing, battery charged to | none recorded | frameworks/base | done |

## Graphium apps

| Feature | Issues | Repo | Status |
|---|---|---|---|
| Gdialer, Gmessages, Gclock, Gcontacts, Gcalculator, Gfiles as Soong apps | none | packages/apps/G* | done |
| Call recording with the BCR engine, recordings list, search, share | #7205 | Gdialer, BasicCallRecorder | done |
| Number blocking | #8629 #2428 | Gdialer, Gcontacts | done (verify UI) |
| Call history per number | #5423 | Gdialer | done (verify UI) |
| Dark mode in clock and calculator | #9154 #5449 | Gclock, Gcalculator | done |
| Alarm "Silence after" | #5148 | Gclock | done |
| Skip the next day of a repeating alarm | #8653 #5219 | Gclock | partial (alarm for another day not done) |

## Settings homepage

| Feature | Issues | Repos | Status |
|---|---|---|---|
| What's new card and release notes | #9123 | Settings, vendor/graphium/whats_new | partial (card exists, not after-update screen) |
| Avatar color per profile | #9217 | Settings | done |
| Profile order, move up/down and drag | #5943 | frameworks/base, Settings | done (1e0e910ef85e, 90c1bb2457b) |

## Added in the overnight session (uncommitted, compiled only, not run on a device)

| Feature | Issues | Repos | Status |
|---|---|---|---|
| Graphium hub page in Settings (top-level entry, links to Scopes, Privacy, Security, power button, Automation) | none | Settings | done |
| Double-press power: audio recording action with save folder, quality, max size, max length | none (user request) | frameworks/base (GestureLauncherService, SystemUI AudioRecordService), Settings | done |
| Hide the gesture bar (Settings > Display) | #2760 | SystemUI NavigationHandle, Settings | done |
| Hide the status bar clock (Settings > Display) | #5794 (clock only, not the lock screen) | SystemUI Clock, Settings | partial |
| Hide the recording indicator per app (App info) | #5841 | SystemUI AppOpsPrivacyItemMonitor, Settings | done |
| Adaptive brightness Quick Settings tile (`auto_brightness`) | #5294 | SystemUI | done |
| Calculator Quick Settings tile | #8787 | Gcalculator | done |
| eSIM management shown on every supported device, regardless of country | #9211 | Settings | done |
| Voicemail notification in Gdialer | #7745 | Gdialer | done (notification only, no visual voicemail) |
| Alarm for another day, turn off for one day | #8653 #5219 | Gclock | done (found already in the tree) |
| Default recording filename has the call direction | #8329 | BasicCallRecorder, Gdialer | done (found already in the tree) |
| Bluetooth-enabled indicator | #6658 | SystemUI | done (found already in the tree) |
| Scramble the PIN keypad again after a wrong PIN (switch in Screen lock) | #5995 | SystemUI keyguard, Settings | done (not built yet when written) |
| Stop apps controlling the screen brightness (switch in Display) | #7031 | frameworks/base wm (RootWindowContainer, WindowManagerService), Settings | done |
| Finer media volume steps: 30 instead of 15 (`config_audio_music_vol_steps`) | #3803 | frameworks/base AudioService, core/res | done, risky: check volume on the emulator, old saved media volumes will be half as loud |
| Hotspot Quick Settings tile for secondary users | #8123 | SystemUI HotspotControllerImpl | done |
| Delete the notification history in lockdown mode and/or after a reboot (Settings > Notifications) | #7637 | frameworks/base notification (NotificationHistoryManager, NotificationManagerService), Settings | done (the history on/off toggle #7302 already exists in AOSP) |
| Per-app: don't tell the app that Advanced Protection is on (App info; system apps always see the real state) | #5736 | frameworks/base AdvancedProtectionService, Settings | done (default is unchanged: apps are told) |
| Delete unused users after 7/30/90/180 days (Settings > Multiple users, owner only, off by default; never the owner, admins, the current or main user) | #6544 | frameworks/base UserManagerService, Settings | done |

## Pending

The pending items are in `graphene_feature_audit.txt` under "SMALL MODIFICATION NEEDED",
"SHOULD BE ADDED" and "STILL OPEN FROM EARLIER PLAN". Items that this index found
to be done are moved above.
