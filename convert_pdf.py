import markdown
import codecs
import os

md_path = r"e:\finalandroidproject\Code_Review.md"
html_path = r"e:\finalandroidproject\Code_Review.html"

with codecs.open(md_path, 'r', encoding='utf-8') as f:
    text = f.read()

css = """
<style>
body { font-family: 'Segoe UI', Arial, sans-serif; line-height: 1.6; margin: 40px; color: #333; max-width: 800px; margin-left: auto; margin-right: auto;}
h1, h2, h3 { color: #00438a; margin-top: 1.5em; }
h1 { border-bottom: 2px solid #eee; padding-bottom: 0.3em; }
h2 { border-bottom: 1px solid #eee; padding-bottom: 0.2em; }
code { background-color: #f6f8fa; padding: 0.2em 0.4em; border-radius: 6px; font-family: Consolas, monospace; font-size: 0.9em; }
pre { background-color: #f6f8fa; padding: 16px; border-radius: 6px; overflow: auto; }
pre code { background-color: transparent; padding: 0; }
li { margin-bottom: 0.5em; }
</style>
"""

html_content = markdown.markdown(text, extensions=['extra', 'codehilite'])
full_html = f"<!DOCTYPE html><html><head><meta charset='utf-8'><title>Code Review</title>{css}</head><body>{html_content}</body></html>"

with codecs.open(html_path, 'w', encoding='utf-8') as f:
    f.write(full_html)

print("HTML generated successfully at " + html_path)
