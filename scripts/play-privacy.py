"""Build the public static policy pages from the Play app's localized text."""
from html import escape
from pathlib import Path
import xml.etree.ElementTree as ET

root = Path(__file__).resolve().parents[1]
languages = {"fr": "Français", "en": "English", "es": "Español", "it": "Italiano"}
out = root / "docs/play/privacy"
out.mkdir(parents=True, exist_ok=True)


def filename(lang):
    return "index.html" if lang == "fr" else lang + ".html"


for lang in languages:
    directory = "values" if lang == "fr" else "values-" + lang
    strings = ET.parse(root / "app/src/play/res" / directory / "privacy.xml").getroot()
    fields = {item.attrib["name"]: item.text for item in strings}
    title = escape(fields["privacy_title"])
    intro, *body, contact = fields["privacy_body"].split(r"\n\n")
    assert contact == "https://github.com/tlahitte/Shuo-APK/issues"
    navigation = " ".join(
        f'<a href="{filename(code)}" lang="{code}" hreflang="{code}"'
        + (' aria-current="page"' if lang == code else "")
        + f'>{label}</a>' for code, label in languages.items()
    )
    content = "\n".join(f"<p>{escape(block)}</p>" for block in body)
    (out / filename(lang)).write_text(f"""<!doctype html>
<html lang="{lang}">
<head>
<meta charset="utf-8">
<meta name="viewport" content="width=device-width,initial-scale=1">
<meta name="referrer" content="no-referrer">
<title>{title} · Shuo</title>
<style>
:root {{ color-scheme: light dark; --ink:#172031; --paper:#fff; --accent:#244ebb }}
@media(prefers-color-scheme:dark) {{ :root {{ --ink:#eff3ff; --paper:#10151d; --accent:#acc3ff }} }}
body {{ margin:0 auto; max-width:41rem; padding:2rem 1.35rem 4rem; background:var(--paper); color:var(--ink); font:1.08rem/1.65 system-ui,sans-serif }}
header,nav {{ display:flex; flex-wrap:wrap; align-items:center; justify-content:space-between; gap:1rem }}
strong {{ font-size:1.5rem; letter-spacing:-.04em }}
a {{ color:var(--accent); text-underline-offset:.2em; overflow-wrap:anywhere }}
nav a {{ font-size:.95rem; padding:.6rem 0 }}
[aria-current] {{ color:inherit; font-weight:700; text-decoration:none }}
h1 {{ font-size:clamp(2rem,6vw,2.8rem); line-height:1.1; letter-spacing:-.04em; margin:2.5rem 0 .6rem }}
small {{ display:block; margin-bottom:2rem; color:var(--accent) }}
</style>
</head>
<body>
<header><strong>Shuo</strong><nav>{navigation}</nav></header>
<main>
<h1>{title}</h1>
<small>{escape(intro)}</small>
{content}
<a href="{contact}">{contact}</a>
</main>
</body>
</html>
""", encoding="utf-8")
