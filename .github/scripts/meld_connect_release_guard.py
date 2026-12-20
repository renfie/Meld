"""Decide whether a tested Meld Connect revision needs a new signed draft release."""
import json
import os
import re
import sys
from pathlib import Path

SEMVER = r"(0|[1-9][0-9]*)\.(0|[1-9][0-9]*)\.(0|[1-9][0-9]*)"
RELEASE_TAG = re.compile(r"meld-connect-v" + SEMVER)
APP_VERSION = re.compile(SEMVER + r"\+meld-connect")


def read_version(properties):
    values = [
        line.split("=", 1)[1].strip()
        for line in properties.splitlines()
        if line.startswith("appVersion=")
    ]
    match = APP_VERSION.fullmatch(values[0]) if len(values) == 1 else None
    if match is None:
        raise ValueError("Expected exactly one appVersion=MAJOR.MINOR.PATCH+meld-connect")
    return tuple(map(int, match.groups()))


def newest_release(pages):
    if not isinstance(pages, list) or not all(isinstance(page, list) for page in pages):
        raise ValueError("Expected paginated release lists")
    versions = []
    for page in pages:
        for release in page:
            match = RELEASE_TAG.fullmatch(release["tag_name"])
            if match:
                # Drafts and published releases both reserve this version.
                versions.append(tuple(map(int, match.groups())))
    return max(versions, default=None)


def main():
    version = read_version(Path(sys.argv[1]).read_text(encoding="utf-8"))
    newest = newest_release(json.loads(Path(sys.argv[2]).read_text(encoding="utf-8")))
    version_text = ".".join(map(str, version))
    proceed = newest is None or version > newest
    if proceed:
        print(f"Preparing new signed draft: {version_text}")
    else:
        print(f"Skipping {version_text}: a Meld Connect draft or release already exists at version {'.'.join(map(str, newest))} or newer.")
    with open(os.environ["GITHUB_OUTPUT"], "a", encoding="utf-8") as output:
        output.write(f"proceed={str(proceed).lower()}\nversion={version_text}\n")


if __name__ == "__main__":
    main()
