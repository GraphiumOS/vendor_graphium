#
# GraphiumOS common product configuration.
#
# Inherited by every product through build/make/target/product/aosp_product.mk
# (emulator, Pixels such as frankel, and any other device), so devices don't
# need to include anything themselves.
#

# Default dialer and SMS app: the GraphiumOS apps below.
PRODUCT_PACKAGES += \
    GraphiumFrameworkOverlay \
    GraphiumTelecomOverlay

# The GraphiumOS wallpapers in Wallpaper & style (the default one is set by the overlay above)
PRODUCT_PACKAGES += \
    GraphiumWallpapers

# GraphiumOS independently updatable apps (/product + /system_ext, per-app signing keys in keys/apps/).
# Registered in vendor/graphium/config/app_updates.conf and updated via GraphiumAppStore
# (fork of GrapheneOS/AppStore supporting both GrapheneOS and GraphiumOS repositories).
# They replace the prebuilts in vendor/graphium/prebuilt/apps (G_*), which they override.
PRODUCT_PACKAGES += \
    GraphiumAppStore \
    Gcalculator \
    Gcalendar \
    Gclock \
    Gcontacts \
    Gdialer \
    Gdocumentui \
    Ggallery \
    Gmessages \
    Gmusicplayer \
    Gnotes \
    Grecorder \
    Gtasks \
    Gwidgets \
    MediaPlayer

# GraphiumOS OS-coupled /system_ext apps (platform-signed; updated via OS OTA):
# - Gterminal: talks to termd (/dev/socket/termd) under platform_app_all SELinux policy.
# - Firewall: sharedUserId="android.uid.system".
# - AutomationApp: uses custom android.app.automation framework service.
PRODUCT_PACKAGES += \
    Gterminal \
    Firewall

# AutomationApp needs the Automation framework service (android.app.automation)
# in frameworks/base. Only include it when the framework provides it, so that
# builds from frameworks/base branches without it don't fail.
ifneq ($(wildcard frameworks/base/core/java/android/app/automation/AutomationManager.java),)
PRODUCT_PACKAGES += \
    AutomationApp
endif

# Release notes for the "What's new" card in Settings (vendor/graphium/whats_new).
PRODUCT_PACKAGES += \
    GraphiumWhatsNew


# Quick Tap: double tap the back of the phone (Settings > System > Gestures > Quick Tap).
# Off until the user turns it on. Set TARGET_SUPPORTS_QUICK_TAP=false to leave it out.
ifneq ($(TARGET_SUPPORTS_QUICK_TAP),false)
PRODUCT_PACKAGES += \
    Gquicktap
endif

# System fonts for Graphium > Extra features > System font (overlay/fonts).
PRODUCT_PACKAGES += \
    GraphiumFontSerif \
    GraphiumFontCondensed \
    GraphiumFontRobotoFlex \
    GraphiumFontSourceSans \
    GraphiumFontMono \
    GraphiumFontCasual

# Progress bar styles for Graphium > Extra features > Looks (overlay/progressbar).
PRODUCT_PACKAGES += \
    GraphiumProgressBarThin \
    GraphiumProgressBarThick \
    GraphiumProgressBarSquare

# Icon packs for Graphium > Extra features > Looks > System icons (overlay/iconpacks).
PRODUCT_PACKAGES += \
    GraphiumIconPackPixelSystemUI

# Hide the launcher icon of the system file picker (DocumentsUI): Gdocumentui is the Files app.
# DocumentsUI itself stays, as other apps need it to pick files.
PRODUCT_PACKAGES += \
    GraphiumDocumentsUIOverlay

# Optional bundled APKs (F-Droid, AuroraStore, Play Services, Play Store).
# Default is true; set INCLUDE_APPS=false to omit them from /sdcard/Download.
# To download the APKs into vendor/graphium/download/, run from the AOSP root:
#   ./script/download-apps.py
INCLUDE_APPS ?= true
ifeq ($(INCLUDE_APPS),true)
ifeq ($(wildcard vendor/graphium/download/*.apk),)
$(error Bundled apps not found in vendor/graphium/download/. Run ./script/download-apps.py to download them, or set INCLUDE_APPS=false to build without bundled apps.)
endif
PRODUCT_PACKAGES += \
    GraphiumBundledApps
endif

# Window blur is on by default (Lunaris blur port)
PRODUCT_SYSTEM_EXT_PROPERTIES += ro.custom.blur.enable=true
# Graphium Glass: this build can blur (the stored graphium_glass_style decides whether it does)
PRODUCT_SYSTEM_EXT_PROPERTIES += ro.graphium.glass.supported=true
