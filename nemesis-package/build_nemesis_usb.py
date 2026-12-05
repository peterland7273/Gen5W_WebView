#!/usr/bin/env python3
import argparse
import os
import shutil
import sys
import zipfile


def main():
    parser = argparse.ArgumentParser(description="Build NEMESIS USB install package from an APK")
    parser.add_argument("apk_path", help="빌드되었거나 다운로드한 APK 파일 경로")
    parser.add_argument("--id", dest="pkg_id", default="gen5w.browser", help="NEMESIS 패키지 ID (기본: gen5w.browser)")
    parser.add_argument("--name", dest="pkg_name", default="Gen5W Browser", help="표시 이름")
    parser.add_argument("--version", dest="pkg_version", default="1.0.0", help="패키지 버전 (숫자.숫자.숫자)")
    parser.add_argument("--package", dest="android_pkg", default="com.gen5w.browser", help="Android 패키지명")
    parser.add_argument("--component", dest="component", default="com.gen5w.browser/com.gen5w.browser.MainActivity", help="실행할 Activity (package/class)")
    parser.add_argument("--short-desc", dest="short_desc", default="GeckoView 118 Web Browser for Gen5W", help="한 줄 설명 (64자 이하)")
    args = parser.parse_args()

    apk_path = os.path.abspath(args.apk_path)
    if not os.path.isfile(apk_path):
        print(f"오류: APK 파일을 찾을 수 없습니다 -> {apk_path}")
        sys.exit(1)

    script_dir = os.path.dirname(os.path.abspath(__file__))
    pkg_src = os.path.join(script_dir, "package-src")
    app_dir = os.path.join(pkg_src, "app")
    os.makedirs(app_dir, exist_ok=True)

    apk_filename = "Browser.apk"
    shutil.copy2(apk_path, os.path.join(app_dir, apk_filename))

    nemesis_data_lines = [
        "[nemesis]",
        "version=1.2",
        f"id={args.pkg_id}",
        f"name={args.pkg_name}",
        "type=application",
        f"package-version={args.pkg_version}",
        f"short-desc={args.short_desc[:64]}",
        "os=*S5W_M*",
        "models=*",
        "",
        "[app.0]",
        "kind=apk",
        f"path=app/{apk_filename}",
    ]
    if args.android_pkg:
        nemesis_data_lines.append(f"package={args.android_pkg}")
    if args.component:
        nemesis_data_lines.append(f"component={args.component}")

    with open(os.path.join(pkg_src, "NEMESIS.data"), "w", encoding="utf-8", newline="\n") as f:
        f.write("\n".join(nemesis_data_lines) + "\n")

    usb_ready = os.path.join(os.path.dirname(script_dir), "usb-ready")
    packages_dir = os.path.join(usb_ready, "packages")
    os.makedirs(packages_dir, exist_ok=True)

    zip_name = f"{args.pkg_id}.zip"
    pkg_zip_path = os.path.join(packages_dir, zip_name)
    with zipfile.ZipFile(pkg_zip_path, "w", zipfile.ZIP_DEFLATED) as zf:
        for root, _, filenames in os.walk(pkg_src):
            for fname in filenames:
                full_path = os.path.join(root, fname)
                rel_path = os.path.relpath(full_path, pkg_src)
                zf.write(full_path, rel_path)

    usb_nemesis_data = os.path.join(usb_ready, "NEMESIS.data")
    with open(usb_nemesis_data, "w", encoding="utf-8", newline="\n") as f:
        f.write(f"[nemesis]\nversion=1.0\ntype=install\npath=packages/{zip_name}\n")

    print("완료! 아래 usb-ready 폴더 안의 파일들을 FAT32/exFAT USB 루트에 복사하세요:")
    print(f"  - {usb_nemesis_data}")
    print(f"  - {pkg_zip_path}")


if __name__ == "__main__":
    main()
