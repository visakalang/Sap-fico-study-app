"""Turns content/*.txt into the app data file and one PDF per module."""
import glob, json, pathlib
from reportlab.lib.pagesizes import A4
from reportlab.lib import colors
from reportlab.lib.styles import getSampleStyleSheet
from reportlab.platypus import SimpleDocTemplate, Paragraph, Preformatted, Table, Spacer
from xml.sax.saxutils import escape
R = pathlib.Path(__file__).resolve().parent.parent
W = R/'app/src/main/assets/www'
def blocks(lines):
    out, i = [], 0
    while i < len(lines):
        l = lines[i]
        if l == '```':
            j = lines.index('```', i+1); out.append(['code', '\n'.join(lines[i+1:j])]); i = j+1; continue
        if l.startswith('|'):
            rows = []
            while i < len(lines) and lines[i].startswith('|'):
                rows.append([c.strip() for c in lines[i][1:].split('|')]); i += 1
            out.append(['table', rows]); continue
        if l.strip(): out.append(['p', l])
        i += 1
    return out
mods = []
for n, f in enumerate(sorted(glob.glob(str(R/'content/*.txt'))), 1):
    m = {'id': n, 'lessons': [], 'terms': [], 'mcq': []}
    sec, buf = None, []
    def flush():
        if sec and sec[0] == 'lesson': m['lessons'].append({'title': sec[1], 'body': blocks(buf)})
        elif sec and sec[0] == 'practice': m['practice'] = blocks(buf)
    for l in pathlib.Path(f).read_text().splitlines():
        if l.startswith('# '): m['title'] = l[2:]
        elif l.startswith('## '): flush(); sec, buf = ('lesson', l[3:]), []
        elif l.startswith('@'): flush(); sec, buf = (l[1:],), []
        elif sec[0] == 'terms': m['terms'].append(l.split(': ', 1))
        elif sec[0] == 'mcq':
            p = l.split('|'); assert len(p) == 6 and len(set(p[1:5])) == 4, l
            m['mcq'].append({'q': p[0], 'o': p[1:5], 'e': p[5]})
        else: buf.append(l)
    flush(); mods.append(m)
(W/'content.js').write_text('const COURSE=' + json.dumps(mods, ensure_ascii=False) + ';')
S = getSampleStyleSheet(); purple = colors.HexColor('#5b2a9d')
for k in ('Title', 'Heading2', 'Heading3'): S[k].textColor = purple
P = lambda t, s='BodyText': Paragraph(escape(t), S[s])
def flow(bs):
    for k, v in bs:
        if k == 'p': yield P(v)
        elif k == 'code':
            yield Table([[Preformatted(v, S['Code'], maxLineLength=80)]], colWidths=[480], style=[('BACKGROUND',(0,0),(-1,-1),colors.HexColor('#eaf4ff'))], hAlign='LEFT')
        else:
            w = len(v[0])
            yield Table([[P(c) for c in r] for r in v], colWidths=[480/w]*w, style=[('GRID',(0,0),(-1,-1),.5,colors.grey),('BACKGROUND',(0,0),(-1,0),colors.HexColor('#eee6fa')),('VALIGN',(0,0),(-1,-1),'TOP')])
        yield Spacer(1, 5)
def pdf(name, title, story):
    foot = lambda c, d: (c.setFont('Helvetica', 8), c.drawString(57, 30, 'SAP FICO Learning Academy - original study notes. Independent of SAP SE.'), c.drawRightString(538, 30, str(d.page)))
    SimpleDocTemplate(str(W/'pdf'/name), pagesize=A4, title=title, leftMargin=57, rightMargin=57).build([P(title, 'Title')] + story, onFirstPage=foot, onLaterPages=foot)
rev = []
for m in mods:
    st = []
    for l in m['lessons']: st += [P(l['title'], 'Heading2'), *flow(l['body'])]
    st += [P('Practical exercise', 'Heading2'), *flow(m['practice']), P('Important terms', 'Heading2')]
    terms = [P(f'{a}: {b}') for a, b in m['terms']]
    st += terms + [P('Revision questions', 'Heading2')]
    st += [P(f"{i}. {q['q']}") for i, q in enumerate(m['mcq'], 1)]
    st += [P('Answers', 'Heading2')] + [P(f"{i}. {q['o'][0]} - {q['e']}") for i, q in enumerate(m['mcq'], 1)]
    pdf(f"m{m['id']}.pdf", f"Module {m['id']}: {m['title']}", st)
    rev += [P(m['title'], 'Heading2')] + terms + [P(f"{q['q']} Answer: {q['o'][0]}") for q in m['mcq']]
pdf('revision.pdf', 'Complete Revision Booklet', rev)
print(len(mods), 'modules', sum(len(m['lessons']) for m in mods), 'lessons', sum(len(m['mcq']) for m in mods), 'questions')
