const { chromium } = require('playwright-core');
(async()=>{
 const b=await chromium.launch({executablePath:'C:\\Program Files (x86)\\Microsoft\\Edge\\Application\\msedge.exe',headless:true});
 const p=await b.newPage({viewport:{width:390,height:844}});
 p.on('console',m=>console.log('console',m.type(),m.text()));
 p.on('pageerror',e=>console.log('pageerror',e.message));
 const resp=await p.goto('http://localhost:5180',{waitUntil:'networkidle'});
 console.log('status',resp.status(),'url',p.url());
 console.log((await p.content()).slice(0,1000));
 await b.close();
})().catch(e=>{console.error(e);process.exit(1)});
