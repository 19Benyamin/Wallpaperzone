const W=1080,H=2400,TAU=Math.PI*2;
let c,x,R;
function rng(s){return()=>{s|=0;s=s+0x6D2B79F5|0;let t=Math.imul(s^s>>>15,1|s);t=t+Math.imul(t^t>>>7,61|t)^t;return((t^t>>>14)>>>0)/4294967296}}
const r=(a,b)=>a+R()*(b-a);
function bg(stops){const g=x.createLinearGradient(0,0,0,H);stops.forEach((s,i)=>g.addColorStop(i/(stops.length-1),s));x.fillStyle=g;x.fillRect(0,0,W,H)}
function glow(cx,cy,rad,col,a=1){const g=x.createRadialGradient(cx,cy,0,cx,cy,rad);g.addColorStop(0,col);g.addColorStop(1,'transparent');x.save();x.globalAlpha=a;x.globalCompositeOperation='lighter';x.fillStyle=g;x.fillRect(cx-rad,cy-rad,rad*2,rad*2);x.restore()}
function neon(path,col,w=6,blur=40){x.save();x.strokeStyle=col;x.shadowColor=col;x.lineCap='round';x.lineJoin='round';for(const[lw,b]of[[w*1.8,blur*1.6],[w,blur]]){x.lineWidth=lw;x.shadowBlur=b;x.beginPath();path();x.stroke()}x.shadowBlur=0;x.strokeStyle='rgba(255,255,255,.75)';x.lineWidth=w*.3;x.beginPath();path();x.stroke();x.restore()}
const circ=(a,b,rr)=>()=>{x.moveTo(a+rr,b);x.arc(a,b,rr,0,TAU)};
const line=(...p)=>()=>{x.moveTo(p[0],p[1]);for(let i=2;i<p.length;i+=2)x.lineTo(p[i],p[i+1])};
function poly(pts,fill){x.beginPath();line(...pts)();x.closePath();x.fillStyle=fill;x.fill()}
function stars(n,ymax=H,col='#fff'){x.fillStyle=col;for(let i=0;i<n;i++){x.globalAlpha=r(.15,.9);x.beginPath();x.arc(r(0,W),r(0,ymax),r(.6,2.6),0,TAU);x.fill()}x.globalAlpha=1}
function numeral(t,cy,col,size){x.save();x.font=`italic 900 ${size}px "DejaVu Sans"`;x.textAlign='center';x.textBaseline='middle';x.strokeStyle=col;x.shadowColor=col;for(const[lw,b]of[[22,90],[10,40]]){x.lineWidth=lw;x.shadowBlur=b;x.strokeText(t,W/2,cy)}x.shadowBlur=0;x.lineWidth=2;x.strokeStyle='#fff';x.strokeText(t,W/2,cy);x.restore()}
function pitch(col,hz){ // perspective pitch
 for(let i=-7;i<=7;i++)neon(line(W/2+i*45,hz,W/2+i*330,H),col,2,14);
 for(let k=0;k<9;k++){const y=hz+(H-hz)*Math.pow(k/8,2);neon(line(0,y,W,y),col,2,14)}
 neon(()=>x.ellipse(W/2,hz+(H-hz)*.36,330,130,0,0,TAU),col,5,30)}
function ball(cx,cy,rr,col){neon(circ(cx,cy,rr),col,7,50);const pent=(a,b,s,rot)=>()=>{for(let i=0;i<=5;i++){const t=rot+i*TAU/5;i?x.lineTo(a+s*Math.cos(t),b+s*Math.sin(t)):x.moveTo(a+s*Math.cos(t),b+s*Math.sin(t))}};
 neon(pent(cx,cy,rr*.36,-Math.PI/2),col,5,24);for(let i=0;i<5;i++){const t=-Math.PI/2+i*TAU/5;neon(line(cx+rr*.36*Math.cos(t),cy+rr*.36*Math.sin(t),cx+rr*.72*Math.cos(t),cy+rr*.72*Math.sin(t),cx+rr*Math.cos(t+.3),cy+rr*Math.sin(t+.3)),col,4,18);neon(line(cx+rr*.72*Math.cos(t),cy+rr*.72*Math.sin(t),cx+rr*Math.cos(t-.3),cy+rr*Math.sin(t-.3)),col,4,18)}}
function beams(col,n){x.save();x.globalCompositeOperation='lighter';for(let i=0;i<n;i++){const sx=i%2?W+50:-50,tx=r(0,W),g=x.createLinearGradient(sx,0,tx,H*.7);g.addColorStop(0,col);g.addColorStop(1,'transparent');x.globalAlpha=r(.12,.3);poly([sx,r(-100,300),tx-r(60,180),H*.75,tx+r(60,180),H*.75],g)}x.restore()}
function ridge(base,amp,rough,fill){const p=[0,H,0,base];let y=base;for(let px=0;px<=W+20;px+=20){y+=r(-rough,rough)+(base-y)*.06;p.push(px,y-Math.abs(Math.sin(px/W*r(2.9,3.1)+base))*amp)}p.push(W,H);poly(p,fill)}
function iso(cx,cy,s,top,left,right){const h=s*.577;poly([cx,cy-h,cx+s,cy,cx,cy+h,cx-s,cy],top);poly([cx-s,cy,cx,cy+h,cx,cy+h+s*1.15,cx-s,cy+s*1.15],left);poly([cx+s,cy,cx,cy+h,cx,cy+h+s*1.15,cx+s,cy+s*1.15],right)}
function car(cx,cy,s,col){const P=(a)=>line(...a.map((v,i)=>i%2?cy+v*s:cx+v*s));
 neon(P([-460,40,-440,-20,-330,-50,-180,-60,-60,-140,140,-145,270,-70,420,-40,465,10,455,55,370,60]),col,7,45);neon(P([230,62,-230,62]),col,7,45);neon(P([-370,60,-460,40]),col,7,45);
 neon(P([-150,-65,-50,-122,125,-126,225,-68,-150,-65]),col,3,20);for(const w of[-300,300]){neon(circ(cx+w*s,cy+60*s,70*s),col,6,35);neon(circ(cx+w*s,cy+60*s,34*s),'#fff',2,16)}}

const A={
seven(v){const col=['#c44dff','#ff3d71','#38e1ff'][v];bg(['#05010a','#10042a','#030105']);beams(col,8);glow(W/2,900,800,col,.35);numeral('7',900,col,820);pitch(col,1620);stars(120,1500)},
ten(v){const col=['#38c8ff','#b36bff','#ffd23d'][v];bg(['#01040c','#07143a','#010208']);glow(W/2,950,850,col,.3);for(let i=0;i<9;i++)neon(()=>x.ellipse(W/2,950,180+i*75,(180+i*75)*.42,-.5+v*.5+i*.07,0,TAU*r(.45,.9)),col,2,18);numeral('10',950,col,540);stars(300);ball(W/2+r(-200,200),1780,150,col)},
royal(v){bg([['#f7f4ee','#cfc6e8','#241344'],['#0b0713','#1a1130','#000'],['#171029','#3a2467','#0d0718']][v]);const gold='#e8bd55';glow(W/2,700,700,gold,v?.3:.15);
 const cy=1000;for(let i=0;i<48;i++){const t=i*TAU/48;neon(line(W/2+Math.cos(t)*370,cy+Math.sin(t)*370,W/2+Math.cos(t)*(i%2?470:560),cy+Math.sin(t)*(i%2?470:560)),gold,3,14)}
 neon(circ(W/2,cy,330),gold,8,40);neon(line(W/2-210,cy+110,W/2-240,cy-130,W/2-100,cy-20,W/2,cy-190,W/2+100,cy-20,W/2+240,cy-130,W/2+210,cy+110,W/2-210,cy+110),gold,10,40);for(let i=0;i<3;i++)ball(W/2-200+i*200,1900,46,gold)},
football(v){const col=['#39ff88','#b44dff','#ff8a2b'][v];bg(['#010503','#06150f','#000']);beams(col,12);for(const lx of[170,910]){for(let i=0;i<5;i++)for(let j=0;j<3;j++)glow(lx-100+i*50,230+j*50,45,'#fff',.8)}pitch(col,1300);glow(W/2,1000,500,col,.35);ball(W/2,1000+v*60,260-v*30,col);stars(80,800)},
clubs(v){const P=[['#7b2cff','#ff2e97','#ffd23d'],['#00c2ff','#2447ff','#fff'],['#ff3b30','#ffb300','#39ff88']][v];bg(['#07040f','#000']);
 for(let i=-6;i<14;i++){x.save();x.globalAlpha=.2;poly([i*150,0,i*150+75,0,i*150-600+75,H,i*150-600,H],P[(i+9)%3]);x.restore()}
 const shield=(a,b,s,col)=>{x.save();x.translate(a,b);x.scale(s,s);x.beginPath();x.moveTo(-200,-220);x.lineTo(200,-220);x.lineTo(200,20);x.bezierCurveTo(190,160,90,230,0,280);x.bezierCurveTo(-90,230,-190,160,-200,20);x.closePath();x.fillStyle='rgba(5,2,12,.92)';x.fill();x.shadowColor=col;x.shadowBlur=60;x.strokeStyle=col;x.lineWidth=14;x.stroke();x.restore()};
 shield(240,640,.75,P[1]);shield(840,640,.75,P[2]);shield(540,1050,1.35,P[0]);ball(540,1060,150,P[0]);for(let i=0;i<5;i++)numeral('★',1720,P[2],1);x.font='90px "DejaVu Sans"';x.fillStyle=P[2];x.textAlign='center';x.fillText('★  ★  ★',540,1650)},
console(v){const col=[['#4d7cff','#c44dff'],['#ff2e97','#38e1ff'],['#39ff88','#7b2cff']][v];bg(['#03030d','#0c0828','#010104']);glow(300,700,700,col[0],.35);glow(800,1600,700,col[1],.35);
 const pad=(cx,cy,s,rot,k)=>{x.save();x.translate(cx,cy);x.rotate(rot);x.scale(s,s);neon(()=>{x.moveTo(-190,-130);x.bezierCurveTo(-80,-165,80,-165,190,-130);x.bezierCurveTo(330,-100,390,210,300,230);x.bezierCurveTo(230,245,190,90,100,80);x.lineTo(-100,80);x.bezierCurveTo(-190,90,-230,245,-300,230);x.bezierCurveTo(-390,210,-330,-100,-190,-130)},k,8,45);
  neon(line(-215,-35,-125,-35),k,12,20);neon(line(-170,-80,-170,10),k,12,20);for(const[a,b]of[[170,-80],[170,10],[125,-35],[215,-35]])neon(circ(a,b,18),k,5,18);neon(circ(-75,35,36),k,5,20);neon(circ(75,35,36),k,5,20);x.restore()};
 pad(540,1050,1.15,[-.25,0,.2][v],col[0]);pad(300,1850,.55,.5,col[1]);pad(820,480,.45,-.5,col[1]);for(let i=0;i<60;i++){const a=r(0,W),b=r(0,H),s=r(8,24);x.globalAlpha=r(.15,.5);neon(R()<.5?circ(a,b,s):line(a-s,b-s,a+s,b+s,a-s,b+s,a+s,b-s),R()<.5?col[0]:col[1],2,10)}x.globalAlpha=1},
gaming(v){const col=['#b44dff','#38e1ff','#ff2e63'][v];bg(['#040208','#0e0620','#000']);glow(540,1100,800,col,.3);
 for(let i=0;i<70;i++){let a=Math.round(r(0,18))*60,b=Math.round(r(0,40))*60;const p=[a,b];for(let k=0;k<4;k++){if(k%2)b+=Math.round(r(-4,4))*60;else a+=Math.round(r(-4,4))*60;p.push(a,b)}x.globalAlpha=.22;neon(line(...p),col,2,8);x.globalAlpha=.8;neon(circ(a,b,7),col,3,12)}x.globalAlpha=1;
 for(let k=0;k<3;k++){const s=420-k*85;neon(()=>{for(let i=0;i<=6;i++){const t=i*TAU/6+Math.PI/6+k*.12*v;i?x.lineTo(540+s*Math.cos(t),1100+s*Math.sin(t)):x.moveTo(540+s*Math.cos(t),1100+s*Math.sin(t))}},col,9-k*2,45)}
 x.save();x.fillStyle='#fff';x.shadowColor=col;x.shadowBlur=60;poly(v===1?[470,980,670,1100,470,1220]:v===2?[575,900,455,1130,540,1130,500,1300,630,1060,545,1060]:[585,905,445,1135,535,1135,495,1295,640,1055,550,1055],'#fff');x.restore()},
blocks(v){bg([['#12082e','#5a2a86','#ff8a66'],['#020312','#0d1440','#2b2a6e'],['#4aa8ff','#a9ddff','#e8f7ff']][v]);if(v<2){stars(180,900);}
 x.fillStyle=v===1?'#dfe6ff':'#ffe27a';x.shadowColor=x.fillStyle;x.shadowBlur=90;x.fillRect(700,420,200,200);x.shadowBlur=0;
 const s=60,h=s*.577;const sh=[['#7ce05a','#8a5a36','#6a4228'],['#3c8f7a','#4a3550','#35253c'],['#69d13f','#a06a3c','#7d4f2c']][v];
 for(let row=0;row<42;row++)for(let col=-1;col<11;col++){const cx=col*s*2+(row%2)*s,base=1250+row*h*1.0;const z=Math.round(2.2*Math.sin(col*.7+v)+1.8*Math.cos(row*.4+col*.3));iso(cx,base-z*s*.8,s,...sh);for(let k=1;k<3;k++){}}
 for(const[tx,ty]of[[200,1330],[860,1520],[480,1250]]){for(let k=0;k<3;k++)iso(tx,ty-k*69,36,'#8a5a36','#6a4228','#4f301c');for(const[dx,dy]of[[-58,-200],[58,-200],[0,-235],[0,-170],[0,-290]])iso(tx+dx,ty+dy,58,'#4fbf55','#2f8a3d','#216b2e')}},
city(v){bg([['#14052e','#6b1a6e','#ff5e62'],['#02010a','#160b3a','#7b2cff'],['#08122e','#14606e','#ffb36b']][v]);stars(150,700);
 x.save();x.beginPath();x.arc(540,1050,330,0,TAU);x.clip();const g=x.createLinearGradient(0,720,0,1380);g.addColorStop(0,'#ffe66d');g.addColorStop(1,'#ff2e97');x.fillStyle=g;x.fillRect(0,0,W,H);x.restore();glow(540,1050,600,'#ff2e97',.35);
 for(const[base,minh,maxh,fill,win]of[[1550,150,620,'#1b0b38',.12],[1700,100,520,'#07030f',.2]]){let a=-20;while(a<W){const w=r(80,180),h=r(minh,maxh);x.fillStyle=fill;x.fillRect(a,base-h,w,H);for(let wy=base-h+20;wy<base;wy+=34)for(let wx=a+14;wx<a+w-18;wx+=30)if(R()<win){x.fillStyle=R()<.5?'#ffd98a':'#7ee8ff';x.fillRect(wx,wy,12,16)}a+=w+r(0,14)}}
 x.fillStyle='#05020a';x.fillRect(0,1700,W,700);for(let i=-3;i<=3;i++)neon(line(540+i*20,1700,540+i*330,H),i%2?'#38e1ff':'#ff2e97',3,20);
 for(const px of[90,960]){x.strokeStyle='#020104';x.lineWidth=26;x.beginPath();x.moveTo(px,1800);x.quadraticCurveTo(px+(px<500?30:-30),1400,px+(px<500?60:-60),1080);x.stroke();const tx=px+(px<500?60:-60);x.lineWidth=14;for(let i=0;i<9;i++){const t=Math.PI+i*Math.PI/8;x.beginPath();x.moveTo(tx,1080);x.quadraticCurveTo(tx+Math.cos(t)*130,1080+Math.sin(t)*170,tx+Math.cos(t)*230,1100+Math.sin(t)*90);x.stroke()}}},
cars(v){const col=['#c44dff','#38e1ff','#ff3b3b'][v];bg(['#030208','#120a26','#000']);glow(540,1150,800,col,.28);
 for(let i=0;i<60;i++){const y=r(200,1050),a=r(-200,W);x.globalAlpha=r(.15,.5);neon(line(a,y,a+r(80,420),y),col,2,12)}x.globalAlpha=1;
 car(540,1300,1.02,col);x.save();x.translate(0,2*1300+150);x.scale(1,-1);x.globalAlpha=.22;car(540,1300,1.02,col);x.restore();for(let k=0;k<8;k++){const y=1480+k*k*14;x.globalAlpha=.4;neon(line(0,y,W,y),col,1.5,8)}x.globalAlpha=1},
anime(v){bg([['#2a1055','#a44a9e','#ffc2c7'],['#050a2b','#2b3a8f','#b9a4ff'],['#3b0d3f','#e0526e','#ffd28a']][v]);stars(220,1100);
 glow(700,650,520,'#ffe9f4',.55);x.fillStyle='#fff4fa';x.beginPath();x.arc(700,650,230,0,TAU);x.fill();
 for(let i=0;i<14;i++){const cy=r(850,1450),cx=r(0,W);x.fillStyle='rgba(255,220,240,.10)';for(let k=0;k<9;k++){x.beginPath();x.arc(cx+k*45,cy+r(-20,20),r(30,80),0,TAU);x.fill()}}
 ridge(1650,260,14,'#4b2168');ridge(1850,130,12,'#2a1045');ridge(2100,60,8,'#12061f');
 const tx=250,ty=2080;x.fillStyle='#0b0314';for(const[w,h,o]of[[360,34,-380],[300,28,-300]]){x.beginPath();x.moveTo(tx-w/2,ty+o);x.quadraticCurveTo(tx,ty+o+30,tx+w/2,ty+o);x.lineTo(tx+w/2,ty+o+h);x.quadraticCurveTo(tx,ty+o+h+30,tx-w/2,ty+o+h);x.fill()}x.fillRect(tx-110,ty-370,30,430);x.fillRect(tx+80,ty-370,30,430);
 for(let i=0;i<110;i++){x.save();x.translate(r(0,W),r(200,H));x.rotate(r(0,TAU));x.fillStyle=`rgba(255,${r(150,205)|0},${r(205,235)|0},${r(.4,.95)})`;x.beginPath();x.ellipse(0,0,r(8,18),r(4,8),0,0,TAU);x.fill();x.restore()}},
nature(v){const P=[['#1b1140','#6d3b8e','#ffb48a','#7a4f8f','#4d2f6d','#2c1b4a','#120a26'],['#02101a','#0d3b4f','#7fe3c0','#1f6f6a','#12504f','#0a3236','#031417'],['#20336b','#5e8fd0','#ffe3b3','#6c86b8','#455f8f','#283c64','#101c36']][v];bg(P.slice(0,3));if(v<2)stars(200,800);
 if(v===1){x.save();x.globalCompositeOperation='lighter';for(let i=0;i<260;i++){const a=i*4.4,y=520+Math.sin(a/170)*170+Math.sin(a/61)*40,g=x.createLinearGradient(0,y-330,0,y);g.addColorStop(0,'transparent');g.addColorStop(1,'rgba(70,255,170,.09)');x.fillStyle=g;x.fillRect(a,y-330,9,330)}x.restore()}
 glow(540,1250,500,'#fff1d0',.5);x.fillStyle='#fff3da';x.beginPath();x.arc(540+v*120-120,1200,120,0,TAU);x.fill();
 ridge(1520,330,26,P[3]);ridge(1700,230,22,P[4]);ridge(1900,150,16,P[5]);ridge(2120,70,10,P[6]);
 x.fillStyle=P[6];for(let i=0;i<70;i++){const a=r(0,W),b=r(2080,2400),s=r(40,120);for(let k=0;k<4;k++)poly([a,b-s*1.8+k*s*.32,a-s*(.22+k*.07),b-s*1.0+k*s*.32,a+s*(.22+k*.07),b-s*1.0+k*s*.32],P[6])}},
amoled(v){x.fillStyle='#000';x.fillRect(0,0,W,H);const col=['#a855f7','#22d3ee','#f43f9e'][v];
 if(v===0){for(let i=0;i<7;i++){x.globalAlpha=1-i*.11;neon(circ(540,1250,90+i*58),col,4,24)}}
 else if(v===1){for(let i=0;i<26;i++){x.globalAlpha=.35+.65*Math.sin(i/26*Math.PI);neon(()=>{for(let a=0;a<=W;a+=12){const y=1500+Math.sin(a/190+i*.13)*220+i*13;a?x.lineTo(a,y):x.moveTo(a,y)}},col,1.5,10)}}
 else{neon(()=>x.arc(540,1200,330,.5,TAU-.7),col,16,90);neon(circ(540+330*Math.cos(-.1),1200+330*Math.sin(-.1),22),col,10,50)}x.globalAlpha=1},
abstract(v){const P=[['#7b2cff','#ff2e97','#2de2e6','#ff9f1c'],['#4d00ff','#00d4ff','#9d4dff','#003cff'],['#ff006e','#fb5607','#ffbe0b','#8338ec']][v];bg(['#0a0418','#05020c']);
 for(let i=0;i<14;i++)glow(r(0,W),r(0,H),r(300,700),P[i%4],.38);x.save();x.globalCompositeOperation='lighter';
 for(let k=0;k<4;k++){const y0=r(500,1800),a=r(120,380),f=r(240,480),ph=r(0,TAU);for(let i=0;i<46;i++){x.strokeStyle=P[k];x.globalAlpha=.16;x.lineWidth=2;x.beginPath();for(let px=0;px<=W;px+=10){const y=y0+Math.sin(px/f+ph+i*.045)*a+i*5+Math.sin(px/130+i*.1)*30;px?x.lineTo(px,y):x.moveTo(px,y)}x.stroke()}}x.restore()},
minimal(v){const P=[['#17111f','#8b5cf6','#c4b5fd'],['#efe9ff','#5b21b6','#f9a8d4'],['#08080c','#e9e4f5','#7c3aed']][v];x.fillStyle=P[0];x.fillRect(0,0,W,H);x.fillStyle=P[1];
 if(v===0){x.beginPath();x.arc(540,1450,290,0,TAU);x.fill();x.fillStyle=P[0];x.fillRect(0,1450,W,400);x.fillStyle=P[2];for(let i=0;i<5;i++)x.fillRect(250+i*28,1490+i*52,580-i*56,10)}
 else if(v===1){x.beginPath();x.arc(540,1700,270,Math.PI,0);x.lineTo(810,2060);x.lineTo(270,2060);x.fill();x.fillStyle=P[2];x.beginPath();x.arc(540,1700,120,0,TAU);x.fill()}
 else{x.strokeStyle=P[1];x.lineWidth=7;x.beginPath();x.moveTo(120,1800);x.lineTo(450,1250);x.lineTo(610,1510);x.lineTo(750,1330);x.lineTo(960,1800);x.stroke();x.fillStyle=P[2];x.beginPath();x.arc(760,960,80,0,TAU);x.fill()}}
};
window.render=(id,v)=>{c=document.createElement('canvas');c.width=W;c.height=H;x=c.getContext('2d');R=rng([...id].reduce((a,ch)=>a*31+ch.charCodeAt(0)|0,7)+v*977);x.save();A[id](v);x.restore();return c.toDataURL('image/png')};
