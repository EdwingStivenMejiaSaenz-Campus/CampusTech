(() => {
 const menu=document.querySelector('#menuToggle'),side=document.querySelector('#sidebar'),overlay=document.querySelector('#sidebarOverlay');
 function toggle(){side?.classList.toggle('is-open');overlay?.classList.toggle('show');}
 menu?.addEventListener('click',toggle);overlay?.addEventListener('click',toggle);
 document.querySelectorAll('[data-confirm]').forEach(btn=>btn.addEventListener('click',e=>{if(!confirm(btn.dataset.confirm))e.preventDefault()}));
 document.querySelectorAll('[data-toggle-password]').forEach(btn=>btn.addEventListener('click',()=>{
  const input=document.getElementById(btn.dataset.togglePassword);if(input)input.type=input.type==='password'?'text':'password';
 }));
 document.querySelectorAll('[data-edit-category]').forEach(btn=>btn.addEventListener('click',()=>{
  const id=document.querySelector('#category-id'), name=document.querySelector('#category-name'),description=document.querySelector('#category-description');
  if(id)id.value=btn.dataset.categoryId||'';if(name)name.value=btn.dataset.categoryName||'';
  if(description)description.value=btn.dataset.categoryDescription||'';
  const title=document.querySelector('#categoryFormTitle');if(title)title.textContent='Editar categoría';
  document.querySelector('#categoryForm')?.scrollIntoView({behavior:'smooth'});
 }));
 document.querySelectorAll('[data-demo-email]').forEach(btn=>btn.addEventListener('click',()=>{
  const email=document.querySelector('input[name="email"]'),pass=document.querySelector('input[name="password"]');
  if(email)email.value=btn.dataset.demoEmail;if(pass)pass.value='Campus123*';
  document.querySelectorAll('[data-edit-category]').forEach(btn=>btn.addEventListener('click',()=>{
  const id=document.querySelector('#category-id'), name=document.querySelector('#category-name'),description=document.querySelector('#category-description');
  if(id)id.value=btn.dataset.categoryId||'';if(name)name.value=btn.dataset.categoryName||'';
  if(description)description.value=btn.dataset.categoryDescription||'';
  const title=document.querySelector('#categoryFormTitle');if(title)title.textContent='Editar categoría';
  document.querySelector('#categoryForm')?.scrollIntoView({behavior:'smooth'});
 }));
 document.querySelectorAll('[data-demo-email]').forEach(b=>b.classList.remove('selected'));btn.classList.add('selected');
 }));
})();
