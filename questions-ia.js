(function(){
var BANK={
connaitre:{label:'🌱 La connaître',q:[
"Quel moment de ton enfance te rend le plus nostalgique ?",
"Qu'est-ce qui te fait vraiment rire aux éclats ?",
"De quoi es-tu le plus fière dans ta vie ?",
"Quelle est ta plus grande peur, et d'où vient-elle ?",
"Quel métier ferais-tu si l'argent n'était pas un problème ?",
"Quelle personne t'a le plus marquée, et pourquoi ?",
"Qu'est-ce qui te fait sentir aimée ?",
"Comment aimes-tu passer une journée parfaite ?",
"Quelle est la plus grande leçon que la vie t'a donnée ?",
"Qu'est-ce qui te stresse le plus en ce moment ?",
"Quel rêve n'as-tu jamais osé dire à voix haute ?",
"Qu'est-ce qui compte le plus pour toi : la paix, la réussite, la liberté ou la famille ?",
"Comment réagis-tu quand tu es triste ou en colère ?",
"Quelles sont tes valeurs non négociables ?",
"Quel souvenir voudrais-tu revivre une fois ?"]},
relation:{label:'💍 Relation durable',q:[
"Comment imagines-tu notre vie dans 10 ans ?",
"Que représente le mariage pour toi ?",
"Quelle place doit avoir la foi ou la spiritualité dans notre couple ?",
"Comment aimerais-tu qu'on gère l'argent à deux ?",
"Veux-tu des enfants ? Combien, et quand ?",
"Comment aimes-tu qu'on règle un désaccord ?",
"Quelle est ta façon préférée de recevoir de l'amour : mots, temps, gestes, cadeaux ou contact ?",
"Quel rôle doit jouer nos familles dans notre vie ?",
"Où aimerais-tu vivre à long terme ?",
"Qu'est-ce qui pourrait te faire douter de notre relation ?",
"Comment peut-on garder du temps rien que pour nous deux ?",
"Qu'attends-tu de moi dans les moments difficiles ?",
"Quelles habitudes voudrais-tu construire ensemble ?",
"Comment partageriez-nous les tâches de la maison ?",
"Qu'est-ce que je pourrais faire pour mieux te soutenir dans tes projets ?"]}
};
var K='qia_state';
var S;try{S=JSON.parse(localStorage.getItem(K))||{};}catch(e){S={};}
S.cat=S.cat||'connaitre';S.cur=S.cur||{};S.asked=S.asked||[];S.custom=S.custom||{connaitre:[],relation:[]};
function save(){try{localStorage.setItem(K,JSON.stringify(S));}catch(e){}}
function pool(c){return BANK[c].q.concat(S.custom[c]||[]);}
function rnd(a){return a.sort(function(){return Math.random()-.5;});}
function pick(c,n,exclude){
  var p=pool(c).filter(function(q){return S.asked.indexOf(q)<0&&(exclude||[]).indexOf(q)<0;});
  if(p.length<n){S.asked=S.asked.filter(function(q){return pool(c).indexOf(q)<0;});
    p=pool(c).filter(function(q){return(exclude||[]).indexOf(q)<0;});}
  return rnd(p).slice(0,n);
}
function ensure(c){if(!S.cur[c]||S.cur[c].length<3)S.cur[c]=pick(c,3);}
/* API pour l'IA */
var API={
  changer:function(c){c=c||S.cat;S.cur[c]=pick(c,3,S.cur[c]);save();render();return S.cur[c];},
  definir:function(c,arr){if(!BANK[c]||!arr)return;
    arr=arr.slice(0,3);
    arr.forEach(function(q){if(pool(c).indexOf(q)<0)S.custom[c].push(q);});
    S.cur[c]=arr;save();render();},
  ajouter:function(c,q){if(BANK[c]&&q){S.custom[c].push(q);save();}},
  lire:function(c){return S.cur[c||S.cat];}
};
window.QuestionsIA=API;
window.changerQuestions=API.changer;
/* Interface */
function copy(t){
  if(navigator.clipboard&&window.isSecureContext){navigator.clipboard.writeText(t);return;}
  var a=document.createElement('textarea');a.value=t;document.body.appendChild(a);a.select();document.execCommand('copy');a.remove();
}
function aiInput(){
  var w=document.querySelector('#ai-window,.ai-window,#ai-panel,.ai-panel,#ai-chat,.ai-chat,[id*="ai"],[class*="ai-"]');
  return w&&w.querySelector('textarea,input[type="text"],input:not([type])');
}
var ov;
function render(){
  if(!ov)return;
  ensure(S.cat);
  var h='<div style="display:flex;align-items:center;padding:12px;background:#1e3a8a;color:#fff"><b style="flex:1;font-size:17px">Questions</b><span id="qia-x" style="font-size:24px;padding:0 8px">✕</span></div>';
  h+='<div style="display:flex">';
  Object.keys(BANK).forEach(function(c){
    var on=c===S.cat;
    h+='<div data-tab="'+c+'" style="flex:1;text-align:center;padding:12px 4px;font-weight:bold;'+(on?'border-bottom:3px solid #1e3a8a;color:#1e3a8a':'color:#666')+'">'+BANK[c].label+'</div>';
  });
  h+='</div><div style="padding:12px;overflow:auto;flex:1">';
  S.cur[S.cat].forEach(function(q,i){
    h+='<div style="background:#f1f5f9;border-radius:12px;padding:12px;margin-bottom:12px"><div style="font-size:16px;margin-bottom:10px">'+q.replace(/</g,'&lt;')+'</div>'+
    '<span data-use="'+i+'" style="background:#1e3a8a;color:#fff;padding:7px 12px;border-radius:8px;margin-right:6px;display:inline-block">Utiliser</span>'+
    '<span data-cp="'+i+'" style="background:#e2e8f0;padding:7px 12px;border-radius:8px;margin-right:6px;display:inline-block">Copier</span>'+
    '<span data-ok="'+i+'" style="background:#dcfce7;padding:7px 12px;border-radius:8px;display:inline-block">✓ Posée</span></div>';
  });
  h+='<div id="qia-ch" style="background:#f59e0b;color:#000;text-align:center;padding:13px;border-radius:12px;font-weight:bold">🔄 Changer les 3 questions</div></div>';
  ov.innerHTML=h;
  ov.querySelector('#qia-x').onclick=function(){ov.style.display='none';};
  ov.querySelector('#qia-ch').onclick=function(){API.changer();};
  ov.querySelectorAll('[data-tab]').forEach(function(e){e.onclick=function(){S.cat=e.dataset.tab;save();render();};});
  ov.querySelectorAll('[data-cp]').forEach(function(e){e.onclick=function(){copy(S.cur[S.cat][+e.dataset.cp]);e.textContent='Copié ✔';};});
  ov.querySelectorAll('[data-use]').forEach(function(e){e.onclick=function(){
    var q=S.cur[S.cat][+e.dataset.use],inp=aiInput();
    if(inp){inp.value="Aide-moi à poser cette question avec délicatesse : "+q;inp.dispatchEvent(new Event('input',{bubbles:true}));ov.style.display='none';inp.focus();}
    else{copy(q);e.textContent='Copié ✔';}};});
  ov.querySelectorAll('[data-ok]').forEach(function(e){e.onclick=function(){
    var i=+e.dataset.ok,q=S.cur[S.cat][i];S.asked.push(q);
    S.cur[S.cat][i]=pick(S.cat,1,S.cur[S.cat])[0]||q;save();render();};});
}
function open(){
  if(!ov){ov=document.createElement('div');
    ov.style.cssText='position:fixed;inset:0;z-index:100000;background:#fff;color:#111;display:flex;flex-direction:column;font:16px sans-serif';
    document.body.appendChild(ov);}
  ov.style.display='flex';render();
}
function addBtn(){
  if(document.getElementById('qia-btn'))return;
  var b=document.createElement('div');b.id='qia-btn';b.textContent='💬 Questions';
  var w=document.querySelector('#ai-window,.ai-window,#ai-panel,.ai-panel,#ai-chat,.ai-chat');
  if(w&&w.offsetParent!==null){
    b.style.cssText='display:inline-block;margin:6px;padding:8px 12px;background:#1e3a8a;color:#fff;border-radius:18px;font:14px sans-serif';
    w.insertBefore(b,w.firstChild);
  }else{
    b.style.cssText='position:fixed;left:10px;bottom:80px;z-index:99998;padding:10px 14px;background:#1e3a8a;color:#fff;border-radius:22px;font:14px sans-serif;box-shadow:0 2px 8px rgba(0,0,0,.4)';
    document.body.appendChild(b);
  }
  b.onclick=open;
}
setInterval(function(){
  var b=document.getElementById('qia-btn'),w=document.querySelector('#ai-window,.ai-window,#ai-panel,.ai-panel,#ai-chat,.ai-chat');
  if(b&&w&&!w.contains(b)&&w.offsetParent!==null){b.remove();}
  addBtn();
},1500);
})();
