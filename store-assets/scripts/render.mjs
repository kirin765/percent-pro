// raw shots/ → framed marketing screenshots (1242×2208), icon 512, feature 1024×500
import { chromium } from 'playwright'
import { readFileSync } from 'node:fs'

const W = 1242, H = 2208
const TEAL = '#0EA5A4', TEAL_D = '#0B7E7D', TEAL_L = '#3FC3C2'
const b64 = f => 'data:image/png;base64,' + readFileSync(`store-assets/shots/${f}`).toString('base64')

const SCREENS = [
  { file: 's1.png', title: ['정가만 넣으면', '할인가가 바로'], sub: '세일가·절약액을 큰 숫자로 즉시' },
  { file: 's2.png', title: ['부분·증감률', '퍼센트 한 번에'], sub: '비율과 증가·감소율을 동시에' },
  { file: 's3.png', title: ['부가세 10%', '포함·제외 자동'], sub: '공급가액·세액을 정확히 분리' },
  { file: 's4.png', title: ['계산은 기록으로', '다시 보기 쉽게'], sub: '저장하고 언제든 다시 확인' },
]

const screenHtml = (s) => `<!doctype html><meta charset=utf-8><style>
*{margin:0;padding:0;box-sizing:border-box}
body{width:${W}px;height:${H}px;font-family:'Apple SD Gothic Neo','Pretendard',sans-serif;-webkit-font-smoothing:antialiased}
.wrap{width:${W}px;height:${H}px;position:relative;overflow:hidden;
 background:radial-gradient(125% 80% at 50% -8%, ${TEAL_L} 0%, ${TEAL} 44%, ${TEAL_D} 100%)}
.copy{position:absolute;left:0;right:0;top:120px;text-align:center;padding:0 80px}
.title{color:#fff;font-weight:900;font-size:100px;line-height:1.12;letter-spacing:-4px;
 text-shadow:0 4px 18px rgba(0,0,0,.18)}
.sub{color:#E5FBFA;font-weight:600;font-size:42px;margin-top:30px;letter-spacing:-1px}
.phone{position:absolute;left:50%;bottom:-120px;transform:translateX(-50%);
 width:800px;background:#0E1414;border-radius:64px;padding:16px;
 box-shadow:0 50px 100px rgba(0,40,40,.40)}
.screen{border-radius:50px;overflow:hidden;background:#FAFAFA;position:relative}
.screen img{width:100%;display:block}
.notch{position:absolute;top:30px;left:50%;transform:translateX(-50%);width:160px;height:32px;
 background:#0E1414;border-radius:0 0 20px 20px;z-index:2}
</style>
<div class=wrap>
 <div class=copy><div class=title>${s.title.join('<br>')}</div><div class=sub>${s.sub}</div></div>
 <div class=phone><div class=screen><div class=notch></div><img src="${b64(s.file)}"></div></div>
</div>`

const iconHtml = `<!doctype html><meta charset=utf-8><style>
*{margin:0;box-sizing:border-box}
body{width:512px;height:512px;overflow:hidden}
.ic{width:512px;height:512px;position:relative;
 background:radial-gradient(130% 130% at 28% 22%, ${TEAL_L} 0%, ${TEAL} 50%, ${TEAL_D} 100%)}
svg{position:absolute;inset:0}
</style>
<div class=ic>
<svg viewBox="0 0 100 100" xmlns="http://www.w3.org/2000/svg">
 <line x1="32" y1="68" x2="68" y2="32" stroke="#fff" stroke-width="11" stroke-linecap="round"/>
 <circle cx="34" cy="34" r="9.5" fill="#fff"/>
 <circle cx="66" cy="66" r="9.5" fill="#fff"/>
</svg>
</div>`

const featHtml = `<!doctype html><meta charset=utf-8><style>
*{margin:0;box-sizing:border-box}
body{width:1024px;height:500px;overflow:hidden;font-family:'Apple SD Gothic Neo','Pretendard',sans-serif;
 -webkit-font-smoothing:antialiased}
.f{width:1024px;height:500px;position:relative;
 background:radial-gradient(120% 140% at 78% 20%, ${TEAL_L} 0%, ${TEAL} 46%, ${TEAL_D} 100%)}
.t{position:absolute;left:80px;top:50%;transform:translateY(-50%)}
.name{font-size:104px;font-weight:900;color:#fff;letter-spacing:-3px;line-height:1}
.sub{font-size:38px;font-weight:600;color:#E5FBFA;margin-top:24px;letter-spacing:-1px}
.badge{position:absolute;right:84px;top:50%;transform:translateY(-50%);
 width:240px;height:240px;border-radius:54px;background:rgba(255,255,255,.14);
 display:flex;align-items:center;justify-content:center;border:3px solid rgba(255,255,255,.35)}
.badge svg{width:150px;height:150px}
</style>
<div class=f>
 <div class=t><div class=name>퍼센트 프로</div><div class=sub>할인·퍼센트·부가세를 한 번에</div></div>
 <div class=badge><svg viewBox="0 0 100 100" xmlns="http://www.w3.org/2000/svg">
   <line x1="32" y1="68" x2="68" y2="32" stroke="#fff" stroke-width="11" stroke-linecap="round"/>
   <circle cx="34" cy="34" r="9.5" fill="#fff"/>
   <circle cx="66" cy="66" r="9.5" fill="#fff"/>
 </svg></div>
</div>`

const browser = await chromium.launch()

// screenshots
const page = await browser.newPage({ viewport: { width: W, height: H }, deviceScaleFactor: 1 })
for (let i = 0; i < SCREENS.length; i++) {
  await page.setContent(screenHtml(SCREENS[i]), { waitUntil: 'load' })
  await page.waitForTimeout(300)
  await page.screenshot({ path: `store-assets/out/screen-${i+1}.png`, clip: { x:0, y:0, width:W, height:H } })
}

// icon 512
const ip = await browser.newPage({ viewport: { width: 512, height: 512 }, deviceScaleFactor: 1 })
await ip.setContent(iconHtml, { waitUntil: 'load' }); await ip.waitForTimeout(150)
await ip.screenshot({ path: 'store-assets/out/icon-512.png', clip: { x:0, y:0, width:512, height:512 } })

// feature 1024×500
const fp = await browser.newPage({ viewport: { width: 1024, height: 500 }, deviceScaleFactor: 1 })
await fp.setContent(featHtml, { waitUntil: 'load' }); await fp.waitForTimeout(150)
await fp.screenshot({ path: 'store-assets/out/feature-1024x500.png', clip: { x:0, y:0, width:1024, height:500 } })

await browser.close()
console.log('render done')
