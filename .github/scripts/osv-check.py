# This Source Code Form is subject to the terms of the Mozilla Public License, v. 2.0. If a copy of the MPL was not distributed with this file, You can obtain one at https://mozilla.org/MPL/2.0/.
"""Prüft Abhängigkeiten gegen die OSV-Datenbank (D86, docs/12-sicherheit.md).

Eingaben: Ausgaben von `gradle dependencies`/`buildEnvironment` (Textbäume) und `Gemfile.lock`.
Schickt nur Paketnamen und Versionen an https://api.osv.dev. Exit-Code 1, sobald etwas gefunden wird.

Aufruf: python3 .github/scripts/osv-check.py --gradle runtime.txt --gradle buildenv.txt --gemfile Gemfile.lock
"""

import argparse
import json
import re
import sys
import urllib.request

OSV_BATCH = "https://api.osv.dev/v1/querybatch"
OSV_VULN = "https://api.osv.dev/v1/vulns/"
COORDINATE = re.compile(r"([\w.\-]+):([\w.\-]+):([\w.\-]+)(?: -> ([\w.\-]+))?")
GEM = re.compile(r"^    ([\w\-]+) \(([\d.]+)(?:-[^)]*)?\)$", re.M)


def gradle_packages(path):
    found = set()
    with open(path, encoding="utf-8", errors="replace") as tree:
        for line in tree:
            if "project :" in line:
                continue
            match = COORDINATE.search(line)
            if match:
                found.add(("Maven", f"{match.group(1)}:{match.group(2)}", match.group(4) or match.group(3)))
    return found


def gem_packages(path):
    with open(path, encoding="utf-8") as lock:
        specs = lock.read().split("PLATFORMS")[0]
    return {("RubyGems", name, version) for name, version in GEM.findall(specs)}


def post(url, payload):
    request = urllib.request.Request(url, data=json.dumps(payload).encode(), headers={"Content-Type": "application/json"})
    with urllib.request.urlopen(request, timeout=90) as response:
        return json.load(response)


def describe(vuln_id):
    with urllib.request.urlopen(OSV_VULN + vuln_id, timeout=60) as response:
        vuln = json.load(response)
    fixed = sorted({
        event["fixed"]
        for affected in vuln.get("affected", [])
        for version_range in affected.get("ranges", [])
        for event in version_range.get("events", [])
        if "fixed" in event
    })
    severity = vuln.get("database_specific", {}).get("severity", "?")
    aliases = ", ".join(vuln.get("aliases", []))
    return f"{vuln_id} ({aliases}) {severity}: {vuln.get('summary', '')} – behoben in {', '.join(fixed) or '?'}"


def main():
    parser = argparse.ArgumentParser()
    parser.add_argument("--gradle", action="append", default=[])
    parser.add_argument("--gemfile", action="append", default=[])
    args = parser.parse_args()

    packages = set()
    for path in args.gradle:
        packages |= gradle_packages(path)
    for path in args.gemfile:
        packages |= gem_packages(path)
    packages = sorted(packages)

    hits = []
    for start in range(0, len(packages), 500):
        chunk = packages[start:start + 500]
        queries = [{"package": {"ecosystem": eco, "name": name}, "version": version} for eco, name, version in chunk]
        results = post(OSV_BATCH, {"queries": queries})["results"]
        hits += [(package, result["vulns"]) for package, result in zip(chunk, results) if result.get("vulns")]

    print(f"Geprüft: {len(packages)} Pakete, betroffen: {len(hits)}")
    for (eco, name, version), vulns in hits:
        print(f"::error::{eco} {name}:{version}")
        for vuln in vulns:
            print(f"    {describe(vuln['id'])}")
    return 1 if hits else 0


if __name__ == "__main__":
    sys.exit(main())
