import pathlib, sys
from playwright.sync_api import sync_playwright
R = pathlib.Path(__file__).resolve().parent.parent
with sync_playwright() as p:
    b = p.chromium.launch(); g = b.new_page(viewport={'width':390,'height':844}, device_scale_factor=2)
    errs = []; g.on('pageerror', lambda e: errs.append(str(e))); g.on('dialog', lambda d: d.accept())
    base = (R/'app/src/main/assets/www/index.html').as_uri(); g.goto(base)
    n = g.evaluate('LESSONS.length')
    routes = ['home','course','quiz','search','more','reminders','pdfs','marks','notes','glossary','history'] + [f'module/{i}' for i in range(1,11)] + [f'practice/{i}' for i in range(1,11)] + ['lesson/'+k for k in g.evaluate('LESSONS.map(l=>l.key)')]
    wide = []
    for r in routes:
        g.goto(base+'#'+r); assert len(g.inner_text('main')) > 10, r
        if g.evaluate('document.documentElement.scrollWidth') > 391: wide.append(r)
    g.goto(base+'#lesson/1.0'); g.click('[data-a="done:1.0"]'); g.click('[data-a="mark:1.0"]')
    g.goto(base+'#quiz'); g.click('[data-a="quiz:daily"]')
    for i in range(10):
        g.click('[data-a="pick:0"]'); g.click('[data-a="next"]')
    assert g.evaluate('S.quiz[0].n') == 10
    wrong = g.evaluate('Object.keys(S.wrong).length'); assert wrong == 10 - g.evaluate('S.quiz[0].s')
    if wrong: g.goto(base+'#quiz'); g.click('[data-a="quiz:wrong"]'); assert f'of {wrong}' in g.inner_text('main')
    g.goto(base+'#search'); g.fill('#s','F110'); assert 'payment' in g.inner_text('#r').lower()
    g.goto(base+'#notes'); g.fill('#n','hello'); g.reload(); assert g.input_value('#n') == 'hello'
    assert g.evaluate('S.done["1.0"] && S.marks["1.0"] && S.quiz.length') 
    g.goto(base+'#home'); g.click('[data-a="timer:am"]'); g.wait_for_timeout(2300); assert g.evaluate('today().am') >= 1
    g.click('[data-a="timer:am"]'); g.screenshot(path=sys.argv[1])
    print('routes', len(routes), 'lessons', n, 'errors', errs, 'overflow', wide)
    assert not errs
