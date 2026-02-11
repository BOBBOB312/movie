#!/usr/bin/env python3
"""Generate a DOCX file from markdown with heading/table/code support."""

from __future__ import annotations

from pathlib import Path
from typing import List

from docx import Document
from docx.shared import Pt


ROOT = Path("/Users/zzz/project/movie")
TECH_MD = ROOT / "docs" / "technical-documentation.md"
API_MD = ROOT / "docs" / "api-table-documentation.md"
OUT_DOCX = ROOT / "docs" / "project-documentation.docx"


def extract_sections_1_to_4(text: str) -> str:
    start = text.find("## 1. 开发环境")
    end = text.find("## 5. API接口设计")
    if start == -1:
        start = 0
    if end == -1:
        end = len(text)
    return text[start:end].strip()


def split_table_row(row: str) -> List[str]:
    row = row.strip()
    if row.startswith("|"):
        row = row[1:]
    if row.endswith("|"):
        row = row[:-1]
    return [cell.strip() for cell in row.split("|")]


def is_table_separator(line: str) -> bool:
    s = line.strip()
    if not s.startswith("|"):
        return False
    s = s.replace("|", "").replace("-", "").replace(":", "").replace(" ", "")
    return s == ""


def add_markdown(document, markdown_text: str) -> None:
    lines = markdown_text.splitlines()
    i = 0
    in_code = False
    code_lang = ""
    code_buf: List[str] = []

    while i < len(lines):
        line = lines[i]
        stripped = line.strip()

        if stripped.startswith("```"):
            if not in_code:
                in_code = True
                code_lang = stripped[3:].strip()
                code_buf = []
            else:
                p = document.add_paragraph()
                if code_lang:
                    p.add_run(f"[{code_lang}]\n")
                run = p.add_run("\n".join(code_buf))
                run.font.name = "Courier New"
                run.font.size = Pt(9)
                in_code = False
                code_lang = ""
                code_buf = []
            i += 1
            continue

        if in_code:
            code_buf.append(line)
            i += 1
            continue

        if stripped.startswith("# "):
            document.add_heading(stripped[2:].strip(), level=1)
            i += 1
            continue
        if stripped.startswith("## "):
            document.add_heading(stripped[3:].strip(), level=2)
            i += 1
            continue
        if stripped.startswith("### "):
            document.add_heading(stripped[4:].strip(), level=3)
            i += 1
            continue
        if stripped.startswith("#### "):
            document.add_heading(stripped[5:].strip(), level=4)
            i += 1
            continue

        if (
            stripped.startswith("|")
            and i + 1 < len(lines)
            and is_table_separator(lines[i + 1])
        ):
            header = split_table_row(lines[i])
            table = document.add_table(rows=1, cols=len(header))
            table.style = "Table Grid"
            for col, h in enumerate(header):
                cell = table.cell(0, col)
                cell.text = h
                for run in cell.paragraphs[0].runs:
                    run.bold = True

            i += 2
            while i < len(lines) and lines[i].strip().startswith("|"):
                row_cells = split_table_row(lines[i])
                row = table.add_row().cells
                for col in range(len(header)):
                    row[col].text = row_cells[col] if col < len(row_cells) else ""
                i += 1
            document.add_paragraph("")
            continue

        if stripped.startswith("- "):
            document.add_paragraph(stripped[2:].strip(), style="List Bullet")
            i += 1
            continue

        if stripped.startswith("---"):
            document.add_paragraph("-" * 30)
            i += 1
            continue

        if stripped:
            document.add_paragraph(line)
        else:
            document.add_paragraph("")

        i += 1


def main() -> None:
    tech_text = TECH_MD.read_text(encoding="utf-8")
    api_text = API_MD.read_text(encoding="utf-8")

    part_1_4 = extract_sections_1_to_4(tech_text)
    merged = "# 电影资料与影评系统 - 项目文档\n\n" + part_1_4 + "\n\n---\n\n" + api_text

    doc = Document()
    add_markdown(doc, merged)
    doc.save(str(OUT_DOCX))
    print(f"Generated: {OUT_DOCX}")


if __name__ == "__main__":
    main()
