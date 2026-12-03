from pathlib import Path
from html import escape
import re

from reportlab.lib import colors
from reportlab.lib.enums import TA_CENTER
from reportlab.lib.pagesizes import A4
from reportlab.lib.styles import ParagraphStyle
from reportlab.pdfbase import pdfmetrics
from reportlab.pdfbase.ttfonts import TTFont
from reportlab.platypus import SimpleDocTemplate, Paragraph, Spacer, HRFlowable, PageBreak

root = Path(__file__).resolve().parents[2]
source = root / 'docs' / 'relatorio-final.md'
target = root / 'output' / 'pdf' / 'relatorio-final.pdf'
target.parent.mkdir(parents=True, exist_ok=True)

pdfmetrics.registerFont(TTFont('Calibri', 'C:/Windows/Fonts/calibri.ttf'))
pdfmetrics.registerFont(TTFont('Calibri-Bold', 'C:/Windows/Fonts/calibrib.ttf'))
pdfmetrics.registerFontFamily('Calibri', normal='Calibri', bold='Calibri-Bold')

styles = {
    'title': ParagraphStyle('title', fontName='Calibri-Bold', fontSize=18, leading=22,
                            textColor=colors.HexColor('#16344f'), spaceAfter=11),
    'meta': ParagraphStyle('meta', fontName='Calibri', fontSize=10, leading=14,
                           textColor=colors.HexColor('#3b4b58'), spaceAfter=4),
    'heading': ParagraphStyle('heading', fontName='Calibri-Bold', fontSize=12.5, leading=16,
                              textColor=colors.HexColor('#174f76'), spaceBefore=14, spaceAfter=6,
                              keepWithNext=True),
    'body': ParagraphStyle('body', fontName='Calibri', fontSize=11, leading=15.5,
                           textColor=colors.HexColor('#1f2c35'), spaceAfter=8),
}

def inline(value):
    value = escape(value.strip())
    value = re.sub(r'\*\*(.+?)\*\*', r'<b>\1</b>', value)
    value = re.sub(r'`(.+?)`', r'<font name="Calibri-Bold">\1</font>', value)
    value = re.sub(r'&lt;(https?://.+?)&gt;', r'\1', value)
    return value

blocks = re.split(r'\n\s*\n', source.read_text(encoding='utf-8').strip())
story = []
for block in blocks:
    lines = [line.strip() for line in block.splitlines()]
    first = lines[0]
    if first.startswith('# '):
        story.append(Paragraph(inline(first[2:]), styles['title']))
        story.append(HRFlowable(width='100%', thickness=0.8, color=colors.HexColor('#79a8c5')))
        story.append(Spacer(1, 8))
    elif first.startswith('## '):
        if first.startswith('## 3. '):
            story.append(PageBreak())
        story.append(Paragraph(inline(first[3:]), styles['heading']))
    elif first.startswith('**Equipe:**'):
        for line in lines:
            story.append(Paragraph(inline(line.removesuffix('  ')), styles['meta']))
        story.append(Spacer(1, 6))
    else:
        story.append(Paragraph(inline(' '.join(lines)), styles['body']))

def footer(canvas, doc):
    canvas.saveState()
    w, _ = A4
    canvas.setStrokeColor(colors.HexColor('#bed2df'))
    canvas.line(43, 40, w - 43, 40)
    canvas.setFont('Calibri', 8)
    canvas.setFillColor(colors.HexColor('#61717c'))
    canvas.drawString(43, 28, 'Missão Marte  •  Relatório final  •  03/12/2026')
    canvas.drawRightString(w - 43, 28, str(doc.page))
    canvas.restoreState()

SimpleDocTemplate(str(target), pagesize=A4, leftMargin=43, rightMargin=43,
                  topMargin=43, bottomMargin=54, title='Missão Marte - relatório final',
                  author='Equipe Lucas, Emerson e Paulo').build(story, onFirstPage=footer, onLaterPages=footer)
print(target)
