(function(){
var MSG='.message,.msg,[class*="message"]';
var CONTACT='.contact,.contact-item,[class*="contact"]';
var BOX_MSG='#messages,#chat,#chat-box,.messages,.chat-box';
var BOX_CONTACT='#contacts,#contact-list,.contacts,.contact-list';
var timer=null,sx=0,sy=0;

function copyText(t){
  if(navigator.clipboard&&window.isSecureContext){navigator.clipboard.writeText(t);return;}
  var a=document.createElement('textarea');a.value=t;document.body.appendChild(a);
  a.select();document.execCommand('copy');a.remove();
}
function closeMenu(){var m=document.getElementById('lp-menu');if(m)m.remove();}
function showMenu(el,x,y){
  closeMenu();
  var m=document.createElement('div');m.id='lp-menu';
  m.style.cssText='position:fixed;z-index:99999;background:#fff;color:#111;border-radius:10px;box-shadow:0 4px 18px rgba(0,0,0,.35);overflow:hidden;min-width:140px;font:16px sans-serif';
  m.style.left=Math.min(x,window.innerWidth-160)+'px';
  m.style.top=Math.min(y,window.innerHeight-110)+'px';
  [['Copier',function(){copyText(el.innerText.trim());}],
   ['Supprimer',function(){el.remove();save();}]].forEach(function(o){
    var b=document.createElement('div');b.textContent=o[0];
    b.style.cssText='padding:12px 16px;border-bottom:1px solid #eee';
    b.onclick=function(e){e.stopPropagation();o[1]();closeMenu();};
    m.appendChild(b);
  });
  document.body.appendChild(m);
}
function target(t){
  var el=t.closest&&t.closest(MSG+','+CONTACT);
  if(!el||el.matches(BOX_MSG+','+BOX_CONTACT))return null;
  return el;
}
document.addEventListener('touchstart',function(e){
  var el=target(e.target);if(!el)return;
  var t=e.touches[0];sx=t.clientX;sy=t.clientY;
  timer=setTimeout(function(){showMenu(el,sx,sy);},500);
},{passive:true});
document.addEventListener('touchmove',function(e){
  var t=e.touches[0];
  if(Math.abs(t.clientX-sx)>10||Math.abs(t.clientY-sy)>10)clearTimeout(timer);
},{passive:true});
document.addEventListener('touchend',function(){clearTimeout(timer);});
document.addEventListener('contextmenu',function(e){if(target(e.target))e.preventDefault();});
document.addEventListener('click',function(e){if(!e.target.closest('#lp-menu'))closeMenu();});

/* Mémoire permanente */
var KEYS=[[BOX_MSG,'mem_messages'],[BOX_CONTACT,'mem_contacts']];
function save(){
  KEYS.forEach(function(k){
    var b=document.querySelector(k[0]);
    if(b){try{localStorage.setItem(k[1],b.innerHTML);}catch(e){}}
  });
}
function restore(){
  KEYS.forEach(function(k){
    var b=document.querySelector(k[0]),s=localStorage.getItem(k[1]);
    if(b&&s)b.innerHTML=s;
  });
}
function init(){
  restore();
  var t;
  var obs=new MutationObserver(function(){clearTimeout(t);t=setTimeout(save,300);});
  KEYS.forEach(function(k){
    var b=document.querySelector(k[0]);
    if(b)obs.observe(b,{childList:true,subtree:true,characterData:true});
  });
}
if(document.readyState==='loading')document.addEventListener('DOMContentLoaded',init);else init();
})();
