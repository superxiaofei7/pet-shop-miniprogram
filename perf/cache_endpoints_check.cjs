const B='http://localhost:8081';
const j=async u=>{const r=await fetch(B+u);const d=await r.json();console.log(u, r.status, d.code, Array.isArray(d.data)?d.data.length:(d.data?.length??''));};
(async()=>{
 await j('/api/v1/product/recommend?limit=6');
 await j('/api/v1/ai/recommend?limit=6');
 await j('/api/v1/category/tree');
 await j('/api/v1/brand/list');
 await j('/api/v1/product/1');
 await j('/api/v1/product/1');
 const al=await (await fetch(B+'/api/v1/auth/admin/login',{method:'POST',headers:{'Content-Type':'application/json'},body:JSON.stringify({username:'admin',password:'admin123'})})).json();
 const d=await (await fetch(B+'/api/admin/v1/dashboard',{headers:{Authorization:'Bearer '+al.data.token}})).json();
 console.log('/api/admin/v1/dashboard',d.code,'trend',d.data.trend.length);
})().catch(e=>{console.error(e);process.exit(1)});
