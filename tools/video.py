import numpy as np, subprocess
from PIL import Image
W,H,FPS,SEC=720,1560,30,6
N=FPS*SEC; TAU=2*np.pi
y,x=np.mgrid[0:H,0:W].astype(np.float32); u=(x-W/2)/W; v=(y-H*0.46)/W
def tunnel(p):
    r=np.maximum(np.sqrt(u*u+v*v),1e-3); a=np.arctan2(v,u)
    d=0.35/r + p*4            # integer phase => seamless
    rings=np.exp(-((d%1.0-0.5)/0.07)**2)
    spokes=np.exp(-(np.sin(a*6+TAU*p)/0.09)**2)
    fade=np.clip(r*2.2-0.12,0,1)
    i=(rings+0.6*spokes)*fade
    mix=0.5+0.5*np.sin(d*TAU/4)
    col=np.stack([0.55+0.35*mix, 0.15+0.25*(1-mix), np.ones_like(mix)],-1)
    img=col*i[...,None]+np.array([.03,0,.08])*np.clip(1-r,0,1)[...,None]
    return img
def waves(p):
    img=np.zeros((H,W,3),np.float32)
    cols=[(0.6,0.15,1.0),(1.0,0.15,0.6),(0.1,0.75,1.0),(0.45,0.2,1.0),(0.8,0.3,1.0)]
    for k,c in enumerate(cols):
        off=-0.34+k*0.17
        line=off+0.12*np.sin(u*(5+k)+TAU*p+k)+0.05*np.sin(u*13-TAU*p*2+k*2)
        d=np.abs(v-line)
        g=0.0035/(d+0.004)
        img+=np.array(c,np.float32)*np.clip(g-0.03,0,1.2)[...,None]
    return img
for name,fn in (("live_tunnel",tunnel),("live_waves",waves)):
    out=f'/home/claude/WallpaperZone/app/src/main/res/raw/{name}.mp4'
    ff=subprocess.Popen(['ffmpeg','-y','-loglevel','error','-f','rawvideo','-pix_fmt','rgb24','-s',f'{W}x{H}','-r',str(FPS),'-i','-',
      '-an','-c:v','libx264','-profile:v','main','-level','4.0','-pix_fmt','yuv420p','-crf','27','-preset','slow','-movflags','+faststart',out],stdin=subprocess.PIPE)
    for f in range(N):
        a=(np.clip(fn(f/N),0,1)*255).astype(np.uint8); ff.stdin.write(a.tobytes())
        if f==0: Image.fromarray(a).resize((360,780)).save(f'/home/claude/WallpaperZone/app/src/main/assets/thumbs/{name}.webp')
    ff.stdin.close(); assert ff.wait()==0
