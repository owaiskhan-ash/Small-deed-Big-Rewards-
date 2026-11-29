#!/bin/bash
# Produces a REAL device binary but no Apple provisioning/signing: not directly installable.
set -euo pipefail
IOS=$(cd "$(dirname "$0")/.." && pwd)
command -v xcodebuild >/dev/null || { echo 'Use a Mac with Xcode installed.' >&2; exit 1; }
work=$(mktemp -d)
trap 'rm -rf "$work"' EXIT
xcodebuild -project "$IOS/SmallDeeds.xcodeproj" -scheme SmallDeeds -configuration Release \
  -sdk iphoneos -destination 'generic/platform=iOS' -derivedDataPath "$work/DerivedData" \
  CODE_SIGNING_ALLOWED=NO CODE_SIGNING_REQUIRED=NO build
app="$work/DerivedData/Build/Products/Release-iphoneos/SmallDeeds.app"
fail() {
  echo "$*" >&2
  if [[ ${GITHUB_ACTIONS:-} == true ]]; then echo "::error::$*"; fi
  exit 1
}
platform=$(/usr/libexec/PlistBuddy -c 'Print :CFBundleSupportedPlatforms:0' "$app/Info.plist")
[[ $platform == iPhoneOS ]] || fail "Unexpected platform: $platform"
[[ -x "$app/SmallDeeds" ]] || fail 'Missing device executable'
[[ -s "$app/Catalog.json" ]] || fail 'Missing bundled catalog'
[[ ! -e "$app/embedded.mobileprovision" ]] || fail 'Refusing to publish a device provisioning profile'
xcrun lipo "$app/SmallDeeds" -verify_arch arm64 || fail 'Device binary does not contain arm64'
mkdir -p "$work/Payload" "$IOS/installers"
ditto --norsrc "$app" "$work/Payload/SmallDeeds.app"
(cd "$work" && COPYFILE_DISABLE=1 /usr/bin/zip -qry "$work/SmallDeeds-for-signing.ipa" Payload)
unzip -tq "$work/SmallDeeds-for-signing.ipa"
mv "$work/SmallDeeds-for-signing.ipa" "$IOS/installers/"
echo 'Created ios/installers/SmallDeeds-for-signing.ipa. Apple signing is still required.'
