"""Offline regression tests for the automatic signed-release gate."""
import json
import os
import subprocess
import sys
import tempfile
import unittest
from pathlib import Path

from meld_connect_release_guard import newest_release, read_version


class ReleaseGuardTest(unittest.TestCase):
    def decision(self, version, pages):
        with tempfile.TemporaryDirectory() as directory:
            root = Path(directory)
            props = root / "gradle.properties"
            releases = root / "releases.json"
            output = root / "output"
            props.write_text(f"appVersion={version}+meld-connect\n")
            releases.write_text(json.dumps(pages))
            subprocess.run(
                [sys.executable, str(Path(__file__).with_name("meld_connect_release_guard.py")), str(props), str(releases)],
                env={**os.environ, "GITHUB_OUTPUT": str(output)},
                check=True,
                capture_output=True,
            )
            return dict(line.split("=", 1) for line in output.read_text().splitlines())

    def test_new_version_is_built(self):
        old = [[{"tag_name": "meld-connect-v0.1.0", "draft": True}]]
        self.assertEqual(self.decision("0.1.1", old), {"proceed": "true", "version": "0.1.1"})

    def test_same_version_draft_and_published_release_are_skipped(self):
        for draft in (True, False):
            with self.subTest(draft=draft):
                self.assertEqual(self.decision("0.1.1", [[{"tag_name": "meld-connect-v0.1.1", "draft": draft}]])["proceed"], "false")

    def test_older_version_is_skipped(self):
        self.assertEqual(self.decision("0.9.9", [[{"tag_name": "meld-connect-v0.10.0"}]])["proceed"], "false")

    def test_upstream_versions_and_other_tags_are_ignored(self):
        pages = [[{"tag_name": "v99.0.0"}, {"tag_name": "nightly"}], [{"tag_name": "meld-connect-v0.1.0"}]]
        self.assertEqual(newest_release(pages), (0, 1, 0))
        self.assertEqual(self.decision("0.1.1", pages)["proceed"], "true")

    def test_no_releases(self):
        self.assertEqual(self.decision("0.1.0", [[]])["proceed"], "true")

    def test_invalid_or_duplicate_app_version_fails_closed(self):
        for props in ("", "appVersion=0.1.1", "appVersion=00.1.1+meld-connect", "appVersion=0.1.1+meld-connect\nappVersion=0.2.0+meld-connect"):
            with self.subTest(props=props), self.assertRaises(ValueError):
                read_version(props)


if __name__ == "__main__":
    unittest.main()
