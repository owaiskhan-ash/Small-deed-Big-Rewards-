#!/bin/bash
# Local Mac only. Xcode uses the account and signing identity in your keychain.
set -euo pipefail
umask 077
if [[ $# != 2 ]]; then
  echo 'Usage: export-device-ipa.sh APPLE_TEAM_ID REGISTERED_BUNDLE_ID' >&2
  exit 2
fi
command -v xcodebuild >/dev/null || { echo 'Use a Mac with Xcode 16+ installed.' >&2; exit 1; }
team=$1
bundle=$2
IOS=$(cd "$(dirname "$0")/.." && pwd)
work=$(mktemp -d)
trap 'rm -rf "$work"' EXIT
archive="$work/SmallDeeds.xcarchive"
xcodebuild -project "$IOS/SmallDeeds.xcodeproj" -scheme SmallDeeds -configuration Release \
  -destination 'generic/platform=iOS' -archivePath "$archive" -allowProvisioningUpdates \
  DEVELOPMENT_TEAM="$team" PRODUCT_BUNDLE_IDENTIFIER="$bundle" archive
python3 - "$work/ExportOptions.plist" "$team" <<'PY'
import plistlib, sys
with open(sys.argv[1], 'wb') as out:
    plistlib.dump(dict(method='release-testing', destination='export', signingStyle='automatic', teamID=sys.argv[2]), out)
PY
xcodebuild -exportArchive -archivePath "$archive" -exportOptionsPlist "$work/ExportOptions.plist" \
  -exportPath "$work/export" -allowProvisioningUpdates
ipa="$work/export/SmallDeeds.ipa"
unzip -q "$ipa" -d "$work/verify"
app="$work/verify/Payload/SmallDeeds.app"
codesign --verify --deep --strict "$app"
security cms -D -i "$app/embedded.mobileprovision" > "$work/profile.plist"
python3 - "$work/profile.plist" "$app/Info.plist" "$team" "$bundle" <<'PY'
import datetime, plistlib, sys
with open(sys.argv[1], 'rb') as f: profile = plistlib.load(f)
with open(sys.argv[2], 'rb') as f: info = plistlib.load(f)
if (sys.argv[3] not in profile['TeamIdentifier'] or not profile.get('ProvisionedDevices')
    or profile['ExpirationDate'].replace(tzinfo=datetime.timezone.utc) <= datetime.datetime.now(datetime.timezone.utc)
    or info['CFBundleIdentifier'] != sys.argv[4] or 'iPhoneOS' not in info['CFBundleSupportedPlatforms']):
    sys.exit('Expected a current registered-device profile for the requested iPhone app and team.')
PY
mkdir -p "$IOS/private-export"
mv "$ipa" "$IOS/private-export/SmallDeeds.ipa"
echo 'Signed installer: ios/private-export/SmallDeeds.ipa (registered devices only; keep private).'
