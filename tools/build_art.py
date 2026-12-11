import base64, io, json, sys
from pathlib import Path
from PIL import Image
from playwright.sync_api import sync_playwright
ROOT = Path('/home/claude/WallpaperZone/app/src/main/assets')
# id, fa, en, tags, three (fa,en) titles
CATS = [
 ("seven","ستارهٔ شمارهٔ ۷","Number 7",["فوتبال","football","7","هفت"],[("هفت بنفش","Violet Seven"),("هفت آتشین","Crimson Seven"),("هفت یخی","Ice Seven")]),
 ("ten","جادوی شمارهٔ ۱۰","Magic 10",["فوتبال","football","10","ده"],[("مدار آبی","Blue Orbit"),("مدار بنفش","Purple Orbit"),("مدار طلایی","Golden Orbit")]),
 ("royal","سفید سلطنتی","Royal White",["فوتبال","football","تاج","crown","طلایی","gold"],[("تاج مرمری","Ivory Crown"),("تاج شب","Night Crown"),("تاج ارغوانی","Purple Crown")]),
 ("football","فوتبال","Football",["توپ","ball","استادیوم","stadium"],[("شب استادیوم","Stadium Night"),("توپ نئونی","Neon Ball"),("زمین نارنجی","Orange Pitch")]),
 ("clubs","باشگاه‌های فوتبال","Football Clubs",["فوتبال","football","سپر","shield"],[("سپر بنفش","Violet Shield"),("سپر آبی","Blue Shield"),("سپر سرخ","Red Shield")]),
 ("console","کنسول بازی","Console",["دسته","controller","بازی","game"],[("دستهٔ نیلی","Indigo Pad"),("دستهٔ صورتی","Pink Pad"),("دستهٔ سبز","Green Pad")]),
 ("gaming","گیمینگ","Gaming",["گیمر","gamer","مدار","circuit"],[("هستهٔ انرژی","Power Core"),("پخش","Press Play"),("صاعقه","Overdrive")]),
 ("blocks","دنیای مکعبی","Block World",["مکعب","cube","پیکسل","voxel"],[("غروب مکعبی","Block Sunset"),("شب مکعبی","Block Night"),("روز مکعبی","Block Day")]),
 ("city","شهر نئونی","Neon City",["شهر","city","غروب","sunset"],[("غروب ساحلی","Beach Dusk"),("نیمه‌شب","Midnight"),("طلوع شهر","City Dawn")]),
 ("cars","خودرو","Cars",["ماشین","car","سرعت","speed"],[("شتاب بنفش","Purple Rush"),("شتاب برقی","Electric Rush"),("شتاب سرخ","Red Rush")]),
 ("anime","انیمه","Anime",["ماه","moon","شکوفه","sakura"],[("شب شکوفه","Sakura Night"),("ماه آبی","Blue Moon"),("غروب گلگون","Rose Dusk")]),
 ("nature","طبیعت","Nature",["کوه","mountain","جنگل","forest"],[("کوهستان ارغوانی","Violet Peaks"),("شفق قطبی","Aurora"),("صبح کوهستان","Misty Morning")]),
 ("amoled","امولد","AMOLED",["مشکی","black","تاریک","dark"],[("حلقه‌ها","Rings"),("موج","Wave"),("مدار","Loop")]),
 ("abstract","انتزاعی","Abstract",["رنگ","color","موج","wave"],[("ابریشم نئون","Neon Silk"),("اقیانوس برقی","Electric Ocean"),("شعله","Flare")]),
 ("minimal","مینیمال","Minimal",["ساده","simple","هندسی","geometry"],[("غروب ساده","Simple Sunset"),("طاق","Arch"),("قله","Summit")]),
]
only = sys.argv[1:]
items, cats = [], []
with sync_playwright() as p:
    b = p.chromium.launch(); pg = b.new_page(); pg.set_content('<html></html>')
    pg.add_script_tag(path='/home/claude/gen/art.js')
    for ci,(cid,fa,en,tags,titles) in enumerate(CATS):
        cats.append({"id":cid,"nameFa":fa,"nameEn":en,"cover":f"{cid}_1"})
        for v,(tfa,ten) in enumerate(titles):
            wid=f"{cid}_{v+1}"
            url=pg.evaluate("([a,b])=>render(a,b)",[cid,v])
            im=Image.open(io.BytesIO(base64.b64decode(url.split(',')[1]))).convert('RGB')
            im.save(ROOT/'wallpapers'/f'{wid}.webp','WEBP',quality=84,method=5)
            th=im.resize((360,800),Image.LANCZOS); th.save(ROOT/'thumbs'/f'{wid}.webp','WEBP',quality=80)
            lum=th.convert('L').histogram(); dark=sum(lum[:24])/(360*800)
            n=ci*3+v
            items.append({"id":wid,"category":cid,"titleFa":tfa,"titleEn":ten,"tags":tags,
              "addedAt":f"2026-{9+(n*7)%3:02d}-{1+(n*11)%28:02d}",
              "popularity":40+(n*37)%60,"featured": wid in ("seven_1","gaming_3","city_1","nature_2","cars_1","abstract_1"),
              "amoled": dark>0.55})
    b.close()
(ROOT/'catalog.json').write_text(json.dumps({"version":1,"categories":cats,"wallpapers":items},ensure_ascii=False,indent=1))
# contact sheet
sheet=Image.new('RGB',(15*180,3*400),'#222')
for i,it in enumerate(items):
    sheet.paste(Image.open(ROOT/'thumbs'/f"{it['id']}.webp").resize((180,400)),((i//3)*180,(i%3)*400))
sheet.save('/home/claude/gen/sheet.png')
print(len(items), sum(i['amoled'] for i in items))
