#!/usr/bin/env python3
"""Build the static GitHub Pages site into site-build/.

Copies site/* and renders the privacy policy from its single source of truth,
app/src/main/assets/privacy_policy.md (the same file the app bundles). Also fails if the
docs/PRIVACY_POLICY.md copy has drifted from that file. Standard library only.
"""
import html
import pathlib
import re
import shutil
import sys

ROOT = pathlib.Path(__file__).resolve().parent.parent
SRC = ROOT / "app/src/main/assets/privacy_policy.md"
DOC_COPY = ROOT / "docs/PRIVACY_POLICY.md"
SITE = ROOT / "site"
OUT = ROOT / "site-build"


def inline(text: str) -> str:
    t = html.escape(text, quote=False)
    t = re.sub(r"\*\*(.+?)\*\*", r"<strong>\1</strong>", t)
    t = re.sub(r"\x60(.+?)\x60", r"<code>\1</code>", t)
    t = re.sub(r"\[(.+?)\]\((https?://[^)\s]+)\)", r'<a href="\2">\1</a>', t)
    t = re.sub(
        r"(?<![\"'>@\w])([A-Za-z0-9._%+-]+@[A-Za-z0-9.-]+\.[A-Za-z]{2,})",
        r'<a href="mailto:\1">\1</a>',
        t,
    )
    return t


def render(md: str) -> str:
    out, para, state = [], [], {"list": False}

    def flush_para():
        if para:
            out.append("<p>" + " ".join(para) + "</p>")
            para.clear()

    def close_list():
        if state["list"]:
            out.append("</ul>")
            state["list"] = False

    for raw in md.splitlines():
        line = raw.rstrip()
        if not line.strip():
            flush_para()
            close_list()
        elif line.startswith("# "):
            flush_para()
            close_list()
            out.append("<h1>" + inline(line[2:]) + "</h1>")
        elif line.startswith("## "):
            flush_para()
            close_list()
            out.append("<h2>" + inline(line[3:]) + "</h2>")
        elif line.startswith("- "):
            flush_para()
            if not state["list"]:
                out.append("<ul>")
                state["list"] = True
            out.append("<li>" + inline(line[2:]) + "</li>")
        else:
            close_list()
            if line.startswith(("Last updated:", "App:", "Developer:", "Contact:")):
                flush_para()
                out.append('<p class="meta">' + inline(line) + "</p>")
            else:
                para.append(inline(line))
    flush_para()
    close_list()
    return "\n".join(out)


def main() -> int:
    md = SRC.read_text(encoding="utf-8")
    if DOC_COPY.read_text(encoding="utf-8") != md:
        print("docs/PRIVACY_POLICY.md differs from app/src/main/assets/privacy_policy.md", file=sys.stderr)
        return 1
    if OUT.exists():
        shutil.rmtree(OUT)
    shutil.copytree(SITE, OUT)
    page = (SITE / "policy-template.html").read_text(encoding="utf-8")
    (OUT / "policy-template.html").unlink()
    (OUT / "privacy-policy.html").write_text(page.replace("{{CONTENT}}", render(md)), encoding="utf-8")
    (OUT / ".nojekyll").write_text("", encoding="utf-8")
    print("site-build/ ready:", ", ".join(sorted(p.name for p in OUT.iterdir())))
    return 0


if __name__ == "__main__":
    sys.exit(main())
