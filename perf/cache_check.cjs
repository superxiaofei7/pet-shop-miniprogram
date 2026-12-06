const B='http://localhost:8081';
const j=async r=>{const t=await r.text();try{return JSON.parse(t)}catch{return t}};
(async()=>{
  const al=await j(await fetch(B+'/api/v1/auth/admin/login',{method:'POST',headers:{'Content-Type':'application/json'},body:JSON.stringify({username:'admin',password:'admin123'})}));
  const ah={Authorization:'Bearer '+al.data.token};
  const before=await j(await fetch(B+'/api/v1/product/12')); console.log('before',before.code,before.data?.status);
  await j(await fetch(B+'/api/admin/v1/product/12/status?status=0',{method:'PUT',headers:ah}));
  const off=await j(await fetch(B+'/api/v1/product/12')); console.log('after-off',off.code,off.message);
  await j(await fetch(B+'/api/admin/v1/product/12/status?status=1',{method:'PUT',headers:ah}));
  const on=await j(await fetch(B+'/api/v1/product/12')); console.log('after-on',on.code,on.data?.status);
  const login=await j(await fetch(B+'/api/v1/auth/login',{method:'POST',headers:{'Content-Type':'application/json'},body:JSON.stringify({username:'petuser',password:'123456'})}));
  const orders=await j(await fetch(B+'/api/v1/order/list?page=1&size=10',{headers:{Authorization:'Bearer '+login.data.token}}));
  console.log('orders',orders.code,orders.data.records.length,'firstItems',orders.data.records[0].items.length,'status',orders.data.records[0].statusText);
})().catch(e=>{console.error('FAIL',e);process.exit(1)});
