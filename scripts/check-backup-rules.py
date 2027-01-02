#!/usr/bin/env python3
"""Validate Whereis backup exclusions and run benign synthetic negatives."""

from __future__ import annotations

import argparse
import sys
import xml.etree.ElementTree as ET
from pathlib import Path
from typing import Callable


ANDROID = "http://schemas.android.com/apk/res/android"
DOMAINS = {
    "root",
    "file",
    "database",
    "sharedpref",
    "external",
    "device_root",
    "device_file",
    "device_database",
    "device_sharedpref",
}
EXPECTED = {(domain, ".") for domain in DOMAINS}
ROOT = Path(__file__).resolve().parents[1]


def fail(message: str) -> None:
    raise ValueError(message)


def parse_xml(source: str, label: str) -> ET.Element:
    try:
        return ET.fromstring(source)
    except ET.ParseError as error:
        fail(f"{label}: XML inválido: {error}")


def validate_exclusions(root: ET.Element, label: str) -> None:
    exclusions: set[tuple[str, str]] = set()
    for child in root:
        if child.tag != "exclude":
            fail(f"{label}: elemento no permitido: {child.tag}")
        if set(child.attrib) != {"domain", "path"}:
            fail(f"{label}: atributos de exclusión inesperados")
        item = (child.attrib["domain"], child.attrib["path"])
        if item in exclusions:
            fail(f"{label}: exclusión duplicada: {item}")
        exclusions.add(item)
    if exclusions != EXPECTED:
        missing = sorted(EXPECTED - exclusions)
        extra = sorted(exclusions - EXPECTED)
        fail(f"{label}: cobertura incorrecta; faltan={missing}, sobran={extra}")


def validate_legacy(source: str) -> None:
    root = parse_xml(source, "backup_rules.xml")
    if root.tag != "full-backup-content" or root.attrib:
        fail("backup_rules.xml: raíz o atributos inesperados")
    validate_exclusions(root, "backup_rules.xml")


def validate_extraction(source: str) -> None:
    root = parse_xml(source, "data_extraction_rules.xml")
    if root.tag != "data-extraction-rules" or root.attrib:
        fail("data_extraction_rules.xml: raíz o atributos inesperados")
    if [child.tag for child in root] != ["cloud-backup", "device-transfer"]:
        fail("data_extraction_rules.xml: se requieren cloud-backup y device-transfer")
    for section in root:
        if section.attrib:
            fail(f"{section.tag}: atributos inesperados")
        validate_exclusions(section, section.tag)


def validate_manifest(source: str) -> None:
    root = parse_xml(source, "AndroidManifest.xml")
    if root.tag != "manifest":
        fail("AndroidManifest.xml: raíz inesperada")
    if any(child.tag in {"uses-permission", "uses-permission-sdk-23", "uses-permission-sdk-m"} for child in root):
        fail("AndroidManifest.xml: se encontró un permiso")
    applications = root.findall("application")
    if len(applications) != 1:
        fail("AndroidManifest.xml: se requiere una sola application")
    app = applications[0]
    if app.get(f"{{{ANDROID}}}allowBackup") != "false":
        fail("AndroidManifest.xml: allowBackup debe permanecer en false")
    if app.get(f"{{{ANDROID}}}fullBackupContent") != "@xml/backup_rules":
        fail("AndroidManifest.xml: referencia fullBackupContent incorrecta")
    if app.get(f"{{{ANDROID}}}dataExtractionRules") != "@xml/data_extraction_rules":
        fail("AndroidManifest.xml: referencia dataExtractionRules incorrecta")
    components = [child.tag for child in app if child.tag in {"activity", "service", "receiver", "provider"}]
    if components != ["activity"]:
        fail(f"AndroidManifest.xml: componentes inesperados: {components}")


def expect_rejected(label: str, action: Callable[[], None]) -> None:
    try:
        action()
    except ValueError:
        return
    raise AssertionError(f"el negativo sintético fue aceptado: {label}")


def main() -> int:
    parser = argparse.ArgumentParser(description=__doc__)
    parser.add_argument("--manifest", type=Path, default=ROOT / "app/src/main/AndroidManifest.xml")
    args = parser.parse_args()
    manifest_path = args.manifest
    legacy_path = ROOT / "app/src/main/res/xml/backup_rules.xml"
    extraction_path = ROOT / "app/src/main/res/xml/data_extraction_rules.xml"

    try:
        manifest = manifest_path.read_text(encoding="utf-8")
        legacy = legacy_path.read_text(encoding="utf-8")
        extraction = extraction_path.read_text(encoding="utf-8")
        validate_manifest(manifest)
        validate_legacy(legacy)
        validate_extraction(extraction)

        expect_rejected("XML sintético mal formado", lambda: parse_xml("<full-backup-content>", "synthetic"))
        expect_rejected(
            "exclusión legacy omitida",
            lambda: validate_legacy(legacy.replace('    <exclude domain="file" path="." />\n', "", 1)),
        )
        expect_rejected(
            "sección device-transfer omitida",
            lambda: validate_extraction(extraction.replace(extraction[extraction.index("    <device-transfer>"):extraction.index("    </device-transfer>") + len("    </device-transfer>\n")], "", 1)),
        )
        expect_rejected(
            "referencia del manifiesto omitida",
            lambda: validate_manifest(manifest.replace('        android:dataExtractionRules="@xml/data_extraction_rules"\n', "", 1)),
        )
    except (OSError, UnicodeError, ValueError, AssertionError) as error:
        print(f"FAIL: {error}", file=sys.stderr)
        return 1

    print(
        "PASS: manifiesto y 9 dominios excluidos; cloud-backup y device-transfer; "
        "4 negativos sintéticos rechazados"
    )
    return 0


if __name__ == "__main__":
    raise SystemExit(main())
