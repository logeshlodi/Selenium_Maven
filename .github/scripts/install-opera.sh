#!/usr/bin/env bash
# Installs Opera (stable) and the operadriver made for it, for the Opera lesson
# (classic.desiredCapabilitiesExamples.operaIncognitoExamples) on Ubuntu CI runners.
#
# 1. Opera from Opera's own apt repository (deb.opera.com).
# 2. operadriver from github.com/operasoftware/operachromiumdriver/releases: each release says
#    which Opera it is for ("OperaDriver binaries for Opera one 142"); take the one for this Opera.
# 3. If no operadriver exists yet for the newest Opera (Opera ships first, the driver follows),
#    install the newest Opera that has one, from Opera's archive (get.opera.com/pub/opera/desktop).
#
# Writes OPERA_BINARY and OPERA_DRIVER to $GITHUB_ENV (or prints them when run elsewhere).
set -euo pipefail

work="$(mktemp -d)"
api="https://api.github.com/repos/operasoftware/operachromiumdriver/releases?per_page=30"
auth=()
if [ -n "${GH_TOKEN:-}" ]; then auth=(-H "Authorization: Bearer ${GH_TOKEN}"); fi

echo "::group::Install Opera from deb.opera.com"
curl -fsSL https://deb.opera.com/archive.key | sudo gpg --dearmor --yes -o /usr/share/keyrings/opera-browser.gpg
echo "deb [signed-by=/usr/share/keyrings/opera-browser.gpg] https://deb.opera.com/opera-stable/ stable non-free" \
  | sudo tee /etc/apt/sources.list.d/opera-stable.list > /dev/null
# The package asks whether to add its own repository entry; we already did.
echo "opera-stable opera-stable/add-deb-source boolean false" | sudo debconf-set-selections
sudo apt-get update -q
# gsettings-desktop-schemas: Opera reads GNOME's wallpaper setting at start and aborts
# ("Settings schema 'org.gnome.desktop.background' is not installed") on a server without it.
sudo DEBIAN_FRONTEND=noninteractive apt-get install -y -q opera-stable gsettings-desktop-schemas
echo "::endgroup::"

opera_major() { opera --version 2>/dev/null | grep -oE '[0-9]+' | head -1; }
major="$(opera_major)"
echo "Opera $(opera --version) installed (major ${major})"

curl -fsSL "${auth[@]}" "$api" -o "$work/releases.json"
# The release whose notes name this Opera major.
driver_url() {
  jq -r --arg m "$1" '[.[] | select((.body // "") | test("Opera( one)? " + $m + "([^0-9]|$)"; "i"))][0]
    | (.assets // [])[] | select(.name == "operadriver_linux64.zip") | .browser_download_url' "$work/releases.json" | head -1
}
url="$(driver_url "$major")"

if [ -z "$url" ]; then
  newest="$(jq -r '[.[] | (.body // "") | capture("Opera( one)? (?<m>[0-9]+)"; "i") | .m | tonumber] | max' "$work/releases.json")"
  echo "No operadriver for Opera ${major} yet; the newest operadriver is for Opera ${newest}. Installing that Opera from Opera's archive."
  version="$(curl -fsSL https://get.opera.com/pub/opera/desktop/ | grep -oE "href=\"${newest}\.[0-9.]+/\"" \
    | grep -oE "${newest}\.[0-9.]+[0-9]" | sort -V | tail -1)"
  [ -n "$version" ] || { echo "Opera ${newest} is not in get.opera.com/pub/opera/desktop"; exit 1; }
  curl -fsSL -o "$work/opera.deb" "https://get.opera.com/pub/opera/desktop/${version}/linux/opera-stable_${version}_amd64.deb"
  sudo DEBIAN_FRONTEND=noninteractive apt-get install -y -q --allow-downgrades "$work/opera.deb"
  major="$(opera_major)"
  echo "Opera $(opera --version) installed instead"
  url="$(driver_url "$major")"
fi
[ -n "$url" ] || { echo "No operadriver release for Opera ${major}"; exit 1; }

echo "operadriver: $url"
curl -fsSL -o "$work/operadriver.zip" "$url"
mkdir -p "$HOME/operadriver"
unzip -q -o -j "$work/operadriver.zip" -d "$HOME/operadriver"
chmod +x "$HOME/operadriver/operadriver"
"$HOME/operadriver/operadriver" --version

binary="$(readlink -f "$(command -v opera)")"

# Opera's sandbox helper must belong to root with the setuid bit, as Chrome's does; on the runner image
# it can arrive without it, and Opera then exits at start. Ubuntu 24.04 also blocks unprivileged user
# namespaces for programs without an AppArmor profile (Opera ships none); allow them again.
for helper in "$(dirname "$binary")"/opera_sandbox "$(dirname "$binary")"/*sandbox*; do
  if [ -f "$helper" ]; then sudo chown root:root "$helper" && sudo chmod 4755 "$helper" && ls -l "$helper"; fi
done
sudo sysctl -w kernel.apparmor_restrict_unprivileged_userns=0 > /dev/null || true

echo "::group::Opera smoke test (headless, prints the page title)"
timeout 60 "$binary" --headless=new --no-first-run --disable-gpu --user-data-dir="$work/profile" \
  --dump-dom "data:text/html,<title>opera-ok</title>" 2>&1 | tail -20 || true
echo "::endgroup::"
if [ -n "${GITHUB_ENV:-}" ]; then
  { echo "OPERA_BINARY=$binary"; echo "OPERA_DRIVER=$HOME/operadriver/operadriver"; } >> "$GITHUB_ENV"
fi
echo "OPERA_BINARY=$binary"
echo "OPERA_DRIVER=$HOME/operadriver/operadriver"
