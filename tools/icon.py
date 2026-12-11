from playwright.sync_api import sync_playwright
from pathlib import Path
RES=Path('/home/claude/WallpaperZone/app/src/main/res'); ST=Path('/home/claude/WallpaperZone/store/graphics')
# 108x108 adaptive grid; artwork kept inside the 66dp safe circle
W_PATH="M30,40 L41,72 L54,50 L67,72 L78,40"
def svg(size,shape):
    clip={'full':'<rect width="108" height="108"/>','round':'<circle cx="54" cy="54" r="36"/>','square':'<rect x="18" y="18" width="72" height="72" rx="16"/>'}[shape]
    vb={'full':'18 18 72 72','round':'18 18 72 72','square':'18 18 72 72'}[shape]
    return f'''<svg xmlns="http://www.w3.org/2000/svg" width="{size}" height="{size}" viewBox="{vb}"><defs><clipPath id="c">{clip}</clipPath>
<radialGradient id="g" cx=".5" cy=".45" r=".6"><stop offset="0" stop-color="#2a0d52"/><stop offset="1" stop-color="#07030f"/></radialGradient>
<linearGradient id="n" x1="30" y1="40" x2="78" y2="72" gradientUnits="userSpaceOnUse"><stop stop-color="#e879f9"/><stop offset="1" stop-color="#8b5cf6"/></linearGradient>
<filter id="b" x="-50%" y="-50%" width="200%" height="200%"><feGaussianBlur stdDeviation="3.5"/></filter></defs>
<g clip-path="url(#c)"><rect width="108" height="108" fill="url(#g)"/>
<path d="{W_PATH}" fill="none" stroke="#b026ff" stroke-width="10" stroke-linecap="round" stroke-linejoin="round" filter="url(#b)"/>
<path d="{W_PATH}" fill="none" stroke="url(#n)" stroke-width="7" stroke-linecap="round" stroke-linejoin="round"/>
<circle cx="54" cy="34" r="4.5" fill="#f5d0fe"/></g></svg>'''
with sync_playwright() as p:
    b=p.chromium.launch(); pg=b.new_page()
    def shot(html,w,h,path,transparent=True):
        pg.set_viewport_size({'width':w,'height':h}); pg.set_content(f'<body style="margin:0">{html}</body>')
        path.parent.mkdir(parents=True,exist_ok=True); pg.screenshot(path=str(path),omit_background=transparent)
    for d,s in {'mdpi':48,'hdpi':72,'xhdpi':96,'xxhdpi':144,'xxxhdpi':192}.items():
        shot(svg(s,'square'),s,s,RES/f'mipmap-{d}/ic_launcher.png'); shot(svg(s,'round'),s,s,RES/f'mipmap-{d}/ic_launcher_round.png')
    shot(svg(512,'full'),512,512,ST/'icon-512.png')
    import base64
    th=lambda n:'data:image/webp;base64,'+base64.b64encode(Path(f'/home/claude/WallpaperZone/app/src/main/assets/thumbs/{n}.webp').read_bytes()).decode()
    cards=''.join(f'<img src="{th(n)}" style="position:absolute;left:{l}px;top:{t}px;width:170px;height:378px;border-radius:22px;transform:rotate({r}deg);border:2px solid #a855f7;box-shadow:0 0 40px #7c3aed">' for n,l,t,r in (("seven_1",530,90,-9),("city_1",800,90,9),("gaming_1",665,60,0)))
    shot(f'''<div style="width:1024px;height:500px;position:relative;overflow:hidden;background:radial-gradient(circle at 75% 50%,#2c0f5c,#05020a 70%);font-family:'DejaVu Sans'">{cards}
<div style="position:absolute;left:60px;top:150px;color:#fff;font-size:62px;font-weight:800;line-height:1.1;text-shadow:0 0 24px #a855f7">Wallpaper<br>Zone</div>
<div dir="rtl" style="position:absolute;left:60px;top:320px;width:400px;text-align:right;color:#d8b4fe;font-size:30px">والپیپر ثابت و زنده با حال‌وهوای نئون</div></div>''',1024,500,ST/'feature-graphic-1024x500.png',False)
    b.close()
