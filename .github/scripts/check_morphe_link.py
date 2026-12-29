#!/usr/bin/env python3
"""Verify api.morphe.software resolves an IMA version directly to GitHub or Uptodown."""

import subprocess
import sys
from urllib.parse import urljoin, urlparse


def is_direct_location(location: str, expected_version: str) -> bool:
    trimmed = location.strip()
    if not trimmed:
        return False
    low = trimmed.lower()
    if "web-search-fallback" in low or "google.com" in low:
        return False
    parsed = urlparse(trimmed)
    if parsed.scheme.lower() != "https" or not parsed.hostname:
        return False
    host = parsed.hostname.lower()
    if host == "uptodown.com" or host.endswith(".uptodown.com"):
        return parsed.path.rstrip("/").endswith("-x")
    if host == "github.com":
        segs = [s for s in parsed.path.split("/") if s]
        if len(segs) < 2:
            return False
        if segs[0].lower() != "hunter-pkg":
            return False
        if segs[1].lower() not in ("revera-aa", "ima-music"):
            return False
        if len(segs) >= 5 and segs[2].lower() == "releases" and segs[3].lower() == "tag":
            return segs[4].lstrip("vV") == expected_version
        return True
    return False


def head_hop(url: str):
    host = (urlparse(url).hostname or "").lower()
    cmd = [
        "curl", "-sS", "-I", "--max-time", "15",
        "-H", "Cache-Control: no-cache",
        "-H", "Pragma: no-cache",
    ]
    if host == "api.morphe.software":
        cmd += ["-A", "Morphe"]
    cmd.append(url)
    res = subprocess.run(cmd, capture_output=True, text=True, check=False)
    if res.returncode != 0:
        return None, None
    status = None
    location = None
    for line in res.stdout.splitlines():
        s = line.strip()
        if not s:
            continue
        if s.upper().startswith("HTTP/"):
            parts = s.split()
            if len(parts) >= 2 and parts[1].isdigit():
                status = int(parts[1])
                location = None
        elif s.lower().startswith("location:"):
            location = s.split(":", 1)[1].strip()
    if status is not None and 300 <= status <= 399 and location:
        return status, urljoin(url, location)
    return status, None


def check_abi(version: str, abi: str) -> bool:
    current = f"https://api.morphe.software/v2/web-search/app.revera.aa~{version}~{abi}"
    hops = 0
    for _ in range(6):
        status, nxt = head_hop(current)
        if nxt is None:
            ok = hops > 0 and status is not None and 200 <= status < 400 and is_direct_location(current, version)
            print(f"[{abi}] final={current} (status={status}, hops={hops}) -> {'OK' if ok else 'BLOCKED'}")
            return ok
        nxt_host = (urlparse(nxt).hostname or "").lower()
        if nxt_host == "google.com" or nxt_host.endswith(".google.com"):
            print(f"[{abi}] blocked google redirect: {nxt}")
            return False
        current = nxt
        hops += 1
    print(f"[{abi}] exceeded redirect limit at {current}")
    return False


def main() -> int:
    if len(sys.argv) != 2:
        print("Usage: check_morphe_link.py <version>", file=sys.stderr)
        return 2
    version = sys.argv[1].strip().lstrip("vV")
    if not version:
        print("Empty version", file=sys.stderr)
        return 2
    ok = all(check_abi(version, abi) for abi in ("arm64-v8a", "armeabi-v7a"))
    return 0 if ok else 1


if __name__ == "__main__":
    sys.exit(main())
