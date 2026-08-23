// Renders faithful HTML mockups of the Percent Pro Compose UI → raw shots/ (no frame)
// Brand: Material3 light, primary teal #0EA5A4, white cards, big 40sp result numbers.
import { chromium } from 'playwright'

const W = 720, H = 1480 // phone-ish aspect for the inner screen (will be framed later)
const TEAL = '#0EA5A4'

const css = `
*{margin:0;padding:0;box-sizing:border-box}
body{width:${W}px;height:${H}px;font-family:'Roboto','Apple SD Gothic Neo','Pretendard',sans-serif;
 background:#FAFAFA;color:#1A1C1E;-webkit-font-smoothing:antialiased}
.appbar{height:96px;display:flex;align-items:center;padding:0 24px;background:#fff;
 border-bottom:1px solid #ECECEC}
.appbar .title{font-size:34px;font-weight:600;color:#1A1C1E}
.tabs{display:flex;background:#fff;border-bottom:1px solid #ECECEC}
.tab{flex:1;text-align:center;padding:26px 0;font-size:28px;font-weight:600;color:#5F6368;position:relative}
.tab.on{color:${TEAL}}
.tab.on:after{content:'';position:absolute;left:18%;right:18%;bottom:0;height:5px;border-radius:5px 5px 0 0;background:${TEAL}}
.body{padding:32px}
.field{border:2px solid #C7C9CC;border-radius:14px;padding:18px 20px;margin-bottom:22px;background:#fff;position:relative}
.field.focus{border-color:${TEAL}}
.field .lab{position:absolute;top:-13px;left:16px;background:#FAFAFA;padding:0 8px;font-size:21px;color:#5F6368}
.field.focus .lab{color:${TEAL}}
.field .val{font-size:32px;color:#1A1C1E}
.field .ph{font-size:32px;color:#B0B3B8}
.sect{font-size:25px;font-weight:600;margin:8px 0 18px}
.card{background:#fff;border-radius:18px;box-shadow:0 1px 3px rgba(0,0,0,.10);padding:38px 24px;margin-bottom:24px;text-align:center}
.card .rl{font-size:22px;color:#5F6368;margin-bottom:6px}
.card .rv{font-size:64px;font-weight:800;letter-spacing:-1px;line-height:1.05}
.card .rv.teal{color:${TEAL}}
.card .sub{font-size:26px;font-weight:500;margin-top:14px;color:#1A1C1E}
.histhead{display:flex;justify-content:space-between;align-items:center;margin:10px 0 14px}
.histhead .h{font-size:25px;font-weight:600}
.histhead .clr{font-size:24px;color:${TEAL};font-weight:600}
.hist{background:#fff;border-radius:14px;box-shadow:0 1px 2px rgba(0,0,0,.08);padding:18px 20px;margin-bottom:12px;font-size:22px;color:#3A3C3F}
.spacer{height:14px}
`

const wrap = (inner) => `<!doctype html><meta charset=utf-8><style>${css}</style>
<div class=appbar><div class=title>퍼센트 프로</div></div>${inner}`

const tabs = (active) => {
  const names = ['할인', '퍼센트', '부가세']
  return `<div class=tabs>${names.map((n,i)=>`<div class="tab${i===active?' on':''}">${n}</div>`).join('')}</div>`
}

// Screen 1 — Discount
const s1 = wrap(tabs(0) + `<div class=body>
 <div class="field focus"><div class=lab>정가</div><div class=val>49,000</div></div>
 <div class="field focus"><div class=lab>할인율 (%)</div><div class=val>30</div></div>
 <div class=card>
   <div class=rl>할인가</div>
   <div class="rv teal">34,300</div>
   <div class=sub>절약액: 14,700</div>
 </div>
 <div class=histhead><div class=h>최근 계산</div><div class=clr>지우기</div></div>
 <div class=hist>할인: 120,000원 −25% → 90,000원</div>
 <div class=hist>할인: 49,000원 −30% → 34,300원</div>
</div>`)

// Screen 2 — Percent (portion + change rate)
const s2 = wrap(tabs(1) + `<div class=body>
 <div class=sect>부분이 전체의 몇 %</div>
 <div class="field focus"><div class=lab>부분</div><div class=val>45</div></div>
 <div class="field focus"><div class=lab>전체</div><div class=val>180</div></div>
 <div class=card><div class=rl>비율</div><div class="rv teal">25%</div></div>
 <div class=spacer></div>
 <div class=sect>증감률 (전 → 후)</div>
 <div class="field focus"><div class=lab>변경 전</div><div class=val>80</div></div>
 <div class="field focus"><div class=lab>변경 후</div><div class=val>96</div></div>
 <div class=card><div class=rl>증가율</div><div class="rv teal">20%</div></div>
</div>`)

// Screen 3 — VAT
const s3 = wrap(tabs(2) + `<div class=body>
 <div class="field focus"><div class=lab>금액</div><div class=val>100,000</div></div>
 <div class=sect>부가세 포함 (10% 추가)</div>
 <div class=card>
   <div class=rl>공급가+세액</div>
   <div class="rv teal">110,000</div>
   <div class=sub>부가세: 10,000</div>
 </div>
 <div class=sect>부가세 제외 (10% 분리)</div>
 <div class=card>
   <div class=rl>공급가액</div>
   <div class="rv teal">90,909</div>
   <div class=sub>부가세: 9,091</div>
 </div>
</div>`)

// Screen 4 — History focus (discount tab w/ rich history)
const s4 = wrap(tabs(0) + `<div class=body>
 <div class="field"><div class=lab>정가</div><div class=ph>정가</div></div>
 <div class="field"><div class=lab>할인율 (%)</div><div class=ph>할인율 (%)</div></div>
 <div class=card><div class=rl>할인가</div><div class=rv style="color:#B0B3B8;font-size:34px;font-weight:600">값을 입력하세요</div></div>
 <div class=histhead><div class=h>최근 계산</div><div class=clr>지우기</div></div>
 <div class=hist>할인: 49,000원 −30% → 34,300원</div>
 <div class=hist>비율: 45 / 180 = 25%</div>
 <div class=hist>증감: 80 → 96 = 20%</div>
 <div class=hist>부가세: 100,000 → 포함 110,000 / 제외 90,909</div>
</div>`)

const SCREENS = { 's1': s1, 's2': s2, 's3': s3, 's4': s4 }
const browser = await chromium.launch()
const page = await browser.newPage({ viewport: { width: W, height: H }, deviceScaleFactor: 2 })
for (const [name, html] of Object.entries(SCREENS)) {
  await page.setContent(html, { waitUntil: 'load' })
  await page.waitForTimeout(200)
  await page.screenshot({ path: `store-assets/shots/${name}.png`, clip: { x:0, y:0, width:W, height:H } })
}
await browser.close()
console.log('shots done')
